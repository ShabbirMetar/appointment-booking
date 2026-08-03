

#  College Meeting Scheduler(only backend)

 
A production-ready backend REST API that allows Computer Science students at **Pandit Deendayal Energy University (SOT PDPU)** to schedule meetings with the HOD, faculty, project guides, and placement officers.
 
Built with **Spring Boot 4.1**, **PostgreSQL**, **JWT Authentication**, and **Spring Security 7**.
 
---
 
## Live API Documentation
 
> Swagger UI available at `http://localhost:8080/swagger-ui/index.html` when running locally
 
---
 
## Features
 
### Student
- Register with `@sot.pdpu.ac.in` email only
- Email OTP verification on registration
- Account lockout after 5 failed login attempts (OTP to unlock)
- Browse available meeting types and time slots
- Book a meeting slot
- View and cancel own bookings
- Receive email notifications on booking and status updates
### Admin (Department)
- Create and manage meeting types (HOD Meeting, Faculty Consultation, etc.)
- Open time slots for each meeting type
- View all student booking requests
- Approve or cancel meeting requests
- Students notified via email on every status change
---
 
## Tech Stack
 
| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.1 |
| Security | Spring Security 7 + JWT (jjwt 0.12.3) |
| Database | PostgreSQL 18 |
| ORM | Spring Data JPA + Hibernate 7 |
| Email | Spring Mail + Gmail SMTP |
| Validation | Jakarta Bean Validation |
| API Docs | Swagger UI / SpringDoc OpenAPI 2.8 |
| Build Tool | Maven |
| Version Control | Git + GitHub |
 
---
 
## Security Implementation
 
| Threat | Protection |
|---|---|
| Unauthorized access | JWT + Spring Security RBAC |
| Brute force login | Account lock after 5 attempts + OTP unlock |
| Fake accounts | Email OTP verification on registration |
| SQL Injection | JPA parameterized queries (no raw SQL) |
| XSS | OWASP HTML Sanitizer + Content Security Policy headers |
| Weak passwords | BCrypt hashing with cost factor 12 |
| Secrets in code | dotenv-java — all credentials in `.env` (gitignored) |
| Clickjacking | `X-Frame-Options: DENY` header |
| Double booking | Optimistic locking (`@Version`) + DB unique constraint |
 
---
 
## Database Schema
 
```
users
├── id, name, email (unique), password (bcrypt)
├── role (ADMIN / STUDENT)
├── is_verified, failed_login_attempts, account_locked_until
└── enrollment_number (unique), department, year, phone_number (unique)
 
services  (meeting types)
└── id, name (unique), description, duration_minutes
 
slots
├── id, service_id (FK), date, start_time, end_time
├── is_available
└── version  ← optimistic locking
 
bookings
├── id, user_id (FK), slot_id (FK)
├── status (PENDING / APPROVED / CANCELLED)
└── created_at
 
otp_tokens
├── id, user_id (FK), otp_code
├── type (REGISTRATION / LOGIN)
├── expires_at, is_used
└── created_at
```
 
---
 
## API Endpoints
 
### Public (No token required)
 
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register a new student |
| POST | `/api/auth/verify-otp` | Verify email OTP |
| POST | `/api/auth/resend-otp` | Resend OTP |
| POST | `/api/auth/login` | Login (returns JWT token) |
| GET | `/api/meeting-types` | Browse all meeting types |
| GET | `/api/slots?serviceId=1&date=2026-07-15` | Browse available slots |
 
### Student (Bearer token required)
 
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/student/profile` | View own profile |
| POST | `/api/student/bookings` | Book a meeting slot |
| GET | `/api/student/bookings` | View my bookings |
| PUT | `/api/student/bookings/{id}/cancel` | Cancel a booking |
 
### Admin (Bearer token required)
 
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/admin/meeting-types` | Create meeting type |
| PUT | `/api/admin/meeting-types/{id}` | Update meeting type |
| DELETE | `/api/admin/meeting-types/{id}` | Delete meeting type |
| POST | `/api/admin/slots` | Create a time slot |
| GET | `/api/admin/slots?serviceId=1&date=...` | View all slots |
| DELETE | `/api/admin/slots/{id}` | Delete a slot |
| GET | `/api/admin/bookings` | View all bookings |
| PUT | `/api/admin/bookings/{id}/approve` | Approve a booking |
| PUT | `/api/admin/bookings/{id}/cancel` | Cancel a booking |
 
