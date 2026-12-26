# Architecture

```text
React / Vite dashboard
  | REST (JSON + Bearer JWT)       | WebSocket (/ws?matchId&since)
  v                                v
Spring Boot controllers       MatchWebSocketHandler
  |                                ^
  +--> Auth / JWT / roles           | fanout + replay
  +--> Match + Score services       |
  +--> Predictions / leaderboard   |
  +--> Chat + moderation -----------+
  +--> Ask Match / AI service
  +--> DemoMatchService (3s scheduler)
             |
             v
       Spring Data JPA
             |
             v
           MySQL

Optional Groq API: Ask Match, per-delivery commentary, and chat moderation.
```

Ball events are persisted before broadcast. Clients reconnect with the last processed `seq`; the WebSocket handler replays persisted events with a greater sequence. Chat is persisted before a `type=chat` event is broadcast. JWT authentication is stateless; `/api/admin/**` requires the ADMIN role.
