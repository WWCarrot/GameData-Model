# GameInsight 核心数据库设计

## 1. 当前范围

本阶段只设计游戏目录需要的五张表：

- `genres`：游戏类型。
- `games`：游戏主体信息。
- `platforms`：游戏平台。
- `game_platforms`：游戏与平台的多对多关系。
- `tags`、`game_tags`：标签及游戏与标签的多对多关系。

用户、收藏、评分和行为数据将在对应功能开发前单独设计，避免提前产生无用字段。

## 2. 关系

```text
genres 1 ─── N games
games  N ─── N platforms   (game_platforms)
games  N ─── N tags        (game_tags)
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

可执行建表脚本位于 `src/main/resources/db/schema.sql`。当前脚本只定义结构，不会自动连接或修改本机 MySQL。

