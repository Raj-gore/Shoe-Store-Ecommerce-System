
package com.shoestore.api.service;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.shoestore.api.model.Product;
import com.shoestore.api.model.ProductVariant;
import com.shoestore.api.repository.ProductRepository;
import com.shoestore.api.exception.ProductNotFoundException;
import com.shoestore.api.exception.BadRequestException;
import com.shoestore.api.repository.OrderItemRepository;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final OrderItemRepository orderItemRepository;
    public ProductService(
            ProductRepository productRepository,
            OrderItemRepository orderItemRepository) {

        this.productRepository = productRepository;
        this.orderItemRepository = orderItemRepository;
    }
    public Product addProduct(Product product) {

        validateProduct(product);
        validateVariants(product);

        for (ProductVariant variant : product.getVariants()) {
            variant.setProduct(product);
        }

        return productRepository.save(product);
    }

    private void validateVariants(Product product) {

        if (product.getVariants() == null || product.getVariants().isEmpty()) {
            throw new BadRequestException(
                    "At least one shoe size is required");
        }

        Set<Integer> sizes = new HashSet<>();

        for (ProductVariant variant : product.getVariants()) {

            if (variant == null) {
                throw new BadRequestException(
                        "Product variant cannot be empty");
            }

            if (variant.getSize() < 1 || variant.getSize() > 20) {
                throw new BadRequestException(
                        "Shoe size must be between 1 and 20");
            }

            if (variant.getStockQuantity() < 0) {
                throw new BadRequestException(
                        "Stock cannot be negative");
            }

            if (!sizes.add(variant.getSize())) {
                throw new BadRequestException(
                        "Duplicate shoe size: " + variant.getSize());
            }
        }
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

        List<ProductVariant> variants = product.getVariants();

        for (ProductVariant variant : variants) {

            if (orderItemRepository.existsByVariantId(variant.getId())) {
                throw new BadRequestException(
                        "Cannot delete product. It is already associated with an order.");
            }
        }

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
