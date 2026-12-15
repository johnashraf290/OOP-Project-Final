# Semiramis 1 — Gold Bazaar POS & Workshop System

![Java](https://img.shields.io/badge/Java-17-orange)
![Maven](https://img.shields.io/badge/build-Maven-blue)
![SQL Server](https://img.shields.io/badge/DB-SQL%20Server-red)
![Tests](https://img.shields.io/badge/tests-61%20passing-brightgreen)

A terminal (text-menu) point-of-sale and workshop system for **Semiramis 1**, a gold-jewelry and souvenir
bazaar in Luxor. It is written in **Java 17** on top of a **SQL Server** database, and was built as the
final project for the Object-Oriented Programming course (AASTMT, 3rd term).

Every table in the Phase 2 relational schema has a matching class or relationship in the code, and the
code deliberately sticks to the concepts covered in the OOP lectures (see [OOP concepts](#oop-concepts)).

---

## Contents
- [Features](#features)
- [Quick start](#quick-start)
- [Database setup](#database-setup)
- [Running the app](#running-the-app)
- [Running the tests](#running-the-tests)
- [Project structure](#project-structure)
- [Architecture](#architecture)
- [Design patterns](#design-patterns)
- [OOP concepts](#oop-concepts)
- [UML diagrams](#uml-diagrams)
- [Known limits](#known-limits)
- [Documentation](#documentation)

---

## Features

| Screen | What it does |
|---|---|
| **New sale** | Scan tagged jewelry (priced by *net metal weight × today's gram rate + making charge*) or add souvenirs by SKU. The best discount is picked automatically (VIP 10% / large tour group 5%). Pay in EGP, USD, EUR or GBP with the exchange rate frozen on each payment. Checkout is saved in **one SQL transaction**, and the jewelry flips to *Sold* atomically. |
| **Dashboard** | Headline numbers, revenue per day, revenue by category and agency commission owed, drawn as text bar charts, plus a line chart of the live gold rate. |
| **Catalog & stock** | Products, tagged jewelry (net weight derived from mounted stones) and metal rates. |
| **Customers** | Add customers with validation (tourists need a passport number). |
| **Custom orders** | Bespoke workshop orders move *Ingot Casting → Goldsmithing → Hallmarking → Ready*. Goldsmiths are assigned (M:N), and a notice is printed when an order is ready. |
| **Reports** | Invoice totals, agency commissions, cash-drawer variances and showcase stock value. |
| **Gold rates & live feed** | Rates per metal that move while the shop is open. The open invoice re-prices itself; the **first payment locks the price**. Switch the live feed on, or type a rate by hand. |
| **Receipts & certificates (PDF)** | After checkout, print a PDF receipt (weights, gram rates, payments per currency, totals in other currencies) and one certificate of authenticity per gold or silver piece, with a verification code. Written with **no PDF library**. |

---

## Quick start

```bat
:: 1. Create the database (SSMS / Azure Data Studio): run db\01_schema.sql then db\02_seed.sql
:: 2. Create the app login (see "Database setup" below)
:: 3. Run
cd app
mvn compile exec:java
```

On Windows you can just double-click **`app\run.bat`**.

### Requirements
- **JDK 17** or newer
- **Maven 3.9+** (or the Maven bundled with IntelliJ IDEA; `run.bat` falls back to it when `mvn` is not on the PATH)
- **SQL Server** (Express is fine) with TCP/IP enabled on port **1433**

---

## Database setup

The scripts are in [`db/`](db) and are meant to be run in order:

| Script | Purpose |
|---|---|
| `01_schema.sql` | Creates database `Semiramis1`: 24 tables (17 entities, 4 multi-valued phone tables, 3 M:N tables) and 3 views. Re-runnable. |
| `02_seed.sql` | Sample data (employees, customers, agencies, products, jewelry, rates). Run it **once** on a fresh schema; it relies on IDs starting at 1. |
| `03_queries.sql` | *(optional)* The report queries used by the *Reports* screen. |
| `04_demo_sales.sql` | *(optional)* 90 demo invoices over the last 30 days so the dashboard has data. Invoices start with `DEMO-`; running it again replaces them. |

### App login

The app connects as a dedicated SQL login, **`semiramis_app`**, that can only read and write `Semiramis1`.
Create it once in SSMS (choose your own password):

```sql
CREATE LOGIN semiramis_app WITH PASSWORD = '<your-password>', DEFAULT_DATABASE = Semiramis1, CHECK_POLICY = OFF;
USE Semiramis1;
CREATE USER semiramis_app FOR LOGIN semiramis_app;
ALTER ROLE db_datareader ADD MEMBER semiramis_app;
ALTER ROLE db_datawriter ADD MEMBER semiramis_app;
```

### Connection settings

`Database` reads its settings from a JVM system property first, then an environment variable, then a
local-development default:

| Setting | System property | Environment variable | Default |
|---|---|---|---|
| JDBC URL | `semiramis.db.url` | `SEMIRAMIS_DB_URL` | `jdbc:sqlserver://localhost:1433;databaseName=Semiramis1;encrypt=true;trustServerCertificate=true` |
| User | `semiramis.db.user` | `SEMIRAMIS_DB_USER` | `semiramis_app` |
| Password | `semiramis.db.password` | `SEMIRAMIS_DB_PASSWORD` | local dev default |

```bat
set SEMIRAMIS_DB_PASSWORD=<your-password>
```

---

## Running the app

| Option | How |
|---|---|
| IntelliJ IDEA | Open the `app` folder as a Maven project and run **`com.semiramis.tui.TuiApp`**. |
| Command line | `cd app` then `mvn compile exec:java` |
| Windows | Double-click `app\run.bat` |

Every screen is a numbered menu: type the number and press **Enter**; **`0`** goes back.
Colours work in Windows Terminal and on Linux/macOS; set `NO_COLOR=1` to turn them off.
PDFs are saved to `Semiramis/documents` in your home folder, and the app offers to open them.

### Demo script (about 3 minutes)
1. Open **Dashboard**.
2. **Gold rates & live feed** → switch the live feed **ON**.
3. **New sale** → cashier *Sara Ibrahim* → add tag `TAG-0001`.
4. Choose **Refresh** a few times and watch the line re-price as the gold rate moves.
5. Add a payment (the price locks) → **Checkout**.
6. **Print receipt** and **Print certificates**.

Other sample data: tag `TAG-0002` (21K chain), SKU `PP-SCRL-006` (papyrus).

---

## Running the tests

```bat
cd app
mvn test
```

61 JUnit 5 tests in [`app/src/test`](app/src/test/java/com/semiramis). They use an in-memory fake store
(`TestData.FakeStore`), so **no database is needed**.

| Test class | Tests | Covers |
|---|---|---|
| `MoneyAndPricingTest` | 11 | money arithmetic, jewelry pricing, discounts |
| `SaleServiceTest` | 11 | adding lines, checkout, discount selection |
| `OrderAndPaymentTest` | 12 | order stages, payment validation, recursion, copy constructor |
| `LiveGoldRateTest` | 14 | observers, re-pricing, price lock, stopping the thread |
| `SalesAnalyticsTest` | 6 | dashboard figures |
| `DocumentsTest` | 7 | PDF structure, certificate codes |

---

## Project structure

```
semiramis/
├── app/                              Maven project
│   ├── pom.xml
│   ├── run.bat                       Windows launcher
│   └── src/
│       ├── main/java/com/semiramis/
│       │   ├── model/                domain classes
│       │   ├── pricing/              discount rules (Strategy)
│       │   ├── market/               live gold rate (Observer + thread)
│       │   ├── document/             PDF receipts & certificates
│       │   ├── service/              use cases
│       │   ├── repo/                 repository interfaces
│       │   │   └── jdbc/             SQL Server implementation (Singleton Database)
│       │   ├── exception/            custom exception hierarchy
│       │   └── tui/                  text user interface (entry point TuiApp)
│       └── test/java/com/semiramis/  JUnit 5 tests
├── db/                               SQL scripts (schema, seed, queries, demo data)
├── docs/
│   ├── Semiramis_Project_Report.pdf
│   └── Semiramis 1 project presentation.pdf
└── uml/                              PlantUML sources (.puml) and rendered diagrams (.png)
```

| Package | Role |
|---|---|
| `model` | `Person` → `Employee` / `Customer`, `Product` → `JewelryProduct` / `FixedPriceProduct`, `PaymentMethod` → `CashPayment` / `CardPayment` / `WireTransferPayment`, `Sale`, `SaleLine`, `Payment`, `CustomizedOrder`, `OrderStatus`, `Money` … |
| `pricing` | `DiscountPolicy` (interface), `VipDiscount`, `GroupVisitDiscount`, `NoDiscount`, `BestOfDiscount` |
| `market` | `GoldRateFeed`, `RateListener`, `RateChange`, `RateTicker` (own `Thread`), `RateHistory` |
| `document` | `PdfWriter`, `PdfPage`, `PdfFont`, `PdfColor`, `DocumentTemplate` (abstract), `ReceiptDocument`, `CertificateDocument`, `Certificate` |
| `service` | `SaleService`, `OrderService`, `SalesAnalytics` (`Total<K>`, `Kpis`), `DocumentService` |
| `repo` | Generic `ReadRepository<T>` and one interface per table group; `repo.jdbc` holds the JDBC classes and `Database` |
| `exception` | `SemiramisException` and 7 specific subclasses |
| `tui` | `TuiApp`, `Screen` (interface), `MenuScreen` (abstract), one screen per menu entry, `Console`, `TextTable`, `TextChart` |

---

## Architecture

```
  tui  ──►  service  ──►  repo (interfaces)  ◄──  repo.jdbc  ──►  SQL Server
   │          │                                       │
   │          ├──► pricing   (Strategy)                └── Database (Singleton)
   │          ├──► document  (PDF)
   └──────────┴──► market    (Observer, background thread)
                    model    (used by every layer)
```

- The **TUI** only talks to services and repository *interfaces*. `AppContext` is the one place that
  decides which concrete JDBC classes are used (upcasting to the interface type).
- **Services** hold the business rules and are tested with fake repositories, so tests never touch the database.
- **Checkout** runs in a single JDBC transaction with `commit` / `rollback`; every JDBC resource is closed in `finally`.

---

## Design patterns

| Pattern | Where | Why |
|---|---|---|
| **Singleton** | `repo.jdbc.Database` | One object holds the connection settings: private constructor + `getInstance()`. |
| **Strategy** | `pricing.DiscountPolicy` → `VipDiscount`, `GroupVisitDiscount`, `NoDiscount`, picked by `BestOfDiscount` | Each discount rule is its own class; a new rule needs no change to `Sale`. |
| **Observer** | `market.GoldRateFeed` (subject) and `RateListener` (observers: `RateHistory`, `RatesBoard`, `SalesScreen`) | When the gold rate moves, the status line, the rate chart and the open invoice all update. |

---

## OOP concepts

The code uses the lecture topics only: classes and objects, the four pillars, overloading and overriding,
constructors, access modifiers, packages, `this` / `super` / `final`, `static`, abstract classes, interfaces
(with a `default` method), arrays, wrapper classes, `String` and `Math`, recursion, exceptions and UML.
Kept on purpose beyond the lectures: JDBC, `ArrayList`, generics and the live-rate thread.
There are **no** lambdas, streams, `Optional`, records, enums, `switch` expressions, text blocks, `var`,
`Map` / `Set` or `java.util.concurrent`.

| Concept | Where |
|---|---|
| Encapsulation | private fields, getters, validating constructors/setters (`Person.setFirstName`, `Employee.setSalary`); lists returned as copies (`Sale.getLines()`) |
| Inheritance | `Person` → `Employee`, `Customer`; `Product` → `JewelryProduct`, `FixedPriceProduct`; `PaymentMethod` → 3 payment types; `MenuScreen` → screens; `SemiramisException` → 7 exceptions |
| Polymorphism | `Product.quote()`, `PaymentMethod.validate()`, `Person.describe()`, `DiscountPolicy.discountFor()`, `MenuScreen.handle()`, the `Screen[]` loop in `TuiApp` |
| Overloading | `Money.of(BigDecimal, …)` / `Money.of(String, …)`, `Money.times(int / BigDecimal)`, 3 `SaleService` constructors, `Console.askInt`, `PdfWriter.newPage()` |
| Abstraction | abstract `Person`, `Product`, `PaymentMethod`, `DocumentTemplate`, `MenuScreen`; interfaces `DiscountPolicy`, `RateListener`, `Screen`, the repositories |
| Constructors | chaining with `this(...)` and `super(...)`; copy constructors `Metal(Metal)`; private constructors in `Money`, `OrderStatus`, `PdfFont`, `Database` |
| static / final | `Customer.VIP`, `OrderStatus.STAGES`, `Sale.TOLERANCE`, `Money.egp()`, `final class Money` |
| Interface default method | `DiscountPolicy.appliesTo()` (overridden in `NoDiscount`) |
| Arrays | `Customer.TYPES`, `DiscountPolicy[]` in `BestOfDiscount`, `Screen[]` in `TuiApp`, `String[][]` in `TextTable` |
| Recursion | `Employee.levelsFromTop()`, `Employee.chainOfCommand()`, `JdbcEmployeeRepository.build()` |
| Exceptions | custom `SemiramisException` hierarchy, `try` / `catch` / `finally`, `throws SQLException`, rollback on error |
| Generics | `ReadRepository<T>`, `Total<K>`, `Console.choose<T>()`, `TextChart.bars<K>()` |
| Threads | `RateTicker implements Runnable` in a daemon `Thread`; `synchronized` methods in `GoldRateFeed`, `RateHistory`, `RatesBoard` |

---

## UML diagrams

All diagrams are in [`uml`](uml) as PlantUML sources (`.puml`) with rendered PNGs.

| Diagram | File |
|---|---|
| Use case | [`usecase.png`](uml/usecase.png) |
| Full class diagram | [`class_full.png`](uml/class_full.png) |
| Class diagrams per package | `class_model`, `class_pricing`, `class_pricing_market`, `class_service`, `class_jdbc`, `class_document`, `class_tui` |
| Package diagram | [`package.png`](uml/package.png) |
| Sequence diagrams | `seq_checkout`, `seq_order`, `seq_liverate` |
| State diagrams | `state_order`, `state_jewelry` |
| Activity diagram | `activity_sale` |
| ER diagram | [`er.png`](uml/er.png) |

![Class diagram](uml/class_full.png)

---

## Known limits

- The live gold rate is **simulated** (a random walk around the day's rate in the `METALS` table) or typed by hand. Live rates live in memory; the rate used on a sale is stored on its lines.
- Prices lock at the **first payment**; lines added later use the rate of that moment.
- The certificate's verification code is a checksum of the printed data, not a digital signature.
- PDFs use the built-in Latin fonts, so Arabic names print as `?`.
- Business rules (12% gold / 25% silver making charge, 10% VIP and 5% group discount, card and wire limits) are assumptions to confirm with the shop.
- The text UI shows the live price when a screen is redrawn (choose *Refresh* in a sale); it does not redraw while you type.
- `BigDecimal`, `LocalDate` and JUnit are used as ready-made library tools; they are not part of the lectures.

---

## Documentation

- **Project report:** [`docs/Semiramis_Project_Report.pdf`](docs/Semiramis_Project_Report.pdf)
- **Presentation:** [`docs/Semiramis 1 project presentation.pdf`](<docs/Semiramis 1 project presentation.pdf>)
- **UML:** [`uml`](uml)
- **SQL scripts:** [`db`](db)