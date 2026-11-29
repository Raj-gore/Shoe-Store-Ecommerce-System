package com.shoestore.service;
import com.shoestore.model.Product;
import java.util.ArrayList;

import com.shoestore.model.CartItem;
import com.shoestore.model.Order;
import com.shoestore.model.OrderItem;
import com.shoestore.model.OrderStatus;
public class OrderService {
	private ArrayList<Order> orders = new ArrayList<>();
	public boolean isOrderIdExists(int orderId) {
        for (Order order : orders) {
            if (order != null && order.getOrderId() == orderId) {
                return true;
            }
        }
        return false;
    }
	
	public boolean addOrder(Order order) {

	    if (order == null) {
	        System.out.println("Invalid order!");
	        return false;
	    }

	    if (isOrderIdExists(order.getOrderId())) {
	        System.out.println("Order ID already exists!");
	        return false;
	    }

	    orders.add(order);
	    System.out.println("Order placed successfully!");
	    return true;
	}
	
	public ArrayList<Order> getAllOrders() {
	    return new ArrayList<>(orders);
	}
	
	public Order getOrderById(int orderId) {

	    for (Order order : orders) {

	        if (order.getOrderId() == orderId) {
	            return order;
	        }
	    }

	    return null;
	}
	public boolean confirmOrder(int orderId) {

	    Order order = getOrderById(orderId);

	    if (order == null) {
	        System.out.println("Order not found!");
	        return false;
	    }

	    if (order.getStatus() != OrderStatus.PENDING) {
	        System.out.println("Order cannot be confirmed!");
	        return false;
	    }
	    order.setStatus(OrderStatus.CONFIRMED);
	    System.out.println("Order confirmed successfully!");
	    return true;
	}
	public boolean cancelOrder(int orderId) {
		
	    Order order = getOrderById(orderId);
	    if (order == null) {
	        System.out.println("Order not found!");
	        return false;
	    }
	    if (order.getStatus() == OrderStatus.CANCELLED) {
	        System.out.println("Order is already cancelled!");
	        return false;
	    }
	    for (OrderItem item : order.getOrderItems()) {
	        Product product = item.getProduct();

	        int currentStock = product.getStockQuantity();
	        int orderedQuantity = item.getQuantity();

	        product.setStockQuantity(currentStock + orderedQuantity);
	    }
	    order.setStatus(OrderStatus.CANCELLED);
	    System.out.println("Order cancelled successfully!");
	    return true;
	}
	
	public void placeOrder(int orderId, int customerId, ShoppingCart cart) {
	    if (cart == null || cart.isEmpty()) {
	        System.out.println("Cart is empty! Cannot place order.");
	        return;
	    }
	    if (orderId <= 0 || customerId <= 0) {
	        System.out.println("Invalid order or customer ID!");
	        return;
	        
	    }

	    ArrayList<OrderItem> orderItems = new ArrayList<>();
	    for (CartItem cartItem : cart.getCartItems()) {
	    	if (cartItem.getQuantity() > cartItem.getProduct().getStockQuantity()) {
	    	    System.out.println("Insufficient stock for: " + cartItem.getProduct().getName());
	    	    return;
	    	}
	        OrderItem orderItem = new OrderItem(
	                cartItem.getProduct(),
	                cartItem.getQuantity()
	        );

	        orderItems.add(orderItem);
	    }
	    Order order = new Order(orderId, customerId, orderItems);
	    if (addOrder(order)) {
	        for (CartItem cartItem : cart.getCartItems()) {
	            int currentStock = cartItem.getProduct().getStockQuantity();
	            int orderedQuantity = cartItem.getQuantity();

	            cartItem.getProduct().setStockQuantity(currentStock - orderedQuantity);
	        }
	        System.out.println("Order ID: " + order.getOrderId());
	        System.out.println("Order Total: " + order.getOrderTotal());
	        cart.clearCart();
	    }
	}
}
