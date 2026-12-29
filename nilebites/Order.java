package nilebites;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Order {
    private static int nextOrderId = 1001;

    private final int orderId;
    private final int tableNumber;
    private final List<Dish> items;
    private boolean paid;
    private double paidTotal;

    public Order(int tableNumber) {
        this.orderId = nextOrderId++;
        this.tableNumber = tableNumber;
        this.items = new ArrayList<>();
        this.paid = false;
        this.paidTotal = 0;
    }

    public int getOrderId() {
        return orderId;
    }

    public int getTableNumber() {
        return tableNumber;
    }

    public boolean isPaid() {
        return paid;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public List<Dish> getItems() {
        return Collections.unmodifiableList(items);
    }

    public void addDish(Dish dish) {
        items.add(dish);
    }

    public boolean removeOneDish(String dishCode) {
        String normalized = dishCode.trim().toUpperCase();
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getCode().equals(normalized)) {
                items.remove(i);
                return true;
            }
        }
        return false;
    }

    public double calculateTotal() {
        if (paid) return paidTotal;
        double total = 0;
        for (Dish d : items) {
            total += d.getPrice();
        }
        return total;
    }

    public double markAsPaid() {
        this.paidTotal = calculateTotal();
        this.paid = true;
        return this.paidTotal;
    }

    public void printOrder() {
        System.out.println("Order #" + orderId + ", table " + tableNumber);
        for (int i = 0; i < items.size(); i++) {
            Dish d = items.get(i);
            System.out.printf("%d. %-22s %.0f EGP%n", (i + 1), d.getName(), d.getPrice());
        }
        System.out.printf("Total: %.0f EGP%n", calculateTotal());
    }
}

