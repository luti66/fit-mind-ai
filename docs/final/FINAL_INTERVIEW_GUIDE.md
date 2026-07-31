# FitMind AI 最终面试介绍文档

## 1. 项目一句话介绍

FitMind AI 是一个基于 Agent 思想打造的智能健身管理平台，通过用户数据、Memory 机制、LLM 推理和任务工具，实现个性化健康管理。

## 2. 技术架构图

```
Vue3 + TypeScript + Vite + Tailwind
            │
            ▼
         Vercel (SPA, /api 转发)
            │
            ▼
       Spring Boot 3 (Render)
            │
            ▼
      Supabase PostgreSQL
```

## 3. AI Agent 流程

```
User
  ↓
Context（真实用户档案 / 身体指标 / 任务 / 周报 / 记忆）
  ↓
Memory（7 类记忆：重要性衰减、相似压缩、风险标记）
  ↓
LLM（DeepSeek，Spring AI ChatClient）
  ↓
Tools（BMI / 卡路里 / 体重趋势 / 日报工具，Function Calling）
  ↓
Response（可执行建议 + Agent Action）
```

## 4. 面试重点

### 为什么不用传统聊天机器人？

传统聊天机器人是「输入 → 固定回复」，没有对用户的长期理解。FitMind AI 每次回复前会先组装真实数据上下文，再让 LLM 推理，输出的是「基于当前用户档案」的建议，而不是通用话术。

### 为什么设计 Memory？

LLM 本身无状态。Memory 让 Agent 记住用户的偏好、行为模式、阶段性策略，并通过重要性衰减、相似记忆压缩控制记忆数量与质量，让长期陪伴成为可能。

### 为什么选择 Spring Boot？

- 生态成熟：Spring AI 提供 ChatClient / Function Calling 的抽象。
- 工程化好：JPA + Flyway + 定时任务 + 统一异常处理开箱即用。
- 团队/面试认可度高：分层清晰（controller / service / repository / tools）。

### 为什么前后端分离？

- 前端（Vercel）与后端（Render）可独立部署、独立扩缩容。
- 前端专注交互，后端专注领域逻辑与 AI 编排。
- 生产链路清晰：SPA 直连 API，CORS 白名单控制跨域。

### 如何保证安全？

- 数据库账号密码、DeepSeek Key 全部走平台环境变量，不入代码。
- 生产 profile 隐藏错误详情与堆栈。
- CORS 只允许 localhost、`*.vercel.app`、`*.onrender.com`。
- 统一 ApiResponse + 全局异常处理，不向客户端泄露内部细节。

### 如何部署？

- 前端：Vercel，root=`frontend`，build=`npm run build`，output=`dist`。
- 后端：Render，root=`backend`，build=`mvn clean package`，start=`java -jar target/*.jar`。
- 数据库：Supabase PostgreSQL，Flyway V1-V6 首次启动自动迁移。
- 架构：`Vue3 → Vercel → Spring Boot → Render → Supabase PostgreSQL`。

## 5. 一句话收尾

「FitMind AI 证明了把 LLM 从『聊天窗口』放进『真实业务系统』的价值：上下文、记忆、工具与数据共同构成一个可解释、可落地的 AI Agent。」
