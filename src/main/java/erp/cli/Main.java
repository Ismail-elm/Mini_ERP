package erp.cli;

import erp.model.Order;
import erp.service.OrderService;
import erp.service.ProductService;
import erp.service.ReportService;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {

    private static final Scanner sc = new Scanner(System.in);
    private static ProductService productService;
    private static OrderService   orderService;
    private static ReportService  reportService;

    public static void main(String[] args) {
        try {
            productService = new ProductService();
            orderService   = new OrderService();
            reportService  = new ReportService();
            seedDemoData();
        } catch (SQLException e) {
            System.err.println("Erreur initialisation BDD : " + e.getMessage());
            return;
        }

        boolean running = true;
        while (running) {
            printMainMenu();
            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> menuProduits();
                    case "2" -> menuCommandes();
                    case "3" -> menuRapports();
                    case "0" -> { System.out.println("Au revoir."); running = false; }
                    default  -> System.out.println("Choix invalide.");
                }
            } catch (Exception e) {
                System.out.println("Erreur : " + e.getMessage());
            }
        }
    }

    // ── Menus ────────────────────────────────────────────────────────────────

    private static void printMainMenu() {
        System.out.println("\n═══════════════════════════════════════");
        System.out.println("   ERP Simulateur – Gestion de stock   ");
        System.out.println("═══════════════════════════════════════");
        System.out.println("  1. Gestion des produits (MM)");
        System.out.println("  2. Gestion des commandes (SD)");
        System.out.println("  3. Rapports");
        System.out.println("  0. Quitter");
        System.out.print("Votre choix : ");
    }

    private static void menuProduits() throws SQLException {
        System.out.println("\n-- Produits --");
        System.out.println("  1. Lister tous les produits");
        System.out.println("  2. Créer un produit");
        System.out.println("  3. Modifier un produit");
        System.out.print("Choix : ");
        switch (sc.nextLine().trim()) {
            case "1" -> productService.getAllProducts().forEach(System.out::println);
            case "2" -> createProduct();
            case "3" -> updateProduct();
        }
    }

    private static void createProduct() throws SQLException {
        System.out.print("Référence : "); String ref  = sc.nextLine().trim();
        System.out.print("Désignation : "); String name = sc.nextLine().trim();
        System.out.print("Prix (EUR) : ");  double price = Double.parseDouble(sc.nextLine().trim());
        System.out.print("Stock initial : "); int stock = Integer.parseInt(sc.nextLine().trim());
        var p = productService.createProduct(ref, name, price, stock);
        System.out.println("Produit créé : " + p);
    }

    private static void updateProduct() throws SQLException {
        System.out.print("ID produit à modifier : ");
        int id = Integer.parseInt(sc.nextLine().trim());
        var opt = productService.getById(id);
        if (opt.isEmpty()) { System.out.println("Produit introuvable."); return; }
        var p = opt.get();
        System.out.println("Produit actuel : " + p);
        System.out.print("Nouveau nom [" + p.getName() + "] : ");
        String name = sc.nextLine().trim();
        if (name.isBlank()) name = p.getName();
        System.out.print("Nouveau prix [" + p.getPrice() + "] : ");
        String priceStr = sc.nextLine().trim();
        double price = priceStr.isBlank() ? p.getPrice() : Double.parseDouble(priceStr);
        System.out.print("Nouveau stock [" + p.getStock() + "] : ");
        String stockStr = sc.nextLine().trim();
        int stock = stockStr.isBlank() ? p.getStock() : Integer.parseInt(stockStr);
        productService.updateProduct(id, name, price, stock);
        System.out.println("Produit mis à jour.");
    }

    private static void menuCommandes() throws SQLException {
        System.out.println("\n-- Commandes --");
        System.out.println("  1. Lister toutes les commandes");
        System.out.println("  2. Détail d'une commande");
        System.out.println("  3. Créer une commande");
        System.out.println("  4. Annuler une commande");
        System.out.print("Choix : ");
        switch (sc.nextLine().trim()) {
            case "1" -> orderService.getAllOrders().forEach(System.out::println);
            case "2" -> detailCommande();
            case "3" -> createOrder();
            case "4" -> cancelOrder();
        }
    }

    private static void detailCommande() throws SQLException {
        System.out.print("ID commande : ");
        int id = Integer.parseInt(sc.nextLine().trim());
        Optional<Order> opt = orderService.getById(id);
        if (opt.isEmpty()) { System.out.println("Commande introuvable."); return; }
        Order o = opt.get();
        System.out.println(o);
        o.getItems().forEach(System.out::println);
        System.out.printf("Total : %.2f EUR%n", o.getTotal());
    }

    private static void createOrder() throws SQLException {
        productService.getAllProducts().forEach(System.out::println);
        System.out.print("Nom du client : ");
        String customer = sc.nextLine().trim();
        List<int[]> lines = new ArrayList<>();
        while (true) {
            System.out.print("ID produit (0 pour terminer) : ");
            int pid = Integer.parseInt(sc.nextLine().trim());
            if (pid == 0) break;
            System.out.print("Quantité : ");
            int qty = Integer.parseInt(sc.nextLine().trim());
            lines.add(new int[]{pid, qty});
        }
        if (lines.isEmpty()) { System.out.println("Commande vide, abandon."); return; }
        Order order = orderService.createOrder(customer, lines);
        System.out.println("Commande créée #" + order.getId() + " – Total : " + String.format("%.2f", order.getTotal()) + " EUR");
    }

    private static void cancelOrder() throws SQLException {
        System.out.print("ID commande à annuler : ");
        int id = Integer.parseInt(sc.nextLine().trim());
        orderService.cancelOrder(id);
        System.out.println("Commande #" + id + " annulée.");
    }

    private static void menuRapports() throws SQLException {
        System.out.println("\n-- Rapports --");
        System.out.println("  1. État des stocks");
        System.out.println("  2. Rapport des ventes");
        System.out.println("  3. Alerte stock faible");
        System.out.print("Choix : ");
        switch (sc.nextLine().trim()) {
            case "1" -> reportService.printStockReport();
            case "2" -> reportService.printSalesReport();
            case "3" -> {
                System.out.print("Seuil d'alerte : ");
                int t = Integer.parseInt(sc.nextLine().trim());
                reportService.printLowStockAlert(t);
            }
        }
    }

    // ── Chargement CSV ───────────────────────────────────────────────────────

    private static void seedDemoData() throws SQLException {
        if (!productService.getAllProducts().isEmpty()) return;
        loadProductsFromCsv("data/products.csv");
    }

    private static void loadProductsFromCsv(String filePath) {
        java.io.File file = new java.io.File(filePath);
        if (!file.exists()) {
            System.out.println("Fichier CSV introuvable : " + filePath);
            return;
        }
        int loaded = 0, skipped = 0;
        try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(file))) {
            String line;
            boolean header = true;
            while ((line = br.readLine()) != null) {
                if (header) { header = false; continue; } // skip header
                line = line.trim();
                if (line.isBlank()) continue;
                String[] cols = line.split(";");
                if (cols.length < 4) {
                    System.out.println("Ligne ignorée (format invalide) : " + line);
                    skipped++;
                    continue;
                }
                try {
                    String ref   = cols[0].trim();
                    String name  = cols[1].trim();
                    double price = Double.parseDouble(cols[2].trim());
                    int stock    = Integer.parseInt(cols[3].trim());
                    productService.createProduct(ref, name, price, stock);
                    loaded++;
                } catch (Exception e) {
                    System.out.println("Ligne ignorée (" + e.getMessage() + ") : " + line);
                    skipped++;
                }
            }
        } catch (java.io.IOException e) {
            System.out.println("Erreur lecture CSV : " + e.getMessage());
            return;
        }
        System.out.println(loaded + " produits chargés depuis " + filePath
            + (skipped > 0 ? " (" + skipped + " lignes ignorées)" : ""));
    }
}
