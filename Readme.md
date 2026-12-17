# ParaBank API Automation

API test suite for the [ParaBank](https://parabank.parasoft.com/parabank/index.htm) demo banking application. Built with REST Assured, JUnit 5, and Maven.

## Tech stack

- **Java 21** (set in `pom.xml`; CI runs on JDK 21)
- **Maven**
- **REST Assured**: HTTP requests and response deserialization
- **JUnit 5 (Jupiter)**: test framework, assertions, and parameterized tests
- **JSON Schema Validator**: response structure checks (REST Assured module)
- **Apache POI**: reads the Excel workbook used by data-driven tests
- **Allure**: HTML test reports, with request and response attachments for each HTTP call
- **Log4j2**: console and file logging

## What's covered

The tests call the ParaBank REST API for:

- **Accounts**: lookup, create, deposit, withdraw, transfer, bill payment, loan request
- **Transactions**: by ID, by account, by amount, by date, by date range, by month and type
- **Customers**: details, accounts, update
- **Positions**: buy, sell, list, lookup by ID
- **Schemas**: account, customer, and transaction responses are checked against JSON Schemas
- **Manual tests**: 10 scenarios and 31 manual test cases, with 7 defect reports, in `docs/manual-tests/`


## Project structure

```
ParaBank-API-Automation-Testing/
├── pom.xml
├── Readme.md
├── .github/workflows/parabank-api-tests.yml   # GitHub Actions CI
├── docs/
│   └── manual-tests/        # manual test cases (Excel + Markdown) and defect reports
└── src/test/
    ├── java/com/parabank/
    │   ├── base/          # BaseService: shared REST Assured request spec and filters
    │   ├── services/      # AccountsServices, CustomerServices, PositionServices
    │   ├── models/
    │   │   ├── request/   # Address, PayeeRequest (with builders)
    │   │   └── response/  # AccountResponse, TransactionResponse, LoanResponse, ...
    │   ├── tests/         # APITests (functional tests), SchemaValidationTests
    │   └── utilities/
    │       ├── config/    # ConfigReader: system properties, env vars, config.properties
    │       ├── enums/     # AccountType
    │       ├── filters/   # LoggingFilter: logs each request and response
    │       ├── helpers/   # HelperMethods: date conversion
    │       ├── logging/   # TestLogging: sets the per-test name in the log context (attached with @ExtendWith)
    │       └── testdata/  # ExcelData (test data providers), ExcelUtilities (sheet reader)
    └── resources/
        ├── config.properties
        ├── allure.properties
        ├── log4j2.xml
        ├── schemas/       # JSON Schemas for account, customer, and transaction responses
        └── testdata/Data.xlsx   # Excel workbook for data-driven tests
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

Settings are in `src/test/resources/config.properties`. Any key can be overridden without editing the file. `ConfigReader` checks these sources in order, and uses the first value that is set and not blank:

1. **System property**: `mvn test -Dcustomer.id=12345`
2. **Environment variable**: the key in upper case, with dots replaced by underscores. For example, `base.uri` becomes `BASE_URI`, and `login.password` becomes `LOGIN_PASSWORD`.
3. **`config.properties`**: the default values in the file.

Examples:

```bash
# macOS / Linux
BASE_URI=https://parabank.parasoft.com/parabank/services/bank mvn clean test

# Windows PowerShell
$env:BASE_URI = "https://parabank.parasoft.com/parabank/services/bank"
mvn clean test
```

| Key | Environment variable | Purpose | Default |
|---|---|---|---|
| `base.uri` | `BASE_URI` | Base URL of the ParaBank REST API | `https://parabank.parasoft.com/parabank/services/bank` |
| `accounts.base.path` | `ACCOUNTS_BASE_PATH` | Path for account endpoints, appended to `base.uri` | `/accounts/` |
| `customers.base.path` | `CUSTOMERS_BASE_PATH` | Path for customer endpoints, appended to `base.uri` | `/customers/` |
| `positions.base.path` | `POSITIONS_BASE_PATH` | Path for position endpoints, appended to `base.uri` | `/positions/` |
| `account.id` | `ACCOUNT_ID` | Account used by tests that need an existing account | `12345` |
| `customer.id` | `CUSTOMER_ID` | Customer used by tests that need an existing customer | `12212` |
| `login.username` | `LOGIN_USERNAME` | User for login and authenticated calls | `john` |
| `login.password` | `LOGIN_PASSWORD` | Password for `login.username` | `demo` |
| `test.data.dir` | `TEST_DATA_DIR` | Folder that contains the Excel workbook | `src/test/resources/testdata` |
| `test.data.name` | `TEST_DATA_NAME` | Excel workbook file name | `Data.xlsx` |

The default login is the ParaBank public demo user. Its password is not a secret, but do not put real credentials in this file or in the repository. Pass them through environment variables instead. If you change `login.username`, the tests that check John's name (`testLogin`, `testGetCustomerDetails`) will fail unless the new user has the same data.

## Test data (Excel)

Data-driven tests read their inputs from `src/test/resources/testdata/Data.xlsx`.

Each worksheet has a header row. Tests read cells by column name, so the column order does not matter. A row with every cell blank is skipped.

| Sheet | Columns | Used by |
|---|---|---|
| `Deposits` | `Case`, `AccountId`, `Amount`, `Description` | `APITests#testDeposit`: one test run per row |
| `TransactionDates` | `Case`, `SearchDate`, `ExpectedDate` | `APITests#testGetTransactionsByDate` |

The `Case` column is an ID that appears in the test name, so a failing run shows which row failed (for example `DEP-02: deposit 1500.5 into account 12345`).

### Negative deposit rows (expected failures)

The `Deposits` sheet includes negative test data: a zero amount and a negative amount. These rows are expected to **fail** until the defects are fixed:

- **Negative amount (BUG-01):** ParaBank returns 200 and reports a deposit to account #12346, not the account requested. The balance of account 12345 does not change, so the test's balance assertion fails.
- **Zero amount (BUG-02):** ParaBank returns 200 with a success message. The balance does not change, so the balance assertion passes. The test does not check the response message, so this row passes even though the message is misleading. Add a message assertion if you want this case to fail until the defect is fixed.

See [`docs/manual-tests/bug-reports.md`](docs/manual-tests/bug-reports.md) for the full reports.

To add a case, add a row to the sheet and run the test. No code changes are needed.

Keep the date columns formatted as **Text**. Excel turns a value such as `12-12-2025` into a date when it is typed, and the reader then gets a different string.

## Schema validation

`SchemaValidationTests` checks the structure of responses, not just their values. Each test loads a schema from `src/test/resources/schemas/` and fails if the response does not match:

- `account-response.json`: account fields and types
- `customer-response.json`: customer name fields and address object
- `transactions-response.json`: each transaction in the list

The schemas list only the fields the models use. Extra fields in a response are allowed, so the tests still pass when ParaBank adds a field.

A negative test checks that the validator is active. It passes a schema that requires a field ParaBank does not return, and expects the check to fail.

## Running tests

| Command | Purpose |
|---|---|
| `mvn clean test` | Run the full suite |
| `mvn test -Dtest=APITests#testDeposit` | Run one test method (all its data rows) |
| `mvn test -Dtest=SchemaValidationTests` | Run the schema tests only |
| `mvn test -Dmaven.test.failure.ignore=true allure:report` | Run the suite and generate the report even when tests fail |
| `mvn allure:report` | Generate the Allure report from the last run |
| `mvn allure:serve` | Generate the report and open it in a browser |

The suite is expected to report a failure for the negative deposit row (BUG-01) until that defect is fixed. A failure here means the defect is still present, not that the test is broken.

## Reports and logs

- **Allure results:** `target/allure-results/`
- **Allure report:** `target/allure-reports/index.html`
- **Logs:** `target/logs/automation.log` (rolled daily and by size)

## Manual tests

The manual test cases are in `docs/manual-tests/`:

- [`README.md`](docs/manual-tests/README.md): scenarios and test cases, with the actual result and status of each case. The **Automated** column links each case to its automated test.
- [`ParaBank-Manual-Test-Cases.xlsx`](docs/manual-tests/ParaBank-Manual-Test-Cases.xlsx): the working copy with formatting and the status column.
- [`bug-reports.md`](docs/manual-tests/bug-reports.md): seven defect reports from the failing cases.

## Test data and shared state

The tests run against the public ParaBank demo. Its database is shared, and the tests change it.

- Most tests call `cleanDB()` and log in as the configured login user before they run.
- Some tests change data: deposits, withdrawals, transfers, bill payments, loan requests, and customer updates. The customer update test changes the customer's address and phone number.
- Some tests read existing data, such as positions and transactions for customer `12212`. They can fail if the demo data is missing.

## Continuous integration

The workflow in `.github/workflows/parabank-api-tests.yml` runs on pushes to `main`, on pull requests, and on manual trigger. It:

1. Checks that ParaBank is reachable.
2. Resets the demo database (`db.htm?action=INIT`).
3. Checks that the `john` login works.
4. Runs `mvn -B clean test`, with `BASE_URI`, `LOGIN_USERNAME`, and `LOGIN_PASSWORD` set as environment variables.
5. Generates the Allure report. The report is published even when tests fail, because those steps use `if: always()`.
6. Uploads the Allure results and the logs as build artifacts.

## Adding a new API test

1. Add a method for the endpoint to the matching class in `services/`. Build requests there, not in the test.
2. Add a test method to `tests/APITests.java`, or create a new class in `tests/`.
3. For a schema check, add a JSON file to `src/test/resources/schemas/` and call `matchesJsonSchemaInClasspath("schemas/<file>.json")`.
4. For a data-driven test, add a sheet to `Data.xlsx`, add a provider method to `ExcelData` that returns `Stream<Arguments>`, and reference it with `@MethodSource`.
5. Run the new test on its own before running the full suite:
   ```bash
   mvn test -Dtest=APITests#yourTestMethod
   ```

## Conventions

- Keep endpoint paths and request building inside `services/`.
- Read paths, IDs, credentials, and data files from `config.properties` (or their environment variables), not from test code.
- Use JUnit 5 assertions, and give each assertion a message that says what failed.

## Known limitations

- **Excel data is currently read from one workbook.** Only the deposit and transaction-date tests use it. JSON and CSV sources are not implemented yet.
- **Open defects.** ParaBank accepts a negative deposit and applies it to another account (BUG-01, which fails the data-driven deposit test). It also accepts zero amounts and allows withdrawals, transfers, and bill payments above the balance (BUG-02 to BUG-06). Those overdraft and zero-amount cases are covered by manual tests only, so no automated test fails for them. See [`bug-reports.md`](docs/manual-tests/bug-reports.md) for all seven reports.

## Troubleshooting

- **Connection refused or timeouts:** Open `base.uri` in a browser. The ParaBank demo is public and can be slow or offline.
- **500 errors or "failed to deserialize" messages:** Check the response body in the console or `target/logs/automation.log`. The demo may be down, or the data may be missing.
- **Account or customer not found:** The demo database is shared and reset from time to time. Register a new customer on the ParaBank site and update `account.id` and `customer.id`.
- **`Missing config key` error:** The key is not in `config.properties`, and neither the system property nor the environment variable is set. The message lists the three places it checked.
- **`Sheet 'X' not found` error:** The sheet name in `ExcelData` does not match the tab name in `Data.xlsx`. Names are case-sensitive.
- **Allure report folder is empty or missing:** Run `mvn allure:report` after `mvn test`.