import argparse
import json
import os
import re
import shutil
import subprocess
import sys
import tempfile
from datetime import datetime
from pathlib import Path


REPO_ROOT = Path(__file__).resolve().parent
INFRA_DIR = REPO_ROOT / "infra"
ENV_FILE = INFRA_DIR / ".env"
ENV_EXAMPLE_FILE = INFRA_DIR / ".env.example"
DEFAULT_MYSQL_DATABASE = "campus_trade"
MYSQL_CONTAINER = "campus-trade-mysql"
REDIS_CONTAINER = "campus-trade-redis"
BACKEND_CONTAINER = "campus-trade-backend"
WEB_CONTAINER = "campus-trade-web"
COMPOSE_PROJECT = "campus-trade"
DEFAULT_WEB_PORT = "8088"
DEFAULT_BACKEND_PORT = "8080"
SEMANTIC_IMAGE_TAG_PATTERN = re.compile(
    r"^v(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)"
    r"-(dev|test|qa|uat|pre|prod)"
    r"(-(b[1-9][0-9]*|commit-[0-9a-f]{7,40}))?"
    r"(-[a-z0-9]+(-[a-z0-9]+)*)?$"
)


class ManageError(RuntimeError):
    pass


def is_named_pipe_present(pipe_path: str) -> bool:
    try:
        return Path(pipe_path).exists()
    except OSError as error:
        if getattr(error, "winerror", None) == 231:
            return True
        raise


def run_command(
    command: list[str],
    *,
    cwd: Path = REPO_ROOT,
    env: dict[str, str] | None = None,
    capture: bool = False,
    stdout_file: Path | None = None,
    timeout_seconds: int | None = None,
    timeout_message: str | None = None,
) -> subprocess.CompletedProcess[str]:
    print(f"> {' '.join(command)}", flush=True)
    stdout_target = subprocess.PIPE if capture else None
    if stdout_file is not None:
        stdout_target = stdout_file.open("wb")

    try:
        try:
            result = subprocess.run(
                command,
                cwd=cwd,
                env=env,
                check=False,
                text=capture,
                encoding="utf-8" if capture else None,
                errors="replace" if capture else None,
                stdout=stdout_target,
                stderr=subprocess.PIPE,
                timeout=timeout_seconds,
            )
        except subprocess.TimeoutExpired as error:
            raise ManageError(timeout_message or f"命令执行超时：{' '.join(command)}") from error
    finally:
        if stdout_file is not None and stdout_target is not None:
            stdout_target.close()

    if result.returncode != 0:
        stderr = result.stderr.decode("utf-8", errors="replace") if isinstance(result.stderr, bytes) else result.stderr
        raise ManageError(f"命令执行失败：{' '.join(command)}\n{stderr.strip()}")

    return result


def compose_command(arguments: list[str], *, env: dict[str, str] | None = None, capture: bool = False) -> subprocess.CompletedProcess[str]:
    return run_command(["docker", "compose", *arguments], cwd=INFRA_DIR, env=env, capture=capture)


def ensure_docker_ready() -> None:
    if shutil.which("docker") is None:
        raise ManageError("未找到 docker 命令。请先安装 Docker Desktop 并确认 docker compose 可用。")

    run_command(
        ["docker", "compose", "version"],
        capture=True,
        timeout_seconds=10,
        timeout_message="docker compose 检查超时。请确认 Docker Desktop 已正常启动。",
    )
    docker_host = run_command(
        ["docker", "context", "inspect", "--format", "{{.Endpoints.docker.Host}}"],
        capture=True,
        timeout_seconds=10,
        timeout_message="Docker context 检查超时。请确认 Docker Desktop 已正常启动。",
    ).stdout.strip()

    pipe_prefix = "npipe:////./pipe/"
    if docker_host.startswith(pipe_prefix):
        pipe_name = docker_host[len(pipe_prefix):]
        pipe_path = rf"\\.\pipe\{pipe_name}"
        if not is_named_pipe_present(pipe_path):
            raise ManageError(
                "Docker daemon 不可用。"
                f"当前 Docker context 指向 {docker_host}，但找不到命名管道 {pipe_path}。"
                "请启动 Docker Desktop，等待 Docker Engine 运行后重试。"
            )


