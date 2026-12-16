package com.parabank.models.response;

import java.math.BigDecimal;

public class PositionResponse {

    private int positionId;
    private int customerId;
    private String name;
    private String symbol;
    private int shares;
    private BigDecimal purchasePrice;

    public PositionResponse() {
    }

    public PositionResponse(int positionId, int customerId, String name,
                            String symbol, int shares, BigDecimal purchasePrice) {
        this.positionId = positionId;
        this.customerId = customerId;
        this.name = name;
        this.symbol = symbol;
        this.shares = shares;
        this.purchasePrice = purchasePrice;
    }

    public int getPositionId() { return positionId; }
    public void setPositionId(int positionId) { this.positionId = positionId; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSymbol() { return symbol; }
    public void setSymbol(String symbol) { this.symbol = symbol; }

    public int getShares() { return shares; }
    public void setShares(int shares) { this.shares = shares; }

    public BigDecimal getPurchasePrice() { return purchasePrice; }
    public void setPurchasePrice(BigDecimal purchasePrice) { this.purchasePrice = purchasePrice; }

    @Override
    public String toString() {
        return "CustomerPositionsResponse{" +
                "positionId=" + positionId +
                ", customerId=" + customerId +
                ", name='" + name + '\'' +
                ", symbol='" + symbol + '\'' +
                ", shares=" + shares +
                ", purchasePrice=" + purchasePrice +
                '}';
    }
}