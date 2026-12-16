# ParaBank API Automation

API test suite for the [ParaBank](https://parabank.parasoft.com/parabank/index.htm) demo banking application. Built with REST Assured, JUnit 5, and Maven.

## Tech stack

- **Java 21** (set in `pom.xml`; CI runs on JDK 21)
- **Maven**
- **REST Assured**: HTTP requests and response deserialization
- **JUnit 5 (Jupiter)**: test framework and assertions
- **Allure**: HTML test reports, with request and response attachments for each HTTP call
- **Log4j2**: console and file logging
- **Apache POI**: Excel reader and writer (utilities only; no test uses it yet)

## What's covered

The tests call the ParaBank REST API for:

- **Accounts**: lookup, create, deposit, withdraw, transfer, bill payment, loan request
- **Transactions**: by ID, by account, by amount, by date, by date range, by month and type
- **Customers**: details, accounts, update
- **Positions**: buy, sell, list, lookup by ID

One position test (lookup by ID within a date range) is disabled. See [Known limitations](#known-limitations).

## Project structure

```
ParaBank-API-Automation-Testing/
├── pom.xml
├── README.md
├── .github/workflows/parabank-api-tests.yml   # GitHub Actions CI
└── src/test/
    ├── java/com/parabank/
    │   ├── base/          # BaseService: shared REST Assured request spec and filters
    │   ├── services/      # AccountsServices, CustomerServices, PositionServices
    │   ├── models/
    │   │   ├── request/   # Address, PayeeRequest (with builders)
    │   │   └── response/  # AccountResponse, TransactionResponse, LoanResponse, ...
    │   ├── tests/         # APITests: test methods
    │   └── utilities/
    │       ├── config/    # ConfigReader: reads config.properties
    │       ├── enums/     # AccountType
    │       ├── filters/   # LoggingFilter: logs each request and response
    │       ├── helpers/   # HelperMethods: date conversion
    │       ├── logging/   # TestLogging: per-test log markers (not registered yet)
    │       └── testdata/  # ExcelData, ExcelUtilities (not used by tests yet)
    └── resources/
        ├── config.properties
        ├── allure.properties
        ├── log4j2.xml
        └── testdata/Data.xlsx   # placeholder, see Known limitations
```

## Prerequisites

- JDK 21 (`java -version`)
- Maven 3.8 or newer (`mvn -version`)

## Getting started

1. Clone the repository:
   ```bash
   git clone https://github.com/OmarSaad-97/ParaBank-API-Automation-Testing.git
   cd ParaBank-API-Automation-Testing
   ```
2. Check `src/test/resources/config.properties` (see [Configuration](#configuration)).
3. Run the tests:
   ```bash
   mvn clean test
   ```

## Configuration

Settings are in `src/test/resources/config.properties`.

| Key | Purpose | Current value |
|---|---|---|
| `base.uri` | Base URL of the ParaBank REST API | `https://parabank.parasoft.com/parabank/services/bank` |
| `accounts.base.path` | Path for account endpoints, appended to `base.uri` | `/accounts/` |
| `customers.base.path` | Path for customer endpoints, appended to `base.uri` | `/customers/` |
| `positions.base.path` | Path for position endpoints, appended to `base.uri` | `/positions/` |
| `account.id` | Account used by tests that need an existing account | `12345` |
| `customer.id` | Customer used by tests that need an existing customer | `12212` |
| `test.data.name` | Excel file name (used by `ExcelData` only) | `Data.xlsx` |
| `sheet.name` | Worksheet name (used by `ExcelData` only) | `sheet1` |
| `status.column` | Column for results (used by `ExcelData` only) | `3` |
| `starting.row` | First row to process (used by `ExcelData` only) | `1` |
| `ending.row` | Last row to process (used by `ExcelData` only) | `3` |

Any key can be overridden from the command line, because `ConfigReader` checks system properties first:

```bash
mvn test -Dcustomer.id=12345
```

The tests log in as `john` / `demo`, which is the ParaBank public demo user. These are not secrets, but do not use real credentials in this file.

## Running tests

| Command | Purpose |
|---|---|
| `mvn clean test` | Run the full suite |
| `mvn test -Dtest=APITests#testDeposit` | Run one test method |
| `mvn test -Dmaven.test.failure.ignore=true allure:report` | Run the suite and generate the report even when tests fail |
| `mvn allure:report` | Generate the Allure report from the last run |
| `mvn allure:serve` | Generate the report and open it in a browser |

## Reports and logs

- **Allure results:** `target/allure-results/`
- **Allure report:** `target/allure-reports/index.html`
- **Logs:** `target/logs/automation.log` (rolled daily and by size)

## Test data and shared state

The tests run against the public ParaBank demo. Its database is shared, and the tests change it.

- Most tests call `cleanDB()` and log in as `john` before they run.
- Some tests change data: deposits, withdrawals, transfers, bill payments, loan requests, and customer updates. The customer update test changes the customer's address and phone number.
- Some tests read existing data, such as positions and transactions for customer `12212`. They can fail if the demo data is missing.

## Continuous integration

The workflow in `.github/workflows/parabank-api-tests.yml` runs on pushes to `main`, on pull requests, and on manual trigger. It:

1. Checks that ParaBank is reachable.
2. Resets the demo database (`db.htm?action=INIT`).
3. Checks that the `john` login works.
4. Runs `mvn -B clean test`.
5. Generates the Allure report.
6. Uploads the Allure results and the logs as build artifacts.

## Adding a new API test

1. Add a method for the endpoint to the matching class in `services/`. Build requests there, not in the test.
2. Add a test method to `tests/APITests.java`, or create a new class in `tests/`.
3. Run the new test on its own before running the full suite:
   ```bash
   mvn test -Dtest=APITests#yourTestMethod
   ```

## Conventions

- Keep endpoint paths and request building inside `services/`.
- Read paths and IDs from `config.properties`, not from test code.
- Use JUnit 5 assertions, and give each assertion a message that says what failed.

## Known limitations

- **Excel-driven tests are not implemented.** `ExcelData` and `ExcelUtilities` can read and write a sheet, but no test uses them. `Data.xlsx` is a placeholder and is empty. `ExcelData` also uses a hardcoded local path.
- **One test is disabled.** `testGetPositionByIdAndDateRange` is marked as bugged and is `@Disabled`.

## Troubleshooting

- **Connection refused or timeouts:** Open `base.uri` in a browser. The ParaBank demo is public and can be slow or offline.
- **500 errors or "failed to deserialize" messages:** Check the response body in the console or `target/logs/automation.log`. The demo may be down, or the data may be missing.
- **Account or customer not found:** The demo database is shared and reset from time to time. Register a new customer on the ParaBank site and update `account.id` and `customer.id`.
- **Allure report folder is empty or missing:** Run `mvn allure:report` after `mvn test`.