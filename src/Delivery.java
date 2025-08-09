import java.util.ArrayList;
import java.util.Scanner;

public class Delivery {
    private static int deliveryCounter = 1;
    public static ArrayList<Delivery> deliveryList = new ArrayList<>();

    String deliveryId;
    int orderId;
    String userName;
    private String address;
    private String phoneNumber;
    private double deliveryFee;
    private String deliveryTime;
    String status;

    public Delivery(int orderId, String userName, String address, String phoneNumber, boolean isInsideDhaka) {
        this.orderId = orderId;
        this.userName = userName;
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.deliveryFee = isInsideDhaka ? 50 : 100;
        this.deliveryId = generateDeliveryId();
        this.status = "pending";
        this.deliveryTime = new java.text.SimpleDateFormat("dd-MM-yyyy HH:mm").format(new java.util.Date());
        deliveryList.add(this); // add to delivery list
    }


    public static String generateDeliveryId()
    {
        return "D" + (deliveryCounter++);
    }

    public static void showAllDeliveriesAndUpdateStatus() {
        Scanner sc = new Scanner(System.in);
        if (deliveryList.isEmpty()) {
            System.out.println("No deliveries found.");
            return;
        }

        System.out.println("=== All Deliveries ===");
        for (int i = 0; i < deliveryList.size(); i++) {
            Delivery d = deliveryList.get(i);
            System.out.println((i + 1) + ". " + d);
        }

        System.out.print("\nDo you want to update any delivery status? (yes/no): ");
        String choice = sc.nextLine();

        if (choice.equalsIgnoreCase("yes")) {
            System.out.print("Enter serial number to update: ");
            int index = sc.nextInt();
            sc.nextLine(); // consume newline

            if (index >= 1 && index <= deliveryList.size()) {
                Delivery selected = deliveryList.get(index - 1);
                System.out.print("Enter new status (pending/delivered/cancel): ");
                String newStatus = sc.nextLine();
                selected.setStatus(newStatus);
                System.out.println("Delivery status updated.");
            } else {
                System.out.println("Invalid selection.");
            }
        }
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String toString() {
        return "Delivery ID: " + deliveryId +
                ", Order ID: " + orderId +
                ", User: " + userName +
                ", Address: " + address +
                ", Phone: " + phoneNumber +
                ", Fee: " + deliveryFee +
                ", Time: " + deliveryTime +
                ", Status: " + status;
    }

    public double getDeliveryFee() {
        return deliveryFee;
    }

    public void showDeliveryDetails() {
        System.out.println("Delivery ID: " + deliveryId);
        System.out.println("Order ID: " + orderId);
        System.out.println("User: " + userName);
        System.out.println("Address: " + address);
        System.out.println("Phone: " + phoneNumber);
        System.out.println("Delivery Fee: " + deliveryFee);
        System.out.println("Delivery Time: " + deliveryTime);
        System.out.println("Status: " + status);

        System.out.println("Ordered Medicines:");
        for (Order order : Order.getOrdersByOrderId(orderId)) {
            System.out.printf("  - %s | Qty: %d | Unit Price: %.2f | Total: %.2f\n",
                    order.itemName, order.quantity, order.unitPrice, order.totalPrice);
        }
    }

}