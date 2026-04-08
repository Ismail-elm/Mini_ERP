package erp.model;

public class Product {
    private int id;
    private String reference;
    private String name;
    private double price;
    private int stock;

    public Product() {}

    public Product(String reference, String name, double price, int stock) {
        this.reference = reference;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    @Override
    public String toString() {
        return String.format("[%s] %-30s  Prix: %8.2f EUR  Stock: %d",
            reference, name, price, stock);
    }
}
