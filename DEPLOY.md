# FitMind AI 云部署指南（DEPLOY.md）

> 目标架构：**Vercel（前端）+ Render（后端）+ Supabase PostgreSQL（数据库）**
> 最终获得一个可以发送给面试官访问的 Demo URL。

```
浏览器
  │
  ▼  https://<your-app>.vercel.app
Vercel (Vue3 dist, SPA)
  │  /api -> VITE_API_BASE_URL
  ▼  https://<your-backend>.onrender.com
Render (Spring Boot, java -jar)
  │  DATABASE_URL (jdbc:postgresql://...sslmode=require)
  ▼
Supabase PostgreSQL
```

---

## 1. 创建 Supabase 数据库

1. 打开 [supabase.com](https://supabase.com) → New project（免费版即可）。
2. 记下 **Project Settings → Database → Connection string**，形如：
   ```
   postgresql://postgres.xxxx:密码@aws-0-xx.pooler.supabase.com:6543/postgres
   ```
3. 转换成 **JDBC 格式**（Render 后端用）：
   ```
   jdbc:postgresql://db.xxxx.supabase.co:5432/postgres?sslmode=require&user=postgres&password=你的密码
   ```
   > 生产不要走 Pooler（6543 是事务池，DDL/Flyway 建议走直连 5432）。也可在 Render 用环境变量分别传
   > `DATABASE_USERNAME` / `DATABASE_PASSWORD` / `DATABASE_URL`（URL 不带用户名密码）。

4. 后端启动时 **Flyway 会自动执行 V1–V6 迁移**（建表 + 演示数据），无需手动建表。
   - 迁移已本地验证可在空库顺序执行（V4/V6 幂等种子）。
   - 也可手动先在 Supabase SQL Editor 执行 `infra/postgres/init.sql`（与迁移等价，幂等）。

---

## 2. 配置环境变量（Render）

在 Render 后端服务的 **Environment** 中配置：

| Key | 示例 / 说明 |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `DATABASE_URL` | `jdbc:postgresql://db.xxxx.supabase.co:5432/postgres?sslmode=require` |
| `DATABASE_USERNAME` | `postgres` |
| `DATABASE_PASSWORD` | Supabase 数据库密码 |
| `DEEPSEEK_API_KEY` | 可选，`sk-...`；不填则聊天走模板回退 |
| `DEEPSEEK_BASE_URL` | `https://api.deepseek.com`（默认） |
| `DEEPSEEK_MODEL` | `deepseek-chat`（默认） |
| `CORS_ALLOWED_ORIGINS` | 默认已含 `https://*.vercel.app`；如需自定义域名请追加 |

> 密钥只存于平台环境变量，绝不写入代码或镜像。

---

## 3. 部署 Render 后端

方式 A（推荐）：在 Render 仪表盘 **New → Blueprint**，上传仓库后选 `render.yaml`（已提供）。

方式 B（手动）：
1. **New → Web Service**，连接 GitHub 仓库，Root Directory 填 `backend`。
2. Runtime 选 **Java**（Render 自带 Maven）。
3. Build Command：`mvn clean package`
4. Start Command：`java -jar target/*.jar`
5. 填入上表环境变量。
6. Deploy，等待构建完成，得到 URL：`https://<your-backend>.onrender.com`。

验证后端：
```bash
curl https://<your-backend>.onrender.com/api/metrics/summary
# => {"success":true,"data":{...},"message":"ok"}
curl -X POST https://<your-backend>.onrender.com/api/agent/chat \
  -H "Content-Type: application/json" \
  -d '{"message":"今天怎么减脂？"}'
```

---

## 4. 部署 Vercel 前端

1. 修改 `frontend/.env.production`，把 `VITE_API_BASE_URL` 改为 Render 后端地址：
   ```
   VITE_API_BASE_URL=https://<your-backend>.onrender.com
   ```
2. 在 [vercel.com](https://vercel.com) **Add New → Project**，导入仓库，Root Directory 选 `frontend`。
3. 构建会自动使用 `vercel.json`（framework=vite，SPA rewrite）。
4. 如需在 Vercel 面板覆盖，添加环境变量 `VITE_API_BASE_URL`（Production）。
5. Deploy，得到 URL：`https://<your-app>.vercel.app`。

---

## 5. 测试接口

```bash
# 前端可达
curl -I https://<your-app>.vercel.app/

# 后端经前端同源/直连（CORS 已允许 vercel.app）
curl https://<your-app>.vercel.app/api/metrics/summary

# 完整链路（浏览器）
#   1) Dashboard：健康分 / 体重 / BMI / 完成率 / 趋势
#   2) AI 聊天：输入「今天怎么减脂？」→ 返回含体重/任务/记忆/周报的回复
#   3) 数据统计：周报告（评估/一致性/指标/下周建议）
```

---

## 常见问题

**Q1: 前端能开但数据为空 / 接口 404**
- 检查 `.env.production` 的 `VITE_API_BASE_URL` 是否指向 Render 地址；Vercel 环境变量覆盖优先级更高。

**Q2: Render 启动失败 / 数据库连接错误**
- `docker compose logs backend` 不适用；在 Render 看构建/运行日志。
- 确认 `DATABASE_URL` 是 JDBC 格式且带 `?sslmode=require`；确认用户名/密码正确。
- Flyway 首次运行需要连接权限：Supabase 的 `postgres` 用户默认有 `public` schema 权限。

**Q3: CORS 报错**
- 默认允许 `https://*.vercel.app` 与 `https://*.onrender.com`。
- 自定义域名：在 Render 加环境变量 `CORS_ALLOWED_ORIGINS=https://你的域名`。

**Q4: 聊天回复是模板**
- `DEEPSEEK_API_KEY` 未配置或网络不通。无 Key 时系统自动回退（回复仍含真实用户数据上下文），Demo 可正常演示。

**Q5: 免费额度**
- Render free 实例休眠后首次请求会慢（约 30–60s 冷启动）；面试前先访问一次预热。

**Q6: 想本地 Docker 方式部署**
- 项目仍支持 `docker compose up -d --build`（三服务方案），见仓库旧版 Docker 配置。
