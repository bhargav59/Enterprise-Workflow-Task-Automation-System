# Enterprise Workflow & Task Automation System

A production-grade Java full-stack application for managing projects, tasks, and rule-based workflow automation inside an organization.

**Stack:** Java 17 · Spring Boot 3.2 · Spring Security (JWT) · JPA/Hibernate · H2 (dev) / PostgreSQL (prod) · Vanilla JavaScript frontend

---

## Features

- **Authentication & Authorization** — JWT-based signup and login with role-based access control (`ADMIN`, `MANAGER`, `EMPLOYEE`).
- **Project Management** — Create, view, update, and delete projects; projects track the user who created them.
- **Task Management** — Create tasks with a status lifecycle (`TODO` → `IN_PROGRESS` → `DONE`, plus `OVERDUE`), deadlines, project link, and assignee.
- **Kanban Board** — Drag-and-drop task board across TODO / IN PROGRESS / DONE columns.
- **Workflow Engine** — Rule-based automation: when a task is created or updated, enabled rules are evaluated and matching actions run.
- **Notifications** — In-app notifications for workflow triggers, with mark-as-read and mark-all-read.
- **Dashboard Analytics** — Totals for projects, tasks, completed, in-progress, pending, and overdue tasks, with a breakdown by status.
- **Overdue Tracking** — Query tasks past their deadline that are not done.
- **Demo Seed Data** — The `dev` profile creates demo users, projects, tasks, workflows, and notifications on first start.
- **Cross-Platform Startup** — `start.sh` (Linux/macOS) and `start.bat` (Windows) launch backend and frontend together.
- **Codespaces / GitHub.dev Ready** — Frontend auto-detects GitHub Codespaces forwarded ports and CORS allows `https://*.app.github.dev`.

---

## Tech Stack

| Layer | Technology |
|-------|------------|
| Language | Java 17 |
| Backend | Spring Boot 3.2 (Web, Data JPA, Security, Validation) |
| Auth | JWT (`jjwt` 0.12.3) + BCrypt password hashing |
| Database | H2 in-memory (dev) / PostgreSQL (production) |
| Frontend | HTML5, CSS3, vanilla JavaScript (no framework) |
| Build | Maven 3.8+ |

---

## Project Structure

```
Enterprise-Workflow-Task-Automation-System/
├── backend/
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/enterprise/workflow/
│       │   ├── Application.java
│       │   ├── config/          # SecurityConfig, DataInitializer (dev seed)
│       │   ├── controller/      # Auth, Project, Task, Workflow, Notification, Dashboard
│       │   ├── dto/             # Request/response bodies
│       │   ├── entity/          # User, Project, Task, Workflow, Notification
│       │   ├── repository/      # Spring Data JPA repositories
│       │   ├── security/        # JwtUtil, JwtAuthenticationFilter, CustomUserDetailsService
│       │   └── service/         # Business logic + WorkflowEngineService
│       └── resources/
│           ├── application.properties        # Default (PostgreSQL) config
│           ├── application-dev.properties    # H2 in-memory dev config
│           └── application-prod.properties   # Production template
├── frontend/
│   ├── index.html
│   ├── css/style.css
│   └── js/api.js, js/app.js
├── start.sh         # Linux/macOS launcher
├── start.bat        # Windows launcher
├── LICENSE
└── README.md
```

---

## Prerequisites

- Java 17+
- Maven 3.8+
- Python 3 (only to serve the frontend locally)
- PostgreSQL (optional — only for production mode)

---

## Quick Start

### Option 1: One-command launcher

```bash
# Linux / macOS
./start.sh
```

```cmd
:: Windows
start.bat
```

Both scripts start the backend on port `8080` and serve the frontend on port `3000`.

### Option 2: Run manually (dev profile with H2 + demo data)

```bash
# Backend
cd backend
SPRING_PROFILES_ACTIVE=dev mvn spring-boot:run
```

```bash
# Frontend (new terminal)
cd frontend
python3 -m http.server 3000
```

