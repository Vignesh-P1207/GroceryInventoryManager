package app;

public class GroceryItem {
    private int id;
    private String name;
    private String category;
    private int quantity;
    private double pricePerUnit;

    public GroceryItem(int id, String name, String category, int quantity, double pricePerUnit) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.pricePerUnit = pricePerUnit;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public int getQuantity() { return quantity; }
    public double getPricePerUnit() { return pricePerUnit; }

    public void setName(String name) { this.name = name; }
    public void setCategory(String category) { this.category = category; }
    public void setQuantity(int q) { this.quantity = q; }
    public void setPricePerUnit(double p) { this.pricePerUnit = p; }

    public String toCSV() {
        String n = name.replace(",", " ");
        String c = category.replace(",", " ");
        return id + "," + n + "," + c + "," + quantity + "," + pricePerUnit;
    }

    public static GroceryItem fromCSV(String line) {
        String[] parts = line.split(",");
        if (parts.length < 5) return null;
        try {
            int id = Integer.parseInt(parts[0]);
            String name = parts[1];
            String category = parts[2];
            int qty = Integer.parseInt(parts[3]);
            double price = Double.parseDouble(parts[4]);
            return new GroceryItem(id, name, category, qty, price);
        } catch (Exception e) {
            return null;
        }
    }
}
