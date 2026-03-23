# Spring Arch Demo

A Spring Boot 4 educational project demonstrating **Clean Architecture, Domain Events, CQRS, Modular Monolith (Spring Modulith), Rich Domain Model, and jMolecules** in a pragmatic style.

The domain is a simplified **project controlling** system for architecture/engineering firms: managing projects with budgets, tracking time, and creating invoices.

## Tech Stack

- Java 21, Spring Boot 4.0.x, Gradle Kotlin DSL + version catalog
- H2 in-memory + Spring Data JPA
- Spring Modulith for module boundaries and event handling
- ArchUnit for layer dependency enforcement
- jMolecules for architectural annotations

## Running the Application

```bash
./gradlew bootRun
```

- REST API: http://localhost:8080
- H2 Console: http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:mem:archdemo`, user: `sa`, no password)

## Running Tests

```bash
./gradlew test
```

---

## Architectural Concepts

### 1. Clean Architecture — Layers

Each business module follows Clean Architecture with four layers. Dependencies point inward: presentation → application → domain. Infrastructure is a plugin — it depends on application, never the other way around.

```
presentation/web/   → REST controllers, request/response models
application/        → Use cases (feature slices), commands, queries, DTOs
domain/             → Entities, value objects, domain services, repository interfaces
infrastructure/     → Persistence implementations, external service implementations
```

**Example:** [`project/`](src/main/java/com/example/archdemo/project/) module structure.

### 2. Layer Architecture Test — ArchUnit

Layer rules are enforced automatically by [`LayerArchitectureTests`](src/test/java/com/example/archdemo/LayerArchitectureTests.java). The test uses `consideringOnlyDependenciesInLayers()`, which means only classes in the four named layers are checked — classes in `shared/` and `reporting/` are intentionally excluded.

```
Presentation  →  Application only
Infrastructure  →  Application + Domain
Application  →  Domain only
Domain  →  nothing
```

If a controller ever imports a domain class directly, or a use case imports an infrastructure class, the test fails with a clear violation message.

### 3. Rich Domain Model

Entities enforce their own invariants. No public setters — state changes only through behavior methods. Factory methods are the only way to create entities.

- [`Project.create()`](src/main/java/com/example/archdemo/project/domain/Project.java) — factory method, validates via business rules, registers `ProjectCreated` event
- [`Project.consumeBudget()`](src/main/java/com/example/archdemo/project/domain/Project.java) — behavior method that modifies budget and raises `BudgetExceeded` if exceeded
- [`Invoice.addLineItem()`](src/main/java/com/example/archdemo/invoicing/domain/Invoice.java) — guarded by `InvoiceMustBeDraftRule`
- [`Invoice.markSent()`](src/main/java/com/example/archdemo/invoicing/domain/Invoice.java) — state transition with guard
- [`TimeEntry.log()`](src/main/java/com/example/archdemo/timetracking/domain/TimeEntry.java) — factory method, calculates cost automatically

### 4. Business Rules Pattern

Business rules are first-class objects extending [`BusinessRule`](src/main/java/com/example/archdemo/shared/BusinessRule.java). Each rule encapsulates a single validation with a descriptive error message.

```java
new BudgetMustNotBeNegativeRule(budget.totalBudget()).check(); // throws if violated
```

- [`BudgetMustNotBeNegativeRule`](src/main/java/com/example/archdemo/project/domain/rules/BudgetMustNotBeNegativeRule.java) — validates budget amount on creation
- [`InvoiceMustBeDraftRule`](src/main/java/com/example/archdemo/invoicing/domain/rules/InvoiceMustBeDraftRule.java) — guards invoice modifications

Rules live exclusively in the domain layer and are checked inside domain entity methods via `BaseEntity.checkRule()`. Simple cross-entity guards (e.g., name uniqueness) are handled with inline checks in the application layer, since they require repository access.

### 5. Domain Events

Two separate concepts for events:

**Internal domain events** — emitted by entities, dispatched automatically by Spring Data on `save()`. Private to the module.

- [`ProjectCreated`](src/main/java/com/example/archdemo/project/domain/events/ProjectCreated.java) — raised by `Project.create()`
- [`BudgetExceeded`](src/main/java/com/example/archdemo/project/domain/events/BudgetExceeded.java) — raised by `Project.consumeBudget()`
- [`TimeEntryLogged`](src/main/java/com/example/archdemo/timetracking/domain/events/TimeEntryLogged.java) — raised by `TimeEntry.log()`
- [`InvoiceCreated`](src/main/java/com/example/archdemo/invoicing/domain/events/InvoiceCreated.java) — raised by `Invoice.create()`

**Integration events** — the public cross-module API for events. Live at the module root so other modules can depend on them. Not the same as domain events: they only carry what consumers need and don't leak domain internals.

- [`TimeEntryLoggedEvent`](src/main/java/com/example/archdemo/timetracking/TimeEntryLoggedEvent.java) — the published integration event for time entry logged

**Translator pattern** — [`TimeEntryEventTranslator`](src/main/java/com/example/archdemo/timetracking/application/logtimeentry/TimeEntryEventTranslator.java) listens to the internal `TimeEntryLogged` domain event and re-publishes it as the `TimeEntryLoggedEvent` integration event. This decouples the domain model from the cross-module contract.

**Event listeners** (via `@ApplicationModuleListener`): Guaranteed delivery across module boundaries.

- [`TimeEntryLoggedHandler`](src/main/java/com/example/archdemo/project/application/consumebudget/TimeEntryLoggedHandler.java) (project module) — consumes budget when time is logged
- [`AddTimeEntryLineHandler`](src/main/java/com/example/archdemo/invoicing/application/addtimeentryline/AddTimeEntryLineHandler.java) (invoicing module) — adds line item to draft invoice

### 6. CQRS — Feature-Sliced Use Cases with Typed Contracts

Lightweight CQRS: separate command and query use cases, single database.

Each use case is typed with explicit contracts from [`shared/`](src/main/java/com/example/archdemo/shared/):

- [`Command<R>`](src/main/java/com/example/archdemo/shared/Command.java) — marker interface for commands; `R` is the return type
- [`Query<R>`](src/main/java/com/example/archdemo/shared/Query.java) — marker interface for queries; `R` is the return type
- [`UseCase<C, R>`](src/main/java/com/example/archdemo/shared/UseCase.java) — executable interface with a single `execute(C command): R` method
- [`Nothing`](src/main/java/com/example/archdemo/shared/Nothing.java) — sentinel value for void-returning commands (avoids `Void` / `null` awkwardness)

```java
// Command declares what it returns
public record ConsumeBudgetCommand(...) implements Command<Nothing> {}

