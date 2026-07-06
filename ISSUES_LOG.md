# CampusTrade 问题记录

## 2026-07-05 后台用户查询编译失败：内存用户仓储未实现新增接口

### 复现命令

```powershell
cd D:\campus-trade\backend\campus-trade-backend
.\gradlew.bat test
```

### 错误消息

```text
e: file:///D:/campus-trade/backend/campus-trade-backend/src/main/kotlin/com/campustrade/campus_trade_backend/user/repository/InMemoryUserRepository.kt:9:1 Class 'InMemoryUserRepository' is not abstract and does not implement abstract members:
fun findByKeyword(keyword: String?, page: Int, size: Int): UserPage
fun countAll(): Long
```

### 根本原因假设

后台用户列表实现为 `UserRepository` 新增了 `findByKeyword` 和 `countAll`，但保留的 `InMemoryUserRepository` 仍实现旧接口，导致 Kotlin 编译失败。

### 修复尝试

- 为 `InMemoryUserRepository` 补充 `findByKeyword` 和 `countAll`。

### 验证结果

- 已重新运行 `.\gradlew.bat test`。
- 结果：`BUILD SUCCESSFUL in 33s`。
- 结论：补齐 `InMemoryUserRepository` 的后台用户查询接口实现后，后端可以完成编译和测试。

## 2026-06-30 后端启动失败：DataSize 不支持 `5MiB` 配置值

### 复现命令

```powershell
cd D:\campus-trade\backend\campus-trade-backend
.\gradlew.bat bootRun
```

### 错误消息

```text
Failed to bind properties under 'spring.servlet.multipart.max-file-size' to org.springframework.util.unit.DataSize:
Reason: failed to convert java.lang.String to org.springframework.util.unit.DataSize (caused by java.lang.IllegalStateException: '5MiB' does not match data size pattern)
```

### 根本原因假设

`application.yaml` 中 `spring.servlet.multipart.max-file-size` 和 `campus-trade.upload.product-image.max-size` 共用 `CAMPUS_TRADE_PRODUCT_IMAGE_MAX_SIZE` 默认值 `5MiB`。当前运行时的 Spring `DataSize.parse` 接受 `5MB` 并解析为 `5242880` 字节，但拒绝 `5MiB`，导致应用上下文在绑定 multipart 配置时失败。

### 修复尝试

- 将 `application.yaml` 中两个 `CAMPUS_TRADE_PRODUCT_IMAGE_MAX_SIZE` 默认值改为 `5MB`。
- 同步更新 `docs/本地开发与部署方式.md` 中的配置片段。

### 验证结果

- 已重新运行 `.\gradlew.bat test`。
- 结果：`BUILD SUCCESSFUL in 24s`。
- 已重新运行 `.\gradlew.bat bootRun`，服务启动后 `/v3/api-docs` 和 `/swagger-ui.html` 均返回 `200`。
- 结论：将配置默认值改为 `5MB` 后，Spring `DataSize` 绑定可以通过，后端服务可以正常启动。

## 2026-06-30 商品图片上传测试失败：上传静态资源访问被鉴权拦截

### 复现命令

```powershell
cd D:\campus-trade\backend\campus-trade-backend
.\gradlew.bat test
```

### 错误消息

```text
ProductImageUploadControllerTests > uploadProductImageSavesFileAndReturnsUrl() FAILED
java.lang.AssertionError: Status expected:<200> but was:<401>
```

### 根本原因假设

上传接口已经成功返回 `200`，响应体包含 `/uploads/products/20260630/...jpg`，文件也已经写入测试上传目录。随后测试访问该静态图片 URL 时返回 `401`，说明 `/uploads/products/**` 未加入公开访问规则，被 `SecurityConfig` 的 `anyRequest().authenticated()` 拦截。

### 修复尝试

- 将 `GET /uploads/products/**` 加入公开访问规则。

### 验证结果

