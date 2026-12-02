<div align="center">

# ProcureFlow

**Enterprise Procurement & Vendor Management Platform**

[![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![React](https://img.shields.io/badge/React-18-61DAFB?logo=react&logoColor=0B1F2A)](https://react.dev/)
[![TypeScript](https://img.shields.io/badge/TypeScript-5-3178C6?logo=typescript&logoColor=white)](https://www.typescriptlang.org/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![MIT License](https://img.shields.io/badge/License-MIT-2EA44F)](./LICENSE)

A full-stack procurement platform for requisitions, multi-level approvals, quotations, purchase orders, invoices, payments, vendor contracts, notifications, analytics, and audit trails.

[Project documentation](./ProcureFlow/README.md) · [API docs](http://localhost:8080/swagger-ui.html) · [Report an issue](https://github.com/Njbalamani/PROCURE-FLOW/issues)

</div>

---

## Overview

ProcureFlow gives procurement teams a single workflow for buying goods and services: employees raise requisitions, managers approve within limits, procurement teams compare vendor quotations, purchase orders are issued and tracked, and finance verifies invoices and records payments. Vendors participate through scoped quotation and invoice submission.

## System Architecture

```mermaid
flowchart LR
    U[Employees / Managers / Finance] --> FE[React + TypeScript SPA]
    V[Vendor users] --> FE
    FE -->|JWT REST API| API[Spring Boot API]
    API --> SEC[Spring Security + JWT]
    API --> SVC[Domain services]
    SVC --> DB[(PostgreSQL)]
    SVC --> CACHE[(Redis)]
    SVC --> MAIL[SMTP / MailHog]
    API --> DOCS[OpenAPI / Swagger UI]
    API --> PDF[PDFBox PO documents]
```

## Core Modules

| Module | Purpose |
| --- | --- |
| Authentication | JWT login, employee-only self-registration |
| Requisitions | Department requests with line items and estimated cost |
| Approvals | Sequential multi-level approval with limits and rejection handling |
| Vendors | Vendor onboarding, status lifecycle, rating, sensitive-field redaction |
| Quotations | Vendor bids, comparison, and selection |
| Purchase Orders | Requisition conversion, validation, status transitions, PDF export |
| Invoices | Verification and approval workflow with cumulative PO caps |
| Payments | Partial and full payment tracking with outstanding-balance controls |
| Contracts | Vendor contract lifecycle with scheduled expiry |
| Notifications & Audit | User notifications and business audit events |
| Analytics | Requisition, PO, invoice, vendor, and committed-spend metrics |

## Repository Layout

```text
PROCURE-FLOW/
├── README.md
├── LICENSE
└── ProcureFlow/
    ├── backend/          Spring Boot REST API
    ├── frontend/         React + TypeScript SPA
    ├── docs/             Additional documentation
    ├── .env.example      Environment variable template
    └── README.md         Detailed setup and architecture guide
```

## Quick Start

Prerequisites: Java 21, Maven 3.9+, Node.js 18+, PostgreSQL 14+, Redis 6+.

```bash
docker run --name procureflow-postgres -e POSTGRES_DB=procureflow -e POSTGRES_USER=procureflow -e POSTGRES_PASSWORD=procureflow -p 5432:5432 -d postgres:16-alpine
docker run --name procureflow-redis -p 6379:6379 -d redis:7-alpine

cd ProcureFlow
mvn -f backend/pom.xml spring-boot:run
```

In a second terminal:

```bash
cd ProcureFlow/frontend
npm install
npm run dev
```

Open http://localhost:5173 and sign in with `admin@procureflow.local` / `Admin@123`.

For the complete setup, role matrix, API map, and workflow diagrams, see the [ProcureFlow project README](./ProcureFlow/README.md).

## License

Released under the MIT License. Copyright (c) 2026 **N J Bala Manikantan**. See [LICENSE](./LICENSE).
