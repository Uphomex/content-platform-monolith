# 性能与一致性设计

这个项目的核心挑战是海量内容存储检索，以及实时互动数据一致性。

## 1. 内容列表性能

列表页不能这样写：

```text
查 20 条内容
每条内容查一次正文
每条内容查一次点赞数
每条内容查一次评论数
```

这会变成 N+1 查询。本项目在 `ContentQueryService.mapEntities` 中批量加载：

- `bodyRepository.findAllById(...)`
- `interactionService.batchStats(...)`

## 2. 评论加载性能

评论不用普通页码深分页：

```text
GET /comments?page=10000
```

深分页越往后越慢。本项目使用游标：

```text
GET /api/contents/{contentId}/comments?cursor=2026-05-14T08:00:00Z&size=10
```

游标分页的条件是：

```text
contentId = ? and createdAt < cursor order by createdAt desc limit 10
```

MongoDB 索引：

```java
@CompoundIndex(name = "idx_comment_content_cursor", def = "{'contentId': 1, 'createdAt': -1}")
```

## 3. 搜索性能

关键词搜索不依赖 MySQL `LIKE`，而是使用 Elasticsearch：

```java
QueryBuilders.multiMatchQuery(keyword, "title", "summary", "body", "tags")
```

MySQL 负责准确状态和元数据，ES 负责搜索召回。这叫读模型和写模型分离。

## 4. 互动一致性

点赞/收藏有两个数据：

- 明细表：某个用户是否点赞了某条内容
- 统计表：某条内容总点赞数

本项目做法：

- `user_interactions` 建唯一约束，保证同一用户不会重复点赞同一内容
- `interaction_stats` 用悲观锁更新计数
- 更新完成后发布 Kafka 事件

核心代码：

```text
InteractionService.toggle
InteractionStatsRepository.lockByContentId
```

## 5. MySQL + MongoDB 的最终一致性

发表评论时：

1. 评论正文写 MongoDB
2. 评论数写 MySQL
3. 发布 Kafka 事件

这不是严格分布式事务。真实高并发系统常用：

- 本地消息表
- 定时补偿任务
- Kafka 消费幂等
- 对账任务
- Redis 计数后异步落库

本项目先用清晰的同步流程帮助初学者理解业务，再在文档里说明真实项目如何演进。

## 6. 可继续优化的点

- 内容详情加缓存，例如 Redis
- 热门内容统计先写 Redis，再批量落 MySQL
- ES 索引更新改成 Kafka 消费者异步处理
- 评论区增加楼中楼分页
- 图片上传增加文件类型白名单和大小限制
- 审核回调增加签名算法，而不是简单 secret

