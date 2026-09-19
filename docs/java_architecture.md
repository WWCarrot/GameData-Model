# GameInsight Java 架构

## 目标与完成状态

GameInsight 是面向 Java 后端实习作品集的游戏数据分析与个性化推荐平台。原 Python 服务已被 Spring Boot 3.5.9 完整替代；游戏浏览、用户体系、推荐、统计、后台管理、缓存、测试和部署配置均已实现。

## 技术选型

| 层次 | 技术 | 作用 |
| --- | --- | --- |
| 应用 | Java 21、Spring Boot 3.5.9 | REST API 与生命周期 |
| 数据访问 | MyBatis、Flyway | 显式 SQL、分页、聚合与版本化迁移 |
| 数据库 | MySQL 8 / H2 | 部署持久化 / 本地开发测试 |
| 安全 | Spring Security、BCrypt、JWT | 无状态认证和 RBAC |
| 缓存 | Spring Cache、Redis | 统计总览缓存与失败降级 |
| 智能能力 | DeepSeek Responses API、Tool Calling、Provider 模式 | 数据约束的对话式游戏顾问 |
| 测试 | JUnit 5、MockMvc、Testcontainers | Service、接口与真实基础设施兼容性 |
| 展示 | Vue 3、TypeScript、Vite、ECharts | 深色响应式看板与业务页面 |
| 交付 | Maven、Docker Compose、GitHub Actions | 构建、编排和 CI |

## 分层与模块

```text
HTTP 请求
  -> Controller：路由、鉴权入口、参数校验
  -> Service：业务规则、事务、缓存、推荐
  -> Mapper：SQL 与数据映射
  -> H2 / MySQL；统计结果可写入 Redis
```

代码按业务模块组织：`game`、`auth`、`favorite`、`rating`、`behavior`、`recommendation`、`agent`、`statistics`、`admin`、`security` 和 `common`。这种结构让一次需求所涉及的 Controller、Service、Mapper 和模型尽量靠近。

## 核心业务流

1. 空数据库启动时校验并导入60条 JSON 游戏数据。
2. 游客可查询游戏与公开统计；用户注册后获得两小时有效的 JWT。
3. 收藏、评分和前端显式上报的浏览形成行为数据；GET 详情保持只读，避免预加载或爬虫污染推荐信号。
4. 管理员通过 ADMIN 角色保护的接口维护游戏，事务同时更新主表和多对多关系。
5. 统计总览使用缓存；注册、行为和管理员游戏变更会使缓存失效。Redis 异常由统一缓存错误处理器降级，数据库查询仍可继续。
6. 游戏顾问从 JWT 确认用户，通过 DeepSeek Tool Calling 请求受控推荐数据，并由 Provider 在本地规则与 DeepSeek Agent 间切换；会话与消息保存到数据库。

## 数据与安全边界

- 业务接口统一使用 `/api` 前缀和 `ApiResponse`。
- 游戏采用 `game-001` 形式的稳定业务编号，数据库自增 ID 不暴露为协议标识。
- 密码只保存 BCrypt 摘要，生产 JWT 密钥和管理员密码必须来自环境变量。
- `local` Profile 使用 H2 和简单内存缓存；`mysql` Profile 可启用 MySQL 与 Redis。
- Docker Compose 不把 MySQL、Redis 端口发布到宿主机。
- 每个请求返回 `X-Request-Id`，便于把客户端报错与服务端日志对应起来。

## 有意控制的范围

当前是适合个人简历展示的模块化单体，不引入微服务、消息队列或 Elasticsearch。若未来出现独立部署、高并发异步任务或复杂全文检索需求，再以可测量问题为依据演进。
