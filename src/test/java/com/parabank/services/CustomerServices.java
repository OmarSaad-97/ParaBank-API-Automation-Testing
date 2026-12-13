package com.parabank.services;

import com.parabank.base.BaseService;
import com.parabank.models.response.AccountResponse;
import io.restassured.response.Response;

import java.util.List;

public class CustomerServices extends BaseService {

    private int customerID ;
    private String BASE_PATH = "/customers/";

    public Response getCustomerAccounts(int customerID) {

        return getRequest(BASE_PATH + customerID +"/accounts");

    }

}
