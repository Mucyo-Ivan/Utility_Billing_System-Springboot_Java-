# WASAC/REG Utility Billing System — Spring Boot Flow Diagram

## 1. Layered request flow

```mermaid
flowchart TD
    Client["Client (Swagger UI / Postman / Frontend)"]
    subgraph Security["Security & cross-cutting filters"]
      RL["RateLimitFilter (auth endpoints)"]
      RID["RequestLoggingFilter (correlation id)"]
      JWT["JwtFilter (validate Bearer token)"]
    end
    Ctrl["REST Controllers (@PreAuthorize role checks, @Valid DTOs)"]
    Svc["Services (business rules, @Transactional)"]
    Repo["Spring Data JPA Repositories"]
    DB[("PostgreSQL")]
    Mail["EmailService (SMTP, best-effort)"]
    Adv["GlobalExceptionHandler\n→ clean ApiResponse (no stack traces)"]

    Client --> RL --> RID --> JWT --> Ctrl --> Svc --> Repo --> DB
    Svc -. notifications .-> Mail
    Ctrl -. on error .-> Adv --> Client
    DB -. JdbcTemplate (stored fn / triggers) .-> Svc
```

## 2. Authentication & authorization (JWT)

```mermaid
sequenceDiagram
    participant C as Client
    participant A as AuthController
    participant S as AuthService
    participant DB as PostgreSQL
    C->>A: POST /api/auth/register (CUSTOMER) or /login
    A->>S: validate + authenticate
    S->>DB: load user (status ACTIVE? lockout?)
    S-->>C: accessToken + refreshToken (JWT)
    C->>C: send "Authorization: Bearer <token>" on every secured call
    Note over C,DB: JwtFilter authenticates each request;<br/>@PreAuthorize enforces ROLE_ADMIN / OPERATOR / FINANCE / CUSTOMER
```

## 3. Billing lifecycle (Tasks 2–6)

```mermaid
flowchart LR
    A["OPERATOR: register customer + meter (Task 2)"] --> B["OPERATOR: capture reading (Task 3)\ncurrent>previous, 1/month, active meter"]
    B --> C["ADMIN: configure tariff/tax/penalty (Task 4)\nversioned, future-effective"]
    C --> D["FINANCE/ADMIN: generate bill\nconsumption×tariff + service + VAT"]
    D -->|AFTER INSERT trigger| N1["notification: bill processed"]
    D --> E["ADMIN/FINANCE: approve bill"]
    E --> F["FINANCE: record payment (Task 5)\nstored fn fn_apply_payment updates balance/status"]
    F -->|balance > 0| G["PARTIALLY_PAID"]
    F -->|balance = 0| H["PAID"]
    H -->|AFTER UPDATE trigger| N2["notification: bill fully paid"]
    G --> F
```

## 4. Task 6 — database routines

```mermaid
flowchart TD
    subgraph App["Application"]
      Pay["PaymentService.record()"]
    end
    subgraph PG["PostgreSQL routines"]
      FN["fn_apply_payment(bill_id, amount)\nUPDATE bills: amount_paid, outstanding, status"]
      TG1["trg_bill_generated (AFTER INSERT on bills)\n→ fn_notify_bill_generated()"]
      TG2["trg_bill_paid (AFTER UPDATE on bills)\n→ fn_notify_bill_paid() when status=PAID"]
      NT[("notifications table")]
    end
    Pay -->|SELECT fn_apply_payment| FN
    FN -->|status becomes PAID fires| TG2 --> NT
    BillGen["BillService.generate() → INSERT bills"] --> TG1 --> NT
```

**Message format (inserted by the triggers):**
> Dear &lt;CustomerName&gt;, Your &lt;MM/YYYY&gt; utility bill of &lt;Amount&gt; FRW has been successfully processed.
