package com.parabank.models.response;

public class BillPayResponse {
    int accountId;
    double amount;
    String payeeName;

    public BillPayResponse(int accountId, String payeeName, double amount) {
        this.accountId = accountId;
        this.payeeName = payeeName;
        this.amount = amount;
    }

    public BillPayResponse() {
    }

    public int getAccountId() {
        return accountId;
    }

    public void setAccountId(int accountId) {
        this.accountId = accountId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getPayeeName() {
        return payeeName;
    }

    public void setPayeeName(String payeeName) {
        this.payeeName = payeeName;
    }

    @Override
    public String toString() {
        return "BillPayResponse{" +
                "accountId=" + accountId +
                ", amount=" + amount +
                ", payeeName='" + payeeName + '\'' +
                '}';
    }
}
