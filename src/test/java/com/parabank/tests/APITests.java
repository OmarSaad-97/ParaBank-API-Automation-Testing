package com.parabank.tests;

import com.parabank.models.request.Address;
import com.parabank.models.request.PayeeRequest;
import com.parabank.models.response.*;
import com.parabank.services.AccountsServices;
import com.parabank.services.CustomerServices;
import com.parabank.services.PositionServices;
import com.parabank.utilities.config.ConfigReader;
import com.parabank.utilities.enums.AccountType;
import com.parabank.utilities.helpers.HelperMethods;
import com.parabank.utilities.logging.TestLogging;
import io.restassured.response.Response;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static com.parabank.utilities.filters.LoggingFilter.log;
import static com.parabank.utilities.helpers.HelperMethods.convertDateToLocalDateS;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(TestLogging.class)
public class APITests {

    int accountId = ConfigReader.getInt("account.id");
    int customerId = ConfigReader.getInt("customer.id");
    static final String LOGIN_USERNAME = ConfigReader.get("login.username");
    static final String LOGIN_PASSWORD = ConfigReader.get("login.password");

    @BeforeEach
    public void setup() {

        AccountsServices accountsServices = new AccountsServices();
        accountsServices.cleanDB();
        accountsServices.login(LOGIN_USERNAME, LOGIN_PASSWORD);
        
    }

    @Test
    @DisplayName("Login with default account")
    public void testLogin()
    {

        AccountsServices accountsServices = new AccountsServices();
        Response response = accountsServices.login(LOGIN_USERNAME, LOGIN_PASSWORD);
        CustomerDetailsResponse account = response.as(CustomerDetailsResponse.class);

        assertEquals(200,response.getStatusCode());
        assertEquals("John", account.getFirstName());
        assertEquals(12212, account.getId());

    }


    @Test
    @Tag("Accounts")
    @DisplayName("Display Account Details using Account ID")
    public void testGetAccountByID()
    {
        AccountsServices accountsServices = new AccountsServices();

        Response response = accountsServices.getAccountByID(accountId);
        AccountResponse account = response.as(AccountResponse.class);

        assertEquals(200,response.getStatusCode());
        assertEquals(customerId, account.getCustomerId());
    }


    @Test
    @Tag("Accounts")
    @Tag("Transactions")
    @DisplayName("Display the Account's Transactions")
    public void testGetAccountTransactions()
    {

        AccountsServices accountsServices = new AccountsServices();
        
        
        Response response = accountsServices.getAccountTransactions(accountId);
        List<TransactionResponse> transactions = response.jsonPath().getList(".", TransactionResponse.class);

        assertEquals(200,response.getStatusCode());
        assertFalse(transactions.isEmpty(), "Transactions list is empty");
        assertAll(transactions.stream()
                .map( transaction-> () -> assertEquals(accountId,transaction.getAccountId(),
                        "transaction no."+ transaction.getId() +" dont belong to this account")) );

    }

    @Test
    @Tag("Transactions")
    @DisplayName("Display Transaction By ID")
    public void testGetTransactionByID()
    {

        AccountsServices accountsServices = new AccountsServices();
        
        

        Response response = accountsServices.getAccountTransactions(accountId);
        TransactionResponse transaction = response.jsonPath().getList(".",TransactionResponse.class).getFirst();
        int ID =transaction.getId();
        double amount = transaction.getAmount();
        TransactionResponse newResponse = accountsServices.getTransactionByID(ID).as(TransactionResponse.class);

        assertEquals(200,response.getStatusCode());
        assertEquals(amount,newResponse.getAmount());

    }

    @Test
    @Tag("Accounts")
    @DisplayName("Create a New Account for the Customer")
    public void testCreateNewAccount()
    {
        AccountsServices accountsServices = new AccountsServices();
        
        

        Response response = accountsServices.createAccount(customerId, AccountType.CHECKING , accountId);
        AccountResponse newAccount = response.as(AccountResponse.class);

        assertEquals(200,response.getStatusCode());
        assertEquals(12212,newAccount.getCustomerId(),"New Account is incorrect");


    }


    @ParameterizedTest(name = "{0}: deposit {2} into account {1}")
    @MethodSource("com.parabank.utilities.testdata.ExcelData#depositCases")
    @Tag("Accounts")
    @Tag("DataDriven")
    @DisplayName("Deposit Money into Account (data from Excel)")
    public void testDeposit(String caseId, int targetAccountId, double amount, String description)
    {
        AccountsServices accountsServices = new AccountsServices();

        double oldBalance = accountsServices.getAccountByID(targetAccountId).as(AccountResponse.class).getBalance();
        Response response = accountsServices.deposit(targetAccountId, amount);
        double newBalance = accountsServices.getAccountByID(targetAccountId).as(AccountResponse.class).getBalance();

        assertEquals(200, response.getStatusCode(), caseId + ": unexpected status code");
        assertEquals(amount, newBalance - oldBalance, 0.01,
                caseId + " (" + description + "): balance did not change by the deposit amount");
    }


