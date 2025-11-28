# Spring Boot Redis CRUD

A simple Spring Boot application demonstrating CRUD operations with Redis caching.

## Features
- **CRUD Operations**: Create, Read, Update, Delete products.
- **Redis Caching**:
    - `@Cacheable`: Caches results of `getProductById`.
    - `@CachePut`: Updates cache when product is updated.
    - `@CacheEvict`: Removes from cache when product is deleted.
- **Database**: H2 In-memory database.
- **Testing**: Integration tests using Testcontainers (Redis).

## Prerequisites
- Java 21
- Docker (for Redis and Testcontainers)

## Getting Started

### 1. Start Redis
```bash
docker-compose up -d
```

### 2. Run Application
```bash
mvn spring-boot:run
```
The application will start on `http://localhost:8080`.

### 3. Run Tests
```bash
mvn test
```

## API Endpoints

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| POST | `/products` | Create a new product |
| GET | `/products/{id}` | Get product by ID (Cached) |
| PUT | `/products/{id}` | Update product (Updates Cache) |
| DELETE | `/products/{id}` | Delete product (Evicts Cache) |

## Configuration
- **Redis Host**: `localhost` (configurable in `application.properties`)
- **Redis Port**: `6379`
