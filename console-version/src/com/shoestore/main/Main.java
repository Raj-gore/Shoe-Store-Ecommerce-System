package com.shoestore.main;

import java.util.ArrayList;
import com.shoestore.service.ProductService;
import com.shoestore.model.Product;

import com.shoestore.model.Admin;
import com.shoestore.model.Customer;
import com.shoestore.model.Order;
import com.shoestore.model.User;
import com.shoestore.service.CustomerService;
import com.shoestore.service.OrderService;
import com.shoestore.service.ShoppingCart;
import com.shoestore.model.CartItem;
public class Main {

    public static void main(String[] args) {
    	
    // DAY 1 - PROJECT SETUP
    	// Packages and project structure setup (no console output)
    	
    // DAY 2 - USER, CUSTOMER & ADMIN
    	System.out.println("\n========== DAY 2: USER, CUSTOMER & ADMIN ==========");
        User user = new User(101, "Mangesh", "mangesh@gmail.com", "9876543210");

        System.out.println("User ID: " + user.getUserId());
        System.out.println("Name: " + user.getName());
        System.out.println("Email: " + user.getEmail());
        System.out.println("Phone: " + user.getPhoneNo());

        Customer customer = new Customer(102, "Dipak", "dipak@gmail.com", "9876543211");

        System.out.println("Customer User ID: " + customer.getUserId());
        System.out.println("Customer Name: " + customer.getName());
        System.out.println("Customer Email: " + customer.getEmail());
        System.out.println("Customer Phone: " + customer.getPhoneNo());
        
        Admin admin = new Admin(103, "Rushikesh", "rushikesh@gmail.com", "7852369546");

        System.out.println("Admin User ID: " + admin.getUserId());
        System.out.println("Admin Name: " + admin.getName());
        System.out.println("Admin Email: " + admin.getEmail());
        System.out.println("Admin Phone: " + admin.getPhoneNo());

    // DAY 3 - CUSTOMER REGISTRATION
        System.out.println("\n========== DAY 3: CUSTOMER REGISTRATION ==========");

        CustomerService customerService = new CustomerService();

        Customer c1 = new Customer(101, "Mangesh", "mangesh@gmail.com", "9876543210");
        Customer c2 = new Customer(102, "Dipak", "dipak@gmail.com", "9876543211");
        Customer c3 = new Customer(103, "Rahul", "mangesh@gmail.com", "9876543212");
        Customer c4 = new Customer(104, "Rohit", " ", "9876543213");

        System.out.println("Mangesh Registration: " + customerService.registerCustomer(c1));
        System.out.println("Dipak Registration: " + customerService.registerCustomer(c2));
        System.out.println("Duplicate Email Registration: " + customerService.registerCustomer(c3));
        System.out.println("Blank Email Registration: " + customerService.registerCustomer(c4));

    // DAY 4 - DISPLAY CUSTOMERS
        System.out.println("\n========== DAY 4: DISPLAY CUSTOMERS ==========");

        // Retrieve all registered customers
        ArrayList<Customer> customerList = customerService.getAllCustomers();

        for (Customer customerDetails : customerList) {

            System.out.println("ID: " + customerDetails.getUserId());
            System.out.println("Name: " + customerDetails.getName());
            System.out.println("Email: " + customerDetails.getEmail());
            System.out.println("Phone: " + customerDetails.getPhoneNo());
            System.out.println("----------------------");
        }

    // DAY 5 - PRODUCT CATALOG
        System.out.println("\n========== DAY 5: PRODUCT CATALOG ==========");

        Product p1 = new Product(101, "Air Max", "Nike", 5999, "Running", 10);
        Product p2 = new Product(102, "Ultraboost", "Adidas", 7999, "Running", 5);

     // DAY 6 - PRODUCT SERVICE
        System.out.println("\n========== DAY 6: PRODUCT SERVICE ==========");
        ProductService productService = new ProductService();

        productService.addProduct(p1);
        productService.addProduct(p2);

        ArrayList<Product> productList = productService.getAllProducts();

        System.out.println("Total products: " + productList.size());

        for (Product product : productList) {

            System.out.println("Product ID: " + product.getProductId());
            System.out.println("Name: " + product.getName());
            System.out.println("Brand: " + product.getBrand());
            System.out.println("Price: " + product.getPrice());
            System.out.println("Category: " + product.getCategory());
            System.out.println("----------------------");

        } 
            
     // DAY 7 - DUPLICATE PRODUCT ID TEST
        System.out.println("\n========== DAY 7: DUPLICATE PRODUCT ID TEST ==========");
        Product p3 = new Product(101, "Jordan", "Nike", 8999.0, "Casual", 10);
        productService.addProduct(p3);
        System.out.println("Total products after duplicate attempt: "
                + productService.getAllProducts().size());

        Product foundProduct = productService.getProductById(999);
        if (foundProduct != null) {
            System.out.println("Product Found!");
            System.out.println("Name: " + foundProduct.getName());
            System.out.println("Brand: " + foundProduct.getBrand());
            System.out.println("Price: " + foundProduct.getPrice());
        } else {
            System.out.println("Product not found!");
        }
        
        ArrayList<Product> searchResults = productService.searchProductsByName("Puma");
        if (searchResults.isEmpty()) {
            System.out.println("No products found!");
        } else {
            for (Product product : searchResults) {
                System.out.println("Product Name: " + product.getName());
                System.out.println("Brand: " + product.getBrand());
                System.out.println("Price: " + product.getPrice());
                System.out.println("----------------------");
            }
        }
        
     // DAY 7 - SHOPPING CART TEST

        ShoppingCart cart = new ShoppingCart();

        cart.addToCart(p1, 2);
        cart.addToCart(p1, 1);
        cart.addToCart(p2, 1);

        System.out.println("\n========== SHOPPING CART ==========");

        for (CartItem item : cart.getCartItems()) {

            System.out.println("Product: " + item.getProduct().getName());
            System.out.println("Quantity: " + item.getQuantity());
            System.out.println("Subtotal: " + item.getSubtotal());
            System.out.println("------------------------");
        }
        cart.increaseQuantity(101);
        cart.increaseQuantity(999);
        cart.decreaseQuantity(101);
        cart.decreaseQuantity(101);
        cart.decreaseQuantity(101);
        cart.decreaseQuantity(999);
        cart.decreaseQuantity(101);
        cart.removeFromCart(101);
        cart.removeFromCart(999);
        System.out.println("Grand Total: " + cart.getCartTotal());
        System.out.println("Is cart empty? " + cart.isEmpty());

        cart.removeFromCart(102);

        System.out.println("Is cart empty? " + cart.isEmpty());
        
     // DAY 8 - ORDER PLACEMENT TEST
        System.out.println("\n========== DAY 8: ORDER PLACEMENT ==========");

        cart.addToCart(p1, 2);
        cart.addToCart(p2, 1);

        OrderService orderService = new OrderService();

        orderService.placeOrder(501, 102, cart);
        System.out.println("\n========== DUPLICATE ORDER ID TEST ==========");

        cart.addToCart(p1, 1);
        orderService.placeOrder(501, 102, cart);

        System.out.println("Is cart empty? " + cart.isEmpty());
        System.out.println("\n========== EMPTY CART ORDER TEST ==========");

        cart.removeFromCart(101);

        orderService.placeOrder(502, 102, cart);
        
        System.out.println("\n========== INVALID ID TEST ==========");

        cart.addToCart(p1, 1);
        // Invalid Order ID
        orderService.placeOrder(0, 102, cart);

        // Invalid Customer ID
        orderService.placeOrder(503, -1, cart);

        System.out.println("Is cart empty? " + cart.isEmpty());
        System.out.println("\n========== ORDER RETRIEVAL TEST ==========");

        Order savedOrder = orderService.getOrderById(501);

        if (savedOrder != null) {
            System.out.println("Order found!");
            System.out.println("Order ID: " + savedOrder.getOrderId());
            System.out.println("Customer ID: " + savedOrder.getCustomerId());
            System.out.println("Order Total: " + savedOrder.getOrderTotal());
        } else {
            System.out.println("Order not found!");
        }

        System.out.println("Total saved orders: " + orderService.getAllOrders().size());
        System.out.println("Order Status: " + savedOrder.getStatus());

        System.out.println("\n--- Confirm Order Test ---");

        boolean isConfirmed = orderService.confirmOrder(501);
        System.out.println("Confirmation Result: " + isConfirmed);
        System.out.println("Updated Order Status: " + savedOrder.getStatus());

        boolean invalidOrder = orderService.confirmOrder(999);
        System.out.println("Confirmation Result: " + invalidOrder);
        
        System.out.println("\n--- Duplicate Confirmation Test ---");
        boolean secondConfirmation = orderService.confirmOrder(501);
        System.out.println("Confirmation Result: " + secondConfirmation);
        System.out.println("Order Status: " + savedOrder.getStatus());
        
        System.out.println("\n--- Cancel Order Test ---");
        boolean cancellation = orderService.cancelOrder(501);
        System.out.println("Cancellation Result: " + cancellation);
        System.out.println("Updated Order Status: " + savedOrder.getStatus());
        
        System.out.println("\n--- Duplicate Cancellation Test ---");
        boolean secondCancellation = orderService.cancelOrder(501);
        System.out.println("Cancellation Result: " + secondCancellation);
        System.out.println("Order Status: " + savedOrder.getStatus());
        
        System.out.println("\n--- Stock Validation Tests ---");

        ShoppingCart stockTestCart = new ShoppingCart();

        // Test 1: Available stock
        stockTestCart.addToCart(p1, 3);

        // Test 2: Add exact available stock
        Product testProduct = new Product(201, "Test Shoe", "Puma", 4000, "Running", 5);
        stockTestCart.addToCart(testProduct, 5);

        // Test 3: Insufficient stock
        Product testProduct2 = new Product(202, "Test Shoe 2", "Puma", 4000, "Running", 5);
        stockTestCart.addToCart(testProduct2, 6);

        // Test 4: Existing cart quantity merge exceeds stock
        Product testProduct3 = new Product(203, "Test Shoe 3", "Puma", 4000, "Running", 10);
        stockTestCart.addToCart(testProduct3, 7);
        stockTestCart.addToCart(testProduct3, 4);
        
        System.out.println("\n--- Increase Quantity Stock Test ---");

     // Product 201: stock 5, cart quantity already 5
        stockTestCart.increaseQuantity(201);

     // Product 203: stock 10, cart quantity currently 7
	     stockTestCart.increaseQuantity(203);
	     stockTestCart.increaseQuantity(203);
	     stockTestCart.increaseQuantity(203);
	     stockTestCart.increaseQuantity(203);
	     
	     System.out.println("\n--- Checkout Stock Deduction Test ---");
	     Product checkoutProduct = new Product(301, "Test Checkout Shoe", "Nike", 5000, "Running", 10);
	     ShoppingCart checkoutCart = new ShoppingCart();
	     OrderService checkoutOrderService = new OrderService();
	     checkoutCart.addToCart(checkoutProduct, 3);
	     System.out.println("Stock Before Order: " + checkoutProduct.getStockQuantity());
	     checkoutOrderService.placeOrder(701, 102, checkoutCart);
	     System.out.println("Stock After Order: " + checkoutProduct.getStockQuantity());
	     
	     System.out.println("\n--- Stock Revalidation Test ---");
	     Product raceProduct = new Product(302, "Race Test Shoe", "Puma", 3000, "Running", 5);
	     ShoppingCart raceCart = new ShoppingCart();
	     OrderService raceOrderService = new OrderService();
	     raceCart.addToCart(raceProduct, 4);
	     // Simulate stock changing after cart addition
	     raceProduct.setStockQuantity(2);
	     System.out.println("Stock Before Checkout: " + raceProduct.getStockQuantity());
	     raceOrderService.placeOrder(702, 102, raceCart);
	     System.out.println("Stock After Checkout: " + raceProduct.getStockQuantity());
	     System.out.println("Cart Empty: " + raceCart.isEmpty());
	     System.out.println("Saved Orders: " + raceOrderService.getAllOrders().size());
	     
	     System.out.println("\n--- Duplicate Order ID Test ---");
	     OrderService dupService = new OrderService();
	     // First order
	     Product first = new Product(303, "First Test", "Nike", 1000, "Running", 5);
	     ShoppingCart firstCart = new ShoppingCart();
	     firstCart.addToCart(first, 1);
	     dupService.placeOrder(703, 102, firstCart);
	     // Second order with same ID
	     Product second = new Product(304, "Second Test", "Puma", 1000, "Running", 8);
	     ShoppingCart secondCart = new ShoppingCart();
	     secondCart.addToCart(second, 2);
	     System.out.println("Second Product Stock Before: " + second.getStockQuantity());
	     dupService.placeOrder(703, 102, secondCart);
	     System.out.println("Second Product Stock After: " + second.getStockQuantity());
	     System.out.println("Second Cart Empty: " + secondCart.isEmpty());
	     System.out.println("Saved Orders: " + dupService.getAllOrders().size());
	     
	     System.out.println("\n--- Cancellation Stock Restore Test ---");
	     Product cancelProduct = new Product(305, "Cancel Test Shoe", "Adidas", 4000, "Running", 10);
	     ShoppingCart cancelCart = new ShoppingCart();
	     OrderService cancelService = new OrderService();
	     cancelCart.addToCart(cancelProduct, 3);
	     System.out.println("Stock Before Order: " + cancelProduct.getStockQuantity());
	     cancelService.placeOrder(704, 102, cancelCart);
	     System.out.println("Stock After Order: " + cancelProduct.getStockQuantity());
	     cancelService.cancelOrder(704);
	     System.out.println("Stock After Cancellation: " + cancelProduct.getStockQuantity());
	     // Try cancelling again
	     cancelService.cancelOrder(704);
	     System.out.println("Stock After Second Cancellation: " + cancelProduct.getStockQuantity());
        }
}