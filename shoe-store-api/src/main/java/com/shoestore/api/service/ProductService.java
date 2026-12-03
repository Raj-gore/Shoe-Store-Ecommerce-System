
package com.shoestore.api.service;

import org.springframework.stereotype.Service;

import com.shoestore.api.model.Product;
import com.shoestore.api.repository.ProductRepository;
import com.shoestore.api.exception.ProductNotFoundException;

import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product addProduct(Product product) {
        return productRepository.save(product);
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Optional<Product> getProductById(int id) {
        return productRepository.findById(id);
    }

    	public Product updateProduct(int id, Product updatedProduct) {

    	    Product existingProduct = productRepository.findById(id)
    	            .orElseThrow(() -> new ProductNotFoundException(
    	                    "Product not found with ID: " + id));

    	    existingProduct.setName(updatedProduct.getName());
    	    existingProduct.setBrand(updatedProduct.getBrand());
    	    existingProduct.setPrice(updatedProduct.getPrice());
    	    existingProduct.setImageUrl(updatedProduct.getImageUrl());

    	    return productRepository.save(existingProduct);
    	}

    public void deleteProduct(int id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product not found with ID: " + id));

        productRepository.delete(product);
    }
}
