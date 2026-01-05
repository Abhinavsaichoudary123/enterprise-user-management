# Enterprise User Management & Auth Platform (Spring Boot + React)

A portfolio-ready, end-to-end **enterprise user management** platform with:
- **JWT Auth** (access + refresh tokens)
- **RBAC** roles: USER / MANAGER / ADMIN
- **Admin** user management (create, update, enable/disable, reset password)
- **Audit logs** for security-relevant actions
- **Search + pagination**
- **Swagger/OpenAPI**
- **PostgreSQL** via Docker Compose
- **React Admin UI** (Login, Users, Audit Logs)

---

## Quick Start (Local)

### Prereqs
- Java 17+
- Maven 3.9+
- Node 18+
- Docker Desktop

### 1) Start Postgres
```bash
cd backend
docker compose up -d
```

### 2) Run Backend
```bash
cd backend
./mvnw spring-boot:run
```

Backend:
- Health: http://localhost:8080/api/health
- Swagger UI: http://localhost:8080/swagger-ui/index.html

### 3) Run Frontend
```bash
cd frontend
npm install
npm run dev
```
Frontend: http://localhost:5173

---

## Default Admin User
On first startup, the backend seeds roles + an admin user:

- Email: **admin@local.test**
- Password: **Admin@12345**

> Change this immediately in real usage. For portfolio/demo it’s fine.

---

## API Summary

### Auth
- `POST /api/auth/register`
- `POST /api/auth/login`
- `POST /api/auth/refresh`
- `POST /api/auth/logout`

### Admin User Management (ADMIN only)
- `GET /api/admin/users?q=&page=&size=`
- `POST /api/admin/users`
- `PUT /api/admin/users/{id}`
- `PUT /api/admin/users/{id}/status` (enable/disable)
- `POST /api/admin/users/{id}/reset-password`
- `GET /api/admin/audit?q=&page=&size=`

### Current User
- `GET /api/me`

---

## GitHub: Push in one go
From the project root:
```bash
git init
git add .
git commit -m "feat: enterprise user management platform"
git branch -M main
git remote add origin https://github.com/<your-username>/enterprise-user-management.git
git push -u origin main
```

---

## Notes
- This project is intentionally designed to be readable, demo-friendly, and portfolio-ready.
- Security is solid for demo (BCrypt, JWT, RBAC, refresh token rotation on refresh).
