package com.parabank.base;

import com.parabank.utilities.config.ConfigReader;
import com.parabank.utilities.filters.LoggingFilter;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class BaseService {

    private final String BASE_URI = ConfigReader.get("base.uri");


    static {
        RestAssured.filters(new LoggingFilter(), new AllureRestAssured());
    }

    protected RequestSpecification spec() {
        return given()
                .baseUri(BASE_URI)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON);
    }

    protected Response get(String endpoint) {
        return spec().get(endpoint);
    }

    protected Response post(String endpoint, Map<String, ?> queryParams) {
        return spec().queryParams(queryParams).post(endpoint);
    }

    protected Response post(String endpoint, Map<String, ?> queryParams,Object payload) {
        return spec().queryParams(queryParams).body(payload).post(endpoint);
    }


}
