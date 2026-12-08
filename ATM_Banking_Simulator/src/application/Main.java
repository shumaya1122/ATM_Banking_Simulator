
package application;

// Imports JavaFX classes needed to start and build the application.
import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

// Imports the Account model and ATM service classes.
import com.sj.week12.model.Account;
import com.sj.week12.service.AtmService;

public class Main extends Application {

    // This method runs when the JavaFX application starts.
    @Override
    public void start(Stage primaryStage) {
        // Show the login screen when the application opens.
        showLogin(primaryStage);
    }

    // Creates and displays the login screen.
    public static void showLogin(Stage primaryStage) {

        // Main heading of the login screen.
        Label titleLabel = new Label("CAMPUS BANK");
        titleLabel.setStyle(
            "-fx-font-size: 28px; -fx-font-weight: bold;"
        );

        // Subtitle displayed below the bank name.
        Label subtitleLabel = new Label("ATM Banking Simulator");

        // Label for the account number input field.
        Label accountLabel = new Label("Account Number");

        // Text field where the user enters their account number.
        TextField accountField = new TextField();
        accountField.setPromptText("Enter your account number");
        accountField.setMaxWidth(280);

        // Label for the PIN input field.
        Label pinLabel = new Label("PIN");

        // PasswordField hides the PIN while the user types.
        PasswordField pinField = new PasswordField();
        pinField.setPromptText("Enter your PIN");
        pinField.setMaxWidth(280);

        // Button used to submit the login information.
        Button loginButton = new Button("Login");
        loginButton.setPrefWidth(280);

        // Displays login errors and processing messages.
        Label messageLabel = new Label();

        // VBox places all login controls vertically.
        VBox loginBox = new VBox(12);

        // Centers the controls and adds space around them.
        loginBox.setAlignment(Pos.CENTER);
        loginBox.setPadding(new Insets(30));

        // Adds all login controls to the VBox.
        loginBox.getChildren().addAll(
            titleLabel,
            subtitleLabel,
            accountLabel,
            accountField,
            pinLabel,
            pinField,
            loginButton,
            messageLabel
        );

        // BorderPane acts as the main layout of the screen.
        BorderPane root = new BorderPane();
        root.setCenter(loginBox);

        // Runs this code when the user clicks the Login button.
        loginButton.setOnAction(event -> {

            // Gets the entered account number and removes extra spaces.
            String accountNumber = accountField.getText().trim();

            // Gets the PIN entered by the user.
            String pin = pinField.getText();

            // Checks that both login fields are filled in.
            if (accountNumber.isEmpty() || pin.isEmpty()) {

                messageLabel.setText(
                    "Please enter account number and PIN."
                );

                // Stops login if any required field is empty.
                return;
            }

            // Disables the button to prevent repeated login clicks.
            loginButton.setDisable(true);

            // Shows a message while the login is being checked.
            messageLabel.setText("Processing login...");

            // Creates a background task to check the login details.
            Task<Account> loginTask = new Task<Account>() {

                // This method runs in the background thread.
                @Override
                protected Account call() throws Exception {

                    // Creates the service used to communicate with the database.
                    AtmService service = new AtmService();

                    // Checks the account number and PIN in the database.
                    return service.login(accountNumber, pin);
                }
            };

            // Runs when the background login task finishes successfully.
            loginTask.setOnSucceeded(e -> {

                // Gets the account returned by the login task.
                Account account = loginTask.getValue();

                // Enables the Login button again.
                loginButton.setDisable(false);

                // A null account means the login details were incorrect.
                if (account == null) {

                    messageLabel.setText(
                        "Invalid account number or PIN."
                    );

                } else {

                    // Opens the dashboard after a successful login.
                    new Dashboard().show(primaryStage, account);
                }
            });

            // Runs if an error occurs during the background login task.
            loginTask.setOnFailed(e -> {

                // Enables the Login button again.
                loginButton.setDisable(false);

                // Displays a friendly database error message.
                messageLabel.setText(
                    "Database error. Please try again."
                );

                // Prints the actual error details in the Eclipse console.
                loginTask.getException().printStackTrace();
            });

            // Creates a separate thread to run the login task.
            Thread thread = new Thread(loginTask);

            // Allows the thread to stop when the application closes.
            thread.setDaemon(true);

            // Starts the background login operation.
            thread.start();
        });

        // Creates the scene and sets its width and height.
        Scene scene = new Scene(root, 500, 450);

        // Sets the application window title and displays the scene.
        primaryStage.setTitle("Campus Bank - ATM Simulator");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // Main method that launches the JavaFX application.
    public static void main(String[] args) {
        launch(args);
    }
}
