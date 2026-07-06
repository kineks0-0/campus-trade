# CampusTrade 系统设计说明

## 1. 技术方向

工程架构、目录规划、后端包名和前端目录以 [架构规划](./架构规划.md) 为准。

### 后端

- Docker Compose
- Nginx
- Spring Boot
- Kotlin
- Java
- Gradle Kotlin DSL
- Spring Web
- Bean Validation
- Jackson 3 Kotlin
- Spring Security
- JWT
- MyBatis-Plus
- MySQL
- Redis
- springdoc-openapi

### 前端

- Vite
- Vue 3
- TypeScript
- Element Plus
- Pinia
- Vue Router
- Axios

## 2. 工程边界

项目根目录固定为 `D:\campus-trade`。

一级目录固定为：

- `backend`：Spring Boot 后端项目。
- `frontend`：Vue 3 前端项目。
- `infra`：Docker、Nginx、数据库初始化脚本等部署配置。
- `docs`：项目文档。

后端固定标识：

- Gradle `group`：`com.campustrade`
- Gradle `rootProject.name`：`campus-trade-backend`
- 后端源码基础包名：`com.campustrade.campus_trade_backend`
- Spring Boot 启动类：`CampusTradeBackendApplication`
- 后端源码主目录：`backend/campus-trade-backend/src/main/kotlin`
- Java toolchain：`25`
- JVM 目标字节码：`25`

## 3. 最小模块划分

- 用户与鉴权模块
- 商品分类模块
- 商品发布模块
- 商品图片模块
- 商品审核模块
- 商品浏览与搜索模块
- 收藏模块
- 留言模块
- 交易预约模块
- 后台统计模块
- 平台设置模块
- 本地调试模块

## 4. 数据模型边界

最小版本使用以下数据表：

- `users`
- `product_categories`
- `products`
- `product_images`
- `favorites`
- `product_messages`
- `trade_appointments`
- `product_audit_records`
- `platform_settings`

字段、索引、枚举值和实体关系以 [数据库设计](./数据库设计.md) 为准。

## 5. 接口契约边界

最小版本后端接口统一使用 `/api` 作为基础路径。

- 用户端登录后接口通过 `Authorization: Bearer <token>` 传递 JWT。
- 管理端接口统一使用 `/api/admin` 路径前缀。
- 普通用户个人资源接口统一使用 `/api/user` 路径前缀。
- 成功响应统一使用 `code`、`message`、`data` 结构。
- 分页响应统一使用 `records`、`total`、`page`、`size`、`pages` 结构。

接口路径、请求参数、响应结构和权限要求以 [接口设计](./接口设计.md) 为准。

## 6. 异常处理边界

- 成功响应的 `code` 固定为 `0`。
- 错误响应的 `code`、`message` 和 HTTP 状态码以 [异常码设计](./异常码设计.md) 为准。
- 参数校验异常、鉴权异常、权限异常、业务异常和系统异常需要统一映射为标准错误响应。
- 后端日志需要使用稳定消息字符串和低基数字段。
- JWT 原文和用户密码不能写入日志。

当前后端基础设施已落地：

- `ApiResponse<T>`：统一普通响应结构。
- `PageResponse<T>`：统一分页响应结构。
- `ErrorCode`：异常码枚举。
- `BusinessException`：业务异常。
- `GlobalExceptionHandler`：全局异常处理。

当前用户与鉴权能力已落地：

- `POST /api/auth/register`：普通用户注册，密码使用 `PasswordEncoder` 哈希后保存。
- `POST /api/auth/login`：账号密码登录，登录成功返回 JWT 和当前用户信息。
- `GET /api/auth/me`：通过 `Authorization: Bearer <token>` 查询当前登录用户。
- `JwtAuthenticationFilter`：解析请求头中的 JWT 并构建当前登录用户上下文。
- `SecurityConfig`：配置无状态会话、公开接口、OpenAPI 文档路径公开访问、登录后接口保护、`GET /api/products/**` 公开商品浏览与留言查询、`POST /api/products/*/messages` 普通用户角色保护、`/api/admin/**` 管理员角色保护、`/api/user/**` 普通用户角色保护、`POST /api/files/product-images` 普通用户角色保护和 `GET /uploads/products/**` 公开静态资源访问。
- `UserRepository`：当前默认实现为 `MyBatisUserRepository`，通过 MyBatis-Plus 访问 MySQL `users` 表。
- `UserEntity` 和 `UserMapper`：承接 `users` 表字段映射与基础 CRUD 能力。
- `InMemoryUserRepository`：仅保留为普通类，不作为默认 Spring Bean 使用。

