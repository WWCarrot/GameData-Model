# GameInsight Java 版架构设计

## 1. 项目目标

GameInsight 是面向 Java 后端实习作品集的游戏数据分析与个性化推荐平台。
Java 版将逐步替代当前 Python 本地服务，但在 Java 功能验收完成前保留 Python 版本，避免迁移期间丢失可运行基线。

## 2. 当前进度

第 0～15 步已经完成以下内容：

- 保存 Python Web 版 Git 安全点。
- 确定 Java 技术栈、模块边界和接口方向。
- 建立可启动、可测试的 Spring Boot 工程。
- 提供健康检查接口。
- 设计游戏核心数据表及约束。
- 实现领域模型、MyBatis Mapper 和分页查询 Service。
- 将60条 JSON 游戏数据校验并导入空数据库。
- 实现筛选、排序、详情、统一异常和参数校验。
- 提供 Swagger/OpenAPI 文档及自动化测试。
- 将现有 HTML、JavaScript 和 ECharts 看板交由 Spring Boot 提供，并接入 Java API。
- 建立用户、收藏、评分和行为数据模型。
- 使用 Spring Security、BCrypt 和 JWT 实现无状态注册登录。
- 实现收藏、评分、最近行为查询和可解释的内容推荐。

看板统计、Redis、管理员功能和部署将在后续步骤实现。尚未实现的功能不使用占位接口冒充。

## 3. 技术栈

| 类别 | 选择 | 用途 |
| --- | --- | --- |
| 语言 | Java 21 | Java 后端主语言 |
| Web 框架 | Spring Boot 3.5 | REST API 与应用生命周期 |
| 构建工具 | Maven | 依赖、测试与打包 |
| 数据访问 | MyBatis | SQL 与对象映射 |
| 数据库 | MySQL 8 | 持久化游戏和用户数据 |
| 缓存 | Redis（后续接入） | 热门数据与统计缓存 |
| 安全 | Spring Security + BCrypt + JWT | 登录与权限控制 |
| 测试 | JUnit 5 + MockMvc | 单元测试与接口测试 |
| 前端 | 现有 HTML / JavaScript / ECharts | 数据列表、详情与图表 |

暂不引入 Spring Cloud、消息队列和 Elasticsearch。只有出现真实业务场景后才增加中间件。
开发环境默认使用内存 H2，便于学习和自动化测试；`mysql` Profile 使用 MySQL 8，表结构保持一致。

## 4. 角色与功能边界

### 游客

- 浏览、搜索和筛选游戏。
- 查看游戏详情与公开统计数据。

### 登录用户

- 收藏游戏、提交评分、查看个人记录。
- 获取基于类型、标签、平台和行为的推荐结果。

### 管理员（后续）

- 新增、修改和下架游戏。
- 管理标签、平台和基础数据。

## 5. 分层结构

```text
HTTP Request
    ↓
Controller     解析请求、参数校验、返回 HTTP 响应
    ↓
Service        业务规则、事务、推荐与统计逻辑
    ↓
Mapper         执行 SQL，不承载业务规则
    ↓
MySQL / Redis
```

Java 包按业务模块组织，而不是把所有 Controller、Service 分别堆在同一目录：

```text
com.gameinsight
|-- GameInsightApplication
|-- common
|   |-- api
|   `-- exception
|-- health
|   `-- HealthController
|-- game
|   |-- controller
|   |-- service
|   |-- mapper
|   |-- domain
|   |-- dto
|   `-- vo
|-- user                 # 后续
|-- behavior             # 后续
|-- recommendation       # 后续
`-- statistics           # 后续
```

未进入当前开发步骤的包不提前创建空类。

## 6. API 方向

所有正式业务接口使用 `/api` 前缀。计划中的主要接口如下：

| 方法 | 路径 | 说明 | 阶段 |
| --- | --- | --- | --- |
| GET | `/api/health` | 健康检查 | 当前阶段 |
| GET | `/api/games` | 分页、筛选、排序 | 第 7 步 |
| GET | `/api/games/{id}` | 游戏详情 | 第 7 步 |
| POST | `/api/auth/register` | 用户注册 | 第 12 步（已完成） |
| POST | `/api/auth/login` | 用户登录 | 第 12 步（已完成） |
| GET/POST/DELETE | `/api/favorites` | 收藏管理 | 第 13 步（已完成） |
| POST | `/api/games/{id}/ratings` | 用户评分 | 第 13 步（已完成） |
| GET | `/api/behaviors` | 最近行为 | 第 14 步（已完成） |
| GET | `/api/recommendations` | 个性化推荐 | 第 15 步（已完成） |
| GET | `/api/statistics/overview` | 看板统计 | 第 16 步 |

查询参数和响应字段使用稳定的英文标识，不把“全部类型”等界面中文作为后端协议值。

## 7. 迁移原则

- Java 游戏接口通过测试并与现有功能对齐前，不删除 Python 代码。
- 前端先复用，Java 后端稳定后再决定是否引入 Vue。
- 每个阶段只加入当期需要的依赖和代码。
- 所有简历描述必须以实际完成、实际验证的数据为准。
