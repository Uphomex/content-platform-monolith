# Java 与 Spring Boot 基础语法

这份文档结合项目代码解释初级 Java 开发者必须掌握的语法和 Spring Boot 概念。

## 1. 包和类

Java 用 `package` 组织代码：

```java
package com.bigtech.contentplatform.content.controller;
```

项目里的包名有明确分层：

- `controller`：接收 HTTP 请求
- `service`：写业务逻辑
- `repository`：访问数据库
- `entity`：MySQL 表对象
- `document`：MongoDB 或 Elasticsearch 文档对象
- `dto`：前后端传输对象

## 2. 字段、Getter、Setter

实体类通常有私有字段：

```java
private Long id;
private String title;
```

外部通过 Getter/Setter 访问：

```java
public String getTitle() {
    return title;
}

public void setTitle(String title) {
    this.title = title;
}
```

这样做的好处是后续可以在 Setter 里加校验，也符合很多 Java 框架的反射习惯。

## 3. 注解

注解是 Spring Boot 最常见的语法：

```java
@RestController
@RequestMapping("/api/contents")
public class ContentController {
}
```

常用注解：

- `@RestController`：这个类提供 REST API
- `@Service`：这个类写业务逻辑
- `@Repository`：这个类访问数据库，Spring Data 接口通常不需要手写
- `@Entity`：这个类对应 MySQL 表
- `@Document`：这个类对应 MongoDB 或 Elasticsearch 文档
- `@Autowired`：旧式依赖注入，本项目使用构造方法注入
- `@Transactional`：方法要放在数据库事务里执行
- `@Valid`：触发参数校验

## 4. 枚举

内容状态用枚举表达：

```java
public enum ContentStatus {
    DRAFT,
    PENDING_REVIEW,
    APPROVED,
    REJECTED,
    OFFLINE,
    DELETED
}
```

好处是避免字符串乱写，例如有人写成 `approve`、`APPROVE`、`approved`。

## 5. Controller 是入口

`ContentController.create` 接收前端 JSON：

```java
@PostMapping
public ApiResponse<ContentDetailResponse> create(@Valid @RequestBody CreateContentRequest request) {
    ContentEntity content = commandService.create(request);
    return ApiResponse.ok(contentMapper.toDetail(content));
}
```

你需要理解：

- `@PostMapping` 表示 POST 请求
- `@RequestBody` 把 JSON 转成 Java 对象
- `@Valid` 校验 `@NotBlank`、`@NotNull` 等规则
- `ApiResponse.ok` 统一返回格式

## 6. Service 写业务

Controller 不应该写复杂业务。业务放在 Service：

```java
@Service
public class ContentCommandService {
    public ContentEntity create(CreateContentRequest request) {
        // 保存内容、保存正文、提交审核
    }
}
```

这样做有三个好处：

- Controller 保持薄
- 业务逻辑可以被多个接口复用
- 单元测试更容易写

## 7. Repository 访问数据库

Spring Data JPA 可以通过方法名生成 SQL：

```java
Optional<ContentEntity> findByIdAndDeletedAtIsNull(Long id);
```

这句话的意思是：

```sql
select * from contents where id = ? and deleted_at is null
```

MongoDB 也类似：

```java
Optional<ContentBodyDocument> findByContentId(Long contentId);
```

## 8. 事务

互动统计里使用事务：

```java
@Transactional
public InteractionStatsResponse toggle(Long contentId, Long userId, InteractionType type) {
}
```

点赞时要同时做两件事：

- 插入或删除用户点赞记录
- 修改内容点赞计数

如果只有第一步成功，第二步失败，数据就不一致。事务能保证同一个数据库里的操作一起成功或一起失败。

注意：MySQL 和 MongoDB 默认不是同一个事务资源。本项目评论先写 MongoDB，再更新 MySQL 统计，是教学项目的简化实现。真实系统会用本地消息表、补偿任务或事件驱动保证最终一致。

## 9. 异常处理

业务异常统一抛：

```java
throw new BusinessException("content not found");
```

`GlobalExceptionHandler` 会把异常转成统一 JSON：

```json
{
  "success": false,
  "message": "content not found",
  "data": null
}
```

## 10. 初学者必须会调试的地方

- Controller 是否收到请求：看浏览器 Network 和后端日志
- DTO 字段名是否和前端 JSON 一致
- Service 里状态流转是否符合预期
- Repository 方法名是否拼错
- 数据库连接配置是否正确
- Docker 容器端口是否被占用

