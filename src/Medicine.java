public class Medicine {
    private int code;
    private String name;
    private int quantity;
    private double price;
    private String category;
    private String expiryDate;

    public Medicine(int code, String name, int quantity, double price, String category, String expiryDate) {
        this.code = code;
        this.name = name;
        this.quantity = quantity;
        this.price = price;
        this.category = category;
        this.expiryDate = expiryDate;
    }

    // Getter methods
    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getPrice() {
        return price;
    }

    public String getCategory() {
        return category;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    // Setter for quantity (to update after selling)
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    // Display method for listing medicines
    public void display(int serial) {
        System.out.printf("%-5d %-6d %-20s %-8d %-10.2f %-15s %-12s\n",
                serial, code, name, quantity, price, category, expiryDate);
    }
}