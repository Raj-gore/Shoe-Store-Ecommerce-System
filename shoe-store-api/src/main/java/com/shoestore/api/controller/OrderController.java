
package com.shoestore.api.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import com.shoestore.api.model.Order;
import com.shoestore.api.service.OrderService;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // CUSTOMER: Place an order
    @PostMapping
    public Order placeOrder(@RequestBody Order order) {
        return orderService.placeOrder(order);
    }

    // ADMIN: Get all orders
    @GetMapping
    public List<Order> getAllOrders() {
        return orderService.getAllOrders();
    }

    // ADMIN: Get any order; CUSTOMER: Get only their own order
    @GetMapping("/{id}")
    public Order getOrderById(
            @PathVariable int id,
            Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals);

        if (isAdmin) {
            return orderService.getOrderById(id);
        }

        return orderService.getMyOrderById(id);
    }

    // ADMIN: Update order status
    @PutMapping("/{id}/status")
    public Order updateOrderStatus(
            @PathVariable int id,
            @RequestBody UpdateOrderStatusRequest request) {

        return orderService.updateOrderStatus(id, request.getStatus());
    }
 // CUSTOMER: Get only logged-in customer's orders
    @GetMapping("/my-orders")
    public List<Order> getMyOrders() {
        return orderService.getMyOrders();
    }
}
