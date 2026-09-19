# GameInsight 核心数据库设计

## 1. 当前范围

当前数据库包含游戏目录和用户个性化功能需要的表：

- `genres`：游戏类型。
- `games`：游戏主体信息。
- `platforms`：游戏平台。
- `game_platforms`：游戏与平台的多对多关系。
- `tags`、`game_tags`：标签及游戏与标签的多对多关系。
- `app_users`：账号、BCrypt 密码摘要和角色。
- `user_favorites`：用户收藏的游戏。
- `user_ratings`：用户对游戏的1～10分评分，同一用户对同一游戏只保留一条当前评分。
- `user_behaviors`：浏览、收藏和评分行为时间线。
- `agent_conversations`：用户的游戏顾问会话、Provider 与外部 Session ID。
- `agent_messages`：会话中的用户和顾问消息。

## 2. 关系

```text
genres 1 ─── N games
games  N ─── N platforms   (game_platforms)
games  N ─── N tags        (game_tags)
app_users N ─── N games    (user_favorites)
app_users N ─── N games    (user_ratings)
app_users 1 ─── N user_behaviors N ─── 1 games
app_users 1 ─── N agent_conversations 1 ─── N agent_messages
```

## 3. 关键设计说明

- 使用自增 `BIGINT` 作为数据库内部主键。
- `game_code` 保存现有 JSON 中的 `game-001` 等稳定业务编号。
- 金额使用 `DECIMAL(10, 2)`，避免浮点数金额误差。
- 评分使用 `DECIMAL(3, 1)`，范围为 0～10。
- 三项评价比例分别保存，并通过约束保证合计为 100。
- 类型、平台和标签独立建表，避免使用逗号分隔字符串。
- 中间表使用联合主键，天然防止重复关联。
- `created_at` 和 `updated_at` 用于审计数据变化。
- 收藏和评分使用用户与游戏联合主键，避免重复记录。
- 行为表保留多次事件，供推荐算法按近期偏好计算。

数据库结构由 Flyway 版本化管理：H2 脚本位于 `src/main/resources/db/migration/h2`，MySQL 脚本位于 `src/main/resources/db/migration/mysql`。应用启动时只对当前 Profile 对应的数据库执行尚未应用的迁移。
