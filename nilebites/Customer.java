package nilebites;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Customer {
    private final String phone;
    private final String name;
    private int points;
    private final List<Order> pastOrders;

    public Customer(String phone, String name) {
        if (!isValidPhone(phone)) {
            throw new IllegalArgumentException("Error: phone must be 11 digits and start with 01.");
        }
        this.phone = phone.trim();
        this.name = name.trim();
        this.points = 0;
        this.pastOrders = new ArrayList<>();
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && phone.trim().matches("^01\\d{9}$");
    }

    public String getPhone() {
        return phone;
    }

    public String getName() {
        return name;
    }

    public int getPoints() {
        return points;
    }

    public List<Order> getPastOrders() {
        return Collections.unmodifiableList(pastOrders);
    }

    public void addOrder(Order order) {
        pastOrders.add(order);
        points += (int) (order.calculateTotal() / 10);
    }

    public void printProfile() {
        System.out.println("Customer: " + name + " | Phone: " + phone + " | Points: " + points);
        if (pastOrders.isEmpty()) {
            System.out.println("No past orders yet.");
        } else {
            System.out.println("Past orders:");
            for (Order o : pastOrders) {
                System.out.printf("  #%d Table %d - %.0f EGP%n",
                        o.getOrderId(), o.getTableNumber(), o.calculateTotal());
            }
        }
    }
}

