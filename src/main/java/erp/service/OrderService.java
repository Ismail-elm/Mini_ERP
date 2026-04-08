package erp.service;

import erp.model.Order;
import erp.model.OrderItem;
import erp.model.Product;
import erp.repository.OrderRepository;
import erp.repository.ProductRepository;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class OrderService {

    private final OrderRepository orderRepo;
    private final ProductRepository productRepo;

    public OrderService() throws SQLException {
        this.orderRepo = new OrderRepository();
        this.productRepo = new ProductRepository();
    }

    /**
     * Crée une commande avec vérification de disponibilité du stock (logique SD/MM).
     */
    public Order createOrder(String customerName, List<int[]> lines) throws SQLException {
        // lines : each int[] is { productId, quantity }
        Order order = new Order(customerName);

        for (int[] line : lines) {
            int productId = line[0];
            int qty       = line[1];
            Product p = productRepo.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Produit ID " + productId + " introuvable"));
            if (p.getStock() < qty)
                throw new IllegalStateException(
                    "Stock insuffisant pour « " + p.getName() + " » : " + p.getStock() + " disponibles, " + qty + " demandés");
            order.getItems().add(new OrderItem(p, qty));
        }

        order.setStatus(Order.Status.CONFIRMED);
        return orderRepo.save(order);
    }

    public void cancelOrder(int orderId) throws SQLException {
        Order order = orderRepo.findById(orderId)
            .orElseThrow(() -> new IllegalArgumentException("Commande introuvable"));
        if (order.getStatus() == Order.Status.CANCELLED)
            throw new IllegalStateException("Commande déjà annulée");
        orderRepo.updateStatus(orderId, Order.Status.CANCELLED);
    }

    public List<Order> getAllOrders() throws SQLException {
        return orderRepo.findAll();
    }

    public Optional<Order> getById(int id) throws SQLException {
        return orderRepo.findById(id);
    }
}
