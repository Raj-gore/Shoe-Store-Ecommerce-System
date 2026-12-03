package com.shoestore.api.controller;

import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @GetMapping("/hello")
    public String hello() {
        return "Hello! Shoe Store Spring Boot API is running.";
    }

    @GetMapping("/about")
    public String about() {
        return "Welcome to Shoe Store API";
    }
    @GetMapping("/hello/products/{id}")
    public String getProduct(@PathVariable int id) {
        return "Product ID: " + id;
    }
    @GetMapping("/search")
    public String searchProduct(
            @RequestParam(required = false) String name) {
        if (name == null || name.isBlank()) {
            return "Please enter product name";
        }
        return "Searching product: " + name;
    }
}