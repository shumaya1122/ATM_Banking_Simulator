
package application;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;

import com.sj.week12.service.AtmService;

public class ConcurrencyTest {

    // This is the starting point of the concurrency test.
    public static void main(String[] args) {

        // Account ID used for both withdrawal requests.
        int accountId = 1;

        // Each thread will try to withdraw $700.00.
        BigDecimal withdrawalAmount = new BigDecimal("700.00");

        // Create the ATM service to perform withdrawals.
        AtmService atmService = new AtmService();

        // Create a signal that keeps both threads waiting until released.
        CountDownLatch startSignal = new CountDownLatch(1);

        // Define the task that each thread will perform.
        Runnable withdrawalTask = () -> {

            try {

                // Show that this thread is ready to start.
                System.out.println(
                    Thread.currentThread().getName()
                    + " is ready."
                );

                // Wait until the main thread releases the start signal.
                startSignal.await();

                // Show the withdrawal attempt in the console.
                System.out.println(
                    Thread.currentThread().getName()
                    + " attempting withdrawal: $"
                    + withdrawalAmount
                );

                // Try to withdraw money from the account.
                BigDecimal newBalance = atmService.withdraw(
                    accountId,
                    withdrawalAmount
                );

                // Show the new balance if the withdrawal is successful.
                System.out.println(
                    Thread.currentThread().getName()
                    + " SUCCESS! New balance: $"
                    + newBalance
                );

            } catch (Exception e) {

                // Show the error if the withdrawal fails.
                System.out.println(
                    Thread.currentThread().getName()
                    + " FAILED: "
                    + e.getMessage()
                );
            }
        };

        // Create the first withdrawal thread.
        Thread thread1 = new Thread(
            withdrawalTask,
            "Thread-1"
        );

        // Create the second withdrawal thread.
        Thread thread2 = new Thread(
            withdrawalTask,
            "Thread-2"
        );

        // Start both threads.
        thread1.start();
        thread2.start();

        // Release the waiting threads so they can start together.
        startSignal.countDown();

        try {

            // Wait for both threads to finish their work.
            thread1.join();
            thread2.join();

        } catch (InterruptedException e) {

            // Restore the interrupted status of the current thread.
            Thread.currentThread().interrupt();

            System.out.println("Test interrupted.");
        }

        // Display a message when the concurrency test is finished.
        System.out.println(
            "Concurrent withdrawal test completed."
        );
    }
}
