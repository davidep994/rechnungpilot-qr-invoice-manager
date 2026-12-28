# ADR-0001: Modular monolith with a pure QR-bill engine

Date: 2026-12-28
Status: Accepted

## Context

RechnungPilot is built by one developer as a portfolio project that must
also be credible as a real product for Swiss small businesses. The domain
has clear boundaries: companies and customers, invoices, the QR-bill
engine (SIX guidelines), PDF generation, reminders, and camt.054
reconciliation.

## Decision

- One Spring Boot application (modular monolith), PostgreSQL, Flyway.
- Packages mirror the domain boundaries; modules talk through services,
  never through each other's repositories.
- The QR-bill engine is a pure Java module: no Spring, no database.
  Payload building, QRR/SCOR/NON references and check digits are plain
  functions, unit-tested against the SIX specification.
- Money is BigDecimal everywhere. No double, no float.
- No microservices, no Kafka, no message broker.

## Consequences

- One deployable, one database, simple operations, fast iteration.
- The QR-bill engine can be extracted into a library later without
  touching the rest of the system.
- If a module ever needs independent scaling, the package boundaries
  show exactly where to cut.