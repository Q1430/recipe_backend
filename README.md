# 🍳 Recipe Backend — 智能菜谱与美食社区后端服务

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-ED8B00?style=flat-square&logo=openjdk&logoColor=white" alt="Java 21" />
  <img src="https://img.shields.io/badge/Spring%20Boot-3.5-6DB33F?style=flat-square&logo=springboot&logoColor=white" alt="Spring Boot 3.5" />
  <img src="https://img.shields.io/badge/MyBatis-3.0.5-DC382D?style=flat-square" alt="MyBatis" />
  <img src="https://img.shields.io/badge/MySQL-8.0-4479A1?style=flat-square&logo=mysql&logoColor=white" alt="MySQL 8.0" />
  <img src="https://img.shields.io/badge/MinIO-8.5.7-C72E49?style=flat-square&logo=minio&logoColor=white" alt="MinIO" />
  <img src="https://img.shields.io/badge/AI-Google%20Gemini%202.5%20Flash-4285F4?style=flat-square&logo=google&logoColor=white" alt="Google Gemini" />
  <img src="https://img.shields.io/badge/Auth-JWT-000000?style=flat-square&logo=jsonwebtokens&logoColor=white" alt="JWT" />
</p>

基于 **Spring Boot 3 + MyBatis + MySQL + MinIO + Google Gemini AI** 构建的智能菜谱与美食社区后端服务。提供菜谱检索、虚拟冰箱食材管理、智能菜谱推荐、AI 营养成分分析及社区互动等完整 RESTful API。

---

## ✨ 核心功能

- **🔐 用户与安全认证**
  - 基于 Spring Security + JWT 的无状态身份认证，密码采用 BCrypt 加密存储。
  - 支持用户注册、登录、查看/修改个人资料及修改密码。
- **📖 菜谱探索与管理**
  - 支持菜谱分页浏览、多分类筛选、关键词模糊搜索、热门榜单（按点赞/浏览量排序）及随机推荐。
  - 菜谱详情包含完整食材用量清单、分步图文步骤，并采用数据库原子自增统计浏览量。
- **🧊 虚拟冰箱与智能厨房**
  - **虚拟食材库（Pantry）**：记录用户家中现有食材、数量及保质期。
  - **智能推荐（Smart Kitchen）**：支持基于冰箱现有库存或用户临时勾选的食材列表，按食材匹配数量自动推荐最合适的菜谱。
- **🤖 AI 菜谱营养分析**
  - 集成 **Google Gemini 2.5 Flash** 模型，根据菜谱名称与食材清单自动分析热量（kcal）、蛋白质、脂肪、碳水化合物，并生成健康建议与适宜人群。
  - 内置 **数据库结果缓存机制**：同一菜谱首次分析后自动持久化至 `recipe_ai_analysis` 表，后续请求直接命中缓存，降低 API 成本并实现毫秒级响应。
- **💬 美食社区与互动**
  - 支持发布多图动态并关联参考菜谱，提供动态分页流、搜索、编辑、删除与“我的动态”查询。
  - 支持菜谱/动态通用评论、动态点赞切换（唯一索引防重）以及菜谱收藏夹管理。
- **☁️ 对象存储服务**
  - 集成 MinIO 对象存储服务用于用户头像与社区图片上传，支持自动创建 Bucket 及内外网分离的 `public-endpoint` 访问地址配置。

---

## 🛠️ 技术栈

| 分类 | 技术 / 组件 | 版本 | 说明 |
| :--- | :--- | :--- | :--- |
| 开发语言 | Java | 21 | LTS 版本 |
| 核心框架 | Spring Boot | 3.5.9-SNAPSHOT | Web / Security / Actuator |
| 持久层 | MyBatis + PageHelper | 3.0.5 / 1.4.7 | ORM 映射与物理分页 |
| 数据库 | MySQL | 8.0+ | 业务数据与 AI 分析缓存存储 |
| 认证鉴权 | Spring Security + JJWT | 0.11.5 | 无状态 JWT（HS256）认证 |
| 对象存储 | MinIO | 8.5.7 | S3 兼容图片/文件存储 |
| AI 集成 | Google Gemini API + OkHttp + Gson | 4.12.0 / 2.11.0 | `gemini-2.5-flash` 营养分析 |
| 工具库 | Lombok | 1.18.30 | 简化模板代码 |
| 构建工具 | Maven (含 Maven Wrapper) | - | 项目构建与依赖管理 |

