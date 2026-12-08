
package com.shoestore.api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.shoestore.api.model.ProductVariant;

public interface ProductVariantRepository
        extends JpaRepository<ProductVariant, Integer> {

    boolean existsByProduct_IdAndSize(int productId, int size);

    List<ProductVariant> findByProduct_Id(int productId);

    @Query(value = "SELECT * FROM product_variant WHERE id = :id FOR UPDATE",
           nativeQuery = true)
    Optional<ProductVariant> findByIdForUpdate(@Param("id") int id);
}
