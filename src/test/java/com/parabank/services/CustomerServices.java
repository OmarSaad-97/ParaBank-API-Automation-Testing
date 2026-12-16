package com.parabank.services;

import com.parabank.base.BaseService;
import com.parabank.utilities.config.ConfigReader;
import io.restassured.response.Response;

import java.util.Map;


public class CustomerServices extends BaseService {

    private static final String CUSTOMERS_BASE_PATH = ConfigReader.get("customers.base.path");

    public Response getCustomerAccounts(int customerID) {

        return get(CUSTOMERS_BASE_PATH + customerID +"/accounts");

    }


    public Response getCustomerDetails(int customerID) {

        return get(CUSTOMERS_BASE_PATH + customerID);

    }



    public Response updateCustomerInfo(int customerId, String firstName, String lastName,
                                       String street, String city, String state, String zipCode,
                                       String phoneNumber, String ssn, String username, String password) {

        return post(CUSTOMERS_BASE_PATH + "/update/"+ customerId ,Map.of(
                "firstName", firstName,
                "lastName", lastName,
                "street", street,
                "city", city,
                "state", state,
                "zipCode", zipCode,
                "phoneNumber", phoneNumber,
                "ssn", ssn,
                "username", username,
                "password", password));

    }

}
