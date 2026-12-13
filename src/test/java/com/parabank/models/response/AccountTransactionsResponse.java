package com.parabank.models.response;

public class AccountTransactionsResponse {
    private int id;
    private int accountId ;
    private String type;
    private String date ;
    private int amount;
    private String description;

    public AccountTransactionsResponse(int id, int accountId, String type, String date, int amount, String description) {
            this.id = id;
            this.accountId = accountId;
            this.type = type;
            this.date = date;
            this.amount = amount;
            this.description = description;
    }

    public AccountTransactionsResponse() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getAccountId() {
        return accountId;
    }

    public void setAccountId(int accountId) {
        this.accountId = accountId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
