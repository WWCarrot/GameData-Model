# GameInsight 游戏数据分析与推荐平台

GameInsight 是一个面向 Java 后端实习作品集的完整单体项目。系统提供游戏检索、数据看板、用户登录、收藏评分、行为记录、可解释推荐和管理员游戏管理，并支持 MySQL、Redis 与 Docker Compose 部署。

## 技术栈

- Java 21、Spring Boot 3.5.9、Maven
- Spring Security、BCrypt、JWT、RBAC
- MyBatis、MySQL 8；本地开发和测试使用 H2
- Spring Cache、Redis
- JUnit 5、MockMvc、GitHub Actions
- HTML、JavaScript、ECharts

## 已实现功能

- 60条游戏种子数据，支持分页、关键词、类型、平台、标签、价格筛选和排序。
- 游戏详情、公开统计总览、统一响应和统一异常处理、Swagger/OpenAPI。
- 注册登录、JWT 无状态鉴权、BCrypt 密码摘要、USER/ADMIN 角色权限。
- 收藏、评分、最近行为和基于类型、标签、平台偏好的可解释推荐。
- 管理员新增、修改、删除游戏；业务变更后自动失效统计缓存。
- Redis 不可用时缓存异常降级，不阻断数据库查询。
- 响应式数据看板、个人中心和管理员操作面板。
- Docker Compose 一键编排应用、MySQL 和 Redis，CI 自动运行测试。

## 本地运行

需要 Java 21 和 Maven。项目默认启用 `local` Profile，使用内存 H2，不需要先安装数据库：

```powershell
mvn spring-boot:run
```

也可以双击 `start.bat`。启动后访问：

- 数据看板：`http://127.0.0.1:8080/`
- 健康检查：`http://127.0.0.1:8080/api/health`
- Swagger UI：`http://127.0.0.1:8080/swagger-ui.html`

首次启动会在空数据库中导入 `backend/data/games.json` 的60条数据。ECharts 由 CDN 加载，查看图表时需要联网；后端 API 本身不依赖该 CDN。

## 测试与打包

```powershell
mvn test
mvn package
```

测试使用独立的 H2 数据库，不会连接或修改本机 MySQL。

## 管理员账号

项目不内置生产管理员密码。需要管理员功能时，在启动前设置环境变量：

```powershell
$env:ADMIN_INITIALIZATION_ENABLED="true"
$env:ADMIN_USERNAME="admin"
$env:ADMIN_PASSWORD="请替换为至少12位的密码"
mvn spring-boot:run
```

同名普通用户不会被自动提升为管理员，密码只保存 BCrypt 摘要。

## Docker Compose 部署

需要 Docker Desktop。先复制环境变量模板并替换所有示例密码：

```powershell
Copy-Item .env.example .env
docker compose up --build -d
```

查看状态或停止：

```powershell
docker compose ps
docker compose down
```

MySQL 和 Redis 仅在 Compose 内部网络开放，宿主机只映射应用的 `8080` 端口。数据保存在命名卷中，`docker compose down` 不会删除数据卷。

## 项目结构

```text
src/main/java/com/gameinsight/
|-- admin/               管理员游戏管理
|-- auth/                注册与登录
|-- behavior/            用户行为
|-- common/              统一响应、异常、配置
|-- favorite/            收藏
|-- game/                游戏查询与数据导入
|-- rating/              用户评分
|-- recommendation/      可解释推荐
|-- security/            JWT 与访问控制
`-- statistics/          看板统计

src/main/resources/      Profile、数据库脚本和 Mapper XML
frontend/index.html      单页数据看板
backend/data/games.json  启动种子数据
docs/                    架构、接口、数据库、部署和简历说明
```

更完整的说明见 [架构设计](docs/java_architecture.md)、[API 文档](docs/java_api_contract.md)、[数据库设计](docs/database_design.md)、[部署说明](docs/deployment.md) 和 [简历与面试指南](docs/resume_guide.md)。
