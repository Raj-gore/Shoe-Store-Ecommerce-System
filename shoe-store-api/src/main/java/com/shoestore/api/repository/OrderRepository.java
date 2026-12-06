package com.shoestore.api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.shoestore.api.model.Order;

public interface OrderRepository extends JpaRepository<Order, Integer> {

    List<Order> findByUserEmail(String email);

    Optional<Order> findByIdAndUserEmail(int id, String email);
}