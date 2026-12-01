# Recipe Backend 接口文档

**版本：** v1.0
**基础地址：** `http://{host}:{port}`
**更新时间：** 2026-03-26

---

## 目录

- [概述](#概述)
- [认证说明](#认证说明)
- [通用响应格式](#通用响应格式)
- [接口列表](#接口列表)
  - [1. 认证模块 `/api/auth`](#1-认证模块-apiauth)
  - [2. 用户模块 `/api/users`](#2-用户模块-apiusers)
  - [3. 菜谱模块 `/api/recipes`](#3-菜谱模块-apirecipes)
  - [4. 食材模块 `/api/ingredients`](#4-食材模块-apiingredients)
  - [5. 帖子模块 `/api/posts`](#5-帖子模块-apiposts)
  - [6. 评论模块 `/api/comments`](#6-评论模块-apicomments)
  - [7. 点赞模块 `/api/likes`](#7-点赞模块-apilikes)
  - [8. 收藏模块 `/api/favorites`](#8-收藏模块-apifavorites)
  - [9. 食材库模块 `/api/pantry`](#9-食材库模块-apipantry)
  - [10. 智能厨房模块 `/api/smart-kitchen`](#10-智能厨房模块-apismart-kitchen)
  - [11. AI 分析模块 `/api/ai`](#11-ai-分析模块-apiai)
  - [12. 文件上传模块 `/api/files`](#12-文件上传模块-apifiles)
- [数据模型](#数据模型)

---

## 概述

本项目是基于 Spring Boot 3 开发的菜谱社区后端服务，主要功能包括：

- 用户注册登录与资料管理
- 菜谱浏览、搜索与收藏
- 社区帖子发布与互动（评论、点赞）
- 虚拟食材库（冰箱）管理
- 基于食材的智能菜谱推荐
- Google Gemini AI 菜谱营养分析
- 图片上传（MinIO 对象存储）

**技术栈：**

| 组件 | 技术 |
|------|------|
| 框架 | Spring Boot 3 |
| 数据库 | MySQL + MyBatis |
| 认证 | JWT (Bearer Token) |
| 文件存储 | MinIO (S3 兼容) |
| AI 服务 | Google Gemini API |
| 分页 | PageHelper |

---

## 认证说明

除部分公开接口外，其余接口均需在请求头中携带 JWT Token。

**请求头格式：**

```
Authorization: Bearer <token>
```

**获取 Token：** 调用登录或注册接口后，从响应的 `token` 字段获取。

**权限规则总览：**

| 访问级别 | 接口范围 |
|----------|----------|
| 无需认证 | `POST /api/auth/**`、`GET /api/recipes/**`、`GET /api/ingredients/**`、`GET /api/posts/**`、`GET /api/comments/**` |
| 需要认证 | 其余所有 POST、PUT、DELETE 操作及部分 GET 操作 |

---

## 通用响应格式

### 分页响应结构

```json
{
  "total": 100,
  "list": [...],
  "pageNum": 1,
  "pageSize": 10
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| total | Long | 总记录数 |
| list | Array | 当前页数据 |
| pageNum | int | 当前页码 |
| pageSize | int | 每页条数 |

---

## 接口列表

---

## 1. 认证模块 `/api/auth`

### 1.1 用户注册

- **接口地址：** `POST /api/auth/register`
- **认证要求：** 无
- **描述：** 注册新用户账号，注册成功后直接返回 JWT Token。

**请求体（JSON）：**

```json
{
  "username": "string",
  "password": "string",
  "email": "string"
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| username | String | 是 | 用户名 |
| password | String | 是 | 密码 |
| email | String | 是 | 邮箱 |

**响应体（JSON）：**

```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

---

### 1.2 用户登录

- **接口地址：** `POST /api/auth/login`
- **认证要求：** 无
- **描述：** 使用用户名和密码登录，成功后返回 JWT Token。

**请求体（JSON）：**

```json
{
  "username": "string",
  "password": "string"
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| username | String | 是 | 用户名 |
| password | String | 是 | 密码 |

**响应体（JSON）：**

```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

---

## 2. 用户模块 `/api/users`

### 2.1 获取当前用户信息

- **接口地址：** `GET /api/users/me`
- **认证要求：** 需要
- **描述：** 获取当前登录用户的个人资料。

**请求参数：** 无

**响应体（JSON）：**

```json
{
  "id": 1,
  "username": "string",
  "nickname": "string",
  "avatarUrl": "string",
  "bio": "string"
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 用户 ID |
| username | String | 用户名 |
| nickname | String | 昵称 |
| avatarUrl | String | 头像 URL |
| bio | String | 个人简介 |

---

### 2.2 获取指定用户信息

- **接口地址：** `GET /api/users/{id}`
- **认证要求：** 无
- **描述：** 获取指定用户的公开资料。

**路径参数：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | Long | 是 | 用户 ID |

**响应体（JSON）：**

```json
{
  "id": 1,
  "username": "string",
  "nickname": "string",
  "avatarUrl": "string",
  "bio": "string"
}
```

---

### 2.3 更新个人资料

- **接口地址：** `PUT /api/users/profile`
- **认证要求：** 需要
- **描述：** 更新当前用户的昵称、头像和个人简介。

**请求体（JSON）：**

```json
{
  "nickname": "string",
  "avatarUrl": "string",
  "bio": "string"
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| nickname | String | 否 | 昵称 |
| avatarUrl | String | 否 | 头像 URL |
| bio | String | 否 | 个人简介 |

**响应体（JSON）：**

```json
"资料更新成功"
```

---

### 2.4 修改密码

- **接口地址：** `PUT /api/users/password`
- **认证要求：** 需要
- **描述：** 修改当前用户的登录密码。

**请求体（JSON）：**

```json
{
  "oldPassword": "string",
  "newPassword": "string"
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| oldPassword | String | 是 | 旧密码 |
| newPassword | String | 是 | 新密码 |

**响应体（JSON）：**

```json
"密码修改成功"
```

---

## 3. 菜谱模块 `/api/recipes`

### 3.1 获取菜谱列表

- **接口地址：** `GET /api/recipes`
- **认证要求：** 无
- **描述：** 分页获取所有菜谱列表。

**查询参数：**

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| page | int | 否 | 1 | 页码 |
| size | int | 否 | 10 | 每页条数 |

**响应体（JSON）：**

```json
{
  "total": 1000,
  "list": [
    {
      "id": 1,
      "title": "string",
      "description": "string",
      "coverImageUrl": "string",
      "difficulty": "string",
      "cookingTime": 30,
      "category": "string",
      "viewCount": 100,
      "likeCount": 50
    }
  ],
  "pageNum": 1,
  "pageSize": 10
}
```

---

### 3.2 获取菜谱详情

- **接口地址：** `GET /api/recipes/{id}`
- **认证要求：** 无
- **描述：** 获取指定菜谱的详细信息，包含食材列表和烹饪步骤。

**路径参数：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | Long | 是 | 菜谱 ID |

**响应体（JSON）：**

```json
{
  "id": 1,
  "title": "string",
  "description": "string",
  "coverImageUrl": "string",
  "difficulty": "string",
  "cookingTime": 30,
  "category": "string",
  "viewCount": 100,
  "likeCount": 50,
  "videoUrl": "string",
  "instructions": "string",
  "area": "string",
  "steps": [
    {
      "stepOrder": "1",
      "content": "string",
      "imageUrl": "string"
    }
  ],
  "ingredients": [
    {
      "name": "string",
      "amount": "string",
      "note": "string"
    }
  ]
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 菜谱 ID |
| title | String | 菜谱名称 |
| description | String | 菜谱描述 |
| coverImageUrl | String | 封面图片 URL |
| difficulty | String | 难度等级 |
| cookingTime | int | 烹饪时长（分钟） |
| category | String | 菜品分类 |
| viewCount | int | 浏览次数 |
| likeCount | int | 点赞数 |
| videoUrl | String | 视频 URL |
| instructions | String | 烹饪说明（原始文本） |
| area | String | 菜系/地区 |
| steps | Array | 烹饪步骤列表 |
| ingredients | Array | 食材列表 |

---

### 3.3 获取所有分类

- **接口地址：** `GET /api/recipes/allcategories`
- **认证要求：** 无
- **描述：** 获取系统中所有可用的菜谱分类。

**请求参数：** 无

**响应体（JSON）：**

```json
["烘焙", "甜点", "川菜", "粤菜", "家常菜"]
```

---

### 3.4 按分类筛选菜谱

- **接口地址：** `GET /api/recipes/categories`
- **认证要求：** 无
- **描述：** 按一个或多个分类获取菜谱列表。

**查询参数：**

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| categories | List\<String\> | 是 | - | 分类名称列表，可多选 |
| page | int | 否 | 1 | 页码 |
| size | int | 否 | 10 | 每页条数 |

**请求示例：**

```
GET /api/recipes/categories?categories=烘焙&categories=甜点&page=1&size=10
```

**响应体（JSON）：** 同 [3.1 菜谱列表](#31-获取菜谱列表) 格式

---

### 3.5 获取随机菜谱

- **接口地址：** `GET /api/recipes/random`
- **认证要求：** 无
- **描述：** 随机获取菜谱，适用于"发现"功能。

**查询参数：**

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| page | int | 否 | 1 | 页码 |
| size | int | 否 | 10 | 每页条数 |

**响应体（JSON）：** 同 [3.1 菜谱列表](#31-获取菜谱列表) 格式

---

### 3.6 关键词搜索菜谱

- **接口地址：** `GET /api/recipes/search/{keyword}`
- **认证要求：** 无
- **描述：** 按关键词搜索菜谱（搜索范围：标题、描述等）。

**路径参数：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| keyword | String | 是 | 搜索关键词 |

**查询参数：**

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| page | int | 否 | 1 | 页码 |
| size | int | 否 | 10 | 每页条数 |

**请求示例：**

```
GET /api/recipes/search/红烧肉?page=1&size=10
```

**响应体（JSON）：** 同 [3.1 菜谱列表](#31-获取菜谱列表) 格式

---

### 3.7 按食材搜索菜谱

- **接口地址：** `GET /api/recipes/byingredients`
- **认证要求：** 无
- **描述：** 根据提供的食材 ID 列表查找包含这些食材的菜谱。

**查询参数：**

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| ingredientIds | List\<Long\> | 是 | - | 食材 ID 列表 |
| page | int | 否 | 1 | 页码 |
| size | int | 否 | 10 | 每页条数 |

**请求示例：**

```
GET /api/recipes/byingredients?ingredientIds=1&ingredientIds=3&ingredientIds=5
```

**响应体（JSON）：** 同 [3.1 菜谱列表](#31-获取菜谱列表) 格式

---

### 3.8 获取热门菜谱

- **接口地址：** `GET /api/recipes/popular`
- **认证要求：** 无
- **描述：** 获取按浏览量/点赞数排序的热门菜谱。

**查询参数：**

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| page | int | 否 | 1 | 页码 |
| size | int | 否 | 10 | 每页条数 |

**响应体（JSON）：** 同 [3.1 菜谱列表](#31-获取菜谱列表) 格式

---

## 4. 食材模块 `/api/ingredients`

### 4.1 搜索食材

- **接口地址：** `GET /api/ingredients/search`
- **认证要求：** 无
- **描述：** 按名称搜索食材，支持模糊匹配。

**查询参数：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| ingredientName | String | 是 | 食材名称（支持模糊搜索） |

**请求示例：**

```
GET /api/ingredients/search?ingredientName=番茄
```

**响应体（JSON）：**

```json
[
  {
    "id": 1,
    "name": "番茄",
    "category": "蔬菜",
    "imageUrl": "string"
  }
]
```

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 食材 ID |
| name | String | 食材名称 |
| category | String | 食材分类 |
| imageUrl | String | 食材图片 URL |

---

### 4.2 获取所有食材

- **接口地址：** `GET /api/ingredients/allingredients`
- **认证要求：** 无
- **描述：** 获取系统中所有可用的食材列表。

**请求参数：** 无

**响应体（JSON）：**

```json
[
  {
    "id": 1,
    "name": "番茄",
    "category": "蔬菜",
    "imageUrl": "string"
  }
]
```

---

## 5. 帖子模块 `/api/posts`

### 5.1 发布帖子

- **接口地址：** `POST /api/posts/createPost`
- **认证要求：** 需要
- **描述：** 发布新帖子，可以关联菜谱并附带图片。

**请求体（JSON）：**

```json
{
  "title": "string",
  "content": "string",
  "relatedRecipeId": 123,
  "imageUrls": [
    "http://example.com/image1.jpg",
    "http://example.com/image2.jpg"
  ]
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| title | String | 是 | 帖子标题 |
| content | String | 是 | 帖子内容 |
| relatedRecipeId | Long | 否 | 关联菜谱 ID |
| imageUrls | List\<String\> | 否 | 图片 URL 列表 |

**响应体（JSON）：**

```json
{
  "message": "Post created successfully"
}
```

---

### 5.2 获取帖子列表

- **接口地址：** `GET /api/posts`
- **认证要求：** 无
- **描述：** 分页获取所有帖子列表。

**查询参数：**

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| page | int | 否 | 1 | 页码 |
| size | int | 否 | 10 | 每页条数 |

**响应体（JSON）：**

```json
{
  "total": 200,
  "list": [
    {
      "id": 1,
      "title": "string",
      "content": "string",
      "likeCount": 10,
      "viewCount": 50,
      "createdAt": "2026-03-26T00:00:00",
      "relatedRecipeId": 123,
      "author": {
        "id": 1,
        "username": "string",
        "nickname": "string",
        "avatarUrl": "string"
      },
      "imageUrls": ["http://example.com/image1.jpg"],
      "isLiked": false
    }
  ],
  "pageNum": 1,
  "pageSize": 10
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 帖子 ID |
| title | String | 帖子标题 |
| content | String | 帖子内容 |
| likeCount | int | 点赞数 |
| viewCount | int | 浏览数 |
| createdAt | DateTime | 发布时间 |
| relatedRecipeId | Long | 关联菜谱 ID |
| author | Object | 作者信息 |
| imageUrls | List\<String\> | 图片 URL 列表 |
| isLiked | boolean | 当前用户是否已点赞（未登录为 false） |

---

### 5.3 获取帖子详情

- **接口地址：** `GET /api/posts/{id}`
- **认证要求：** 无
- **描述：** 获取指定帖子的详细信息。

**路径参数：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | Long | 是 | 帖子 ID |

**响应体（JSON）：** 同 [5.2 帖子列表](#52-获取帖子列表) 中的单条帖子结构

---

### 5.4 搜索帖子

- **接口地址：** `GET /api/posts/searchpost`
- **认证要求：** 无
- **描述：** 按关键词搜索帖子（搜索范围：标题、用户名）。

**查询参数：**

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| keyword | String | 是 | - | 搜索关键词 |
| page | int | 否 | 1 | 页码 |
| size | int | 否 | 10 | 每页条数 |

**响应体（JSON）：** 同 [5.2 帖子列表](#52-获取帖子列表) 格式

---

### 5.5 获取我的帖子

- **接口地址：** `GET /api/posts/myposts`
- **认证要求：** 需要
- **描述：** 获取当前登录用户发布的所有帖子。

**查询参数：**

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| page | int | 否 | 1 | 页码 |
| size | int | 否 | 10 | 每页条数 |

**响应体（JSON）：** 同 [5.2 帖子列表](#52-获取帖子列表) 格式

---

### 5.6 更新帖子

- **接口地址：** `PUT /api/posts/{id}`
- **认证要求：** 需要（仅帖子作者可操作）
- **描述：** 更新帖子的标题和内容。

**路径参数：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | Long | 是 | 帖子 ID |

**请求体（JSON）：**

```json
{
  "title": "string",
  "content": "string"
}
```

**响应体（JSON）：**

```json
{
  "message": "帖子更新成功"
}
```

---

### 5.7 删除帖子

- **接口地址：** `DELETE /api/posts/post/{id}`
- **认证要求：** 需要（仅帖子作者可操作）
- **描述：** 删除指定帖子。

**路径参数：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | Long | 是 | 帖子 ID |

**响应体（JSON）：**

```json
{
  "message": "Post deleted successfully"
}
```

---

## 6. 评论模块 `/api/comments`

> 评论支持关联到**帖子**或**菜谱**，通过 `type` 参数区分。

### 6.1 发布评论

- **接口地址：** `POST /api/comments`
- **认证要求：** 需要
- **描述：** 在帖子或菜谱下发布评论。`postId` 和 `recipeId` 二选一填写。

**请求体（JSON）：**

```json
{
  "content": "string",
  "postId": 1,
  "recipeId": null
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| content | String | 是 | 评论内容 |
| postId | Long | 条件必填 | 帖子 ID（评论帖子时填写） |
| recipeId | Long | 条件必填 | 菜谱 ID（评论菜谱时填写） |

**响应体（JSON）：**

```json
"评论发布成功"
```

---

### 6.2 获取评论列表

- **接口地址：** `GET /api/comments`
- **认证要求：** 无
- **描述：** 获取指定帖子或菜谱的评论列表。

**查询参数：**

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| type | String | 是 | - | 目标类型：`POST` 或 `RECIPE` |
| id | Long | 是 | - | 目标 ID（帖子 ID 或菜谱 ID） |
| page | int | 否 | 1 | 页码 |
| size | int | 否 | 20 | 每页条数 |

**请求示例：**

```
GET /api/comments?type=POST&id=1&page=1&size=20
GET /api/comments?type=RECIPE&id=123&page=1&size=20
```

**响应体（JSON）：**

```json
{
  "total": 15,
  "list": [
    {
      "id": 1,
      "content": "这道菜真的很好吃！",
      "createdAt": "2026-03-26T12:00:00",
      "author": {
        "id": 1,
        "username": "string",
        "nickname": "string",
        "avatarUrl": "string"
      }
    }
  ],
  "pageNum": 1,
  "pageSize": 20
}
```

---

### 6.3 删除评论

- **接口地址：** `DELETE /api/comments/{id}`
- **认证要求：** 需要（仅评论作者可操作）
- **描述：** 删除指定评论。

**路径参数：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | Long | 是 | 评论 ID |

**响应体（JSON）：**

```json
"评论已删除"
```

---

## 7. 点赞模块 `/api/likes`

> 当前仅支持对**帖子**进行点赞。

### 7.1 切换帖子点赞状态

- **接口地址：** `POST /api/likes/post/toggle`
- **认证要求：** 需要
- **描述：** 对指定帖子进行点赞或取消点赞（幂等操作）。

**查询参数：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| postId | Long | 是 | 帖子 ID |

**请求示例：**

```
POST /api/likes/post/toggle?postId=1
```

**响应体（JSON）：**

```json
{
  "isLiked": true
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| isLiked | boolean | 操作后的点赞状态：`true` 表示已点赞，`false` 表示已取消 |

---

### 7.2 查询帖子点赞状态

- **接口地址：** `GET /api/likes/post/{postId}`
- **认证要求：** 需要
- **描述：** 查询当前用户是否已对指定帖子点赞。

**路径参数：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| postId | Long | 是 | 帖子 ID |

**响应体（JSON）：**

```json
{
  "isLiked": true
}
```

---

## 8. 收藏模块 `/api/favorites`

> 收藏功能仅针对**菜谱**。

### 8.1 切换菜谱收藏状态

- **接口地址：** `POST /api/favorites/toggle`
- **认证要求：** 需要
- **描述：** 收藏或取消收藏指定菜谱（幂等操作）。

**查询参数：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| recipeId | Long | 是 | 菜谱 ID |

**请求示例：**

```
POST /api/favorites/toggle?recipeId=123
```

**响应体（JSON）：**

```json
{
  "isFavorite": true
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| isFavorite | boolean | 操作后的收藏状态：`true` 表示已收藏，`false` 表示已取消 |

---

### 8.2 获取我的收藏列表

- **接口地址：** `GET /api/favorites`
- **认证要求：** 需要
- **描述：** 获取当前用户收藏的所有菜谱。

**查询参数：**

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| page | int | 否 | 1 | 页码 |
| size | int | 否 | 10 | 每页条数 |

**响应体（JSON）：** 同 [3.1 菜谱列表](#31-获取菜谱列表) 格式

---

### 8.3 查询菜谱收藏状态

- **接口地址：** `GET /api/favorites/check`
- **认证要求：** 需要
- **描述：** 查询当前用户是否已收藏指定菜谱。

**查询参数：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| recipeId | Long | 是 | 菜谱 ID |

**响应体（JSON）：**

```json
{
  "isFavorite": true
}
```

---

## 9. 食材库模块 `/api/pantry`

> 用户可以管理自己的虚拟食材库（冰箱），记录食材名称、数量和保质期。

### 9.1 获取我的食材库

- **接口地址：** `GET /api/pantry`
- **认证要求：** 需要
- **描述：** 获取当前用户食材库中的所有食材。

**请求参数：** 无

**响应体（JSON）：**

```json
[
  {
    "id": 1,
    "quantity": "2 cups",
    "expireDate": "2026-04-30",
    "ingredientId": 5,
    "ingredientName": "面粉",
    "ingredientImage": "http://example.com/flour.jpg",
    "ingredientCategory": "粮食"
  }
]
```

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 食材库记录 ID |
| quantity | String | 数量（如 "2 cups", "500g"） |
| expireDate | Date | 保质期（格式：yyyy-MM-dd） |
| ingredientId | Long | 食材 ID |
| ingredientName | String | 食材名称 |
| ingredientImage | String | 食材图片 URL |
| ingredientCategory | String | 食材分类 |

---

### 9.2 添加食材到食材库

- **接口地址：** `POST /api/pantry`
- **认证要求：** 需要
- **描述：** 将指定食材添加到当前用户的食材库。

**查询参数：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| ingredientId | Long | 是 | 食材 ID |
| quantity | String | 是 | 数量（如 "2 cups"、"500g"） |
| expiration | Date | 否 | 保质期，格式 `yyyy-MM-dd` |

**请求示例：**

```
POST /api/pantry?ingredientId=5&quantity=500g&expiration=2026-04-30
```

**响应体（JSON）：**

```json
{
  "success": true
}
```

---

### 9.3 从食材库删除食材

- **接口地址：** `DELETE /api/pantry/{ingredientId}`
- **认证要求：** 需要
- **描述：** 将指定食材从当前用户的食材库中移除。

**路径参数：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| ingredientId | Long | 是 | 食材 ID |

**响应体（JSON）：**

```json
{
  "success": true
}
```

---

## 10. 智能厨房模块 `/api/smart-kitchen`

> AI 驱动的菜谱推荐引擎，根据用户食材库或指定食材推荐合适菜谱。

### 10.1 基于食材库推荐菜谱

- **接口地址：** `GET /api/smart-kitchen/recommend-by-pantry`
- **认证要求：** 需要
- **描述：** 根据当前用户食材库中的食材自动推荐菜谱。

**请求参数：** 无

**响应体（JSON）：**

```json
[
  {
    "id": 123,
    "title": "string",
    "description": "string",
    "coverImageUrl": "string",
    "difficulty": "string",
    "cookingTime": 30,
    "category": "string",
    "viewCount": 100,
    "likeCount": 50
  }
]
```

---

### 10.2 基于指定食材推荐菜谱

- **接口地址：** `POST /api/smart-kitchen/recommend-by-ids`
- **认证要求：** 需要
- **描述：** 根据手动选择的食材 ID 列表推荐菜谱。

**请求体（JSON）：**

```json
[1, 2, 3, 5]
```

*请求体为食材 ID 的数组。*

**响应体（JSON）：** 同 [10.1](#101-基于食材库推荐菜谱) 格式

---

## 11. AI 分析模块 `/api/ai`

> 使用 Google Gemini API 对菜谱进行智能营养分析。

### 11.1 菜谱营养分析

- **接口地址：** `POST /api/ai/analyze`
- **认证要求：** 需要
- **描述：** 对指定菜谱进行 AI 营养分析，返回热量、蛋白质、脂肪、碳水等信息及健康建议。若已有缓存分析结果则直接返回，否则调用 Gemini API 生成。

**查询参数：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| recipeId | Long | 是 | 菜谱 ID |

**请求示例：**

```
POST /api/ai/analyze?recipeId=123
```

**响应体（JSON）：**

```json
{
  "id": 1,
  "recipeId": 123,
  "calories": 500,
  "protein": "20g",
  "fat": "15g",
  "carbs": "60g",
  "suitableFor": "减脂、增肌",
  "createdAt": "2026-03-26T00:00:00",
  "healthTips": "富含维生素和矿物质，建议搭配蔬菜食用..."
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 分析记录 ID |
| recipeId | Long | 菜谱 ID |
| calories | int | 热量（kcal） |
| protein | String | 蛋白质含量 |
| fat | String | 脂肪含量 |
| carbs | String | 碳水化合物含量 |
| suitableFor | String | 适合人群 |
| createdAt | DateTime | 分析生成时间 |
| healthTips | String | AI 健康建议 |

---

## 12. 文件上传模块 `/api/files`

> 文件存储基于 MinIO 对象存储，返回可访问的文件 URL 或路径。

### 12.1 上传图片

- **接口地址：** `POST /api/files/upload`
- **认证要求：** 需要
- **描述：** 上传图片文件，返回文件在 MinIO 中的访问路径，可用于头像更新或帖子图片。

**请求格式：** `multipart/form-data`

**请求参数：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| file | MultipartFile | 是 | 图片文件 |

**文件限制：**

| 限制项 | 说明 |
|--------|------|
| 支持格式 | `jpg`、`jpeg`、`png`、`webp` |
| 最大大小 | 10MB |

**响应体（纯文本）：**

```
"abc123-filename.jpg"
```

*返回上传后的文件名（MinIO 存储路径），前端需拼接 MinIO 基础地址构造完整 URL。*

---

## 数据模型

### 菜谱 (Recipe)

```json
{
  "id": "Long - 菜谱 ID",
  "title": "String - 菜谱名称",
  "description": "String - 描述",
  "coverImageUrl": "String - 封面图片 URL",
  "difficulty": "String - 难度等级",
  "cookingTime": "int - 烹饪时长（分钟）",
  "category": "String - 菜品分类",
  "area": "String - 菜系/地区",
  "viewCount": "int - 浏览次数",
  "likeCount": "int - 点赞数",
  "videoUrl": "String - 视频 URL",
  "instructions": "String - 烹饪说明",
  "steps": "List<RecipeStep> - 步骤列表",
  "ingredients": "List<RecipeIngredient> - 食材列表"
}
```

### 烹饪步骤 (RecipeStep)

```json
{
  "stepOrder": "String - 步骤序号",
  "content": "String - 步骤说明",
  "imageUrl": "String - 步骤图片 URL"
}
```

### 菜谱食材 (RecipeIngredient)

```json
{
  "name": "String - 食材名称",
  "amount": "String - 用量",
  "note": "String - 备注"
}
```

### 用户 (User)

```json
{
  "id": "Long - 用户 ID",
  "username": "String - 用户名",
  "nickname": "String - 昵称",
  "avatarUrl": "String - 头像 URL",
  "bio": "String - 个人简介"
}
```

### 帖子 (Post)

```json
{
  "id": "Long - 帖子 ID",
  "title": "String - 标题",
  "content": "String - 内容",
  "likeCount": "int - 点赞数",
  "viewCount": "int - 浏览数",
  "createdAt": "DateTime - 发布时间",
  "relatedRecipeId": "Long - 关联菜谱 ID",
  "author": "UserDto - 作者信息",
  "imageUrls": "List<String> - 图片 URL 列表",
  "isLiked": "boolean - 当前用户是否已点赞"
}
```

### 食材 (Ingredient)

```json
{
  "id": "Long - 食材 ID",
  "name": "String - 食材名称",
  "category": "String - 分类",
  "imageUrl": "String - 图片 URL"
}
```

### 食材库条目 (PantryItem)

```json
{
  "id": "Long - 记录 ID",
  "quantity": "String - 数量",
  "expireDate": "Date - 保质期",
  "ingredientId": "Long - 食材 ID",
  "ingredientName": "String - 食材名称",
  "ingredientImage": "String - 食材图片",
  "ingredientCategory": "String - 食材分类"
}
```

---

*本文档由代码自动分析生成，生成时间：2026-03-26*
