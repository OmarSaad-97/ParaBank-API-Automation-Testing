package com.parabank.services;

import com.parabank.base.BaseService;
import com.parabank.utilities.config.ConfigReader;
import io.restassured.response.Response;


public class CustomerServices extends BaseService {

    private static final String CUSTOMERS_BASE_PATH = ConfigReader.get("customers.base.path");

    public Response getCustomerAccounts(int customerID) {

        return get(CUSTOMERS_BASE_PATH + customerID +"/accounts");

    }

}
