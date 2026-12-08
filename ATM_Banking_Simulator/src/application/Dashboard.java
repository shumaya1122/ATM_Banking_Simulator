
package application;

import java.math.BigDecimal;
import java.util.List;

import com.sj.week12.model.Account;
import com.sj.week12.model.BankTransaction;
import com.sj.week12.service.AtmService;

import javafx.beans.property.SimpleStringProperty;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Dashboard {

    // Creates the service used for ATM operations.
    private final AtmService atmService = new AtmService();

    // Builds and displays the dashboard after a successful login.
    public void show(Stage primaryStage, Account account) {

        // Displays the bank name at the top of the dashboard.
        Label titleLabel = new Label("CAMPUS BANK");
        titleLabel.setStyle(
            "-fx-font-size: 26px; -fx-font-weight: bold;"
        );

        // Welcomes the customer using their name from the database.
        Label welcomeLabel = new Label(
            "Welcome, " + account.getCustomerName()
        );

        // Gets the full account number from the logged-in account.
        String accountNumber = account.getAccountNumber();

        // Hides most of the account number for better privacy.
        String maskedAccount = "****"
            + accountNumber.substring(
                Math.max(0, accountNumber.length() - 4)
            );

        // Displays the masked account number on the dashboard.
        Label accountLabel = new Label(
            "Account Number: " + maskedAccount
        );

        // Shows the current balance returned during login.
        Label balanceLabel = new Label(
            "Current Balance: $" + account.getBalance().toString()
        );

        balanceLabel.setStyle(
            "-fx-font-size: 20px; -fx-font-weight: bold;"
        );

        // Creates buttons for the available ATM operations.
        Button depositButton = new Button("Deposit");
        Button withdrawButton = new Button("Withdraw");
        Button refreshButton = new Button("Refresh Balance");
        Button historyButton = new Button("Transaction History");
        Button logoutButton = new Button("Logout");

        // Gives all dashboard buttons the same width.
        depositButton.setPrefWidth(220);
        withdrawButton.setPrefWidth(220);
        refreshButton.setPrefWidth(220);
        historyButton.setPrefWidth(220);
        logoutButton.setPrefWidth(220);

        // Displays messages about the current ATM operation.
        Label messageLabel = new Label(
            "Welcome to your account."
        );

        // Deposit
        // Opens a dialog to ask the customer for a deposit amount.
        depositButton.setOnAction(event -> {

            TextInputDialog dialog = new TextInputDialog();

            dialog.setTitle("Deposit Money");
            dialog.setHeaderText("Enter deposit amount");
            dialog.setContentText("Amount ($):");

            // Continues only if the customer enters a value.
            dialog.showAndWait().ifPresent(input -> {

                try {

                    // Converts the entered amount into BigDecimal.
                    BigDecimal amount = new BigDecimal(input.trim());

                    // Starts the deposit operation in the background.
                    processMoneyTransaction(
                        account.getAccountId(),
                        amount,
                        true,
                        balanceLabel,
                        messageLabel,
                        depositButton,
                        withdrawButton
                    );

                } catch (NumberFormatException e) {

                    // Shows an error if the entered amount is invalid.
                    messageLabel.setText(
                        "Please enter a valid amount."
                    );
                }
            });
        });

        // Withdraw
        // Opens a dialog to ask the customer for a withdrawal amount.
        withdrawButton.setOnAction(event -> {

            TextInputDialog dialog = new TextInputDialog();

            dialog.setTitle("Withdraw Money");
            dialog.setHeaderText("Enter withdrawal amount");
            dialog.setContentText("Amount ($):");

            // Continues only if the customer enters a value.
            dialog.showAndWait().ifPresent(input -> {

                try {

                    // Converts the entered amount into BigDecimal.
                    BigDecimal amount = new BigDecimal(input.trim());

                    // Starts the withdrawal operation in the background.
                    processMoneyTransaction(
                        account.getAccountId(),
                        amount,
                        false,
                        balanceLabel,
                        messageLabel,
                        depositButton,
                        withdrawButton
                    );

                } catch (NumberFormatException e) {

                    // Shows an error if the entered amount is invalid.
                    messageLabel.setText(
                        "Please enter a valid amount."
                    );
                }
            });
        });

        // Refresh Balance
        // Gets the latest account balance from the database.
        refreshButton.setOnAction(event -> {

            // Disables the button while the balance is loading.
            refreshButton.setDisable(true);
            messageLabel.setText("Refreshing balance...");

            // Runs the balance query in a background task.
            Task<BigDecimal> refreshTask = new Task<BigDecimal>() {

                @Override
                protected BigDecimal call() throws Exception {

                    // Retrieves the latest balance using the account ID.
                    return atmService.getBalance(
                        account.getAccountId()
                    );
                }
            };

            // Updates the balance when the task finishes successfully.
            refreshTask.setOnSucceeded(e -> {

                BigDecimal latestBalance = refreshTask.getValue();

                balanceLabel.setText(
                    "Current Balance: $" + latestBalance.toString()
                );

                messageLabel.setText(
                    "Balance refreshed successfully."
                );

                // Enables the refresh button again.
                refreshButton.setDisable(false);
            });

            // Handles errors that happen while refreshing the balance.
            refreshTask.setOnFailed(e -> {

                Throwable error = refreshTask.getException();

                messageLabel.setText(
                    error != null && error.getMessage() != null
                        ? error.getMessage()
                        : "Unable to refresh balance."
                );

                // Enables the refresh button again.
                refreshButton.setDisable(false);
            });

            // Starts the refresh task on a separate thread.
            Thread thread = new Thread(refreshTask);
            thread.setDaemon(true);
            thread.start();
        });

        // Transaction History
        // Opens a separate window to display previous transactions.
        historyButton.setOnAction(event -> {

            showTransactionHistory(account.getAccountId());
        });

        // Logout - Return to Login Screen
        // Returns the customer to the login screen.
        logoutButton.setOnAction(event -> {

            Main.showLogin(primaryStage);
        });

        // VBox arranges the dashboard controls vertically.
        VBox dashboardBox = new VBox(15);

        dashboardBox.setAlignment(Pos.CENTER);
        dashboardBox.setPadding(new Insets(30));

        // Adds all dashboard controls to the layout.
        dashboardBox.getChildren().addAll(
            titleLabel,
            welcomeLabel,
            accountLabel,
            balanceLabel,
            depositButton,
            withdrawButton,
            refreshButton,
            historyButton,
            logoutButton,
            messageLabel
        );

        // Creates the dashboard window with its width and height.
        Scene scene = new Scene(dashboardBox, 550, 600);

        primaryStage.setTitle("Campus Bank - Dashboard");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // Deposit and Withdrawal in Background Thread
    // Handles both money operations using one common method.
    private void processMoneyTransaction(
            int accountId,
            BigDecimal amount,
            boolean isDeposit,
            Label balanceLabel,
            Label messageLabel,
            Button depositButton,
            Button withdrawButton) {

        // Checks that the amount is positive and has at most two decimals.
        if (amount.compareTo(BigDecimal.ZERO) <= 0
                || amount.scale() > 2) {

            messageLabel.setText(
                "Enter a positive amount with maximum 2 decimal places."
            );

            // Stops the operation if the amount is invalid.
            return;
        }

        // Disables both buttons to prevent duplicate transactions.
        depositButton.setDisable(true);
        withdrawButton.setDisable(true);

        messageLabel.setText("Processing transaction...");

        // Runs the deposit or withdrawal in a background task.
        Task<BigDecimal> transactionTask = new Task<BigDecimal>() {

            @Override
            protected BigDecimal call() throws Exception {

                // Checks which operation the customer selected.
                if (isDeposit) {

                    // Adds money to the account.
                    return atmService.deposit(accountId, amount);

                } else {

                    // Removes money after checking the available balance.
                    return atmService.withdraw(accountId, amount);
                }
            }
        };

        // Updates the dashboard after a successful transaction.
        transactionTask.setOnSucceeded(event -> {

            // Gets the updated balance returned by the service.
            BigDecimal newBalance = transactionTask.getValue();

            balanceLabel.setText(
                "Current Balance: $" + newBalance.toString()
            );

            // Shows a different message for each operation.
            if (isDeposit) {

                messageLabel.setText("Deposit successful!");

            } else {

                messageLabel.setText("Withdrawal successful!");
            }

            // Enables both buttons after the operation finishes.
            depositButton.setDisable(false);
            withdrawButton.setDisable(false);
        });

        // Handles errors such as insufficient balance or database failure.
        transactionTask.setOnFailed(event -> {

            Throwable error = transactionTask.getException();

            // Displays the error message returned by the service.
            messageLabel.setText(
                error != null && error.getMessage() != null
                    ? error.getMessage()
                    : "Transaction failed. Please try again."
            );

            // Enables both buttons again after a failed transaction.
            depositButton.setDisable(false);
            withdrawButton.setDisable(false);
        });

        // Starts the transaction task on a separate thread.
        Thread thread = new Thread(transactionTask);
        thread.setDaemon(true);
        thread.start();
    }

    // Show Transaction History
    // Opens a new window containing the customer's transactions.
    private void showTransactionHistory(int accountId) {

        // Creates a separate window for transaction history.
        Stage historyStage = new Stage();

        // Adds a heading to the history window.
        Label titleLabel = new Label("TRANSACTION HISTORY");

        titleLabel.setStyle(
            "-fx-font-size: 22px; -fx-font-weight: bold;"
        );

        // Shows a loading message while transactions are retrieved.
        Label statusLabel = new Label("Loading transactions...");

        // TableView displays transaction records in rows and columns.
        TableView<BankTransaction> tableView = new TableView<>();

        // Transaction ID
        // Creates a column to display each transaction's ID.
        TableColumn<BankTransaction, String> idColumn =
            new TableColumn<>("Transaction ID");

        idColumn.setCellValueFactory(cellData -> {

            BankTransaction transaction = cellData.getValue();

            // Converts the transaction ID into text for the table.
            return new SimpleStringProperty(
                String.valueOf(transaction.getTransactionId())
            );
        });

        // Date and Time
        // Creates a column to display when each transaction happened.
        TableColumn<BankTransaction, String> dateColumn =
            new TableColumn<>("Date / Time");

        dateColumn.setCellValueFactory(cellData -> {

            // Gets the transaction date and replaces T with a space.
            String dateTime = cellData.getValue()
                .getTransactionTime()
                .toString()
                .replace('T', ' ');

            return new SimpleStringProperty(dateTime);
        });

        // Transaction Type
        // Displays whether the transaction was a deposit or withdrawal.
        TableColumn<BankTransaction, String> typeColumn =
            new TableColumn<>("Type");

        typeColumn.setCellValueFactory(cellData -> {

            return new SimpleStringProperty(
                cellData.getValue().getTransactionType()
            );
        });

        // Amount
        // Displays how much money was deposited or withdrawn.
        TableColumn<BankTransaction, String> amountColumn =
            new TableColumn<>("Amount");

        amountColumn.setCellValueFactory(cellData -> {

            BigDecimal amount = cellData.getValue().getAmount();

            return new SimpleStringProperty(
                "$" + amount.toPlainString()
            );
        });

        // Balance After
        // Displays the account balance after each transaction.
        TableColumn<BankTransaction, String> balanceColumn =
            new TableColumn<>("Balance After");

        balanceColumn.setCellValueFactory(cellData -> {

            BigDecimal balance =
                cellData.getValue().getBalanceAfter();

            return new SimpleStringProperty(
                "$" + balance.toPlainString()
            );
        });

        // Adds all transaction columns to the table.
        tableView.getColumns().addAll(
            idColumn,
            dateColumn,
            typeColumn,
            amountColumn,
            balanceColumn
        );

        // Adjusts column widths to fit the available table space.
        tableView.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY
        );

        tableView.setPrefHeight(350);

        // Button used to close the history window.
        Button closeButton = new Button("Close");

        closeButton.setOnAction(event -> historyStage.close());

        // VBox arranges the history window controls vertically.
        VBox historyBox = new VBox(15);

        historyBox.setAlignment(Pos.CENTER);
        historyBox.setPadding(new Insets(20));

        // Adds the title, status, table, and close button.
        historyBox.getChildren().addAll(
            titleLabel,
            statusLabel,
            tableView,
            closeButton
        );

        // Creates the scene for the transaction history window.
        Scene scene = new Scene(historyBox, 750, 500);

        historyStage.setTitle("Campus Bank - Transaction History");
        historyStage.setScene(scene);

        // Load History in Background Thread
        // Retrieves transaction records without freezing the UI.
        Task<List<BankTransaction>> historyTask =
            new Task<List<BankTransaction>>() {

            @Override
            protected List<BankTransaction> call() throws Exception {

                // Gets all transactions for the selected account.
                return atmService.getTransactions(accountId);
            }
        };

        // Displays the records when the history task succeeds.
        historyTask.setOnSucceeded(event -> {

            List<BankTransaction> transactions =
                historyTask.getValue();

            // Adds the retrieved transactions to the table.
            tableView.getItems().setAll(transactions);

            // Shows a message depending on whether records were found.
            if (transactions.isEmpty()) {

                statusLabel.setText("No transactions found.");

            } else {

                statusLabel.setText(
                    "Total transactions: " + transactions.size()
                );
            }
        });

        // Displays an error if transaction history cannot be loaded.
        historyTask.setOnFailed(event -> {

            Throwable error = historyTask.getException();

            statusLabel.setText(
                error != null && error.getMessage() != null
                    ? "Error: " + error.getMessage()
                    : "Unable to load transaction history."
            );
        });

        // Runs the history task on a separate background thread.
        Thread historyThread = new Thread(historyTask);
        historyThread.setDaemon(true);
        historyThread.start();

        // Displays the history window.
        historyStage.show();
    }
}
