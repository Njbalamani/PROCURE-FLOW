<div align="center">

# ProcureFlow

**Procurement, vendor, order, invoice, payment, and contract management**

[![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![React](https://img.shields.io/badge/React-18-61DAFB?logo=react&logoColor=0B1F2A)](https://react.dev/)
[![TypeScript](https://img.shields.io/badge/TypeScript-5-3178C6?logo=typescript&logoColor=white)](https://www.typescriptlang.org/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![MIT License](https://img.shields.io/badge/License-MIT-2EA44F)](../LICENSE)

</div>

## Table of Contents

- [Overview](#overview)
- [Feature Highlights](#feature-highlights)
- [System Architecture](#system-architecture)
- [Procurement Lifecycle](#procurement-lifecycle)
- [Approval Workflow](#approval-workflow)
- [Data Model](#data-model)
- [Technology Stack](#technology-stack)
- [Repository Structure](#repository-structure)
- [Prerequisites](#prerequisites)
- [Local Installation](#local-installation)
- [Configuration](#configuration)
- [Running the Application](#running-the-application)
- [Testing](#testing)
- [API Overview](#api-overview)
- [Roles and Permissions](#roles-and-permissions)
- [Security Notes](#security-notes)
- [Production Build](#production-build)
- [License](#license)

## Overview

ProcureFlow is a full-stack enterprise procurement platform. It connects employees, department managers, procurement teams, finance officers, administrators, and vendors in one controlled purchasing workflow.

The backend is a Spring Boot REST API secured with JWT. It owns business rules for approval sequencing, vendor eligibility, purchase order validation, invoice limits, payment accounting, contract expiry, notifications, analytics, and audit logging. The frontend is a React + TypeScript single-page application for daily operations.

## Feature Highlights

- Requisition creation with line items and estimated totals
- Sequential approval chains with approver ownership and level enforcement
- Approval limits and automatic cancellation of remaining levels on rejection
- Vendor lifecycle: pending, active, suspended, blacklisted
- Vendor quotation submission and procurement selection
- Purchase order creation from approved requisitions with item validation
- Purchase order status transitions and PDF generation
- Invoice verification and approval workflow
- Cumulative invoice caps per purchase order
- Partial and full payment accounting with outstanding-balance checks
- Contract lifecycle with hourly scheduled expiry
- JWT authentication and role-based authorization
- Sensitive vendor data redaction by role
- Requisition and approval-chain visibility scoped by role, department, or requester
- Notification ownership checks and business audit trail
- Analytics for requisitions, orders, invoices, vendors, and committed spend
- OpenAPI/Swagger documentation

## System Architecture

```mermaid
flowchart TB
    subgraph Client
        SPA[React + TypeScript SPA]
    end

    subgraph API[Spring Boot API]
        SEC[Spring Security + JWT]
        WEB[REST Controllers]
        VAL[Bean Validation]
        SVC[Domain Services]
        SCH[Scheduled Jobs]
        PDF[PDF Generation]
        ERR[Global Exception Handling]
    end

    subgraph Data
        PG[(PostgreSQL)]
        RD[(Redis Cache)]
    end

    subgraph External
        SMTP[SMTP / MailHog]
    end

    SPA -->|HTTPS + Bearer JWT| SEC
    SEC --> WEB
    WEB --> VAL
    WEB --> SVC
    SVC --> PG
    SVC --> RD
    SVC --> SMTP
    SVC --> PDF
    SCH --> SVC
    ERR --> WEB
```

### Backend Layering

```mermaid
flowchart LR
    C[Controller] --> D[DTO + Validation]
    D --> S[Service / Business Rules]
    S --> R[Spring Data Repository]
    R --> E[JPA Entity]
    E --> DB[(PostgreSQL)]
    S --> A[Audit + Notification]
```

## Procurement Lifecycle

```mermaid
flowchart LR
    A[Employee creates requisition] --> B[Manager approval]
    B --> C[Procurement approval]
    C --> D[Vendors submit quotations]
    D --> E[Procurement selects quotation]
    E --> F[Purchase order issued]
    F --> G[Vendor acknowledges and delivers]
    G --> H[Invoice submitted]
    H --> I[Finance verifies and approves]
    I --> J[Payment recorded]
    J --> K{Outstanding balance}
    K -->|Remaining| L[Partially paid]
    K -->|Zero| M[Paid]
```

### Purchase Order Status Flow

```mermaid
stateDiagram-v2
    [*] --> DRAFT
    DRAFT --> ISSUED
    ISSUED --> ACKNOWLEDGED
    ACKNOWLEDGED --> IN_DELIVERY
    IN_DELIVERY --> DELIVERED
    DRAFT --> CANCELLED
    ISSUED --> CANCELLED
    ACKNOWLEDGED --> CANCELLED
    DELIVERED --> [*]
    CANCELLED --> [*]
```

### Invoice Status Flow

```mermaid
stateDiagram-v2
    [*] --> SUBMITTED
    SUBMITTED --> VERIFIED
    SUBMITTED --> REJECTED
    VERIFIED --> APPROVED
    VERIFIED --> REJECTED
    APPROVED --> PARTIALLY_PAID: partial payment
    APPROVED --> PAID: full payment
    PARTIALLY_PAID --> PARTIALLY_PAID: partial payment
    PARTIALLY_PAID --> PAID: final payment
    REJECTED --> [*]
    PAID --> [*]
```

## Approval Workflow

```mermaid
flowchart TD
    R[Requisition submitted] --> L1{Level 1 approval}
    L1 -->|Approved| L2{Level 2 approval}
    L1 -->|Rejected| X[Requisition rejected]
    L2 -->|Approved| Y[Requisition approved]
    L2 -->|Rejected| X
    X --> C[Remaining pending levels cancelled]
    Y --> Q[Quotation stage]
```

Rules enforced by the approval service:

- Only the assigned approver or a super administrator may decide an approval.
- Decisions are limited to `APPROVE` or `REJECT`.
- An approval cannot be decided twice.
- Higher levels cannot be processed while an earlier level is pending.
- Rejecting any level rejects the requisition and cancels all remaining pending levels.
- Approving the final level marks the requisition as approved.
- Notifications are sent to the next approver or the requester.
- Seed approval limits are 10,000 for department managers and 100,000 for procurement managers.

## Data Model

```mermaid
erDiagram
    DEPARTMENT ||--o{ USER : contains
    USER ||--o{ PURCHASE_REQUISITION : requests
    PURCHASE_REQUISITION ||--|{ REQUISITION_ITEM : has
    PURCHASE_REQUISITION ||--o{ APPROVAL : requires
    PURCHASE_REQUISITION ||--o{ VENDOR_QUOTATION : receives
    VENDOR ||--o{ VENDOR_QUOTATION : submits
    PURCHASE_REQUISITION ||--o| PURCHASE_ORDER : converts_to
    VENDOR ||--o{ PURCHASE_ORDER : fulfills
    PURCHASE_ORDER ||--|{ PURCHASE_ORDER_ITEM : has
    PURCHASE_ORDER ||--o{ INVOICE : billed_by
    INVOICE ||--o{ PAYMENT : paid_by
    VENDOR ||--o{ VENDOR_CONTRACT : holds
    USER ||--o{ NOTIFICATION : receives
    USER ||--o{ AUDIT_LOG : performs

    USER {
        bigint id
        string full_name
        string email
        string password
        string role
        boolean active
    }
    PURCHASE_REQUISITION {
        bigint id
        string requisition_number
        string title
        string department
        string requested_by
        string status
        decimal total_estimated_cost
    }
    APPROVAL {
        bigint id
        bigint requisition_id
        string approver_email
        int level
        string status
        decimal approval_limit
    }
    VENDOR {
        bigint id
        string company_name
        string email
        string tax_id
        string status
        double rating
    }
    PURCHASE_ORDER {
        bigint id
        string po_number
        bigint requisition_id
        bigint vendor_id
        string status
        decimal total_amount
    }
    INVOICE {
        bigint id
        string invoice_number
        bigint purchase_order_id
        bigint vendor_id
        decimal amount
        string status
    }
    PAYMENT {
        bigint id
        bigint invoice_id
        decimal amount
        string method
        string reference_no
        string status
    }
    VENDOR_CONTRACT {
        bigint id
        string contract_number
        bigint vendor_id
        date start_date
        date end_date
        decimal contract_value
        string status
    }
```

## Technology Stack

| Layer | Technology |
| --- | --- |
| Language | Java 21 |
| Backend framework | Spring Boot 3.3 |
| Security | Spring Security, JWT (jjwt) |
| Persistence | Spring Data JPA, Hibernate, PostgreSQL |
| Caching | Spring Cache, Redis |
| Validation | Jakarta Bean Validation |
| API documentation | springdoc-openapi / Swagger UI |
| PDF generation | Apache PDFBox |
| Build | Maven |
| Frontend | React 18, TypeScript, Vite |
| Testing | JUnit 5, Mockito, Spring Boot Test, H2 |

## Repository Structure

```text
ProcureFlow/
├── backend/
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/procureflow/
│       │   ├── approvals/
│       │   ├── audit/
│       │   ├── auth/
│       │   ├── common/
│       │   ├── config/
│       │   ├── contracts/
│       │   ├── invoices/
│       │   ├── notifications/
│       │   ├── purchaseorders/
│       │   ├── quotations/
│       │   ├── requisitions/
│       │   ├── security/
│       │   ├── users/
│       │   └── vendors/
│       ├── main/resources/application.properties
│       └── test/
├── frontend/
│   ├── package.json
│   ├── vite.config.ts
│   └── src/
│       ├── components/
│       ├── pages/
│       ├── api.ts
│       ├── auth.tsx
│       ├── types.ts
│       └── styles.css
└── .env.example
```

## Prerequisites

Install the following before running the project:

| Requirement | Version | Notes |
| --- | --- | --- |
| Java JDK | 21+ | The project targets Java 21 |
| Maven | 3.9+ | Used to build and run the backend |
| Node.js | 18+ | Node 20 or 24 recommended |
| npm | 9+ | Ships with Node.js |
| PostgreSQL | 14+ | Application database |
| Redis | 6+ | Cache server |
| Docker | Optional | Easiest way to run PostgreSQL, Redis, and MailHog |

Verify your tools:

```bash
java -version
mvn -version
node -v
npm -v
psql --version
redis-server --version
```

> Windows note: if PowerShell blocks `npm.ps1`, use `npm.cmd` instead of `npm`.

## Local Installation

### 1. Clone the repository

```bash
git clone https://github.com/Njbalamani/PROCURE-FLOW.git
cd PROCURE-FLOW/ProcureFlow
```

### 2. Start PostgreSQL and Redis

Using Docker:

```bash
docker run --name procureflow-postgres \
  -e POSTGRES_DB=procureflow \
  -e POSTGRES_USER=procureflow \
  -e POSTGRES_PASSWORD=procureflow \
  -p 5432:5432 \
  -d postgres:16-alpine

docker run --name procureflow-redis \
  -p 6379:6379 \
  -d redis:7-alpine
```

Using an existing PostgreSQL installation:

```sql
CREATE USER procureflow WITH PASSWORD 'procureflow';
CREATE DATABASE procureflow OWNER procureflow;
```

### 3. Configure environment variables

Copy `.env.example` to `.env` and update values as needed. The backend also runs with sensible local defaults.

```bash
cp .env.example .env
```

### 4. Install backend dependencies and run

```bash
mvn -f backend/pom.xml clean test
mvn -f backend/pom.xml spring-boot:run
```

The API starts at http://localhost:8080.

- Swagger UI: http://localhost:8080/swagger-ui.html
- Health check: http://localhost:8080/actuator/health

### 5. Install frontend dependencies and run

Open a second terminal:

```bash
cd frontend
npm install
npm run dev
```

The application starts at http://localhost:5173 and proxies `/api` requests to the backend.

## Configuration

Configuration is defined in `backend/src/main/resources/application.properties` and can be overridden by environment variables.

| Variable | Default | Description |
| --- | --- | --- |
| `SERVER_PORT` | `8080` | Backend HTTP port |
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/procureflow` | PostgreSQL JDBC URL |
| `SPRING_DATASOURCE_USERNAME` | `procureflow` | Database user |
| `SPRING_DATASOURCE_PASSWORD` | `procureflow` | Database password |
| `SPRING_JPA_DDL_AUTO` | `update` | Hibernate schema strategy |
| `SPRING_DATA_REDIS_HOST` | `localhost` | Redis host |
| `SPRING_DATA_REDIS_PORT` | `6379` | Redis port |
| `SPRING_CACHE_TYPE` | `simple` | Cache provider |
| `APP_JWT_SECRET` | development placeholder | JWT signing secret, minimum 32 bytes |
| `APP_JWT_EXPIRATION_MS` | `86400000` | Token lifetime in milliseconds |
| `APP_CORS_ORIGINS` | `http://localhost:5173` | Comma-separated allowed origins |
| `APP_MAIL_HOST` | `localhost` | SMTP host |
| `APP_MAIL_PORT` | `1025` | SMTP port |
| `APP_MAIL_FROM` | `noreply@procureflow.local` | Sender address |

For local email testing you can run MailHog:

```bash
docker run --name procureflow-mailhog -p 1025:1025 -p 8025:8025 -d mailhog/mailhog
```

Mail UI: http://localhost:8025

## Seed Users

Development seed data is created automatically when the user table is empty.

| Role | Email | Password | Purpose |
| --- | --- | --- | --- |
| SUPER_ADMIN | admin@procureflow.local | Admin@123 | Full administration |
| PROCUREMENT_MANAGER | procurement@procureflow.local | Procure@123 | Vendors, orders, contracts, final approval |
| DEPARTMENT_MANAGER | manager@procureflow.local | Manager@123 | Department requisitions and first approval |
| FINANCE_OFFICER | finance@procureflow.local | Finance@123 | Invoices, payments, analytics |
| EMPLOYEE | employee@procureflow.local | Employee@123 | Requisition requests |
| VENDOR | vendor@procureflow.local | Vendor@123 | Vendor quotations and invoices |

> Change all seed passwords and the JWT secret before deploying to a shared environment.

## Testing

Backend tests use an in-memory H2 database in PostgreSQL compatibility mode.

```bash
mvn -f backend/pom.xml test
```

Current coverage includes:

- Authentication and restricted self-registration
- Requisition total calculation
- Approval ownership, sequencing, rejection, and invalid decisions
- Invoice cumulative limits and vendor scoping
- Partial payments, overpayments, and full payment completion
- Application context startup

Frontend production build:

```bash
cd frontend
npm run build
```

## API Overview

All routes are prefixed with `/api` except actuator and Swagger endpoints.

| Area | Base route | Representative operations |
| --- | --- | --- |
| Authentication | `/api/auth` | Login, register employee |
| Requisitions | `/api/requisitions` | Create, list, get |
| Approvals | `/api/approvals` | Approval chain, decide |
| Vendors | `/api/vendors` | Create, list, get, update, status |
| Quotations | `/api/quotations` | Submit, list by requisition, select |
| Purchase Orders | `/api/purchase-orders` | Create, list, get, status, PDF |
| Invoices | `/api/invoices` | Create, list, status, payments |
| Contracts | `/api/contracts` | Create, list, get, status |
| Departments | `/api/departments` | List, create |
| Users | `/api/users` | List and manage users |
| Notifications | `/api/notifications` | List, mark read |
| Analytics | `/api/analytics` | Summary metrics |
| Audit | `/api/audit` | Audit events |

Use Swagger UI for complete request and response schemas.

## Roles and Permissions

| Capability | SUPER_ADMIN | PROCUREMENT_MANAGER | DEPARTMENT_MANAGER | FINANCE_OFFICER | EMPLOYEE | VENDOR |
| --- | --- | --- | --- | --- | --- | --- |
| Manage users/departments | Yes | No | No | No | No | No |
| Create requisition | Yes | No | Yes | No | Yes | No |
| View requisitions | All | All | Own department | All | Own | No |
| Decide approvals | Any level | Level 2 | Level 1 | No | No | No |
| Manage vendors | Yes | Yes | No | No | No | No |
| View vendors | Yes | Yes | Yes | Yes | Redacted | No |
| Submit quotations | Yes | Yes | No | No | No | Own vendor |
| Select quotation | Yes | Yes | No | No | No | No |
| Create/update purchase orders | Yes | Yes | No | No | No | No |
| View purchase orders | Yes | Yes | Yes | Yes | No | No |
| Create invoices | Yes | No | No | Yes | No | Own vendor |
| Verify/approve invoices | Yes | No | No | Yes | No | No |
| Record payments | Yes | No | No | Yes | No | No |
| View invoices | Yes | Yes | Yes | Yes | No | No |
| Manage contracts | Yes | Yes | No | No | No | No |
| View contracts | Yes | Yes | Yes | Yes | No | No |
| Analytics | Yes | Yes | No | Yes | No | No |

## Security Notes

- Passwords are hashed with BCrypt.
- JWT tokens are required for protected routes.
- Self-registration is restricted to `EMPLOYEE`.
- Role checks use method-level authorization.
- Approval decisions verify approver identity and level order.
- Vendors can only submit quotations and invoices for their own vendor record.
- Sensitive vendor fields (`taxId`, `bankDetails`) are returned only to administrators, procurement managers, and finance officers.
- Requisition and approval visibility is scoped by role, department, or requester.
- Notification reads are restricted to the owning user.
- Business operations write audit records.
- Production deployments should use a strong `APP_JWT_SECRET`, TLS, restricted CORS origins, and rotated database credentials.

## Production Build

Build the backend JAR:

```bash
mvn -f backend/pom.xml clean package
java -jar backend/target/procureflow-backend-0.0.1-SNAPSHOT.jar
```

Build the frontend:

```bash
cd frontend
npm ci
npm run build
```

Serve `frontend/dist` through a static web server or reverse proxy, and proxy `/api` to the Spring Boot service. Set all environment variables through your deployment platform rather than committing `.env` files.

Recommended production checklist:

- Use PostgreSQL with managed backups.
- Use a managed Redis instance.
- Configure SMTP with authentication and TLS.
- Set `SPRING_JPA_DDL_AUTO=validate` after applying a migration tool such as Flyway or Liquibase.
- Put the API behind HTTPS.
- Restrict `APP_CORS_ORIGINS` to trusted domains.
- Monitor `/actuator/health`.

## License

This project is licensed under the MIT License.

Copyright (c) 2026 **N J Bala Manikantan**

See the [LICENSE](../LICENSE) file for the full text.
