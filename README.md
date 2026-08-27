# E-Commerce Order Management System

A production-ready, high-performance RESTful API built with **Spring Boot 3.2**, **Spring Security 6 (JWT)**, **MySQL**, **Redis**, and **Apache Kafka**.

---

## Table of Contents
- [Features](#features)
- [Tech Stack](#tech-stack)
- [Architecture & Directory Structure](#architecture--directory-structure)
- [Entity Domain Model](#entity-domain-model)
- [API Documentation & Endpoints](#api-documentation--endpoints)
- [Kafka Event Messaging](#kafka-event-messaging)
- [Configuration & Setup](#configuration--setup)
- [Running via Docker Compose](#running-via-docker-compose)
- [Running Tests](#running-tests)
- [Swagger OpenAPI Documentation](#swagger-openapi-documentation)

---

## Features

- 🔐 **Authentication & Security**:
  - Stateless JWT authentication (`Bearer` tokens).
  - Role-Based Access Control (RBAC) with `ROLE_CUSTOMER` and `ROLE_ADMIN`.
  - BCrypt password hashing.
- 📦 **Product & Catalog Management**:
  - Dynamic multi-criteria search and filtering using JPA Specifications (keyword search, category, price range, active status).
  - Pessimistic locking for concurrent stock adjustment during order creation and cancellation.
  - Redis caching (`@Cacheable` / `@CacheEvict`) for high-performance category and product lookup.
- 🛒 **Shopping Cart**:
  - User-bound persistent shopping cart (add items, update quantity, remove item, clear cart).
  - Real-time cart total and stock verification.
- 🏷️ **Coupon & Discount Engine**:
  - Support for `PERCENTAGE` and `FIXED_AMOUNT` discount types.
  - Expiry date verification, minimum order amount thresholds, and maximum discount caps.
- 🧾 **Order Processing Workflow**:
  - Cart-to-Order conversion with stock reservation.
  - Automatic order number generation (`ORD-XXXXXXXX`).
  - Order status management (`PLACED` -> `CONFIRMED` -> `PROCESSING` -> `SHIPPED` -> `DELIVERED` / `CANCELLED`).
  - Automatic stock restoration upon order cancellation.
- 💳 **Payment Gateway Integration**:
  - Payment processing (`CARD`, `UPI`, `NET_BANKING`, `COD`) with transaction ID generation (`TXN-XXXXXXXX`).
  - Order status synchronization on payment completion.
- ⚡ **Asynchronous Event Messaging (Kafka)**:
  - Event publishing for order lifecycle: `OrderCreatedEvent` (`order-created-topic`) and `OrderStatusChangedEvent` (`order-status-topic`).
  - Event consumer for background notifications and processing.
- 📄 **API Documentation & Testing**:
  - Embedded Swagger OpenAPI UI at `/swagger-ui.html`.
  - Comprehensive unit and integration test suite with H2 in-memory database.

---

## Tech Stack

| Component | Technology |
| :--- | :--- |
| **Framework** | Spring Boot 3.2.5 (Java 17) |
| **Security** | Spring Security 6, JJWT 0.11.5 |
| **Database & ORM** | MySQL 8, Spring Data JPA / Hibernate 6 |
| **Caching** | Redis, Spring Cache Abstraction |
| **Messaging** | Apache Kafka |
| **Documentation** | SpringDoc OpenAPI 3.0 / Swagger UI |
| **Testing** | JUnit 5, Mockito, H2 Database |
| **Containerization** | Docker, Docker Compose |
| **Build Tool** | Maven 3.9+ |

---

## Architecture & Directory Structure

```text
src/main/java/com/example/ordermanagement/
├── OrderManagementApplication.java
├── config/
│   ├── KafkaConfig.java
│   ├── OpenApiConfig.java
│   ├── RedisConfig.java
│   └── SecurityConfig.java
├── controller/
│   ├── AuthController.java
│   ├── CartController.java
│   ├── CategoryController.java
│   ├── CouponController.java
│   ├── OrderController.java
│   ├── PaymentController.java
│   └── ProductController.java
├── dto/
│   ├── request/
│   │   ├── AddToCartRequest.java
│   │   ├── CategoryRequest.java
│   │   ├── CouponRequest.java
│   │   ├── LoginRequest.java
│   │   ├── OrderRequest.java
│   │   ├── OrderStatusUpdateRequest.java
│   │   ├── PaymentRequest.java
│   │   ├── ProductRequest.java
│   │   ├── RegisterRequest.java
│   │   └── UpdateCartItemRequest.java
│   └── response/
│       ├── ApiResponse.java
│       ├── AuthResponse.java
│       ├── CartItemResponse.java
│       ├── CartResponse.java
│       ├── CategoryResponse.java
│       ├── CouponResponse.java
│       ├── OrderItemResponse.java
│       ├── OrderResponse.java
│       ├── PagedResponse.java
│       ├── PaymentResponse.java
│       ├── ProductResponse.java
│       └── UserResponse.java
├── entity/
│   ├── Address.java
│   ├── AddressType.java
│   ├── BaseEntity.java
│   ├── Cart.java
│   ├── CartItem.java
│   ├── Category.java
│   ├── Coupon.java
│   ├── DiscountType.java
│   ├── Order.java
│   ├── OrderItem.java
│   ├── OrderStatus.java
│   ├── Payment.java
│   ├── PaymentMethod.java
│   ├── PaymentStatus.java
│   ├── Product.java
│   ├── Role.java
│   └── User.java
├── event/
│   ├── OrderCreatedEvent.java
│   └── OrderStatusChangedEvent.java
├── exception/
│   ├── BadRequestException.java
│   ├── ErrorDetails.java
│   ├── GlobalExceptionHandler.java
│   ├── InsufficientStockException.java
│   ├── ResourceNotFoundException.java
│   └── UnauthorizedException.java
├── repository/
│   ├── AddressRepository.java
│   ├── CartItemRepository.java
│   ├── CartRepository.java
│   ├── CategoryRepository.java
│   ├── CouponRepository.java
│   ├── OrderItemRepository.java
│   ├── OrderRepository.java
│   ├── PaymentRepository.java
│   ├── ProductRepository.java
│   └── UserRepository.java
├── security/
│   ├── CustomUserDetailsService.java
│   ├── JwtAuthenticationFilter.java
│   ├── JwtTokenProvider.java
│   └── UserPrincipal.java
├── service/
│   ├── AuthService.java
│   ├── CartService.java
│   ├── CategoryService.java
│   ├── CouponService.java
│   ├── KafkaConsumerService.java
│   ├── KafkaProducerService.java
│   ├── OrderService.java
│   ├── PaymentService.java
│   ├── ProductService.java
│   └── impl/
│       ├── AuthServiceImpl.java
│       ├── CartServiceImpl.java
│       ├── CategoryServiceImpl.java
│       ├── CouponServiceImpl.java
│       ├── OrderServiceImpl.java
│       ├── PaymentServiceImpl.java
│       └── ProductServiceImpl.java
└── specification/
    └── ProductSpecification.java
```

---

## Entity Domain Model

```mermaid
erDiagram
    USER ||--o{ ORDER : places
    USER ||--o| CART : owns
    USER ||--o{ ADDRESS : has
    CATEGORY ||--o{ PRODUCT : contains
    CART ||--o{ CART_ITEM : contains
    PRODUCT ||--o{ CART_ITEM : in
    ORDER ||--o{ ORDER_ITEM : contains
    PRODUCT ||--o{ ORDER_ITEM : in
    ORDER ||--o| PAYMENT : has
```

---

## API Documentation & Endpoints

Base Path: `/api/v1`

### 🔑 Authentication (`/api/v1/auth`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/auth/register` | Public | Register a new user (`CUSTOMER` or `ADMIN`) |
| `POST` | `/api/v1/auth/login` | Public | Authenticate user and return JWT bearer token |

### 📂 Categories (`/api/v1/categories`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/categories` | Public | List all categories (Cached in Redis) |
| `GET` | `/api/v1/categories/{id}` | Public | Get category details by ID |
| `POST` | `/api/v1/categories` | Admin | Create a new category |
| `PUT` | `/api/v1/categories/{id}` | Admin | Update existing category |
| `DELETE` | `/api/v1/categories/{id}` | Admin | Delete category by ID |

### 📦 Products (`/api/v1/products`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/products` | Public | Search/filter products with pagination & sorting |
| `GET` | `/api/v1/products/{id}` | Public | Get product details by ID |
| `GET` | `/api/v1/products/sku/{sku}` | Public | Get product details by SKU |
| `POST` | `/api/v1/products` | Admin | Create a new product |
| `PUT` | `/api/v1/products/{id}` | Admin | Update existing product |
| `DELETE` | `/api/v1/products/{id}` | Admin | Delete product |

### 🛒 Shopping Cart (`/api/v1/cart`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/cart` | User | Get current user's shopping cart |
| `POST` | `/api/v1/cart/items` | User | Add product item to cart |
| `PUT` | `/api/v1/cart/items/{itemId}` | User | Update quantity of item in cart |
| `DELETE` | `/api/v1/cart/items/{itemId}` | User | Remove item from cart |
| `DELETE` | `/api/v1/cart` | User | Clear all items from cart |

### 🧾 Orders (`/api/v1/orders`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/orders` | User | Checkout / create order from current cart |
| `GET` | `/api/v1/orders` | User | List orders for authenticated user |
| `GET` | `/api/v1/orders/{id}` | User/Admin | Get order details by ID |
| `GET` | `/api/v1/orders/number/{orderNumber}` | User/Admin | Get order details by order number |
| `GET` | `/api/v1/orders/admin/all` | Admin | List all orders across system |
| `PUT` | `/api/v1/orders/{id}/status` | Admin | Update order status |
| `PUT` | `/api/v1/orders/{id}/cancel` | User/Admin | Cancel order and restore product inventory |

### 💳 Payments (`/api/v1/payments`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/payments/process` | User | Process payment for an order |
| `GET` | `/api/v1/payments/order/{orderId}` | User/Admin | Get payment transaction details for order |

### 🏷️ Coupons (`/api/v1/coupons`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/coupons` | Public | List all available coupons |
| `GET` | `/api/v1/coupons/{id}` | Public | Get coupon by ID |
| `GET` | `/api/v1/coupons/code/{code}` | Public | Get coupon by code |
| `POST` | `/api/v1/coupons` | Admin | Create discount coupon |
| `PUT` | `/api/v1/coupons/{id}` | Admin | Update discount coupon |
| `DELETE` | `/api/v1/coupons/{id}` | Admin | Delete coupon |

---

## Kafka Event Messaging

### 1. `order-created-topic`
Published when an order is successfully created.
```json
{
  "orderId": 101,
  "orderNumber": "ORD-A1B2C3D4",
  "userId": 5,
  "finalAmount": 450.00,
  "timestamp": "2026-08-27T12:00:00"
}
```

### 2. `order-status-topic`
Published when an order status changes (e.g. `PLACED` -> `CONFIRMED`, or `CANCELLED`).
```json
{
  "orderId": 101,
  "orderNumber": "ORD-A1B2C3D4",
  "oldStatus": "PLACED",
  "newStatus": "CONFIRMED",
  "timestamp": "2026-08-27T12:05:00"
}
```

---

## Configuration & Setup

### Prerequisites
- JDK 17+
- Maven 3.9+
- MySQL 8.0+
- Redis Server (port 6379)
- Apache Kafka (port 9092)

### Application Properties (`application.properties`)
```properties
# Application Name
spring.application.name=order-management

# MySQL Data Source
spring.datasource.url=jdbc:mysql://localhost:3306/ordermanagement?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=password

# Redis Caching
spring.data.redis.host=localhost
spring.data.redis.port=6379

# Kafka
spring.kafka.bootstrap-servers=localhost:9092

# JWT Secret & Expiration
app.jwt.secret=404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970
app.jwt.expiration-ms=86400000
```

---

## Running via Docker Compose

Launch MySQL, Redis, Zookeeper, Kafka, and the Order Management Application in containerized environment:

```bash
docker-compose up -d --build
```

Services exposed:
- Application API: `http://localhost:8080`
- MySQL: `localhost:3306`
- Redis: `localhost:6379`
- Kafka: `localhost:9092`

---

## Running Tests

To run all unit tests and Spring Boot integration tests:

```bash
mvn test
```

Test Results:
- `OrderManagementApplicationTests`: Spring Boot context load verified using H2 in-memory database.
- `AuthServiceTest`: User registration, duplicate email rejection, JWT login.
- `ProductServiceTest`: Product creation, SKU uniqueness, stock reduction & insufficient stock handling.
- `CartServiceTest`: Add to cart, quantity update, stock threshold validation.
- `OrderServiceTest`: Cart checkout, coupon discount application, stock reservation, Kafka event dispatching.

---

## Swagger OpenAPI Documentation

Once the application is running, open your browser and navigate to:

- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON Spec**: `http://localhost:8080/v3/api-docs`

To test protected endpoints in Swagger UI:
1. Call `POST /api/v1/auth/login` or `POST /api/v1/auth/register`.
2. Copy the generated `token` from the response.
3. Click the **Authorize** button at the top of Swagger UI.
4. Paste the token in the **Value** box and click **Authorize**.