当前 OpenAPI 文档能力已落地：

- `springdoc-openapi-starter-webmvc-ui`：自动生成 OpenAPI 文档和 Swagger UI。
- `OpenApiConfig`：配置接口文档基础信息和 JWT Bearer 鉴权方案。
- `/v3/api-docs`：公开访问 OpenAPI JSON。
- `/v3/api-docs.yaml`：公开访问 OpenAPI YAML。
- `/swagger-ui.html`：公开访问 Swagger UI。
- 已实现控制器使用 `@Tag`、`@Operation`、`@SecurityRequirement` 和 `@Parameter` 标注接口分组、说明、鉴权和参数展示。

当前商品分类能力已落地：

- `GET /api/categories`：公开查询启用分类列表，按 `sort_order`、`id` 升序返回。
- `GET /api/admin/categories`：管理员查询全部分类列表。
- `POST /api/admin/categories`：管理员新增分类，默认启用。
- `PUT /api/admin/categories/{categoryId}`：管理员编辑分类名称和排序值。
- `PATCH /api/admin/categories/{categoryId}/enabled`：管理员设置分类启用状态。
- `ProductCategoryEntity` 和 `ProductCategoryMapper`：承接 `product_categories` 表字段映射与基础 CRUD 能力。
- `MyBatisProductCategoryRepository`：通过 MyBatis-Plus 访问 MySQL `product_categories` 表。

当前商品发布能力已落地：

- `POST /api/user/products`：普通用户发布商品，默认进入 `PENDING_REVIEW`。
- 平台设置 `autoApproveProductReview` 开启时，新发布商品会在同一事务内自动流转为 `ON_SHELF`，并写入 `product_audit_records` 审核记录。
- `GET /api/user/products`：普通用户分页查询自己的发布，支持按商品状态筛选。
- `PATCH /api/user/products/{productId}/off-shelf`：普通用户下架自己发布且处于 `ON_SHELF` 状态的商品。
- 发布商品时校验商品分类存在且启用。
- `ProductEntity` 和 `ProductMapper`：承接 `products` 表字段映射与基础 CRUD 能力。
- `ProductImageEntity` 和 `ProductImageMapper`：承接 `product_images` 表字段映射与基础 CRUD 能力。
- `MyBatisProductRepository` 和 `MyBatisProductImageRepository`：通过 MyBatis-Plus 访问 MySQL 商品与商品图片表。

当前商品图片上传能力已落地：

- `POST /api/files/product-images`：普通用户上传商品图片，返回可写入商品发布请求的 `imageUrl`。
- 商品图片扩展名只允许 `jpg`、`png`、`webp`。
- 单个商品图片文件大小不超过 `2.5MiB`。
- 上传文件按 `yyyyMMdd` 日期目录保存到 `campus-trade.upload.product-image.storage-path`。
- 商品图片访问地址统一使用 `campus-trade.upload.product-image.url-prefix`，当前默认值为 `/uploads/products`。
- `ProductImageUploadProperties`：绑定商品图片上传配置。
- `StaticResourceConfig`：将 `/uploads/products/**` 映射到本地上传目录。
- `ProductImageUploadController` 和 `ProductImageUploadService`：承接商品图片上传接口与文件保存逻辑。

当前商品审核能力已落地：

- `GET /api/admin/products/pending-review`：管理员分页查询待审核商品列表。
- `GET /api/admin/products/{productId}`：管理员查询任意状态的后台商品详情。
- `PATCH /api/admin/products/{productId}/approve`：管理员将待审核商品审核通过并流转到 `ON_SHELF`。
- `PATCH /api/admin/products/{productId}/reject`：管理员驳回待审核商品并流转到 `REJECTED`，驳回原因不能为空。
- `PATCH /api/admin/products/{productId}/off-shelf`：管理员下架已上架违规商品并流转到 `OFF_SHELF`，下架原因不能为空。
- 审核通过、审核驳回和管理员下架违规商品都会写入 `product_audit_records`。
- `ProductAuditRecordEntity` 和 `ProductAuditRecordMapper`：承接 `product_audit_records` 表字段映射与基础 CRUD 能力。
- `MyBatisProductAuditRecordRepository`：通过 MyBatis-Plus 写入商品审核记录。
- `AdminProductController` 和 `AdminProductService`：承接管理端商品审核接口与状态流转逻辑。

当前商品浏览与搜索能力已落地：

