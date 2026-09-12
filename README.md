# 游戏数据模块

这是 AI 游戏推荐项目中的游戏数据子模块。项目使用 Python 标准库提供本地数据接口，浏览器中的 ECharts 页面负责游戏列表、详情、折线图和评分环图展示。

## 快速运行

需要 Python 3.10 或更高版本。在项目根目录双击 `start.bat`，或执行：

```powershell
py main.py
```

服务启动后会自动打开 `http://127.0.0.1:8000`。关闭运行命令窗口或按 `Ctrl+C` 可以停止服务。

## Java 版迁移进度

项目正在迁移到 Java 21 和 Spring Boot 3.5.9。当前 Java 版已提供游戏查询、注册登录、JWT 鉴权、收藏、评分、行为记录和可解释的个性化推荐，原 Python Web 版暂时保留用于迁移对照。

运行 Java 测试：

```powershell
mvn test
```

启动 Java 服务：

```powershell
mvn spring-boot:run
```

默认使用内存 H2 数据库，并自动导入 `backend/data/games.json` 中的60条游戏数据。启动后可访问：

- 健康检查：`http://127.0.0.1:8080/api/health`
- 游戏列表：`http://127.0.0.1:8080/api/games`
- 数据看板：`http://127.0.0.1:8080/`
- Swagger UI：`http://127.0.0.1:8080/swagger-ui.html`

看板可以直接注册和登录。用户名由3～30位字母、数字或下划线组成，密码至少8位；登录后可收藏、评分并查看随行为更新的推荐结果。

使用 MySQL 时，先在 `game_insight` 数据库中执行 `src/main/resources/db/schema.sql`，再设置 `DB_USERNAME`、`DB_PASSWORD`、至少32字节的 `JWT_SECRET` 等环境变量并激活 `mysql` Profile。应用只会在 `games` 表为空时导入演示数据，不会覆盖已有游戏。

完整迁移方案见 `docs/java_architecture.md`，数据库设计见 `docs/database_design.md`，Java接口约定见 `docs/java_api_contract.md`，推荐规则见 `docs/recommendation_design.md`。

## 项目结构

```text
GameData-Model/
|-- frontend/
|   `-- index.html                 # ECharts 单页数据总览
|-- backend/
|   |-- app.py                     # 本地 HTTP 服务和 API 路由
|   |-- data/games.json            # 游戏数据
|   |-- src/
|   |   |-- models/game.py         # 游戏数据模型
|   |   |-- repositories/          # JSON 数据访问层
|   |   `-- services/              # 查询、筛选和统计逻辑
|   `-- tests/                     # 后端测试
|-- docs/api_contract.md           # 接口约定
|-- main.py                        # 启动入口
|-- start.bat                      # 双击启动脚本
`-- .gitignore
```

## 已实现功能

- 游戏列表、详情和 60 条演示游戏数据。
- 通过 `GET /api/games` 获取游戏数据，支持关键词、类型、平台、标签筛选。
- ECharts 折线图展示评分指数、价格指数、平台覆盖和标签丰富度。
- 默认环图展示总体评价分布；点击游戏列表或折线图数据点后，环图切换为该游戏的好评、中等、差评百分比。
- 前端与后端在目录和运行职责上分离，后续可替换为 FastAPI、SQLite 或团队统一后端。

## GitHub 上传建议

`.gitignore` 已忽略 Python 缓存、虚拟环境和常见 IDE 配置。提交前建议执行：

```powershell
git status
git add .
git commit -m "feat: add game data dashboard"
```

如果仓库此前已经提交过 `.idea/`，Git 不会因为新增 `.gitignore` 自动停止跟踪它。保留本地配置但不再上传时，可额外执行：

```powershell
git rm -r --cached .idea
```

## 图表说明

ECharts 通过在线资源加载，因此浏览器需要联网。页面会从本地后端请求最新游戏数据；修改 `backend/data/games.json` 后，刷新网页即可看到新的图表结果。
