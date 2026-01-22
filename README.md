# E-Commerce Order System - CQRS Event Sourcing with Kafka

A comprehensive Spring Boot microservice implementing CQRS (Command Query Responsibility Segregation) and Event Sourcing patterns for an E-Commerce Order System.

## Architecture

This project implements:

- **Domain Driven Design (DDD)** - Structured code using DDD principles
- **CQRS** - Separate read and write concerns
- **Event Sourcing** - Events stored in MongoDB as the source of truth
- **Mediator Pattern** - Command and query dispatching
- **Optimistic Concurrency Control** - Event versioning to handle concurrent updates
- **Apache Kafka** - Message bus for event distribution
- **Database-Per-Service Pattern** - Separate databases for different concerns
  - MongoDB: Event Store (Write Database)
  - MySQL: Read Database
  - PostgreSQL: Alternative Read Database for replay scenarios

## Features

1. **Event Store in MongoDB** - All domain events are persisted
2. **Event Versioning** - Each event has a version for optimistic concurrency control
3. **Kafka Integration** - Events are published to Kafka and consumed to update read models
4. **Read Models** - Separate read databases (MySQL and PostgreSQL) for querying
5. **Event Replay** - Ability to replay events to:
   - Recreate aggregate state
   - Recreate entire read database (MySQL)
   - Recreate read database in different database type (PostgreSQL)

## Technology Stack

- Java 17
- Spring Boot 3.2.0
- MongoDB 7.0 (Event Store)
- MySQL 8.0 (Read Database)
- PostgreSQL 15 (Alternative Read Database)
- Apache Kafka 7.5.0
- Docker & Docker Compose

## Getting Started

### Prerequisites

- Docker and Docker Compose
- Maven 3.9+ (for local development)
- Java 17+

### Running with Docker Compose

1. Clone the repository
2. Build and start all services:
   ```bash
   docker-compose up -d
   ```

This will start:
- MongoDB (port 27017)
- MySQL (port 3306)
- PostgreSQL (port 5432)
- Zookeeper (port 2181)
- Kafka (port 9092)
- Order Service (port 8080)

### Running Locally

1. Start infrastructure services:
   ```bash
   docker-compose up -d mongodb mysql postgresql zookeeper kafka
   ```

2. Build and run the application:
   ```bash
   mvn clean package
   java -jar target/order-service-1.0.0.jar
   ```

## API Endpoints

### Commands (Write Side)

- `POST /api/orders` - Create a new order
- `POST /api/orders/{orderId}/items` - Add item to order
- `DELETE /api/orders/{orderId}/items/{productId}` - Remove item from order
- `POST /api/orders/{orderId}/confirm` - Confirm order
- `POST /api/orders/{orderId}/ship` - Ship order
- `POST /api/orders/{orderId}/cancel` - Cancel order

### Queries (Read Side)

- `GET /api/orders/{orderId}` - Get order by ID
- `GET /api/orders` - Get all orders
- `GET /api/orders/customer/{customerId}` - Get orders by customer

### Replay Endpoints

- `GET /api/replay/aggregate/{orderId}` - Replay events to recreate aggregate state
- `POST /api/replay/mysql` - Replay all events to recreate MySQL read database
- `POST /api/replay/postgresql` - Replay all events to recreate PostgreSQL read database

## Example Usage

### Create an Order

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "customer-123"
  }'
```

### Add Items to Order

```bash
curl -X POST http://localhost:8080/api/orders/{orderId}/items \
  -H "Content-Type: application/json" \
  -d '{
    "productId": "product-1",
    "productName": "Laptop",
    "quantity": 1,
    "price": 999.99
  }'
```

### Query Order

```bash
curl http://localhost:8080/api/orders/{orderId}
```

### Replay Events

```bash
# Replay to recreate aggregate
curl http://localhost:8080/api/replay/aggregate/{orderId}

# Replay to recreate MySQL read database
curl -X POST http://localhost:8080/api/replay/mysql

# Replay to recreate PostgreSQL read database
curl -X POST http://localhost:8080/api/replay/postgresql
```

## Project Structure

```
src/main/java/com/ecommerce/orderservice/
├── domain/                    # Domain layer (DDD)
│   ├── model/                # Domain entities and aggregates
│   ├── events/               # Domain events
│   └── repository/           # Repository interfaces
├── application/              # Application layer
│   ├── commands/             # Command DTOs
│   ├── queries/              # Query DTOs
│   ├── handlers/             # Command and query handlers
│   ├── mediator/             # Mediator pattern implementation
│   └── service/              # Application services
├── infrastructure/          # Infrastructure layer
│   ├── eventstore/           # MongoDB event store implementation
│   ├── kafka/                # Kafka producer and consumer
│   └── readmodel/            # Read model implementations
│       ├── mysql/            # MySQL read models
│       └── postgresql/       # PostgreSQL read models
└── presentation/             # Presentation layer
    └── controller/           # REST controllers
```

## Key Concepts

### Event Sourcing

All state changes are captured as events and stored in MongoDB. The aggregate state is reconstructed by replaying events.

### Optimistic Concurrency Control

Each event has a version number. When saving new events, the system checks that the expected version matches the current version in the event store, preventing concurrent modification conflicts.

### CQRS

- **Write Side**: Commands modify aggregates, generate events, and store them in MongoDB
- **Read Side**: Queries read from optimized read models in MySQL/PostgreSQL
- **Synchronization**: Events from Kafka are consumed to update read models

### Event Replay

The system can replay events to:
1. Recreate the current state of an aggregate
2. Rebuild the entire read database from scratch
3. Migrate to a different database type (e.g., MySQL to PostgreSQL)

## Configuration

Configuration is in `src/main/resources/application.yml`. Key settings:

- MongoDB connection (Event Store)
- MySQL connection (Read Database)
- PostgreSQL connection (Alternative Read Database)
- Kafka broker configuration

## Testing

Run tests with:
```bash
mvn test
```

## License

This project is for educational purposes.