    @Test
    @Tag("Transactions")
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

        assertEquals(200,response.getStatusCode());
        assertAll(transactions.stream().map(
                transaction -> () -> assertEquals(accountId,transaction.getAccountId(),
                        "Transaction no."+transaction.getId()+"doesn't belong to this account")));
        assertAll(transactions.stream().map(
                transaction -> () -> assertEquals(amount,transaction.getAmount(),
                        "Transaction no."+transaction.getId()+"doesn't belong to this account")));

    }


    @Test
    @Tag("Transactions")
    @DisplayName("Display Transactions Within a Date Range")
    public void testGetTransactionsByDateRange()
    {
        // Window is relative to today, using UTC to match how transaction dates are converted
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        LocalDate fromDate = today.minusYears(2);
        LocalDate toDate = today.plusDays(1);   // +1 day covers any timezone difference on the server
        DateTimeFormatter apiFormat = DateTimeFormatter.ofPattern("MM-dd-yyyy");

        AccountsServices accountsServices = new AccountsServices();
        Response response = accountsServices.getTransactionsByDateRange(accountId, fromDate.format(apiFormat), toDate.format(apiFormat));
        List<TransactionResponse> responseList = response.jsonPath().getList(".", TransactionResponse.class);

        List<LocalDate> dates = responseList.stream()
                .map(transaction -> HelperMethods.convertDateToLocalDate(transaction.getDate()))
                .toList();

        assertEquals(200, response.getStatusCode());
        assertFalse(responseList.isEmpty(),
                "No transactions returned between " + fromDate + " and " + toDate);
        assertAll(dates.stream().map(date -> () -> assertTrue(
                !date.isBefore(fromDate) && !date.isAfter(toDate),
                "Transaction date " + date + " is not between " + fromDate + " and " + toDate)));

    }

    /**
     * Verifies that the transactions-by-date endpoint returns only transactions
     * posted on the requested calendar date.
     * <p>
     * Request format: the search date is sent as {@code MM-dd-yyyy}.
     * Response format: each transaction date is a Unix epoch timestamp in milliseconds,
     * converted to a UTC date ({@code yyyy-MM-dd}) before comparison.
     * <p>
     * Test data: {@code SearchDate} and {@code ExpectedDate} columns of the
     * {@code TransactionDates} sheet in {@code Data.xlsx}.
     */
    @ParameterizedTest(name = "{0}: transactions on {1}")
    @MethodSource("com.parabank.utilities.testdata.ExcelData#transactionDateCases")
    @Tag("Transactions")
    @Tag("DataDriven")
    @DisplayName("Display Transactions By Date (data from Excel)")
    public void testGetTransactionsByDate(String caseId, String searchDate, String expectedDate)
    {
        AccountsServices accountsServices = new AccountsServices();

        Response response = accountsServices.getTransactionsByDate(accountId, searchDate);
        List<TransactionResponse> transactions = response.jsonPath().getList(".", TransactionResponse.class);

        assertEquals(200, response.getStatusCode());
        assertFalse(transactions.isEmpty(), caseId + ": no transactions returned");
        assertAll(transactions.stream()
                .map(transaction -> () -> assertEquals(expectedDate,
                        convertDateToLocalDateS(transaction.getDate()),
                        "Transaction no. " + transaction.getId() + ", date is not equal to search date.")));
    }


    @Test
    @Tag("Accounts")
    @DisplayName("Transfer Money Between Two Accounts")
    public void testTransfer()
    {
        AccountsServices accountsServices = new AccountsServices();
        CustomerServices customerServices = new CustomerServices();
        
        

        Response response = customerServices.getCustomerAccounts(ConfigReader.getInt("customer.id"));
        List<AccountResponse> responseList = response.jsonPath().getList(".", AccountResponse.class);
        int toAccountId = responseList.get(1).getId();
        double toAccountOldBalance = responseList.get(1).getBalance();

        response = accountsServices.transfer(accountId,toAccountId,3333);

        AccountResponse account = accountsServices.getAccountByID(toAccountId).as(AccountResponse.class);
        double toAccountNewBalance = account.getBalance();

        assertEquals(200,response.getStatusCode());
        assertEquals(3333,Math.abs(toAccountNewBalance-toAccountOldBalance),0.01,"Account balance is incorrect");


    }


    @Test
    @Tag("Accounts")
    @DisplayName("Withdraw Money from an Account")
    public void testWithdraw()
    {
        AccountsServices accountsServices = new AccountsServices();
        
        
        double oldBalance = accountsServices.getAccountByID(accountId).as(AccountResponse.class).getBalance();
        Response response = accountsServices.withdraw(accountId,353.0);
        double newBalance = accountsServices.getAccountByID(accountId).as(AccountResponse.class).getBalance();

        assertEquals(200,response.getStatusCode());
        assertEquals(353,Math.abs(oldBalance-newBalance),"\n Balance is not correct \n");
        assertEquals("Successfully withdrew $353.0 from account #"+accountId,
                (response.asPrettyString()),"\n Balance is not correct \n");


    }


    @Test
    @Tag("Transactions")
    @DisplayName("Display Transactions By Month and Type")
    public void testGetTransactionsByMonthAndType()
    {
        String date = LocalDate.now(ZoneOffset.UTC).minusMonths(1).format(DateTimeFormatter.ofPattern("MM"));
        String type = "Credit";
        AccountsServices accountsServices = new AccountsServices();
        
        
        Response response =accountsServices.getTransactionsByMonthType(accountId,date,type);
        List<TransactionResponse> transactions = response.jsonPath().getList(".",TransactionResponse.class);

        assertFalse(transactions.isEmpty());
        log.info("No. of Transactions with Month ({}) and Type ({}) are {}",date,type,transactions.size());

//        assertAll(transactions.stream().map(
//                transaction -> () -> assertEquals(date,
//                        convertDateToLocalDate(transaction.getDate()).format(DateTimeFormatter.ofPattern("MM")),
//                        "Transaction no."+transaction.getId()+"doesn't belong to this account")));
        assertEquals(200,response.getStatusCode());
        assertAll(transactions.stream().map(
                transaction -> () -> assertEquals(type,transaction.getType(),
                        "Transaction no."+transaction.getId()+"doesn't belong to this account")));

    }


    @Test
    @DisplayName("Paying a Bill")
    public void testPayBill()
    {
        AccountsServices accountsServices = new AccountsServices();
        
        

        Address address = new Address.Builder()
                .setCity("cairo").setState("cairo").setStreet("st").setZipCode("12345").build();
        PayeeRequest payee = new PayeeRequest.Builder()
                .setName("QATester").setAccountNumber(accountId).setAddress(address).setPhoneNumber("123456789").build();


        double oldBalance = accountsServices.getAccountByID(accountId).as(AccountResponse.class).getBalance();
        Response response = accountsServices.payBill(accountId,5555,payee);
        BillPayResponse bill = response.as(BillPayResponse.class);
        double newBalance = accountsServices.getAccountByID(accountId).as(AccountResponse.class).getBalance();

        assertEquals(200,response.getStatusCode());
        assertAll(
                () -> assertEquals(5555,bill.getAmount(),0.01,"\n Bill amount doesn'tmatch paid amount \n"),
                () -> assertEquals(5555,Math.abs(oldBalance-newBalance),0.01,"\n Account remaining balance is not correct \n")
        );
    }

    @Test
    @Tag("Customers")
    @DisplayName("Display All Customers' Accounts")
    public void testGetCustomerAccounts()
    {
        AccountsServices accountsServices = new AccountsServices();
        Response response = new CustomerServices().getCustomerAccounts(customerId);
        List<AccountResponse> responseList = response.jsonPath().getList(".", AccountResponse.class);

        log.info("No. of accounts: {}" , responseList.size());

        assertEquals(200,response.getStatusCode());
        assertAll(responseList.stream()
                .map(account -> ()-> assertEquals(customerId,account.getCustomerId() )));

    }

    @Test
    @Tag("Customers")
    @DisplayName("Display The Customer Details")
    public void testGetCustomerDetails()
    {
        AccountsServices accountsServices = new AccountsServices();
        
        

        Response response = new CustomerServices().getCustomerDetails(customerId);
        CustomerDetailsResponse customer = response.as(CustomerDetailsResponse.class);

        assertEquals(200,response.getStatusCode());
        assertAll(
                ()-> assertEquals("John",customer.getFirstName(),"First name is incorrect"),
                ()-> assertEquals("Smith",customer.getLastName(),"Last name is incorrect")
        );

    }


    @Test
    @Tag("Customers")
    @DisplayName("Update The Customers' Details")
    public void testUpdateCustomerInfo()
    {
        AccountsServices accountsServices = new AccountsServices();
        
        

        Address address = new Address.Builder().setCity("New York").setState("New York").setStreet("101").setZipCode("123456").build();
        CustomerServices customerServices = new CustomerServices();
        customerServices.updateCustomerInfo(
                customerId,"John","Smith", address.getStreet(),
                address.getCity(), address.getState(), address.getZipCode(), "201234567","123456789",LOGIN_USERNAME, LOGIN_PASSWORD);

        Response response = customerServices.getCustomerDetails(customerId);
        CustomerDetailsResponse customer = response.as(CustomerDetailsResponse.class);



        assertEquals(200,response.getStatusCode());
        assertEquals("101",customer.getAddress().getStreet(),"Street is not updated");


    }

    @Test
    @Tag("Customers")
    @Tag("Positions")
    @DisplayName("Display The Customers' Positions")
    public void testGetCustomerPositions() {

        AccountsServices accountsServices = new AccountsServices();
        
        

        Response response = new PositionServices().getCustomerPositions(customerId);
        List<PositionResponse> positions = response.jsonPath().getList(".", PositionResponse.class);

        assertEquals(200,response.getStatusCode());
        assertAll(positions.stream().map(position ->
                () -> assertEquals(customerId, position.getCustomerId(), "The Position's Customer ID is incorrect"))
        );
        System.out.println("No. of positions: " + positions.size());

    }

    @Test
    @Tag("Positions")
    @DisplayName("Buy a Position")
    public void testBuyPosition() {

        AccountsServices accountsServices = new AccountsServices();
        
        

        Response response = new PositionServices().buyPosition(
                customerId, accountId,"TestPosition","TP",32, BigDecimal.valueOf(1050.55));

        List<PositionResponse> positions = response.jsonPath().getList(".", PositionResponse.class);
        PositionResponse newPosition = positions.getLast();

        assertEquals(200,response.getStatusCode());
        assertEquals("TestPosition", newPosition.getName(), "The New Position is incorrect");

    }


    @Test
    @Tag("Positions")
    @DisplayName("Sell a Position")
    public void testSellPosition() {

        AccountsServices accountsServices = new AccountsServices();
        
        

        PositionServices positionServices = new PositionServices();
        List<PositionResponse> originalPositions = positionServices.getCustomerPositions(customerId).jsonPath().getList(".", PositionResponse.class);
        int originalPositionsSize = originalPositions.size();
        PositionResponse lastPosition = originalPositions.getLast();

        Response response = positionServices.sellPosition(
                customerId,accountId,lastPosition.getPositionId(),lastPosition.getShares(),lastPosition.getPurchasePrice());

        List<PositionResponse> newPositions = response.jsonPath().getList(".", PositionResponse.class);
        int newPositionsSize = newPositions.size();
        PositionResponse lastNewPosition = newPositions.getLast();

        assertEquals(200,response.getStatusCode());
        assertAll(
                () -> assertEquals(1, (originalPositionsSize-newPositionsSize), "The Position is not Sold"),
                () -> assertTrue(lastNewPosition.getPositionId() != lastPosition.getPositionId())
        );

    }

    @Test
    @Tag("Positions")
    @DisplayName("Display a Position by ID")
    public void testGetPositionByID() {

        AccountsServices accountsServices = new AccountsServices();
        
        

        PositionServices positionServices = new PositionServices();
        List<PositionResponse> originalPositions = positionServices.getCustomerPositions(customerId).jsonPath().getList(".", PositionResponse.class);
        int lastPositionID = originalPositions.getLast().getPositionId();

        Response response = positionServices.getPositionByID(lastPositionID);
        PositionResponse position = response.as(PositionResponse.class);

        assertEquals(200,response.getStatusCode());
        assertEquals(lastPositionID, position.getPositionId(), "The Position is not Correct");

    }

    @Test
    @Disabled
    @Tag("Positions")
    @DisplayName("Display a Position by ID Within Date Range (Bugged)")
    public void testGetPositionByIdAndDateRange() {

        AccountsServices accountsServices = new AccountsServices();
        
        

        PositionServices positionServices = new PositionServices();
        Response response = positionServices
                .getPositionByIDandDate(12345, "11-11-2024", "11-11-2027");

        assertTrue(response.statusCode() == 200, "Position Not Found");
        PositionResponse position = response.as(PositionResponse.class);
        assertEquals(12345, position.getPositionId(), response.body().asPrettyString());

    }

    @Test
    @Tag("Accounts")
    @DisplayName("Request Loan")
    public void testRequestLoan() {

        Long id = (long) accountId;
        AccountsServices accountsServices = new AccountsServices();
        Response response = accountsServices.login(LOGIN_USERNAME, LOGIN_PASSWORD);
        CustomerDetailsResponse customer = response.as(CustomerDetailsResponse.class);

        accountsServices.deposit(accountId,5000);
        Response loanResponse = accountsServices.requestLoan(customer.getId(),1000,10,accountId);
        LoanResponse loan = loanResponse.as(LoanResponse.class);

        assertEquals(200,loanResponse.getStatusCode());


    }

}
