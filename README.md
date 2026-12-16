# Task Assignment Management System — Backend (FSD-18)

## Project Overview
A Spring Boot + MongoDB REST API for **FSD-18: Task Assignment Management System** that allows **MANAGER** users to create, schedule, and assign tasks to **MEMBER** users, while **MEMBER** users view their assigned tasks and update progress.

### Critical Business Rule
- **Date Validation**: A task `deadline` must not be earlier than its `assignmentDate`. Any create or update request violating `deadline >= assignmentDate` is rejected with `400 Bad Request`.

## Tech Stack
- **Java 21** / **Spring Boot 3.5.7**
- **Spring Security** + **JWT (`jjwt 0.12.6`)** stored in an **HttpOnly Cookie** (`accessToken`)
- **CSRF Protection** (`CookieCsrfTokenRepository`, `XSRF-TOKEN` cookie + `X-XSRF-TOKEN` header)
- **MongoDB** (`spring-boot-starter-data-mongodb`, two collections: `users` and `tasks`)
- **Swagger UI / OpenAPI 3** (`springdoc-openapi-starter-webmvc-ui`)
- **Jakarta Bean Validation** & **Lombok**

## User Roles & Permissions
| Role | Capabilities |
|---|---|
| `MANAGER` | Register, login, view all users & active members, update user status, create tasks with `assignmentDate` & `deadline`, assign/reassign tasks to `MEMBER`s, view all tasks, update/delete tasks, update progress |
| `MEMBER` | Register, login, view **only** tasks assigned to themselves, update progress (`status`, `progressPercentage`, `progressNote`) on their own assigned tasks |

## Database Collections (MongoDB)
1. **`users`**
   - `id`, `name`, `email` (unique index), `passwordHash` (BCrypt), `role` (`MANAGER` | `MEMBER`), `active`, `createdAt`, `updatedAt`
2. **`tasks`**
   - `id`, `taskNo` (unique index, e.g. `TSK-2026-000001`), `title`, `description`, `status` (`TODO` | `IN_PROGRESS` | `COMPLETED`), `priority` (`LOW` | `MEDIUM` | `HIGH` | `CRITICAL`), `assignmentDate`, `deadline`, `progressPercentage` (0-100), `progressNote`, `createdBy` (`{ userId, name, email }`), `assignedTo` (`{ userId, name, email }`), `createdAt`, `updatedAt`

## API Endpoints
All mutating requests (`POST`, `PUT`, `PATCH`, `DELETE`) require the `X-XSRF-TOKEN` header matching the `XSRF-TOKEN` cookie (fetch first via `GET /api/auth/csrf`).

### Authentication (`/api/auth`)
- `GET /api/auth/csrf` — Issue `XSRF-TOKEN` cookie and return token
- `POST /api/auth/register` — Register a `MANAGER` or `MEMBER`
- `POST /api/auth/login` — Authenticate and set `HttpOnly` `accessToken` cookie
- `POST /api/auth/logout` — Clear `accessToken` cookie
- `GET /api/auth/me` — Get currently authenticated user profile

### Users (`/api/users`)
- `GET /api/users/me` — Get own profile (any authenticated user)
- `GET /api/users` — List all users paginated, optional `?role=MANAGER|MEMBER` (`MANAGER` only)
- `GET /api/users/members` — List active `MEMBER` users (`MANAGER` only)
- `GET /api/users/{id}` — Get user by ID (`MANAGER` only)
- `PATCH /api/users/{id}/status` — Activate/deactivate user (`MANAGER` only)

### Tasks (`/api/tasks`)
- `POST /api/tasks` — Create & assign task (`MANAGER` only; rejects `deadline < assignmentDate`)
- `GET /api/tasks` — List tasks paginated, optional `?status=TODO|IN_PROGRESS|COMPLETED` (`MANAGER` sees all; `MEMBER` sees only assigned tasks)
- `GET /api/tasks/{id}` — Get task details (`MANAGER` or assigned `MEMBER`)
- `PUT /api/tasks/{id}` — Update task details/dates/assignee (`MANAGER` only; rejects `deadline < assignmentDate`)
- `PATCH /api/tasks/{id}/assign` — Assign/reassign task to a `MEMBER` (`MANAGER` only)
- `PATCH /api/tasks/{id}/progress` — Update progress (`MANAGER` or assigned `MEMBER`)
- `DELETE /api/tasks/{id}` — Delete task (`MANAGER` only)

## Environment Variables
See `.env.example`:
- `PORT` (default `8080`)
- `MONGODB_URI` (default `mongodb://localhost:27017/task_assignment_db`)
- `JWT_SECRET` (Base64-encoded secret >= 32 bytes)
- `JWT_EXPIRATION_MS` (default `3600000`)
- `COOKIE_SECURE` (default `false` for local HTTP, `true` for HTTPS)
- `COOKIE_SAME_SITE` (default `Lax` locally, `None` for cross-origin Vercel + Render)
- `CORS_ALLOWED_ORIGINS` (default `http://localhost:3000,http://localhost:5173`)

## Steps to Run Locally
1. Start MongoDB (e.g. `docker compose up -d` or set `MONGODB_URI` to MongoDB Atlas), **or** use the `embedded` Maven profile (`-Pembedded`) if MongoDB is not installed locally.
2. Run tests:
   ```bash
   mvn test
   ```
3. Run the backend:
   ```bash
   mvn spring-boot:run
   ```
   (Or with embedded MongoDB: `mvn spring-boot:run -Pembedded`)
4. Open Swagger UI at `http://localhost:8080/swagger-ui.html`.

## Deployment Links
- **Live Backend URL**: https://fsd-task-assignment-backend.onrender.com
- **Swagger UI**: https://fsd-task-assignment-backend.onrender.com/swagger-ui.html
- **Live Frontend URL**: https://fsd-frontend-kappa.vercel.app
