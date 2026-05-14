# 中间件与架构设计

这个项目是单体应用，但保留了大厂内容系统的关键组件。初学者先把单体写清楚，再理解为什么未来可以拆微服务。

## 1. 为什么不是所有数据都放 MySQL

内容系统的数据类型差异很大：

- 标题、作者、状态、发布时间：结构稳定，适合 MySQL
- 正文、标签、评论：长度变化大，适合 MongoDB
- 搜索：需要分词、相关性排序，适合 Elasticsearch
- 图片和视频：二进制文件大，适合 MinIO 这样的对象存储
- 事件通知：需要削峰和解耦，适合 Kafka

## 2. MySQL

MySQL 存强一致的核心数据：

- `contents`
- `review_tasks`
- `interaction_stats`
- `user_interactions`

代码位置：

- `content/entity/ContentEntity.java`
- `review/entity/ReviewTaskEntity.java`
- `interaction/entity/InteractionStatsEntity.java`
- `interaction/entity/UserInteractionEntity.java`

## 3. MongoDB

MongoDB 存正文和评论：

- `content_bodies`
- `comments`

正文和评论的字段变化更频繁，不一定适合每次都改 MySQL 表结构。

## 4. Elasticsearch

ES 保存内容的搜索快照：

```text
contentId, title, summary, body, tags, status, publishedAt, likeCount...
```

审核通过后，`ContentIndexService.index` 会写入 ES。删除或重新审核时会移除索引，避免未审核内容被搜索到。

## 5. Kafka

Kafka 用来发布事件：

- 内容创建
- 内容提交审核
- 内容审核通过
- 内容删除
- 点赞、收藏、评论变化

本项目先实现事件发布，便于初学者理解“写主流程”和“通知旁路系统”的区别。真实项目会继续写消费者，例如：

- 内容事件消费者：刷新推荐候选池
- 互动事件消费者：刷新 ES 里的互动字段
- 审核事件消费者：通知运营工作台

## 6. MinIO

MinIO 是对象存储，适合放封面、图片、视频。接口是：

```text
POST /api/files
```

返回对象 URL 后，可以把 URL 填到内容的 `coverUrl`。

## 7. 单体项目如何演进

当前单体包结构：

```text
content / review / storage / interaction / recommendation
```

未来可以拆成：

- 内容服务
- 审核服务
- 存储服务
- 互动服务
- 推荐服务

拆分前先保证单体内模块边界清楚。不要一开始就强行微服务，否则初学者容易只学到一堆部署复杂度。

