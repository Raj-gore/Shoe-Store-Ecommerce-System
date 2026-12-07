
package com.shoestore.api;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import com.shoestore.api.exception.InvalidOrderStatusException;
import com.shoestore.api.exception.BadRequestException;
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

import com.shoestore.api.service.OrderService;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductVariantRepository variantRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private OrderService orderService;

    private Product product;
    private ProductVariant variant;
    private User user;

    @BeforeEach
    void setUp() {

        user = new User();
        user.setName("Raj");
        user.setEmail("raj@gmail.com");
        user.setRole("CUSTOMER");

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "raj@gmail.com",
                        null,
                        List.of()
                )
        );

        when(userRepository.findByEmail("raj@gmail.com"))
                .thenReturn(Optional.of(user));

        product = new Product();
        product.setId(1);
        product.setName("Air Max");
        product.setBrand("Nike");
        product.setPrice(new BigDecimal("5000"));

        variant = new ProductVariant();
        variant.setId(1);
        variant.setProduct(product);
        variant.setSize(9);
        variant.setStockQuantity(10);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private Order createOrder() {

        Order order = new Order();

        order.setCustomerName("Old Customer");
        order.setEmail("old@example.com");

        OrderItem item = new OrderItem();
        item.setProductId(1);
        item.setVariantId(1);
        item.setQuantity(2);

        order.setItems(new ArrayList<>(List.of(item)));

        return order;
    }

    // PLACE ORDER TESTS

    @Test
    void placeOrder_success() {

        Order order = createOrder();

        when(productRepository.findById(1))
                .thenReturn(Optional.of(product));

        when(variantRepository.findByIdForUpdate(1))
                .thenReturn(Optional.of(variant));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Order result = orderService.placeOrder(order);

        assertEquals("CONFIRMED", result.getOrderStatus());

        assertEquals(0,
                new BigDecimal("10000").compareTo(result.getTotalAmount()));

        assertEquals("Air Max", result.getItems().get(0).getProductName());

        assertEquals(new BigDecimal("5000"),
                result.getItems().get(0).getPrice());

        assertEquals(8, variant.getStockQuantity());

        assertEquals("Raj", result.getCustomerName());
        assertEquals("raj@gmail.com", result.getEmail());
        assertEquals(user, result.getUser());

        verify(orderRepository).save(order);
        verify(variantRepository).save(variant);
    }

    @Test
    void placeOrder_nullOrder_throwsException() {
        assertThrows(BadRequestException.class,
                () -> orderService.placeOrder(null));
    }

    @Test
    void placeOrder_emptyCart_throwsException() {

        Order order = createOrder();
        order.setItems(new ArrayList<>());

        assertThrows(BadRequestException.class,
                () -> orderService.placeOrder(order));
    }

    @Test
    void placeOrder_nullItem_throwsException() {

        Order order = createOrder();
        order.setItems(new ArrayList<>());
        order.getItems().add(null);

        assertThrows(BadRequestException.class,
                () -> orderService.placeOrder(order));
    }

    @Test
    void placeOrder_invalidQuantity_throwsException() {

        Order order = createOrder();
        order.getItems().get(0).setQuantity(0);

        assertThrows(BadRequestException.class,
                () -> orderService.placeOrder(order));
    }

    @Test
    void placeOrder_invalidVariantId_throwsException() {

        Order order = createOrder();
        order.getItems().get(0).setVariantId(0);

        assertThrows(BadRequestException.class,
                () -> orderService.placeOrder(order));
    }

    @Test
    void placeOrder_duplicateVariant_throwsException() {

        Order order = createOrder();

        OrderItem secondItem = new OrderItem();
        secondItem.setProductId(1);
        secondItem.setVariantId(1);
        secondItem.setQuantity(1);

        order.getItems().add(secondItem);

        when(productRepository.findById(1))
                .thenReturn(Optional.of(product));

        when(variantRepository.findByIdForUpdate(1))
                .thenReturn(Optional.of(variant));

        assertThrows(BadRequestException.class,
                () -> orderService.placeOrder(order));
    }

    @Test
    void placeOrder_productNotFound_throwsException() {

        Order order = createOrder();

        when(productRepository.findById(1))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> orderService.placeOrder(order));
    }

    @Test
    void placeOrder_variantNotFound_throwsException() {

        Order order = createOrder();

        when(productRepository.findById(1))
                .thenReturn(Optional.of(product));

        when(variantRepository.findByIdForUpdate(1))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> orderService.placeOrder(order));
    }

    @Test
    void placeOrder_insufficientStock_throwsException() {

        Order order = createOrder();
        order.getItems().get(0).setQuantity(20);

        when(productRepository.findById(1))
                .thenReturn(Optional.of(product));

        when(variantRepository.findByIdForUpdate(1))
                .thenReturn(Optional.of(variant));

        assertThrows(BadRequestException.class,
                () -> orderService.placeOrder(order));

        assertEquals(10, variant.getStockQuantity());
    }

    @Test
    void placeOrder_loggedInCustomerDetailsAreUsed() {

        Order order = createOrder();

        when(productRepository.findById(1))
                .thenReturn(Optional.of(product));

        when(variantRepository.findByIdForUpdate(1))
                .thenReturn(Optional.of(variant));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Order result = orderService.placeOrder(order);

        assertEquals("Raj", result.getCustomerName());
        assertEquals("raj@gmail.com", result.getEmail());
    }

    // GET ALL ORDERS TESTS

    @Test
    void getAllOrders_success() {

        List<Order> orders = List.of(createOrder());

        when(orderRepository.findAllWithItems()).thenReturn(orders);

        List<Order> result = orderService.getAllOrders();

        assertEquals(1, result.size());
        verify(orderRepository).findAllWithItems();
    }

    @Test
    void getAllOrders_emptyList() {

        when(orderRepository.findAllWithItems()).thenReturn(List.of());

        List<Order> result = orderService.getAllOrders();

        assertTrue(result.isEmpty());
    }

    // GET ORDER BY ID TESTS

    @Test
    void getOrderById_success() {

        Order order = createOrder();
        order.setId(1);

        when(orderRepository.findByIdWithItems(1))
                .thenReturn(Optional.of(order));

        Order result = orderService.getOrderById(1);

        assertEquals(1, result.getId());
    }

    @Test
    void getOrderById_notFound() {

        when(orderRepository.findByIdWithItems(99))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> orderService.getOrderById(99));
    }

    @Test
    void getOrderById_invalidId() {

        assertThrows(BadRequestException.class,
                () -> orderService.getOrderById(0));
    }

    // UPDATE ORDER STATUS TESTS

    @Test
    void updateOrderStatus_confirmedToShipped() {

        Order order = createOrder();
        order.setId(1);
        order.setOrderStatus("CONFIRMED");

        when(orderRepository.findByIdForUpdate(1))
                .thenReturn(Optional.of(order));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Order result = orderService.updateOrderStatus(1, "SHIPPED");

        assertEquals("SHIPPED", result.getOrderStatus());
    }

    @Test
    void updateOrderStatus_shippedToDelivered() {

        Order order = createOrder();
        order.setId(1);
        order.setOrderStatus("SHIPPED");

        when(orderRepository.findByIdForUpdate(1))
                .thenReturn(Optional.of(order));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Order result = orderService.updateOrderStatus(1, "DELIVERED");

        assertEquals("DELIVERED", result.getOrderStatus());
    }

    @Test
    void updateOrderStatus_invalidStatus() {

        Order order = createOrder();
        order.setId(1);
        order.setOrderStatus("CONFIRMED");

        when(orderRepository.findByIdForUpdate(1))
                .thenReturn(Optional.of(order));

        assertThrows(InvalidOrderStatusException.class,
                () -> orderService.updateOrderStatus(1, "PENDING"));
    }

    @Test
    void updateOrderStatus_confirmedToDelivered_notAllowed() {

        Order order = createOrder();
        order.setId(1);
        order.setOrderStatus("CONFIRMED");

        when(orderRepository.findByIdForUpdate(1))
                .thenReturn(Optional.of(order));

        assertThrows(InvalidOrderStatusException.class,
                () -> orderService.updateOrderStatus(1, "DELIVERED"));
    }

    @Test
    void updateOrderStatus_cancelled_restoresStock() {

        Order order = createOrder();
        order.setId(1);
        order.setOrderStatus("CONFIRMED");

        when(orderRepository.findByIdForUpdate(1))
                .thenReturn(Optional.of(order));

        when(variantRepository.findByIdForUpdate(1))
                .thenReturn(Optional.of(variant));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Order result = orderService.updateOrderStatus(1, "CANCELLED");

        assertEquals("CANCELLED", result.getOrderStatus());
        assertEquals(12, variant.getStockQuantity());

        verify(variantRepository).save(variant);
        verify(orderRepository).save(order);
    }
}
