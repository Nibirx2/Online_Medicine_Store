import java.sql.*;
import java.util.*;

public class Admin {
    static Scanner input = new Scanner(System.in);
    static String adminUsername = "admin";
    static String adminPassword = "admin123";

    public static void adminLogin() {
        System.out.print("Enter admin username: ");
        String username = input.nextLine();
        System.out.print("Enter admin password: ");
        String password = input.nextLine();

        if (username.equals(adminUsername) && password.equals(adminPassword)) {
            System.out.println("Login successful!");
            adminMenu();
        } else {
            System.out.println("Incorrect credentials!");
        }
    }

    public static void adminMenu() {
        checkLowStockWarning();

        while (true) {
            System.out.println("\n=== Admin Panel ===");
            System.out.println("1. Add Medicine");
            System.out.println("2. Remove Medicine");
            System.out.println("3. View All Medicines");
            System.out.println("4. Search Medicine");
            System.out.println("5. Show All Deliveries & Update Status");
            System.out.println("6. Back");
            System.out.print("Choose option: ");
            int choice = input.nextInt();
            input.nextLine();

            switch (choice) {
                case 1 -> addMedicine();
                case 2 -> removeMedicine();
                case 3 -> viewMedicines();
                case 4 -> searchMedicine();
                case 5 -> Delivery.showAllDeliveriesAndUpdateStatus();
                case 6 -> { return; }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    public static void addMedicine() {
        System.out.print("Enter medicine code: ");
        int code = input.nextInt();
        input.nextLine();
        System.out.print("Enter name: ");
        String name = input.nextLine();
        System.out.print("Enter quantity: ");
        int quantity = input.nextInt();
        System.out.print("Enter price: ");
        double price = input.nextDouble();
        input.nextLine();
        System.out.print("Enter category: ");
        String category = input.nextLine();
        System.out.print("Enter expiry date (dd-mm-yyyy): ");
        String expiryDate = input.nextLine();

        try (Connection conn = DBConnection.getConnection()) {
            String checkSQL = "SELECT * FROM medicines WHERE code = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSQL);
            checkStmt.setInt(1, code);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                // Update quantity if all fields match
                if (rs.getString("name").equalsIgnoreCase(name)
                        && rs.getDouble("price") == price
                        && rs.getString("category").equalsIgnoreCase(category)
                        && rs.getString("expiry_date").equalsIgnoreCase(expiryDate)) {

                    String updateSQL = "UPDATE medicines SET quantity = quantity + ? WHERE code = ?";
                    PreparedStatement updateStmt = conn.prepareStatement(updateSQL);
                    updateStmt.setInt(1, quantity);
                    updateStmt.setInt(2, code);
                    updateStmt.executeUpdate();
                    System.out.println("✅ Quantity updated for existing medicine.");
                } else {
                    System.out.println("⚠️ Medicine code already exists with different details!");
                }
            } else {
                String insertSQL = "INSERT INTO medicines (code, name, quantity, price, category, expiry_date) VALUES (?, ?, ?, ?, ?, ?)";
                PreparedStatement insertStmt = conn.prepareStatement(insertSQL);
                insertStmt.setInt(1, code);
                insertStmt.setString(2, name);
                insertStmt.setInt(3, quantity);
                insertStmt.setDouble(4, price);
                insertStmt.setString(5, category);
                insertStmt.setString(6, expiryDate);
                insertStmt.executeUpdate();
                System.out.println("✅ New medicine added.");
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    public static void removeMedicine() {
        viewMedicines();
        System.out.print("Enter medicine code to remove: ");
        int code = input.nextInt();

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "DELETE FROM medicines WHERE code = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, code);
            int affected = ps.executeUpdate();

            if (affected > 0) {
                System.out.println("✅ Medicine removed successfully.");
            } else {
                System.out.println("❌ Medicine not found.");
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    public static void viewMedicines() {
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM medicines")) {

            System.out.printf("\n%-5s %-6s %-20s %-8s %-10s %-15s %-12s\n",
                    "S.N", "Code", "Name", "Qty", "Price", "Category", "Expiry");
            System.out.println("-----------------------------------------------------------------------------------");

            int sn = 1;
            while (rs.next()) {
                System.out.printf("%-5d %-6d %-20s %-8d %-10.2f %-15s %-12s\n",
                        sn++, rs.getInt("code"), rs.getString("name"), rs.getInt("quantity"),
                        rs.getDouble("price"), rs.getString("category"), rs.getString("expiry_date"));
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    public static void searchMedicine() {
        System.out.print("Enter medicine name to search: ");
        String search = input.nextLine().toLowerCase();

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT * FROM medicines WHERE LOWER(name) LIKE ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, "%" + search + "%");
            ResultSet rs = ps.executeQuery();

            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("Code: %d, Name: %s, Qty: %d, Price: %.2f, Category: %s, Expiry: %s\n",
                        rs.getInt("code"), rs.getString("name"), rs.getInt("quantity"),
                        rs.getDouble("price"), rs.getString("category"), rs.getString("expiry_date"));
            }

            if (!found) {
                System.out.println("No medicine found with that name.");
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    public static void checkLowStockWarning() {
        System.out.println("\n🔎 Checking for low stock medicines...");
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM medicines WHERE quantity < 5")) {

            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.println("⚠ Low stock: " + rs.getString("name") +
                        " has only " + rs.getInt("quantity") + " left.");
            }

            if (!found) {
                System.out.println("✅ All medicines are sufficiently stocked.");
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    // Used by User class to fetch medicine list
    public static List<Medicine> getMedicines() {
        List<Medicine> medicines = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM medicines")) {

            while (rs.next()) {
                medicines.add(new Medicine(
                        rs.getInt("code"),
                        rs.getString("name"),
                        rs.getInt("quantity"),
                        rs.getDouble("price"),
                        rs.getString("category"),
                        rs.getString("expiry_date")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Error fetching medicine list: " + e.getMessage());
        }

        return medicines;
    }

    public static void updateMedicineStock(int code, int qtyToSubtract) {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "UPDATE medicines SET quantity = quantity - ? WHERE code = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, qtyToSubtract);
            ps.setInt(2, code);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error updating medicine stock: " + e.getMessage());
        }
    }
}
