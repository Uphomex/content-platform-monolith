# 从 0 到 1 实操步骤

这份文档按初学者能跟着做的顺序讲清楚一个内容中台项目如何落地。你不需要先懂所有框架，先跑起来，再沿着请求链路读代码。

## 1. 先理解项目要解决什么问题

内容平台最核心的是这条链路：

```text
作者发布内容 -> 平台审核 -> 内容入库 -> 搜索/推荐分发 -> 用户评论点赞收藏 -> 互动数据反哺推荐
```

这个项目把不同类型的数据放到不同系统：

- MySQL：内容元数据、状态、作者、互动计数、点赞收藏关系
- MongoDB：内容正文、评论正文，适合半结构化和大文本
- Elasticsearch：面向关键词搜索和推荐候选召回
- Kafka：发布内容事件和互动事件，模拟真实系统里的异步解耦
- MinIO：存图片、视频、封面等文件对象

## 2. 启动依赖服务

项目根目录有 `docker-compose.yml`。第一次启动需要 Docker Desktop 正常运行。

```bash
cd content-platform-monolith
docker compose up -d
```

检查容器：

```bash
docker compose ps
```

如果端口冲突，重点检查 `3306`、`27017`、`9092`、`9000`、`9200`。

## 3. 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端启动后，JPA 会根据实体类自动建表。真实生产项目常用 Flyway/Liquibase 管理数据库版本，本项目为了降低入门门槛使用 `ddl-auto: update`。

## 4. 启动前端

PowerShell 如果禁止执行 `npm.ps1`，可以用 `npm.cmd`：

```bash
cd frontend
npm.cmd install
npm.cmd run dev
```

浏览器打开：

```text
http://localhost:5173
```

## 5. 跑通第一条内容

1. 在前端“内容发布平台”填写标题、摘要、正文和标签。
2. 勾选“立即提交审核”。
3. 点击“保存内容”。
4. 选择刚创建的内容，进入“审核系统”。
5. 点击“发送回调”，模拟 AI 审核系统回调。
6. 内容状态变成 `APPROVED` 后，会进入内容列表、搜索索引和推荐流。

## 6. 代码阅读顺序

建议按请求流读代码：

```text
ContentController
  -> ContentCommandService
  -> ContentRepository / ContentBodyRepository
  -> ReviewService
  -> ContentIndexService
```

互动功能按这个顺序：

```text
InteractionController
  -> InteractionService
  -> UserInteractionRepository
  -> InteractionStatsRepository
```

评论加载按这个顺序：

```text
InteractionController
  -> CommentService
  -> CommentRepository
  -> MongoDB comments collection
```

## 7. 内容发布为什么不是直接上线

真实内容平台不能让作者一提交就分发，因为可能有违法、广告、低质、隐私、版权等风险。本项目的状态流转是：

```text
DRAFT -> PENDING_REVIEW -> APPROVED
                         -> REJECTED
APPROVED -> DRAFT/PENDING_REVIEW，发生在编辑后重新审核
任意非删除状态 -> DELETED
```

代码位置：

- `ContentCommandService.create`
- `ContentCommandService.update`
- `ContentCommandService.submitForReview`
- `ReviewService.handleCallback`

## 8. 为什么列表查询要优化

内容列表页常见问题：

- 每条内容单独查正文，会产生 N+1 查询
- 每条内容单独查点赞评论数，也会产生 N+1 查询
- 深分页会越来越慢
- 关键词搜索用 MySQL `LIKE` 扛不住海量内容

本项目做了几个入门版优化：

- 内容元数据用 MySQL 分页查
- 正文标签用 MongoDB `findAllById` 批量查
- 互动统计用 `findByContentIdIn` 批量查
- 搜索优先走 Elasticsearch
- 评论列表使用 cursor 游标分页，而不是第 10000 页这种深分页

## 9. 下一步练习

- 给内容增加频道字段，例如 `channel=tech/game/news`
- 给评论增加删除接口
- 给审核增加人工复审状态
- 把 Kafka 消费者补齐，让互动事件异步刷新 ES 统计字段
- 把 `ddl-auto: update` 换成 Flyway 脚本
- 给 Controller 写集成测试

