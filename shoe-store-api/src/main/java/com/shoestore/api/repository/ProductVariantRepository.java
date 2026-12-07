
package com.shoestore.api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import com.shoestore.api.model.ProductVariant;

public interface ProductVariantRepository
        extends JpaRepository<ProductVariant, Integer> {

    boolean existsByProduct_IdAndSize(int productId, int size);

    List<ProductVariant> findByProduct_Id(int productId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT pv FROM ProductVariant pv WHERE pv.id = :id")
    Optional<ProductVariant> findByIdForUpdate(@Param("id") int id);
}
