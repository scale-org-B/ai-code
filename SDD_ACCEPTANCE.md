# SDD Acceptance Framework

This project treats local product acceptance as part of SDD delivery. Every feature is not done until it passes the checks below in a local environment.

## Local Gate

- Backend health must pass: `GET /api/health/`.
- Backend tests must pass: `mvn.cmd -q test`.
- Frontend type check and build must pass: `npm.cmd run build`.
- Local database, Redis, and AI provider settings must be explicitly verified before testing generation flows.
- If the AI provider is unavailable, the UI must show a clear actionable error instead of appearing stuck.

## AI Runtime Gate

AI keys in chat history, shell history, or Codex context are not runtime configuration. Before accepting any generation flow, verify the backend process was started with provider settings in its own environment.

- For Kimi/Moonshot, use `https://api.moonshot.cn/v1` with a known-supported model such as `moonshot-v1-8k`.
- The backend must receive all four LangChain4j API keys: routing, chat, streaming chat, and reasoning streaming chat.
- Prefer unified deployment variables where supported: `AI_BASE_URL`, `AI_MODEL_NAME`, and `AI_API_KEY`.
- Never print raw API keys in logs, terminal summaries, screenshots, or acceptance notes. Report only presence, provider, and key length.
- A valid acceptance run must include: create app, stream generation, saved output directory, authenticated static preview, and owner download zip.

## Product Acceptance Matrix

- Auth: login, current-user loading, profile page, unauthenticated redirect, logout if touched.
- App creation: empty prompt validation, model-routing failure message, successful create route when AI config is valid.
- Chat: history loading, send message, stop generation, interrupted/error history display, preview refresh.
- Code artifacts: static preview, open in new window, download, deploy modal/URL where safe.
- App lists: home list, featured list, team list, pagination, empty states.
- App operations: like/unlike, edit, delete confirmation, public/featured state where permissions allow.
- Team collaboration: convert to team, member list, invite search, invite, remove, permission-denied state.
- Admin: user list/edit/delete, app list/edit/delete/featured, ops dashboard, generation task history.
- Responsive: at least desktop 1280px and mobile 390px smoke checks for main paths.

## ID Safety Rule

Java `Long` IDs exceed JavaScript safe integer range. Frontend code must keep app IDs as strings in routes and API calls.

- Never use `Number(appId)` for app IDs.
- Prefer `getAppIdForApi(appId)` before calling app, chat, thumb, team, download, or deploy APIs.
- Add a grep check during review: `rg -F "Number(appId)" ai-code-frontend/src`.
- If generated OpenAPI typings regress app IDs back to `number`, fix the typings or backend serialization before acceptance.

## Error Feedback Rule

Any async product action must have a visible success or failure result.

- Creation errors must include backend `message` when available.
- AI provider errors should be normalized into user-facing text.
- Historical AI error messages already stored in the database should be normalized on display.
- Buttons that start long actions must enter a loading/disabled state or show a clear error quickly.

## Evidence To Capture

- Command results for backend tests and frontend build.
- Browser snapshots for core pages: home, chat, detail/team, recommend, profile/admin when applicable.
- Database or API evidence for create/update operations when UI state is ambiguous.
- Any skipped item must include the reason, for example missing valid AI provider key or intentionally avoiding irreversible remote deploy.