---
 
## Getting Started
 
### Prerequisites
 
- Java 22
- Maven
- PostgreSQL
- Gmail account with App Password enabled
### 1. Clone the repository
 
```bash
git clone https://github.com/ShabbirMetar/appointment-booking.git
cd appointment-booking/backend
```
 
### 2. Create PostgreSQL database
 
```sql
CREATE DATABASE appointment_booking;
```
 
### 3. Configure environment variables
 
Copy `.env.example` to `.env` and fill in your values:
 
```bash
cp .env.example .env
```
 
```env
 DB_URL = jdbc://localhost:5432/appointment_booking
    DB_USERNAME =postgres
    DB_PASSWORD =
    SERVER_PORT =
    MAIL_USERNAME =
    MAIL_PASSWORD =
    JWT_SECRET_KEY =
    JWT_EXPIRY_MS=86400000
    ADMIN_EMAIL=
    ADMIN_PASSWORD=

```
 
> **Generate JWT secret:** `node -e "console.log(require('crypto').randomBytes(32).toString('hex'))"`
 
> **Gmail App Password:** Inside the google account search for app password and genrate one.
 
### 4. Run the application
 
```bash
mvn spring-boot:run
```
 
The app starts on `http://localhost:8080`
 
On first run, an admin account is created automatically using `ADMIN_EMAIL` and `ADMIN_PASSWORD` from your `.env`.
 
### 5. Open Swagger UI
 
```
http://localhost:8080/swagger-ui/index.html
```
 
Click **Authorize** → paste your JWT token → test all endpoints directly from the browser.
 
---
 
## Testing Flow (Postman / Swagger)
 
```
1. POST /api/auth/login          → login as admin, copy token
2. POST /api/admin/meeting-types → create "HOD Meeting" (30 mins)
3. POST /api/admin/slots         → create slots for July 15
4. POST /api/auth/register       → register a student
5. POST /api/auth/verify-otp     → verify student email with OTP
6. POST /api/auth/login          → login as student, copy token
7. GET  /api/slots?serviceId=1&date=2026-07-15  → browse slots
8. POST /api/student/bookings    → book slot { "slotId": 1 }
9. GET  /api/admin/bookings      → admin views the request
10. PUT /api/admin/bookings/1/approve → admin approves
11. GET /api/student/bookings    → student sees APPROVED status
```
 
---
 
##  Project Structure
 
```
src/main/java/com/shabbir/appointment_booking/
├── config/          # SecurityConfig, SwaggerConfig, DataSeeder
├── controller/      # AuthController, MeetingController, BookingController, StudentController
├── dto/             # Request and Response DTOs
├── entity/          # JPA Entities (User, AppService, Slot, Booking, OtpToken)
├── enums/           # Role, BookingStatus, OtpType
├── exception/       # Custom exceptions + GlobalExceptionHandler
├── repository/      # JPA Repositories
├── security/        # JwtUtil, JwtAuthFilter, UserDetailsServiceImpl
└── service/         # AuthService, MeetingService, BookingService, EmailService
```
 
---
 
## Key Design Decisions
 
**Why JWT over sessions?**
Stateless — no server-side session storage needed. Every request is self-contained, scales horizontally.
 
**Why optimistic locking?**
Two students booking the same slot simultaneously would both pass the availability check if we only used application-level logic. `@Version` makes the second write fail at the database level — clean, no explicit locks needed.
 
**Why DTOs instead of exposing entities?**
Entities contain sensitive fields (password hash, failed attempts, lock time). DTOs control exactly what leaves the system — security and flexibility.
 
**Why `@RestControllerAdvice`?**
Centralizes all exception handling in one place. Services throw meaningful exceptions, the handler converts them to the right HTTP status and `ApiResponse` format. Controllers stay clean.
 
**Why dotenv-java?**
No secrets in code or in files committed to GitHub. `.env` is gitignored, `.env.example` shows what's needed without revealing values.
 
---
 
## Author
 
**Shabbir Iqbalbhai Mehtar**
B.Tech Computer Science — Pandit Deendayal Energy University (PDEU), Ahmedabad
GitHub: [github.com/ShabbirMetar](https://github.com/ShabbirMetar)
 