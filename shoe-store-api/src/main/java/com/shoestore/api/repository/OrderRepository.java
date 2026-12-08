
package com.shoestore.api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.shoestore.api.model.Order;

public interface OrderRepository extends JpaRepository<Order, Integer> {

    @EntityGraph(attributePaths = {"items", "user"})
    List<Order> findByUserEmail(String email);

    @EntityGraph(attributePaths = {"items", "user"})
    Optional<Order> findByIdAndUserEmail(int id, String email);

    @Query(value = "SELECT * FROM customer_orders WHERE id = :id FOR UPDATE",
           nativeQuery = true)
    Optional<Order> findByIdForUpdate(@Param("id") int id);

    @EntityGraph(attributePaths = {"items", "user"})
    @Query("SELECT o FROM Order o")
    List<Order> findAllWithItems();

    @EntityGraph(attributePaths = {"items", "user"})
    @Query("SELECT o FROM Order o WHERE o.id = :id")
    Optional<Order> findByIdWithItems(@Param("id") int id);
}
