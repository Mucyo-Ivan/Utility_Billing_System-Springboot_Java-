# WASAC/REG Utility Billing System — Backend

Secure, automated backend for the Water and Sanitation Corporation (WASAC, water) and
Rwanda Energy Group (REG, electricity) to manage customers, meters, readings,
postpaid/prepaid billing, payments and notifications. Built with **Spring Boot, Spring Data
JPA, Spring Security (JWT), PostgreSQL** and documented with **Swagger/OpenAPI**.

See **[FLOW.md](FLOW.md)** for the Spring Boot flow diagram (architecture, auth, billing
lifecycle, and the Task 6 database routines).

## Tech stack
- Java 21, Spring Boot
- Spring Web, Spring Data JPA (Hibernate), PostgreSQL
- Spring Security + JWT (access + refresh tokens), BCrypt
- Bean Validation (JSR-380), global exception handling (no stack traces leaked)
- springdoc OpenAPI (Swagger UI), Spring Boot Actuator
- PL/pgSQL trigger functions for notifications (Task 6)

## Running
1. PostgreSQL must be running with a database `project_db` (see `application.properties`).
2. Build & run:
   ```
   mvn spring-boot:run
   ```
3. Swagger UI: `http://localhost:8080/swagger-ui.html`
   OpenAPI JSON: `http://localhost:8080/api-docs`

### Official admin (auto-seeded on first start)
| Name | Email | Password | Role |
|------|-------|----------|------|
| SYSTEM ADMIN | `mucyoivan25@gmail.com` | `ivan.2008` | ROLE_ADMIN |

This is the **single** admin — admins cannot register other admins. The admin creates
OPERATOR / FINANCE / CUSTOMER accounts (each must verify an emailed OTP before login).

### Customer self-service
- `GET /api/users/me` — my login account · `PUT /api/users/me` — update my name/phone
- `GET /api/customers/me` — my customer profile · `PUT /api/customers/me` — update my profile
- `GET /api/bills/my` — my bills · `GET /api/payments/my` — my payment history
- `POST /api/payments/pay` — **pay one of my own bills** (partial or full; ownership enforced).
  Finance/admin can still pay any bill via `POST /api/payments`.

### Database export
A full PostgreSQL dump (schema + data + stored function & triggers) is in
[`database/wasac_billing_dump.sql`](database/wasac_billing_dump.sql). Restore with:
`psql -U postgres -d project_db -f database/wasac_billing_dump.sql`

Use it to log in via `POST /api/auth/login`, then authorize Swagger with the returned
`accessToken` (Bearer).

## Roles
- **ROLE_ADMIN** — configure tariffs/taxes/penalties, approve bills, manage users
- **ROLE_OPERATOR** — manage customers/meters, capture meter readings
- **ROLE_FINANCE** — generate & approve bills, record payments
- **ROLE_CUSTOMER** — view own bills, payment history and notifications

### Registration & verification — two flows
**A. Customer self-signup** — `POST /api/auth/register` (fields: full name, email, phone,
**password**, status). A 6-digit code is emailed; the customer activates with
`POST /api/auth/verify-otp` `{ email, otp }`, then logs in.

**B. Admin invites a user** — `POST /api/users` (the only ADMIN; **cannot create another admin**).
The admin supplies **full name, email, phone, role, status — but NOT a password**. The new
operator/finance/customer is emailed a code and **sets their own password**:
  - `POST /api/auth/set-password` `{ email, otp, password }` → verifies the code, sets the
    password and activates the account, then they log in.

`POST /api/auth/resend-otp` `{ email }` re-sends a code. Login is blocked until the account is
verified **and** its status is ACTIVE.

### Email notifications
Every notification event is also emailed to the customer (asynchronously): OTP verification,
**meter reading captured**, **bill generated** (with the full breakdown), and **payment received /
bill fully paid**. In-app notifications are additionally persisted (and the bill ones are written
by the Task 6 database triggers).

## Request flow
```
Client ──HTTP──▶ Controller (@PreAuthorize role check, @Valid DTO)
                    │
                    ▼
                 Service (business rules + @Transactional)
                    │
                    ▼
                 Repository (Spring Data JPA) ──▶ PostgreSQL
                                                     │
                            (Task 6) bill INSERT / status=PAID UPDATE
                                                     │
                                                     ▼
                                          Trigger ▶ notifications row
```
Cross-cutting: JWT auth filter, correlation-id/request logging, rate limiting on auth,
account lockout, and a `@RestControllerAdvice` that maps every exception to a clean
`ApiResponse { success, message, timestamp }`.

## Tasks → endpoints
| Task | Area | Key endpoints |
|------|------|---------------|
| 1 | Auth & users | `POST /api/auth/{register,login,refresh}`, `/api/users/**` (ADMIN) |
| 2 | Customers & meters | `/api/customers/**`, `/api/meters/**` |
| 3 | Meter readings | `/api/readings` (OPERATOR) |
| 4 | Tariffs/taxes/penalties | `/api/tariffs`, `/api/taxes`, `/api/penalties` (ADMIN) |
| – | Billing | `POST /api/bills/generate`, `POST /api/bills/{id}/approve` (ADMIN/FINANCE) |
| 5 | Payments | `POST /api/payments` (FINANCE), `/api/payments/my` (CUSTOMER) |
| 6 | Notifications | `/api/notifications/my` (CUSTOMER) — rows created by DB triggers |

## Business rules enforced
- Validation: names letters-only, phone **exactly 10 digits**, valid email, National ID
  16 digits, dates not in the future, positive amounts.
- Customers: unique National ID; inactive customers cannot be billed.
- Meters: unique meter number; readings require an **active** meter.
- Readings: current > previous; **one reading per meter per month/year**.
- Tariffs: **versioned**; a tariff's `effectiveDate` cannot be in the past
  (new tariffs apply to future billing cycles only); supports FLAT and TIERED.
- Billing: total = consumption×tariff (+ tiered) + fixed service charge + VAT (+ late penalty).
- Payments: partial & full supported; outstanding balance auto-updates; bill marked
  **PAID** when balance reaches zero; overpayment rejected.
- Task 6: PL/pgSQL triggers insert a notification on bill generation and on full payment:
  > Dear &lt;CustomerName&gt;, Your &lt;MM/YYYY&gt; utility bill of &lt;Amount&gt; FRW has been successfully processed.
