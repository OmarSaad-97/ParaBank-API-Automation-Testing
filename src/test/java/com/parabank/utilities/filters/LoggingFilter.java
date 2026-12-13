package com.parabank.utilities.filters;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LoggingFilter implements Filter {

    private static final Logger log = LogManager.getLogger(LoggingFilter.class);

    @Override
    public Response filter(FilterableRequestSpecification requestSpec, FilterableResponseSpecification responseSpec, FilterContext ctx) {

        log.info("Base_URI: {}",requestSpec.getBaseUri());
        log.info("Request Headers: {}",requestSpec.getHeaders());
        log.info("Request Body:"+ requestSpec.getBody());

        Response response = ctx.next(requestSpec,responseSpec);

        log.info("Status Code: {}",response.getStatusCode());
        log.info("Response Headers: {}",response.getHeaders());
        log.info("Response Body:"+ response.getBody().prettyPrint());

        return response;//test for assertions

    }

}