// Use case declares its contract explicitly
public class ConsumeBudgetUseCase implements UseCase<ConsumeBudgetCommand, Nothing> {
    public Nothing execute(ConsumeBudgetCommand command) { ... }
}
```

| Commands (write through rich domain model) | Queries (read projections) |
|---|---|
| [`CreateProjectUseCase`](src/main/java/com/example/archdemo/project/application/createproject/CreateProjectUseCase.java) → `UUID` | [`GetProjectUseCase`](src/main/java/com/example/archdemo/project/application/getproject/GetProjectUseCase.java) → `ProjectSummary` |
| [`ConsumeBudgetUseCase`](src/main/java/com/example/archdemo/project/application/consumebudget/ConsumeBudgetUseCase.java) → `Nothing` | [`GetTimeEntriesUseCase`](src/main/java/com/example/archdemo/timetracking/application/gettimeentries/GetTimeEntriesUseCase.java) → `List<TimeEntrySummary>` |
| [`LogTimeEntryUseCase`](src/main/java/com/example/archdemo/timetracking/application/logtimeentry/LogTimeEntryUseCase.java) → `UUID` | [`GetInvoiceUseCase`](src/main/java/com/example/archdemo/invoicing/application/getinvoice/GetInvoiceUseCase.java) → `InvoiceSummary` |
| [`CreateInvoiceUseCase`](src/main/java/com/example/archdemo/invoicing/application/createinvoice/CreateInvoiceUseCase.java) → `UUID` | |

### 7. Modular Monolith — Spring Modulith

Five modules discovered by Spring Modulith, each with a [`package-info.java`](src/main/java/com/example/archdemo/project/package-info.java) defining module metadata:

- **project** — project controlling with budgets
- **timetracking** — time entry logging
- **invoicing** — invoice creation
- **reporting** — budget reports (vertical slice example)
- **shared** — cross-cutting types (open module, all types visible to all modules)

**Inter-module communication:**
- **Module classes** ([`ProjectModule`](src/main/java/com/example/archdemo/project/ProjectModule.java), [`TimeTrackingModule`](src/main/java/com/example/archdemo/timetracking/TimeTrackingModule.java), [`InvoicingModule`](src/main/java/com/example/archdemo/invoicing/InvoicingModule.java)) — public API for direct synchronous calls between modules. Named `*Module` because they represent the module boundary; their explicit methods correspond to what would become HTTP endpoints if the module were extracted to a service.
- **Integration Events** — loosely coupled communication (e.g., `TimeEntryLoggedEvent` flows to both project and invoicing modules)

**Module boundary rules enforced by [`ModularityTests.verify()`](src/test/java/com/example/archdemo/ModularityTests.java):**
- Only types in a module's root package are visible to other modules. Sub-packages (`application/`, `domain/`, `infrastructure/`) are internal.
- The `reporting/` module imports only `ProjectModule` and `ProjectData` — both at the `project/` root. This is valid.

### 8. jMolecules — Architectural Annotations

jMolecules annotations express DDD building blocks directly in code:

- `@AggregateRoot` — [`Project`](src/main/java/com/example/archdemo/project/domain/Project.java), [`TimeEntry`](src/main/java/com/example/archdemo/timetracking/domain/TimeEntry.java), [`Invoice`](src/main/java/com/example/archdemo/invoicing/domain/Invoice.java)
- `@ValueObject` — [`Money`](src/main/java/com/example/archdemo/shared/Money.java), [`Budget`](src/main/java/com/example/archdemo/project/domain/Budget.java), [`Duration`](src/main/java/com/example/archdemo/timetracking/domain/Duration.java), [`HourlyRate`](src/main/java/com/example/archdemo/timetracking/domain/HourlyRate.java)
- `@Repository` — [`ProjectRepository`](src/main/java/com/example/archdemo/project/application/port/ProjectRepository.java), [`TimeEntryRepository`](src/main/java/com/example/archdemo/timetracking/application/port/TimeEntryRepository.java), [`InvoiceRepository`](src/main/java/com/example/archdemo/invoicing/application/port/InvoiceRepository.java)
- `@Service` — [`BudgetHealthEvaluator`](src/main/java/com/example/archdemo/project/domain/service/BudgetHealthEvaluator.java)

### 9. Domain Services

For logic that doesn't fit inside a single entity:

[`BudgetHealthEvaluator`](src/main/java/com/example/archdemo/project/domain/service/BudgetHealthEvaluator.java) — evaluates the health of a project's budget, returning a `BudgetAlertLevel` (HEALTHY / WARNING / CRITICAL / EXCEEDED). No repository access — operates on the `Budget` value object passed by the use case.

### 10. Repository Pattern — Ports and Adapters + Custom Implementation

Repository interfaces live in `application/port/` — the application layer defines what it needs, with no dependency on Spring Data. The infrastructure layer implements and wires the adapters.

- [`ProjectRepository`](src/main/java/com/example/archdemo/project/application/port/ProjectRepository.java), [`InvoiceRepository`](src/main/java/com/example/archdemo/invoicing/application/port/InvoiceRepository.java) — plain port interfaces
- [`TimeEntryRepository`](src/main/java/com/example/archdemo/timetracking/application/port/TimeEntryRepository.java) + [`TimeEntryCustomRepository`](src/main/java/com/example/archdemo/timetracking/application/port/TimeEntryCustomRepository.java) — port with a custom query method
- [`TimeEntryCustomRepositoryImpl`](src/main/java/com/example/archdemo/timetracking/infrastructure/persistence/TimeEntryCustomRepositoryImpl.java) — implements the custom query with JPQL via `EntityManager`

### 11. External Service Pattern — Dependency Inversion

The timetracking module demonstrates dependency inversion for external dependencies:

- **Interface** (application layer): [`HourlyRateService`](src/main/java/com/example/archdemo/timetracking/application/services/HourlyRateService.java) — defines what the use case needs
- **Implementation** (infrastructure layer): [`DefaultHourlyRateService`](src/main/java/com/example/archdemo/timetracking/infrastructure/external/DefaultHourlyRateService.java) — provides how it's done (hardcoded for demo; in production: REST/gRPC call to HR system)

The application layer depends on the interface. The infrastructure layer provides the implementation. The dependency points inward.

### 12. Model Separation — No Domain Leaking

Strict separation between API models, commands/queries, and domain entities:

```
Presentation layer           Application layer              Domain layer
─────────────────            ─────────────────              ──────────────
CreateProjectRequest  ──→    CreateProjectCommand  ──→      Project.create()
                      map                           map
