# WASAC/REG Utility Billing System Backend Guide & Swagger Doc

This is the comprehensive API guide, role mapping sheet, and step-by-step testing walkthrough for the **WASAC/REG Utility Billing System** backend.

---

## 1. System Overview & Spring Boot Flow
The system unifies the water (WASAC) and electricity (REG) utility billing in Rwanda under a postpaid model.

```mermaid
graph TD
    A[Client: Postman / Swagger UI] -->|REST Request + JWT| B[RequestLoggingFilter]
    B -->|Generates X-Request-Id| C[JwtFilter / SecurityConfig]
    C -->|Authorized| D[Controllers]
    D -->|Request DTOs| E[Services]
    E -->|Entities & Mappers| F[Spring Data JPA Repositories]
    F -->|SQL Queries| G[(PostgreSQL Database)]
    G -->|PL/pgSQL Triggers| H[Notifications Table]
```

### Trace & Correlation Header
The application exposes a custom Request/Response Filter (`RequestLoggingFilter`) that attaches a unique correlation/trace ID to every request. 
* You can pass your own unique ID using the header **`X-Request-Id`**.
* If omitted, the system generates a random UUID. This ID is returned in the response headers as `X-Request-Id` and is included in all server logs for easy debugging.

---

## 2. API Endpoints Reference & Role Mappings

All endpoints (except Authentication) require a **JWT Bearer Token** in the `Authorization` header (`Authorization: Bearer <token>`).

### A. Authentication & Registration (`/api/auth`)
*Public - No token required.*

| Method | Endpoint | Description | Role Allowed |
| :--- | :--- | :--- | :--- |
| **`POST`** | `/api/auth/register` | Sign up as a new customer (triggers OTP verification email). | **Public (Anonymous)** |
| **`POST`** | `/api/auth/verify-otp` | Verify the OTP emailed at self-registration to activate the account. | **Public (Anonymous)** |
| **`POST`** | `/api/auth/set-password` | For admin-created users: verify the emailed verification code and set your own password. | **Public (Anonymous)** |
| **`POST`** | `/api/auth/resend-otp` | Request a new verification OTP to be emailed. | **Public (Anonymous)** |
| **`POST`** | `/api/auth/login` | Authenticate credentials and receive access/refresh tokens. | **Public (Anonymous)** |
| **`POST`** | `/api/auth/refresh` | Exchange a refresh token for a new access token. | **Public (Anonymous)** |

---

### B. User Management (`/api/users`)
*Requires `ROLE_ADMIN` (except own profile/account endpoints).*

| Method | Endpoint | Description | Role Allowed |
| :--- | :--- | :--- | :--- |
| **`GET`** | `/api/users` | List all system users (paginated). | `ROLE_ADMIN` |
| **`GET`** | `/api/users/me` | Fetch the caller's own profile/account details. | **Any Authenticated User** |
| **`PUT`** | `/api/users/me` | Update caller's own profile name and phone number. | **Any Authenticated User** |
| **`GET`** | `/api/users/{id}` | Retrieve details of a specific user. | `ROLE_ADMIN` |
| **`POST`** | `/api/users` | Create a new user account (passwordless — sends emailed setup code). | `ROLE_ADMIN` |
| **`PUT`** | `/api/users/{id}` | Edit details/roles of an existing user. | `ROLE_ADMIN` |
| **`DELETE`** | `/api/users/{id}` | Delete a user. | `ROLE_ADMIN` |

---

### C. Customer Management (`/api/customers`)
*Requires Operator, Finance, or Admin roles.*

| Method | Endpoint | Description | Role Allowed |
| :--- | :--- | :--- | :--- |
| **`POST`** | `/api/customers` | Register a new customer with a unique National ID. | `ROLE_ADMIN`, `ROLE_OPERATOR` |
| **`PUT`** | `/api/customers/{id}` | Edit a customer's record details. | `ROLE_ADMIN`, `ROLE_OPERATOR` |
| **`GET`** | `/api/customers/me` | Get caller's own customer profile details. | `ROLE_CUSTOMER` |
| **`PUT`** | `/api/customers/me` | Update caller's own customer profile (name, phone, address). | `ROLE_CUSTOMER` |
| **`GET`** | `/api/customers/{id}` | Get customer by ID. | `ROLE_ADMIN`, `ROLE_OPERATOR`, `ROLE_FINANCE` |
| **`GET`** | `/api/customers` | List all customers (supports paginated search by name/National ID). | `ROLE_ADMIN`, `ROLE_OPERATOR`, `ROLE_FINANCE` |
| **`DELETE`** | `/api/customers/{id}` | Delete a customer from the database. | `ROLE_ADMIN` |