---

## 📁 项目结构

```text
recipe_backend/
├── src/main/
│   ├── java/com/recipe/recipe_backend/
│   │   ├── config/          # Spring Security、JWT 过滤器、CORS、MinIO 配置
│   │   ├── controller/      # 12 个业务模块 RESTful API 控制器
│   │   ├── dto/             # 请求/响应数据传输对象
│   │   ├── entity/          # 数据库表实体类及 MyBatis Example
│   │   ├── mapper/          # MyBatis Mapper 接口
│   │   ├── service/         # 核心业务逻辑（含 GeminiService、SmartKitchenService 等）
│   │   ├── utils/           # 全局异常处理、统一返回封装、安全上下文工具
│   │   └── RecipeBackendApplication.java
│   └── resources/
│       ├── mappers/         # MyBatis XML 映射文件
│       ├── application.yml                # 主配置（默认激活 local 环境）
│       ├── application-local.yml.template # 本地环境配置模板
│       ├── application-prod.yml           # 生产环境配置示例
│       └── generatorConfig.xml            # MyBatis Generator 代码生成配置
├── API_Documentation.md                   # 完整 RESTful API 接口文档
├── recipe_db_schema.md                    # 数据库表结构与关系说明文档
├── recipe_db.txt                          # MySQL 建表 SQL 脚本
├── RecipeBackend.postman_collection.json  # Postman 接口测试集合
└── pom.xml
```

---

## 🗄️ 数据库设计概览

项目共包含 **12 张核心数据表**（字符集 `utf8mb4`），完整字段与索引说明请参阅 [recipe_db_schema.md](./recipe_db_schema.md)，建表语句见 [recipe_db.txt](./recipe_db.txt)。

| 所属模块 | 数据表 | 说明 |
| :--- | :--- | :--- |
| 用户模块 | `users` | 用户账号、加密密码、头像、昵称、角色 |
| 菜谱核心 | `recipes`、`recipe_steps`、`ingredients`、`recipe_ingredients` | 菜谱主表、制作步骤、食材字典与菜谱-食材关联 |
| 智能厨房与 AI | `user_pantry`、`recipe_ai_analysis` | 用户冰箱库存（含保质期）与 AI 营养分析缓存 |
| 社区互动 | `posts`、`post_images`、`comments`、`likes`、`user_favorites` | 社区动态、多图附件、通用评论、防重点赞与菜谱收藏 |

---

## 🚀 快速开始

### 1. 环境要求

- **JDK 21** 及以上
- **MySQL 8.0+**
- **MinIO** 对象存储服务
- **Google Gemini API Key**（用于 AI 营养分析功能）
- Maven 3.8+（或直接使用项目内置的 `./mvnw` / `mvnw.cmd`）

### 2. 克隆仓库

```bash
git clone https://github.com/Q1430/recipe_backend.git
cd recipe_backend
```

### 3. 初始化数据库

在 MySQL 中创建数据库并导入表结构：

```sql
CREATE DATABASE recipe_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

```bash
mysql -u root -p recipe_db < recipe_db.txt
```

### 4. 配置本地环境

复制配置模板并填写你自己的数据库、MinIO 与 Gemini API 配置：

```bash
# Linux / macOS
cp src/main/resources/application-local.yml.template src/main/resources/application-local.yml

# Windows (PowerShell)
Copy-Item src/main/resources/application-local.yml.template src/main/resources/application-local.yml
```

编辑 `src/main/resources/application-local.yml`（该文件已加入 `.gitignore`，不会被提交到仓库）：

```yaml
server:
  port: 8080

spring:
  servlet:
    multipart:
      max-file-size: 100MB
      max-request-size: 100MB
  datasource:
    url: jdbc:mysql://localhost:3306/recipe_db?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: YOUR_DB_USERNAME
    password: YOUR_DB_PASSWORD
    driver-class-name: com.mysql.cj.jdbc.Driver
  minio:
    endpoint: http://localhost:9000
    # 可选：若 MinIO 位于内网而客户端需通过公网/域名访问，可配置此项
    public-endpoint: http://localhost:9000
    access-key: YOUR_MINIO_ACCESS_KEY
    secret-key: YOUR_MINIO_SECRET_KEY
    bucket-name: recipe-avatar

