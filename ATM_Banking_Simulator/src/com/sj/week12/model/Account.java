
package com.sj.week12.model;

import java.math.BigDecimal;

// This class stores the basic information of a bank account.
public class Account {

    // Stores the unique ID of the account in the database.
    private final int accountId;

    // Stores the customer's account number.
    private final String accountNumber;

    // Stores the name of the account holder.
    private final String customerName;

    // Stores the current account balance.
    // BigDecimal is used for accurate money calculations.
    private final BigDecimal balance;

    // Constructor initializes all account information.
    public Account(int accountId, String accountNumber,
                   String customerName, BigDecimal balance) {

        this.accountId = accountId;
        this.accountNumber = accountNumber;
        this.customerName = customerName;
        this.balance = balance;
    }

    // Returns the account's database ID.
    public int getAccountId() {
        return accountId;
    }

    // Returns the customer's account number.
    public String getAccountNumber() {
        return accountNumber;
    }

    // Returns the account holder's name.
    public String getCustomerName() {
        return customerName;
    }

    // Returns the current account balance.
    public BigDecimal getBalance() {
        return balance;
    }
}
