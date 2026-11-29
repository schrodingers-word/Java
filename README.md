# JavaFX Banking System

- **Student Name:** Pako Fain Mojuta
- **Student ID:** cse25-408
- **Student Email:** cse25-408@thuto.bac.ac.bw

An Object-Oriented Banking System built with **Java**, **JavaFX 21**, and an embedded **H2 Relational Database**, structured around the **Entity–Control–Boundary (ECB)** architectural pattern.

## Architecture Overview

- **`bank.domain` (Entity Layer):** Pure domain models encapsulating banking rules, inheritance, polymorphism, and SHA-256 credential hashing (`Customer`, `IndividualCustomer`, `BusinessCustomer`, `Account`, `SavingsAccount`, `InvestmentAccount`, `ChequeAccount`, `InterestBearing`, `Transaction`, `TransactionType`).
- **`bank.controller` (Control Layer):** Use-case coordinators validating input, enforcing account ownership, preventing duplicate monthly interest payouts, and returning immutable result objects (`AppStartup`, `LoginController`, `CustomerController`, `AccountController`, `LoginResult`, `RegistrationResult`, `OperationResult`).
- **`bank.dao` (Persistence Boundary):** JDBC Data Access Objects translating domain objects to and from H2 tables (`DatabaseConnection`, `CustomerDAO`, `AccountDAO`, `TransactionDAO`, `DatabaseSeeder`).
- **`bank.view` (UI Boundary):** JavaFX desktop interface (`MainApp`, `Launcher`).

## Key Business Rules

- **Savings Account:** Earns `0.05%` monthly interest (`0.0005`); withdrawals are strictly prohibited.
- **Investment Account:** Requires a minimum opening deposit of `BWP 500.00`; earns `5.00%` monthly interest (`0.05`); withdrawals permitted up to current balance.
- **Cheque Account:** Linked to employer details (`employerName`, `employerAddress`); earns `0%` interest; withdrawals permitted up to current balance.
- **Monthly Interest Guard:** Interest can only be credited once per calendar month (`YearMonth`) per interest-bearing account.
- **Security & Isolation:** Passwords are hashed with SHA-256; every account operation verifies ownership against the logged-in `customerId` and persists balance and transaction updates atomically.

## Sample Seeded Accounts (Password: `pass123`)

| Username | Customer | Type |
| :--- | :--- | :--- |
| `pmojuta` | Pako Mojuta | Individual |
| `cbafana` | Candice Bafana | Individual |
| `kalahari` | Kalahari Tech (Pty) Ltd | Business |
| `okavango` | Okavango Logistics (Pty) Ltd | Business |

## Running in GitHub Codespaces (GUI)

This repository includes a `.devcontainer` configuration with `desktop-lite` (noVNC) so the JavaFX desktop interface can be viewed directly in a browser:

1. Open the repository in **GitHub Codespaces** and wait for the container to finish building.
2. Open the **Ports** tab in the bottom panel, click the **Open in Browser** (globe) icon next to port **`6080`**, and enter the default desktop password: **`vscode`**.
3. In the Codespaces terminal, launch the application on display `:1`:
   ```bash
   DISPLAY=:1 mvn javafx:run

