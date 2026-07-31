# FitMind AI

**Your AI Fitness Coach · 长期陪伴型 AI 健身教练 Agent**

FitMind AI 不是普通的打卡 App，而是一个**数据驱动 + LLM 增强的 AI Agent**：它记住你的身体数据、理解你的行为模式、自动生成每日任务、每周输出数据分析报告，并在你提问时结合真实健康档案给出建议。

面向人群：大体重、久坐、想减脂并建立运动习惯的技术工作者。

---

## 技术架构

```mermaid
flowchart TD
    U["用户 / 面试官浏览器"] --> FE["Vue3 + TypeScript 前端 (Nginx)"]
    FE -->|"/api 同源代理"| API["Spring Boot 3 后端"]
    API --> AGENT["Agent Orchestrator"]
    API --> CONTEXT["AgentContextService"]
    API --> REPORT["WeeklyReportAgent"]
    API --> TOOLS["Tools: BMI / 热量 / 体重分析"]
    AGENT --> MEMORY["AgentMemory (7 类记忆 + 衰减/压缩)"]
    AGENT --> CHAT["ChatClient (Spring AI · DeepSeek)"]
    CONTEXT --> DB[("PostgreSQL")]
    MEMORY --> DB
    REPORT --> DB
    TOOLS --> AGENT
    CHAT -->|"Function Calling"| TOOLS
```

**栈：** Vue3 · TypeScript · Vite · Tailwind · Pinia · ECharts · Spring Boot 3 · Java 21 · Spring AI · PostgreSQL · Flyway · Docker Compose · Nginx

---

## 核心功能

| 能力 | 说明 |
|---|---|
| 🤖 AI 健康咨询 | 输入"今天怎么减脂？"，Agent 先组装真实健康上下文（体重/BMI/任务/记忆/周报），再经 LLM（DeepSeek OpenAI 兼容）生成回复；无 Key 时自动回退到上下文模板 |
| 👤 用户画像 | `user_profiles` + `body_metrics` 真实表驱动，Dashboard 展示身高/体重/BMI/完成率/趋势 |
| 🧠 Memory 长期记忆 | 7 类记忆（PROFILE/EPISODE/STRATEGY_INSIGHT…），importance 衰减 + 相似记忆压缩成行为模式 |
| 📊 健康数据分析 | 体重趋势、完成率、周一致性评分，ECharts 可视化 |
| 📅 周报生成 | 每周自动汇总指标 + 检测行为模式 + 给出下周建议（数据驱动分析引擎） |
| ✅ 任务系统 | 每日任务生成 + 完成状态持久化（PATCH），刷新页面保持 |
| 🛠 Tool Calling | BMI / 卡路里 / 体重趋势三个工具注册为 Spring AI ToolCallback，LLM 可调用 |

---

## Agent 架构（重点）

```
用户提问
   ↓
AgentContextService —— 读取 5 张真实表（profiles/body_metrics/daily_tasks/weekly_reports/agent_memories）
   ↓
Prompt 组装 —— 角色(专业AI健身教练) + 用户数据 + 规则(可执行/不医疗诊断/结合历史/不责备)
   ↓
ChatClient (Spring AI) ── tools(BmiTool/CalorieTool/WeightAnalysisTool)
   ├─ LLM 成功 → LLM 回复
   └─ LLM 失败/无key → 回退模板（仍含真实数据上下文）
```

每日 22:00 定时复盘、周日 22:30 周报：`AgentOrchestrator.dailyReview()` + `WeeklyReportAgent.generate()`，均写入 Memory。

---

## 快速开始

### 方式一：Docker 一键启动（推荐演示）

```bash
cp .env.example .env        # 可选：填 DEEPSEEK_API_KEY
docker compose up -d --build
```

- 前端：`http://localhost/`
- 后端 API：`http://localhost:8080/api/...`
- 首次启动自动初始化数据库（`init.sql` + Flyway）

### 方式二：本地开发

```bash
# 后端（JDK 21）
cd backend
mvn spring-boot:run          # http://localhost:8080

# 前端
cd frontend
npm install
npm run dev                  # http://localhost:5173
```

本地 PostgreSQL 需存在数据库 `fitmind`（用户/密码 `fitmind`），或：
```bash
docker run -d --name fitmind-pg -e POSTGRES_DB=fitmind -e POSTGRES_USER=fitmind -e POSTGRES_PASSWORD=fitmind -p 5432:5432 postgres:16-alpine
```

---

## API 一览

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/metrics/summary` | 健康指标（真实数据） |
| GET | `/api/plans/today` | 今日任务 |
| PATCH | `/api/plans/today/tasks/{id}` | 任务完成状态 |
| GET | `/api/agent/context` | 用户完整健康上下文 |
| POST | `/api/agent/chat` | LLM 增强聊天 |
| GET | `/api/agent/daily-review` | 每日复盘 |
| GET | `/api/reports/weekly/latest` | 周报告 |
| POST | `/api/tools/bmi` `/api/tools/calories` `/api/tools/weight-analysis` | 工具 |

统一响应：`{ "success": true, "data": {...}, "message": "ok" }`；异常：`{ "success": false, "data": null, "message": "原因" }`。

---

## 部署

完整部署文档见 [DEPLOY.md](./DEPLOY.md)：服务器要求、Docker 安装、环境变量、启动命令、常见问题。

---

## 面试亮点话术

- **Agent 不是聊天机器人**：有观察（真实数据）→ 记忆（7 类记忆 + 衰减压缩）→ 上下文组装 → 计划 → 工具调用 → 回复的闭环。
- **数据驱动**：`AgentContextService` 从 5 张真实表组装上下文，无硬编码 demo 数据。
- **LLM 可插拔**：Spring AI + DeepSeek OpenAI 兼容，Key 走环境变量；无 Key 自动降级，系统始终可演示。
- **生产化**：Docker Compose 一键部署、Nginx 反向代理、Flyway 迁移、初始化 SQL、dev/prod 配置分离。

---

## License

MIT
