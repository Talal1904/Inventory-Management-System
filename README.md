# Inventory Management System

A Spring Boot REST API for managing inventory with SQLite persistence.

## Tech Stack

- Java 17
- Spring Boot 3
- Spring Web
- Spring Data JPA
- SQLite
- Maven

## Prerequisites

- JDK 17+
- Maven 3.9+

## Getting Started

1. Clone or open this repository.
2. From the project root, run:

```bash
mvn spring-boot:run
```

The API runs on `http://localhost:8080`.

## Build and Test

Build the project:

```bash
mvn clean package
```

Run tests:

```bash
mvn test
```

## Database

The application uses SQLite with this connection:

- URL: `jdbc:sqlite:inventory.db`
- File: `inventory.db` (created in the project root)

Schema updates are handled automatically via JPA (`ddl-auto=update`).

## API Overview

Base URL: `http://localhost:8080`

### Health

- `GET /api/health`
- `GET /api/health/db`

Example:

```bash
curl http://localhost:8080/api/health
```

### Categories

#### Create category

- `POST /api/categories`

Request body:

```json
{
  "name": "Electronics"
}
```

Example:

```bash
curl -X POST http://localhost:8080/api/categories \
  -H "Content-Type: application/json" \
  -d "{\"name\":\"Electronics\"}"
```

Response (201):

```json
{
  "id": 1,
  "name": "Electronics"
}
```

#### List categories

- `GET /api/categories`

Example:

```bash
curl http://localhost:8080/api/categories
```

Response:

```json
[
  {
    "id": 1,
    "name": "Electronics"
  }
]
```

### Products

#### Create product

- `POST /api/products`

Request body:

```json
{
  "name": "Laptop",
  "description": "15-inch business laptop",
  "price": 1200.00,
  "quantity": 10,
  "reorderLevel": 3,
  "categoryId": 1,
  "productLine": "ELECTRONICS"
}
```

`productLine` is optional.

Example:

```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d "{\"name\":\"Laptop\",\"description\":\"15-inch business laptop\",\"price\":1200.00,\"quantity\":10,\"reorderLevel\":3,\"categoryId\":1,\"productLine\":\"ELECTRONICS\"}"
```

Response (201):

```json
{
  "id": 1,
  "name": "Laptop",
  "description": "15-inch business laptop",
  "price": 1200.00,
  "quantity": 10,
  "reorderLevel": 3,
  "createdAt": "2026-05-11T15:00:00",
  "updatedAt": "2026-05-11T15:00:00",
  "categoryId": 1,
  "categoryName": "Electronics"
}
```

#### List products

- `GET /api/products`
- Optional query params:
  - `name`
  - `categoryId`

Examples:

```bash
curl http://localhost:8080/api/products
curl "http://localhost:8080/api/products?name=laptop"
curl "http://localhost:8080/api/products?categoryId=1"
```

#### Get low-stock products

- `GET /api/products/low-stock`

Example:

```bash
curl http://localhost:8080/api/products/low-stock
```

#### Get product by ID

- `GET /api/products/{id}`

Example:

```bash
curl http://localhost:8080/api/products/1
```

#### Increase stock

- `POST /api/products/{id}/increase`

Request body:

```json
{
  "quantity": 5
}
```

Example:

```bash
curl -X POST http://localhost:8080/api/products/1/increase \
  -H "Content-Type: application/json" \
  -d "{\"quantity\":5}"
```

#### Decrease stock

- `POST /api/products/{id}/decrease`

Request body:

```json
{
  "quantity": 2
}
```

Example:

```bash
curl -X POST http://localhost:8080/api/products/1/decrease \
  -H "Content-Type: application/json" \
  -d "{\"quantity\":2}"
```

#### Update product

- `PUT /api/products/{id}`

Request body uses the same format as create:

```json
{
  "name": "Laptop Pro",
  "description": "Updated model",
  "price": 1350.00,
  "quantity": 14,
  "reorderLevel": 4,
  "categoryId": 1,
  "productLine": "ELECTRONICS"
}
```

Example:

```bash
curl -X PUT http://localhost:8080/api/products/1 \
  -H "Content-Type: application/json" \
  -d "{\"name\":\"Laptop Pro\",\"description\":\"Updated model\",\"price\":1350.00,\"quantity\":14,\"reorderLevel\":4,\"categoryId\":1,\"productLine\":\"ELECTRONICS\"}"
```

#### Delete product

- `DELETE /api/products/{id}`

Example:

```bash
curl -X DELETE http://localhost:8080/api/products/1
```

Response: `204 No Content`

### Transactions

#### List inventory transactions

- `GET /api/transactions`

Example:

```bash
curl http://localhost:8080/api/transactions
```

Response:

```json
[
  {
    "id": 101,
    "productId": 1,
    "productName": "Laptop",
    "type": "INCREASE",
    "quantityChanged": 5,
    "timestamp": "2026-05-11T15:05:00"
  }
]
```

### Validation and Errors

- Validation is enabled via Jakarta Bean Validation.
- Typical validation errors return `400 Bad Request`.
- Missing entities (for example, unknown product/category IDs) return error responses from the global exception handler.

## Notes

- SQL logging is enabled in development (`spring.jpa.show-sql=true`).
- The default server port is `8080`.
