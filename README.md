# Krikbuzz Live 🏏

**A Full-Stack Real-Time Cricket Match Centre with AI Integration**

Krikbuzz Live is a mobile-first cricket match centre built using React, Java Spring Boot, and MySQL. It provides live match updates, ball-by-ball events, winner predictions, a leaderboard, fan chat, and AI-powered match analysis.

## Key Features

- **Live Scoreboard:** Continuously updated cricket score and match status.
- **Ball-by-Ball Feed:** View recorded deliveries and match events.
- **Real-Time Updates:** WebSocket communication with reconnect replay support.
- **User Authentication:** JWT-based signup and login with USER and ADMIN roles.
- **Match Predictions:** Submit winner predictions before the first delivery.
- **Leaderboard:** Track prediction scores and player rankings.
- **Fan Chat:** Match-based chat with rate limiting and moderation.
- **Ask the Match:** Ask natural-language questions about recorded match data using Groq AI.
- **AI Integration:** Groq API with configurable model and local fallback.
- **Demo Match Simulation:** Automated demo match with a new delivery every 3 seconds after the initial delay.

## Technology Stack

| Layer | Technologies |
|---|---|
| Frontend | React, JavaScript, Vite |
| Backend | Java 17, Spring Boot |
| Database | MySQL 8 |
| Security | Spring Security, JWT |
| APIs | REST API |
| Real-Time | WebSocket |
| AI | Groq API, GPT-OSS 120B |
| Build Tools | Maven, npm |

## Project Structure

```text
Krikbuzz-Live/
├── backend/
├── frontend/
├── database/
├── docs/
├── postman/
├── .env.example
├── .gitignore
├── BUILD-STATUS.md
├── README.md
├── run-backend.cmd
└── run-frontend.cmd
```

## Prerequisites

Install the following before running the project:

- Java 17 or later
- Maven 3.9+
- MySQL 8+
- Node.js 20+
- Git

## Setup and Installation

### 1. Clone the Repository

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
cd Krikbuzz-Live
```

### 2. Configure MySQL

1. Start MySQL Server.
2. Open MySQL Workbench.
3. Execute `database/schema.sql`.
4. Use the database named `krikbuzz`.

Hibernate is configured to update the database tables during backend startup.

### 3. Configure Backend Environment Variables

For Windows CMD:

```cmd
set DB_USERNAME=root
set DB_PASSWORD=YOUR_MYSQL_PASSWORD
set JWT_SECRET=YOUR_RANDOM_SECRET_OF_AT_LEAST_32_CHARACTERS
set DEMO_ENABLED=true
set DEMO_INITIAL_DELAY_MS=30000
```

### 4. Configure Groq AI (Optional)

Create an API key through the Groq Console:

https://console.groq.com/keys

Set the following environment variables:

```cmd
set AI_PROVIDER=groq
set AI_API_KEY=YOUR_GROQ_API_KEY
set AI_MODEL=openai/gpt-oss-120b
```

Never commit actual API keys, database passwords, or JWT secrets to GitHub.

When Groq is unavailable or not configured, the application can use its local fallback implementation.

### 5. Run the Backend

Open CMD inside the backend directory:

```cmd
cd backend
mvn spring-boot:run
```

Backend URL:

`http://localhost:8080`

Health check:

`http://localhost:8080/api/health`

Expected response:

```json
{
  "status": "ok"
}
```

### 6. Run the Frontend

Open another CMD window:

```cmd
cd frontend
npm install
npm run dev
```

Open the application:

`http://localhost:5173`

## WebSocket Integration

The application supports real-time match updates and chat events through WebSocket.

Example endpoint:

```text
ws://localhost:8080/ws?matchId=demo&since=0
```

Features include:
- Ball event broadcasting.
- Replay of missed events after reconnect.
- Chat event broadcasting.
- Sequence-based event tracking.

## AI-Powered Ask the Match

Ask the match questions such as:

- Who is winning the match?
- How many runs were scored in the latest 30 deliveries?
- How many wickets have fallen?
- Summarize the recent batting performance.

The AI integration uses stored match ball records as its data source and Groq for natural-language analysis when configured.

## Admin Setup

1. Create an account through the application.
2. Open `database/promote-admin.sql`.
3. Replace the example email with your registered account email.
4. Execute the SQL script in MySQL Workbench.
5. Log out and log in again to receive the updated ADMIN role.

## Documentation

Additional project documentation is available in the `docs/` directory:

- API reference: `docs/API.md`
- Testing guide: `docs/TESTING.md`
- Postman collection: `postman/`

## Project Verification

The following core functionality has undergone initial local testing:

- Backend startup and MySQL connectivity.
- Health endpoint.
- User signup and login.
- Live scoreboard and demo match simulation.
- WebSocket ball event delivery and reconnect replay.
- Prediction submission and leaderboard display.
- Fan chat message submission.
- Ask the Match with Groq AI integration using stored match records.

This is an educational assignment implementation. Further testing, production hardening, and deployment validation are required.

## Future Improvements

- Redis-based distributed WebSocket broadcasting.
- Integration with a live cricket data provider.
- Improved AI commentary and match insights.
- Progressive Web App (PWA) support.
- Push notifications.
- Production-grade database migrations and monitoring.

---

**Built with Java, Spring Boot, React, MySQL, WebSocket, and Groq AI.**