package nilebites;

import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        RestaurantSystem system = new RestaurantSystem();
        System.out.println("Welcome to Nile Bites Restaurant System!");

        while (true) {
            printMenuOptions();
            int choice = readInt("Choose an option: ");

            switch (choice) {
                case 1: {
                    String code = readLine("Dish code: ");
                    String name = readLine("Dish name: ");
                    double price = readDouble("Price (EGP): ");
                    String category = readLine("Category: ");
                    if (system.addDish(code, name, price, category)) {
                        System.out.println("Dish added successfully.");
                    }
                    break;
                }
                case 2:
                    system.showMenu();
                    break;
                case 3: {
                    String code = readLine("Dish code: ");
                    double newPrice = readDouble("New price: ");
                    system.updatePrice(code, newPrice);
                    break;
                }
                case 4: {
                    String code = readLine("Dish code: ");
                    system.removeDish(code);
                    break;
                }
                case 5: {
                    int table = readInt("Table number: ");
                    system.openTable(table);
                    break;
                }
                case 6: {
                    int table = readInt("Table number: ");
                    if (system.hasOpenOrder(table)) {
                        while (true) {
                            String code = readLine("Dish code (0 to finish): ");
                            if (code.equals("0")) break;
                            system.addDishToTable(table, code);
                        }
                    }
                    break;
                }
                case 7: {
                    int table = readInt("Table number: ");
                    if (system.hasOpenOrder(table)) {
                        String code = readLine("Dish code: ");
                        system.removeDishFromTable(table, code);
                    }
                    break;
                }
                case 8: {
                    int table = readInt("Table number: ");
                    system.viewTable(table);
                    break;
                }
                case 9: {
                    int table = readInt("Table number: ");
                    if (system.hasOpenOrder(table)) {
                        String phone = readLine("Customer phone (or press Enter to skip): ");
                        system.closeAndPay(table, phone);
                    }
                    break;
                }
                case 10: {
                    String phone = readLine("Phone: ");
                    String name = readLine("Customer name: ");
                    system.registerCustomer(phone, name);
                    break;
                }
                case 11: {
                    String phone = readLine("Phone: ");
                    system.lookupCustomer(phone);
                    break;
                }
                case 12:
                    system.showBestSellers();
                    break;
                case 13:
                    system.showMenuByCategory();
                    break;
                case 14:
                    system.showTodaysOrders();
                    break;
                case 15:
                    system.showRecentlyOrdered();
                    break;
                case 16: {
                    double budget = readDouble("Enter budget (EGP): ");
                    system.bestDishForBudget(budget);
                    double min = readDouble("Range min (EGP): ");
                    double max = readDouble("Range max (EGP): ");
                    system.searchByPriceRange(min, max);
                    break;
                }
                case 17:
                    system.showLiveTop3();
                    break;
                case 0:
                    System.out.println("Goodbye! Thank you for using Nile Bites.");
                    return;
                default:
                    System.out.println("Error: invalid option.");
            }
            System.out.println();
        }
    }

    private static void printMenuOptions() {
        System.out.println("--- Menu ---");
        System.out.println("1. Add dish         | 2. Show menu       | 3. Update price     | 4. Remove dish");
        System.out.println("5. Open table       | 6. Add to table    | 7. Remove from table| 8. View table");
        System.out.println("9. Close & pay      | 10. Register cust. | 11. Customer lookup | 12. Best sellers");
        System.out.println("13. Menu by category| 14. Today's orders");
        System.out.println("15. [Bonus] Recently ordered | 16. [Bonus] Budget search | 17. [Bonus] Live Top 3");
        System.out.println("0. Exit");
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Error: please enter a valid integer.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("Error: please enter a valid number.");
            }
        }
    }
}

