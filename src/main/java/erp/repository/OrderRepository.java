package erp.repository;

import erp.model.Order;
import erp.model.OrderItem;
import erp.model.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrderRepository {

    private final Connection conn;
    private final ProductRepository productRepo;

    public OrderRepository() throws SQLException {
        this.conn = DatabaseManager.getInstance().getConnection();
        this.productRepo = new ProductRepository();
    }

    public Order save(Order order) throws SQLException {
        conn.setAutoCommit(false);
        try {
            // Insert order header
            String sql = "INSERT INTO orders (customer_name, status, created_at) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, order.getCustomerName());
                ps.setString(2, order.getStatus().name());
                ps.setTimestamp(3, Timestamp.valueOf(order.getCreatedAt()));
                ps.executeUpdate();
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) order.setId(keys.getInt(1));
            }
            // Insert order items + decrement stock
            for (OrderItem item : order.getItems()) {
                saveItem(item, order.getId());
                int newStock = item.getProduct().getStock() - item.getQuantity();
                productRepo.updateStock(item.getProduct().getId(), newStock);
                item.getProduct().setStock(newStock);
            }
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
        return order;
    }

    private void saveItem(OrderItem item, int orderId) throws SQLException {
        String sql = "INSERT INTO order_items (order_id, product_id, quantity, unit_price) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, orderId);
            ps.setInt(2, item.getProduct().getId());
            ps.setInt(3, item.getQuantity());
            ps.setDouble(4, item.getUnitPrice());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) item.setId(keys.getInt(1));
        }
    }

    public void updateStatus(int orderId, Order.Status status) throws SQLException {
        String sql = "UPDATE orders SET status=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, orderId);
            ps.executeUpdate();
        }
    }

    public Optional<Order> findById(int id) throws SQLException {
        String sql = "SELECT * FROM orders WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Order order = mapRow(rs);
                order.setItems(findItemsByOrderId(order.getId()));
                return Optional.of(order);
            }
        }
        return Optional.empty();
    }

    public List<Order> findAll() throws SQLException {
        List<Order> list = new ArrayList<>();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM orders ORDER BY created_at DESC")) {
            while (rs.next()) {
                Order order = mapRow(rs);
                order.setItems(findItemsByOrderId(order.getId()));
                list.add(order);
            }
        }
        return list;
    }

    private List<OrderItem> findItemsByOrderId(int orderId) throws SQLException {
        List<OrderItem> items = new ArrayList<>();
        String sql = """
            SELECT oi.*, p.reference, p.name, p.price, p.stock
            FROM order_items oi
            JOIN products p ON oi.product_id = p.id
            WHERE oi.order_id = ?
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Product p = new Product();
                p.setId(rs.getInt("product_id"));
                p.setReference(rs.getString("reference"));
                p.setName(rs.getString("name"));
                p.setPrice(rs.getDouble("price"));
                p.setStock(rs.getInt("stock"));
                OrderItem item = new OrderItem(p, rs.getInt("quantity"));
                item.setId(rs.getInt("id"));
                item.setOrderId(orderId);
                item.setUnitPrice(rs.getDouble("unit_price"));
                items.add(item);
            }
        }
        return items;
    }

    private Order mapRow(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setId(rs.getInt("id"));
        order.setCustomerName(rs.getString("customer_name"));
        order.setStatus(Order.Status.valueOf(rs.getString("status")));
        order.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return order;
    }
}
