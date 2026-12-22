# Bank Ledger Desktop

A JavaFX desktop application for managing simulated bank accounts and their transaction histories. It combines an object-oriented domain model, file-based persistence and a graphical interface to demonstrate how a small financial ledger can be structured and tested.

**Java 17+ · JavaFX · Gson · Maven · JUnit 5**

## Application preview

The screens below are captured from the running JavaFX application using fictional accounts and transactions.

### Account overview

![Account overview showing the overall balance and three fictional accounts](docs/screenshots/accounts.png)

### Transaction history

![Transaction history showing an account balance, incoming and outgoing ledger entries, and filter controls](docs/screenshots/transactions.png)

## Features

| Feature | Description |
| --- | --- |
| Account management | Create, select and delete local accounts. The overview shows each balance and total across all accounts. |
| Transaction modeling | Record payments and incoming or outgoing transfers with distinct calculation rules. |
| Ledger queries | View transaction history, sort by calculated amount and filter incoming or outgoing entries. |
| Persistence | Save every account as JSON and restore its transaction subtypes when the application restarts. |
| Validation | Reject duplicate accounts, duplicate transactions, invalid amounts and unsafe account filenames. |

## Architecture

JavaFX controllers coordinate user actions with the `PrivateBank` domain service. Transactions encapsulate their own balance calculations, so the bank can process different transaction types through a common interface. Gson converts the polymorphic transaction records into JSON files for local persistence.

```mermaid
flowchart LR
    User[User] <-->|Desktop interface| Views[JavaFX FXML and CSS]
    Views <--> Controllers[Accounts and Account controllers]
    Controllers --> Bank[PrivateBank implements Bank]
    Bank --> Transactions[Transaction model]
    Bank <--> Adapter[Gson TransactionAdapter]
    Adapter <--> Files[(Local JSON files)]
    Transactions --> Payment[Payment]
    Transactions --> Transfer[Incoming and outgoing transfers]
```

### Object-oriented domain model

```mermaid
classDiagram
    class Bank {
        <<interface>>
        +createAccount()
        +addTransaction()
        +getAccountBalance() double
        +getTransactionsSorted() List
    }
    class CalculateBill {
        <<interface>>
        +calculate() double
    }
    class PrivateBank {
        -Map accounts
        +getAllAccounts() List
        +deleteAccount()
    }
    class Transaction {
        <<abstract>>
        #String date
        #double amount
        #String description
        +calculate() double
    }
    class Payment {
        -double incomingInterest
        -double outgoingInterest
        +calculate() double
    }
    class Transfer {
        <<abstract>>
        #String sender
        #String recipient
    }
    class IncomingTransfer {
        +calculate() double
    }
    class OutgoingTransfer {
        +calculate() double
    }
    Bank <|.. PrivateBank
    CalculateBill <|.. Transaction
    PrivateBank o-- "0..*" Transaction : stores
    Transaction <|-- Payment
    Transaction <|-- Transfer
    Transfer <|-- IncomingTransfer
    Transfer <|-- OutgoingTransfer
```

## Engineering decisions

- **Polymorphism.** Each transaction implements `calculate()`. A payment applies the configured rates, an incoming transfer adds its amount and an outgoing transfer subtracts it. Balance calculation is a sum of these effects.
- **Separation of responsibilities.** FXML describes the interface, controllers handle user actions and the bank model manages domain operations and storage.
- **Polymorphic persistence.** The Gson adapter stores a type discriminator alongside each transaction, then reconstructs the corresponding Java class during deserialization.
- **Consistent writes.** Account changes are first written to a temporary file and then moved into place. The in-memory ledger is updated after persistence succeeds. Failed initial transactions do not leave partial accounts.
- **Testing.** The JUnit suite covers transaction calculations, equality, account operations, filtering, sorting, duplicate detection and persistence round trips.

The project uses simplified rates and floating-point values for a local educational simulation with fictional data.

## Run locally

Install a JDK (17 or later) and Maven. Open a terminal in the project directory and run the following.

```bash
git clone https://github.com/yasserait752-png/bank-ledger-desktop.git
cd bank-ledger-desktop
mvn test
mvn javafx:run
```

The application opens a desktop window and creates fictional demo accounts in `data/accounts/` on the first launch. Changes are persisted locally. To start with a separate dataset, set the JVM property `ledger.data` to the desired directory when launching the application. Runtime data and IDE files are excluded from Git.

## Project structure

```text
src/
├── main/
│   ├── java/
│   │   ├── bank/            Account ledger, transaction hierarchy and JSON adapter
│   │   │   └── exceptions/  Domain-specific validation exceptions
│   │   └── ui/
│   │       └── controller/  JavaFX controllers
│   └── resources/ui/        FXML views and stylesheet
└── test/java/bank/          JUnit domain and persistence tests
docs/screenshots/            Running application previews
pom.xml                      Maven dependencies and build configuration
```

## Verification

The project was built and tested locally using Java 25 with JavaFX 22. All **36 JUnit tests passed**, and both JavaFX screens were rendered using the fictional demo dataset.

## Background

Originally developed as an object-oriented programming university project at FH Aachen University of Applied Sciences. This portfolio edition organizes the final desktop application, improves the persistence and input handling, and provides a reproducible demo and technical documentation.
