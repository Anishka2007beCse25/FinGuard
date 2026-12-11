import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class FraudDAO {

    // Check a transaction for possible fraud
    public void checkFraud(Connection con, int transactionId,
                           int accountId, double amount) throws SQLException {

        int riskScore = 0;

        ArrayList<Integer> triggeredRuleIds = new ArrayList<>();
        ArrayList<String> triggeredReasons = new ArrayList<>();
        ArrayList<Integer> triggeredPoints = new ArrayList<>();

        String sql = "SELECT * FROM fraud_rules WHERE is_active = 1";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                int ruleId = rs.getInt("rule_id");
                String ruleName = rs.getString("rule_name");
                double threshold = rs.getDouble("threshold_value");
                int riskPoints = rs.getInt("risk_points");

                boolean triggered = false;
                String reason = "";

                // Rule 1: High value transaction
                if (ruleName.equals("HIGH_VALUE_TRANSACTION")) {

                    if (amount >= threshold) {
                        triggered = true;
                        reason = "High value transaction detected";
                    }
                }

                // Rule 2: Rapid transactions
                else if (ruleName.equals("RAPID_TRANSACTIONS")) {

                    int recentTransactions =
                            getRecentTransactionCount(con, accountId);

                    if (recentTransactions >= threshold) {
                        triggered = true;
                        reason = "Multiple transactions within a short time";
                    }
                }

                // Rule 3: Unusual transaction amount
                else if (ruleName.equals("UNUSUAL_ACTIVITY")) {

                    double averageAmount =
                            getAverageTransactionAmount(con, accountId);

                    if (averageAmount > 0 &&
                        amount > averageAmount * threshold) {

                        triggered = true;
                        reason = "Transaction amount is unusually high compared to account activity";
                    }
                }

                // Store triggered rules
                if (triggered) {

                    riskScore += riskPoints;

                    triggeredRuleIds.add(ruleId);
                    triggeredReasons.add(reason);
                    triggeredPoints.add(riskPoints);
                }
            }
        }

        // Determine risk level
        String riskLevel;

        if (riskScore >= 60) {
            riskLevel = "HIGH";
        }
        else if (riskScore >= 30) {
            riskLevel = "MEDIUM";
        }
        else {
            riskLevel = "LOW";
        }

        // Save fraud alerts if any rule is triggered
        if (riskScore > 0) {

            for (int i = 0; i < triggeredRuleIds.size(); i++) {

                saveFraudAlert(
                        con,
                        transactionId,
                        triggeredRuleIds.get(i),
                        riskScore,
                        riskLevel,
                        triggeredReasons.get(i)
                );
            }

            // Display fraud information
            System.out.println("\n===== FRAUD ALERT =====");
            System.out.println("Risk Score: " + riskScore);
            System.out.println("Risk Level: " + riskLevel);

            System.out.println("\nTriggered Rules:");

            for (int i = 0; i < triggeredReasons.size(); i++) {

                System.out.println("- " + triggeredReasons.get(i));
                System.out.println("  Risk Points: " + triggeredPoints.get(i));
            }

            if (riskLevel.equals("HIGH")) {
                System.out.println("\nAction: Transaction flagged for review!");
            }
            else if (riskLevel.equals("MEDIUM")) {
                System.out.println("\nAction: Transaction requires monitoring!");
            }
        }
    }


    // Count transactions made in the last 10 minutes
    private int getRecentTransactionCount(Connection con, int accountId)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM transactions " +
                     "WHERE (from_account_id = ? OR to_account_id = ?) " +
                     "AND transaction_date >= NOW() - INTERVAL 10 MINUTE";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, accountId);
            ps.setInt(2, accountId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return 0;
    }


    // Calculate the average transaction amount of an account
    private double getAverageTransactionAmount(Connection con, int accountId)
            throws SQLException {

        String sql = "SELECT AVG(amount) FROM transactions " +
                     "WHERE (from_account_id = ? OR to_account_id = ?) " +
                     "AND status = 'SUCCESS'";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, accountId);
            ps.setInt(2, accountId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
        }

        return 0;
    }


    // Save a fraud alert in the database
    private void saveFraudAlert(Connection con, int transactionId,
                                int ruleId, int riskScore,
                                String riskLevel, String reason)
            throws SQLException {

        String sql = "INSERT INTO fraud_alerts " +
                     "(transaction_id, rule_id, risk_score, risk_level, alert_reason) " +
                     "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, transactionId);
            ps.setInt(2, ruleId);
            ps.setInt(3, riskScore);
            ps.setString(4, riskLevel);
            ps.setString(5, reason);

            ps.executeUpdate();
        }
    }


    // Display all fraud alerts
    public void displayFraudAlerts() {

        String sql = "SELECT * FROM fraud_alerts ORDER BY created_at DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n===== FRAUD ALERTS =====");

            boolean found = false;

            while (rs.next()) {

                found = true;

                System.out.println("\n----------------------------");

                System.out.println("Alert ID: " + rs.getInt("alert_id"));
                System.out.println("Transaction ID: " + rs.getInt("transaction_id"));
                System.out.println("Rule ID: " + rs.getInt("rule_id"));
                System.out.println("Risk Score: " + rs.getInt("risk_score"));
                System.out.println("Risk Level: " + rs.getString("risk_level"));
                System.out.println("Reason: " + rs.getString("alert_reason"));
                System.out.println("Created At: " + rs.getTimestamp("created_at"));
            }

            if (!found) {
                System.out.println("No fraud alerts found.");
            }

        } catch (SQLException e) {
            System.out.println("Error displaying fraud alerts!");
            e.printStackTrace();
        }
    }
}