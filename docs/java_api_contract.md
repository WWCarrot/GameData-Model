# GameInsight Java API

默认地址为 `http://127.0.0.1:8080`。Swagger UI 位于 `/swagger-ui.html`，OpenAPI JSON 位于 `/v3/api-docs`。

## 统一响应

成功：

```json
{"code":0,"message":"success","data":{}}
```

失败使用真实 HTTP 状态码，并在 `code` 中返回相同数值。参数错误为400，未登录为401，权限不足为403，资源不存在为404，业务冲突为409。

## 公开接口

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/health` | 健康检查 |
| GET | `/api/games` | 游戏分页、筛选和排序 |
| GET | `/api/games/{gameCode}` | 游戏详情 |
| GET | `/api/statistics/overview` | 游戏、用户和行为统计总览 |
| POST | `/api/auth/register` | 注册并签发 JWT |
| POST | `/api/auth/login` | 登录并签发 JWT |

列表查询示例：

```text
GET /api/games?page=1&size=20&keyword=动作&genre=动作冒险&platform=电脑&tag=单人&priceMin=0&priceMax=300&sort=rating_desc
```

`page` 从1开始，`size` 为1～100；`sort` 支持 `rating_desc`、`price_asc`、`name_asc`、`release_date_desc`。

注册或登录请求：

```json
{"username":"demo_user","password":"password123"}
```

用户名为3～30位字母、数字或下划线，密码至少8位。需要登录的接口使用：

```text
Authorization: Bearer <accessToken>
```

## 登录用户接口

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/favorites` | 收藏列表 |
| POST | `/api/favorites/{gameCode}` | 添加收藏 |
| DELETE | `/api/favorites/{gameCode}` | 取消收藏 |
| POST | `/api/games/{gameCode}/ratings` | 新增或更新1～10分评分 |
| GET | `/api/behaviors?limit=20` | 最近行为 |
| POST | `/api/behaviors/views` | 显式记录一次游戏浏览 |
| GET | `/api/recommendations?limit=10` | 可解释个性化推荐 |
| GET | `/api/agent/status` | 游戏顾问 Provider 状态 |
| POST | `/api/agent/chat` | 创建或继续游戏顾问会话 |
| GET | `/api/agent/conversations/{id}/messages` | 当前用户的顾问消息记录 |

评分请求示例：

```json
{"score":9.5}
```

游戏详情 GET 接口保持只读。只有前端确认用户实际查看详情时，才调用 `/api/behaviors/views`，避免预加载或爬虫污染推荐数据。

顾问请求示例：

```json
{"conversationId":1,"message":"推荐几款适合周末玩的 RPG"}
```

首次请求省略 `conversationId`；响应通过 `provider` 和 `aiGenerated` 明确区分本地规则与真实 DeepSeek Agent。

## 管理员接口

以下接口要求 JWT 中角色为 `ADMIN`：

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/api/admin/games` | 新增游戏，成功返回201 |
| PUT | `/api/admin/games/{gameCode}` | 修改游戏 |
| DELETE | `/api/admin/games/{gameCode}` | 删除游戏及关联数据 |

新增或修改请求示例：

```json
{
  "gameCode": "game-099",
  "name": "示例游戏",
  "platforms": ["电脑"],
  "genre": "角色扮演",
  "price": 68.00,
  "rating": 8.8,
  "reviewDistribution": {"good": 80, "medium": 15, "poor": 5},
  "tags": ["单人", "剧情"],
  "releaseDate": "2026-01-01",
  "developer": "Example Studio",
  "description": "用于展示接口格式的游戏。"
}
```

`good`、`medium`、`poor` 均为0～100且合计必须为100；更新时路径编号必须和请求体 `gameCode` 一致。
