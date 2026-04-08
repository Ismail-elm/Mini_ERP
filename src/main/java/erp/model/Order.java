package erp.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Order {
    public enum Status { PENDING, CONFIRMED, CANCELLED }

    private int id;
    private String customerName;
    private LocalDateTime createdAt;
    private Status status;
    private List<OrderItem> items = new ArrayList<>();

    public Order() {}

    public Order(String customerName) {
        this.customerName = customerName;
        this.createdAt = LocalDateTime.now();
        this.status = Status.PENDING;
    }

    public double getTotal() {
        return items.stream().mapToDouble(OrderItem::getSubtotal).sum();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }

    @Override
    public String toString() {
        return String.format("Commande #%d | Client: %-20s | Statut: %-10s | Total: %.2f EUR | Date: %s",
            id, customerName, status, getTotal(), createdAt.toLocalDate());
    }
}