---

### D. Meter Management (`/api/meters`)

| Method | Endpoint | Description | Role Allowed |
| :--- | :--- | :--- | :--- |
| **`POST`** | `/api/meters` | Install/register a new meter under a customer. | `ROLE_ADMIN`, `ROLE_OPERATOR` |
| **`PUT`** | `/api/meters/{id}` | Edit details of a meter. | `ROLE_ADMIN`, `ROLE_OPERATOR` |
| **`GET`** | `/api/meters/{id}` | Get meter by ID. | `ROLE_ADMIN`, `ROLE_OPERATOR`, `ROLE_FINANCE` |
| **`GET`** | `/api/meters` | List all meters. | `ROLE_ADMIN`, `ROLE_OPERATOR`, `ROLE_FINANCE` |
| **`GET`** | `/api/meters/customer/{customerId}` | List all meters registered to a customer. | `ROLE_ADMIN`, `ROLE_OPERATOR`, `ROLE_FINANCE` |
| **`DELETE`** | `/api/meters/{id}` | De-register/delete a meter. | `ROLE_ADMIN` |

---

### E. Meter Readings (`/api/readings`)

| Method | Endpoint | Description | Role Allowed |
| :--- | :--- | :--- | :--- |
| **`POST`** | `/api/readings` | Capture monthly meter consumption readings. | `ROLE_ADMIN`, `ROLE_OPERATOR` |
| **`GET`** | `/api/readings/{id}` | Get reading details by ID. | `ROLE_ADMIN`, `ROLE_OPERATOR`, `ROLE_FINANCE` |
| **`GET`** | `/api/readings` | List all captured readings. | `ROLE_ADMIN`, `ROLE_OPERATOR`, `ROLE_FINANCE` |
| **`GET`** | `/api/readings/meter/{meterId}` | List historical readings for a specific meter. | `ROLE_ADMIN`, `ROLE_OPERATOR`, `ROLE_FINANCE` |

---

### F. Configurations (`/api/tariffs`, `/api/taxes`, `/api/penalties`)
*Requires `ROLE_ADMIN`.*

| Method | Endpoint | Description | Role Allowed |
| :--- | :--- | :--- | :--- |
| **`POST`** | `/api/tariffs` | Configure versioned flat or tiered tariffs. | `ROLE_ADMIN` |
| **`GET`** | `/api/tariffs` | List all tariffs. | `ROLE_ADMIN` |
| **`GET`** | `/api/tariffs/{id}` | Get tariff by ID. | `ROLE_ADMIN` |
| **`PATCH`** | `/api/tariffs/{id}/active` | Toggle tariff activation state. | `ROLE_ADMIN` |
| **`POST`** | `/api/taxes` | Configure a tax (e.g. VAT). | `ROLE_ADMIN` |
| **`GET`** | `/api/taxes` | List all taxes. | `ROLE_ADMIN` |
| **`PATCH`** | `/api/taxes/{id}/active` | Toggle tax activation state. | `ROLE_ADMIN` |
| **`POST`** | `/api/penalties` | Configure late payment penalty rates. | `ROLE_ADMIN` |
| **`GET`** | `/api/penalties` | List all penalties. | `ROLE_ADMIN` |
| **`PATCH`** | `/api/penalties/{id}/active` | Toggle penalty activation state. | `ROLE_ADMIN` |

---

### G. Billing (`/api/bills`)

