# GameInsight 项目约定

- 主技术栈：Java 21、Spring Boot 3.5.9、MyBatis、Spring Security、JWT、MySQL 8、Redis。
- 本地开发默认使用 `local` Profile 和内存 H2；`mysql` Profile 用于 MySQL/Redis 部署。
- 常用验证命令：`mvn test`；本地启动：`mvn spring-boot:run`。
- `backend/data/games.json` 是60条启动种子数据，不属于仍在运行的 Python 后端。
- 生产环境密钥只允许通过环境变量提供，不得提交 `.env` 或真实密码。
- 新接口保持统一 `ApiResponse` 响应，并补充相应的 MockMvc 或集成测试。
