package com.bms.service;

import com.bms.dao.ProductDAO;
import com.bms.model.Product;

import java.util.List;

public class ProductService {

    private final ProductDAO productDAO = new ProductDAO();

    public boolean addProduct(String name, double price, int stock) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Product name cannot be empty.");
        if (name.trim().length() < 2)
            throw new IllegalArgumentException("Product name must be at least 2 characters.");
        if (price <= 0)
            throw new IllegalArgumentException("Price must be greater than 0.");
        if (price > 10_000_000)
            throw new IllegalArgumentException("Price value is unrealistically high.");
        if (stock < 0)
            throw new IllegalArgumentException("Stock cannot be negative.");
        if (stock > 1_000_000)
            throw new IllegalArgumentException("Stock value is unrealistically high.");
        return productDAO.addProduct(name.trim(), price, stock);
    }

    public boolean updateProduct(int id, String name, double price, int stock) {
        if (id <= 0)
            throw new IllegalArgumentException("Invalid product ID.");
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Product name cannot be empty.");
        if (price <= 0)
            throw new IllegalArgumentException("Price must be greater than 0.");
        if (stock < 0)
            throw new IllegalArgumentException("Stock cannot be negative.");
        return productDAO.updateProduct(id, name.trim(), price, stock);
    }

    public boolean deleteProduct(int id) {
        if (id <= 0)
            throw new IllegalArgumentException("Invalid product ID.");
        return productDAO.deleteProduct(id);
    }

    public List<Product> getAllProducts() {
        return productDAO.getAllProducts();
    }

    public int getTotalProductsCount() {
        return productDAO.getTotalProductsCount();
    }

    public int getLowStockCount() {
        return productDAO.getLowStockCount();
    }
}