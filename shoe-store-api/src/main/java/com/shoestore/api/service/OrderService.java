
package com.shoestore.api.service;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shoestore.api.exception.BadRequestException;
import com.shoestore.api.exception.InvalidOrderStatusException;
import com.shoestore.api.exception.ResourceNotFoundException;
import com.shoestore.api.model.Order;
import com.shoestore.api.model.OrderItem;
import com.shoestore.api.model.Product;
import com.shoestore.api.model.ProductVariant;
import com.shoestore.api.model.User;
import com.shoestore.api.repository.OrderRepository;
import com.shoestore.api.repository.ProductRepository;
import com.shoestore.api.repository.ProductVariantRepository;
import com.shoestore.api.repository.UserRepository;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final ProductVariantRepository variantRepository;
    private final UserRepository userRepository;

    public OrderService(
            OrderRepository orderRepository,
            ProductRepository productRepository,
            ProductVariantRepository variantRepository,
            UserRepository userRepository) {

        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.variantRepository = variantRepository;
        this.userRepository = userRepository;
    }

    // Place a new order and reduce stock
    @Transactional
    public Order placeOrder(Order order) {

        if (order == null) {
            throw new BadRequestException("Order cannot be empty");
        }

        // Get the currently logged-in customer's email
        String loggedInEmail = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        User user = userRepository.findByEmail(loggedInEmail)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Logged-in user not found"));

        // Set customer details from the authenticated account
        order.setUser(user);
        order.setCustomerName(user.getName());
        order.setEmail(user.getEmail());

        if (order.getItems() == null || order.getItems().isEmpty()) {
            throw new BadRequestException("Cart cannot be empty");
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        Set<Integer> selectedVariantIds = new HashSet<>();

        for (OrderItem item : order.getItems()) {

            if (item == null) {
                throw new BadRequestException("Order item cannot be empty");
            }

            if (item.getQuantity() <= 0) {
                throw new BadRequestException(
                        "Quantity must be greater than zero");
            }

            if (item.getVariantId() <= 0) {
                throw new BadRequestException(
                        "A valid product variant is required");
            }

            if (!selectedVariantIds.add(item.getVariantId())) {
                throw new BadRequestException(
                        "Duplicate shoe size found in the order");
            }

            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Product not found with ID: "
                                    + item.getProductId()));

            // Lock the variant row while checking and updating stock
            ProductVariant variant = variantRepository.findByIdForUpdate(
                    item.getVariantId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Product variant not found with ID: "
                                    + item.getVariantId()));

            if (variant.getProduct() == null
                    || variant.getProduct().getId() != product.getId()) {
                throw new BadRequestException(
                        "Selected size does not belong to this product");
            }

            if (variant.getStockQuantity() < item.getQuantity()) {
                throw new BadRequestException(
                        "Insufficient stock for shoe size: "
                                + variant.getSize());
            }

            variant.setStockQuantity(
                    variant.getStockQuantity() - item.getQuantity());

            variantRepository.save(variant);

            item.setProductName(product.getName());
            item.setPrice(product.getPrice());
            item.setOrder(order);

            totalAmount = totalAmount.add(
                    product.getPrice().multiply(
                            BigDecimal.valueOf(item.getQuantity())
                    )
            );
        }

        order.setTotalAmount(totalAmount);
        order.setOrderStatus("CONFIRMED");

        return orderRepository.save(order);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAllWithItems();
    }

    // Get orders of the logged-in customer
    public List<Order> getMyOrders() {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return orderRepository.findByUserEmail(email);
    }

    // Get a specific order belonging to the logged-in customer
    public Order getMyOrderById(int id) {

        validateOrderId(id);

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return orderRepository.findByIdAndUserEmail(id, email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found with ID: " + id));
    }

 // Get order by ID
    public Order getOrderById(int id) {

        validateOrderId(id);

        return orderRepository.findByIdWithItems(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found with ID: " + id));
    }
    // Update order status
    @Transactional
    public Order updateOrderStatus(int id, String status) {

        validateOrderId(id);

        Order order = orderRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found with ID: " + id));

        if (status == null || status.trim().isEmpty()) {
            throw new InvalidOrderStatusException(
                    "Order status is required");
        }

        String newStatus = status.trim().toUpperCase();
        String currentStatus = order.getOrderStatus();

        List<String> validStatuses = List.of(
                "CONFIRMED",
                "SHIPPED",
                "DELIVERED",
                "CANCELLED"
        );

        if (!validStatuses.contains(newStatus)) {
            throw new InvalidOrderStatusException(
                    "Invalid order status. Allowed statuses: "
                            + validStatuses);
        }

        if ("DELIVERED".equals(currentStatus)
                || "CANCELLED".equals(currentStatus)) {
            throw new InvalidOrderStatusException(
                    "Order status cannot be changed from "
                            + currentStatus);
        }

        if ("CONFIRMED".equals(currentStatus)
                && !List.of("SHIPPED", "CANCELLED").contains(newStatus)) {
            throw new InvalidOrderStatusException(
                    "CONFIRMED order can only be SHIPPED or CANCELLED");
        }

        if ("SHIPPED".equals(currentStatus)
                && !List.of("DELIVERED", "CANCELLED").contains(newStatus)) {
            throw new InvalidOrderStatusException(
                    "SHIPPED order can only be DELIVERED or CANCELLED");
        }

        // Restore stock when order is cancelled
        if ("CANCELLED".equals(newStatus)) {

            for (OrderItem item : order.getItems()) {

                if (item.getVariantId() <= 0) {
                    throw new BadRequestException(
                            "Cannot restore stock: invalid variant ID");
                }

                ProductVariant variant = variantRepository.findByIdForUpdate(
                        item.getVariantId())
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Product variant not found with ID: "
                                        + item.getVariantId()));

                variant.setStockQuantity(
                        variant.getStockQuantity() + item.getQuantity());

                variantRepository.save(variant);
            }
        }

        order.setOrderStatus(newStatus);

        return orderRepository.save(order);
    }

    private void validateOrderId(int id) {
        if (id <= 0) {
            throw new BadRequestException(
                    "Order ID must be greater than zero");
        }
    }
}
