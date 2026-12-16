# ParaBank API Automation

API test suite for the [ParaBank](https://parabank.parasoft.com/parabank/index.htm) demo banking application, built with REST Assured and JUnit 5.

## Tech stack

- Java 17+ (CI runs on JDK 21)
- Maven 3.8+
- REST Assured: HTTP requests and response assertions
- JUnit 5 (Jupiter): test framework
- Apache POI: reads and writes the Excel test data
- Log4j2: logging
- Allure: HTML test reports

## Project structure

```
ParaBank-API-Automation-Testing/
├── pom.xml
├── README.md
├── .github/workflows/        # GitHub Actions CI workflow
└── src/test/
    ├── java/com/api/
    │   ├── base/             # Base URI and shared request specification
    │   ├── config/           # Reads config.properties
    │   ├── services/         # One class per ParaBank resource: accounts, customers, positions
    │   ├── tests/            # Test classes that read rows from Excel
    │   └── utils/            # Excel reader/writer and helpers
    └── resources/
        ├── schemas/
        ├── config.properties # Environment settings and Excel settings
        ├── testdata/
        │   └── Data.xlsx     # Test inputs and recorded results
        └── log4j2.xml
```

## Prerequisites

- JDK 17 or newer (`java -version`)
- Maven 3.8 or newer (`mvn -version`)
- Microsoft Excel or another spreadsheet app, to edit `Data.xlsx`

## Getting started

1. Clone the repository:
   ```bash
   git clone https://github.com/OmarSaad-97/ParaBank-API-Automation-Testing.git
   cd ParaBank-API-Automation-Testing
   ```
2. Check `src/test/resources/config.properties` (see [Configuration](#configuration)).
3. Close `Data.xlsx` if it is open in Excel. Windows locks open files, and the tests cannot write results while Excel holds the file.
4. Run the tests:
   ```bash
   mvn clean test
   ```

## Configuration

All settings are in `src/test/resources/config.properties`.

| Key                  | Purpose                                                        | Current value                              |
|----------------------|----------------------------------------------------------------|--------------------------------------------|
| `base.uri`           | Base URL of the ParaBank API                                   | `https://parabank.parasoft.com/parabank/services/bank` |
| `accounts.base.path` | Path for account endpoints, appended to `base.uri`             | `/accounts/`                               |
| `customers.base.path`| Path for customer endpoints, appended to `base.uri`            | `/customers/`                              |
| `positions.base.path`| Path for position endpoints, appended to `base.uri`            | `/positions/`                              |
| `account.id`         | Account used by tests that need an existing account            | `12345`                                    |
| `customer.id`        | Customer used by tests that need an existing customer          | `12212`                                    |
| `test.data.name`     | Excel file name in `src/test/resources/testdata/`              | `Data.xlsx`                                |
| `sheet.name`         | Worksheet inside the Excel file                                | `sheet1`                                   |
| `status.column`      | Column (0-based) where each row's result is written            | `3` (column D)                             |
| `starting.row`       | First data row to process (0-based)                            | `1`                                        |
| `ending.row`         | Last data row to process (0-based)                             | `3`                                        |

Example: with the values above, an account request goes to
`https://parabank.parasoft.com/parabank/services/bank/accounts/12345`.

Do not commit real passwords to this file. ParaBank is a public demo, but keep the habit for other projects.

## Test data (Excel)

Test cases are defined in `src/test/resources/testdata/Data.xlsx`, sheet `sheet1`.

- Row 0 is the header row and is skipped.
- Tests process rows from `starting.row` to `ending.row` inclusive, so the default setting runs rows 1 to 3.
- After each run, the result for each row is written to the column set by `status.column`.

Because results are written into the file, `Data.xlsx` will show as modified after every test run. Restore it or exclude it from your commits:

```bash
git checkout -- src/test/resources/testdata/Data.xlsx
```

To add test cases, add rows to the sheet and extend `ending.row` to include them.

## Running tests

| Command                                         | Purpose                                      |
|-------------------------------------------------|----------------------------------------------|
| `mvn clean test`                                | Run the full suite                           |
| `mvn allure:report`                             | Generate the Allure report                   |
| `mvn allure:serve`                              | Generate the report and open it in a browser |

## Reports and logs

- Logs: `logs/` (Log4j2)
- Raw Allure results: `target/allure-results/`
- Generated Allure report: `target/allure-reports/index.html`

Generate the report after `mvn test`, even when tests failed, so you can see which ones broke.

## Continuous integration

The GitHub Actions workflow in `.github/workflows/` runs the `parabank-api-tests` job, which executes the suite and generates the Allure report. The job can also upload the report as a build artifact. Check the workflow file for its trigger events.

## Adding a new API test

1. Add a method for the endpoint to the matching class in `services/` (for example, `AccountService`). Build requests there, not in the test.
2. Add a test class in `tests/` that calls the service method and asserts on the response.
3. Add a row for the test case in `Data.xlsx` and update `ending.row` if needed.
4. Run the new test on its own with `mvn test -Dtest=YourTestClass` before running the full suite.

## Conventions

- Keep endpoint paths and request building inside `services/`.
- Each test should set up its own data and not depend on another test's result or run order.
- Do not commit `target/`, `logs/`, or a modified `Data.xlsx`.

## Troubleshooting

- **Connection refused or timeouts:** Open `base.uri` in a browser. The ParaBank demo is public and can be slow or offline. CI includes a reachability check for this reason.
- **Account or customer not found:** The demo database is shared and reset from time to time, so `account.id` and `customer.id` may no longer exist. Register a new customer on the ParaBank site and update the values.
- **Excel file is locked or results are not written:** Close `Data.xlsx` in Excel and run the tests again.
- **Wrong rows are processed:** `starting.row` and `ending.row` are 0-based. Row 0 is the header.
- **Allure report folder is empty or missing:** Run `mvn allure:report` after `mvn test`. If CI shows the warning "No files were found", the report step did not run after the tests.