import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

public class TransactionDAO {

    // Display all transactions
    public void displayAllTransactions() {

        String sql = "SELECT * FROM transactions ORDER BY transaction_date DESC";

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {

            System.out.println("\n===== FINGUARD TRANSACTION HISTORY =====");

            while (rs.next()) {

                System.out.println("Transaction ID: " + rs.getInt("transaction_id"));
                System.out.println("From Account ID: " + rs.getObject("from_account_id"));
                System.out.println("To Account ID: " + rs.getObject("to_account_id"));
                System.out.println("Transaction Type: " + rs.getString("transaction_type"));
                System.out.println("Amount: Rs. " + rs.getDouble("amount"));
                System.out.println("Status: " + rs.getString("status"));
                System.out.println("Date: " + rs.getTimestamp("transaction_date"));

                System.out.println("--------------------------------");
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving transactions!");
            e.printStackTrace();
        }
    }


    // Display transactions of a particular account
    public void displayAccountTransactions(int accountId) {

        String sql = "SELECT * FROM transactions " +
                     "WHERE from_account_id = ? OR to_account_id = ? " +
                     "ORDER BY transaction_date DESC";

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setInt(1, accountId);
            ps.setInt(2, accountId);

            try (ResultSet rs = ps.executeQuery()) {

                System.out.println("\n===== ACCOUNT TRANSACTION HISTORY =====");

                while (rs.next()) {

                    System.out.println("Transaction ID: " + rs.getInt("transaction_id"));
                    System.out.println("Type: " + rs.getString("transaction_type"));
                    System.out.println("Amount: Rs. " + rs.getDouble("amount"));
                    System.out.println("Status: " + rs.getString("status"));
                    System.out.println("Date: " + rs.getTimestamp("transaction_date"));

                    System.out.println("--------------------------------");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving account transactions!");
            e.printStackTrace();
        }
    }


    // Retrieve all transactions and store them in an ArrayList
    public ArrayList<Transaction> getAllTransactions() {

        ArrayList<Transaction> transactions = new ArrayList<>();

        String sql = "SELECT * FROM transactions ORDER BY transaction_date DESC";

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {

                Transaction transaction = new Transaction(
                        rs.getInt("transaction_id"),
                        (Integer) rs.getObject("from_account_id"),
                        (Integer) rs.getObject("to_account_id"),
                        rs.getString("transaction_type"),
                        rs.getDouble("amount"),
                        rs.getString("status"),
                        rs.getTimestamp("transaction_date").toString()
                );

                transactions.add(transaction);
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving transactions!");
            e.printStackTrace();
        }

        return transactions;
    }


// Export all transactions to a CSV file
public void exportTransactionsToCSV() {

    ArrayList<Transaction> transactions = getAllTransactions();

    String fileName = "TransactionHistory.csv";

    try (
        BufferedWriter writer = new BufferedWriter(
                new FileWriter(fileName)
        )
    ) {

        // Write CSV column headings
        writer.write("Transaction ID,From Account ID,To Account ID,Transaction Type,Amount,Status,Date");
        writer.newLine();

        // Write transaction records
        for (Transaction t : transactions) {

            writer.write(
                t.getTransactionId() + "," +
                t.getFromAccountId() + "," +
                t.getToAccountId() + "," +
                t.getTransactionType() + "," +
                t.getAmount() + "," +
                t.getStatus() + "," +
                t.getTransactionDate()
            );

            writer.newLine();
        }

        System.out.println("Transaction history exported successfully!");
        System.out.println("File created: " + fileName);

    } catch (IOException e) {

        System.out.println("Error exporting transactions!");
        e.printStackTrace();
    }
}

}