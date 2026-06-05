# Scalable E-Commerce Shopping Cart API

A production-ready RESTful Shopping Cart backend built with **Spring Boot**, **Spring Data JPA**, and **MySQL**, engineered around a strict layered architecture with decoupled data handling via Data Transfer Objects (DTOs).

---

## 🚀 Key Learning Objectives

- Enforce domain separation using **Layered Architecture**
- Protect data layers and API contracts using **DTO Request/Response Models**
- Ensure system integrity through **ACID-compliant Transaction Management**
- Transition from volatile in-memory storage (H2) to permanent relational storage (**MySQL**)

---

## 🏗️ System Architecture & Data Flow

This project adheres to the standard enterprise **Model → Repository → Service → Controller** pattern, decoupling responsibilities to make the application easier to test, maintain, and scale.

```
[ Client Request ]
        │
        ▼
┌───────────────────────┐
│      Controller       │  Handles HTTP inputs & URI routing
└───────────────────────┘
        │  Maps incoming Request DTOs → Entities
        ▼
┌───────────────────────┐
│        Service        │  Encapsulates business logic & @Transactions
└───────────────────────┘
        │
        ▼
┌───────────────────────┐
│      Repository       │  Abstracts SQL execution via Spring Data JPA
└───────────────────────┘
        │
        ▼
  [ MySQL Database ]
```

### Component Breakdown

1. **Model (Domain Entities)** — Represents the physical database schema (`Product`, `Cart`, `CartItem`). Manages relational mappings like `@OneToMany` and `@ManyToOne` via Hibernate.

2. **Repository Layer** — Interfaces extending `JpaRepository`. Provides direct MySQL access, standard CRUD abstraction, and custom query hooks (e.g., `findByUserId`).

3. **Service Layer** — The core business logic layer. Coordinates rule evaluation (e.g., inventory checks during checkout). Methods that mutate multiple tables are wrapped with `@Transactional` to enforce rollbacks on failure.

4. **Controller Layer** — The HTTP boundary. Intercepts incoming traffic, maps routes, handles serialization, and returns semantic status codes via `ResponseEntity`.

---

## 🔄 DTO Design

DTOs eliminate **Infinite Jackson Recursion** caused by circular bidirectional relationships, and prevent over-posting vulnerabilities by isolating data payloads.

```
Incoming  →  [RequestDTO]   →  Controller maps to Entity  →  Saved to DB
Outgoing  ←  [ResponseDTO]  ←  Controller maps from Entity ←  Retrieved from DB
```

- **`RequestDTO`** — Captures only the fields required to initiate an action (omits system-generated fields like primary IDs).
- **`ResponseDTO`** — Delivers tailored consumer-facing payloads. For example, `CartResponse` exposes calculated fields like `totalPrice` and `grandTotal` without leaking internal inventory quantities.

---

## 🛣️ REST API Endpoints

All endpoints use Spring's `ResponseEntity<T>` to return semantic HTTP status codes.

### Product Management

| Method | Endpoint | Description | Payload | Status |
|:---|:---|:---|:---|:---|
| `POST` | `/api/products` | Create a product | `ProductRequest` (JSON) | `200 OK` |
| `GET` | `/api/products` | Fetch all products | — | `200 OK` |
| `GET` | `/api/products/{id}` | Fetch a single product | `@PathVariable` | `200 OK` |

### Cart & Checkout

| Method | Endpoint | Description | Payload | Status |
|:---|:---|:---|:---|:---|
| `POST` | `/api/carts/{userId}/add` | Add or update item in cart | Query params: `productId`, `quantity` | `200 OK` |
| `GET` | `/api/carts/{userId}` | View active cart summary | `@PathVariable` | `200 OK` |
| `POST` | `/api/carts/{userId}/checkout` | Execute purchase transaction | `@PathVariable` | `200 OK` |

---

## 🛠️ Tech Stack

| Component | Technology |
|:---|:---|
| Backend Framework | Spring Boot v3.x |
| Data Persistence | Spring Data JPA (Hibernate) |
| Database | MySQL |
| Build Tool | Maven |
| Testing Utility | PowerShell (`Invoke-RestMethod`) |

### `application.properties`

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/shopping_cart?createDatabaseIfNotExist=true&useSSL=false
spring.datasource.username=your_username
spring.datasource.password=your_password

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

---

## 🚦 Integration Testing (PowerShell)

Endpoints can be verified sequentially from a PowerShell terminal:

**1. Create a product**
```powershell
$body = @{ name = "Mechanical Keyboard"; price = 99.99; stockQuantity = 5 } | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:8080/api/products" -Method Post -Body $body -ContentType "application/json"
```

**2. Add an item to a cart**
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/carts/user123/add?productId=1&quantity=2" -Method Post
```

**3. Checkout**
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/carts/user123/checkout" -Method Post
```

Expected response:
```json
{
  "status": "SUCCESS",
  "message": "Order placed successfully.",
  "totalAmountPaid": 199.98,
  "timestamp": "2026-06-05T15:15:32"
}
```
