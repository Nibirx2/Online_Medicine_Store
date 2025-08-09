import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Order {
    public int orderId;
    public String itemName;
    public int quantity;
    public double unitPrice;
    public double totalPrice;
    private Delivery delivery;

    // Static counter no longer needed; we use AUTO_INCREMENT in DB

    public Order(String itemName, int quantity, double unitPrice, double totalPrice) {
        this.itemName = itemName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.totalPrice = totalPrice;
    }

    public int getOrderId() {
        return orderId;
    }

    public String getItemName() {
        return itemName;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public Delivery getDelivery() {
        return delivery;
    }

    public void setDelivery(Delivery delivery) {
        this.delivery = delivery;
    }

    // ✅ Inserts a grouped order into the DB (returns the generated orderId)
    public static int insertOrder(String username, double totalAmount) {
        String sql = "INSERT INTO orders (username, total_amount, order_time) VALUES (?, ?, NOW())";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, username);
            stmt.setDouble(2, totalAmount);
            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1); // return generated order ID
            }
        } catch (SQLException e) {
            System.out.println("Error inserting order: " + e.getMessage());
        }
        return -1;
    }

    // ✅ Inserts a medicine item inside the given order ID
    public static void insertOrderDetails(int orderId, List<Order> orderItems) {
        String sql = "INSERT INTO order_details (order_id, item_name, quantity, unit_price, total_price) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            for (Order o : orderItems) {
                stmt.setInt(1, orderId);
                stmt.setString(2, o.itemName);
                stmt.setInt(3, o.quantity);
                stmt.setDouble(4, o.unitPrice);
                stmt.setDouble(5, o.totalPrice);
                stmt.addBatch();
            }

            stmt.executeBatch();

        } catch (SQLException e) {
            System.out.println("Error inserting order details: " + e.getMessage());
        }
    }

    // ✅ Get order details by order ID (used in Delivery class)
    public static List<Order> getOrdersByOrderId(int orderId) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM order_details WHERE order_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, orderId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Order o = new Order(
                        rs.getString("item_name"),
                        rs.getInt("quantity"),
                        rs.getDouble("unit_price"),
                        rs.getDouble("total_price")
                );
                o.orderId = orderId;
                orders.add(o);
            }
        } catch (SQLException e) {
            System.out.println("Error fetching order details: " + e.getMessage());
        }

        return orders;
    }

    // ✅ Get all orders placed by a user (used in User history)
    public static List<Order> getOrdersByUsername(String username) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT o.order_id, d.item_name, d.quantity, d.unit_price, d.total_price " +
                "FROM orders o JOIN order_details d ON o.order_id = d.order_id " +
                "WHERE o.username = ? ORDER BY o.order_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Order o = new Order(
                        rs.getString("item_name"),
                        rs.getInt("quantity"),
                        rs.getDouble("unit_price"),
                        rs.getDouble("total_price")
                );
                o.orderId = rs.getInt("order_id");
                orders.add(o);
            }
        } catch (SQLException e) {
            System.out.println("Error fetching orders by username: " + e.getMessage());
        }

        return orders;
    }
}