- 已重新运行 `.\gradlew.bat test`。
- 结果：`BUILD SUCCESSFUL in 22s`。
- 结论：上传生成的 `/uploads/products/**` 静态图片 URL 可以公开访问，上传接口仍由 `POST /api/files/product-images` 的 `USER` 角色规则保护。

## 2026-06-29 后端基线测试失败：缺少 Java 25 toolchain

### 复现命令

```powershell
cd D:\campus-trade\backend\campus-trade-backend
.\gradlew.bat test
```

### 错误消息

```text
Could not determine the dependencies of task ':test'.
> Could not resolve all dependencies for configuration ':testRuntimeClasspath'.
   > Failed to calculate the value of task ':compileTestJava' property 'javaCompiler'.
      > Cannot find a Java installation on your machine (Windows 11 10.0 amd64) matching: {languageVersion=25, vendor=any vendor, implementation=vendor-specific, nativeImageCapable=false}. Toolchain download repositories have not been configured.
```

### 根本原因假设

当前 `build.gradle.kts` 配置 `JavaLanguageVersion.of(25)`，但本机 `java -version` 显示已安装版本为 `23.0.2`，Gradle 也没有配置 Java toolchain 自动下载仓库，因此无法解析测试任务需要的 Java 25 编译器。

### 修复尝试

- 将 `build.gradle.kts` 中的 Java toolchain 从 `25` 调整为本机已安装的 `23`。

### 验证结果

- 已重新运行 `.\gradlew.bat test`。
- 结果：`BUILD SUCCESSFUL in 55s`。
- 结论：将 Java toolchain 调整为 `23` 后，后端初始化工程可以通过基线测试。

## 2026-06-29 后端基线测试失败：Java 26 与 Kotlin JVM 目标不一致

### 复现命令

```powershell
cd D:\campus-trade\backend\campus-trade-backend
.\gradlew.bat test
```

### 错误消息

```text
Kotlin does not yet support 26 JDK target, falling back to Kotlin JVM_25 JVM target
Execution failed for task ':compileKotlin' (registered by plugin 'org.jetbrains.kotlin.jvm').
> Inconsistent JVM Target Compatibility Between Java and Kotlin Tasks
  Inconsistent JVM-target compatibility detected for tasks 'compileJava' (26) and 'compileKotlin' (25).
```

### 根本原因假设

JDK 26 已安装，Gradle 9.6.0 也能识别项目 wrapper，但 Kotlin `2.3.21` 当前不能输出 JVM 26 目标字节码，会回退到 JVM 25。项目的 Java 编译任务仍按 toolchain 输出 26，导致 Java 与 Kotlin 目标不一致。

### 修复尝试

- 保留 Java toolchain `26`。
- 将 Java 编译发布目标统一为 `25`。
- 将 Kotlin JVM 目标统一为 `25`。

### 验证结果

- 已重新运行 `.\gradlew.bat test`。
- 结果：`BUILD SUCCESSFUL in 21s`。
- 结论：保留 JDK 26 toolchain，并将 Java 与 Kotlin 的 JVM 目标字节码统一为 `25` 后，后端初始化工程可以通过基线测试。

### 后续环境调整

- 已安装 GraalVM JDK 25：`D:\IdeaProjects\.jdks\graalvm-jdk-25`。
- 将 Java toolchain 从 `26` 调整为 `25`。
- 将 `gradle.properties` 中的 `org.gradle.java.installations.paths` 调整为 `D:/IdeaProjects/.jdks/graalvm-jdk-25`。
- 重新运行 `.\gradlew.bat test`。
- 结果：`BUILD SUCCESSFUL in 17s`。
- 结论：GraalVM JDK 25 toolchain 与 JVM 目标字节码 `25` 配置更一致，后端初始化工程可以通过基线测试。

## 2026-06-29 用户鉴权模块编译失败：PasswordEncoder 返回值可空

