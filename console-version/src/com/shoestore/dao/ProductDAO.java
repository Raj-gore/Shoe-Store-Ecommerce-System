package com.shoestore.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import com.shoestore.model.Product;
import com.shoestore.util.DBConnection;
public class ProductDAO {
	public ArrayList<Product> getAllProducts() throws SQLException {
	    ArrayList<Product> products = new ArrayList<>();
	    String query = "SELECT * FROM Products";
	    try (Connection connection = DBConnection.getConnection();
	         PreparedStatement ps = connection.prepareStatement(query);
	         ResultSet rs = ps.executeQuery()) {
	        while (rs.next()) {
	            Product product = new Product(
	                    rs.getInt("product_id"),
	                    rs.getString("product_name"),
	                    rs.getString("brand"),
	                    rs.getDouble("price"),
	                    rs.getString("category"),
	                    rs.getInt("stock")
	            );
	            products.add(product);
	        }
	    }
	    return products;
	}
	
	public int addProduct(Product product) throws SQLException {
	    String query = "INSERT INTO Products "
	            + "(product_id, product_name, brand, price, category, stock) "
	            + "VALUES (?, ?, ?, ?, ?, ?)";
	    try (Connection connection = DBConnection.getConnection();
	         PreparedStatement ps = connection.prepareStatement(query)) {
	        ps.setInt(1, product.getProductId());
	        ps.setString(2, product.getName());
	        ps.setString(3, product.getBrand());
	        ps.setDouble(4, product.getPrice());
	        ps.setString(5, product.getCategory());
	        ps.setInt(6, product.getStockQuantity());
	        return ps.executeUpdate();
	    }
	}
	
	public int updateProduct(Product product) throws SQLException {
	    String query = "UPDATE Products SET product_name = ?, brand = ?, "
	            + "price = ?, category = ?, stock = ? WHERE product_id = ?";
	    try (Connection connection = DBConnection.getConnection();
	         PreparedStatement ps = connection.prepareStatement(query)) {
	        ps.setString(1, product.getName());
	        ps.setString(2, product.getBrand());
	        ps.setDouble(3, product.getPrice());
	        ps.setString(4, product.getCategory());
	        ps.setInt(5, product.getStockQuantity());
	        ps.setInt(6, product.getProductId());
	        return ps.executeUpdate();
	    }
	}
	
	public int deleteProduct(int productId) throws SQLException {
	    String query = "DELETE FROM Products WHERE product_id = ?";
	    try (Connection connection = DBConnection.getConnection();
	         PreparedStatement ps = connection.prepareStatement(query)) {
	        ps.setInt(1, productId);
	        return ps.executeUpdate();
	    }
	}
}

