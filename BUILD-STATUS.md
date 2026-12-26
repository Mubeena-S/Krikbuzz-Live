# Build and verification status

## Static checks completed in the packaging environment
- `backend/pom.xml` parsed as valid XML.
- `frontend/package.json` parsed as valid JSON.
- Postman collection parsed as valid JSON.
- Placeholder database password was removed from the active configuration; DB credentials are environment variables.
- Reviewed/fixed the demo prediction window, admin simulation match ID, match-specific scoreboard, duplicate Groq call, chat WebSocket fanout, frontend WebSocket sequence handling, and frontend leaderboard.

## Checks not completed here
- `mvn test` / `mvn package`: not run because Maven is not installed and external DNS/network access to Maven Central is unavailable.
- `npm install` / `npm run build`: dependency installation timed out because external package registry access is unavailable.
- MySQL integration and browser/WebSocket end-to-end tests: cannot be run without the user's local MySQL credentials and a browser session.

## Required before submission
1. Run `mvn test` from `backend`.
2. Run `npm install` and `npm run build` from `frontend`.
3. Follow `docs/TESTING.md` and verify all flows against the user's local MySQL 8 instance.
4. If the assignment evaluator requires an actual LLM response, configure a valid Groq API key as described in README and verify the AI mode in Ask Match.

This status is intentionally explicit: source and documentation are packaged, but no unrun build or integration test is represented as passed.
