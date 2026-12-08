# Campus Bank – ATM Banking Simulator

## 1. Project Description

The Campus Bank ATM Banking Simulator is a desktop application developed using Java, JavaFX, JDBC, and MySQL.

The application allows users to log in using their account number and PIN. After successful login, users can:

- View their customer information and current balance.
- Deposit money.
- Withdraw money.
- Refresh their account balance.
- View transaction history.
- Log out securely.

The application uses background threads to perform database operations so that the JavaFX user interface remains responsive.

It also uses database transactions and row-level locking to maintain accurate account balances during simultaneous transactions.

## 2. Technologies Used

- Programming Language: Java
- Java Version: Java 25
- GUI Framework: JavaFX
- Database: MySQL 8
- Database Connectivity: JDBC
- IDE: Eclipse
- Database Management Tool: MySQL Workbench

## 3. Project Structure

```text
ATM_Banking_Simulator/
│
├── src/
│   ├── application/
│   │   ├── Main.java
│   │   ├── Dashboard.java
│   │   ├── ConcurrencyTest.java
│   │   └── application.css
│   │
│   ├── com/sj/week12/
│   │   ├── model/
│   │   │   ├── Account.java
│   │   │   └── BankTransaction.java
│   │   │
│   │   ├── dao/
│   │   │   ├── DatabaseConnection.java
│   │   │   ├── AccountDao.java
│   │   │   └── TransactionDao.java
│   │   │
│   │   └── service/
│   │       └── AtmService.java
│   │
│   └── module-info.java
│
├── database/
│   └── campus_atm_db.sql
│
├── screenshots/
│   ├── 01_Login_Screen.png
│   ├── 02_Dashboard.png
│   ├── 03_Successful_Deposit.png
│   ├── 04_Successful_Withdrawal.png
│   ├── 05_Transaction_History.png
│   └── 06_Concurrent_Withdrawal_Test.png
│
├── Multithreading_Explanation.docx
├── README.md
└── build.fxbuild
```

## 4. Database Setup

1. Open MySQL Workbench.
2. Connect to your local MySQL server.
3. Open the provided `database/campus_atm_db.sql` file.
4. Execute the complete SQL script.
5. The script creates the `campus_atm_db` database, required tables, and sample accounts.

The project uses two database tables:

**accounts:** Stores account numbers, customer names, hashed PINs, and account balances.

**transactions:** Stores transaction IDs, account IDs, transaction types, amounts, resulting balances, and transaction timestamps.

Both tables use the InnoDB storage engine.

## 5. Database Configuration

The database connection is configured in:

`com.sj.week12.dao.DatabaseConnection`

Connection URL:

```text
jdbc:mysql://localhost:3306/campus_atm_db
```

Update the MySQL username and password in `DatabaseConnection.java` according to your local MySQL configuration.

The MySQL Connector/J driver must be added to the Eclipse project's build path.

## 6. JavaFX Configuration

1. Install the Java Development Kit.
2. Download and configure the JavaFX SDK.
3. Add the JavaFX libraries to the Eclipse project.
4. Configure the JavaFX VM arguments if required.
5. Add the MySQL Connector/J library to the project's build path.

Make sure the JavaFX SDK and MySQL Connector/J versions are compatible with your environment.

## 7. Sample Login Credentials

The project includes two fictional sample accounts for testing.

| Account Number | PIN | Initial Balance |
|---|---|---:|
| 10010001 | 1234 | $1,000.00 |
| 10010002 | 5678 | $500.00 |

Note: These are initial sample balances. Account balances change when deposits and withdrawals are performed.

## 8. How to Run the Application

1. Open Eclipse IDE.
2. Import or open the `ATM_Banking_Simulator` project.
3. Make sure JavaFX and MySQL Connector/J are configured.
4. Start the MySQL server.
5. Make sure the `campus_atm_db` database and required tables exist.
6. Open `application.Main.java`.
7. Right-click and select **Run As → Java Application**.
8. Enter a sample account number and PIN.
9. Use the dashboard to perform banking operations.

## 9. Multithreading and Data Integrity

The application uses JavaFX `Task` and background threads for database operations.

Login, deposits, withdrawals, balance refresh, and transaction history retrieval are performed outside the JavaFX Application Thread.

The JavaFX interface is updated on the JavaFX Application Thread after background tasks complete.

For deposits and withdrawals, the application uses:

- JDBC transactions.
- PreparedStatement.
- `SELECT ... FOR UPDATE`.
- Commit and rollback.

The withdrawal operation locks the selected account row while checking and updating its balance. This prevents simultaneous withdrawal operations from using the same outdated balance.

If a transaction fails, the application rolls back the database changes to maintain data consistency.

## 10. Concurrent Withdrawal Testing

The project includes a separate `ConcurrencyTest.java` class.

This test creates two Java threads that attempt to withdraw money from the same account at nearly the same time.

The test demonstrates:

- Simultaneous withdrawal attempts.
- Database row locking.
- Successful and rejected withdrawals.
- Prevention of account overdrafts.

To run the test, open `application.ConcurrencyTest.java` in Eclipse and select **Run As → Java Application**.

The console displays the withdrawal attempts and their results.

The test uses the account balance available in the database at the time it runs. Reset the test account balance before repeating the demonstration if necessary.

## 11. Testing

The application supports testing of:

- Valid and invalid login credentials.
- Successful deposits.
- Successful withdrawals.
- Insufficient balance.
- Invalid transaction amounts.
- Balance refresh.
- Transaction history.
- Concurrent withdrawal operations.

Screenshots of the application and testing results are included in the `screenshots` folder.

## 12. Project Documentation

The project includes:

- `README.md`: Project overview, configuration, and setup instructions.
- `database/campus_atm_db.sql`: Database creation script and sample accounts.
- `Multithreading_Explanation.docx`: Explanation of background processing, JavaFX Task, JDBC, database transactions, and concurrent withdrawal testing.
- `screenshots/`: Screenshots demonstrating the application and testing results.

## 13. Developer

Project: Campus Bank – ATM Banking Simulator

Course Assignment: JavaFX, Multithreading, JDBC, and MySQL