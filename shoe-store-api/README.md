# Shoe Store E-Commerce Management System

A full-stack shoe store application built with Java and Spring Boot. Customers can browse shoes, manage a shopping cart, and place orders. Administrators can manage products, inventory, and customer orders.

## Live Demo

- **Live Website:** https://shoe-store-ecommerce-system.onrender.com
- **GitHub Repository:** https://github.com/Raj-gore/Shoe-Store-Ecommerce-System

> The application is hosted on Render's free instance. It may take a short time to respond after a period of inactivity.

## Features

### Authentication and Authorization
- User registration and login
- JWT-based authentication
- Role-based access for Admin and Customer
- Protected API endpoints

### Product Management
- View and search available products
- Add and delete products (Admin)
- Manage product variants and sizes

### Inventory Management
- Track stock for product variants
- Reduce stock when an order is placed
- Restore stock when an order is cancelled
- Validate stock availability

### Shopping Cart
- Add products to the cart
- Remove products from the cart
- View cart items and total amount

### Order Management
- Place customer orders
- View personal orders
- View and manage orders as Admin
- Update order status
- Handle order cancellation and stock restoration

### Frontend
- User registration and login
- Product listing and search
- Shopping cart and order placement
- My Orders page
- Admin dashboard
- Product management

## Technologies Used

| Category | Technologies |
|---|---|
| Language | Java 21 |
| Backend | Spring Boot |
| Security | Spring Security, JWT |
| Database | TiDB Cloud (MySQL-compatible) |
| ORM | Spring Data JPA, Hibernate |
| Frontend | HTML, CSS, JavaScript |
| API Testing | Postman |
| Build Tool | Maven |
| Version Control | Git, GitHub |
| Deployment | Render, TiDB Cloud |
| Containerization | Docker |

## Project Structure

```text
Shoe-Store-Ecommerce-System/
├── console-version/
└── shoe-store-api/
    ├── Dockerfile
    ├── pom.xml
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
    │   │   └── resources/
    │   │       ├── static/
    │   │       └── application.properties
    │   └── test/
    └── README.md
```

## Run Locally

### Prerequisites
- Java JDK 21
- MySQL-compatible database
- Git
- Maven (or use the included Maven Wrapper)

### 1. Clone the Repository

```bash
git clone https://github.com/Raj-gore/Shoe-Store-Ecommerce-System.git
cd Shoe-Store-Ecommerce-System/shoe-store-api
```

### 2. Create a Database

For a local MySQL setup, create the database:

```sql
CREATE DATABASE shoe_store_db;
```

### 3. Configure Environment Variables

Configure the database connection and JWT secret using the environment variables expected by the application:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET`

Use your own local database credentials and a secure Base64-encoded JWT secret. Never commit real credentials or secrets to GitHub.

### 4. Run the Application

On Windows:

```bash
mvnw.cmd spring-boot:run
```

On macOS/Linux:

```bash
./mvnw spring-boot:run
```

Open **http://localhost:8080** in your browser.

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

Run the test suite from the `shoe-store-api` directory:

```bash
mvnw.cmd clean test
```

**Latest recorded test result:** 57 tests passed, with 0 failures and 0 errors.

## Deployment

- The Spring Boot application is deployed on Render using Docker.
- The database is hosted on TiDB Cloud (MySQL-compatible).
- Deployment configuration and credentials are managed through environment variables.
- The frontend is served by the Spring Boot application.

## What I Learned

- Developing REST APIs with Java and Spring Boot
- Applying object-oriented programming principles
- Integrating a relational database using Spring Data JPA and Hibernate
- Implementing JWT authentication and role-based authorization
- Building product, inventory, cart, and order workflows
- Connecting a frontend with backend APIs
- Testing APIs with Postman
- Using Git and GitHub for version control
- Deploying a Dockerized application

## Author

**Raj Gore**  
BE Information Technology Graduate (2026)

- **GitHub:** https://github.com/Raj-gore