ProjectResponse       ←──    ProjectSummary         ←──     (query projection)
                      map                           map
```

- **Request/Response models** live in [`presentation/web/<feature>/`](src/main/java/com/example/archdemo/project/presentation/web/)
- **Commands, Queries, and Summary DTOs** are co-located in their use case sub-package (e.g., [`application/createproject/`](src/main/java/com/example/archdemo/project/application/createproject/))
- **Module-root types** (`ProjectData`, `TimeEntryLoggedEvent`) are the inter-module public API — exposed to other modules
- **Domain entities** never leak outside the domain layer

### 13. Vertical Slice Architecture — Reporting Module

The [`reporting/`](src/main/java/com/example/archdemo/reporting/) module demonstrates **Vertical Slice Architecture** as an educational contrast to the layered approach used in other modules.

Each feature is a self-contained folder with everything it needs:

```
reporting/getprojectbudgetreport/
├── GetProjectBudgetReportController.java   (REST endpoint)
├── GetProjectBudgetReportRequest.java      (API model)
├── GetProjectBudgetReportQuery.java        (query)
├── ProjectBudgetReportDto.java             (response DTO)
└── GetProjectBudgetReportHandler.java      (handler — queries ProjectModule)
```

No layers, no shared abstractions. One folder = one feature. The handler calls `ProjectModule.getProject()` — the cross-module public API — to fetch project data.

---

## REST API Endpoints

### Projects
- `POST /api/projects` — Create a project
- `GET /api/projects/{id}` — Get project details

### Time Entries
- `POST /api/time-entries` — Log a time entry
- `GET /api/time-entries/project/{projectId}` — Get time entries for a project

### Invoices
- `POST /api/invoices` — Create a draft invoice
- `GET /api/invoices/{id}` — Get invoice details

### Reports
- `GET /api/reports/project-budget/{projectId}` — Get project budget report

---

## Event Flow

```
TimeEntry.log()
    └─ TimeEntryLogged (domain event, internal to timetracking)
           └─ TimeEntryEventTranslator
                  └─ TimeEntryLoggedEvent (integration event, public)
                         ├─→ [project module]   TimeEntryLoggedHandler → ConsumeBudgetUseCase
                         │       └─ if exceeded → BudgetExceeded event
                         └─→ [invoicing module] AddTimeEntryLineHandler → adds line item to draft invoice
```
