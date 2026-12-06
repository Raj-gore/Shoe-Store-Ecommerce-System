# Shoe Store E-Commerce Management System

A Java-based full-stack shoe store application built using Spring Boot, Spring Data JPA, Hibernate, MySQL, HTML, CSS, and JavaScript.

## Features

### Product Management
- Add new products
- View all products
- View product details by ID
- Update product information
- Delete products

### Inventory Management
- Manage shoe sizes and stock quantities
- Prevent duplicate sizes for the same product
- Validate stock quantities
- Delete product variants

### Order Management
- Place customer orders
- Calculate order totals using database product prices
- Automatically reduce inventory when an order is placed
- Restore inventory when an order is cancelled
- Track order status
- Validate order details and stock availability

### Frontend
- Browse available shoes
- Search products
- Select shoe sizes
- Add products to cart
- Update cart quantities
- View cart total
- Place orders through checkout

## Technologies Used

- Java
- Spring Boot
- Spring Web
- Spring Data JPA
- Hibernate
- MySQL
- HTML
- CSS
- JavaScript
- Maven
- Eclipse IDE

## Project Structure

```text
shoe-store-api/
├── src/main/java/com/shoestore/api/
│   ├── controller/
│   ├── exception/
│   ├── model/
│   ├── repository/
│   └── service/
├── src/main/resources/
│   ├── static/
│   │   ├── index.html
│   │   ├── style.css
│   │   └── script.js
│   └── application.properties
└── pom.xml
```

## Setup Instructions

1. Clone this repository.
2. Open the project in Eclipse or another Java IDE.
3. Configure MySQL database connection in `application.properties`.
4. Create the database named `shoe_store_db`.
5. Update your MySQL username and password.
6. Run the Spring Boot application.
7. Open the frontend in your browser:

```text
http://localhost:8080/index.html
```

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/products` | Add product |
| GET | `/products` | Get all products |
| GET | `/products/{id}` | Get product by ID |
| PUT | `/products/{id}` | Update product |
| DELETE | `/products/{id}` | Delete product |
| POST | `/products/{productId}/variants` | Add shoe size |
| GET | `/products/{productId}/variants` | Get product sizes |
| GET | `/products/variants` | Get all variants |
| DELETE | `/products/variants/{variantId}` | Delete variant |
| POST | `/orders` | Place order |
| GET | `/orders` | Get all orders |
| GET | `/orders/{id}` | Get order by ID |

## Learning Outcomes

- Developed REST APIs using Spring Boot.
- Implemented database operations using Spring Data JPA.
- Managed entity relationships using Hibernate.
- Implemented inventory validation and automatic stock updates.
- Connected a JavaScript frontend with backend APIs.
- Practiced exception handling and transaction management.