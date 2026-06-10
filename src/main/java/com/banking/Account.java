package com.banking;

import java.math.BigDecimal;

public class Account {


    private final int accountNumber;
    private BigDecimal balance;
    private int version = 1;

    public Account(int accountNumber, BigDecimal balance) {
        this.accountNumber = accountNumber;
        this.balance = balance;
        this.version = version;
    }

    public int getAccountNumber() {
        return accountNumber;
    }

    public synchronized BigDecimal getBalance() {

        return balance;
    }

    public synchronized int getVersion() {
        return version;
    }


    public synchronized boolean debit(BigDecimal amount, int expectedVersion) {
        if (this.version != expectedVersion) {
            return false;
        }
        balance = balance.subtract(amount);
        this.version++;
        return true;
    }

    public synchronized boolean credit(BigDecimal amount, int expectedVersion) {
        if (this.version != expectedVersion) {
            return false;
        }
        balance = balance.add(amount);
        this.version++;
        return true;
    }
}
