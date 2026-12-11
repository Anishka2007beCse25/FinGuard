import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CustomerDAO {

    // Display all customers
    public void displayAllCustomers() {

        String sql = "SELECT * FROM customers";

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {

            System.out.println("\n===== FINGUARD CUSTOMERS =====");

            while (rs.next()) {

                System.out.println("Customer ID: " + rs.getInt("customer_id"));
                System.out.println("Name: " + rs.getString("first_name") + " "
                        + rs.getString("last_name"));
                System.out.println("Email: " + rs.getString("email"));
                System.out.println("--------------------------");
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving customers!");
            e.printStackTrace();
        }
    }

    // Register a new customer
    public void registerCustomer(String firstName, String lastName,
                                String email, String phone, String address) {

        String sql = "INSERT INTO customers "
                   + "(first_name, last_name, email, phone, address) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setString(1, firstName);
            ps.setString(2, lastName);
            ps.setString(3, email);
            ps.setString(4, phone);
            ps.setString(5, address);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("\nCustomer registered successfully!");
            }

        } catch (SQLException e) {
            System.out.println("\nCustomer registration failed!");
            e.printStackTrace();
        }
    }

    // Search customer using customer ID
    public Customer searchCustomerById(int customerId) {

        String sql = "SELECT * FROM customers WHERE customer_id = ?";

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setInt(1, customerId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    Customer customer = new Customer(
                        rs.getInt("customer_id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("address")
                    );

                    return customer;
                }
            }

        } catch (SQLException e) {
            System.out.println("Error searching customer!");
            e.printStackTrace();
        }

        return null;
    }

    // Update customer address
    public void updateCustomerAddress(int customerId, String newAddress) {

        String sql = "UPDATE customers SET address = ? WHERE customer_id = ?";

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setString(1, newAddress);
            ps.setInt(2, customerId);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Customer address updated successfully!");
            } else {
                System.out.println("Customer not found!");
            }

        } catch (SQLException e) {
            System.out.println("Error updating customer!");
            e.printStackTrace();
        }
    }

    // Delete a customer
    public void deleteCustomer(int customerId) {

        String sql = "DELETE FROM customers WHERE customer_id = ?";

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setInt(1, customerId);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Customer deleted successfully!");
            } else {
                System.out.println("Customer not found!");
            }

        } catch (SQLException e) {
            System.out.println("Error deleting customer!");
            e.printStackTrace();
        }
    }
}