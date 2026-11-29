package com.shoestore.main;

import com.shoestore.dao.ProductDAO;
import com.shoestore.model.Product;

public class ProductDAOTest {

    public static void main(String[] args) {

        ProductDAO productDAO = new ProductDAO();

        try {

            Product updatedProduct = new Product(
                    109,
                    "Revolution 7",
                    "Nike",
                    4999.00,
                    "Running",
                    35
            );

            int updatedRows = productDAO.updateProduct(updatedProduct);

            if (updatedRows > 0) {
                System.out.println("Product updated successfully!");
            } else {
                System.out.println("Product not found!");
            }

            int deletedRows = productDAO.deleteProduct(109);

            if (deletedRows > 0) {
                System.out.println("Product deleted successfully!");
            } else {
                System.out.println("Product not found!");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}