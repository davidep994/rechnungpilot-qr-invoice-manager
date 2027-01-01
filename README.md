# RechnungPilot — Swiss QR Invoice Manager

![CI](https://github.com/davidep994/rechnungpilot-qr-invoice-manager/actions/workflows/ci.yml/badge.svg)

An invoice manager for Swiss small businesses and cafés that creates real
**QR-Rechnung** (Swiss QR-bill) payment parts per the SIX Implementation
Guidelines, tracks due dates and reminders, and reconciles incoming payments
automatically from bank camt.054 files.

Built by someone who ran a real café and already built a digital bank
(Helvetia Core Banking API): this is the tool that café actually needed.

> **Disclaimer:** RechnungPilot is a portfolio/demo project with fictional
> companies and invoices. It is not a certified billing product.

## Why this project

- **Swiss to the core** — QR-IBAN + QRR check digit (modulo 10 recursive),
  SCOR creditor reference (ISO 11649), NON, structured addresses, Swiss cross
  in the QR code: the official specification, implemented and unit-tested.
- **Money is never a double** — amounts are BigDecimal, VAT (MWST) rates are
  configuration, totals are tested to the centime.
- **Payments reconcile themselves** — import a camt.054 file and invoices flip
  to PAID by reference; unmatched payments wait in a manual queue.
- **Multi-tenant and safe** — JWT roles (OWNER / ACCOUNTANT read-only), tenant
  isolation verified by tests, audit log, idempotent invoice creation and
  camt.054 import.
- **German and English UI** — Angular frontend with DE/EN i18n.

## Extracta Integration

RechnungPilot can receive approved invoices from [Extracta](https://extracta.davidepinna.dev), the Swiss invoice AI intake:

```text
POST /api/imports/extracta
Authorization: Bearer <JWT>
```

The import is tenant-scoped and idempotent on `externalSource + externalDocumentId`. It creates the customer when needed, infers the Swiss MWST rate from the Extracta totals, and stores the invoice as a draft ready for review, QR-bill generation and sending. Repeating the same import returns the existing draft with `replayed: true`.

## Tech stack

- Java 21, Spring Boot, Spring Web, Spring Data JPA, Spring Security
- PostgreSQL with Flyway migrations
- PDF generation with SIX payment part (148 x 105 mm) and receipt
- JUnit 5, Testcontainers, JaCoCo
- Docker and Docker Compose
- GitHub Actions CI
- Angular frontend (planned, phase 7)

## Roadmap

- [x] Phase 0 — Foundations: repository, CI, Docker, Flyway, ADR-0001
- [x] Phase 1 — Companies and customers: registration, JWT, structured
      addresses, IBAN / QR-IBAN validation
- [x] Phase 2 — Invoices: line items, VAT, BigDecimal totals, numbering,
      DRAFT / SENT / PAID / OVERDUE / CANCELLED states
- [x] Phase 3 — QR-bill engine: SPC payload, QRR / SCOR / NON, check digits,
      QR code with Swiss cross
- [x] Phase 4 — PDF: professional invoice with QR-Rechnung payment part
- [x] Phase 5 — Due dates, scheduled overdue job, Mahnung reminders, dashboard
- [x] Phase 6 — camt.054 import and automatic reconciliation (idempotent)
- [x] Phase 7 — Angular frontend, German and English
- [x] Phase 8 — Deploy at invoices.davidepinna.dev, demo café data, screenshots

## Author

Davide Pinna — https://davidepinna.dev








