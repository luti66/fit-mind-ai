# FitMind AI 系统架构设计

项目名称：FitMind AI  
阶段：Phase 2 系统架构  
技术栈：Vue3、TypeScript、Vite、TailwindCSS、Pinia、Vue Router、ECharts、PWA、Java17、Spring Boot 3、Spring AI、MCP、PostgreSQL、Redis、MinIO、Docker、Nginx、OpenAI、DeepSeek、Qwen、Embedding、RAG、Memory、Function Calling

---

## 1. 架构目标

FitMind AI 的系统架构围绕“长期陪伴型 Agent”设计，而不是围绕普通 CRUD 应用设计。

核心目标：

- 支持用户健康数据长期沉淀。
- 支持 Agent 每日、每周、每月自动分析和计划调整。
- 支持 LLM 多模型调用与工具调用。
- 支持 Memory、RAG、Reflection、Planning、Task Queue。
- 支持前后端分离和 Docker 一键演示。
- 支持未来扩展 MCP 工具、可穿戴设备、教练端和商业版。

---

## 2. 总体流程图

```mermaid
flowchart TD
    U["用户"] --> FE["Vue3 PWA 前端"]
    FE --> API["Spring Boot API 网关层"]
    API --> AUTH["认证与用户模块"]
    API --> HEALTH["健康数据模块"]
    API --> PLAN["计划与任务模块"]
    API --> AGENT["AI Agent 编排模块"]
    API --> REPORT["报告与导出模块"]

    HEALTH --> PG[("PostgreSQL")]
    PLAN --> PG
    AUTH --> PG
    REPORT --> PG
    REPORT --> MINIO[("MinIO 文件存储")]

    AGENT --> MEMORY["Memory 服务"]
    AGENT --> RAG["RAG 知识检索"]
    AGENT --> TOOL["MCP / Function Tools"]
    AGENT --> LLM["模型路由 OpenAI / DeepSeek / Qwen"]
    AGENT --> QUEUE["任务队列 Redis"]

    MEMORY --> PG
    MEMORY --> VECTOR[("Embedding 向量存储")]
    RAG --> VECTOR
    TOOL --> BMI["BMI 工具"]
    TOOL --> CAL["卡路里工具"]
    TOOL --> FOOD["食物数据库"]
    TOOL --> SPORT["运动数据库"]
    TOOL --> WEATHER["天气 API"]
    TOOL --> MAP["地图 API"]
    TOOL --> EXPORT["Markdown/PDF/Excel/PPT 导出"]

    QUEUE --> SCHED["定时任务调度"]
    SCHED --> AGENT
```

---

## 3. C4 风格模块图

```mermaid
flowchart LR
    subgraph Client["客户端"]
        Web["FitMind Web/PWA"]
    end

    subgraph Backend["后端服务"]
        Api["REST API"]
        Auth["Auth Service"]
        User["User Profile Service"]
        Metrics["Health Metrics Service"]
        Task["Task & Plan Service"]
        Agent["Agent Orchestrator"]
        Report["Report Service"]
        ToolGateway["Tool Gateway"]
    end

    subgraph AI["AI 能力层"]
        Prompt["Prompt Registry"]
        ModelRouter["Model Router"]
        Memory["Memory Manager"]
        Reflection["Reflection Engine"]
        Planner["Planning Engine"]
        Evaluator["Evaluation Engine"]
        Rag["RAG Retriever"]
    end

    subgraph Data["数据层"]
        Pg[("PostgreSQL")]
        Redis[("Redis")]
        Minio[("MinIO")]
        Vector[("Vector Store")]
    end

    Web --> Api
    Api --> Auth
    Api --> User
    Api --> Metrics
    Api --> Task
    Api --> Agent
    Api --> Report
    Agent --> Prompt
    Agent --> ModelRouter
    Agent --> Memory
    Agent --> Reflection
    Agent --> Planner
    Agent --> Evaluator
    Agent --> Rag
    Agent --> ToolGateway
    Auth --> Pg
    User --> Pg
    Metrics --> Pg
    Task --> Pg
    Report --> Pg
    Report --> Minio
    Memory --> Pg
    Memory --> Vector
    Rag --> Vector
    Agent --> Redis
```

---

## 4. Agent 流程图

