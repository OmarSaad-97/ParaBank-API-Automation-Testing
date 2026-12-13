package com.parabank.tests;

import com.google.j2objc.annotations.Property;
import com.parabank.models.response.AccountResponse;
import com.parabank.models.response.TransactionResponse;
import com.parabank.services.AccountsServices;
import io.restassured.response.Response;
import org.apache.velocity.runtime.directive.Foreach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.parabank.utilities.helpers.HelperMethods.deposit;
import static com.parabank.utilities.helpers.HelperMethods.getAccountByID;

public class AccountServicesTests {

    @Test
    public void testGetAccountByID()
    {
        int accountId = 14121;
        AccountsServices accountsServices = new AccountsServices();
        Response response = accountsServices.getAccountByID(accountId);
        AccountResponse responsePOJO = response.as(AccountResponse.class);
        int id = responsePOJO.getCustomerId();
        System.out.println("Account ID: "+ accountId);
        System.out.println("Customer ID: "+ id);
    }

    @Test
    public void testGetAccountTransactions()
    {
        int accountId = 14121;
        AccountsServices accountsServices = new AccountsServices();
        Response response = accountsServices.getAccountTransactions(accountId);
        //AccountTransactionsResponse responsePOJO = response.as(AccountTransactionsResponse.class);

        System.out.println(response.asPrettyString());
    }

    @Test
    public void testCreateAccount()
    {
        int accountId = 14121;
        int customerId = 12656;
        int newAccountType = 2;
        AccountsServices accountsServices = new AccountsServices();
        Response response = accountsServices.createAccount(customerId, newAccountType, accountId);
        System.out.println(response.asPrettyString());
    }

    @Test
    public void testDeposit()
    {
        int accountId = 14121;
//        AccountsServices accountsServices = new AccountsServices();
//        Response response = accountsServices.deposit(accountId, 1000);
          deposit(accountId,100);
    }

    @Test
    public void testGetTransactionByAmount()
    {
        int accountId = 14121;
        AccountsServices accountsServices = new AccountsServices();
        Response response = accountsServices.getTransactionsByAmount(accountId,10000);
        System.out.println(response.asPrettyString());
    }


//    @Test
//    public void testGetTransactionsByMonthType(){
//        int accountId = 14121;
//        String month = "January";
//        String type = "DEBIT";
//        AccountsServices accountsServices = new AccountsServices();
//        Response response = accountsServices.getTransactionsByMonthType(accountId,month,type);
//        List<TransactionResponse> responseList = response.jsonPath().getList(".", TransactionResponse.class);
//        responseList.forEach(System.out::println);
//    }

    @Test
    public void testGetTransactionsByDateRange()
    {
        int accountId = 14121;
        AccountsServices accountsServices = new AccountsServices();
        Response response = accountsServices.getTransactionsByDateRange(accountId,"01-01-2026","12-20-2026");
        List<TransactionResponse> responseList = response.jsonPath().getList(".",TransactionResponse.class);
        responseList.forEach(System.out::println);

    }









}
