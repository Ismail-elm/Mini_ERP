package erp.service;

import erp.model.Order;
import erp.model.OrderItem;
import erp.model.Product;

import java.sql.SQLException;
import java.util.List;

public class ReportService {

    private final ProductService productService;
    private final OrderService orderService;

    public ReportService() throws SQLException {
        this.productService = new ProductService();
        this.orderService   = new OrderService();
    }

    public void printStockReport() throws SQLException {
        List<Product> products = productService.getAllProducts();
        System.out.println("\n╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║              RAPPORT D'ÉTAT DES STOCKS                      ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        System.out.printf("%-10s %-30s %10s %8s%n", "Réf.", "Désignation", "Prix (EUR)", "Stock");
        System.out.println("-".repeat(62));
        for (Product p : products) {
            String alert = p.getStock() <= 5 ? "  ALERTE" : "";
            System.out.printf("%-10s %-30s %10.2f %8d%s%n",
                p.getReference(), p.getName(), p.getPrice(), p.getStock(), alert);
        }
        System.out.println("-".repeat(62));
        System.out.printf("Total produits : %d%n%n", products.size());
    }

    public void printSalesReport() throws SQLException {
        List<Order> orders = orderService.getAllOrders();
        double totalRevenue = 0;
        int confirmedCount = 0;

        System.out.println("\n╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║              RAPPORT DES VENTES                             ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");

        for (Order o : orders) {
            if (o.getStatus() == Order.Status.CONFIRMED) {
                System.out.println(o);
                for (OrderItem item : o.getItems()) System.out.println(item);
                totalRevenue += o.getTotal();
                confirmedCount++;
            }
        }

        System.out.println("-".repeat(62));
        System.out.printf("Commandes confirmées : %d%n", confirmedCount);
        System.out.printf("Chiffre d'affaires   : %.2f EUR%n%n", totalRevenue);
    }

    public void printLowStockAlert(int threshold) throws SQLException {
        List<Product> lowStock = productService.getLowStockProducts(threshold);
        System.out.println("\nALERTE STOCK FAIBLE (seuil = " + threshold + ")");
        System.out.println("-".repeat(50));
        if (lowStock.isEmpty()) {
            System.out.println("Aucun produit sous le seuil.");
        } else {
            lowStock.forEach(System.out::println);
        }
        System.out.println();
    }
}
