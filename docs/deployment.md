# 部署说明

## Docker Compose

项目根目录的 `docker-compose.yml` 编排三个服务：Spring Boot 应用、MySQL 8.4 和 Redis 7。MySQL 与 Redis 使用命名卷保存数据，只有应用的8080端口映射到宿主机。

1. 安装并启动 Docker Desktop，并先把 Docker 磁盘镜像位置设置到 A 盘。
2. 复制 `.env.example` 为 `.env`。
3. 把其中所有示例值替换为强密码，JWT 密钥至少32个随机字符。
4. 在项目根目录运行：

```powershell
docker compose up --build -d
docker compose ps
```

镜像构建会先编译 Vue 前端，再打包 Spring Boot。首次启动时 Flyway 自动执行 MySQL 版本化迁移，应用随后只在游戏表为空时导入种子数据。

停止但保留数据：

```powershell
docker compose down
```

如明确需要连数据卷一起删除，才使用 `docker compose down -v`；该命令会永久删除 Compose 中的 MySQL 和 Redis 数据。

## 直接连接 MySQL

不使用 Docker 时，只需先创建空的 `game_insight` 数据库，再设置以下环境变量；Flyway 会自动完成建表和后续升级：

```text
SPRING_PROFILES_ACTIVE=mysql
DB_URL=jdbc:mysql://127.0.0.1:3306/game_insight?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
DB_USERNAME=<数据库用户>
DB_PASSWORD=<数据库密码>
JWT_SECRET=<至少32字符随机密钥>
CACHE_TYPE=simple
```

有可用 Redis 后，将 `CACHE_TYPE` 改为 `redis`，并设置 `REDIS_HOST`、`REDIS_PORT` 和需要时的 `REDIS_PASSWORD`。Redis 暂时不可用时，缓存操作会记录警告并降级到数据库查询。

如需启用 AI 游戏顾问，再额外设置 `AGENT_PROVIDER=deepseek`、`DEEPSEEK_API_KEY` 和可选的 `AGENT_MODEL`。默认 `AGENT_PROVIDER=local`，部署与测试不依赖外部模型服务。

## 生产注意事项

- 不提交 `.env`、数据库密码、JWT 密钥或管理员密码。
- 在反向代理处启用 HTTPS，并限制 Swagger 是否对公网开放。
- 定期备份 MySQL 数据卷；Redis 在本项目中只是可重建缓存，不是事实数据源。
- 先通过 CI 和预发布环境，再更新线上容器镜像。
