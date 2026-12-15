package com.parabank.tests;

import com.parabank.models.request.Address;
import com.parabank.models.request.PayeeRequest;
import com.parabank.models.response.AccountResponse;
import com.parabank.models.response.BillPayResponse;
import com.parabank.models.response.TransactionResponse;
import com.parabank.services.AccountsServices;
import com.parabank.services.CustomerServices;
import com.parabank.utilities.config.ConfigReader;
import com.parabank.utilities.enums.AccountType;
import com.parabank.utilities.helpers.HelperMethods;
import io.restassured.response.Response;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static com.parabank.utilities.filters.LoggingFilter.log;
import static com.parabank.utilities.helpers.HelperMethods.*;
import static org.junit.jupiter.api.Assertions.*;

@Tag("AccountServices")
public class AccountServicesTests {

    int accountId = ConfigReader.getInt("account.id");
    int customerId = ConfigReader.getInt("customer.id");

    
    @Test
    @DisplayName("Display Account Details using Account ID")
    public void testGetAccountByID()
    {

        AccountsServices accountsServices = new AccountsServices();
        Response response = accountsServices.getAccountByID(accountId);
        AccountResponse account = response.as(AccountResponse.class);

        assertEquals(customerId, account.getCustomerId());
    }

    
    @Test
    @DisplayName("Display the Account's Transactions")
    public void testGetAccountTransactions()
    {

        AccountsServices accountsServices = new AccountsServices();
        Response response = accountsServices.getAccountTransactions(accountId);
        List<TransactionResponse> transactions = response.jsonPath().getList(".", TransactionResponse.class);

        assertFalse(transactions.isEmpty(), "Transactions list is empty");
        assertAll(transactions.stream()
                .map( transaction-> () -> assertEquals(accountId,transaction.getAccountId(),
                        "transaction no."+ transaction.getId() +" dont belong to this account")) );

    }

    
    @Test
    @DisplayName("Create a New Account for the Customer")
    public void testCreateNewAccount()
    {
        AccountsServices accountsServices = new AccountsServices();
        double oldBalance = accountsServices.getAccountByID(accountId).as(AccountResponse.class).getBalance();
        AccountResponse newAccount = accountsServices.createAccount(customerId, AccountType.CHECKING , accountId).as(AccountResponse.class);
        double newBalance = accountsServices.getAccountByID(accountId).as(AccountResponse.class).getBalance();
        double newAccountBalance = newAccount.getBalance();

        assertAll(
                () -> assertEquals(100.0,Math.abs(newBalance-oldBalance),"Source Account balance is incorrect"),
                () -> assertEquals(0,newAccountBalance,"New Account balance is incorrect")
        );

    }

    
    @Test
    @DisplayName("Deposit Money into Account")
    public void testDeposit()
    {

        AccountsServices accountsServices = new AccountsServices();
        double oldBalance = accountsServices.getAccountByID(accountId).as(AccountResponse.class).getBalance();
        Response response = accountsServices.deposit(accountId, 5000);
        double newBalance = accountsServices.getAccountByID(accountId).as(AccountResponse.class).getBalance();

        assertEquals(5000,Math.abs(oldBalance-newBalance),"Account balance is incorrect");

    }

    
    @Test
    @DisplayName("Display Transactions By Amount")
    public void testGetTransactionByAmount()
    {
        double amount = 6060;
        AccountsServices accountsServices = new AccountsServices();
        accountsServices.deposit(accountId, amount);
        accountsServices.deposit(accountId, amount);
        Response response = accountsServices.getTransactionsByAmount(accountId,amount);
        List<TransactionResponse> transactions = response.jsonPath().getList(".",TransactionResponse.class);
        log.info("No. of Transactions with Amount ({}) are {}",amount,transactions.size());

        assertAll(transactions.stream().map(
                transaction -> () -> assertEquals(accountId,transaction.getAccountId(),
                        "Transaction no."+transaction.getId()+"doesn't belong to this account")));
        assertAll(transactions.stream().map(
                transaction -> () -> assertEquals(amount,transaction.getAmount(),
                        "Transaction no."+transaction.getId()+"doesn't belong to this account")));

    }

    
    @Test
    @DisplayName("Display Transactions Within a Date Range")
    public void testGetTransactionsByDateRange()
    {
        LocalDate fromDate = LocalDate.of(2026,1,1);
        LocalDate toDate = LocalDate.of(2026,12,20);
        AccountsServices accountsServices = new AccountsServices();
        Response response = accountsServices.getTransactionsByDateRange(accountId,
                (fromDate.format(DateTimeFormatter.ofPattern("MM-dd-yyyy")))
                ,(toDate.format(DateTimeFormatter.ofPattern("MM-dd-yyyy"))));
        List<TransactionResponse> responseList = response.jsonPath().getList(".",TransactionResponse.class);

        List<String> unixDates = responseList.stream().map(TransactionResponse::getDate).toList();
        List<LocalDate> dates = unixDates.stream().map(HelperMethods::convertDateToLocalDate).toList();

        assertAll(dates.stream().map(date -> () -> assertTrue(date.isAfter(fromDate) && date.isBefore(toDate),
                "Transaction Date is not between " + fromDate + " and " + toDate)));

    }

    
    @Test
    @DisplayName("Display Transactions By Date")
    public void testGetTransactionsByDate()
    {

        //String searchDate = LocalDate.now(ZoneOffset.UTC).format(DateTimeFormatter.ofPattern("MM-dd-yyyy"));
        String searchDate = "12-12-2025";
        //String expectedDate = LocalDate.now(ZoneOffset.UTC).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String expectedDate = "2025-12-12";

        AccountsServices accountsServices = new AccountsServices();
        Response response = accountsServices.getTransactionsByDate(accountId,searchDate);
        List<TransactionResponse> transactions = response.jsonPath().getList(".",TransactionResponse.class);

        assertFalse(transactions.isEmpty(), "No transactions returned");

        assertAll(transactions.stream()
                .map(transaction -> () -> assertEquals(expectedDate,
                        convertDateToLocalDateS(transaction.getDate())
                                ,"Transaction no. "+transaction.getId()+", date is not equal to search date.")));


    }

    
    @Test
    @DisplayName("Transfer Money Between Two Accounts")
    public void testTransfer()
    {
        AccountsServices accountsServices = new AccountsServices();
        CustomerServices customerServices = new CustomerServices();

        Response response = customerServices.getCustomerAccounts(ConfigReader.getInt("customer.id"));
        List<AccountResponse> responseList = response.jsonPath().getList(".", AccountResponse.class);
        int toAccountId = responseList.get(1).getId();
        double toAccountOldBalance = responseList.get(1).getBalance();

        accountsServices.transfer(accountId,toAccountId,3333);

        AccountResponse account = accountsServices.getAccountByID(toAccountId).as(AccountResponse.class);
        double toAccountNewBalance = account.getBalance();

        assertEquals(3333,Math.abs(toAccountNewBalance-toAccountOldBalance),0.01,"Account balance is incorrect");


    }

    
    @Test
    @DisplayName("Withdraw Money from an Account")
    public void testWithdraw()
    {
        AccountsServices accountsServices = new AccountsServices();
        double oldBalance = accountsServices.getAccountByID(accountId).as(AccountResponse.class).getBalance();
        Response response = accountsServices.withdraw(accountId,353.0);
        double newBalance = accountsServices.getAccountByID(accountId).as(AccountResponse.class).getBalance();

        assertEquals(353,Math.abs(oldBalance-newBalance),"\n Balance is not correct \n");
        assertEquals("Successfully withdrew $353.0 from account #"+accountId,
                (response.asPrettyString()),"\n Balance is not correct \n");


    }

    
    @Test
    @DisplayName("Display Transactions By Month and Type")
    public void testGetTransactionsByMonthAndType()
    {
        String date = LocalDate.now(ZoneOffset.UTC).minusMonths(1).format(DateTimeFormatter.ofPattern("MM"));
        String type = "Credit";
        AccountsServices accountsServices = new AccountsServices();
        Response response =accountsServices.getTransactionsByMonthType(accountId,date,type);
        List<TransactionResponse> transactions = response.jsonPath().getList(".",TransactionResponse.class);

        log.info("No. of Transactions with Month ({}) and Type ({}) are {}",date,type,transactions.size());

//        assertAll(transactions.stream().map(
//                transaction -> () -> assertEquals(date,
//                        convertDateToLocalDate(transaction.getDate()).format(DateTimeFormatter.ofPattern("MM")),
//                        "Transaction no."+transaction.getId()+"doesn't belong to this account")));
        assertAll(transactions.stream().map(
                transaction -> () -> assertEquals(type,transaction.getType(),
                        "Transaction no."+transaction.getId()+"doesn't belong to this account")));

    }

    
    @Test
    @DisplayName("Paying a Bill")
    public void testPayBill()
    {
        Address address = new Address.Builder()
                .setCity("cairo").setState("cairo").setStreet("st").setZipCode("12345").build();
        PayeeRequest payee = new PayeeRequest.Builder()
                .setName("QATester").setAccountNumber(accountId).setAddress(address).setPhoneNumber("123456789").build();

        AccountsServices accountsServices = new AccountsServices();
        double oldBalance = accountsServices.getAccountByID(accountId).as(AccountResponse.class).getBalance();
        Response response = accountsServices.payBill(accountId,5555,payee);
        BillPayResponse bill = response.as(BillPayResponse.class);
        double newBalance = accountsServices.getAccountByID(accountId).as(AccountResponse.class).getBalance();

        assertAll(
                () -> assertEquals(5555,bill.getAmount(),0.01,"\n Bill amount doesn'tmatch paid amount \n"),
                () -> assertEquals(5555,Math.abs(oldBalance-newBalance),0.01,"\n Account remaining balance is not correct \n")
        );
    }

}
