# Dev Radar 

Dev Radar is a Spring Boot service that tracks software engineering job openings from selected company Greenhouse boards, stores newly discovered listings in PostgreSQL, and posts matching roles to a Discord channel.

The project is designed to run continuously in the background. On a schedule, it fetches jobs from configured sources, skips listings that have already been seen, filters for engineering-focused roles, and sends notifications for fresh matches.

## Features ✨

- Collects jobs from Greenhouse-hosted company boards
- Polls automatically on a fixed schedule
- Persists discovered jobs in PostgreSQL to avoid duplicate notifications
- Filters notifications to engineering and developer-oriented roles
- Sends job alerts to a Discord channel using embeds
- Uses Flyway for database migrations

## Current Sources 🌐

At the moment, the application collects jobs from these Greenhouse boards:

- Stripe
- Airbnb
- Databricks

These sources are defined in `src/main/java/org/kiyoshi87/devradar/collector/greenhouse/constants/GreenhouseBoardConstants.java`.

## Tech Stack 🛠️

- Java 21
- Spring Boot 3
- Spring Web
- Spring Data JPA
- PostgreSQL
- Flyway
- JDA (Java Discord API)
- Maven
- Docker Compose for local database services

## How It Works ⚙️

1. The scheduler starts after an initial delay of 1 minute.
2. Job collection runs every 15 minutes.
3. Jobs are fetched from configured Greenhouse boards.
4. Existing jobs are detected by external ID and source.
5. Only newly discovered jobs are saved.
6. Saved jobs are filtered against engineering-related keywords.
7. Matching jobs are posted to the configured Discord channel.

## Prerequisites ✅

Before running the project, make sure you have:

- Java 21 installed
- Docker and Docker Compose installed
- A PostgreSQL instance available locally or via Docker
- A Discord bot token
- A Discord channel ID where notifications should be sent

## Configuration 🔧

Create a `.env` file in the project root based on `.env.example`:

```bash
cp .env.example .env
```

If you are on Windows PowerShell:

```powershell
Copy-Item .env.example .env
```

### Environment Variables

| Variable | Description |
| --- | --- |
| `POSTGRES_URL` | JDBC URL for the PostgreSQL database |
| `POSTGRES_USER` | PostgreSQL username |
| `POSTGRES_PASSWORD` | PostgreSQL password |
| `PGADMIN_DEFAULT_EMAIL` | Login email for pgAdmin |
| `PGADMIN_DEFAULT_PASSWORD` | Login password for pgAdmin |
| `DISCORD_BOT_TOKEN` | Token for your Discord bot |
| `DISCORD_CHANNEL_ID` | Target Discord channel ID for job notifications |

Example values are already included in `.env.example`.

## Running the Project 🚀

### 1. Start PostgreSQL with Docker Compose

```bash
docker compose up -d
```

This starts:

- PostgreSQL on `localhost:5432`
- pgAdmin on [http://localhost:5050](http://localhost:5050)

### 2. Run the Spring Boot application

Using the Maven wrapper:

```bash
./mvnw spring-boot:run
```

On Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

The application will:

- connect to PostgreSQL using the configured environment variables
- apply Flyway migrations on startup
- begin scheduled job collection

## Running Tests 🧪

```bash
./mvnw test
```

On Windows PowerShell:

```powershell
.\mvnw.cmd test
```

## Database 🗄️

Flyway migrations live in:

`src/main/resources/db/migration`

The current schema stores collected jobs so the service can identify new listings and prevent duplicate notifications across polling cycles.

## Discord Setup Notes 💬

To use Discord notifications, you will need a bot with permission to send messages in your target channel. Make sure:

- the bot token is valid
- the bot has access to the server
- the bot can post messages in the configured channel
- `DISCORD_CHANNEL_ID` matches the destination channel

## Project Structure 📁

```text
src/main/java/org/kiyoshi87/devradar
├── collector        # Job collection and scheduling
├── collector/greenhouse
│   ├── constants    # Configured Greenhouse boards
│   └── dto          # Greenhouse API DTOs
├── config           # Spring configuration
├── discord          # Discord integration and embed creation
├── exception        # Error handling
├── job              # Job entities, DTOs, repository, mapping
└── notification     # Notification filtering and dispatch
```

## Local Development Notes 🧭

- The application sets the default JVM timezone to `Asia/Kolkata`.
- Test execution is also configured to run in the `Asia/Kolkata` timezone.
- The included `Dockerfile` is currently a placeholder and is not yet set up to build and run the app container itself.

## Possible Next Improvements (Personal Note) 💡

- Add support for more job boards or companies
- Make tracked boards configurable through application properties or the database
- Add REST endpoints or a simple dashboard for visibility
- Add health checks and observability
- Package the application with a production-ready Docker image