ai:
  gemini:
    api-key: "YOUR_GEMINI_API_KEY"

# JWT 密钥（必填，至少 256 位 Base64 编码字符串）与过期时间（毫秒，默认 24 小时）
jwt:
  secret-key: "YOUR_BASE64_ENCODED_JWT_SECRET_KEY"
  expiration-ms: 86400000
```

> **提示**：请确保 MinIO 中的目标 Bucket（默认 `recipe-avatar`）配置了公有读（Public Read）策略，以便前端直接加载返回的头像和动态图片 URL。

### 5. 启动应用

```bash
# Linux / macOS
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

服务默认启动在 `http://localhost:8080`。

---

## 📡 API 接口概览

### 认证方式

除公开查询接口外，需在 HTTP 请求头中携带 Bearer Token：

```http
Authorization: Bearer <your_jwt_token>
```

- **无需认证接口**：`/api/auth/**`、`GET /api/recipes/**`、`GET /api/ingredients/**`、`GET /api/posts/**`、`GET /api/comments/**`
- **需要认证接口**：其余所有写入（POST / PUT / DELETE）操作及用户私有资源查询

### 模块路由速览

| 模块 | 基础路径 | 核心接口 |
| :--- | :--- | :--- |
| 认证 | `/api/auth` | `POST /register` 注册、`POST /login` 登录 |
| 用户 | `/api/users` | `GET /me` 当前用户、`GET /{id}` 用户资料、`PUT /profile` 修改资料、`PUT /password` 修改密码 |
| 菜谱 | `/api/recipes` | `GET /` 分页、`GET /{id}` 详情、`GET /allcategories` 分类、`GET /categories` 多分类筛选、`GET /random` 随机、`GET /popular` 热门、`GET /search/{keyword}` 搜索、`GET /byingredients` 按食材查询 |
| 食材 | `/api/ingredients` | `GET /search` 模糊搜索、`GET /allingredients` 全部食材 |
| 虚拟冰箱 | `/api/pantry` | `GET /` 库存列表、`POST /` 添加食材、`DELETE /{ingredientId}` 移除食材 |
| 智能厨房 | `/api/smart-kitchen` | `GET /recommend-by-pantry` 按冰箱推荐、`POST /recommend-by-ids` 按自选食材推荐 |
| AI 分析 | `/api/ai` | `POST /analyze?recipeId={id}` 获取/生成菜谱营养分析 |
| 社区动态 | `/api/posts` | `GET /` 列表、`GET /{id}` 详情、`POST /createpost` 发布、`PUT /{id}` 编辑、`DELETE /post/{id}` 删除、`GET /searchpost` 搜索、`GET /myposts` 我的动态 |
| 评论 | `/api/comments` | `GET /` 评论列表、`POST /` 发表评论、`DELETE /{id}` 删除评论 |
| 点赞 | `/api/likes` | `POST /post/toggle` 点赞/取消点赞、`GET /post/{postId}` 点赞状态 |
| 收藏 | `/api/favorites` | `POST /toggle` 收藏/取消收藏、`GET /` 我的收藏、`GET /check` 检查收藏状态 |
| 文件上传 | `/api/files` | `POST /upload` 上传图片至 MinIO 并返回访问 URL |

> 📄 详细请求参数、响应示例与字段说明请查看 [API_Documentation.md](./API_Documentation.md)。  
> 🧪 可直接将 [RecipeBackend.postman_collection.json](./RecipeBackend.postman_collection.json) 导入 Postman / Apifox 进行接口调试。

---

## 📦 打包与生产部署

1. 打包可执行 JAR：

```bash
./mvnw clean package -DskipTests
```

2. 使用生产配置启动（推荐通过环境变量或外部配置文件注入敏感密钥）：

```bash
java -jar target/recipe_backend-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

> **安全建议**：部署至生产环境前，请务必替换 `application-prod.yml` 中的数据库密码、MinIO 密钥、Gemini API Key 及自定义 JWT 密钥，并在 `SecurityConfig` 中按需收敛 CORS 允许的源域名。

---

## 📄 开源协议

本项目仅供学习与交流使用，你可以根据需要自行添加 [MIT License](./LICENSE) 或其他开源协议。
