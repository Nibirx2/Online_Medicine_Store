import java.sql.*;
import java.util.*;

public class User {
    static Scanner input = new Scanner(System.in);

    public static void userMenu() {
        while (true) {
            System.out.println("\n=== User Panel ===");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Back");
            System.out.print("Choose option: ");

            int choice = input.nextInt();
            input.nextLine();

            switch (choice) {
                case 1 -> register();
                case 2 -> login();
                case 3 -> { return; }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    public static void register() {
        System.out.print("Choose a username: ");
        String username = input.nextLine();
        System.out.print("Choose a password: ");
        String password = input.nextLine();

        String sql = "INSERT INTO users (username, password) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            stmt.setString(2, password);
            stmt.executeUpdate();

            System.out.println("✅ Registration successful!");
        } catch (SQLException e) {
            System.out.println("❌ Registration failed: " + e.getMessage());
        }
    }

    public static void login() {
        System.out.print("Enter username: ");
        String username = input.nextLine();
        System.out.print("Enter password: ");
        String password = input.nextLine();

        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                System.out.println("✅ Login successful!");
                afterLogin(username);
            } else {
                System.out.println("❌ Invalid credentials.");
            }
        } catch (SQLException e) {
            System.out.println("❌ Login failed: " + e.getMessage());
        }
    }

    public static void afterLogin(String username) {
        while (true) {
            System.out.println("\n=== User Menu ===");
            System.out.println("1. View Medicines");
            System.out.println("2. Order Medicines");
            System.out.println("3. Search Medicine");
            System.out.println("4. View Order History");
            System.out.println("5. Back");
            System.out.print("Choose option: ");
            int choice = input.nextInt();
            input.nextLine();

            switch (choice) {
                case 1 -> Admin.viewMedicines();
                case 2 -> placeOrder(username);
                case 3 -> Admin.searchMedicine();
                case 4 -> showOrderHistory(username);
                case 5 -> { return; }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    public static void placeOrder(String username) {
        List<Order> currentOrders = new ArrayList<>();
        double totalBill = 0;

        while (true) {
            Admin.viewMedicines();
            System.out.println("Enter 0 to go back.");
            System.out.print("Enter medicine code to order: ");
            int code = input.nextInt();
            if (code == 0) return;

            System.out.print("Enter quantity: ");
            int qty = input.nextInt();
            input.nextLine();

            Medicine selected = null;
            for (Medicine m : Admin.getMedicines()) {
                if (m.getCode() == code) {
                    selected = m;
                    break;
                }
            }

            if (selected == null || selected.getQuantity() < qty) {
                System.out.println("❌ Invalid code or insufficient quantity.");
                continue;
            }

            double itemPrice = selected.getPrice() * qty;
            totalBill += itemPrice;

            Order order = new Order(selected.getName(), qty, selected.getPrice(), itemPrice);
            currentOrders.add(order);
            Admin.updateMedicineStock(code, qty);

            System.out.printf("✅ Ordered: %s | Qty: %d | Total: %.2f\n", selected.getName(), qty, itemPrice);

            System.out.print("Do you want to order more? (yes/no): ");
            String more = input.nextLine().toLowerCase();
            if (!more.equals("yes")) {
                break;
            }
        }

        if (currentOrders.isEmpty()) return;

        System.out.print("Confirm order? (yes/no): ");
        String confirm = input.nextLine().toLowerCase();
        if (!confirm.equals("yes")) {
            System.out.println("❌ Order cancelled.");
            return;
        }

        System.out.print("Enter your name: ");
        String name = input.nextLine();
        System.out.print("Enter delivery address: ");
        String address = input.nextLine();
        System.out.print("Enter phone number: ");
        String phone = input.nextLine();
        System.out.print("Is the address inside Dhaka? (yes/no): ");
        boolean isInsideDhaka = input.nextLine().equalsIgnoreCase("yes");

        // ✅ Save to DB
        int orderId = Order.insertOrder(username, totalBill);
        if (orderId == -1) {
            System.out.println("❌ Failed to place order.");
            return;
        }

        Order.insertOrderDetails(orderId, currentOrders);

        Delivery delivery = new Delivery(orderId, name, address, phone, isInsideDhaka);
        for (Order o : currentOrders) {
            o.orderId = orderId;
            o.setDelivery(delivery);
        }

        // ✅ Final Bill
        System.out.println("\n--- Final Bill ---");
        System.out.println("Order ID: #" + orderId);
        for (Order o : currentOrders) {
            System.out.printf("Item: %s | Qty: %d | Unit Price: %.2f | Total: %.2f\n",
                    o.itemName, o.quantity, o.unitPrice, o.totalPrice);
        }
        System.out.printf("Medicine Total     : %.2f\n", totalBill);
        System.out.printf("Delivery Charge    : %.2f\n", delivery.getDeliveryFee());
        System.out.printf("Grand Total Amount : %.2f\n", totalBill + delivery.getDeliveryFee());

        // ✅ Health Tip
        HealthTips.showRandomTip();
    }

    public static void showOrderHistory(String username) {
        List<Order> orders = Order.getOrdersByUsername(username);

        if (orders.isEmpty()) {
            System.out.println("No order history found.");
            return;
        }

        System.out.println("\n--- Order History ---");
        int i = 1;
        for (Order o : orders) {
            System.out.printf("%d. Order ID: %d | Item: %s | Qty: %d | Unit Price: %.2f | Total: %.2f\n",
                    i++, o.getOrderId(), o.getItemName(), o.getQuantity(), o.getUnitPrice(), o.getTotalPrice());
        }
    }
}
