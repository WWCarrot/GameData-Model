# GameInsight 游戏数据分析与智能推荐平台

GameInsight 是一个面向 Java 后端实习作品集的全栈项目。它覆盖游戏检索、数据看板、用户登录、收藏评分、行为采集、可解释推荐、对话式游戏顾问和后台管理，并提供 MySQL、Redis、Docker 与 CI 交付方案。

## 技术栈

- Java 21、Spring Boot 3.5.9、Maven
- Spring Security、BCrypt、JWT、RBAC
- MyBatis、Flyway、MySQL 8；本地开发和测试使用 H2
- Spring Cache、Redis、Actuator、Prometheus
- DeepSeek Responses API、受控 Tool Calling、本地规则降级 Provider
- Vue 3、TypeScript、Vite、Pinia、Vue Router、Axios、ECharts
- JUnit 5、MockMvc、Testcontainers、GitHub Actions

## 核心功能

- 60 条游戏种子数据，支持分页、关键词、类型、平台、标签、价格筛选和排序。
- 注册登录、JWT 无状态鉴权、BCrypt 密码摘要、USER/ADMIN 权限隔离。
- 收藏、评分和显式浏览行为，结合类型、标签、平台偏好生成可解释推荐。
- 游戏顾问会话与消息持久化；默认本地规则引擎可直接使用，配置密钥后切换 DeepSeek Agent。
- Flyway 管理 H2/MySQL 双数据库版本；Redis 缓存异常时回退数据库查询。
- 中文 Swagger、统一响应与异常、请求追踪 ID、Actuator 健康检查和 Prometheus 指标。
- 深色响应式数据看板、游戏库、推荐、AI 顾问和个人账户页面。
- Docker Compose 编排应用、MySQL 和 Redis，GitHub Actions 验证前后端构建。

## 最简单的本地运行方式

需要 Java 21、Maven、Node.js 22。直接双击 [start.bat](start.bat)，脚本会：

1. 把前端依赖安装到项目内的 `frontend/node_modules`；
2. 构建 Vue 页面；
3. 使用本地 H2 启动 Spring Boot。

启动后访问：

- 主界面：`http://127.0.0.1:8080/`
- 中文 Swagger：`http://127.0.0.1:8080/swagger-ui.html`
- 健康检查：`http://127.0.0.1:8080/actuator/health`

首次启动会从 `backend/data/games.json` 导入 60 条游戏。默认不需要安装 MySQL 或 Redis。

## 手动开发与测试

```powershell
cd frontend
npm install
npm run build
cd ..
mvn spring-boot:run
```

后端测试：

```powershell
mvn test
```

前端检查：

```powershell
cd frontend
npm run build
```

Testcontainers 用例会在 Docker 可用时验证真实 MySQL/Redis；未安装 Docker 时自动跳过，不影响 H2 测试。

## V1 验证状态与已知限制

以下为 2026-09-19 的本地验收结果，用于区分“已经验证”和“代码中具备但尚未真实联调”：

| 项目 | 当前状态 | 说明 |
| --- | --- | --- |
| H2 核心流程与权限 | 已验证 | `mvn -o test` 共执行 27 个测试，0 个失败；覆盖查询、注册登录、收藏评分、行为、推荐、管理权限和用户数据/会话隔离。 |
| local 游戏顾问 | 已验证 | 集成测试确认返回 `local-rule-engine` 且 `aiGenerated=false`，它是本地规则结果，不是真实模型回答。 |
| DeepSeek Provider | 模拟验证 | 使用本地模拟 HTTP 响应验证了成功 Tool Calling、HTTP 错误、非法工具调用和空回答；没有调用真实 DeepSeek 服务。 |
| MySQL 与 Redis | 本机未验证 | 已有 Testcontainers 用例，但本次环境没有 Docker，因此 1 个容器测试被跳过；H2 通过不代表 MySQL 已通过。 |
| Actuator 与 Prometheus | 仅接口可用 | 项目暴露健康检查和 Prometheus 指标端点，没有部署独立的 Prometheus/Grafana 监控平台。 |
| Docker Compose 与 CI | 配置已提供 | 仓库包含部署编排和 GitHub Actions 工作流，不等同于已经完成生产环境部署。 |

V1 默认使用内存 H2，应用停止后本地业务数据会丢失；游戏目录来自 60 条 JSON 种子数据，不是实时 Steam 数据。启用 MySQL/Redis、真实 DeepSeek 或外部监控前，需要分别完成对应环境联调。

## A 盘依赖与缓存

本项目已固定使用项目本地缓存：

- Maven：`A:\GameData-Model\.cache\maven`
- npm：`A:\GameData-Model\.cache\npm`
- 前端依赖：`A:\GameData-Model\frontend\node_modules`

这些目录已加入 `.gitignore`，不会提交到仓库。Docker 镜像和数据卷由 Docker Desktop 全局管理；首次使用 Docker 前，请先把 Docker Desktop 的磁盘镜像位置设置到 A 盘。

## 启用 DeepSeek Agent

默认 `AGENT_PROVIDER=local`，不需要 API Key，也不会把规则结果伪装成 AI。要切换真实 Agent API，请设置：

```powershell
$env:AGENT_PROVIDER="deepseek"
$env:DEEPSEEK_API_KEY="你的密钥"
$env:AGENT_MODEL="deepseek-flash"
```

默认模型是 DeepSeek 当前 Responses API 支持的 `deepseek-flash`，也可通过 `AGENT_MODEL` 覆盖。密钥只通过环境变量读取，不要写入代码、`.env.example` 或 Git。完整流程见 [Agent 设计](docs/agent_design.md)。

## Docker Compose 部署

请先确认 Docker 数据目录位于 A 盘，再复制 `.env.example` 为 `.env` 并替换示例密码：

```powershell
docker compose up --build -d
```

停止服务使用 `docker compose down`。该命令不会删除数据库数据卷。

## 项目结构

```text
src/main/java/com/gameinsight/
|-- agent/               游戏顾问、Provider、会话记录
|-- auth/                注册与登录
|-- game/                游戏查询与种子数据导入
|-- favorite/ rating/    收藏与评分
|-- behavior/            显式用户行为
|-- recommendation/      可解释推荐
|-- statistics/          看板统计
|-- admin/ security/     后台管理与安全
`-- common/              响应、异常、配置、请求追踪

src/main/resources/db/migration/  H2/MySQL Flyway 脚本
frontend/src/                     Vue 3 + TypeScript 前端
backend/data/games.json           60 条启动种子数据
docs/                             架构、接口、部署与面试说明
```

继续阅读：[架构设计](docs/java_architecture.md)、[数据库设计](docs/database_design.md)、[部署说明](docs/deployment.md) 和 [简历与面试指南](docs/resume_guide.md)。
