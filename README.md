<div align="center">

<img src="docs/assets/registre-logo.svg" width="100" alt="REGISTRE logo" />

# REGISTRE

### Inventory & Supply Management

**Votre inventaire, en un coup d’œil.**

[![Java](https://img.shields.io/badge/Java-23-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/)
![JavaFX](https://img.shields.io/badge/JavaFX-23.0.2-334155?style=for-the-badge)
![MySQL](https://img.shields.io/badge/MySQL-8-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-Build-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![JDBC](https://img.shields.io/badge/JDBC-Persistence-00843D?style=for-the-badge)
![JUnit 5](https://img.shields.io/badge/JUnit_5-Tests-25A162?style=for-the-badge&logo=junit5&logoColor=white)

[Overview](#overview) · [Interface](#interface) · [Features](#features) · [Architecture](#architecture) · [Getting started](#getting-started) · [Demo](#demo) · [Tests](#tests)

</div>

---

## Overview

REGISTRE is a native desktop application for inventory and supply management. Built for the Advanced Java Programming module at EMSI, it brings products, categories, suppliers and traceable stock operations into a single workspace.

> [!NOTE]
> This documentation describes the completed local demonstration build, reported on January 1, 2027. The application sources must be published together with this README to reproduce that build.

## Interface

<div align="center">
  <img src="docs/screenshots/login.webp" width="100%" alt="REGISTRE login screen — actual application screenshot" />
  <sub>Sign-in screen · Graphite, white and emerald visual identity</sub>
</div>

The final local build includes:

- Collapsible sidebar and expandable module groups.
- Native JavaFX light and dark themes.
- Animated dashboard indicators and charts with 7-, 30- and 90-day periods.
- Consistent forms, tables, vector icons, transitions and notifications.
- Responsive window layout and background loading of database operations.

## Features

| Module | Capabilities |
| :--- | :--- |
| 📊 Dashboard | Inventory value in MAD, stock indicators, charts and recent movements |
| 📦 Products | Create, edit, delete, search and filter product records |
| 🗂️ Categories | Organize the product catalog |
| 🚚 Suppliers | Maintain supplier records and contact details |
| 🔄 Stock movements | Register incoming and outgoing quantities atomically |
| 🕒 History | Browse and filter traceable stock operations |
| ⚠️ Alerts | Identify low-stock and out-of-stock products |
| 🔐 Users | Manage accounts, roles, activation and sign-in |

### Role-based access

| Capability | ADMIN | GESTIONNAIRE |
| :--- | :---: | :---: |
| Dashboard, history and alerts | ✓ | ✓ |
| Browse and search products | ✓ | ✓ |
| Manage suppliers | ✓ | ✓ |
| Register stock movements | ✓ | ✓ |
| Manage products and categories | ✓ | — |
| Manage users and permissions | ✓ | — |

### Business rules

- Unique product references and account email addresses.
- Positive prices, non-negative quantities and alert thresholds.
- Every product starts with zero stock. Stock changes through recorded movements.
- Outgoing quantities cannot exceed available stock.
- Stock updates and movement records are committed in one JDBC transaction.
- Referenced entities cannot be deleted; recorded movements remain traceable.
- Passwords use salted PBKDF2 hashes. Permissions are enforced at the service layer.

## Architecture

```mermaid
flowchart TD
    V["JavaFX · FXML · CSS"] --> C["Controllers"]
    C --> S["Services · Business rules"]
    S --> D["DAO · JDBC"]
    D --> DB[("MySQL")]
    M["Domain models"] -.-> S
    M -.-> D
    classDef ui fill:#F1F5F9,stroke:#64748B,color:#1E293B
    classDef core fill:#E8F5ED,stroke:#00843D,color:#17472C
    class V,C ui
    class S,D,M core
```

| Layer | Responsibility |
| :--- | :--- |
| Models and enums | Domain entities and strongly typed roles and movements |
| DAO | SQL queries, prepared statements, mapping and transactions |
| Services | Validation, authorization, coordination and business rules |
| Controllers | JavaFX events, navigation and interaction |
| Views | FXML layouts, styles and user feedback |
| Utils | Database configuration, sessions, password hashing and initialization |

### Data model

```mermaid
erDiagram
    CATEGORIES ||--o{ PRODUITS : classifies
    FOURNISSEURS ||--o{ PRODUITS : supplies
    PRODUITS ||--o{ MOUVEMENTS_STOCK : records
    UTILISATEURS ||--o{ MOUVEMENTS_STOCK : performs
```

Monetary values use `BigDecimal`; stock movements are represented by `ENTREE` and `SORTIE`.

## Getting started

### Requirements

- JDK 23
- Maven
- MySQL
- Git
- IntelliJ IDEA recommended

```bash
git clone https://github.com/admoujta/registre-inventory-management.git
cd registre-inventory-management
mvn clean compile
```

For a standard local installation, provision a MySQL database and a dedicated account with access to it. Import the schema after creating the database under the expected name.

```bash
mysql -u registre_user -p registre_db < database/schema.sql
cp database/db.properties.example database/db.properties
```

Set your local connection details in `database/db.properties`:

```properties
db.url=jdbc:mysql://localhost:3306/registre_db
db.username=registre_user
db.password=YOUR_LOCAL_PASSWORD
```

Use the project's administrator initialization procedure before signing in to a fresh database. Launch from the project root:

```bash
mvn javafx:run
```

Never commit real database passwords or local database files.

## Demo

The local demo build contains a separate database, `registre_demo_db`, and two demo roles. Its deterministic seed is designed to be rerunnable without duplicates.

| Demo dataset | Value |
| :--- | ---: |
| Accounts | 2 |
| Categories | 8 |
| Suppliers | 10 |
| Products | 50 |
| Stock movements | 150 |
| Units in stock | 737 |
| Low-stock products | 5 |
| Out-of-stock products | 3 |
| Inventory value | 258,864.80 MAD |

Once the final code and demo scripts are present, follow their local setup requirements, then run:

```bash
bash scripts/demo.sh init
bash scripts/demo.sh verify
bash scripts/demo.sh run
```

| Demo role | Email |
| :--- | :--- |
| Administrator | admin@register.com |
| Stock manager | gestionnaire@register.com |

Use the demo credentials configured during initialization; never reuse them in a real installation.

## Tests

```bash
mvn clean test
```

The completed local build reported **18 tests passed**, with zero failures, errors or skipped tests. Checks covered authentication, permissions, stock transactions, rollback, demo data integrity, FXML loading and navigation. A JavaFX unnamed-module warning was reported during testing; it did not fail the tests. These results are local, not a remote CI badge. Re-run the suite after publishing the final sources.

## Project structure

```text
registre-inventory-management/
├── database/
│   ├── schema.sql
│   └── db.properties.example
├── docs/
│   ├── assets/
│   ├── screenshots/
│   └── uml/
├── scripts/
│   └── demo.sh
├── src/
│   ├── main/
│   │   ├── java/com/registre/
│   │   │   ├── Main.java
│   │   │   ├── controllers/
│   │   │   ├── dao/
│   │   │   ├── enums/
│   │   │   ├── exceptions/
│   │   │   ├── models/
│   │   │   ├── services/
│   │   │   └── utils/
│   │   └── resources/
│   │       ├── css/
│   │       ├── images/
│   │       └── views/
│   └── test/java/com/registre/
├── pom.xml
└── README.md
```

## Academic context

| | |
| :--- | :--- |
| Institution | École Marocaine des Sciences de l'Ingénieur (EMSI) |
| Program | Computer Engineering & Networks — 4IIR |
| Module | Advanced Java Programming |
| Supervisor | Pr. Badr Hirchoua |
| Academic year | 2026–2027 |
| Authors | [Moujtahid Adam](https://github.com/admoujta) · Aymen Lamloum |

---

<div align="center">

**REGISTRE** — Designed for clarity. Built for traceability.

<sub>Native JavaFX desktop application · Academic software engineering project</sub>

</div>
