
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class BankingTaskManager {

    private AccountDAO accountDAO;

    public BankingTaskManager(AccountDAO accountDAO) {
        this.accountDAO = accountDAO;
    }

    // Execute multiple banking operations concurrently
    public void executeConcurrentOperations(Scanner sc) {

        System.out.println("\n===== CONCURRENT BANKING OPERATIONS =====");

        System.out.print("How many operations do you want to perform? ");
        int numberOfOperations = sc.nextInt();
        sc.nextLine();

        if (numberOfOperations <= 0) {
            System.out.println("Please enter a valid number!");
            return;
        }

        List<Runnable> tasks = new ArrayList<>();

        // Collect all operations before starting threads
        for (int i = 1; i <= numberOfOperations; i++) {

            System.out.println("\n--- Operation " + i + " ---");
            System.out.println("1. Deposit");
            System.out.println("2. Withdraw");
            System.out.println("3. Transfer");
            System.out.print("Choose operation: ");

            int choice = sc.nextInt();
            sc.nextLine();

            if (choice == 1) {

                System.out.print("Enter Account Number: ");
                String accountNumber = sc.nextLine();

                System.out.print("Enter Deposit Amount: ");
                double amount = sc.nextDouble();
                sc.nextLine();

                tasks.add(() -> {
                    System.out.println(
                        Thread.currentThread().getName()
                        + " processing deposit..."
                    );

                    accountDAO.depositMoney(accountNumber, amount);
                });

            } else if (choice == 2) {

                System.out.print("Enter Account Number: ");
                String accountNumber = sc.nextLine();

                System.out.print("Enter Withdrawal Amount: ");
                double amount = sc.nextDouble();
                sc.nextLine();

                tasks.add(() -> {
                    System.out.println(
                        Thread.currentThread().getName()
                        + " processing withdrawal..."
                    );

                    accountDAO.withdrawMoney(accountNumber, amount);
                });

            } else if (choice == 3) {

                System.out.print("Enter Sender Account Number: ");
                String senderAccount = sc.nextLine();

                System.out.print("Enter Receiver Account Number: ");
                String receiverAccount = sc.nextLine();

                System.out.print("Enter Transfer Amount: ");
                double amount = sc.nextDouble();
                sc.nextLine();

                tasks.add(() -> {
                    System.out.println(
                        Thread.currentThread().getName()
                        + " processing transfer..."
                    );

                    accountDAO.transferMoney(
                        senderAccount,
                        receiverAccount,
                        amount
                    );
                });

            } else {

                System.out.println("Invalid operation!");
            }
        }

        if (tasks.isEmpty()) {
            System.out.println("No valid operations to execute.");
            return;
        }

        // Create a thread pool with 3 worker threads
        ExecutorService executor =
                Executors.newFixedThreadPool(3);

        List<Future<?>> results = new ArrayList<>();

        System.out.println("\n===== STARTING CONCURRENT EXECUTION =====");

        try {

            // Submit all operations to the thread pool
            for (Runnable task : tasks) {
                results.add(executor.submit(task));
            }

            // Wait for all operations to finish
            for (Future<?> result : results) {
                result.get();
            }

            System.out.println(
                "\nAll submitted banking operations have finished."
            );

        } catch (InterruptedException e) {

            System.out.println("Execution interrupted!");
            Thread.currentThread().interrupt();

        } catch (Exception e) {

            System.out.println("Error during concurrent execution!");
            e.printStackTrace();

        } finally {

            executor.shutdown();
        }
    }
}
