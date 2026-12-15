package com.parabank.models.response;

public class AccountResponse {
    private int id;
    private int customerId;
    private String type;
    private double balance;

    public AccountResponse(double balance, String type, int customerId, int id) {
        this.balance = balance;
        this.type = type;
        this.customerId = customerId;
        this.id = id;
    }

    public AccountResponse() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    @Override
    public String toString() {
        return "{" +
                "id=" + id +
                ", customerId=" + customerId +
                ", type='" + type + '\'' +
                ", balance=" + balance +
                '}';
    }
}
