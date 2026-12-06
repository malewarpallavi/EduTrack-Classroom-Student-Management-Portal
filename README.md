# EduTrack: Classroom & Student Management Portal

A full-stack web app for running training batches. Admins manage batches and students, trainers mark daily attendance, and the system flags students whose attendance is falling behind. Access is role-based and protected with JWT authentication.

**Live demo:** https://edutrack-portal-hl9hx1qch-pallavi-malewar.vercel.app/

> **Heads-up:** the backend runs on a free instance that sleeps when idle, so the first request after a quiet period can take up to a minute. After that it responds normally.
> Login credentials are not published here. Message me on [LinkedIn](https://linkedin.com/in/pallavi-malewar) for a demo account.

![Dashboard](docs/dashboard.png)

## Table of contents

- [Features](#features)
- [System design](#system-design)
- [Tech stack](#tech-stack)
- [API overview](#api-overview)
- [Run locally](#run-locally)
- [Configuration](#configuration)
- [Deployment](#deployment)
- [Problems I solved](#problems-i-solved)
- [Known limitations and next steps](#known-limitations-and-next-steps)

## Features

- **Batch management:** create, view and delete batches with trainer, schedule and duration.
- **Student records:** each student belongs to a batch, with contact details and enrollment date. The API checks that the batch exists before saving a student.
- **Attendance:** mark each student Present, Late or Absent per day. Marking the same student and day again updates the record, and a unique database index prevents duplicates.
- **Attendance analytics:** a MongoDB aggregation computes attended days and percentage per student. Students below 75% are flagged **At risk**.
- **Authentication and roles:** login returns a signed JWT. Admins and Trainers see different controls, and the server enforces the same rules.
- **Validation and error handling:** bean validation on all inputs, with a global exception handler that returns consistent JSON errors.

![At-risk overview](docs/at-risk.png)

### Roles

| Capability | Admin | Trainer |
|---|---|---|
| Log in, view batches, students, analytics | Yes | Yes |
| Mark and correct attendance | Yes | Yes |
| Create, edit, delete batches and students | Yes | No |
| Create user accounts (`/api/users`) | Yes | No |

## System design

### Architecture

```mermaid
flowchart LR
    U[Browser] -->|HTTPS| F[React + Vite SPA<br/>Vercel]
    F -->|REST + Bearer JWT| B[Spring Boot API<br/>Render, Docker]
    B -->|MongoDB driver, TLS| M[(MongoDB Atlas)]
```

The frontend is a static single-page app. It talks to a stateless REST API, which is the only component that touches the database.

### Backend layers

```
controller/   HTTP endpoints, request validation
service/      business logic (attendance analytics)
repository/   Spring Data MongoDB repositories
model/        documents and DTOs
security/     JWT configuration, role rules, admin seeding
exception/    global JSON error handling
```

### Login and request flow

```mermaid
sequenceDiagram
    participant B as Browser
    participant A as Spring Boot API
    participant D as MongoDB
    B->>A: POST /api/auth/login (email, password)
    A->>D: find user by email
    D-->>A: user with BCrypt hash
    A->>A: verify password, sign JWT (role, 8h expiry)
    A-->>B: token, email, role
    B->>A: GET /api/batches + Authorization: Bearer token
    A->>A: validate signature and expiry, map role to authority
    A->>D: query
    D-->>A: data
    A-->>B: JSON
```

### Data model

```mermaid
erDiagram
    BATCH ||--o{ STUDENT : contains
    STUDENT ||--o{ ATTENDANCE : has
    BATCH ||--o{ ATTENDANCE : records
    BATCH {
        string id
        string name
        string trainer
        string schedule
        int durationWeeks
    }
    STUDENT {
        string id
        string name
        string contact
        date enrollmentDate
        string batchId
    }
    ATTENDANCE {
        string id
        string batchId
        string studentId
        date date
        string status
    }
    USER {
        string id
        string email
        string passwordHash
        string role
    }
```

Collections: `batches`, `students`, `attendance`, `users`. MongoDB has no foreign keys, so the API checks that referenced batches and students exist before writing.

### Security design

- **Stateless authentication.** The server keeps no sessions. The token carries the user's email and role, is signed with HS256, and expires after 8 hours.
- **Validated on every request** using Spring Security's OAuth2 resource-server support. The `role` claim is mapped to a Spring authority, and URL rules decide who can call what.
- **Passwords are hashed with BCrypt** and never returned by any endpoint.
- **Login errors are generic.** A wrong email and a wrong password return the same message, so accounts can't be enumerated.
- **CSRF protection is disabled** because auth uses a bearer token in a header, not cookies.
- **CORS is an allowlist** of the deployed frontend origin.
- **Secrets come from environment variables** and are never committed.

### Attendance analytics

The analytics endpoint runs an aggregation on the `attendance` collection:

1. `$match` the records of one batch.
2. `$group` by student, counting total records and counting Present or Late records conditionally.
3. The service merges the result with the batch's student list, so students with no records appear with 0 days and are not flagged.
4. Percentage is rounded to one decimal, and students under **75%** are marked at risk. The list is sorted lowest first.

### Key design decisions

| Decision | Why |
|---|---|
| Students and attendance are separate collections, not embedded in the batch | Attendance grows without bound, and analytics need to group by student |
| One attendance document per student per day, enforced by a unique compound index on `(studentId, date)` | The database itself rejects duplicates, even under concurrent requests |
| Marking attendance is an upsert | Corrections don't need a separate endpoint |
| "Attended" means Present or Late | Only an absence counts against a student |
| Analytics are computed on read | Simple and always current, which is fine at this scale |

### Scaling notes

The API is stateless, so it can run as several instances behind a load balancer. If attendance volume grew, the next steps would be pre-aggregated per-student counters updated on write, and an index on `(batchId, date)` for the daily lookup.

## Tech stack

| Layer | Technology |
|---|---|
| Frontend | React, Vite |
| Backend | Java 21, Spring Boot 4, Spring Web, Spring Data MongoDB, Bean Validation |
| Security | Spring Security 7 (OAuth2 resource server, HS256 JWT), BCrypt |
| Database | MongoDB (Atlas in production) |
| Deployment | Docker on Render, Vercel, MongoDB Atlas |

## API overview

All endpoints except login require `Authorization: Bearer <token>`.

| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/auth/login` | Public |
| GET | `/api/batches`, `/api/batches/{id}` | Admin, Trainer |
| POST / PUT / DELETE | `/api/batches` | Admin |
| GET | `/api/students?batchId=` | Admin, Trainer |
| POST / PUT / DELETE | `/api/students` | Admin |
| GET | `/api/attendance?batchId=&date=` | Admin, Trainer |
| POST | `/api/attendance` | Admin, Trainer |
| GET | `/api/analytics/batches/{id}/attendance` | Admin, Trainer |
| GET | `/api/analytics/batches/{id}/at-risk` | Admin, Trainer |
| GET / POST | `/api/users` | Admin |

Errors use one JSON shape, for example `{"status":400,"error":"Validation failed","fields":{"name":"Batch name is required"}}`.

## Run locally

Requirements: Java 21, Node 20+, and MongoDB running on `localhost:27017`.

**Backend**

```bash
cd edutrack
./mvnw spring-boot:run
```

On first start it creates an admin account from the defaults in the configuration table below. Change these for anything beyond local use.

**Frontend**

```bash
cd frontend
npm install
npm run dev
```

Open http://localhost:5173.

## Configuration

Backend environment variables (all have local defaults):

| Variable | Purpose |
|---|---|
| `MONGODB_URI` | MongoDB connection string, including the database name |
| `JWT_SECRET` | Token signing key, at least 32 bytes. **Set your own in production.** |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | Admin account created on first start if it doesn't exist |
| `CORS_ORIGINS` | Allowed frontend origin(s), comma-separated, no trailing slash |
| `PORT` | Server port (set by the host in production) |

Frontend: `VITE_API_URL` is the backend base URL, set at build time.

## Deployment

| Part | Host | Notes |
|---|---|---|
| Frontend | Vercel | Root directory `frontend`, `VITE_API_URL` set to the API URL |
| API | Render (Docker) | Multi-stage Dockerfile: build with a JDK image, run on a slim JRE image. A JVM heap cap keeps it inside the free tier's 512 MB |
| Database | MongoDB Atlas (free tier) | Database user with read/write access, TLS connection |

Render's free tier has no fixed outbound IP, so Atlas allows connections from any address. The database user's credentials and TLS are what protect the cluster, so a strong password matters here.

## Problems I solved

- **Spring Boot 4 property rename.** The app silently ignored `spring.data.mongodb.uri` and wrote to the default `test` database. Found by comparing the databases that existed with the ones the app should have created, then switched to `spring.mongodb.uri`.
- **Atlas access list.** The deployed API failed with an SSL handshake error because the cluster only allowed my laptop's IP. The error looks like a certificate problem, but the cause was the network allowlist.
- **CORS between two hosts.** Login failed in the browser with a 403 on the preflight request because the allowed origin didn't match the frontend's exact address (scheme, no trailing slash).
- **Duplicate submissions on a sleeping server.** Impatient double clicks created duplicate students while the free backend woke up, so write buttons are now disabled while a request is in flight.

## Known limitations and next steps

- No automated tests or CI pipeline yet.
- Deleting a batch does not delete its students or attendance records.
- Trainers can mark attendance for any batch, not only their own.
- No user-management screen. Trainer accounts are created through the API.
- The token is kept in `localStorage`, and there is no refresh-token flow.
- Planned: integration tests with GitHub Actions, Swagger/OpenAPI docs, cascade delete, per-trainer batch assignment, and a trend-based dropout-risk score.
