# Manual acceptance test checklist

1. `GET /api/health` returns HTTP 200 and `{"status":"ok"}`.
2. Signup returns HTTP 201 with a JWT. Duplicate email returns 409.
3. Login with correct password returns JWT; incorrect password returns 401.
4. Before the demo's first ball, submit a prediction with Bearer token; it returns 201. A second prediction by the same user returns 409.
5. After first ball, another prediction returns 409 (locked).
6. `GET /api/matches/demo/scoreboard` reports score, wickets, overs, run rate and latest seq.
7. Open WebSocket `/ws?matchId=demo&since=0`; receive ball events. Reconnect using last seq and verify only later events replay.
8. Send chat with token; message appears in `GET /api/chat/demo` and connected WebSocket clients receive `type=chat`.
9. Send 6 messages within 10 seconds; rate limit returns 429. Moderation can return 422.
10. Promote a test account to ADMIN using `database/promote-admin.sql`; re-login; admin simulate endpoint returns a new sequence. A normal USER receives 403.
11. Set `AI_PROVIDER=groq` and a valid `AI_API_KEY`; Ask Match uses Groq when available. Without a key, the deterministic local fallback remains available and identifies its mode.

Automated backend tests are in `backend/src/test`. Run `mvn test`; frontend production bundle uses `npm run build`.
