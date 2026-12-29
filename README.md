# Nile Bites Restaurant

Java console application for managing Nile Bites Restaurant (menu, table orders, loyalty customers, end-of-day reports, and bonus collection challenges).

## Package & Classes
- `nilebites.Dish`
- `nilebites.Order`
- `nilebites.Customer`
- `nilebites.RestaurantSystem`
- `nilebites.Main`

## Collections Choices
- Menu: `LinkedHashMap<String, Dish>` (preserves insertion order + O(1) lookup by code)
- Open tables: `HashMap<Integer, Order>` (table 1-20 to active order)
- Order items: `ArrayList<Dish>` (keeps request order, allows duplicates, removes one occurrence)
- Paid orders: `ArrayList<Order>` (payment order)
- Customers: `HashMap<String, Customer>` (phone lookup)
- Categories report: `TreeMap<String, List<String>>` (alphabetical categories)
- Bonus 1 (Recently ordered): `LinkedHashSet<String>` (last 5 unique dishes)
- Bonus 2 (Budget search): `TreeMap<Double, List<Dish>>` (price range & floor queries)
- Bonus 3 (Live Top 3): `HashMap<String, Integer>` (live counts per add/remove)

## Run
```bash
javac -d out src/nilebites/*.java
java -cp out nilebites.Main
