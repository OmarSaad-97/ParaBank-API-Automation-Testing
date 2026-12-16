package com.parabank.services;

import com.parabank.base.BaseService;
import com.parabank.utilities.config.ConfigReader;
import com.parabank.utilities.enums.AccountType;
import io.restassured.response.Response;

import java.time.LocalDate;
import java.util.Map;

public class AccountsServices extends BaseService {
    private static final String ACCOUNTS_BASE_PATH = ConfigReader.get("accounts.base.path");

    public void initializeDB(){
        get("/initializeDB");
    }

    public void cleanDB(){
        get("/cleanDB");
    }

    public Response login(String username, String password){
        return get("/login/"+username+"/"+password);
    }

    public Response getAccountByID(int accountID){
        return get(ACCOUNTS_BASE_PATH + accountID);
    }

    public Response getAccountTransactions(int accountID){
        return get(ACCOUNTS_BASE_PATH + accountID + "/transactions");
    }

    public Response getTransactionByID(int transactionID){
        return get("/transactions/" + transactionID);
    }

    public Response getTransactionsByAmount(int accountID, double amount){
        return get(ACCOUNTS_BASE_PATH + accountID + "/transactions/amount/"+ amount);
    }

    public Response getTransactionsByMonthType(int accountID, String month, String type){
        return get(ACCOUNTS_BASE_PATH + accountID + "/transactions/month/"+ month + "/type/"+ type );
    }

    public Response getTransactionsByDateRange(int accountID, String fromDate, String toDate){
        return get(ACCOUNTS_BASE_PATH + accountID + "/transactions/fromDate/"+fromDate+"/toDate/"+toDate);
    }

    public Response getTransactionsByDate(int accountID, String onDate){
        return get(ACCOUNTS_BASE_PATH + accountID + "/transactions/onDate/"+ onDate);
    }

    public Response createAccount(int customerId, AccountType type, int fromAccountId) {
        return post("/createAccount"
                ,Map.of("customerId",customerId,"newAccountType",type.code(),"fromAccountId" , fromAccountId));
    }

    public Response deposit( int accountId, double amount) {
        return post("/deposit", Map.of("accountId",accountId,"amount",amount));
    }

    public Response transfer(int fromAccountId, int toAccountId,double amount) {
        return post("/transfer"
                ,Map.of("fromAccountId",fromAccountId,"toAccountId", toAccountId,"amount", amount));
    }

    public Response withdraw(int accountId,double amount) {
        return post("/withdraw", Map.of("accountId",accountId,"amount",amount));
    }

    public Response payBill(int accountId,double amount,Object payload) {
        return post("/billpay", Map.of("accountId",accountId,"amount",amount),payload);
    }

    public Response requestLoan(int customerId  ,double amount, double downPayment ,Long fromAccountId) {
        return post("/requestLoan",
                Map.of("customerId",customerId,"amount",amount,"downPayment",downPayment,"fromAccountId",fromAccountId));
    }

}
