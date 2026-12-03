package com.shoestore.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.shoestore.api.model.Product;

public interface ProductRepository extends JpaRepository<Product, Integer> {

}