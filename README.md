# Part 1 — API Automation Suite (Rest Assured + Java)

Test automation for **[Restful Booker](https://restful-booker.herokuapp.com)** built with
**Rest Assured 5**, **JUnit 5**, and **Maven**, targeting **JDK 17+**.

---

## Quick start (fresh machine)

Prerequisites: **JDK 17+** and **Maven 3.8+**.

```bash
cd api-automation

# Run the full suite against the default base URI
mvn test

# Point the suite at a different environment (configurable base URI)
mvn test -Dbase.uri=https://restful-booker.herokuapp.com
#   or via environment variable:
BASE_URI=https://restful-booker.herokuapp.com mvn test

# Run a single test class
mvn test -Dtest=BookingLifecycleTests
```

Surefire reports land in `target/surefire-reports/`.
Allure results are written to `target/allure-results/` — view with `allure serve target/allure-results`
(requires the Allure CLI; not needed to run the tests).

> The demo API resets its data every ~10 minutes and can be slow on the first request after
> idling. Timeouts are set to 30s; a cold-start retry usually passes.

---

## What's covered

| Area | File | Notes |
|------|------|-------|
| **Auth** | `AuthTests` | Token retrieval; bad-credential behaviour. |
| **Booking lifecycle** | `BookingLifecycleTests` | Create, retrieve, full **PUT**, partial **PATCH**, delete (+ persistence re-checks). |
| **Querying** | `BookingQueryTests` | Filter by name, by date range, and unfiltered list. |
| **Negative / adversarial** | `NegativeTests` | Missing/invalid auth, unknown ids, malformed JSON, missing fields. |
| **Response validation** | `ResponseValidationTests` | JSON-schema validation, field matchers, full data round-trip. |

---

## Design decisions & trade-offs

- **Layered structure** — `config` → `models` → `clients` → `tests`. Tests describe
  *behaviour*; clients own *how* to call the API; specs own *transport* concerns. Adding an
  endpoint or changing a header touches one layer, not every test.
- **Configurable base URI** (requirement) — `ConfigManager` resolves every key with the
  precedence **system property → environment variable → `config.properties`**. Nothing is
  hard-coded; CI can override without edits.
- **Independent, order-free tests** (requirement) — every test creates its own data via
  `TestDataFactory` (unique, randomized names) and `BaseApiTest` deletes anything it created
  in `@AfterEach`. No test depends on another's state or on a fixed booking id.
- **POJOs + Jackson** with a fluent builder — type-safe payloads, and
  `@JsonInclude(NON_NULL)` lets the *same* `Booking` class serialize partial PATCH bodies.
- **Validation beyond status codes** — JSON-schema checks (structure/types), field-level
  matchers, and `usingRecursiveComparison()` round-trip assertions prove *what you created is
  what you get back*.
- **Assertions against observed behaviour** — Restful Booker has quirks (200 + `reason` for
  bad auth, 201 on delete, lax validation). Tests assert the contract as it *actually* behaves
  and call those quirks out in comments rather than asserting an idealized spec.
- **Fail-fast logging** — request/response are logged only when a validation fails, keeping
  green runs quiet and red runs debuggable.

## What I'd do next with more time

- Parallel execution (JUnit 5 `parallel` config) with per-thread data isolation.
- Contract testing against the published OpenAPI/Swagger spec.
- A retry/backoff wrapper for the demo API's cold-start flakiness instead of long timeouts.
- Tag-based suites (`@Tag("smoke")` / `@Tag("regression")`) for tiered CI runs.

## AI tool usage

The scaffolding (project layout, POJOs, client/spec boilerplate, and this README) was generated
with AI assistance (Claude). The test design, endpoint behaviours, and assertions were reviewed
and tuned by hand against Restful Booker's actual responses. No MCP-driven test generation was used.
