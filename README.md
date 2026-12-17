<div align="center">

<img src="docs/assets/registre-banner.svg" alt="REGISTRE — Inventory & Supply Management" width="100%">

<br>

**📦 Inventory control · 🔄 Stock movements · 📊 Business insights**

[![Java](https://img.shields.io/badge/Java-23-0C3023?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Maven](https://img.shields.io/badge/Maven-Build-175C3B?style=for-the-badge&logo=apachemaven&logoColor=white)](https://maven.apache.org/)
[![Status](https://img.shields.io/badge/Status-In%20development-00843D?style=for-the-badge)](#roadmap)

![JavaFX](https://img.shields.io/badge/JavaFX-Planned-334155?style=flat-square)
![MySQL](https://img.shields.io/badge/MySQL-Planned-334155?style=flat-square&logo=mysql&logoColor=white)
![JDBC](https://img.shields.io/badge/JDBC-Planned-334155?style=flat-square)
![Branch](https://img.shields.io/badge/branch-main-00843D?style=flat-square&logo=git&logoColor=white)

[Overview](#overview) &nbsp;·&nbsp; [Features](#features) &nbsp;·&nbsp; [Architecture](#architecture) &nbsp;·&nbsp; [Installation](#installation) &nbsp;·&nbsp; [Roadmap](#roadmap)

</div>

---

<a name="overview"></a>

## 🌿 Overview

REGISTRE is an academic desktop application designed to simplify inventory management for small businesses. It brings product records, supplier information and stock operations into a single system, with an emphasis on reliable data, traceability and maintainable code.

The project is developed incrementally as part of the **Advanced Java Programming** module at the École Marocaine des Sciences de l'Ingénieur (EMSI).

> [!NOTE]
> **Current phase — Project initialization.** The Maven project has been initialized. The business model, persistence layer and graphical interface are planned; they are not yet implemented.

<a name="features"></a>

## 📦 Functional scope

| Module | Planned capabilities |
| :--- | :--- |
| 📦 **Products** | Create, update, delete, list and search products |
| 🗂️ **Categories** | Organize products into categories |
| 🚚 **Suppliers** | Maintain supplier records and contact details |
| 🔄 **Stock movements** | Register incoming and outgoing stock |
| 🕒 **History** | Track movements by product and user |
| 📊 **Alerts & dashboard** | Identify low stock, shortages and inventory value |
| 🔐 **User management** | Authenticate users and distinguish administrator and manager roles |

### 🛡️ Business rules

- Every product has a unique reference, a category and a supplier.
- Prices must be strictly positive; stock quantities and alert thresholds cannot be negative.
- New products start with zero stock. Incoming and outgoing movements update their quantities.
- Outgoing movements cannot exceed the available stock.
- Stock updates and movement records must be saved atomically in a database transaction.
- Passwords must be stored as secure salted hashes, never as plaintext.

<a name="architecture"></a>

## 🏗️ Architecture

REGISTRE follows a layered MVC architecture. Each layer has a clearly defined responsibility, allowing persistence and business rules to be tested independently of the user interface.

```mermaid
flowchart TD
    V["View · JavaFX / FXML"] <--> C["Controller"]
    C <--> S["Service · Business logic"]
    S <--> D["DAO · JDBC"]
    D <--> B[("MySQL")]
    M["Domain models"] -.-> S
    M -.-> D
    classDef layer fill:#E8F3EC,stroke:#00843D,color:#202B25
    class V,C,S,D,B,M layer
```

| Layer | Responsibility |
| :--- | :--- |
| Models | Represent domain entities |
| DAO | Execute parameterized SQL and map database records |
| Services | Validate input, enforce business rules and coordinate operations |
| Controllers | Handle user actions and call services |
| Views | Present forms, tables and navigation |

The controller never accesses the database or DAO directly.

<a name="stack"></a>

## 🛠️ Technology stack

| Technology | Purpose | Status |
| :--- | :--- | :--- |
| Java 23 | Object-oriented programming | Configured |
| Maven | Build and dependency management | Configured |
| IntelliJ IDEA | Development environment | In use |
| JavaFX / FXML | Desktop user interface | Planned |
| Scene Builder | Interface design | Planned |
| MySQL | Relational persistence | Planned |
| JDBC | Database access | Planned |
| PlantUML | UML and database design | Design prepared |

<a name="data-model"></a>

## 🗄️ Data model

The initial relational design contains five core entities.

```mermaid
erDiagram
    CATEGORIE ||--o{ PRODUIT : classifies
    FOURNISSEUR ||--o{ PRODUIT : supplies
    PRODUIT ||--o{ MOUVEMENT_STOCK : records
    UTILISATEUR ||--o{ MOUVEMENT_STOCK : performs
```

The two domain enumerations are `Role` (ADMIN, GESTIONNAIRE) and `TypeMouvement` (ENTREE, SORTIE). Prices will use decimal values to preserve monetary precision.

<a name="structure"></a>

## 📁 Project structure

Current repository:

```text
registre-inventory-management/
├── src/
│   └── main/
│       └── java/
│           └── jdbcfirstclass/
│               └── Main.java
├── docs/
│   └── assets/
│       └── registre-banner.svg
├── .gitignore
├── pom.xml
└── README.md
```

The `models`, `dao`, `services`, `controllers`, `exceptions` and `utils` packages, as well as FXML resources and tests, will be introduced during development.

<a name="installation"></a>

## 🚀 Getting started

### 01 — Prerequisites

- JDK 23 (matching the current Maven configuration)
- Maven
- Git
- IntelliJ IDEA (recommended)

### 02 — Clone and compile

```bash
git clone https://github.com/admoujta/registre-inventory-management.git
cd registre-inventory-management
mvn clean compile
```

Open the root directory or `pom.xml` in IntelliJ IDEA, select JDK 23, and run `jdbcfirstclass.Main`.

At this stage, the entry point contains only the initial Java sample. Database setup and JavaFX launch instructions will be added once those layers are available.

<a name="roadmap"></a>

## 🗺️ Development roadmap

- [x] Project requirements and UML design
- [x] Git repository and Maven initialization
- [ ] MySQL schema and domain models
- [ ] JDBC connection and DAO implementation
- [ ] Business services and custom exceptions
- [ ] JavaFX views and controllers
- [ ] Integration tests and final validation
- [ ] Installation and user documentation

<div align="center">

**Development milestones · 2 of 8 completed**

![Roadmap progress](https://img.shields.io/badge/Progress-25%25-00843D?style=for-the-badge)

</div>

Development takes place on the `main` branch with incremental, focused commits. Database credentials and local secrets must not be committed.

<a name="academic"></a>

## 🎓 Academic context

| | |
| :--- | :--- |
| Institution | École Marocaine des Sciences de l'Ingénieur — EMSI |
| Program | Computer Engineering & Networks — 4IIR |
| Module | Advanced Java Programming |
| Supervisor | Pr. Badr Hirchoua |
| Academic year | 2026–2027 |
| Developer | [Adam](https://github.com/admoujta) |

---

<div align="center">

**REGISTRE.** — Designed with clarity. Built layer by layer.

[![GitHub](https://img.shields.io/badge/Developed%20by-Adam-102A23?style=for-the-badge&logo=github)](https://github.com/admoujta)

<sub>EMSI · Advanced Java Programming · 2026–2027</sub>

</div>
