# 游戏数据接口约定

当前桌面演示版直接读取 `data/games.json`。与团队后端联调时，只需要将 `GameRepository` 改为 HTTP 请求实现，业务层和图形界面可以保持不变。

| 功能 | 请求方法 | 接口路径 | 说明 |
| --- | --- | --- | --- |
| 游戏列表 | `GET` | `/api/games` | 根据筛选条件查询游戏数据 |
| 游戏详情 | `GET` | `/api/games/:id` | 查询一条完整游戏信息 |

## 列表查询参数

```text
GET /api/games?keyword=动作&genre=动作角色扮演&platform=电脑&price_range=0-100&sort=rating_desc
```

建议支持的参数：

| 参数 | 示例 | 说明 |
| --- | --- | --- |
| `keyword` | `动作` | 搜索游戏名称、标签或简介 |
| `genre` | `动作角色扮演` | 游戏类型 |
| `platform` | `电脑` | 游戏平台 |
| `price_range` | `0-100` | 价格范围 |
| `sort` | `rating_desc` | 排序方式 |

## 统一返回格式

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "items": [],
    "total": 0
  }
}
```

## 游戏对象字段

```json
{
  "id": "game-001",
  "name": "星露谷物语",
  "platforms": ["电脑", "任天堂掌机"],
  "genre": "模拟经营",
  "price": 48.0,
  "rating": 9.3,
  "tags": ["休闲", "种田"],
  "release_date": "2016-02-26",
  "developer": "关心猿",
  "description": "游戏简介待完善。"
}
```

字段名保持英文，便于与其他模块和后端接口统一；字段值使用中文展示。
