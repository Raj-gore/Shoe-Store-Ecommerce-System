# Shoe Store E-Commerce Management System

A Java-based e-commerce application for managing shoes, products, inventory, users, and customer orders. The project uses Spring Boot REST APIs with JWT authentication and a simple HTML, CSS, and JavaScript frontend.

## Features

### 1. Authentication and Authorization
- User registration and login
- JWT-based authentication
- Role-based access for Admin and Customer
- Protected API endpoints

### 2. Product Management
- View available products
- Add and delete products (Admin)
- Manage product variants and sizes
- Search products

### 3. Inventory Management
- Track stock for product variants
- Reduce stock when an order is placed
- Restore stock when an order is cancelled
- Prevent invalid stock operations

### 4. Shopping Cart
- Add products to the cart
- Remove products from the cart
- View cart items and total amount

### 5. Order Management
- Place customer orders
- View personal orders
- View and manage orders as Admin
- Update order status
- Handle order cancellation and stock restoration

### 6. Frontend
- User registration and login
- Product listing and search
- Shopping cart
- Order placement and My Orders
- Admin dashboard
- Add and delete products

## Technologies Used

| Category | Technologies |
|---|---|
| Language | Java 21 |
| Backend | Spring Boot |
| Security | Spring Security, JWT |
| Database | MySQL |
| ORM | Spring Data JPA, Hibernate |
| Frontend | HTML, CSS, JavaScript |
| API Testing | Postman |
| IDE | Eclipse |
| Build Tool | Maven |
| Version Control | Git, GitHub |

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
    ├── pom.xml
    └── README.md
```

## Setup Instructions

### Prerequisites

- Java JDK 21
- MySQL Server
- Git
- Eclipse IDE or another Java IDE
- Postman (optional, for API testing)

### 1. Clone the Repository

```bash
git clone https://github.com/Raj-gore/Shoe-Store-Ecommerce-System.git
```

### 2. Open the Project

Open the `shoe-store-api` folder as a Maven project in your IDE.

### 3. Create the Database

Create the MySQL database:

```sql
CREATE DATABASE shoe_store_db;
```

### 4. Configure Database Credentials

Configure your MySQL connection in `application.properties` using your local database username and password.

Do not commit actual database credentials to GitHub.

### 5. Configure JWT Secret

Set the `JWT_SECRET` environment variable to a secure Base64-encoded secret before starting the application.

Do not share or commit the secret.

### 6. Run the Application

From the `shoe-store-api` directory, run:

```bash
mvnw.cmd spring-boot:run
```

On macOS or Linux:

```bash
./mvnw spring-boot:run
```

### 7. Open the Application

Open the application in your browser:

```text
http://localhost:8080
```

## API Endpoints

The application provides REST APIs for authentication, products, product variants, and orders.

| Module | Endpoint |
|---|---|
| Authentication | `/auth/**` |
| Products | `/products/**` |
| Product Variants | `/products/{productId}/variants/**` |
| Orders | `/orders/**` |
| Customer Orders | `/orders/my-orders` |

Protected endpoints require a valid JWT token and the appropriate role.

## Testing

Run the test suite using the Maven wrapper:

```bash
mvnw.cmd clean test
```

The project has passed **57 tests**, with 0 failures and 0 errors in the latest test run.

## Learning Outcomes

- Java and Object-Oriented Programming
- Building REST APIs using Spring Boot
- Database integration using MySQL and JPA
- JWT authentication and Spring Security
- Product and order management
- Inventory management
- Frontend and backend integration
- API testing using Postman
- Version control using Git and GitHub

## Author

**Raj Gore**

BE Information Technology Graduate (2026)

GitHub: https://github.com/Raj-gore