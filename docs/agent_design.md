# AI 游戏顾问设计

## 目标

游戏顾问不是一个脱离业务的聊天框。后端从当前登录用户的收藏、评分和浏览记录生成候选游戏。当启用 DeepSeek 时，模型必须先调用受控的推荐工具，后端才返回稳定业务编号、评分、价格和推荐理由；最终响应同时包含模型说明与可验证的游戏卡片。

## 调用链

```text
JWT 用户
  -> AgentController
  -> AgentService（校验会话归属、准备游戏上下文、保存消息）
  -> AgentProvider
       |-- LocalGameAdvisorProvider：无密钥时的可解释规则结果
       `-- DeepSeekAgentProvider：Responses API + Tool Calling
  -> agent_conversations / agent_messages
```

## 安全边界

- userId 只从 JWT 获取，前端不能指定其他用户。
- 会话查询同时校验 conversationId 和 userId，防止越权读取。
- Agent 只接收经过整理的游戏上下文，不开放 SQL、文件系统或任意 URL。
- DeepSeek 工具调用名称和参数会在 Java 端校验，模型不能自行决定查询语句或读取范围。
- API Key 仅从 `DEEPSEEK_API_KEY` 环境变量读取，不写入数据库和日志。
- 未配置 AI 时接口明确返回 `provider=local-rule-engine` 与 `aiGenerated=false`。

## 接口

- `GET /api/agent/status`：查询当前 Provider 和 AI 是否启用。
- `POST /api/agent/chat`：创建或继续会话，返回回答与候选游戏卡片。
- `GET /api/agent/conversations/{id}/messages`：读取当前用户的会话消息。

`POST /api/agent/chat` 请求示例：

```json
{
  "conversationId": 1,
  "message": "推荐几款适合周末玩的 RPG"
}
```

首次对话省略 `conversationId`。后端响应中的 `provider` 和 `aiGenerated` 用来区分本地规则与真实 AI。

## DeepSeek 调用方式

DeepSeek Responses API 是无状态接口，因此项目自己的数据库负责多轮会话持久化。每次请求分两阶段：模型先请求 `get_personalized_recommendations`，Java 校验工具调用并返回本地算法生成的候选；模型再根据工具结果生成最终回答。项目直接使用 Spring `RestClient` 调用 HTTPS API，不额外下载厂商 SDK。

## 为什么使用 Provider 抽象

业务层依赖 `AgentProvider`，不依赖具体厂商。更换模型时只新增或替换 Provider，不影响 JWT 用户边界、推荐算法、接口协议和会话表。默认 `local` Provider 让没有密钥的开发与测试环境也能正常运行，同时不会把规则文本伪装成 AI。
