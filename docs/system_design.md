# CampusTrade 系统设计说明

## 1. 技术方向

工程架构、目录规划、后端包名和前端目录以 [架构规划](./架构规划.md) 为准。

### 后端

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

- Vue 3
- TypeScript
- Element Plus
- Pinia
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
- `SecurityConfig`：配置无状态会话、公开接口、OpenAPI 文档路径公开访问、登录后接口保护、`/api/admin/**` 管理员角色保护、`/api/user/**` 普通用户角色保护、`POST /api/files/product-images` 普通用户角色保护和 `GET /uploads/products/**` 公开静态资源访问。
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

- `POST /api/user/products`：普通用户发布商品，新商品固定进入 `PENDING_REVIEW`。
- `GET /api/user/products`：普通用户分页查询自己的发布，支持按商品状态筛选。
- `PATCH /api/user/products/{productId}/off-shelf`：普通用户下架自己发布且处于 `ON_SHELF` 状态的商品。
- 发布商品时校验商品分类存在且启用。
- `ProductEntity` 和 `ProductMapper`：承接 `products` 表字段映射与基础 CRUD 能力。
- `ProductImageEntity` 和 `ProductImageMapper`：承接 `product_images` 表字段映射与基础 CRUD 能力。
- `MyBatisProductRepository` 和 `MyBatisProductImageRepository`：通过 MyBatis-Plus 访问 MySQL 商品与商品图片表。

当前商品图片上传能力已落地：

- `POST /api/files/product-images`：普通用户上传商品图片，返回可写入商品发布请求的 `imageUrl`。
- 商品图片扩展名只允许 `jpg`、`png`、`webp`。
- 单个商品图片文件大小不超过 `5MiB`。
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

- 新发布商品只能进入待审核状态。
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

- 可以执行商品审核、商品驳回、违规商品下架、分类管理、用户查看和后台数据统计操作。
- 不作为普通交易用户参与商品发布、收藏、留言和交易预约流程。

## 11. 后续维护规则

当代码实现引入新接口、改变数据流、改变权限模型或改变核心状态流转时，需要同步更新本文档。

本地环境、启动命令、构建命令和部署边界以 [本地开发与部署方式](./本地开发与部署方式.md) 为准。
