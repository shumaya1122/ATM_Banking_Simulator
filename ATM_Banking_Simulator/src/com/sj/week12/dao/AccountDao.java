
package com.sj.week12.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.sj.week12.model.Account;

public class AccountDao {

    // This method checks the account number and PIN during login.
    public Account login(String accountNumber, String pin)
            throws SQLException {

        // This SQL query finds an account with the matching login details.
        // The PIN is compared using its SHA-256 hash.
        String sql = "SELECT account_id, account_number, customer_name, balance "
                   + "FROM accounts "
                   + "WHERE account_number = ? AND pin_hash = SHA2(?, 256)";

        // These resources are closed automatically after use.
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            // Set the account number and PIN in the SQL query.
            statement.setString(1, accountNumber);
            statement.setString(2, pin);

            // Execute the query and read the result.
            try (ResultSet resultSet = statement.executeQuery()) {

                // Check if an account was found.
                if (resultSet.next()) {

                    // Get the account information from the database.
                    int accountId = resultSet.getInt("account_id");
                    String accountNo = resultSet.getString("account_number");
                    String customerName = resultSet.getString("customer_name");
                    BigDecimal balance = resultSet.getBigDecimal("balance");

                    // Create and return an Account object.
                    return new Account(
                        accountId,
                        accountNo,
                        customerName,
                        balance
                    );
                }
            }
        }

        // Return null if the login details do not match.
        return null;
    }

    // This method deposits money into an account.
    public BigDecimal deposit(int accountId, BigDecimal amount)
            throws SQLException {

        // Send the deposit request to the common transaction method.
        return processTransaction(accountId, amount, "DEPOSIT");
    }

    // This method withdraws money from an account.
    public BigDecimal withdraw(int accountId, BigDecimal amount)
            throws SQLException {

        // Send the withdrawal request to the common transaction method.
        return processTransaction(accountId, amount, "WITHDRAWAL");
    }

    // This method handles both deposits and withdrawals safely.
    private BigDecimal processTransaction(
            int accountId,
            BigDecimal amount,
            String transactionType) throws SQLException {

        // Check that the amount is not null or zero or negative.
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new SQLException("Amount must be greater than zero.");
        }

        // Make sure the amount has no more than two decimal places.
        if (amount.scale() > 2) {
            throw new SQLException(
                "Amount cannot have more than 2 decimal places."
            );
        }

        // This query locks the account row while the transaction is running.
        String selectSql =
            "SELECT balance FROM accounts WHERE account_id = ? FOR UPDATE";

        // This query updates the account balance.
        String updateSql =
            "UPDATE accounts SET balance = ? WHERE account_id = ?";

        // This query saves the transaction details in the history table.
        String insertSql =
            "INSERT INTO transactions "
            + "(account_id, transaction_type, amount, balance_after) "
            + "VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection()) {

            // Turn off auto-commit so we can control the transaction.
            connection.setAutoCommit(false);

            try {

                BigDecimal currentBalance;

                // Lock the account row and get its current balance.
                try (PreparedStatement selectStatement =
                        connection.prepareStatement(selectSql)) {

                    selectStatement.setInt(1, accountId);

                    try (ResultSet resultSet =
                            selectStatement.executeQuery()) {

                        // Check whether the account exists.
                        if (!resultSet.next()) {
                            throw new SQLException("Account not found.");
                        }

                        // Read the current balance from the database.
                        currentBalance =
                            resultSet.getBigDecimal("balance");
                    }
                }

                BigDecimal newBalance;

                // Calculate the new balance for a deposit.
                if (transactionType.equals("DEPOSIT")) {

                    newBalance = currentBalance.add(amount);

                } else {

                    // Check if the account has enough money to withdraw.
                    if (amount.compareTo(currentBalance) > 0) {
                        throw new SQLException("Insufficient balance.");
                    }

                    // Calculate the new balance after withdrawal.
                    newBalance = currentBalance.subtract(amount);
                }

                // Update the account balance in the database.
                try (PreparedStatement updateStatement =
                        connection.prepareStatement(updateSql)) {

                    updateStatement.setBigDecimal(1, newBalance);
                    updateStatement.setInt(2, accountId);

                    updateStatement.executeUpdate();
                }

                // Save the transaction details in the transactions table.
                try (PreparedStatement insertStatement =
                        connection.prepareStatement(insertSql)) {

                    insertStatement.setInt(1, accountId);
                    insertStatement.setString(2, transactionType);
                    insertStatement.setBigDecimal(3, amount);
                    insertStatement.setBigDecimal(4, newBalance);

                    insertStatement.executeUpdate();
                }

                // Commit both database operations together.
                connection.commit();

                return newBalance;

            } catch (SQLException e) {

                // Undo the changes if a database error occurs.
                connection.rollback();
                throw e;
            }
        }
    }

    // This method gets the latest account balance from the database.
    public BigDecimal getBalance(int accountId) throws SQLException {

        // Find the balance for the selected account.
        String sql =
            "SELECT balance FROM accounts WHERE account_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, accountId);

            // Execute the query and check the result.
            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return resultSet.getBigDecimal("balance");
                }
            }
        }

        // Show an error if the account does not exist.
        throw new SQLException("Account not found.");
    }
}