def ensure_environment_file() -> None:
    if not INFRA_DIR.exists():
        raise ManageError(f"未找到基础设施目录：{INFRA_DIR}")
    if ENV_FILE.exists():
        return
    if not ENV_EXAMPLE_FILE.exists():
        raise ManageError(f"未找到环境变量模板：{ENV_EXAMPLE_FILE}")
    shutil.copyfile(ENV_EXAMPLE_FILE, ENV_FILE)
    print(f"已创建环境变量文件：{ENV_FILE}")


def load_env_file() -> dict[str, str]:
    values: dict[str, str] = {}
    if not ENV_FILE.exists():
        return values

    for raw_line in ENV_FILE.read_text(encoding="utf-8").splitlines():
        line = raw_line.strip()
        if not line or line.startswith("#") or "=" not in line:
            continue
        key, value = line.split("=", 1)
        values[key.strip()] = value.strip().strip('"').strip("'")
    return values


def get_config_value(env_values: dict[str, str], key: str, default: str) -> str:
    return os.environ.get(key) or env_values.get(key) or default


def assert_image_tag(name: str, value: str) -> None:
    if not value or value.isspace():
        raise ManageError(f"{name} 不能为空。")
    if value == "latest":
        raise ManageError(f"{name} 不能使用 latest。")
    if value == "local":
        return
    if any(character.isupper() for character in value):
        raise ManageError(f"{name} 不能包含大写字母。")
    if not re.match(r"^[a-z0-9][a-z0-9.-]{0,127}$", value):
        raise ManageError(f"{name} 只能包含小写字母、数字、点和短横线，且必须以小写字母或数字开头。")
    if not SEMANTIC_IMAGE_TAG_PATTERN.match(value):
        raise ManageError(
            f"{name} 必须使用 local 或 "
            "v{major}.{minor}.{patch}-{env}[-b{buildNo}|-commit-{gitSha}|-{variant}] 格式。"
        )


def resolve_compose_environment(args: argparse.Namespace) -> tuple[dict[str, str], str, str, dict[str, str]]:
    compose_env = os.environ.copy()

    if getattr(args, "image_tag", None):
        assert_image_tag("统一镜像版本号", args.image_tag)
        compose_env["CAMPUS_TRADE_BACKEND_IMAGE_TAG"] = args.image_tag
        compose_env["CAMPUS_TRADE_WEB_IMAGE_TAG"] = args.image_tag
    if getattr(args, "backend_image_tag", None):
        assert_image_tag("后端镜像版本号", args.backend_image_tag)
        compose_env["CAMPUS_TRADE_BACKEND_IMAGE_TAG"] = args.backend_image_tag
    if getattr(args, "web_image_tag", None):
        assert_image_tag("前端镜像版本号", args.web_image_tag)
        compose_env["CAMPUS_TRADE_WEB_IMAGE_TAG"] = args.web_image_tag

    ensure_environment_file()
    env_values = load_env_file()

    backend_image_tag = compose_env.get(
        "CAMPUS_TRADE_BACKEND_IMAGE_TAG",
        env_values.get("CAMPUS_TRADE_BACKEND_IMAGE_TAG", "local"),
    )
    web_image_tag = compose_env.get(
        "CAMPUS_TRADE_WEB_IMAGE_TAG",
        env_values.get("CAMPUS_TRADE_WEB_IMAGE_TAG", "local"),
    )
    assert_image_tag("后端镜像版本号", backend_image_tag)
    assert_image_tag("前端镜像版本号", web_image_tag)
    ensure_docker_ready()
    return compose_env, backend_image_tag, web_image_tag, env_values


def print_startup_result(backend_image_tag: str, web_image_tag: str, env_values: dict[str, str]) -> None:
    web_port = get_config_value(env_values, "CAMPUS_TRADE_WEB_PORT", DEFAULT_WEB_PORT)
    backend_port = get_config_value(env_values, "CAMPUS_TRADE_BACKEND_PORT", DEFAULT_BACKEND_PORT)
    print("")
    print("CampusTrade 启动完成。")
    print(f"后端镜像版本号：{backend_image_tag}")
    print(f"前端镜像版本号：{web_image_tag}")
    print(f"Web 入口：http://localhost:{web_port}")
    print(f"Swagger UI：http://localhost:{backend_port}/swagger-ui.html")


def parse_compose_ps() -> list[dict[str, object]]:
    result = compose_command(["ps", "--format", "json"], capture=True)
    services: list[dict[str, object]] = []
    output = result.stdout.strip()
    if not output:
        return services
    for line in output.splitlines():
        services.append(json.loads(line))
    return services


