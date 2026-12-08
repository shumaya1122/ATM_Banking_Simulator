
package com.sj.week12.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

import com.sj.week12.dao.AccountDao;
import com.sj.week12.dao.TransactionDao;
import com.sj.week12.model.Account;
import com.sj.week12.model.BankTransaction;

public class AtmService {

    // Create an object to handle account-related database operations.
    private AccountDao accountDao = new AccountDao();

    // Create an object to handle transaction history operations.
    private TransactionDao transactionDao = new TransactionDao();

    // This method handles the account login request.
    public Account login(String accountNumber, String pin)
            throws SQLException {

        // Check that the account number and PIN are not empty.
        if (accountNumber == null || accountNumber.trim().isEmpty()
                || pin == null || pin.trim().isEmpty()) {

            return null;
        }

        // Remove extra spaces from the account number and check the login.
        return accountDao.login(accountNumber.trim(), pin);
    }

    // This method handles money deposits.
    public BigDecimal deposit(int accountId, BigDecimal amount)
            throws SQLException {

        // Check whether the entered amount is valid.
        validateAmount(amount);

        // Send the deposit request to AccountDao.
        return accountDao.deposit(accountId, amount);
    }

    // This method handles money withdrawals.
    public BigDecimal withdraw(int accountId, BigDecimal amount)
            throws SQLException {

        // Check whether the entered amount is valid.
        validateAmount(amount);

        // Send the withdrawal request to AccountDao.
        return accountDao.withdraw(accountId, amount);
    }

    // This method gets the latest account balance.
    public BigDecimal getBalance(int accountId)
            throws SQLException {

        // Ask AccountDao to get the balance from the database.
        return accountDao.getBalance(accountId);
    }

    // This method gets the transaction history for an account.
    public List<BankTransaction> getTransactions(int accountId)
            throws Exception {

        // Ask TransactionDao to retrieve the transaction records.
        return transactionDao.getTransactions(accountId);
    }

    // This private method checks whether a money amount is valid.
    private void validateAmount(BigDecimal amount)
            throws SQLException {

        // The amount must not be null, zero, or negative.
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new SQLException(
                "Please enter a valid positive amount."
            );
        }

        // The amount must not have more than two decimal places.
        if (amount.scale() > 2) {

            throw new SQLException(
                "Amount cannot have more than 2 decimal places."
            );
        }
    }
}
