# API Automation Framework

A starter framework for API test automation using REST Assured, JUnit 5, and Maven (Java 17+).

## Tech stack

- Java 17+
- REST Assured (HTTP client and assertions)
- JUnit 5 (Jupiter)
- Maven
- Log4j2 (logging)
- Allure (reporting)
- JSON schema validation for contract tests, if the library is added

## Project structure

```
api-framework/
├── pom.xml
├── README.md
├── .gitignore
└── src/
    └── test/
        ├── java/com/api/
        │   ├── base/         # BaseService: shared RequestSpecification, filters, base URI
        │   ├── config/       # ConfigManager: loads environment-specific properties
        │   ├── models/
        │   │   ├── request/  # Request payload classes (LoginRequest, SignupRequest, UpdateProfileRequest)
        │   │   └── response/ # Response classes (LoginResponse, UserProfileResponse)
        │   ├── services/     # One class per API resource (AuthService, UserService)
        │   ├── tests/        # Test classes, grouped by feature
        │   └── utils/        # Helpers, following Java package naming conventions
        │       ├── filters/  # LoggingFilter
        │       ├── logging/  # TestLoggingExtension
        │       └── data/     # JsonDataReader: reads test data and JSON schemas
        └── resources/
            ├── config/
            │   ├── qa.properties
            │   ├── dev.properties
            │   └── prod.properties
            ├── testdata/     # Request payloads and test data (JSON/CSV)
            ├── schemas/      # JSON schemas for contract validation
            ├── log4j2.xml
            └── allure.properties   # optional, Allure settings
```

## Prerequisites

- JDK 17 or newer (`java -version`)
- Maven 3.8+ (`mvn -version`)

## Getting started

1. Clone the repository:
   ```bash
   git clone https://github.com/YOUR_USERNAME/api-framework.git
   cd parabank-framework
   ```
2. Open the properties file for the environment you want, such as `src/test/resources/config/qa.properties`, and set the base URI and any credentials it needs.
3. Run the tests:
   ```bash
   mvn clean test
   ```

## Configuration

Settings are split by environment in `src/test/resources/config/`. Each file has the same keys, so the same tests can run against any environment.

| Key             | Description                                                 | Example                      |
|-----------------|-------------------------------------------------------------|------------------------------|
| `base.uri`      | Base URI of the API under test                              | `https://api.qa.example.com` |
| `base.path`     | Path prefix added to every request, if any                  | `/v1`                        |
| `auth.username` | Username used to obtain a token (leave blank if not used)   | `qa_user`                    |
| `auth.password` | Password for that user. Do not commit real values           | (set outside the repo)       |
| `timeout.ms`    | Maximum time in milliseconds to wait for a response         | `5000`   <br/>                    |
| `test.data.name`   | File name of the Excel data file in `src/test/resources/testdata/` | `Data.xlsx`              |
| `sheet.name`       | Worksheet to read inside the Excel file                            | `sheet1`                 |
| `status.column`    | Column index (0-based) where test results are written              | `3`                      |
| `starting.row`     | First row (0-based) of data to read                                | `1`                      |
| `ending.row`       | Last row (0-based) of data to read                                 | `3`                      |

Secrets such as passwords or tokens should not be stored in these files. Use environment variables or a local file that is listed in `.gitignore`.

## Running tests

| Command                                  | Purpose                                  |
|------------------------------------------|------------------------------------------|
| `mvn test`                               | Run all tests                            |
| `mvn test -Denv=qa`                      | Run all tests against the QA environment |
| `mvn test -Dtest=LoginTest`              | Run one test class                       |

## Adding a new API test

1. Create a request model in `models/request/` if the endpoint sends a body, and a response model in `models/response/` if you need to deserialize the response.
2. Add a method for the endpoint to the matching service in `services/`, such as `AuthService` or `UserService`, built on `BaseService`.
3. Write the test in `tests/`, and call the service rather than building requests inside the test.
4. If you validate the response shape, add a JSON schema to `schemas/` and reference it from the test.

## Conventions

- One service class per API resource.
- Keep request building and endpoint paths inside services, not in tests.
- Tests must be independent of each other; do not rely on execution order.
- Do not commit credentials, `target/`, or generated reports.

## Reports and logs

- Logs: `logs/` (Log4j2)
- Allure results: `target/allure-results/`, view with `allure serve target/allure-results`

## Troubleshooting

- **Config file not found**: check that the properties file for the selected environment is in `src/test/resources/config/`.
- **Connection refused or timeouts**: confirm `base.uri` is reachable from your machine and that the environment is running.
- **401 or 403 responses**: check the credentials for that environment.
- **Serialization errors**: make sure the field names in the request and response models match the JSON keys.