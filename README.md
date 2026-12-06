# AI Resume Analyzer & Career Recommendation System
Team CSE4104-7E-T08 | Section 7E | Software Development III (CSE 4104)

Web app that analyses PDF resumes, finds skill gaps and suggests careers.
**Week 6 scope:** backend, database, authentication and core APIs (AI features come in Week 9).

## Tech stack
Java 17, Spring Boot 3.3, Spring Security + JWT, Spring Data JPA, MySQL 8, Apache PDFBox 3, Maven, Postman.

## Folder structure
```
backend/        Spring Boot project
database/       schema.sql (tables + seed data)
postman/        API collection
documentation/  reports and diagrams
frontend/       (Week 8)
```

## How to run
1. Install JDK 17+, Maven, MySQL.
2. Run `database/schema.sql` in MySQL Workbench (creates the `resume_analyzer` database, tables and seed data).
3. Set environment variables (or edit `backend/src/main/resources/application.properties` locally, but never commit real passwords):
   `DB_USER`, `DB_PASSWORD`, optional `JWT_SECRET` (base64, at least 32 bytes).
4. `cd backend` then `mvn spring-boot:run` (server starts on http://localhost:8080).
5. Import `postman/CSE4104-7E-T08_APICollection.json` into Postman and run the requests in order.

A default admin is created on first start: `admin@resumeai.com` / `Admin@123` (change before deployment).

## API endpoints
| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| POST | /api/auth/register | public | Create account (password stored as BCrypt hash) |
| POST | /api/auth/login | public | Returns JWT token, user id, role |
| POST | /api/auth/logout | token | Confirms logout (client discards token) |
| GET | /api/users/profile | token | View own profile |
| PUT | /api/users/profile | token | Update profile |
| GET | /api/job-roles | token | List job roles with required skills |
| GET | /api/job-roles/{id} | token | One job role |
| POST | /api/resumes/upload | token | Upload PDF, extract text with PDFBox |
| GET | /api/resumes | token | List own resumes |
| GET | /api/resumes/{id} | token | Resume details and extracted text |
| DELETE | /api/resumes/{id} | token | Delete resume |
| GET | /api/admin/users | admin | List users |
| POST | /api/admin/job-roles | admin | Add job role with skills |

Send the token as header `Authorization: Bearer <token>`.

## Error handling
Invalid input returns 400 with field messages; wrong login 401; missing token 401; wrong role 403;
not found 404; duplicate email 409; large file 413; unreadable PDF 400/422; database or unexpected errors return 500 with a safe message (the app does not crash).

## Authentication workflow
Register -> password hashed with BCrypt -> Login -> server verifies and returns a signed JWT (24h) -> client sends it in the Authorization header -> JwtAuthFilter validates it and sets the user role (USER or ADMIN) -> role rules in SecurityConfig.

## Next (Week 7+)
Frontend pages, then Gemini integration for analysis, skill-gap and career recommendations.
