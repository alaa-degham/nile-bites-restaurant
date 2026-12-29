package nilebites;

import java.util.*;

public class RestaurantSystem {
    private final Map<String, Dish> menu = new LinkedHashMap<>();
    private final Map<Integer, Order> activeTables = new HashMap<>();
    private final List<Order> paidOrders = new ArrayList<>();
    private final Map<String, Customer> customers = new HashMap<>();
    private final Map<String, Integer> soldCounts = new LinkedHashMap<>();

    private final LinkedHashSet<String> recentlyOrdered = new LinkedHashSet<>();

    private final TreeMap<Double, List<Dish>> priceIndex = new TreeMap<>();

    private final Map<String, Integer> liveCounts = new HashMap<>();

    public RestaurantSystem() {
        loadStartingData();
    }

    private void loadStartingData() {
        addDish("K01", "Koshary (Large)", 75, "Main");
        addDish("H01", "Hawawshi", 90, "Main");
        addDish("F01", "Fatta with Meat", 140, "Main");
        addDish("M01", "Molokhia with Rice", 110, "Main");
        addDish("D01", "Roz bel Laban", 45, "Dessert");
        addDish("D02", "Om Ali", 60, "Dessert");
        addDish("B01", "Sugarcane Juice", 30, "Drinks");
        addDish("B02", "Mint Tea", 15, "Drinks");
    }

