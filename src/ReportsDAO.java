
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ReportsDAO {

    // Display overall project reports
    public void displayReports() {

        String sql = "SELECT " +
                     "(SELECT COUNT(*) FROM customers) AS total_customers, " +
                     "(SELECT COUNT(*) FROM accounts) AS total_accounts, " +
                     "(SELECT COALESCE(SUM(balance), 0) FROM accounts) AS total_balance, " +
                     "(SELECT COUNT(*) FROM transactions) AS total_transactions, " +
                     "(SELECT COUNT(*) FROM transactions WHERE status = 'SUCCESS') AS successful_transactions, " +
                     "(SELECT COUNT(*) FROM transactions WHERE status = 'FAILED') AS failed_transactions, " +
                     "(SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE status = 'SUCCESS') AS transaction_volume, " +
                     "(SELECT COUNT(*) FROM fraud_alerts) AS total_fraud_alerts, " +
                     "(SELECT COUNT(*) FROM fraud_alerts WHERE risk_level = 'HIGH') AS high_risk_alerts";

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {

            if (rs.next()) {

                System.out.println("\n=================================");
                System.out.println("       FINGUARD REPORTS");
                System.out.println("=================================");

                // Customer and account summary
                System.out.println("\n--- Customer & Account Summary ---");

                System.out.println("Total Customers: " +
                        rs.getInt("total_customers"));

                System.out.println("Total Accounts: " +
                        rs.getInt("total_accounts"));

                System.out.println("Total Account Balance: Rs. " +
                        rs.getDouble("total_balance"));

                // Transaction summary
                System.out.println("\n--- Transaction Summary ---");

                System.out.println("Total Transactions: " +
                        rs.getInt("total_transactions"));

                System.out.println("Successful Transactions: " +
                        rs.getInt("successful_transactions"));

                System.out.println("Failed Transactions: " +
                        rs.getInt("failed_transactions"));

                System.out.println("Total Transaction Volume: Rs. " +
                        rs.getDouble("transaction_volume"));

                // Fraud summary
                System.out.println("\n--- Fraud Summary ---");

                System.out.println("Total Fraud Alerts: " +
                        rs.getInt("total_fraud_alerts"));

                System.out.println("High Risk Alerts: " +
                        rs.getInt("high_risk_alerts"));

                System.out.println("\n=================================");
            }

        } catch (SQLException e) {

            System.out.println("Error generating reports!");
            e.printStackTrace();
        }
    }
}