| Method | Endpoint | Description | Role Allowed |
| :--- | :--- | :--- | :--- |
| **`POST`** | `/api/bills/generate` | Generate monthly bill from meter reading. | `ROLE_ADMIN`, `ROLE_FINANCE` |
| **`POST`** | `/api/bills/{id}/approve` | Approve a pending bill. | `ROLE_ADMIN`, `ROLE_FINANCE` |
| **`POST`** | `/api/bills/apply-penalties` | Run late-fee penalty routine on overdue bills. | `ROLE_ADMIN` |
| **`GET`** | `/api/bills/{id}` | Get bill details. | `ROLE_ADMIN`, `ROLE_FINANCE` |
| **`GET`** | `/api/bills` | List all bills. | `ROLE_ADMIN`, `ROLE_FINANCE` |
| **`GET`** | `/api/bills/status/{status}` | Filter bills by status (PENDING, APPROVED, PAID, OVERDUE). | `ROLE_ADMIN`, `ROLE_FINANCE` |
| **`GET`** | `/api/bills/customer/{customerId}` | List bills of a customer. | `ROLE_ADMIN`, `ROLE_FINANCE` |
| **`GET`** | `/api/bills/my` | Retrieve caller's own customer bills. | `ROLE_CUSTOMER` |

---

### H. Payments (`/api/payments`)

| Method | Endpoint | Description | Role Allowed |
| :--- | :--- | :--- | :--- |
| **`POST`** | `/api/payments` | Record a customer payment against a bill. | `ROLE_ADMIN`, `ROLE_FINANCE` |
| **`POST`** | `/api/payments/pay` | Pay one of my own bills (CUSTOMER) — partial or full. | `ROLE_CUSTOMER` |
| **`GET`** | `/api/payments` | List all payments. | `ROLE_ADMIN`, `ROLE_FINANCE` |
| **`GET`** | `/api/payments/customer/{customerId}` | List payments of a customer. | `ROLE_ADMIN`, `ROLE_FINANCE` |
| **`GET`** | `/api/payments/my` | Get caller's own payment history. | `ROLE_CUSTOMER` |

---

### I. Notifications (`/api/notifications`)

| Method | Endpoint | Description | Role Allowed |
| :--- | :--- | :--- | :--- |
| **`GET`** | `/api/notifications/my` | Get caller's own notifications. | `ROLE_CUSTOMER` |
| **`GET`** | `/api/notifications/customer/{customerId}` | List notifications generated for a customer. | `ROLE_ADMIN`, `ROLE_FINANCE` |
| **`PATCH`** | `/api/notifications/{id}/read` | Mark a notification as read. | `ROLE_CUSTOMER`, `ROLE_ADMIN` |

---

## 3. Step-by-Step Testing Walkthrough

### Step 1: Admin Login
1. Log in with Admin credentials:
   * **`POST /api/auth/login`**
   * **Body:**
     ```json
     {
       "email": "mucyoivan25@gmail.com",
       "password": "ivan.2008"
     }
     ```
2. Copy the `accessToken` and paste it into the **Authorize** lock modal at the top-right of Swagger UI.

---

### Step 2: Configure Settings (As ADMIN)
#### A. Configure Water Tariff (Tiered)
* **`POST /api/tariffs`**
* **Body:**
  ```json
  {
    "utilityType": "WATER",
    "tariffType": "TIERED",
    "fixedServiceCharge": 1000.00,
    "effectiveDate": "2026-06-01",
    "tiers": [
      {
        "fromUnit": 0.0,
        "toUnit": 10.0,
        "ratePerUnit": 340.00
      },
      {
        "fromUnit": 10.0,
        "toUnit": null,
        "ratePerUnit": 450.00
      }
    ]
  }
  ```

#### B. Configure VAT Tax
* **`POST /api/taxes`**
* **Body:**
  ```json
  {
    "name": "VAT",
    "ratePercentage": 18.00,
    "effectiveDate": "2026-06-01"
  }
  ```

#### C. Configure Overdue Penalty
* **`POST /api/penalties`**
* **Body:**
  ```json
  {
    "name": "Late Payment Penalty",
    "penaltyType": "PERCENTAGE",
    "value": 5.00,
    "gracePeriodDays": 15
  }
  ```

---

