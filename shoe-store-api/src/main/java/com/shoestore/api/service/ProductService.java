
package com.shoestore.api.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.shoestore.api.model.Product;
import com.shoestore.api.repository.ProductRepository;
import com.shoestore.api.exception.ProductNotFoundException;
import com.shoestore.api.exception.BadRequestException;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product addProduct(Product product) {
        validateProduct(product);
        return productRepository.save(product);
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Optional<Product> getProductById(int id) {
        validateId(id);
        return productRepository.findById(id);
    }

    public Product updateProduct(int id, Product updatedProduct) {

        validateId(id);

        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product not found with ID: " + id));

        validateProduct(updatedProduct);

        existingProduct.setName(updatedProduct.getName());
        existingProduct.setBrand(updatedProduct.getBrand());
        existingProduct.setPrice(updatedProduct.getPrice());
        existingProduct.setImageUrl(updatedProduct.getImageUrl());

        return productRepository.save(existingProduct);
    }

    public void deleteProduct(int id) {

        validateId(id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product not found with ID: " + id));

        productRepository.delete(product);
    }

    private void validateProduct(Product product) {

        if (product == null) {
            throw new BadRequestException("Product cannot be empty");
        }

        if (product.getName() == null || product.getName().isBlank()) {
            throw new BadRequestException("Product name is required");
        }

        if (product.getBrand() == null || product.getBrand().isBlank()) {
            throw new BadRequestException("Product brand is required");
        }

        if (product.getPrice() == null ||
                product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException(
                    "Product price must be greater than zero");
        }
    }

    private void validateId(int id) {

        if (id <= 0) {
            throw new BadRequestException(
                    "ID must be greater than zero");
        }
    }
}