### Run with PostgreSQL (production-style)

1. Create the database:
   ```sql
   CREATE DATABASE enterprise_workflow;
   ```
2. Export environment variables (see [Configuration](#configuration)):
   ```bash
   export DB_URL=jdbc:postgresql://localhost:5432/enterprise_workflow
   export DB_USER=postgres
   export DB_PASSWORD=yourpassword
   export JWT_SECRET=replace-with-a-long-random-secret
   cd backend && mvn spring-boot:run
   ```
   Hibernate updates the schema automatically (`ddl-auto=update`).

### Access

| Service | URL |
|---------|-----|
| Frontend | http://localhost:3000 |
| Backend API | http://localhost:8080/api |
| H2 Console (dev) | http://localhost:8080/h2-console |

H2 console JDBC URL: `jdbc:h2:mem:enterprise_workflow`, user `sa`, empty password.

---

## Demo Accounts (dev profile)

The `dev` profile seeds the following data on an empty database. All accounts use password `Demo1234!`:

| Role | Name | Email |
|------|------|-------|
| ADMIN | Bhargav Saha | `admin@demo.local` |
| MANAGER | Priya Nair | `manager@demo.local` |
| EMPLOYEE | Rohan Patel | `dev@demo.local` |

The login page also has a **Use Local Demo Admin** button that signs in as `admin@demo.local`.

Seeded data includes 2 projects (*Billing API Migration*, *Client Onboarding Portal*), 6 tasks across all statuses, 3 workflow rules, and 2 notifications.

---

## Configuration

Environment variables read by `application.properties`:

| Variable | Default | Description |
|----------|---------|-------------|
| `SERVER_PORT` | `8080` | Backend HTTP port |
| `DB_URL` | `jdbc:postgresql://localhost:5432/enterprise_workflow` | JDBC URL |
| `DB_USER` | `postgres` | Database username |
| `DB_PASSWORD` | *(empty)* | Database password |
| `H2_ENABLED` | `true` | Enable H2 console |
| `JWT_SECRET` | dev default in properties | JWT signing secret — **override in production** |
| `SPRING_PROFILES_ACTIVE` | none | Set to `dev` for H2 + seed data |

JWT tokens expire after 24 hours (`jwt.expiration=86400000`).

---

## User Roles

| Role | Intended Responsibilities |
|------|---------------------------|
| `ADMIN` | Manage users and system configuration, own projects |
| `MANAGER` | Create projects, assign tasks, define workflows |
| `EMPLOYEE` | Work on assigned tasks |

All API endpoints except `/api/auth/**` and `/h2-console/**` require a valid `Authorization: Bearer <token>` header.

---

## Workflow Engine

Rules live in the `workflows` table and are evaluated whenever a task is created or updated.

**Supported conditions** (case-insensitive, substring match):

| Condition | Matches when |
|-----------|--------------|
| `STATUS=DONE` | Task status is `DONE` |
| `STATUS=IN_PROGRESS` | Task status is `IN_PROGRESS` |
| `OVERDUE` | Deadline is before today and status is not `DONE` |

**Supported actions**:

| Action | Effect |
|--------|--------|
| `NOTIFY_ASSIGNEE` (or any action containing `NOTIFY`) | Creates a notification for the task assignee |
| `MARK_OVERDUE_AND_NOTIFY` (contains `OVERDUE`) | Marks the task status as `OVERDUE` and notifies the assignee |

Seeded rules: *Notify on Completion* (`STATUS=DONE`), *Alert on Active Work* (`STATUS=IN_PROGRESS`), *Auto-Flag Overdue SLA* (`OVERDUE`).

---

## API Reference

Base URL: `http://localhost:8080/api`

### Auth — `/api/auth`

| Method | Path | Body | Description |
|--------|------|------|-------------|
| POST | `/register` | `{name, email, password, role}` | Register and return JWT |
| POST | `/login` | `{email, password}` | Login and return `{token, role, email, name}` |
| GET | `/me` | — | Current authenticated user |

### Projects — `/api/projects`

| Method | Path | Body | Description |
|--------|------|------|-------------|
| POST | `/` | `{name, description}` | Create project (creator taken from JWT) |
| GET | `/` | — | List all projects |
| GET | `/{id}` | — | Get project |
| PUT | `/{id}` | `{name, description}` | Update project |
| DELETE | `/{id}` | — | Delete project |

### Tasks — `/api/tasks`

| Method | Path | Body | Description |
|--------|------|------|-------------|
| POST | `/` | `{title, description, status, deadline, projectId, assignedToId}` | Create task |
| GET | `/` | — | List all tasks |
| GET | `/{id}` | — | Get task |
| PUT | `/{id}` | same as create | Update task |
| PATCH | `/{id}/status` | `{status}` | Change status (triggers workflow engine) |
| DELETE | `/{id}` | — | Delete task |
| GET | `/project/{projectId}` | — | Tasks in a project |
| GET | `/user/{userId}` | — | Tasks assigned to a user |
| GET | `/overdue` | — | Overdue tasks not yet done |

### Workflows — `/api/workflows`

| Method | Path | Body | Description |
|--------|------|------|-------------|
| POST | `/` | `{name, condition, action, enabled}` | Create rule |
| GET | `/` | — | List rules |
| GET | `/{id}` | — | Get rule |
| PUT | `/{id}` | same as create | Update rule |
| DELETE | `/{id}` | — | Delete rule |

### Notifications — `/api/notifications`

| Method | Path | Description |
|--------|------|-------------|
| GET | `/user/{userId}` | All notifications for a user |
| GET | `/user/{userId}/unread` | Unread notifications |
| PATCH | `/{id}/read` | Mark one as read |
| PATCH | `/user/{userId}/read-all` | Mark all as read |

### Dashboard — `/api/dashboard`

| Method | Path | Description |
|--------|------|-------------|
| GET | `/` | Totals: projects, tasks, completed, overdue, pending, in-progress, and task count per status |

**Example login:**

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@demo.local","password":"Demo1234!"}'
```

---

## Frontend

The frontend is a single-page app in vanilla JavaScript (`frontend/js/app.js`, `frontend/js/api.js`) with pages for Login/Register, Dashboard, Projects, Tasks, Kanban, Workflows, and Notifications.

`api.js` picks the API base URL automatically:

- `localhost` / `127.0.0.1` → `http://localhost:8080/api`
- GitHub Codespaces (`*-3000.app.github.dev`) → same host on port `8080`
- Otherwise → `/api` (same-origin)

Override with `window.API_BASE_URL` before `api.js` loads if needed.

---

## GitHub Codespaces

1. Open the repo in a Codespace.
2. Start the backend with the `dev` profile:
   ```bash
   cd backend && SPRING_PROFILES_ACTIVE=dev mvn spring-boot:run
   ```
3. Serve the frontend:
   ```bash
   cd frontend && python3 -m http.server 3000
   ```
4. Open the forwarded port `3000` URL; the app routes API calls to the forwarded port `8080`.

---

## Troubleshooting

**Port already in use**

```bash
# Linux / macOS
lsof -ti:8080 | xargs kill -9
lsof -ti:3000 | xargs kill -9
```

```cmd
:: Windows
netstat -ano | findstr :8080
taskkill /F /PID <PID>
```

**Backend fails to start without a database** — run with `SPRING_PROFILES_ACTIVE=dev` to use H2 in-memory storage instead of PostgreSQL.

**401 on API calls** — log in again; tokens expire after 24 hours.

**CORS errors** — the backend allows `http://localhost:*`, `http://127.0.0.1:*`, and `https://*.app.github.dev`.

---

## Future Enhancements

- Email and webhook delivery for notifications
- File attachments on tasks and projects
- Time tracking and Gantt/calendar views
- Real-time updates via WebSockets
- Task comments and @mentions
- Multi-tenancy and advanced reporting
- Mobile application

---

## License

See [LICENSE](LICENSE).
