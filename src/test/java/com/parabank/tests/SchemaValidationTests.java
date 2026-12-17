package com.parabank.tests;

import com.parabank.services.AccountsServices;
import com.parabank.services.CustomerServices;
import com.parabank.utilities.config.ConfigReader;
import com.parabank.utilities.logging.TestLogging;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchema;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.*;


/**
 * Checks that ParaBank responses have the structure the models expect.
 * Schemas live in src/test/resources/schemas/ and are loaded from the classpath.
 */
@Tag("Schema")
@ExtendWith(TestLogging.class)
public class SchemaValidationTests {

    private static final int ACCOUNT_ID = ConfigReader.getInt("account.id");
    private static final int CUSTOMER_ID = ConfigReader.getInt("customer.id");

    @BeforeEach
    public void setup() {
        new AccountsServices().cleanDB();
        new AccountsServices().login(ConfigReader.get("login.username"), ConfigReader.get("login.password"));
    }

    @Test
    @DisplayName("Account details match the account schema")
    public void testAccountResponseMatchesSchema() {
        Response response = new AccountsServices().getAccountByID(ACCOUNT_ID);

        assertAll(
                () -> assertEquals(200, response.getStatusCode()),
                () ->  assertThat(response.getBody().asString(),
                        matchesJsonSchemaInClasspath("schemas/account-response.json"))
        );

    }

    @Test
    @DisplayName("Customer details match the customer schema")
    public void testCustomerResponseMatchesSchema() {
        Response response = new CustomerServices().getCustomerDetails(CUSTOMER_ID);

        assertAll(
                () -> assertEquals(200, response.getStatusCode()),
                () ->  assertThat(response.getBody().asString(),
                        matchesJsonSchemaInClasspath("schemas/customer-response.json"))
        );

    }

    @Test
    @DisplayName("Account transactions match the transactions schema")
    public void testTransactionsResponseMatchesSchema() {
        Response response = new AccountsServices().getAccountTransactions(ACCOUNT_ID);

        assertAll(
                () -> assertEquals(200, response.getStatusCode()),
                () ->  assertThat(response.getBody().asString(),
                        matchesJsonSchemaInClasspath("schemas/transactions-response.json"))
        );
    }

    @Test
    @DisplayName("Schema validation fails when a required field is missing (negative check)")
    public void testSchemaValidationDetectsMismatch() {
        Response response = new AccountsServices().getAccountByID(ACCOUNT_ID);

        // ParaBank accounts have no "accountNumber" field, so this schema must not match.
        String wrongSchema = "{\"type\":\"object\",\"required\":[\"accountNumber\"]}";

        assertThrows(AssertionError.class,
                () -> response.then().body(matchesJsonSchema(wrongSchema)),
                "A response without the required field should fail schema validation");
    }
}
