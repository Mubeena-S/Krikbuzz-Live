# Assignment requirements coverage

| Requirement | Implementation location | Verification |
|---|---|---|
| Mobile-first live dashboard | `frontend/src/App.jsx`, `frontend/src/style.css` | Open frontend at 5173; inspect narrow viewport |
| Live scoreboard | `ScoreService`, `/api/matches/{id}/scoreboard` | API test checklist 6 |
| Ball-by-ball feed | `DemoMatchService`, `BallRepository`, `/balls` | API test checklist 7 |
| Always-live demo, >= 1 ball / 3 sec | `DemoMatchService` scheduled at 3000 ms | Observe seq increments after initial 30 sec |
| JWT signup/login and roles | `AuthController`, `JwtService`, `JwtFilter`, `SecurityConfig` | Checklist 2, 3, 10 |
| WebSocket fanout and replay | `MatchWebSocketHandler` | Checklist 7 |
| Predictions and lock | `PredictionController`, `PredictionLockService` | Checklist 4, 5 |
| Leaderboard and scoring | `PredictionController`, `PredictionScoringService` | Leaderboard API; admin result API |
| Persistent chat + rate limit + moderation | `ChatController`, `ChatMessage`, `AiService` | Checklist 8, 9 |
| AI Ask grounded in match feed | `AiService`, `AskController` | Ask API; provider mode is returned |
| AI-generated delivery commentary | `AiService.commentary`, `DemoMatchService` | Configure Groq key and inspect saved commentary |
| Database schema / setup | `database/schema.sql`, JPA entities | Start backend against MySQL 8 |
| API test collection | `postman/Krikbuzz-Live.postman_collection.json` | Import into Postman |

## Known scope boundaries
- The live match is a synthetic demonstration, not a live external cricket data feed.
- One demo innings is simulated; full professional cricket scoring (extras, strike rotation, innings changes, DLS) is outside this implementation.
- Groq-backed AI features need a valid key. Local fallback behavior is intentionally available without external credentials.
- A single backend instance owns WebSocket sessions; Redis pub/sub is not included.
- PWA push and voice are optional bonus features and are not implemented.
