
package com.sj.week12.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// This class stores the details of a bank transaction.
public class BankTransaction {

    // Stores the unique ID of the transaction.
    private final long transactionId;

    // Stores the transaction type, such as DEPOSIT or WITHDRAWAL.
    private final String transactionType;

    // Stores the amount of money deposited or withdrawn.
    private final BigDecimal amount;

    // Stores the account balance after the transaction.
    private final BigDecimal balanceAfter;

    // Stores the date and time when the transaction happened.
    private final LocalDateTime transactionTime;

    // Constructor initializes all transaction details.
    public BankTransaction(long transactionId, String transactionType,
                           BigDecimal amount, BigDecimal balanceAfter,
                           LocalDateTime transactionTime) {

        this.transactionId = transactionId;
        this.transactionType = transactionType;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.transactionTime = transactionTime;
    }

    // Returns the transaction ID.
    public long getTransactionId() {
        return transactionId;
    }

    // Returns the transaction type.
    public String getTransactionType() {
        return transactionType;
    }

    // Returns the transaction amount.
    public BigDecimal getAmount() {
        return amount;
    }

    // Returns the balance after the transaction.
    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }

    // Returns the transaction date and time.
    public LocalDateTime getTransactionTime() {
        return transactionTime;
    }
}
