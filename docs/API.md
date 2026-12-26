# Krikbuzz Live API reference

Base URL: `http://localhost:8080`

| Method | Endpoint | Auth | Purpose |
|---|---|---|---|
| GET | `/api/health` | No | Health check |
| POST | `/api/auth/signup` | No | Create account; returns JWT |
| POST | `/api/auth/login` | No | Login; returns JWT |
| GET | `/api/matches` | No | Demo match list |
| GET | `/api/matches/{id}` | No | Match summary |
| GET | `/api/matches/{id}/scoreboard` | No | Score, overs, run rate |
| GET | `/api/matches/{id}/balls?since=0` | No | Ball feed / replay |
| POST | `/api/predictions` | Bearer | Submit one winner prediction before first ball |
| GET | `/api/predictions/{id}` | No | Match predictions |
| GET | `/api/leaderboard/{id}` | No | Points leaderboard |
| GET | `/api/chat/{id}` | No | Chat history |
| POST | `/api/chat` | Bearer | Send moderated chat message |
| POST | `/api/ask` | No | Ask grounded question about stored match feed |
| POST | `/api/admin/simulate/{id}` | ADMIN | Add a manual demo delivery |
| POST | `/api/admin/matches/{id}/result` | ADMIN | Score predictions (10 points for exact winner) |

Signup JSON: `{"name":"Demo User","email":"demo@example.com","password":"StrongPass123"}`
Login JSON: `{"email":"demo@example.com","password":"StrongPass123"}`
Prediction JSON: `{"matchId":"demo","predictedOutcome":"India"}`
Chat JSON: `{"matchId":"demo","message":"Come on India!"}`
Ask JSON: `{"matchId":"demo","question":"How many wickets in the latest feed?"}`

WebSocket: `ws://localhost:8080/ws?matchId=demo&since=0`. Ball messages contain `type=ball` and monotonically increasing `seq`; chat messages contain `type=chat`. Reconnect with the last processed ball sequence to replay missed deliveries.

The demo simulator waits 30 seconds before its first ball, giving users time to submit predictions. Predictions lock after the first persisted delivery.