def get_compose_images() -> list[str]:
    result = compose_command(["config", "--images"], capture=True)
    return [line.strip() for line in result.stdout.splitlines() if line.strip()]


def require_container_running(container_name: str, service_name: str) -> None:
    result = run_command(
        ["docker", "inspect", "-f", "{{.State.Running}}", container_name],
        capture=True,
    )
    if result.stdout.strip().lower() != "true":
        raise ManageError(f"{service_name} 容器未运行：{container_name}")


def write_manifest(backup_dir: Path, files: dict[str, str]) -> None:
    manifest = {
        "exportedAt": datetime.now().isoformat(timespec="seconds"),
        "composeProject": COMPOSE_PROJECT,
        "composeImages": get_compose_images(),
        "services": parse_compose_ps(),
        "files": files,
    }
    (backup_dir / "manifest.json").write_text(
        json.dumps(manifest, ensure_ascii=False, indent=2),
        encoding="utf-8",
    )


def export_mysql(backup_dir: Path, env_values: dict[str, str]) -> Path:
    require_container_running(MYSQL_CONTAINER, "MySQL")
    username = get_config_value(env_values, "CAMPUS_TRADE_DATASOURCE_USERNAME", "campus_trade")
    password = get_config_value(env_values, "CAMPUS_TRADE_DATASOURCE_PASSWORD", "campus_trade_password")
    dump_path = backup_dir / "campus_trade.sql"
    command = [
        "docker",
        "exec",
        "-e",
        f"MYSQL_PWD={password}",
        MYSQL_CONTAINER,
        "mysqldump",
        "-u",
        username,
        "--single-transaction",
        "--default-character-set=utf8mb4",
        "--databases",
        DEFAULT_MYSQL_DATABASE,
    ]
    run_command(command, stdout_file=dump_path)
    return dump_path


def zip_container_path(container_name: str, container_path: str, zip_base_path: Path) -> Path:
    with tempfile.TemporaryDirectory(prefix="campus-trade-export-") as temp_dir_name:
        temp_dir = Path(temp_dir_name)
        copied_path = temp_dir / zip_base_path.stem
        run_command(["docker", "cp", f"{container_name}:{container_path}", str(copied_path)])
        archive_path = shutil.make_archive(str(zip_base_path), "zip", root_dir=copied_path)
        return Path(archive_path)


def export_redis(backup_dir: Path) -> Path:
    require_container_running(REDIS_CONTAINER, "Redis")
    run_command(["docker", "exec", REDIS_CONTAINER, "redis-cli", "SAVE"])
    return zip_container_path(REDIS_CONTAINER, "/data", backup_dir / "redis_data")


def export_uploads(backup_dir: Path) -> Path:
    require_container_running(BACKEND_CONTAINER, "后端")
    return zip_container_path(BACKEND_CONTAINER, "/data/uploads/products", backup_dir / "product_uploads")


def command_status(_: argparse.Namespace) -> None:
    compose_command(["ps"])
    print("")
    print("Compose 数据卷：")
    compose_command(["config", "--volumes"])
    print("")
    print("Compose 镜像：")
    compose_command(["config", "--images"])


def command_check(args: argparse.Namespace) -> None:
    compose_env, backend_image_tag, web_image_tag, _ = resolve_compose_environment(args)
    print("Docker 启动前检查通过。")
    print(f"后端镜像版本号：{backend_image_tag}")
    print(f"前端镜像版本号：{web_image_tag}")
    print("")
    print("Compose 镜像：")
    compose_command(["config", "--images"], env=compose_env)


def command_up(args: argparse.Namespace) -> None:
    if args.build and args.no_build:
        raise ManageError("不能同时使用 --build 和 --no-build。")

    compose_env, backend_image_tag, web_image_tag, env_values = resolve_compose_environment(args)
    compose_arguments = ["up", "-d"]
    if args.build:
        compose_arguments.append("--build")
    if args.no_build:
        compose_arguments.append("--no-build")

    compose_command(compose_arguments, env=compose_env)
    compose_command(["ps"], env=compose_env)
    print_startup_result(backend_image_tag, web_image_tag, env_values)


