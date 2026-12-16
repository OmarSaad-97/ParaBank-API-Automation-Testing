package com.parabank.services;

import com.parabank.base.BaseService;
import com.parabank.utilities.config.ConfigReader;
import io.restassured.response.Response;

import java.math.BigDecimal;
import java.util.Map;

public class PositionServices extends BaseService {

    private static final String CUSTOMERS_BASE_PATH = ConfigReader.get("customers.base.path");
    private static final String POSITIONS_BASE_PATH = ConfigReader.get("positions.base.path");


    public Response buyPosition(int customerId, int accountId, String name, String symbol, int shares, BigDecimal pricePerShare) {

        return post(CUSTOMERS_BASE_PATH+ customerId +"/buyPosition" , Map.of(
                "accountId", accountId,
                "name", name,
                "symbol", symbol,
                "shares", shares,
                "pricePerShare", pricePerShare));

    }

    public Response getCustomerPositions(int customerID) {

        return get(CUSTOMERS_BASE_PATH + customerID + "/positions");

    }

    public Response sellPosition(int customerId, int accountId,int positionId, int shares, BigDecimal pricePerShare) {

        return post(CUSTOMERS_BASE_PATH+ customerId +"/sellPosition" , Map.of(
                "accountId", accountId,
                "positionId", positionId,
                "shares", shares,
                "pricePerShare", pricePerShare));

    }

    public Response getPositionByID(int positionId) {
        return get(POSITIONS_BASE_PATH + positionId );
    }

    public Response getPositionByIDandDate(int positionId, String startDate, String endDate) {
        return get(POSITIONS_BASE_PATH + positionId +"/"+startDate +"/"+endDate );
    }

}
