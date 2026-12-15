package com.parabank.utilities.enums;

public enum AccountType {
    CHECKING(0), SAVINGS(1), LOAN(2);

    private final int code;
    AccountType(int code) { this.code = code; }
    public int code() { return code; }
}