### 复现命令

```powershell
cd D:\campus-trade\backend\campus-trade-backend
.\gradlew.bat test
```

### 错误消息

```text
e: file:///D:/campus-trade/backend/campus-trade-backend/src/main/kotlin/com/campustrade/campus_trade_backend/auth/service/AuthService.kt:31:19 Argument type mismatch: actual type is 'String?', but 'String' was expected.
```

### 根本原因假设

当前 Spring Security 的 Kotlin 类型声明将 `PasswordEncoder.encode` 返回值识别为可空 `String?`，但 `UserRepository.saveNew` 的 `passwordHash` 参数按数据库设计要求为非空 `String`。

### 修复尝试

- 在 `AuthService.register` 中先将 `PasswordEncoder.encode` 返回值校验为非空，再传入 `UserRepository.saveNew`。

### 验证结果

- 已重新运行 `.\gradlew.bat test`。
- 结果：`BUILD SUCCESSFUL in 18s`。
- 结论：显式校验 `PasswordEncoder.encode` 返回值后，用户鉴权模块可以完成编译和测试。

## 2026-06-29 用户鉴权模块测试失败：Jackson 2 ObjectMapper Bean 不存在

### 复现命令

```powershell
cd D:\campus-trade\backend\campus-trade-backend
.\gradlew.bat test
```

### 错误消息

```text
No qualifying bean of type 'com.fasterxml.jackson.databind.ObjectMapper' available.
```

### 根本原因假设

当前项目使用 `spring-boot-starter-web:4.1.0`，依赖树显示 Spring Boot 4.1.0 Web 自动配置使用 `tools.jackson.core:jackson-databind:3.1.4`。现有代码和测试仍注入 `com.fasterxml.jackson.databind.ObjectMapper`，并且构建文件手动引入 `com.fasterxml.jackson.module:jackson-module-kotlin:2.21.4`，导致应用上下文中没有旧 Jackson 2 的 `ObjectMapper` Bean。

### 修复尝试

- 将 Jackson Kotlin 模块依赖切换为 `tools.jackson.module:jackson-module-kotlin`。
- 将业务代码和测试中的 `ObjectMapper` 导入路径切换为 `tools.jackson.databind.ObjectMapper`。

### 验证结果

- 已重新运行 `.\gradlew.bat test`。
- 结果：`BUILD SUCCESSFUL in 18s`。
- 结论：切换到 Jackson 3 的 `tools.jackson.databind.ObjectMapper` 并使用 `tools.jackson.module:jackson-module-kotlin` 后，Spring 上下文可以创建 JSON 序列化 Bean，用户鉴权接口测试通过。

## 2026-06-29 用户鉴权接口测试编译失败：缺少 WebMVC 测试模块

### 复现命令

```powershell
cd D:\campus-trade\backend\campus-trade-backend
.\gradlew.bat test
```

### 错误消息

```text
e: file:///D:/campus-trade/backend/campus-trade-backend/src/test/kotlin/com/campustrade/campus_trade_backend/auth/AuthControllerTests.kt:6:52 Unresolved reference 'web'.
e: file:///D:/campus-trade/backend/campus-trade-backend/src/test/kotlin/com/campustrade/campus_trade_backend/auth/AuthControllerTests.kt:18:2 Unresolved reference 'AutoConfigureMockMvc'.
```

### 根本原因假设

当前 `spring-boot-starter-test:4.1.0` 只提供通用测试能力，未提供 Spring MVC 的 MockMvc 自动配置注解。Spring Boot 4.1.0 API 中 `AutoConfigureMockMvc` 的包名为 `org.springframework.boot.webmvc.test.autoconfigure`，需要补充 WebMVC 测试 starter 并更新测试导入路径。

### 修复尝试

- 补充 WebMVC 测试 starter。
- 将 `AuthControllerTests` 中的 `AutoConfigureMockMvc` 导入路径调整为 Spring Boot 4.1.0 的实际包名。

