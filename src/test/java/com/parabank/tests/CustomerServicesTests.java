package com.parabank.tests;

import com.parabank.models.response.AccountResponse;
import com.parabank.services.CustomerServices;
import com.parabank.utilities.config.ConfigReader;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.parabank.utilities.helpers.HelperMethods.getAccountByID;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Tag("CustomerServices")
public class CustomerServicesTests {

    int accountId = ConfigReader.getInt("account.id");
    int customerId = ConfigReader.getInt("customer.id");


    @Test
    @DisplayName("Display All Customers' Accounts")
    public void testGetCustomerAccounts()
    {
        Response response = new CustomerServices().getCustomerAccounts(customerId);
        List<AccountResponse> responseList = response.jsonPath().getList(".", AccountResponse.class);

        assertAll(responseList.stream()
                .map(account -> ()-> assertEquals(customerId,account.getCustomerId() )));
    }


}
