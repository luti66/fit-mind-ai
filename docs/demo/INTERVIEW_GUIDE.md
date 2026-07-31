# FitMind AI 面试讲解稿

## 1. 一句话介绍

FitMind AI 是一个面向减脂和运动习惯养成的长期陪伴型 AI Agent，它不是普通打卡工具，而是能观察、分析、计划、反思、提醒和自动调整计划的智能健身教练。

## 2. 为什么做

大体重和久坐用户真正困难的不是“不知道要减肥”，而是每天不知道做什么、失败后容易自责、计划太难导致中断。FitMind AI 用 Agent 闭环降低行动阻力。

## 3. 产品亮点

- 每天自动生成可完成任务。
- 每晚 22:00 自动复盘。
- 连续三天低完成自动降级计划。
- 用非责备式语言鼓励用户。
- 不只奖励体重下降，也奖励记录、睡眠、低强度完成。

## 4. 技术亮点

- Vue3 + TypeScript 前端。
- ECharts 展示体重和卡路里趋势。
- Spring Boot 3 后端。
- Flyway 管理数据库迁移。
- AgentOrchestrator 编排 Memory、Planning、Reflection、Action。
- ToolController 暴露 BMI 和卡路里工具。
- Scheduler 支持每日自动任务。

## 5. AI 亮点

- System Prompt 定义 Agent 身份。
- Memory Prompt 整理长期记忆。
- Planning Prompt 拆解目标。
- Reflection Prompt 做安全和可执行性检查。
- Daily Review Prompt 生成日报和明日任务。
- Motivation Prompt 避免羞辱式语言。

## 6. 可扩展方向

- 接入 OpenAI、DeepSeek、Qwen。
- 接入 RAG 健身知识库。
- 接入 MCP 工具服务。
- 接入天气、地图、食物和运动数据库。
- 增加教练端和企业健康版。
