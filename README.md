# 内容中台单体项目：Content Platform Monolith

这是一个面向初级 Java 开发者学习的大厂内容管理系统练习项目，业务形态参考资讯、短视频、社区图文平台的后台能力，而不是低阶员工管理系统。

项目覆盖内容发布、编辑、删除、AI 审核回调、内容存储、搜索分发、推荐、评论、点赞、收藏。整体是单体应用，但代码按业务模块拆包，便于理解真实公司里从单体演进到微服务前的工程组织方式。

## 技术栈

- 后端：Java 11、Spring Boot 2.7、Spring MVC、Spring Data JPA、Spring Data MongoDB、Spring Kafka、Spring Data Elasticsearch、MinIO SDK
- 前端：React 18、TypeScript、Vite、lucide-react
- 存储与中间件：MySQL、MongoDB、Kafka、MinIO、Elasticsearch
- 工程工具：Maven、Docker Compose、Git

## 业务模块

```text
backend/src/main/java/com/bigtech/contentplatform
  content          内容发布、编辑、删除、查询、索引
  review           AI 审核任务、审核结果回调
  storage          MinIO 文件上传
  interaction      评论、点赞、收藏、互动统计
  recommendation   推荐 feed
  event            Kafka 事件发布
  common/config    通用响应、异常、配置
frontend/src
  App.tsx          内容运营控制台
  api.ts           后端接口封装
  types.ts         TypeScript 类型
```

## 快速启动

1. 启动中间件：

```bash
docker compose up -d
```

2. 启动后端：

```bash
cd backend
mvn spring-boot:run
```

3. 启动前端：

```bash
cd frontend
npm install
npm run dev
```

4. 访问：

- 前端控制台：http://localhost:5173
- 后端接口：http://localhost:8080/api
- MinIO 控制台：http://localhost:9001，账号密码都是 `minioadmin`
- Elasticsearch：http://localhost:9200

## 核心流程

```mermaid
flowchart LR
  A["作者创建内容"] --> B["保存元数据到 MySQL"]
  B --> C["保存正文到 MongoDB"]
  C --> D["提交 AI 审核"]
  D --> E["审核系统回调"]
  E --> F{"是否通过"}
  F -->|"通过"| G["状态改为 APPROVED"]
  G --> H["写入 Elasticsearch"]
  H --> I["进入推荐与搜索"]
  F -->|"拒绝"| J["状态改为 REJECTED"]
  K["点赞/收藏/评论"] --> L["MySQL 统计表"]
  L --> M["Kafka 互动事件"]
```

## 重点接口

- `POST /api/contents`：创建内容，可选择立即提交审核
- `PUT /api/contents/{contentId}`：编辑内容
- `POST /api/contents/{contentId}/submit-review`：提交审核
- `POST /api/reviews/callbacks`：AI 审核回调
- `GET /api/contents`：内容列表，支持状态和关键词
- `GET /api/recommendations/feed`：推荐内容
- `POST /api/contents/{contentId}/likes`：点赞/取消点赞
- `POST /api/contents/{contentId}/favorites`：收藏/取消收藏
- `POST /api/contents/{contentId}/comments`：发表评论
- `GET /api/contents/{contentId}/comments`：游标分页加载评论
- `POST /api/files`：上传文件到 MinIO

## 学习文档

建议按顺序阅读：

1. [从 0 到 1 实操步骤](docs/00-from-zero-to-one.md)
2. [Java 与 Spring Boot 基础语法](docs/01-java-spring-basics.md)
3. [前端 React 与 TypeScript 入门](docs/02-frontend-react-basics.md)
4. [中间件与架构设计](docs/03-architecture-and-middleware.md)
5. [性能与一致性设计](docs/04-performance-and-consistency.md)
6. [Git 到 GitHub 手把手说明](docs/05-git-github-beginner.md)
7. [HTTP 接口示例](docs/api.http)

