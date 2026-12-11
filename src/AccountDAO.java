import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AccountDAO {

    // Create a bank account
    public void createAccount(Account account) {

        String sql = "INSERT INTO accounts "
                   + "(customer_id, account_number, account_type, balance, status) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setInt(1, account.getCustomerId());
            ps.setString(2, account.getAccountNumber());
            ps.setString(3, account.getAccountType());
            ps.setDouble(4, account.getBalance());
            ps.setString(5, account.getStatus());

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Bank account created successfully!");
            }

        } catch (SQLException e) {
            System.out.println("Account creation failed!");
            e.printStackTrace();
        }
    }
    
public void createJointAccount(int customerId1, int customerId2,
                               String accountNumber, String accountType,
                               double balance) {

    if (customerId1 == customerId2) {
        System.out.println("Please enter two different customer IDs!");
        return;
    }

    if (balance < 0) {
        System.out.println("Initial balance cannot be negative!");
        return;
    }

    String accountSql = "INSERT INTO accounts "
            + "(customer_id, account_number, account_type, balance, status) "
            + "VALUES (?, ?, ?, ?, 'ACTIVE')";

    String holderSql = "INSERT INTO account_holders "
            + "(account_id, customer_id) VALUES (?, ?)";

    try (Connection con = DBConnection.getConnection()) {

        con.setAutoCommit(false);

        try {
            int accountId;

            // Step 1: Create the joint account
            try (PreparedStatement ps = con.prepareStatement(
                    accountSql, PreparedStatement.RETURN_GENERATED_KEYS)) {

                ps.setInt(1, customerId1);
                ps.setString(2, accountNumber);
                ps.setString(3, accountType);
                ps.setDouble(4, balance);

                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        accountId = rs.getInt(1);
                    } else {
                        throw new SQLException("Account ID not generated!");
                    }
                }
            }

            // Step 2: Link both customers to the account
            try (PreparedStatement ps = con.prepareStatement(holderSql)) {

                ps.setInt(1, accountId);
                ps.setInt(2, customerId1);
                ps.addBatch();

                ps.setInt(1, accountId);
                ps.setInt(2, customerId2);
                ps.addBatch();

                ps.executeBatch();
            }

            // Step 3: Save all changes
            con.commit();

            System.out.println("Joint account created successfully!");
            System.out.println("Account ID: " + accountId);
            System.out.println("Account Number: " + accountNumber);
            System.out.println("Joint Holders: " + customerId1
                    + " and " + customerId2);

        } catch (SQLException e) {
            con.rollback();
            System.out.println("Joint account creation failed. Changes rolled back!");
            e.printStackTrace();
        }

    } catch (SQLException e) {
        System.out.println("Database error!");
        e.printStackTrace();
    }
}

    // Display all bank accounts
    
public void displayAllAccounts() {

    String sql = "SELECT a.*, " +
                 "COALESCE(ah.customer_id, a.customer_id) AS holder_id, " +
                 "c.first_name, c.last_name " +
                 "FROM accounts a " +
                 "LEFT JOIN account_holders ah " +
                 "ON a.account_id = ah.account_id " +
                 "LEFT JOIN customers c " +
                 "ON c.customer_id = COALESCE(ah.customer_id, a.customer_id)";

    try (
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()
    ) {

        System.out.println("\n===== FINGUARD BANK ACCOUNTS =====");

        while (rs.next()) {

            System.out.println("Account ID: " + rs.getInt("account_id"));
            System.out.println("Account Number: " + rs.getString("account_number"));
            System.out.println("Account Type: " + rs.getString("account_type"));
            System.out.println("Balance: " + rs.getDouble("balance"));
            System.out.println("Status: " + rs.getString("status"));

            System.out.println("Account Holder ID: " + rs.getInt("holder_id"));
            System.out.println("Account Holder Name: " +
                    rs.getString("first_name") + " " +
                    rs.getString("last_name"));

            System.out.println("--------------------------");
        }

    } catch (SQLException e) {
        System.out.println("Error retrieving accounts!");
        e.printStackTrace();
    }
}

    // Search account using account number
    public Account searchAccountByNumber(String accountNumber) {

        String sql = "SELECT * FROM accounts WHERE account_number = ?";

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setString(1, accountNumber);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    Account account = new Account(
                            rs.getInt("account_id"),
                            rs.getInt("customer_id"),
                            rs.getString("account_number"),
                            rs.getString("account_type"),
                            rs.getDouble("balance"),
                            rs.getString("status")
                    );

                    return account;
                }
            }

        } catch (SQLException e) {
            System.out.println("Error searching account!");
            e.printStackTrace();
        }

        return null;
    }


