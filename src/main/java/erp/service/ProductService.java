package erp.service;

import erp.model.Product;
import erp.repository.ProductRepository;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ProductService {

    private final ProductRepository repo;

    public ProductService() throws SQLException {
        this.repo = new ProductRepository();
    }

    public Product createProduct(String reference, String name, double price, int stock) throws SQLException {
        if (reference == null || reference.isBlank()) throw new IllegalArgumentException("Référence invalide");
        if (price < 0) throw new IllegalArgumentException("Prix invalide");
        if (stock < 0) throw new IllegalArgumentException("Stock invalide");
        if (repo.findByReference(reference).isPresent())
            throw new IllegalArgumentException("Référence déjà existante : " + reference);
        return repo.save(new Product(reference, name, price, stock));
    }

    public Product updateProduct(int id, String name, double price, int stock) throws SQLException {
        Product p = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Produit introuvable"));
        p.setName(name);
        p.setPrice(price);
        p.setStock(stock);
        repo.update(p);
        return p;
    }

    public List<Product> getAllProducts() throws SQLException {
        return repo.findAll();
    }

    public Optional<Product> getById(int id) throws SQLException {
        return repo.findById(id);
    }

    public List<Product> getLowStockProducts(int threshold) throws SQLException {
        return repo.findLowStock(threshold);
    }
}
