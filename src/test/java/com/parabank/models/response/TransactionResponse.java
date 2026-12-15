package com.parabank.models.response;

public class TransactionResponse {
    private int id;
    private int accountId;
    private String  type;
    private String date;
    private double   amount ;
    private String description;

    public TransactionResponse(int id, int accountId, String type, String date, double amount, String description) {
        this.id = id;
        this.accountId = accountId;
        this.type = type;
        this.date = date;
        this.amount = amount;
        this.description = description;
    }

    public TransactionResponse() {
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getAccountId() {
        return accountId;
    }

    public void setAccountId(int accountId) {
        this.accountId = accountId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    @Override
    public String toString() {
        return "{" +
                "id=" + id +
                ", accountId=" + accountId +
                ", type='" + type + '\'' +
                ", date='" + date + '\'' +
                ", amount=" + amount +
                ", description='" + description + '\'' +
                '}';
    }
}
