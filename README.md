# 游戏数据模块

这是 AI 游戏推荐应用中“游戏数据模块”的可运行基础版本。项目使用 Python 标准库开发：`Tkinter` 负责桌面图形界面，JSON 文件负责保存临时游戏数据，不需要安装第三方依赖。

## 已实现内容

- 游戏库浏览：展示游戏名称、平台、类型、评分、价格和标签。
- 搜索与筛选：支持按关键词、游戏类型、平台和价格区间查询。
- 游戏详情：选择列表中的游戏后，可查看详情面板和完整信息弹窗。
- 分层结构：数据模型、数据访问、业务逻辑和图形界面相互独立。
- 接口约定：后续可将本地 JSON 数据替换为 FastAPI、SQLite 或团队后端接口。

## 运行方式

需要 Python 3.10 或更高版本。可以直接双击 `start.bat`，或在项目目录执行：

```powershell
py main.py
```

如果环境使用的是 `python` 命令，也可以执行：

```powershell
python main.py
```

如果提示未找到 Python，请安装 Python 3.10+，并在安装时勾选“Add Python to PATH”。

## 项目结构

```text
GameData-Model/
|-- main.py                         # 程序入口
|-- start.bat                       # 双击启动脚本
|-- data/games.json                 # 演示游戏数据
|-- src/models/game.py              # 游戏数据模型
|-- src/repositories/game_repository.py  # 数据访问层
|-- src/services/game_service.py    # 搜索、筛选和统计逻辑
|-- src/ui/app.py                   # Tkinter 图形界面
|-- docs/api_contract.md            # 接口约定
`-- tests/test_game_service.py      # 基础测试示例
```

## 后续扩展

1. 将 `GameRepository` 替换为 SQLite 数据库或 FastAPI 接口实现。
2. 增加分页、标签多选、更多排序方式和数据录入功能。
3. 对接团队的 `/api/favorites` 收藏接口和 `/api/recommend` 智能推荐接口。
4. 将 `data/games.json` 的演示数据替换为团队统一维护的游戏库。
