package com.shoestore.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.shoestore.api.model.OrderItem;

public interface OrderItemRepository
        extends JpaRepository<OrderItem, Integer> {

    boolean existsByVariantId(int variantId);
}