
import java.util.Scanner;

public class Main {

    static Scanner sc = new Scanner(System.in);

    static CustomerDAO customerDAO = new CustomerDAO();
    static AccountDAO accountDAO = new AccountDAO();
    static TransactionDAO transactionDAO = new TransactionDAO();
    static FraudDAO fraudDAO = new FraudDAO();
    static ReportsDAO reportsDAO = new ReportsDAO();

    // Main menu
    public static void main(String[] args) {

        int choice;

        do {
            System.out.println("\n===== FINGUARD =====");
            System.out.println("1. Customer Management");
            System.out.println("2. Account Management");
            System.out.println("3. Banking Operations");
            System.out.println("4. Transaction History");
            System.out.println("5. Fraud Alerts");
            System.out.println("6. Reports");
            System.out.println("7. Exit");
            System.out.print("Enter your choice: ");

            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                case 1:
                    customerMenu();
                    break;

                case 2:
                    accountMenu();
                    break;

                case 3:
                    bankingMenu();
                    break;

                case 4:
                    transactionMenu();
                    break;

                case 5:
                    fraudMenu();
                    break;

                case 6:
                    reportsMenu();
                    break;

                case 7:
                    System.out.println("Thank you for using FinGuard!");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 7);
    }

    // Customer Management Menu
    public static void customerMenu() {

        int choice;

        do {
            System.out.println("\n===== CUSTOMER MANAGEMENT =====");
            System.out.println("1. Register Customer");
            System.out.println("2. Display All Customers");
            System.out.println("3. Search Customer");
            System.out.println("4. Update Customer Address");
            System.out.println("5. Delete Customer");
            System.out.println("6. Back");
            System.out.print("Enter your choice: ");

            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                case 1:
                    System.out.print("Enter First Name: ");
                    String firstName = sc.nextLine();

                    System.out.print("Enter Last Name: ");
                    String lastName = sc.nextLine();

                    System.out.print("Enter Email: ");
                    String email = sc.nextLine();

                    System.out.print("Enter Phone: ");
                    String phone = sc.nextLine();

                    System.out.print("Enter Address: ");
                    String address = sc.nextLine();

                    customerDAO.registerCustomer(
                            firstName, lastName, email, phone, address
                    );
                    break;

                case 2:
                    customerDAO.displayAllCustomers();
                    break;

                case 3:
                    System.out.print("Enter Customer ID: ");
                    int customerId = sc.nextInt();
                    sc.nextLine();

                    Customer customer =
                            customerDAO.searchCustomerById(customerId);

                    if (customer != null) {

                        System.out.println("\n===== CUSTOMER DETAILS =====");
                        System.out.println("Customer ID: " + customer.getCustomerId());
                        System.out.println("First Name: " + customer.getFirstName());
                        System.out.println("Last Name: " + customer.getLastName());
                        System.out.println("Email: " + customer.getEmail());
                        System.out.println("Phone: " + customer.getPhone());
                        System.out.println("Address: " + customer.getAddress());
                        System.out.println("===========================");

                    } else {
                        System.out.println("Customer not found!");
                    }
                    break;

                case 4:
                    System.out.print("Enter Customer ID: ");
                    int updateId = sc.nextInt();
                    sc.nextLine();

                    System.out.print("Enter New Address: ");
                    String newAddress = sc.nextLine();

                    customerDAO.updateCustomerAddress(updateId, newAddress);
                    break;

                case 5:
                    System.out.print("Enter Customer ID: ");
                    int deleteId = sc.nextInt();
                    sc.nextLine();

                    customerDAO.deleteCustomer(deleteId);
                    break;

                case 6:
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 6);
    }

