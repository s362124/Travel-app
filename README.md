# Travel Deals Explorer

Travel Deals Explorer is a small, recruiter-friendly fullstack app focused on clean architecture, API boundaries, and shipping quality.

It includes:
- flight search (demo-first, live provider optional)
- results filtering and sorting
- saved trips persisted in PostgreSQL

## Portfolio Reviewer Note

This project runs in `demo` mode by default so reviewers can run it immediately without creating third-party accounts or adding API secrets.

Live provider integration is still implemented (`amadeus` mode) and can be enabled with environment variables to demonstrate external API integration skills.

## MVP Features

- Search flights by `origin`, `destination`, `departureDate`, and optional `returnDate`
- Airport suggestions in the home search form
- Search options: `travelClass`, `nonStop`
- Results with airline, times, duration, and price
- Client-side filters (airline, time window, duration) and sorting (price, duration)
- Save offer to favorites and remove later

## Tech Stack

- Frontend: React + TypeScript + Vite + React Router
- Backend: Java 17+, Spring Boot, Bean Validation, OpenAPI/Swagger
- Database: PostgreSQL + Flyway
- Tests: JUnit + Testcontainers (backend), Vitest utility test (frontend)
- Infra: Docker Compose

## Architecture Overview

Backend layers:
- `api`: REST controllers, DTOs, exception handling
- `application`: use-case services (`FlightSearchService`, `SavedTripService`)
- `domain`: business concepts (`FlightOffer`, `Airport`, `Route`, `Price`, `SavedTrip`) and ports
- `infrastructure`: provider clients, persistence adapter, repositories, config

This keeps domain modeling independent from transport and storage concerns.

## External API Integration

The backend owns flight-provider access. Frontend never calls providers directly.

`FlightSearchGateway` has two implementations:
- `demo` (default): returns realistic deterministic demo offers
- `amadeus` (optional): calls Amadeus Self-Service API

To run with live Amadeus, set:
- `FLIGHT_SEARCH_PROVIDER=amadeus`
- `AMADEUS_CLIENT_ID`
- `AMADEUS_CLIENT_SECRET`
- optional `AMADEUS_BASE_URL` (defaults to test environment)

## REST API

- `GET /api/flights/search?origin=JFK&destination=LAX&departureDate=2026-04-10&returnDate=2026-04-18&nonStop=true&travelClass=ECONOMY`
- `POST /api/saved-trips`
- `GET /api/saved-trips`
- `DELETE /api/saved-trips/{id}`

Swagger UI:
- `http://localhost:8080/swagger-ui.html`

## Local Run

Prerequisites:
- Java 17+
- Maven (`mvn` available in terminal)
- Node.js 18+
- Docker Desktop

### 1) Start PostgreSQL

```bash
# from project root (folder containing docker-compose.yml)
docker compose up -d
```

### 2) Start backend (demo mode by default)

```bash
cd backend
mvn spring-boot:run
```

Backend URL: `http://localhost:8080`

PowerShell (explicit demo mode, recommended if you previously exported live provider variables):

```powershell
$env:FLIGHT_SEARCH_PROVIDER="demo"
Remove-Item Env:AMADEUS_CLIENT_ID -ErrorAction SilentlyContinue
Remove-Item Env:AMADEUS_CLIENT_SECRET -ErrorAction SilentlyContinue
cd backend
mvn spring-boot:run
```

### 3) Start frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend URL: `http://localhost:5173`

Optional API base override:

```bash
VITE_API_BASE_URL=http://localhost:8080
```

## Optional Live Provider Mode (Amadeus)

PowerShell:

```powershell
$env:FLIGHT_SEARCH_PROVIDER="amadeus"
$env:AMADEUS_CLIENT_ID="your_real_key"
$env:AMADEUS_CLIENT_SECRET="your_real_secret"
$env:AMADEUS_BASE_URL="https://test.api.amadeus.com"
cd backend
mvn spring-boot:run
```

## Run Tests

Backend:

```bash
cd backend
mvn test
```

Frontend:

```bash
cd frontend
npm test
```

## Notes

- Flyway migration: `backend/src/main/resources/db/migration/V1__create_saved_trips.sql`
- Docker maps PostgreSQL to host port `55432`
- Saved trips are returned newest-first
