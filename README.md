<div align="center">

# Mutual Fund Management System

**A Java Swing desktop application for managing mutual funds, investors and portfolios on a normalised MySQL database.**

![Java](https://img.shields.io/badge/Java-17+-ED8B00?logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/UI-Java%20Swing-5382A1)
![MySQL](https://img.shields.io/badge/MySQL-8.x-4479A1?logo=mysql&logoColor=white)
![JDBC](https://img.shields.io/badge/Data%20access-JDBC%20%2B%20DAO-6DB33F)

</div>

<!-- Tip: add a screenshot of the Portfolio tab here, e.g. ![Portfolio](docs/portfolio.png) -->

## Overview

Mutual funds are a rules-heavy domain: NAV changes daily, every purchase is a lot with its own cost basis, SIPs create recurring transactions, and returns have to be computed consistently across all of it. This project models that domain in a **15-table relational schema** and puts a layered Java desktop app on top of it.

## Features

- **Secure login & registration:** salted SHA-256 password hashing (`SecureRandom` salts), account activation flags, last-login tracking
- **Fund catalogue:** add, edit and browse funds with category, risk level, NAV, fund manager and expense ratio
- **User management:** create and manage investor accounts
- **Portfolio view:** per-user holdings with invested amount, current value and % return, category allocation, and a detailed performance / risk-analysis view
- **Investments:** add, edit and delete holdings; export the portfolio to CSV; print a portfolio report
- **Systematic Investment Plans (service layer):** monthly / quarterly / yearly SIPs that buy units at the current NAV and log each instalment as a transaction

## Architecture

```mermaid
flowchart LR
    UI[Swing UI<br/>MainFrame · Login/Registration<br/>Fund · User · Portfolio panels] --> SVC[Service layer<br/>Auth · User · MutualFund · SIP]
    SVC --> DAO[DAO layer<br/>JDBC PreparedStatements]
    DAO --> DB[(MySQL<br/>mutual_fund_db)]
    UTIL[Utils<br/>Password · Validation · Date · Number] -.-> SVC
```

```
com/mutualfund/
├── Main.java              # Entry point: login dialog → main window
├── model/                 # User, MutualFund, Investment, SystematicInvestmentPlan
├── dao/                   # DBConnection (singleton) + one DAO per aggregate
├── service/               # AuthService, UserService, MutualFundService, SIP service
├── ui/                    # MainFrame, panels and dialogs
└── util/                  # PasswordUtils, ValidationUtils, DateUtils, NumberUtils
resources/db/schema.sql    # Schema, indexes and sample data
```

## Database design

The schema in [`resources/db/schema.sql`](resources/db/schema.sql) has **15 tables** with foreign-key integrity, `ENUM` constraints for states, composite unique keys, and indexes on the hot query paths.

| Group | Tables |
|---|---|
| Core | `users`, `mutual_funds`, `investments`, `transactions` |
| Fund analytics | `fund_performance_history`, `fund_sector_allocation`, `fund_ratings`, `fund_benchmarks`, `dividend_history` |
| Investor | `user_portfolio`, `user_risk_profiles`, `systematic_investment_plans`, `redeem_requests` |
| Account | `user_authentication`, `notification_preferences` |

Examples of the constraints used: `UNIQUE (fund_id, date)` on performance history so a fund can't have two NAVs on one day, `UNIQUE (fund_id, sector_name)` on sector allocation, and status enums such as `ACTIVE / PAUSED / COMPLETED / CANCELLED` for SIPs.

## Getting started

### Prerequisites

- JDK 17 or newer
- MySQL 8.x
- [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/) (`mysql-connector-j-<version>.jar`)

### 1. Create the database

```bash
mysql -u root -p < resources/db/schema.sql
```

This creates `mutual_fund_db` with sample funds and users. Register a new account from the login screen to sign in.

### 2. Configure the connection

Credentials are read from environment variables, so nothing secret lives in the code:

```bash
export MF_DB_URL="jdbc:mysql://localhost:3306/mutual_fund_db"
export MF_DB_USER="root"
export MF_DB_PASSWORD="your-password"
```

On Windows PowerShell use `$env:MF_DB_PASSWORD="your-password"`.

### 3. Build and run

```bash
# macOS / Linux
javac -d out $(find com -name "*.java")
java -cp "out:lib/mysql-connector-j.jar" com.mutualfund.Main

# Windows
javac -d out (Get-ChildItem -Recurse com -Filter *.java).FullName
java -cp "out;lib\mysql-connector-j.jar" com.mutualfund.Main
```

Or open the folder in IntelliJ IDEA, add the Connector/J jar as a library, and run `com.mutualfund.Main`.

## What I learned

- Normalising a real financial domain and deciding where to denormalise (e.g. `user_portfolio` totals) for read performance
- Keeping money calculations consistent between SQL and Java (cost basis × units vs. current NAV)
- Separating UI, service and data-access layers so the Swing code never writes SQL
- Safe credential handling: salted hashes for users, environment variables for the database

## Roadmap

- [ ] Wire the SIP service into the UI
- [ ] Redemption workflow using `redeem_requests`
- [ ] Charts for fund performance vs. benchmark
- [ ] Maven build and unit tests for the service layer

## Author

**Aviral Pandey** — B.Tech CSE (Cloud Computing), SRM IST
[LinkedIn](https://www.linkedin.com/in/aviral-pandey-b9b846177/) · [GitHub](https://github.com/aviral2429)
