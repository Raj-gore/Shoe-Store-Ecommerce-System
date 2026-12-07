package com.shoestore.api.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.shoestore.api.model.Product;
import com.shoestore.api.model.ProductVariant;
import com.shoestore.api.repository.ProductRepository;
import com.shoestore.api.repository.ProductVariantRepository;
import com.shoestore.api.exception.BadRequestException;
import com.shoestore.api.exception.ProductNotFoundException;
import com.shoestore.api.exception.ResourceNotFoundException;
import com.shoestore.api.repository.OrderItemRepository;

@Service
public class ProductVariantService {

    private final ProductVariantRepository variantRepository;
    private final ProductRepository productRepository;
    private final OrderItemRepository orderItemRepository;
    
    public ProductVariantService(
            ProductVariantRepository variantRepository,
            ProductRepository productRepository,
            OrderItemRepository orderItemRepository) {

        this.variantRepository = variantRepository;
        this.productRepository = productRepository;
        this.orderItemRepository = orderItemRepository;
    }
    // Add size variant for a product
    public ProductVariant addVariant(int productId, ProductVariant variant) {

        if (productId <= 0) {
            throw new BadRequestException("Invalid product ID");
        }

        if (variant == null) {
            throw new BadRequestException("Variant cannot be empty");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product not found with ID: " + productId));

        if (variant.getSize() < 1 || variant.getSize() > 20) {
            throw new BadRequestException(
                    "Shoe size must be between 1 and 20");
        }

        if (variant.getStockQuantity() < 0) {
            throw new BadRequestException(
                    "Stock cannot be negative");
        }

        if (variantRepository.existsByProduct_IdAndSize(
                productId, variant.getSize())) {
            throw new BadRequestException(
                    "This shoe size already exists for this product");
        }

        variant.setProduct(product);
        return variantRepository.save(variant);
    }

    // Get all size variants
    public List<ProductVariant> getAllVariants() {
        return variantRepository.findAll();
    }

    // Delete a size variant
    public void deleteVariant(int variantId) {

        if (variantId <= 0) {
            throw new BadRequestException("Invalid variant ID");
        }

        ProductVariant variant = variantRepository.findById(variantId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Variant not found with ID: " + variantId));

        if (orderItemRepository.existsByVariantId(variantId)) {
            throw new BadRequestException(
                    "Cannot delete variant because it is used in existing orders");
        }

        variantRepository.delete(variant);
    }
    // Get variants by product ID
    public List<ProductVariant> getVariantsByProductId(int productId) {

        if (productId <= 0) {
            throw new BadRequestException("Invalid product ID");
        }

        if (!productRepository.existsById(productId)) {
            throw new ProductNotFoundException(
                    "Product not found with ID: " + productId);
        }

        return variantRepository.findByProduct_Id(productId);
    }
}