- `GET /api/products`：公开分页查询 `ON_SHELF` 商品，支持标题关键词、分类、最低价格和最高价格筛选。
- `GET /api/products/{productId}`：公开查询 `ON_SHELF` 商品详情。
- 公开列表只读取已上架商品，非 `ON_SHELF` 商品不会出现在普通浏览范围中。
- 公开详情访问非 `ON_SHELF` 商品时返回 `PRODUCT_NOT_ON_SHELF`。
- `PublicProductController` 和 `PublicProductService`：承接公开商品浏览、搜索和详情组装逻辑。
- `PublicProductListItemResponse` 和 `PublicProductDetailResponse`：承接公开商品列表与详情响应结构。
- `ProductRepository.searchOnShelf` 和 `MyBatisProductRepository`：承接已上架商品搜索查询，继续复用 `products` 与 `product_images` 表。

当前收藏与留言能力已落地：

- `POST /api/user/favorites/{productId}`：普通用户收藏 `ON_SHELF` 商品，重复收藏返回 `PRODUCT_ALREADY_FAVORITED`。
- `DELETE /api/user/favorites/{productId}`：普通用户取消收藏，不存在收藏记录返回 `FAVORITE_NOT_FOUND`。
- `GET /api/user/favorites`：普通用户分页查询自己的收藏商品。
- `GET /api/products/{productId}/messages`：公开分页查询 `ON_SHELF` 商品留言。
- `POST /api/products/{productId}/messages`：普通用户在 `ON_SHELF` 商品下发表留言，空白内容返回 `MESSAGE_CONTENT_REQUIRED`。
- 收藏和留言写入前都会校验商品存在且处于 `ON_SHELF`；非 `ON_SHELF` 商品返回 `PRODUCT_NOT_ON_SHELF`。
- `FavoriteEntity`、`FavoriteMapper`、`MyBatisFavoriteRepository`：承接 `favorites` 表字段映射与收藏 CRUD 能力。
- `ProductMessageEntity`、`ProductMessageMapper`、`MyBatisProductMessageRepository`：承接 `product_messages` 表字段映射与留言 CRUD 能力。
- `FavoriteController`、`FavoriteService`、`ProductMessageController` 和 `ProductMessageService`：承接收藏、取消收藏、我的收藏、留言列表和发表留言业务。

当前交易预约能力已落地：

- `POST /api/user/trade-appointments`：普通用户对 `ON_SHELF` 商品发起交易预约，初始状态为 `PENDING_SELLER_CONFIRMATION`。
- `GET /api/user/trade-appointments`：普通用户分页查询自己作为买家或卖家的交易预约，支持按 `BUYER`、`SELLER` 和交易预约状态筛选。
- `PATCH /api/user/trade-appointments/{appointmentId}/confirm`：卖家将待确认预约流转为 `CONFIRMED`。
- `PATCH /api/user/trade-appointments/{appointmentId}/cancel`：买家或卖家将未完成预约流转为 `CANCELLED`。
- `PATCH /api/user/trade-appointments/{appointmentId}/complete`：卖家将已确认预约流转为 `COMPLETED`，并将商品流转为 `SOLD`。
- 交易完成时，同一商品其他 `PENDING_SELLER_CONFIRMATION` 或 `CONFIRMED` 预约会同步流转为 `CANCELLED`。
- 同一买家对同一商品不能重复发起未完成交易预约。
- 商品发布者不能购买自己发布的商品。
- `TradeAppointmentEntity`、`TradeAppointmentMapper`、`MyBatisTradeAppointmentRepository`：承接 `trade_appointments` 表字段映射、查询和状态更新能力。
- `TradeAppointmentController` 和 `TradeAppointmentService`：承接交易预约创建、查询、确认、取消和完成业务。

当前后台统计与用户管理能力已落地：

- `GET /api/admin/users`：管理员分页查询用户列表，支持按账号或昵称关键词筛选。
- 管理端用户列表返回用户 ID、账号、昵称、角色、发布商品数量和创建时间。
- `GET /api/admin/statistics/overview`：管理员查询商品总数、已上架商品数量、已交易商品数量和用户数量。
- `AdminUserController` 和 `AdminUserService`：承接管理端用户查询业务。
- `AdminStatisticsController` 和 `AdminStatisticsService`：承接后台基础统计业务。
- `UserRepository.findByKeyword`、`UserRepository.countAll`、`ProductRepository.countAll`、`ProductRepository.countByStatus` 和 `ProductRepository.countBySellerIds`：承接后台查询与统计所需的数据读取能力。

当前平台设置能力已落地：