### 验证结果

- 已重新运行 `.\gradlew.bat test`。
- 结果：`BUILD SUCCESSFUL in 18s`。
- 结论：WebMVC 测试模块与导入路径修复后，`AuthControllerTests` 可以编译并通过接口断言。

## 2026-06-29 用户持久化测试失败：H2 users 表重复创建

### 复现命令

```powershell
cd D:\campus-trade\backend\campus-trade-backend
.\gradlew.bat test
```

### 错误消息

```text
Caused by: org.h2.jdbc.JdbcSQLSyntaxErrorException: Table "users" already exists; SQL statement:
CREATE TABLE users ( id BIGINT AUTO_INCREMENT PRIMARY KEY, username VARCHAR(50) NOT NULL, password_hash VARCHAR(100) NOT NULL, nickname VARCHAR(50) NOT NULL, role VARCHAR(20) NOT NULL, created_at DATETIME NOT NULL, updated_at DATETIME NOT NULL, CONSTRAINT uk_users_username UNIQUE (username) ) [42101-240]
```

### 根本原因假设

测试环境使用同一个 H2 内存库名称 `campus_trade`，不同 Spring 测试上下文初始化时都会执行 `schema.sql`。第一个上下文已经创建 `users` 表，后续上下文再次执行非幂等 `CREATE TABLE users` 时失败。

### 修复尝试

- 将测试建表脚本改为幂等初始化。

### 验证结果

- 已重新运行 `.\gradlew.bat test`。
- 结果：`BUILD SUCCESSFUL in 22s`。
- 结论：`schema.sql` 使用 `CREATE TABLE IF NOT EXISTS users` 后，多个 Spring 测试上下文可以共享 H2 测试库并通过初始化。

## 2026-07-05 前端构建失败：TypeScript 6 baseUrl 废弃项

### 复现命令

```powershell
cd D:\campus-trade\frontend
npm run build
```

### 错误消息

```text
tsconfig.app.json(7,5): error TS5101: Option 'baseUrl' is deprecated and will stop functioning in TypeScript 7.0. Specify compilerOption '"ignoreDeprecations": "6.0"' to silence this error.
```

### 根本原因假设

Vite Vue TypeScript 模板生成的 `tsconfig.app.json` 使用 `baseUrl` 配合 `paths` 解析 `@/*`，当前前端依赖安装的是 TypeScript 6.0.2，TypeScript 6 对 `baseUrl` 给出废弃错误，需要在现有别名方案不变的前提下显式确认本阶段继续兼容 TypeScript 6。

### 修复尝试

- 在 `tsconfig.app.json` 中加入 `ignoreDeprecations: "6.0"`，保留既有 `baseUrl` 与 `paths`。

### 验证结果

- 已重新运行 `npm run build`。
- 结果：构建成功，输出 `dist/index.html` 和前端静态资源。
- 结论：显式确认 TypeScript 6 废弃项后，现有 Vite 别名方案可以通过类型检查和生产构建。

## 2026-07-05 商品图片上传限制不一致：后端仍为 5MiB

### 复现命令

```powershell
cd D:\campus-trade
rg -n "5MiB|5MB|2.5MiB|2560KB" backend docs
```

### 错误消息

```text
backend/campus-trade-backend/src/main/resources/application.yaml:11:      max-file-size: ${CAMPUS_TRADE_PRODUCT_IMAGE_MAX_SIZE:5MB}
backend/campus-trade-backend/src/main/resources/application.yaml:21:      max-size: ${CAMPUS_TRADE_PRODUCT_IMAGE_MAX_SIZE:5MB}
docs/system_design.md:152:- 单个商品图片文件大小不超过 `5MiB`。
```

### 根本原因假设