### Step 3: Register Customer, Meter & User Account (As ADMIN or OPERATOR)
#### A. Create a Customer Profile
* **`POST /api/customers`**
* **Body:**
  ```json
  {
    "fullName": "Kagabo Jean",
    "nationalId": "1199080012345678",
    "email": "kagabo@gmail.com",
    "phone": "0788123456",
    "address": "Kigali, Nyarugenge",
    "status": "ACTIVE"
  }
  ```
  *(Let's assume Customer ID = `1` is created)*

#### B. Register a Water Meter
* **`POST /api/meters`**
* **Body:**
  ```json
  {
    "meterNumber": "MTR-W0001",
    "meterType": "WATER",
    "billingType": "POSTPAID",
    "installationDate": "2026-06-01",
    "status": "ACTIVE",
    "customerId": 1
  }
  ```
  *(Let's assume Meter ID = `1` is created)*

#### C. Create dedicated Operator Login (Admin Onboarding)
* **`POST /api/users`**
* **Body:**
  ```json
  {
    "fullName": "Operator Mutoni",
    "email": "operator@gmail.com",
    "phone": "0788111222",
    "roles": ["ROLE_OPERATOR"],
    "status": "ACTIVE"
  }
  ```
  *(Note that **no password** is supplied in this call. Mutoni receives an emailed verification code).*

#### D. Set Password for New Operator Account
1. Open the verification email (or check the system logs/database for the generated OTP code, e.g. `982741`).
2. Call the set-password route:
   * **`POST /api/auth/set-password`**
   * **Body:**
     ```json
     {
       "email": "operator@gmail.com",
       "otp": "982741",
       "password": "MyNewSecurePassword123"
     }
     ```
3. Mutoni can now log in at `/api/auth/login` using her new password!

---

### Step 4: Capture Meter Reading (As OPERATOR)
1. Login as the operator (`operator@gmail.com` / `MyNewSecurePassword123`) at **`POST /api/auth/login`**.
2. Authorize in Swagger UI with the new token.
3. Capture a reading for Meter 1:
   * **`POST /api/readings`**
   * **Body:**
     ```json
     {
       "meterId": 1,
       "previousReading": 0.0,
       "currentReading": 18.0,
       "readingDate": "2026-06-05"
     }
     ```

---

### Step 5: Generate & Approve Bill (As ADMIN or FINANCE)
1. Login as Admin/Finance and Authorize.
2. Generate the Bill for Month 6 (June), Year 2026:
   * **`POST /api/bills/generate`**
   * **Body:**
     ```json
     {
       "meterId": 1,
       "billingMonth": 6,
       "billingYear": 2026,
       "dueDate": "2026-06-20"
     }
     ```
   * *Note the generated Bill reference code, e.g. `BILL-2026-000001`.*
3. Approve the Bill:
   * **`POST /api/bills/1/approve`**

---

### Step 6: Customer Registers, Logs In & Pays Own Bill (As CUSTOMER)
1. Sign up as a new customer login:
   * **`POST /api/auth/register`**
   * **Body:**
     ```json
     {
       "email": "kagabo@gmail.com",
       "password": "password123",
       "fullName": "Kagabo Jean",
       "phone": "0788123456"
     }
     ```
2. Verify the emailed OTP code:
   * **`POST /api/auth/verify-otp`**
   * **Body:**
     ```json
     {
       "email": "kagabo@gmail.com",
       "otp": "123456"
     }
     ```
3. Login at **`POST /api/auth/login`** using `kagabo@gmail.com` / `password123`.
4. Authorize in Swagger UI.
5. Check your bills and notifications:
   * **`GET /api/bills/my`**
   * **`GET /api/notifications/my`**
6. Pay your own bill:
   * **`POST /api/payments/pay`**
   * **Body:**
     ```json
     {
       "billReference": "BILL-2026-000001",
       "amountPaid": 5000.00,
       "paymentMethod": "MOBILE_MONEY",
       "paymentDate": "2026-06-05"
     }
     ```
   * *This triggers a receipt email to `kagabo@gmail.com` showing the amount paid, remaining balance, and days remaining before penalties.*
7. Update profile details if needed:
   * **`PUT /api/users/me`** (Updates username details) or **`PUT /api/customers/me`** (Updates customer address details).
