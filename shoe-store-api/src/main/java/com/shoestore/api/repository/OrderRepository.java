package com.shoestore.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.shoestore.api.model.Order;

public interface OrderRepository extends JpaRepository<Order, Integer> {

}