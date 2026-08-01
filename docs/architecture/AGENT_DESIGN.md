# FitMind AI 真正 Agent 设计

阶段：Phase 8 Agent 编排

---

## 1. Agent 核心循环

```mermaid
flowchart TD
    A["Observation 观察"] --> B["Memory 加载记忆"]
    B --> C["Reasoning 推理"]
    C --> D["Planning 制定计划"]
    D --> E["Tool Calling 调用工具"]
    E --> F["Reflection 自我反思"]
    F --> G{"是否安全可执行"}
    G -->|"否"| D
    G -->|"是"| H["Action 执行动作"]
    H --> I["Evaluation 评估结果"]
    I --> J["Update Memory 更新记忆"]
    J --> A
```

---

## 2. 每晚 22:00 自动流程

1. 拉取当天体重、饮食、运动、睡眠、情绪、任务完成情况。
2. 加载最近 7 天趋势和长期 Memory。
3. 判断今天计划是否过重、过轻或合适。
4. 如果数据缺失，生成最小补记提醒。
5. 如果完成率低，分析原因。
6. 如果连续三天低完成，自动降低计划难度。
7. 生成日报。
8. 生成明日任务。
9. 更新 Memory。

---

## 3. 偷懒处理策略

FitMind AI 不使用“偷懒”作为责备标签，而把它视为行为信号。

```mermaid
flowchart TD
    A["低完成率"] --> B{"持续天数"}
    B -->|"1 天"| C["温和提醒 + 保留计划"]
    B -->|"2 天"| D["询问或推断阻碍"]
    B -->|"3 天"| E["自动降级计划"]
    B -->|"7 天"| F["重新制定周计划"]
    E --> G["减少任务数量"]
    E --> H["缩短任务时间"]
    E --> I["切换恢复任务"]
    F --> J["写入 Memory: 当前计划不适合"]
```

---

## 4. 连续坚持奖励策略

- 连续 3 天：记录连续性奖励。
- 连续 7 天：生成第一张周复盘卡片。
- 连续 14 天：解锁阶段成就。
- 体重下降不是唯一奖励依据。
- 睡眠改善、饮食记录、完成替代任务也会奖励。

---

## 5. 任务队列

任务类型：

- reminder：提醒用户记录或执行任务。
- review：日报、周报、月报。
- plan_adjustment：计划调整。
- reward：奖励发放。
- export：报告导出。
- safety_check：安全检查。

优先级：

- high：健康风险、连续低完成、计划重排。
- medium：日报、提醒、任务补记。
- low：奖励、成长记录、导出。

---

## 6. Agent 不是聊天机器人

聊天机器人等待用户提问。

FitMind AI Agent 会：

- 主动观察数据。
- 主动判断计划是否合理。
- 主动调用工具。
- 主动生成报告。
- 主动调整明日任务。
- 主动记住什么策略有效。
- 主动避免危险建议。

---

## 7. MVP 中已实现的 Agent 能力

- MemoryService：保存基础记忆和对话观察。
- AgentOrchestrator：编排每日复盘和聊天响应。
- DailyReviewScheduler：每天 22:00 自动触发。
- FitnessToolService：BMI 和卡路里估算工具。
- AgentAction：将建议转化为可执行动作。

后续版本将接入真实 LLM、Embedding、RAG、Redis 队列和 MCP Server。
