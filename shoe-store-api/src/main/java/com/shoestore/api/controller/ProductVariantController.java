package com.shoestore.api.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.shoestore.api.model.ProductVariant;
import com.shoestore.api.service.ProductVariantService;

@RestController
@RequestMapping("/products")
public class ProductVariantController {

    private final ProductVariantService variantService;

    public ProductVariantController(ProductVariantService variantService) {
        this.variantService = variantService;
    }

    // Add size and stock for a product
    @PostMapping("/{productId}/variants")
    public ProductVariant addVariant(
            @PathVariable int productId,
            @RequestBody ProductVariant variant) {
        return variantService.addVariant(productId, variant);
    }

    // Get all size variants
    @GetMapping("/variants")
    public List<ProductVariant> getAllVariants() {
        return variantService.getAllVariants();
    }
 // Delete a size variant
    @DeleteMapping("/variants/{variantId}")
    public String deleteVariant(@PathVariable int variantId) {

        variantService.deleteVariant(variantId);

        return "Product variant deleted successfully";
    }
    @GetMapping("/{productId}/variants")
    public List<ProductVariant> getVariantsByProductId(
            @PathVariable int productId) {
        return variantService.getVariantsByProductId(productId);
    }
}