- `GET /api/admin/settings`：管理员查询平台设置。
- `PUT /api/admin/settings`：管理员更新平台设置。
- `platform_settings`：固定使用 `id = 1` 保存平台设置。
- `autoApproveProductReview`：默认关闭；开启后仅影响新发布商品，不处理已有待审核商品。
- `productReviewUpdatedBy`：记录最后开启商品自动审批的管理员 ID，用于自动审批审核记录的 `auditor_id`。
- `AdminSettingsController`、`PlatformSettingsService`、`PlatformSettingsRepository` 和 `MyBatisPlatformSettingsRepository`：承接平台设置接口、权限校验和持久化访问。

当前本地调试能力已落地：

- `campus-trade.debug.enabled`：控制本地调试工具是否启用，默认关闭。
- `campus-trade.debug.admin.*`：配置调试管理员账号、密码和昵称。
- `DebugDataInitializer`：在调试启用且管理员账号不存在时补齐管理员账户，密码通过 `PasswordEncoder` 写入 BCrypt 哈希。
- `GET /api/admin/debug/status`：管理员查询调试工具启用状态和演示数据摘要。
- `POST /api/admin/debug/seed`：管理员幂等创建演示分类、演示用户和演示商品。
- 调试工具关闭时不会创建管理员账户，填充演示数据接口返回 `DEBUG_TOOL_DISABLED`。

当前前端基础能力已落地：

- `frontend/package.json`：定义前端包名 `campus-trade-frontend`，提供 `dev`、`build` 和 `preview` 脚本。
- `frontend/vite.config.ts`：配置 `@` 指向 `frontend/src`，本地开发端口为 `5173`，并将 `/api` 与 `/uploads` 代理到 `http://localhost:8080`。
- `src/api/http.ts`：统一 Axios 请求封装，自动读取本地 JWT 并写入 `Authorization: Bearer <token>`，同时解包后端 `ApiResponse<T>`。
- `src/stores/auth.ts`：通过 Pinia 管理 JWT、当前用户、登录、注册、当前用户加载和退出登录。
- `src/router/index.ts`：定义公开页面、普通用户页面和管理端页面路由，并通过 `requiresAuth` 与 `roles` 控制访问。
- `src/layouts/MainLayout.vue`：承接全站导航、角色入口和退出登录。
- `src/views/public`：承接登录、注册、商品列表和商品详情页面。
- `src/views/user`：承接发布商品、我的发布、我的收藏和我的交易页面。
- `src/views/admin`：承接后台统计、商品审核、分类管理、用户管理、平台设置和调试面板页面。

当前基础设施部署配置已落地：

- `manage.py`：作为项目根目录本地 Docker 运维统一入口，负责检查 Docker Compose 与 Docker context、创建 `infra/.env`、启动容器编排、查看 Compose 状态、导出 MySQL/Redis/商品上传文件、清理数据卷并重建容器。
- `start.ps1`：作为兼容包装入口，保留 `-Build`、`-NoBuild`、`-CheckOnly`、`-ImageTag`、`-BackendImageTag` 和 `-WebImageTag` 参数，并转发到 `manage.py`，不再直接实现 Docker 启动逻辑。
- `infra/docker-compose.yml`：编排 `mysql`、`redis`、`backend` 和 `web` 服务；后端和前端镜像分别通过 `CAMPUS_TRADE_BACKEND_IMAGE_TAG` 与 `CAMPUS_TRADE_WEB_IMAGE_TAG` 设置 tag。
- `infra/.env.example`：提供 Compose 端口、前后端镜像 tag、MySQL 账号密码、JWT 密钥、商品图片大小限制和本地调试工具的环境变量模板。
- `backend/campus-trade-backend/Dockerfile`：通过 Gradle Wrapper 构建 Spring Boot 可执行 Jar，使用 BuildKit cache mount 复用 Gradle 缓存，并在 Eclipse Temurin Java 25 JRE 镜像中运行；镜像版本信息只作为 `org.opencontainers.image.version` 元数据写入，不在 Dockerfile 中声明镜像 tag。
- `backend/campus-trade-backend/src/main/resources/application-docker.yaml`：定义 docker profile 下的 MySQL 服务名、容器内上传目录和 JWT 环境变量默认值。
- `infra/nginx/Dockerfile`：通过 Node 24 Alpine 构建前端静态资源，并复制到 Nginx Alpine 镜像。
- `infra/nginx/nginx.conf`：承接前端 History 路由回退，并将 `/api/` 与 `/uploads/` 反向代理到 `backend:8080`。
- `mysql` 服务使用 `infra/mysql/init.sql` 初始化最小版本数据表。
- `redis` 服务当前作为基础设施服务编排，业务缓存接入后再补充后端 Redis 访问代码。

当前 Docker 镜像版本边界：

