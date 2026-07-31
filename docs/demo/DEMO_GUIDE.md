# FitMind AI 演示文档

## 1. 演示目标

展示 FitMind AI 不是普通记录工具，而是具备 Memory、Planning、Reflection、Tool Calling、Task Queue 和 Daily Review 的 AI Fitness Agent。

## 2. 推荐演示路径

1. 打开 Dashboard。
2. 展示体重、BMI、今日完成率和连续坚持。
3. 点击每日任务，说明任务是大体重友好、低冲击、低压力。
4. 打开训练计划，说明暂不安排跑跳。
5. 打开饮食记录，展示外卖估算和快速记录思路。
6. 打开数据统计，展示体重和卡路里趋势。
7. 打开 AI 中心，演示“今天不想运动”时 Agent 如何降级计划。
8. 打开成长记录，说明奖励不只看体重。
9. 展示后端 `/api/agent/daily-review` 返回的复盘、推理、反思和行动。

## 3. 面试讲解重点

- 产品不是打卡工具，而是长期陪伴型 Agent。
- 架构上以 Agent Orchestrator 为中心。
- Memory 保存用户偏好、风险和历史行为。
- Planning 将长期目标拆成每日任务。
- Reflection 检查建议是否安全、可执行、非责备。
- Tool Calling 调用 BMI、卡路里和后续 MCP 工具。
- Scheduler 支持每天 22:00 自动复盘。

## 4. 技术亮点

- Vue3 + TypeScript + Pinia + Vue Router + ECharts。
- Spring Boot 3 + Java17。
- PostgreSQL + Redis + MinIO。
- Spring AI 模型接入预留。
- Docker Compose 基础设施。
- Mermaid 架构图与 ER 图。

## 5. AI 亮点

- 多 Prompt 分层。
- Agent Action 输出。
- 自我反思机制。
- 非责备式激励。
- 连续低完成自动降级。

## 6. Agent 亮点

- 每日自动复盘。
- 未记录主动提醒。
- 连续三天低完成改变计划。
- 长期 Memory 驱动个性化。
- 工具调用不依赖纯聊天。
