# recipe_db 数据库表结构文档

> 数据库版本：MySQL 8.0.44 | 字符集：utf8mb4 | 生成时间：2026-03-29

---

## 目录

1. [users 用户表](#1-users-用户表)
2. [recipes 菜谱主表](#2-recipes-菜谱主表)
3. [recipe_steps 菜谱步骤表](#3-recipe_steps-菜谱步骤表)
4. [ingredients 食材字典表](#4-ingredients-食材字典表)
5. [recipe_ingredients 菜谱食材关联表](#5-recipe_ingredients-菜谱食材关联表)
6. [recipe_ai_analysis AI营养分析记录表](#6-recipe_ai_analysis-ai营养分析记录表)
7. [posts 社区动态表](#7-posts-社区动态表)
8. [post_images 动态图片表](#8-post_images-动态图片表)
9. [comments 通用评论表](#9-comments-通用评论表)
10. [likes 通用点赞表](#10-likes-通用点赞表)
11. [user_favorites 用户收藏表](#11-user_favorites-用户收藏表)
12. [user_pantry 用户冰箱库存表](#12-user_pantry-用户冰箱库存表)

---

## 1. users 用户表

| 字段 | 格式 | 说明 |
|------|------|------|
| `id` | bigint, NOT NULL, AUTO_INCREMENT | 用户主键 ID |
| `username` | varchar(50), NOT NULL | 用户名（唯一） |
| `email` | varchar(100), NOT NULL | 邮箱（唯一） |
| `password_hash` | varchar(255), NOT NULL | BCrypt 加密后的密码 |
| `avatar_url` | varchar(512), NULL | 头像 URL（MinIO 地址） |
| `nickname` | varchar(50), NULL | 昵称 |
| `bio` | varchar(255), NULL | 个人简介 |
| `role` | varchar(20), NULL, DEFAULT 'USER' | 角色：`USER` / `ADMIN` |
| `created_at` | datetime, NULL, DEFAULT CURRENT_TIMESTAMP | 注册时间 |
| `updated_at` | datetime, NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE | 最后更新时间 |

**索引：** `PRIMARY KEY (id)` | `UNIQUE uk_username (username)` | `UNIQUE uk_email (email)`

---

## 2. recipes 菜谱主表

| 字段 | 格式 | 说明 |
|------|------|------|
| `id` | bigint, NOT NULL, AUTO_INCREMENT | 菜谱 ID |
| `title` | varchar(200), NOT NULL | 菜谱标题 |
| `description` | text, NULL | 菜谱简介 |
| `instructions` | text, NULL | 烹饪说明（整体文本，可选） |
| `cover_image_url` | varchar(512), NULL | 封面图 URL |
| `video_url` | varchar(512), NULL | 视频教程链接 |
| `difficulty` | varchar(20), NULL, DEFAULT 'Medium' | 难度：`Easy` / `Medium` / `Hard` |
| `cooking_time` | int, NULL, DEFAULT 30 | 预计烹饪时间（分钟） |
| `category` | varchar(50), NULL | 菜系分类（如：川菜、甜点） |
| `area` | varchar(50), NULL | 地区标签 |
| `source_origin` | varchar(50), NULL, DEFAULT 'system' | 数据来源：`system` / `mealdb` / `user_upload` |
| `source_id` | varchar(100), NULL | 外部来源的原始 ID |
| `author_id` | bigint, NULL | 发布者用户 ID（系统导入时为 NULL） |
| `view_count` | int, NULL, DEFAULT 0 | 浏览量 |
| `like_count` | int, NULL, DEFAULT 0 | 点赞数 |
| `favorite_count` | int, NULL, DEFAULT 0 | 收藏数 |
| `created_at` | datetime, NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| `updated_at` | datetime, NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE | 最后更新时间 |

**索引：** `PRIMARY KEY (id)` | `idx_author (author_id)` | `idx_source (source_origin, source_id)` | `idx_category (category)`

---

## 3. recipe_steps 菜谱步骤表

| 字段 | 格式 | 说明 |
|------|------|------|
| `id` | bigint, NOT NULL, AUTO_INCREMENT | 步骤 ID |
| `recipe_id` | bigint, NOT NULL | 关联菜谱 ID（外键 → recipes.id，级联删除） |
| `step_order` | int, NOT NULL | 步骤序号（1, 2, 3...） |
| `content` | text, NOT NULL | 步骤文字描述 |
| `image_url` | varchar(512), NULL | 该步骤配图（可选） |

**索引：** `PRIMARY KEY (id)` | `idx_recipe_id (recipe_id)`

---

## 4. ingredients 食材字典表

| 字段 | 格式 | 说明 |
|------|------|------|
| `id` | bigint, NOT NULL, AUTO_INCREMENT | 食材 ID |
| `name` | varchar(100), NOT NULL | 食材名称（如：鸡蛋），唯一 |
| `image_url` | varchar(512), NULL | 食材图片 URL |
| `category` | varchar(50), NULL | 食材分类（如：蔬菜 / 肉类） |
| `created_at` | datetime, NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |

**索引：** `PRIMARY KEY (id)` | `UNIQUE uk_name (name)`

---

## 5. recipe_ingredients 菜谱食材关联表

| 字段 | 格式 | 说明 |
|------|------|------|
| `id` | bigint, NOT NULL, AUTO_INCREMENT | 关联记录 ID |
| `recipe_id` | bigint, NOT NULL | 菜谱 ID（外键 → recipes.id，级联删除） |
| `ingredient_id` | bigint, NOT NULL | 食材 ID（外键 → ingredients.id，限制删除） |
| `amount` | varchar(100), NULL | 用量（如：2个、500g） |
| `note` | varchar(255), NULL | 备注（如：切碎） |

**索引：** `PRIMARY KEY (id)` | `idx_recipe (recipe_id)` | `idx_ingredient (ingredient_id)`

---

## 6. recipe_ai_analysis AI营养分析记录表

| 字段 | 格式 | 说明 |
|------|------|------|
| `id` | bigint, NOT NULL, AUTO_INCREMENT | 分析记录 ID |
| `recipe_id` | bigint, NOT NULL | 菜谱 ID（外键 → recipes.id，级联删除，唯一） |
| `calories` | int, NULL | 热量（kcal） |
| `protein` | varchar(50), NULL | 蛋白质含量 |
| `fat` | varchar(50), NULL | 脂肪含量 |
| `carbs` | varchar(50), NULL | 碳水化合物含量 |
| `health_tips` | text, NULL | 健康建议（AI 生成文本） |
| `suitable_for` | text, NULL | 适宜人群（AI 生成文本） |
| `created_at` | datetime, NULL, DEFAULT CURRENT_TIMESTAMP | 分析生成时间 |

**索引：** `PRIMARY KEY (id)` | `UNIQUE uk_recipe (recipe_id)`

---

## 7. posts 社区动态表

| 字段 | 格式 | 说明 |
|------|------|------|
| `id` | bigint, NOT NULL, AUTO_INCREMENT | 动态 ID |
| `user_id` | bigint, NOT NULL | 发布者用户 ID（外键 → users.id，级联删除） |
| `related_recipe_id` | bigint, NULL | 关联菜谱 ID（可选，表示参照该菜谱制作） |
| `title` | varchar(100), NOT NULL | 动态标题 |
| `content` | text, NULL | 动态文字内容 |
| `view_count` | int, NULL, DEFAULT 0 | 浏览量 |
| `like_count` | int, NULL, DEFAULT 0 | 点赞数 |
| `created_at` | datetime, NULL, DEFAULT CURRENT_TIMESTAMP | 发布时间 |

**索引：** `PRIMARY KEY (id)` | `idx_user_posts (user_id)`

---

## 8. post_images 动态图片表

| 字段 | 格式 | 说明 |
|------|------|------|
| `id` | bigint, NOT NULL, AUTO_INCREMENT | 图片记录 ID |
| `post_id` | bigint, NOT NULL | 所属动态 ID（外键 → posts.id，级联删除） |
| `image_url` | varchar(512), NOT NULL | 图片 MinIO 地址 |
| `sort_order` | int, NULL, DEFAULT 0 | 显示顺序（升序排列） |

**索引：** `PRIMARY KEY (id)` | `idx_post (post_id)`

---

## 9. comments 通用评论表

| 字段 | 格式 | 说明 |
|------|------|------|
| `id` | bigint, NOT NULL, AUTO_INCREMENT | 评论 ID |
| `user_id` | bigint, NOT NULL | 评论者用户 ID（外键 → users.id，级联删除） |
| `content` | varchar(500), NOT NULL | 评论内容 |
| `recipe_id` | bigint, NULL | 关联菜谱 ID（二选一，外键 → recipes.id，级联删除） |
| `post_id` | bigint, NULL | 关联动态 ID（二选一，外键 → posts.id，级联删除） |
| `created_at` | datetime, NULL, DEFAULT CURRENT_TIMESTAMP | 评论时间 |

> `recipe_id` 与 `post_id` 二者只填其一，分别对应菜谱评论和动态评论。

**索引：** `PRIMARY KEY (id)` | `idx_recipe_comment (recipe_id)` | `idx_post_comment (post_id)` | `fk_c_user (user_id)`

---

## 10. likes 通用点赞表

| 字段 | 格式 | 说明 |
|------|------|------|
| `id` | bigint, NOT NULL, AUTO_INCREMENT | 点赞记录 ID |
| `user_id` | bigint, NOT NULL | 点赞用户 ID |
| `recipe_id` | bigint, NULL | 被点赞菜谱 ID（二选一） |
| `post_id` | bigint, NULL | 被点赞动态 ID（二选一） |
| `created_at` | datetime, NULL, DEFAULT CURRENT_TIMESTAMP | 点赞时间 |

> `recipe_id` 与 `post_id` 二者只填其一，通过联合唯一索引防止重复点赞。

**索引：** `PRIMARY KEY (id)` | `UNIQUE uk_like_recipe (user_id, recipe_id)` | `UNIQUE uk_like_post (user_id, post_id)`

---

## 11. user_favorites 用户收藏表

| 字段 | 格式 | 说明 |
|------|------|------|
| `id` | bigint, NOT NULL, AUTO_INCREMENT | 收藏记录 ID |
| `user_id` | bigint, NOT NULL | 用户 ID（外键 → users.id，级联删除） |
| `recipe_id` | bigint, NOT NULL | 收藏的菜谱 ID（外键 → recipes.id，级联删除） |
| `created_at` | datetime, NULL, DEFAULT CURRENT_TIMESTAMP | 收藏时间 |

**索引：** `PRIMARY KEY (id)` | `UNIQUE uk_user_recipe (user_id, recipe_id)` | `fk_uf_recipe (recipe_id)`

---

## 12. user_pantry 用户冰箱库存表

| 字段 | 格式 | 说明 |
|------|------|------|
| `id` | bigint, NOT NULL, AUTO_INCREMENT | 库存记录 ID |
| `user_id` | bigint, NOT NULL | 用户 ID（外键 → users.id，级联删除） |
| `ingredient_id` | bigint, NOT NULL | 食材 ID（外键 → ingredients.id，限制删除） |
| `quantity` | varchar(50), NULL | 拥有数量（如：3个、500g） |
| `expire_date` | date, NULL | 过期日期（用于到期提醒） |
| `created_at` | datetime, NULL, DEFAULT CURRENT_TIMESTAMP | 添加时间 |

**索引：** `PRIMARY KEY (id)` | `idx_user (user_id)` | `fk_up_ingredient (ingredient_id)`

---

## 表关系概览

| 关联 | 类型 | 说明 |
|------|------|------|
| recipes → users | 多对一 | `author_id` 指向发布用户 |
| recipe_steps → recipes | 多对一 | 每个菜谱拥有多个步骤 |
| recipe_ingredients → recipes | 多对一 | 每个菜谱拥有多种食材 |
| recipe_ingredients → ingredients | 多对一 | 食材字典复用 |
| recipe_ai_analysis → recipes | 一对一 | 每个菜谱最多一条 AI 分析 |
| posts → users | 多对一 | 每篇动态属于一个用户 |
| post_images → posts | 多对一 | 每篇动态可含多张图片 |
| comments → users / recipes / posts | 多对一 | 通用评论，关联菜谱或动态 |
| likes → users / recipes / posts | 多对一 | 通用点赞，关联菜谱或动态 |
| user_favorites → users / recipes | 多对多（中间表） | 用户收藏菜谱 |
| user_pantry → users / ingredients | 多对多（中间表） | 用户冰箱食材库存 |
