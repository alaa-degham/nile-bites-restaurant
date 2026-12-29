package nilebites;

public class Dish {
    private final String code;
    private String name;
    private double price;
    private String category;

    public Dish(String code, String name, double price, String category) {
        if (price <= 0) {
            throw new IllegalArgumentException("Error: price must be greater than 0.");
        }
        this.code = code.trim().toUpperCase();
        this.name = name.trim();
        this.price = price;
        this.category = category.trim();
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public String getCategory() {
        return category;
    }

    public void setPrice(double newPrice) {
        if (newPrice <= 0) {
            throw new IllegalArgumentException("Error: price must be greater than 0.");
        }
        this.price = newPrice;
    }

    @Override
    public String toString() {
        return String.format("%s - %s (%.0f EGP) [%s]", code, name, price, category);
    }
}

