# FitMind AI 生产接口测试清单

> 部署完成后，将 `BASE` 替换为 Render 后端地址：
> `https://<your-backend>.onrender.com`

## 1. 健康总览

```bash
curl -s https://<your-backend>.onrender.com/api/metrics/summary
```

期望：HTTP 200，JSON 包含 `success:true`、`data.heightCm`、`data.weightKg`、`data.bmi`、`data.completionRate`、`data.weightTrend`。

## 2. Agent 上下文

```bash
curl -s https://<your-backend>.onrender.com/api/agent/context
```

期望：HTTP 200，JSON 包含用户档案、今日任务、周报摘要、记忆列表。

## 3. AI 聊天

```bash
curl -s -X POST https://<your-backend>.onrender.com/api/agent/chat \
  -H "Content-Type: application/json" \
  -d '{"message":"今天怎么减脂？"}'
```

期望：HTTP 200，JSON 包含 `data.answer` 与 `data.actions`。

## 4. 任务状态更新

```bash
# 先取一个真实 task id（来自 /api/agent/context 的 todayTasks[].id）
curl -s -X PATCH https://<your-backend>.onrender.com/api/plans/today/tasks/{id} \
  -H "Content-Type: application/json" \
  -d '{"completed":true}'
```

期望：HTTP 200，JSON 返回更新后的 `DailyTask`，`status` 为 `done`。

## 5. CORS 检查

```bash
curl -s -i -X OPTIONS https://<your-backend>.onrender.com/api/metrics/summary \
  -H "Origin: https://<your-app>.vercel.app" \
  -H "Access-Control-Request-Method: GET"
```

期望：响应头包含 `Access-Control-Allow-Origin: https://<your-app>.vercel.app`，方法包含 `GET,POST,PUT,DELETE,PATCH,OPTIONS`。

## 6. 前端页面验证

- [ ] 首页 Dashboard：健康分、体重、BMI、完成率、趋势图
- [ ] 任务页：今日任务列表与完成状态
- [ ] AI 聊天页：发送消息得到个性化回复
- [ ] 统计页：周报与数据洞察
- [ ] 刷新任意二级路由（如 `/ai`）不出现 404