前端初始化按已确认的 `jpg`、`png`、`webp` 与 `2.5MiB` 规则实现客户端校验，但后端默认上传配置、上传测试常量和文档仍保留较早的 `5MiB` 约束，导致前后端可接受文件大小不一致。

### 修复尝试

- 将后端上传默认值从 `5MB` 调整为 `2560KB`。
- 将 `ProductImageUploadControllerTests` 最大文件测试常量调整为 `2560 * 1024`。
- 将相关文档中的商品图片大小限制更新为 `2.5MiB`。

### 验证结果

- 已重新运行 `.\gradlew.bat test`。
- 结果：`BUILD SUCCESSFUL in 25s`。
- 结论：后端默认配置、测试覆盖和文档约束已同步到 `2.5MiB`。

## 2026-07-05 启动脚本错误：Docker daemon 未运行时仍输出成功地址

### 复现命令

```powershell
cd D:\campus-trade
.\start.ps1
```

### 错误消息

```text
unable to get image 'mysql:8.4': failed to connect to the docker API at npipe:////./pipe/dockerDesktopLinuxEngine; check if the path is correct and if the daemon is running: open //./pipe/dockerDesktopLinuxEngine: The system cannot find the file specified.
failed to connect to the docker API at npipe:////./pipe/dockerDesktopLinuxEngine; check if the path is correct and if the daemon is running: open //./pipe/dockerDesktopLinuxEngine: The system cannot find the file specified.

CampusTrade 已提交启动命令。
Web 入口：http://localhost:8088
Swagger UI：http://localhost:8080/swagger-ui.html
```

### 根本原因假设

`start.ps1` 只检查了 `docker` 和 `docker compose version`，没有在启动前检查 Docker daemon 是否可用；同时 PowerShell 对 `docker compose up` 这类原生命令的非零退出码不会自动终止脚本，导致启动失败后仍继续执行并输出访问地址。

### 修复尝试

- 在脚本中加入 Docker context 命名管道检查，当前 Docker context 指向的 Windows 命名管道不存在时提前失败。
- 封装 Docker 命令执行结果检查，`docker compose up` 或 `docker compose ps` 非零退出码时停止脚本。
- 增加 `-CheckOnly` 参数，用于只执行启动前检查，不触发镜像拉取和容器启动。

### 验证结果

- 已重新运行 PowerShell AST 语法检查。
- 结果：`start.ps1 PowerShell AST parse OK`。
- 已运行 `.\start.ps1 -CheckOnly`。
- 结果：`Docker 启动前检查通过。`
- 结论：脚本语法有效，启动前检查路径可执行；后续 `docker compose up` 和 `docker compose ps` 已改为显式检查退出码，失败时不会继续输出 Web 和 Swagger 访问地址。

## 2026-07-07 本地运维脚本错误：Windows Docker 命名管道忙碌时输出 Python 堆栈

### 复现命令

```powershell
cd D:\campus-trade
py .\manage.py check
```

### 错误消息

```text
OSError: [WinError 231] 所有的管道范例都在使用中。: '\\\\.\\pipe\\dockerDesktopLinuxEngine'
```

### 根本原因假设

`manage.py` 使用 `Path.exists()` 检查 Docker Desktop 命名管道时，Windows 在管道存在但实例忙碌的情况下抛出 `WinError 231`。该状态说明命名管道路径存在，不应作为“找不到 Docker daemon 命名管道”处理。

### 修复尝试

- 增加命名管道存在性检查函数。
- 将已复现的 `WinError 231` 视为命名管道存在，避免向用户输出 Python 堆栈。

### 验证结果

- 已重新运行 `py -m py_compile .\manage.py`。
- 已重新运行 `py .\manage.py check` 和 `.\start.ps1 -CheckOnly`。
- 结果：均通过，未再输出 Python 堆栈。
- 已运行 `py .\manage.py up --no-build` 和 `.\start.ps1 -NoBuild`。
- 结果：均成功复用现有容器并输出服务状态。
