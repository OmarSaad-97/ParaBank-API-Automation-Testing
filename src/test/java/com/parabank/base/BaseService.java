package com.parabank.base;

import com.parabank.utilities.filters.LoggingFilter;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

public class BaseService {

    private final String BASE_URI = "https://parabank.parasoft.com/parabank/services/bank/";
    private final RequestSpecification requestSpecification;

//    static {
//        RestAssured.filters(new LoggingFilter());
//    }

    public BaseService() {
        this.requestSpecification = given().baseUri(BASE_URI)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON);
    }

    public Response getRequest(String endpoint) {
        return requestSpecification.get(endpoint);
    }

    public Response postRequest(String endpoint, int customerId, int newAccountType, int fromAccountId) {
        return requestSpecification.queryParam("customerId",customerId)
                .queryParam("newAccountType",newAccountType)
                .queryParam("fromAccountId",fromAccountId).post(endpoint);
    }

    public Response postRequest(String endpoint, int accountId, int amount) {
        return requestSpecification.queryParam("accountId",accountId)
                .queryParam("amount",amount).post(endpoint);
    }



}