```mermaid
flowchart TD
    Start["触发事件"] --> Trigger{"触发类型"}
    Trigger -->|"用户输入"| Chat["对话理解"]
    Trigger -->|"每日 22:00"| Daily["每日复盘"]
    Trigger -->|"每周日"| Weekly["周计划复盘"]
    Trigger -->|"数据更新"| Observe["观察新数据"]
    Trigger -->|"未记录超时"| Reminder["提醒判断"]

    Chat --> LoadMemory["加载用户 Memory"]
    Daily --> LoadMemory
    Weekly --> LoadMemory
    Observe --> LoadMemory
    Reminder --> LoadMemory

    LoadMemory --> Retrieve["RAG 检索相关知识"]
    Retrieve --> Reason["Reasoning 分析"]
    Reason --> NeedTool{"需要工具?"}
    NeedTool -->|"是"| CallTool["调用 BMI/卡路里/天气/运动/食物/导出工具"]
    NeedTool -->|"否"| Plan
    CallTool --> Plan["生成或调整计划"]

    Plan --> Reflect["Self Reflection 自检"]
    Reflect --> Safe{"安全且可执行?"}
    Safe -->|"否"| Revise["降级或重写建议"]
    Revise --> Reflect
    Safe -->|"是"| Action["写入任务队列/生成提醒/报告/建议"]

    Action --> SaveMemory["更新 Memory"]
    SaveMemory --> Evaluate["Evaluation 记录结果"]
    Evaluate --> End["完成"]
```

---

## 5. 数据库 ER 图

```mermaid
erDiagram
    users ||--|| user_profiles : has
    users ||--o{ body_metrics : records
    users ||--o{ food_logs : records
    users ||--o{ workout_logs : records
    users ||--o{ sleep_logs : records
    users ||--o{ mood_logs : records
    users ||--o{ goals : owns
    users ||--o{ plans : owns
    plans ||--o{ daily_tasks : contains
    users ||--o{ agent_memories : owns
    users ||--o{ agent_events : triggers
    agent_events ||--o{ agent_actions : produces
    users ||--o{ reports : owns
    users ||--o{ rewards : earns
    users ||--o{ chat_sessions : owns
    chat_sessions ||--o{ chat_messages : contains

    users {
        uuid id PK
        string email
        string password_hash
        string display_name
        string locale
        string timezone
        datetime created_at
        datetime updated_at
    }

    user_profiles {
        uuid id PK
        uuid user_id FK
        int height_cm
        decimal initial_weight_kg
        string occupation
        string fitness_level
        string primary_goal
        jsonb preferences
        jsonb risk_flags
    }

    body_metrics {
        uuid id PK
        uuid user_id FK
        date recorded_date
        decimal weight_kg
        decimal body_fat_percent
        decimal waist_cm
        decimal bmi
        string source
    }

    food_logs {
        uuid id PK
        uuid user_id FK
        datetime eaten_at
        string meal_type
        string food_name
        decimal calories
        decimal protein_g
        decimal fat_g
        decimal carbs_g
        string note
    }

    workout_logs {
        uuid id PK
        uuid user_id FK
        datetime started_at
        string workout_type
        int duration_minutes
        int calories_burned
        int intensity
        string note
    }

    sleep_logs {
        uuid id PK
        uuid user_id FK
        date sleep_date
        decimal hours
        int quality_score
        string note
    }

    mood_logs {
        uuid id PK
        uuid user_id FK
        datetime logged_at
        string mood
        int stress_level
        string note
    }

    goals {
        uuid id PK
        uuid user_id FK
        string goal_type
        string title
        decimal target_value
        date target_date
        string status
    }

    plans {
        uuid id PK
        uuid user_id FK
        string plan_type
        date start_date
        date end_date
        string status
        jsonb strategy
    }

    daily_tasks {
        uuid id PK
        uuid plan_id FK
        uuid user_id FK
        date task_date
        string title
        string task_type
        int difficulty
        string status
        jsonb metadata
    }

    agent_memories {
        uuid id PK
        uuid user_id FK
        string memory_type
        text content
        decimal importance
        string source
        datetime created_at
    }

    agent_events {
        uuid id PK
        uuid user_id FK
        string event_type
        jsonb payload
        datetime created_at
    }

    agent_actions {
        uuid id PK
        uuid agent_event_id FK
        uuid user_id FK
        string action_type
        jsonb payload
        string status
        datetime scheduled_at
        datetime executed_at
    }

    reports {
        uuid id PK
        uuid user_id FK
        string report_type
        date period_start
        date period_end
        text content_md
        string file_url
    }

    rewards {
        uuid id PK
        uuid user_id FK
        string reward_type
        string title
        string description
        datetime earned_at
    }

    chat_sessions {
        uuid id PK
        uuid user_id FK
        string title
        datetime created_at
    }

    chat_messages {
        uuid id PK
        uuid session_id FK
        string role
        text content
        jsonb metadata
        datetime created_at
    }
```

