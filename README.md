# Shoe Store E-Commerce Management System

A full-stack shoe e-commerce application built using Java and Spring Boot. It allows customers to browse shoes, manage their shopping cart, and place orders. Administrators can manage products, product variants, inventory, and customer orders.

## Live Demo

**Live Website:** https://shoe-store-ecommerce-system.onrender.com

**GitHub Repository:** https://github.com/Raj-gore/Shoe-Store-Ecommerce-System

> Note: The application is hosted on Render's free instance, which may take some time to wake up after inactivity.

## Features

### Authentication & Authorization
- User registration and login
- JWT-based authentication
- Role-based access for Admin and Customer
- Protected API endpoints

### Product Management
- View and search available shoes
- Admin can add and delete products
- Manage product sizes and variants

### Shopping Cart
- Add products to the cart
- Remove products from the cart
- View cart items and total amount

### Order Management
- Place customer orders
- View personal order history
- Admin can view and manage customer orders
- Update order status
- Handle order cancellation

### Inventory Management
- Track stock for individual product variants
- Automatically reduce stock after order placement
- Restore stock when an order is cancelled
- Validate stock availability during ordering

### Frontend
- Registration and login pages
- Product listing and search
- Shopping cart
- Order placement and order history
- Admin dashboard

## Technologies Used

| Category | Technologies |
|---|---|
| Programming Language | Java 21 |
| Backend | Spring Boot |
| Security | Spring Security, JWT |
| Database | MySQL-compatible database |
| ORM | Spring Data JPA, Hibernate |
| Frontend | HTML, CSS, JavaScript |
| API Testing | Postman |
| Build Tool | Maven |
| IDE | Eclipse |
| Version Control | Git, GitHub |
| Deployment | Render, TiDB Cloud |

## Project Structure

```text
Shoe-Store-Ecommerce-System/
│
├── console-version/
│
└── shoe-store-api/
    ├── src/
    │   ├── main/
    │   │   ├── java/com/shoestore/api/
    │   │   │   ├── config/
    │   │   │   ├── controller/
    │   │   │   ├── exception/
    │   │   │   ├── model/
    │   │   │   ├── repository/
    │   │   │   ├── security/
    │   │   │   └── service/
    │   │   │
    │   │   └── resources/
    │   │       ├── static/
    │   │       └── application.properties
    │   │
    │   └── test/
    │
    ├── Dockerfile
    ├── pom.xml
    └── README.md
```

## Getting Started

### Prerequisites
- Java JDK 21
- MySQL Server
- Git
- Eclipse IDE or another Java IDE
- Postman (optional)

### 1. Clone the Repository

```bash
git clone https://github.com/Raj-gore/Shoe-Store-Ecommerce-System.git
```

### 2. Open the Project

Open the `shoe-store-api` folder as a Maven project in your IDE.

### 3. Create the Database

```sql
CREATE DATABASE shoe_store_db;
```

### 4. Configure Database Credentials

Configure your local database connection in `application.properties` or through the environment variables expected by the application.

Never commit actual database credentials to GitHub.

### 5. Configure JWT Secret

Set the `JWT_SECRET` environment variable to a secure Base64-encoded secret.

Never commit or share the secret.

### 6. Run the Application

From the `shoe-store-api` directory:

**Windows:**
```cmd
mvnw.cmd spring-boot:run
```

**macOS/Linux:**
```bash
./mvnw spring-boot:run
```

### 7. Open the Application

```text
http://localhost:8080
```

## API Endpoints

| Module | Endpoint |
|---|---|
| Authentication | `/auth/**` |
| Products | `/products/**` |
| Product Variants | `/products/{productId}/variants/**` |
| Orders | `/orders/**` |
| Customer Orders | `/orders/my-orders` |

Protected endpoints require a valid JWT token and the appropriate role.

## Testing

Run the test suite using Maven Wrapper:

```cmd
mvnw.cmd clean test
```

**Latest verified test result:** 57 tests passed, with 0 failures and 0 errors.

## Deployment

- Backend and frontend are deployed together through a Spring Boot application on Render.
- The production database is hosted on TiDB Cloud.
- Environment variables are configured in the Render dashboard.
- The application is built and deployed using Docker.

## Learning Outcomes

- Java and Object-Oriented Programming
- REST API development using Spring Boot
- Database integration using JPA and Hibernate
- JWT authentication and Spring Security
- Product, cart, order, and inventory management
- Frontend and backend integration
- API testing using Postman
- Git and GitHub version control
- Cloud deployment

## Author

**Raj Gore**  
BE Information Technology Graduate (2026)

GitHub: https://github.com/Raj-gore