    public boolean addDish(String code, String name, double price, String category) {
        String key = code.trim().toUpperCase();
        if (menu.containsKey(key)) {
            System.out.println("Error: dish " + key + " already exists.");
            return false;
        }
        try {
            Dish dish = new Dish(key, name, price, category);
            menu.put(key, dish);
            addToPriceIndex(dish);
            return true;
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    public void showMenu() {
        if (menu.isEmpty()) {
            System.out.println("Menu is empty.");
            return;
        }
        for (Dish d : menu.values()) {
            System.out.println(d);
        }
    }

    public boolean updatePrice(String code, double newPrice) {
        String key = code.trim().toUpperCase();
        Dish dish = menu.get(key);
        if (dish == null) {
            System.out.println("Error: dish " + key + " not found.");
            return false;
        }
        double oldPrice = dish.getPrice();
        try {
            dish.setPrice(newPrice);
            removeFromPriceIndex(oldPrice, dish);
            addToPriceIndex(dish);
            System.out.printf("Updated %s price to %.0f EGP.%n", dish.getName(), newPrice);
            return true;
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    public boolean removeDish(String code) {
        String key = code.trim().toUpperCase();
        Dish removed = menu.remove(key);
        if (removed == null) {
            System.out.println("Error: dish " + key + " not found.");
            return false;
        }
        removeFromPriceIndex(removed.getPrice(), removed);
        System.out.println("Removed " + removed.getName() + " from menu.");
        return true;
    }

    private boolean isValidTable(int tableNumber) {
        if (tableNumber < 1 || tableNumber > 20) {
            System.out.println("Error: table must be from 1 to 20.");
            return false;
        }
        return true;
    }

    public void openTable(int tableNumber) {
        if (!isValidTable(tableNumber)) return;
        if (activeTables.containsKey(tableNumber)) {
            System.out.println("Error: table " + tableNumber + " already has an open order.");
            return;
        }
        Order order = new Order(tableNumber);
        activeTables.put(tableNumber, order);
        System.out.println("Order #" + order.getOrderId() + " opened for table " + tableNumber + ".");
    }

    public boolean hasOpenOrder(int tableNumber) {
        if (!isValidTable(tableNumber)) return false;
        if (!activeTables.containsKey(tableNumber)) {
            System.out.println("Error: table " + tableNumber + " has no open order.");
            return false;
        }
        return true;
    }

    public void addDishToTable(int tableNumber, String code) {
        if (!hasOpenOrder(tableNumber)) return;
        String key = code.trim().toUpperCase();
        Dish dish = menu.get(key);
        if (dish == null) {
            System.out.println("Error: dish " + key + " not found.");
            return;
        }

        Order order = activeTables.get(tableNumber);
        order.addDish(dish);
        System.out.println("Added " + dish.getName() + ".");

        updateRecentlyOrdered(key);

        liveCounts.put(key, liveCounts.getOrDefault(key, 0) + 1);
    }

    public void removeDishFromTable(int tableNumber, String code) {
        if (!hasOpenOrder(tableNumber)) return;
        String key = code.trim().toUpperCase();
        Order order = activeTables.get(tableNumber);
        if (!order.removeOneDish(key)) {
            System.out.println("Error: dish " + key + " is not in table " + tableNumber + "'s order.");
            return;
        }

        Dish dish = menu.get(key);
        String name = (dish != null) ? dish.getName() : key;
        System.out.println("Removed one " + name + ".");
        System.out.printf("New total: %.0f EGP%n", order.calculateTotal());

        int updated = liveCounts.getOrDefault(key, 0) - 1;
        if (updated <= 0) {
            liveCounts.remove(key);
        } else {
            liveCounts.put(key, updated);
        }
    }

    public void viewTable(int tableNumber) {
        if (!hasOpenOrder(tableNumber)) return;
        activeTables.get(tableNumber).printOrder();
    }

    public void closeAndPay(int tableNumber, String customerPhone) {
        if (!hasOpenOrder(tableNumber)) return;
        Order order = activeTables.get(tableNumber);
        if (order.isEmpty()) {
            System.out.println("Error: cannot pay an empty order.");
            return;
        }

        double total = order.markAsPaid();
        activeTables.remove(tableNumber);
        paidOrders.add(order);

        for (Dish d : order.getItems()) {
            soldCounts.put(d.getName(), soldCounts.getOrDefault(d.getName(), 0) + 1);
        }

        if (customerPhone != null && !customerPhone.trim().isEmpty()) {
            Customer c = customers.get(customerPhone.trim());
            if (c != null) {
                c.addOrder(order);
                System.out.printf("Linked to customer %s. Total points: %d%n", c.getName(), c.getPoints());
            } else {
                System.out.println("Note: customer not found. Order saved without loyalty points.");
            }
        }

        System.out.printf("Paid %.0f EGP. Table %d is now free.%n", total, tableNumber);
    }

    public void registerCustomer(String phone, String name) {
        String cleanPhone = phone.trim();
        if (!Customer.isValidPhone(cleanPhone)) {
            System.out.println("Error: phone must be 11 digits and start with 01.");
            return;
        }
        if (customers.containsKey(cleanPhone)) {
            System.out.println("Error: phone number already registered.");
            return;
        }
        customers.put(cleanPhone, new Customer(cleanPhone, name));
        System.out.println("Customer " + name + " registered.");
    }

    public void lookupCustomer(String phone) {
        Customer c = customers.get(phone.trim());
        if (c == null) {
            System.out.println("Error: customer not found.");
            return;
        }
        c.printProfile();
    }

    public void showBestSellers() {
        if (soldCounts.isEmpty()) {
            System.out.println("No dishes sold yet.");
            return;
        }
        String topDish = null;
        int maxSold = 0;

        for (Map.Entry<String, Integer> entry : soldCounts.entrySet()) {
            System.out.println(entry.getKey() + "  " + entry.getValue() + " sold");
            if (entry.getValue() > maxSold) {
                maxSold = entry.getValue();
                topDish = entry.getKey();
            }
        }
        System.out.println("Top dish: " + topDish);
    }

    public void showMenuByCategory() {
        Map<String, List<String>> grouped = new TreeMap<>();
        for (Dish d : menu.values()) {
            grouped.computeIfAbsent(d.getCategory(), k -> new ArrayList<>()).add(d.getName());
        }
        for (Map.Entry<String, List<String>> entry : grouped.entrySet()) {
            System.out.println(entry.getKey());
            System.out.println("  " + String.join(", ", entry.getValue()));
        }
    }

    public void showTodaysOrders() {
        if (paidOrders.isEmpty()) {
            System.out.println("No paid orders today.");
            return;
        }
        double revenue = 0;
        for (Order o : paidOrders) {
            double total = o.calculateTotal();
            System.out.printf("#%d Table %d   %.0f EGP%n", o.getOrderId(), o.getTableNumber(), total);
            revenue += total;
        }
        System.out.printf("Total revenue: %.0f EGP%n", revenue);
    }

    private void updateRecentlyOrdered(String code) {
        recentlyOrdered.remove(code);
        recentlyOrdered.add(code);
        if (recentlyOrdered.size() > 5) {
            Iterator<String> it = recentlyOrdered.iterator();
            it.next();
            it.remove();
        }
    }

    public void showRecentlyOrdered() {
        if (recentlyOrdered.isEmpty()) {
            System.out.println("No recent orders yet.");
            return;
        }
        System.out.println("Recently ordered (least recent -> most recent):");
        System.out.println(String.join(", ", recentlyOrdered));
    }

    private void addToPriceIndex(Dish dish) {
        priceIndex.computeIfAbsent(dish.getPrice(), k -> new ArrayList<>()).add(dish);
    }

    private void removeFromPriceIndex(double price, Dish dish) {
        List<Dish> list = priceIndex.get(price);
        if (list != null) {
            list.remove(dish);
            if (list.isEmpty()) {
                priceIndex.remove(price);
            }
        }
    }

    public void bestDishForBudget(double budget) {
        Map.Entry<Double, List<Dish>> entry = priceIndex.floorEntry(budget);
        if (entry == null) {
            System.out.println("No dish fits this budget.");
            return;
        }
        for (Dish d : entry.getValue()) {
            System.out.printf("%s (%.0f)%n", d.getName(), d.getPrice());
        }
    }

    public void searchByPriceRange(double min, double max) {
        if (min > max) {
            System.out.println("Error: min price cannot be greater than max price.");
            return;
        }
        NavigableMap<Double, List<Dish>> sub = priceIndex.subMap(min, true, max, true);
        if (sub.isEmpty()) {
            System.out.println("No dishes found in this price range.");
            return;
        }
        for (List<Dish> list : sub.values()) {
            for (Dish d : list) {
                System.out.printf("%s (%.0f)%n", d.getName(), d.getPrice());
            }
        }
    }

    public void showLiveTop3() {
        if (liveCounts.isEmpty()) {
            System.out.println("No dishes currently ordered.");
            return;
        }


   var sorted = new ArrayList<>(liveCounts.entrySet());
        sorted.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));

        int limit = Math.min(3, sorted.size());
        for (int i = 0; i < limit; i++) {
            Map.Entry<String, Integer> entry = sorted.get(i);
            System.out.printf("%s (%d)%n", entry.getKey(), entry.getValue());
        }
    }
    }