---

## 6. 后端模块关系

```mermaid
flowchart TD
    Controller["Controller 层"] --> AppService["Application Service 层"]
    AppService --> Domain["Domain Service 层"]
    Domain --> Repository["Repository 层"]
    Repository --> Database[("PostgreSQL")]

    AppService --> Agent["Agent Orchestrator"]
    Agent --> Memory["Memory Manager"]
    Agent --> Planner["Planning Engine"]
    Agent --> Reflection["Reflection Engine"]
    Agent --> Evaluation["Evaluation Engine"]
    Agent --> ToolGateway["Tool Gateway"]
    Agent --> ModelRouter["Model Router"]

    ToolGateway --> MCP["MCP Server"]
    ToolGateway --> InternalTools["内部 Function Tools"]
    ModelRouter --> Providers["OpenAI / DeepSeek / Qwen"]
    Memory --> Vector["Embedding / Vector Store"]
    AppService --> Redis[("Redis Queue / Cache")]
```

### 6.1 模块职责

- auth：登录、注册、Token、权限。
- user：用户档案、偏好、风险标记。
- metrics：体重、BMI、体脂、睡眠、情绪、饮食、运动数据。
- plan：长期目标、周计划、每日任务。
- agent：Agent 编排、推理、计划、反思、行动。
- memory：长期记忆、短期上下文、Embedding。
- tools：BMI、卡路里、天气、地图、运动、食物、导出工具。
- report：日报、周报、月报、文件导出。
- reward：奖励、里程碑、成长记录。
- chat：AI 聊天与会话历史。
- scheduler：定时任务、22:00 复盘、提醒队列。

---

## 7. 前端模块关系

```mermaid
flowchart TD
    App["App.vue"] --> Router["Vue Router"]
    Router --> Home["首页"]
    Router --> Dashboard["Dashboard"]
    Router --> Tasks["每日任务"]
    Router --> Training["训练计划"]
    Router --> Food["饮食记录"]
    Router --> Analytics["统计分析"]
    Router --> Ai["AI 分析/聊天/建议"]
    Router --> Growth["成长记录/奖励"]
    Router --> Settings["设置"]

    Home --> Store["Pinia Stores"]
    Dashboard --> Store
    Tasks --> Store
    Training --> Store
    Food --> Store
    Analytics --> Store
    Ai --> Store
    Growth --> Store
    Settings --> Store

    Store --> ApiClient["API Client"]
    Analytics --> Charts["ECharts"]
    App --> Pwa["PWA Service Worker"]
```

### 7.1 前端 Store

- authStore
- userStore
- dashboardStore
- taskStore
- trainingStore
- foodStore
- metricsStore
- aiStore
- reportStore
- rewardStore
- themeStore

---

## 8. 项目目录

```text
fitmind-ai/
  README.md
  TODO.md
  docker-compose.yml
  .env.example
  docs/
    product/
      PRODUCT_DESIGN.md
    architecture/
      SYSTEM_ARCHITECTURE.md
    design/
    prompts/
    demo/
  frontend/
    package.json
    vite.config.ts
    index.html
    src/
      app/
      assets/
      components/
      layouts/
      router/
      stores/
      services/
      views/
      charts/
      styles/
      pwa/
      types/
  backend/
    pom.xml
    src/main/java/com/fitmind/
      FitMindApplication.java
      auth/
      user/
      metrics/
      plan/
      agent/
      memory/
      tools/
      report/
      reward/
      chat/
      scheduler/
      common/
    src/main/resources/
      application.yml
      db/migration/
  infra/
    nginx/
    postgres/
    redis/
    minio/
    docker/
```

