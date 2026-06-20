# AuthBridge Messaging Platform

AuthBridge is a small Spring Boot enterprise application that demonstrates two-service authentication and role-based API access. It includes a User Management Service for users, roles, GitHub OAuth login, and UUID bearer tokens, plus a Message Service that validates tokens through the User Management Service before returning protected message data.

## Highlights

- Two Spring Boot services with separate Gradle builds
- MySQL schemas for users, roles, auth tokens, messages, and subscriptions
- GitHub OAuth2 login flow with short-lived application tokens
- Password-based local login endpoint for quick demos
- Role checks for subscriber, producer, and admin message access
- Docker Compose MySQL setup with seed data
- OpenAPI contract, architecture diagrams, ERD, and demo recording

## Tech Stack

- Java 21
- Spring Boot 3
- Spring Security OAuth2 Client
- Spring JDBC
- WebFlux WebClient
- MySQL 8
- Gradle

## Project Structure

```text
authbridge-messaging-platform/
  database/                    Original SQL schema scripts
  docker/mysql/init/           Docker MySQL bootstrap scripts
  docs/api/openapi.yaml        API contract for implemented endpoints
  docs/architecture/           UML, sequence, activity, ERD, and architecture diagrams
  docs/demo/authbridge-demo.mp4 Demo recording
  message-service/             Protected message API on port 9001
  user-management-service/     Auth, users, roles, and token validation on port 8080
```

## Quick Start

Start MySQL:

```powershell
docker compose up -d mysql
```

Build both services:

```powershell
cd user-management-service
.\gradlew.bat build

cd ..\message-service
.\gradlew.bat build
```

Run the User Management Service:

```powershell
cd user-management-service
$env:GITHUB_CLIENT_ID="your-github-client-id"
$env:GITHUB_CLIENT_SECRET="your-github-client-secret"
.\gradlew.bat bootRun
```

Run the Message Service in another terminal:

```powershell
cd message-service
.\gradlew.bat bootRun
```

## Demo Login Without OAuth

Use the seeded local subscriber account to get a bearer token:

```powershell
$response = Invoke-RestMethod -Method Post `
  -Uri http://localhost:8080/auth/login `
  -ContentType "application/json" `
  -Body '{"email":"subscriber@test.com","password":"password"}'

$token = $response.token
```

Call the protected message API:

```powershell
curl -H "Authorization: Bearer $token" http://localhost:9001/messages
curl -H "Authorization: Bearer $token" http://localhost:9001/messages/subscriber/44444444-4444-4444-4444-444444444444
```

The seeded subscriber account can read subscriber feeds. Producer-only endpoints return `401 Unauthorized` for that token.

## GitHub OAuth Setup

Create a GitHub OAuth app at `https://github.com/settings/developers`.

Use these values:

```text
Application name: AuthBridge Messaging Platform
Homepage URL: http://localhost:8080
Authorization callback URL: http://localhost:8080/login/oauth2/code/github
```

Set these environment variables before running `user-management-service`:

```powershell
$env:GITHUB_CLIENT_ID="your-github-client-id"
$env:GITHUB_CLIENT_SECRET="your-github-client-secret"
```

Then open:

```text
http://localhost:8080/auth/login/github
```

After login, the service creates a UUID application token and stores it in the `auth_tokens` table with a configurable expiry.

## Key Endpoints

| Service | Method | Endpoint | Purpose |
| --- | --- | --- | --- |
| User Management | GET | `/auth` | Auth flow metadata |
| User Management | POST | `/auth/login` | Issue a local password token |
| User Management | GET | `/auth/login/github` | Start GitHub OAuth login |
| User Management | GET | `/auth/validate/{token}` | Validate a token and return role/user |
| User Management | GET | `/users` | List users |
| User Management | POST | `/users` | Create user |
| User Management | GET | `/roles` | List roles |
| Message | GET | `/messages` | List all messages with a valid token |
| Message | GET | `/messages/producer/{producerId}` | Producer/admin access |
| Message | GET | `/messages/subscriber/{subscriberId}` | Subscriber/admin access |

## Configuration

Runtime configuration is environment-based. See `.env.example` for the full list.

Common variables:

```text
UMS_DB_URL
UMS_DB_USERNAME
UMS_DB_PASSWORD
MESSAGE_DB_URL
MESSAGE_DB_USERNAME
MESSAGE_DB_PASSWORD
UMS_BASE_URL
AUTH_TOKEN_TTL_SECONDS
GITHUB_CLIENT_ID
GITHUB_CLIENT_SECRET
```

## Validation

```powershell
cd user-management-service
.\gradlew.bat build

cd ..\message-service
.\gradlew.bat build
```

The services require MySQL for runtime API calls, but the builds compile independently.

