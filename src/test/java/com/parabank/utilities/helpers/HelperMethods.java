package com.parabank.utilities.helpers;

import com.parabank.models.response.AccountResponse;
import com.parabank.models.response.TransactionResponse;
import com.parabank.services.AccountsServices;
import com.parabank.services.CustomerServices;
import io.restassured.response.Response;

import java.util.List;

public class HelperMethods {
    private HelperMethods(){}

    public static AccountResponse getAccountByID(int accountId){
        AccountsServices accountsServices = new AccountsServices();
        Response response = accountsServices.getAccountByID(accountId);
        return response.as(AccountResponse.class);
    }

    public static AccountResponse createNewAccount(int customerId, int newAccountType, int accountId) {

        AccountsServices accountsServices = new AccountsServices();
        Response response = accountsServices.createAccount(customerId, newAccountType, accountId);
        return response.as(AccountResponse.class);
    }

    public static String deposit(int accountId, int amount) {
        AccountsServices accountsServices = new AccountsServices();
        Response response = accountsServices.deposit(accountId, amount);
        System.out.println(response.asString());
        return response.asPrettyString();
    }

    public static List<AccountResponse> getCustomerAccounts(int accountId) {
        CustomerServices customerServices = new CustomerServices();
        return customerServices.getCustomerAccounts(accountId)
                .jsonPath().getList(".",AccountResponse.class);

    }

    public static List<TransactionResponse> getTransactionsByAmount(int accountId, int amount) {
        AccountsServices accountsServices = new AccountsServices();
        return accountsServices.getTransactionsByAmount(accountId,amount)
                .jsonPath().getList(".",TransactionResponse.class);
    }

    public static List<TransactionResponse> getTransactionsByDateRange(int accountID, String fromDate, String toDate){
        AccountsServices accountsServices = new AccountsServices();
        Response response = accountsServices.getTransactionsByDateRange(accountID,fromDate,toDate);
        return response.jsonPath().getList(".",TransactionResponse.class);
    }
}