- 后端 Gradle `version` 和前端 `package.json` 的 `version` 只表示各自项目版本。
- Docker 镜像 tag 是部署版本，统一由 `CAMPUS_TRADE_BACKEND_IMAGE_TAG` 和 `CAMPUS_TRADE_WEB_IMAGE_TAG` 控制，不从后端或前端项目版本自动派生。
- 本地开发默认 tag 为 `local`；验收和发布 tag 使用 `v{major}.{minor}.{patch}-{env}[-b{buildNo}|-commit-{gitSha}|-{variant}]`，环境标识仅允许 `dev`、`test`、`qa`、`uat`、`pre`、`prod`。
- 生产和验收部署禁止使用 `latest`；同一个已发布 tag 不允许覆盖，代码变更后必须递增构建号、Git hash 或修订号。

当前本地容器运维边界：

- `manage.py check` 检查 Docker CLI、Docker Compose、Docker context 和镜像 tag 配置，并展开 Compose 镜像列表。
- `manage.py up` 启动本地 Compose 服务；默认不强制重建镜像，需要重建时使用 `--build`，需要禁止构建时使用 `--no-build`。
- `manage.py export` 导出 MySQL `campus_trade` 数据库、Redis `/data` 目录和后端 `/data/uploads/products` 商品上传目录，输出到 `backups/yyyyMMdd-HHmmss/`。
- `manage.py reset-data --yes` 删除 Compose 容器与数据卷，并使用现有镜像启动干净环境。
- `manage.py reset-stack --yes` 删除 Compose 容器与数据卷，并重新构建镜像后启动干净环境。
- 重置类命令均不保留 MySQL、Redis 和商品上传文件数据卷，且必须显式传入 `--yes`。
- `backups/` 是本地导出目录，不进入 Git。

## 7. 核心状态边界

### 商品状态

商品状态描述商品是否允许展示、交易或继续流转。

- 待审核
- 已上架
- 已驳回
- 已下架
- 已交易

### 交易预约状态

交易预约状态描述买卖双方围绕一次交易预约的进度。

- 待卖家确认
- 已确认
- 已取消
- 已完成

## 8. 状态流转边界

### 商品状态流转

- 新发布商品默认进入待审核状态。
- 平台自动审批开启时，新发布商品可以在发布事务内自动进入已上架状态，并写入审核记录。
- 待审核商品只能由管理员处理为已上架或已驳回。
- 已上架商品可以由商品发布者下架，也可以由管理员下架。
- 已上架商品在交易完成后进入已交易状态。
- 已驳回、已下架、已交易在最小版本中作为当前流程终点，不继续回到已上架状态。

### 交易预约状态流转

- 新交易预约只能由普通用户对已上架商品发起，初始状态为待卖家确认。
- 待卖家确认只能流转到已确认或已取消。
- 已确认只能流转到已取消或已完成。
- 已取消和已完成在最小版本中作为当前流程终点。
- 交易预约完成时，商品状态同步变为已交易。
- 商品进入已交易状态后，同一商品未完成的其他交易预约需要同步取消。

## 9. 设计约束

- 商品状态与交易预约状态必须分开维护。
- 普通用户不能操作管理员审核接口。
- 未审核、已驳回、已下架、已交易的商品不能被普通买家发起新的交易预约。
- 后端接口需要进行参数校验和统一异常处理。
- Kotlin 对外暴露的后端函数必须声明显式返回类型。
- Kotlin 禁止使用 `Any` 作为业务类型兜底。
- Java 禁止使用 `Object` 作为业务类型兜底。

## 10. 权限控制边界

### 未登录用户

- 可以访问登录页和注册页。
- 可以查看已上架商品列表。
- 可以查看已上架商品详情。
- 可以访问商品图片静态资源 `/uploads/products/**`。
- 可以访问接口文档 `/swagger-ui.html`、`/v3/api-docs` 和 `/v3/api-docs.yaml`。
- 不能执行收藏、留言、发布商品和交易预约操作。

### 普通用户

- 可以执行商品发布、收藏、留言和交易预约相关操作。
- 可以上传商品图片。
- 只能管理自己发布的商品。
- 只能处理与自己相关的交易预约。
- 不能访问商品审核、分类管理、用户管理和后台数据统计能力。

### 管理员

- 可以执行商品审核、商品驳回、违规商品下架、分类管理、用户查看、平台设置和后台数据统计操作。
- 不作为普通交易用户参与商品发布、收藏、留言和交易预约流程。

## 11. 后续维护规则

当代码实现引入新接口、改变数据流、改变权限模型或改变核心状态流转时，需要同步更新本文档。

本地环境、启动命令、构建命令和部署边界以 [本地开发与部署方式](./本地开发与部署方式.md) 为准。
