package com.parabank.tests;

import com.parabank.models.response.AccountResponse;
import com.parabank.services.CustomerServices;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.parabank.utilities.helpers.HelperMethods.getAccountByID;

public class CustomerServicesTests {

    @Test
    public void testGetCustomerAccounts() {

        int customerID = getAccountByID(14121).getCustomerId();

        CustomerServices customerServices = new CustomerServices();
        Response responsex = customerServices.getCustomerAccounts(customerID);
        List<AccountResponse> response = responsex.jsonPath().getList(".",AccountResponse.class);
        response.forEach(System.out::println);
        //System.out.println(response.get(0).getBalance());
    }


}
