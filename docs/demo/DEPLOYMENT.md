# FitMind AI 部署文档

## 1. 环境要求

- Node.js 20+
- npm 10+
- Java 17
- Maven 3.9+
- Docker
- Docker Compose

## 2. 配置环境变量

复制 `.env.example` 并按需填写：

```bash
cp .env.example .env
```

AI Key 可先留空，默认使用 mock Agent 逻辑。

## 3. 启动基础设施

```bash
docker compose up -d
```

如果只想启动数据库、缓存和文件存储：

```bash
docker compose up -d postgres redis minio
```

服务：

- PostgreSQL：localhost:5432
- Redis：localhost:6379
- MinIO：localhost:9000
- MinIO Console：localhost:9001

## 4. 启动后端

```bash
cd backend
mvn spring-boot:run
```

## 5. 启动前端

```bash
cd frontend
npm install
npm run dev
```

## 6. 生产构建

```bash
cd frontend
npm run build
```

```bash
cd backend
mvn clean package
```

## 7. Nginx

示例配置位于 `infra/nginx/default.conf`。

## 8. 验证

```bash
curl http://localhost:8080/api/metrics/summary
curl http://localhost:8080/api/plans/today
curl http://localhost:8080/api/agent/daily-review
```

## 9. 已知环境要求

- 后端必须使用 Java17；Java8 无法编译 record 语法，也不满足 Spring Boot 3 要求。
- 当前 ECharts 依赖存在一个上游无修复的中等 npm audit 提醒，MVP 阶段保留 ECharts，后续可通过锁定安全版本或替换图表实现处理。
