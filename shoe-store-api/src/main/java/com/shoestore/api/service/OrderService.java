
package com.shoestore.api.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.shoestore.api.model.Order;
import com.shoestore.api.model.OrderItem;
import com.shoestore.api.model.Product;
import com.shoestore.api.repository.OrderRepository;
import com.shoestore.api.repository.ProductRepository;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository,
                        ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    public Order placeOrder(Order order) {

        if (order.getCustomerName() == null ||
                order.getCustomerName().trim().isEmpty()) {
            throw new RuntimeException("Customer name is required");
        }

        if (order.getEmail() == null ||
                order.getEmail().trim().isEmpty()) {
            throw new RuntimeException("Email is required");
        }

        if (!order.getEmail().trim()
                .matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new RuntimeException("Please enter a valid email");
        }

        if (order.getItems() == null || order.getItems().isEmpty()) {
            throw new RuntimeException("Cart cannot be empty");
        }

        double totalAmount = 0;

        for (OrderItem item : order.getItems()) {

            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new RuntimeException(
                            "Product not found with ID: " + item.getProductId()));

            if (item.getQuantity() <= 0) {
                throw new RuntimeException(
                        "Quantity must be greater than zero");
            }

            item.setProductName(product.getName());
            item.setPrice(product.getPrice());

            item.setOrder(order);

            totalAmount += product.getPrice() * item.getQuantity();
        }

        order.setTotalAmount(totalAmount);
        order.setOrderStatus("CONFIRMED");

        return orderRepository.save(order);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
    public Order getOrderById(int id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Order not found with ID: " + id));
    }
}
