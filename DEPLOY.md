# Docker Deployment

This project is deployed with Docker Compose.

## Server Requirements

- Docker Engine
- Docker Compose v2
- Open port: `8080` by default, or the value of `APP_PORT` in `.env`

## First Deployment

```bash
git clone https://gitee.com/NormanLovePickle/ai-code.git
cd ai-code
cp .env.template .env
vim .env
bash scripts/deploy.sh
bash scripts/smoke.sh
```

Required `.env` values:

- `MYSQL_ROOT_PASSWORD`
- `AI_API_KEY`

If you use Kimi, set:

```bash
AI_BASE_URL=https://api.moonshot.cn/v1
AI_MODEL_NAME=moonshot-v1-8k
AI_API_KEY=your_kimi_key
```

If you use DeepSeek, keep:

```bash
AI_BASE_URL=https://api.deepseek.com
AI_MODEL_NAME=deepseek-chat
AI_API_KEY=your_deepseek_key
```

## One-Command Update After First Deployment

```bash
git pull --rebase gitee main && bash scripts/deploy.sh && bash scripts/smoke.sh
```

If the remote name is `origin` on your server, use:

```bash
git pull --rebase origin main && bash scripts/deploy.sh && bash scripts/smoke.sh
```

## Runtime URLs

- Web: `http://SERVER_IP:APP_PORT`
- Health check: `http://SERVER_IP:APP_PORT/api/health/`

## Operations

```bash
docker compose ps
docker compose logs -f backend
docker compose logs -f nginx
docker compose down
docker compose up -d --build
```

## Data Persistence

Docker volumes:

- `mysql_data`: MySQL data
- `redis_data`: Redis data
- `generated_apps`: generated app files

Do not remove these volumes unless you intentionally want to wipe data.

## Security Notes

- Never commit `.env`.
- Production AI request/response logs are disabled by default.
- Knife4j is disabled by default in Docker deployment.
- Do not store Git credentials in the remote URL on shared servers.
