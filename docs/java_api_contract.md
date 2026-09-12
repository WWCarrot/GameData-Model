# GameInsight Java API

Java 服务默认运行在 `http://127.0.0.1:8080`。Swagger UI 位于
`http://127.0.0.1:8080/swagger-ui.html`，OpenAPI JSON 位于 `/v3/api-docs`。

## 统一响应

成功响应：

```json
{
  "code": 0,
  "message": "success",
  "data": {}
}
```

失败响应使用对应 HTTP 状态码，并在 `code` 中重复该状态码。例如游戏不存在时返回 HTTP 404：

```json
{
  "code": 404,
  "message": "game not found: game-999",
  "data": null
}
```

## 健康检查

```text
GET /api/health
```

## 游戏列表

```text
GET /api/games?page=1&size=20&keyword=动作&genre=动作冒险&platform=电脑&tag=单人&priceMin=0&priceMax=300&sort=rating_desc
```

| 参数 | 默认值 | 约束 |
| --- | --- | --- |
| `page` | `1` | 1～100000 |
| `size` | `20` | 1～100 |
| `keyword` | 空 | 最长100字符，搜索名称、简介和标签 |
| `genre` | 空 | 精确匹配类型 |
| `platform` | 空 | 精确匹配平台 |
| `tag` | 空 | 精确匹配标签 |
| `priceMin` | 空 | 大于或等于0 |
| `priceMax` | 空 | 大于或等于 `priceMin` |
| `sort` | `rating_desc` | `rating_desc`、`price_asc`、`name_asc`、`release_date_desc` |

分页数据位于 `data.items`，同时返回 `total`、`page`、`size` 和 `totalPages`。

## 游戏详情

```text
GET /api/games/game-001
```

游戏使用 `game-001` 格式的稳定业务编号，而不是数据库自增主键。
