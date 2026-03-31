package com.cafe.management.service;

import com.cafe.management.model.Product;
import com.cafe.management.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ProductService {
    @Autowired
    private ProductRepository productRepository;

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public void saveProduct(Product product) {
        productRepository.save(product);
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    // Trong ProductService.java
    public Product findByName(String name) {
        // Giả sử bạn đã thêm hàm findByName trong ProductRepository
        return productRepository.findByName(name);
    }
}