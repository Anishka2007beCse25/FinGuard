public class ConcurrentBankingDemo {
    // Shared bank account
    static class SharedBankAccount {
        private int balance = 50000;
        // Synchronized method
        public synchronized void withdraw(int amount) {
            System.out.println(
                Thread.currentThread().getName()
                + " is trying to withdraw Rs. " + amount
            );
            if (balance >= amount) {
                balance = balance - amount;
                System.out.println(
                    Thread.currentThread().getName()
                    + " successfully withdrew Rs. " + amount
                );
                System.out.println("Remaining Balance: Rs. " + balance);
            } else {
                System.out.println(
                    Thread.currentThread().getName()
                    + ": Insufficient balance!"
                );
            }
        }
        public int getBalance() {
            return balance;
        }
    }
    public static void main(String[] args) {
        // Create one shared account
        SharedBankAccount account = new SharedBankAccount();
        // Create two threads
        Thread t1 = new Thread(() -> {
            account.withdraw(10000);
        }, "Customer 1");
        Thread t2 = new Thread(() -> {
            account.withdraw(15000);
        }, "Customer 2");
        // Start both threads
        t1.start();
        t2.start();
        // Wait for both threads to finish
        try {
            t1.join();
            t2.join();
        } catch (InterruptedException e) {
            System.out.println("Thread interrupted!");
            Thread.currentThread().interrupt();
       }
        System.out.println("\n===== FINAL ACCOUNT DETAILS =====");
        System.out.println("Final Balance: Rs. " + account.getBalance());
    }
}