    // Account Management Menu
    public static void accountMenu() {

        int choice;

        do {
            System.out.println("\n===== ACCOUNT MANAGEMENT =====");
            System.out.println("1. Create Account");
            System.out.println("2. Display All Accounts");
            System.out.println("3. Search Account");
            System.out.println("4. Check Balance");
            System.out.println("5. Create Joint Account");
            System.out.println("6. Back");
            System.out.print("Enter your choice: ");

            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                case 1:
                    System.out.print("Enter Customer ID: ");
                    int customerId = sc.nextInt();
                    sc.nextLine();

                    System.out.print("Enter Account Number: ");
                    String accountNumber = sc.nextLine();

                    System.out.print("Enter Account Type: ");
                    String accountType = sc.nextLine();

                    System.out.print("Enter Initial Balance: ");
                    double balance = sc.nextDouble();
                    sc.nextLine();

                    Account account = new Account(
                            0, customerId, accountNumber,
                            accountType, balance, "ACTIVE"
                    );

                    accountDAO.createAccount(account);
                    break;

                case 2:
                    accountDAO.displayAllAccounts();
                    break;

                case 3:
                    System.out.print("Enter Account Number: ");
                    String searchNumber = sc.nextLine();

                    Account searchedAccount =
                            accountDAO.searchAccountByNumber(searchNumber);

                    if (searchedAccount != null) {

                        System.out.println("\nAccount Found!");

                        System.out.println("Account ID: "
                                + searchedAccount.getAccountId());
                        System.out.println("Account Number: "
                                + searchedAccount.getAccountNumber());
                        System.out.println("Account Type: "
                                + searchedAccount.getAccountType());
                        System.out.println("Balance: "
                                + searchedAccount.getBalance());
                        System.out.println("Status: "
                                + searchedAccount.getStatus());

                        accountDAO.displayAccountHolders(
                                searchedAccount.getAccountId()
                        );

                    } else {
                        System.out.println("Account not found!");
                    }

                    break;

                case 4:
                    System.out.print("Enter Account Number: ");
                    String balanceAccount = sc.nextLine();

                    accountDAO.checkBalance(balanceAccount);
                    break;

                case 5:
                    System.out.println("\n===== CREATE JOINT ACCOUNT =====");

                    System.out.print("Enter First Customer ID: ");
                    int customerId1 = sc.nextInt();
                    sc.nextLine();

                    System.out.print("Enter Second Customer ID: ");
                    int customerId2 = sc.nextInt();
                    sc.nextLine();

                    System.out.print("Enter Account Number: ");
                    String jointAccountNumber = sc.nextLine();

                    System.out.print("Enter Account Type (SAVINGS/CURRENT): ");
                    String jointAccountType = sc.nextLine().toUpperCase();

                    System.out.print("Enter Initial Balance: ");
                    double jointBalance = sc.nextDouble();
                    sc.nextLine();

                    accountDAO.createJointAccount(
                            customerId1,
                            customerId2,
                            jointAccountNumber,
                            jointAccountType,
                            jointBalance
                    );
                    break;

                case 6:
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 6);
    }

    // Banking Operations Menu
    public static void bankingMenu() {

        int choice;

        do {
            System.out.println("\n===== BANKING OPERATIONS =====");
            System.out.println("1. Deposit Money");
            System.out.println("2. Withdraw Money");
            System.out.println("3. Transfer Money");
            System.out.println("4. Concurrent Banking Operations");
            System.out.println("5. Back");
            System.out.print("Enter your choice: ");

            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                case 1:
                    System.out.print("Enter Account Number: ");
                    String depositAccount = sc.nextLine();

                    System.out.print("Enter Deposit Amount: ");
                    double depositAmount = sc.nextDouble();
                    sc.nextLine();

                    accountDAO.depositMoney(depositAccount, depositAmount);
                    break;

                case 2:
                    System.out.print("Enter Account Number: ");
                    String withdrawAccount = sc.nextLine();

                    System.out.print("Enter Withdrawal Amount: ");
                    double withdrawAmount = sc.nextDouble();
                    sc.nextLine();

                    accountDAO.withdrawMoney(withdrawAccount, withdrawAmount);
                    break;

                case 3:
                    System.out.print("Enter Sender Account Number: ");
                    String senderAccount = sc.nextLine();

                    System.out.print("Enter Receiver Account Number: ");
                    String receiverAccount = sc.nextLine();

                    System.out.print("Enter Transfer Amount: ");
                    double transferAmount = sc.nextDouble();
                    sc.nextLine();

                    accountDAO.transferMoney(
                            senderAccount,
                            receiverAccount,
                            transferAmount
                    );
                    break;

                case 4:
                    BankingTaskManager taskManager =
                            new BankingTaskManager(accountDAO);

                    taskManager.executeConcurrentOperations(sc);
                    break;

                case 5:
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 5);
    }

    // Transaction History Menu
    public static void transactionMenu() {

        int choice;

        do {
            System.out.println("\n===== TRANSACTION HISTORY =====");
            System.out.println("1. Display All Transactions");
            System.out.println("2. Display Account Transactions");
            System.out.println("3. Export Transaction History to CSV");
            System.out.println("4. Back");
            System.out.print("Enter your choice: ");

            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                case 1:
                    transactionDAO.displayAllTransactions();
                    break;

                case 2:
                    System.out.print("Enter Account ID: ");
                    int accountId = sc.nextInt();
                    sc.nextLine();

                    transactionDAO.displayAccountTransactions(accountId);
                    break;

                case 3:
                    transactionDAO.exportTransactionsToCSV();
                    break;

                case 4:
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 4);
    }

    // Fraud Alerts Menu
    public static void fraudMenu() {

        int choice;

        do {
            System.out.println("\n===== FRAUD ALERTS =====");
            System.out.println("1. Display All Fraud Alerts");
            System.out.println("2. Back");
            System.out.print("Enter your choice: ");

            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                case 1:
                    fraudDAO.displayFraudAlerts();
                    break;

                case 2:
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 2);
    }

    // Reports Menu
    public static void reportsMenu() {

        int choice;

        do {
            System.out.println("\n===== REPORTS =====");
            System.out.println("1. Display System Reports");
            System.out.println("2. Back");
            System.out.print("Enter your choice: ");

            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                case 1:
                    reportsDAO.displayReports();
                    break;

                case 2:
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 2);
    }
}