def command_export(args: argparse.Namespace) -> None:
    output_root = Path(args.output)
    if not output_root.is_absolute():
        output_root = REPO_ROOT / output_root
    timestamp = datetime.now().strftime("%Y%m%d-%H%M%S")
    backup_dir = output_root / timestamp
    backup_dir.mkdir(parents=True, exist_ok=False)

    env_values = load_env_file()
    files: dict[str, str] = {}
    try:
        mysql_dump = export_mysql(backup_dir, env_values)
        files["mysql"] = mysql_dump.name
        redis_zip = export_redis(backup_dir)
        files["redis"] = redis_zip.name
        uploads_zip = export_uploads(backup_dir)
        files["uploads"] = uploads_zip.name
        write_manifest(backup_dir, files)
    except Exception:
        shutil.rmtree(backup_dir, ignore_errors=True)
        raise
    print("")
    print(f"数据导出完成：{backup_dir}")


def require_yes(args: argparse.Namespace, action_description: str) -> None:
    if args.yes:
        return
    print(action_description)
    print("该操作会删除本地 Docker Compose 容器和数据卷。确认执行时请追加 --yes。")
    raise ManageError("缺少 --yes，未执行破坏性操作。")


def command_reset_data(args: argparse.Namespace) -> None:
    require_yes(args, "将清理 MySQL、Redis 和商品上传文件数据卷，并使用现有镜像重建容器。")
    compose_env, _, _, _ = resolve_compose_environment(args)
    compose_command(["down", "-v"], env=compose_env)
    compose_command(["up", "-d"], env=compose_env)
    compose_command(["ps"], env=compose_env)


def command_reset_stack(args: argparse.Namespace) -> None:
    require_yes(args, "将清理 MySQL、Redis 和商品上传文件数据卷，并重新构建镜像后启动容器。")
    compose_env, _, _, _ = resolve_compose_environment(args)
    compose_command(["down", "-v"], env=compose_env)
    compose_command(["up", "-d", "--build"], env=compose_env)
    compose_command(["ps"], env=compose_env)


def add_image_tag_arguments(parser: argparse.ArgumentParser) -> None:
    parser.add_argument("--image-tag", help="同时设置前后端镜像 tag。")
    parser.add_argument("--backend-image-tag", help="只设置后端镜像 tag。")
    parser.add_argument("--web-image-tag", help="只设置前端镜像 tag。")


def build_parser() -> argparse.ArgumentParser:
    parser = argparse.ArgumentParser(description="CampusTrade 本地 Docker 运维脚本。")
    subparsers = parser.add_subparsers(dest="command", required=True)

    check_parser = subparsers.add_parser("check", help="执行 Docker 启动前检查并展开 Compose 镜像。")
    add_image_tag_arguments(check_parser)
    check_parser.set_defaults(handler=command_check)

    up_parser = subparsers.add_parser("up", help="启动本地 Docker Compose 服务。")
    up_parser.add_argument("--build", action="store_true", help="启动时重新构建镜像。")
    up_parser.add_argument("--no-build", action="store_true", help="启动时禁止构建镜像。")
    add_image_tag_arguments(up_parser)
    up_parser.set_defaults(handler=command_up)

    status_parser = subparsers.add_parser("status", help="查看本地 Compose 服务、数据卷和镜像状态。")
    status_parser.set_defaults(handler=command_status)

    export_parser = subparsers.add_parser("export", help="导出 MySQL、Redis 和商品上传文件。")
    export_parser.add_argument("--output", default="backups", help="导出目录，默认 backups。")
    export_parser.set_defaults(handler=command_export)

    reset_data_parser = subparsers.add_parser("reset-data", help="删除数据卷并使用现有镜像重建容器。")
    reset_data_parser.add_argument("--yes", action="store_true", help="确认执行破坏性重置。")
    reset_data_parser.set_defaults(handler=command_reset_data)

    reset_stack_parser = subparsers.add_parser("reset-stack", help="删除数据卷并重新构建镜像与容器。")
    reset_stack_parser.add_argument("--yes", action="store_true", help="确认执行破坏性重置。")
    add_image_tag_arguments(reset_stack_parser)
    reset_stack_parser.set_defaults(handler=command_reset_stack)

    return parser


def main() -> int:
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8")
        sys.stderr.reconfigure(encoding="utf-8")

    parser = build_parser()
    args = parser.parse_args()
    try:
        args.handler(args)
        return 0
    except ManageError as error:
        print(str(error), file=sys.stderr)
        return 1


if __name__ == "__main__":
    raise SystemExit(main())
