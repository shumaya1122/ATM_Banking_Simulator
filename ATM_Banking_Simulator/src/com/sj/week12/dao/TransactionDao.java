
package com.sj.week12.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import com.sj.week12.model.BankTransaction;

public class TransactionDao {

    // This method gets the transaction history for a specific account.
    public List<BankTransaction> getTransactions(int accountId)
            throws Exception {

        // Create an empty list to store all transactions.
        List<BankTransaction> transactions = new ArrayList<>();

        // Get transaction details for the selected account.
        // The latest transactions will appear first.
        String sql =
            "SELECT transaction_id, transaction_type, amount, "
            + "balance_after, transaction_time "
            + "FROM transactions "
            + "WHERE account_id = ? "
            + "ORDER BY transaction_time DESC, transaction_id DESC";

        // Open a database connection and prepare the SQL query.
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            // Set the account ID in the SQL query.
            statement.setInt(1, accountId);

            // Execute the query and read the transaction records.
            try (ResultSet resultSet = statement.executeQuery()) {

                // Go through each transaction returned by the database.
                while (resultSet.next()) {

                    // Create a BankTransaction object using the database values.
                    BankTransaction transaction = new BankTransaction(
                        resultSet.getLong("transaction_id"),
                        resultSet.getString("transaction_type"),
                        resultSet.getBigDecimal("amount"),
                        resultSet.getBigDecimal("balance_after"),
                        resultSet.getTimestamp("transaction_time")
                               .toLocalDateTime()
                    );

                    // Add the transaction to the list.
                    transactions.add(transaction);
                }
            }
        }

        // Return the complete transaction history.
        return transactions;
    }
}
