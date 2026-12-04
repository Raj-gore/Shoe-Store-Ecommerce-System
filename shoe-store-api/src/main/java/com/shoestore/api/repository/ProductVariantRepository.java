package com.shoestore.api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shoestore.api.model.ProductVariant;

public interface ProductVariantRepository
        extends JpaRepository<ProductVariant, Integer> {

    boolean existsByProduct_IdAndSize(int productId, int size);

    List<ProductVariant> findByProduct_Id(int productId);
}