public void displayAccountHolders(int accountId) {

    String sql = "SELECT c.customer_id, c.first_name, c.last_name " +
                 "FROM account_holders ah " +
                 "JOIN customers c ON ah.customer_id = c.customer_id " +
                 "WHERE ah.account_id = ?";

    try (
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql)
    ) {

        ps.setInt(1, accountId);

        try (ResultSet rs = ps.executeQuery()) {

            System.out.println("\n===== ACCOUNT HOLDERS =====");

            while (rs.next()) {
                System.out.println("Customer ID: " +
                        rs.getInt("customer_id"));

                System.out.println("Name: " +
                        rs.getString("first_name") + " " +
                        rs.getString("last_name"));

                System.out.println("--------------------------");
            }
        }

    } catch (SQLException e) {
        System.out.println("Error retrieving account holders!");
        e.printStackTrace();
    }
}


    // Check account balance
    public void checkBalance(String accountNumber) {

        String sql = "SELECT balance FROM accounts WHERE account_number = ?";

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setString(1, accountNumber);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    double balance = rs.getDouble("balance");

                    System.out.println("Account Number: " + accountNumber);
                    System.out.println("Available Balance: Rs. " + balance);

                } else {
                    System.out.println("Account not found!");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error checking balance!");
            e.printStackTrace();
        }
    }

    // Deposit money into an account
    public void depositMoney(String accountNumber, double amount) {

        // Check if the amount is valid
        if (amount <= 0) {
            System.out.println("Deposit amount must be greater than zero!");
            return;
        }

        String updateSql = "UPDATE accounts SET balance = balance + ? "
                         + "WHERE account_number = ? AND status = 'ACTIVE'";

        String searchSql = "SELECT account_id FROM accounts WHERE account_number = ?";

        String insertSql = "INSERT INTO transactions "
                         + "(from_account_id, to_account_id, transaction_type, amount, status) "
                         + "VALUES (NULL, ?, 'DEPOSIT', ?, 'SUCCESS')";

        try (Connection con = DBConnection.getConnection()) {

            // Start transaction
            con.setAutoCommit(false);

            try {

                // Step 1: Update account balance
                try (PreparedStatement updatePs = con.prepareStatement(updateSql)) {

                    updatePs.setDouble(1, amount);
                    updatePs.setString(2, accountNumber);

                    int rows = updatePs.executeUpdate();

                    if (rows == 0) {
                        throw new SQLException("Account not found or inactive!");
                    }
                }

                // Step 2: Find account ID
                int accountId;

                try (PreparedStatement searchPs = con.prepareStatement(searchSql)) {

                    searchPs.setString(1, accountNumber);

                    try (ResultSet rs = searchPs.executeQuery()) {

                        if (rs.next()) {
                            accountId = rs.getInt("account_id");
                        } else {
                            throw new SQLException("Account not found!");
                        }
                    }
                }

                // Step 3: Insert transaction
                int transactionId;

                try (
                    PreparedStatement insertPs = con.prepareStatement(
                            insertSql,
                            PreparedStatement.RETURN_GENERATED_KEYS
                    )
                ) {

                    insertPs.setInt(1, accountId);
                    insertPs.setDouble(2, amount);

                    insertPs.executeUpdate();

                    // Get the generated transaction ID
                    try (ResultSet keys = insertPs.getGeneratedKeys()) {

                        if (keys.next()) {
                            transactionId = keys.getInt(1);
                        } else {
                            throw new SQLException("Transaction ID not generated!");
                        }
                    }
                }

                // Step 4: Check for fraud
                FraudDAO fraudDAO = new FraudDAO();

                fraudDAO.checkFraud(
                        con,
                        transactionId,
                        accountId,
                        amount
                );

                // Step 5: Save all changes
                con.commit();

                System.out.println("Deposit successful!");
                System.out.println("Deposited Amount: Rs. " + amount);

            } catch (SQLException e) {

                // Undo changes if something goes wrong
                con.rollback();

                System.out.println("Deposit failed. Changes rolled back!");
                e.printStackTrace();
            }

        } catch (SQLException e) {
            System.out.println("Database error!");
            e.printStackTrace();
        }
    }

    // Withdraw money from an account
    public void withdrawMoney(String accountNumber, double amount) {

        // Check if the amount is valid
        if (amount <= 0) {
            System.out.println("Withdrawal amount must be greater than zero!");
            return;
        }

        String updateSql = "UPDATE accounts SET balance = balance - ? "
                         + "WHERE account_number = ? AND status = 'ACTIVE' "
                         + "AND balance >= ?";

        String searchSql = "SELECT account_id FROM accounts WHERE account_number = ?";

        String insertSql = "INSERT INTO transactions "
                         + "(from_account_id, to_account_id, transaction_type, amount, status) "
                         + "VALUES (?, NULL, 'WITHDRAWAL', ?, 'SUCCESS')";

        try (Connection con = DBConnection.getConnection()) {

            // Start transaction
            con.setAutoCommit(false);

            try {

                // Step 1: Deduct money from account
                try (PreparedStatement updatePs = con.prepareStatement(updateSql)) {

                    updatePs.setDouble(1, amount);
                    updatePs.setString(2, accountNumber);
                    updatePs.setDouble(3, amount);

                    int rows = updatePs.executeUpdate();

                    if (rows == 0) {
                        throw new SQLException(
                                "Account not found, inactive, or insufficient balance!"
                        );
                    }
                }

                // Step 2: Find account ID
                int accountId;

                try (PreparedStatement searchPs = con.prepareStatement(searchSql)) {

                    searchPs.setString(1, accountNumber);

                    try (ResultSet rs = searchPs.executeQuery()) {

                        if (rs.next()) {
                            accountId = rs.getInt("account_id");
                        } else {
                            throw new SQLException("Account not found!");
                        }
                    }
                }

                // Step 3: Insert transaction
                int transactionId;

                try (
                    PreparedStatement insertPs = con.prepareStatement(
                            insertSql,
                            PreparedStatement.RETURN_GENERATED_KEYS
                    )
                ) {

                    insertPs.setInt(1, accountId);
                    insertPs.setDouble(2, amount);

                    insertPs.executeUpdate();

                    // Get the generated transaction ID
                    try (ResultSet keys = insertPs.getGeneratedKeys()) {

                        if (keys.next()) {
                            transactionId = keys.getInt(1);
                        } else {
                            throw new SQLException("Transaction ID not generated!");
                        }
                    }
                }

                // Step 4: Check for fraud
                FraudDAO fraudDAO = new FraudDAO();

                fraudDAO.checkFraud(
                        con,
                        transactionId,
                        accountId,
                        amount
                );

                // Step 5: Save all changes
                con.commit();

                System.out.println("Withdrawal successful!");
                System.out.println("Withdrawn Amount: Rs. " + amount);

            } catch (SQLException e) {

                // Undo changes if something goes wrong
                con.rollback();

                System.out.println("Withdrawal failed. Changes rolled back!");
                e.printStackTrace();
            }

        } catch (SQLException e) {
            System.out.println("Database error!");
            e.printStackTrace();
        }
    }

    // Transfer money between two accounts
    public void transferMoney(String senderAccount,
                             String receiverAccount,
                             double amount) {

        // Check if the amount is valid
        if (amount <= 0) {
            System.out.println("Transfer amount must be greater than zero!");
            return;
        }

        // Prevent transfer to the same account
        if (senderAccount.equals(receiverAccount)) {
            System.out.println("Cannot transfer to the same account!");
            return;
        }

        String updateSender = "UPDATE accounts SET balance = balance - ? "
                           + "WHERE account_number = ? AND status = 'ACTIVE' "
                           + "AND balance >= ?";

        String updateReceiver = "UPDATE accounts SET balance = balance + ? "
                              + "WHERE account_number = ? AND status = 'ACTIVE'";

        String insertTransaction = "INSERT INTO transactions "
                                 + "(from_account_id, to_account_id, transaction_type, amount, status) "
                                 + "VALUES (?, ?, 'TRANSFER', ?, 'SUCCESS')";

        try (Connection con = DBConnection.getConnection()) {

            // Start transaction
            con.setAutoCommit(false);

            try {

                int senderId;
                int receiverId;

                String searchSql = "SELECT account_id FROM accounts "
                                 + "WHERE account_number = ? AND status = 'ACTIVE'";

                // Step 1: Find sender account
                try (PreparedStatement ps = con.prepareStatement(searchSql)) {

                    ps.setString(1, senderAccount);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {
                            senderId = rs.getInt("account_id");
                        } else {
                            throw new SQLException("Sender account not found or inactive!");
                        }
                    }
                }

                // Step 2: Find receiver account
                try (PreparedStatement ps = con.prepareStatement(searchSql)) {

                    ps.setString(1, receiverAccount);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {
                            receiverId = rs.getInt("account_id");
                        } else {
                            throw new SQLException("Receiver account not found or inactive!");
                        }
                    }
                }

                // Step 3: Deduct money from sender
                try (PreparedStatement ps = con.prepareStatement(updateSender)) {

                    ps.setDouble(1, amount);
                    ps.setString(2, senderAccount);
                    ps.setDouble(3, amount);

                    int rows = ps.executeUpdate();

                    if (rows == 0) {
                        throw new SQLException("Insufficient balance!");
                    }
                }

                // Step 4: Add money to receiver
                try (PreparedStatement ps = con.prepareStatement(updateReceiver)) {

                    ps.setDouble(1, amount);
                    ps.setString(2, receiverAccount);

                    int rows = ps.executeUpdate();

                    if (rows == 0) {
                        throw new SQLException("Receiver account unavailable!");
                    }
                }

                // Step 5: Insert transaction
                int transactionId;

                try (
                    PreparedStatement ps = con.prepareStatement(
                            insertTransaction,
                            PreparedStatement.RETURN_GENERATED_KEYS
                    )
                ) {

                    ps.setInt(1, senderId);
                    ps.setInt(2, receiverId);
                    ps.setDouble(3, amount);

                    ps.executeUpdate();

                    // Get the generated transaction ID
                    try (ResultSet keys = ps.getGeneratedKeys()) {

                        if (keys.next()) {
                            transactionId = keys.getInt(1);
                        } else {
                            throw new SQLException("Transaction ID not generated!");
                        }
                    }
                }

                // Step 6: Check for fraud
                FraudDAO fraudDAO = new FraudDAO();

                fraudDAO.checkFraud(
                        con,
                        transactionId,
                        senderId,
                        amount
                );

                // Step 7: Save all changes
                con.commit();

                System.out.println("Transfer successful!");
                System.out.println("Transferred Amount: Rs. " + amount);

            } catch (SQLException e) {

                // Undo all changes if something goes wrong
                con.rollback();

                System.out.println("Transfer failed. Changes rolled back!");
                System.out.println("Reason: " + e.getMessage());
            }

        } catch (SQLException e) {
            System.out.println("Database error!");
            e.printStackTrace();
        }
    }
}