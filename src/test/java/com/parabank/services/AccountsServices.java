package com.parabank.services;

import com.parabank.base.BaseService;
import io.restassured.response.Response;

public class AccountsServices extends BaseService {
    private static final String GET_BASE_PATH = "accounts/";

    public Response getAccountByID(int accountID){
        return getRequest(GET_BASE_PATH + accountID);
    }

    public Response getAccountTransactions(int accountID){
        return getRequest(GET_BASE_PATH + accountID + "/transactions");
    }

    public Response getTransactionsByAmount(int accountID, int amount){
        return getRequest(GET_BASE_PATH + accountID + "/transactions/amount/"+ amount);
    }

    public Response getTransactionsByMonthType(int accountID, String month, String type){
        return getRequest(GET_BASE_PATH + accountID + "/transactions/month/"+ month + "/type/"+ type );
    }

    public Response getTransactionsByDateRange(int accountID, String fromDate, String toDate){
        return getRequest(GET_BASE_PATH + accountID + "/transactions/fromDate/"+fromDate+"/toDate/"+toDate);
    }

    public Response getTransactionsByDate(int accountID, String onDate){
        return getRequest(GET_BASE_PATH + accountID + "/transactions/onDate"+ onDate);
    }

    //Account type (0 CHECKING,1 SAVINGS,2 LOAN)
    public Response createAccount( int customerId, int newAccountType, int fromAccountId) {
        return postRequest("createAccount", customerId, newAccountType, fromAccountId);
    }

    public Response deposit( int accountId, int amount) {
        return postRequest("deposit", accountId, amount);
    }
}