---

## 9. Agent 内部状态模型

```mermaid
stateDiagram-v2
    [*] --> Idle
    Idle --> Observing: 新数据/定时任务/用户消息
    Observing --> Reasoning: 汇总上下文
    Reasoning --> ToolCalling: 需要外部工具
    ToolCalling --> Reasoning: 工具结果返回
    Reasoning --> Planning: 形成计划
    Planning --> Reflecting: 自我检查
    Reflecting --> Planning: 不安全或不可执行
    Reflecting --> Acting: 通过检查
    Acting --> Evaluating: 写入任务/提醒/报告
    Evaluating --> Memorizing: 记录结果
    Memorizing --> Idle
```

---

## 10. 关键业务闭环

### 10.1 每日 22:00 复盘闭环

```mermaid
sequenceDiagram
    participant Scheduler as 定时任务
    participant Agent as Agent Orchestrator
    participant Data as 健康数据服务
    participant Memory as Memory
    participant LLM as LLM
    participant Task as 任务服务
    participant Report as 报告服务

    Scheduler->>Agent: 触发每日复盘
    Agent->>Data: 拉取今日体重/饮食/运动/睡眠/情绪/任务
    Agent->>Memory: 拉取长期记忆与近期失败模式
    Agent->>LLM: 分析完成率、原因、风险和明日建议
    LLM-->>Agent: 返回复盘与计划
    Agent->>Task: 写入明日任务
    Agent->>Report: 生成日报
    Agent->>Memory: 写入今日观察和有效策略
```

### 10.2 连续三天未完成调整闭环

```mermaid
flowchart TD
    A["检测连续三天低完成率"] --> B["分析未完成原因"]
    B --> C{"主要原因"}
    C -->|"任务过重"| D["降低任务难度和数量"]
    C -->|"时间不足"| E["改为碎片化 5-10 分钟任务"]
    C -->|"身体不适"| F["切换恢复与拉伸任务"]
    C -->|"情绪压力"| G["减少训练目标，增加情绪支持"]
    C -->|"记录负担"| H["改为一键记录或估算"]
    D --> I["生成新周计划"]
    E --> I
    F --> I
    G --> I
    H --> I
    I --> J["生成解释：为什么这样调整"]
    J --> K["写入任务队列和 Memory"]
```

---

## 11. 技术选型说明

### 11.1 前端

- Vue3：组合式 API，适合模块化页面。
- TypeScript：提升长期维护质量。
- Vite：开发体验快，适合演示。
- TailwindCSS：快速实现 Apple / Linear / Notion 风格。
- Pinia：轻量状态管理。
- Vue Router：页面路由。
- ECharts：健康趋势图表。
- PWA：支持桌面和移动端安装。

### 11.2 后端

- Java17：稳定、现代、适合面试展示。
- Spring Boot 3：成熟生态。
- Spring AI：统一模型与工具调用。
- PostgreSQL：结构化健康数据和 JSONB 策略字段。
- Redis：缓存、任务队列、提醒调度辅助。
- MinIO：报告和导出文件存储。
- Docker + Nginx：一键部署与反向代理。

### 11.3 AI

- OpenAI：高质量推理与对话。
- DeepSeek：中文与推理成本优化。
- Qwen：中文场景、本地生态和备选模型。
- Embedding：Memory 与 RAG 检索。
- Function Calling：调用内部工具。
- MCP Server：标准化外部工具接入。

---

## 12. 安全与合规边界

- 健康建议必须带有非医疗诊断边界。
- 大体重训练计划默认低冲击。
- 用户数据可导出、可删除。
- 敏感配置放入环境变量。
- AI 输出经过安全策略校验。
- 企业版只展示匿名聚合数据。

---

## 13. 第二阶段结论

FitMind AI 的架构核心是 Agent Orchestrator。

所有业务模块不是孤立存在，而是服务于一个闭环：

观察数据 -> 加载记忆 -> 推理分析 -> 调用工具 -> 制定计划 -> 自我反思 -> 执行动作 -> 评估结果 -> 更新记忆。

下一阶段进入 UI 设计，建立 Apple + Linear + Notion 风格的页面体系和设计系统。
