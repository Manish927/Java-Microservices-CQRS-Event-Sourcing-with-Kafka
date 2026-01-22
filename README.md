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

### High-Level Architecture

```mermaid
graph TB
    subgraph "Client Layer"
        Client[Client Applications]
    end
    
    subgraph "Order Service"
        API[REST API Controllers]
        Mediator[Mediator Pattern]
        CH[Command Handlers]
        QH[Query Handlers]
        Domain[Domain Layer<br/>Order Aggregate]
    end
    
    subgraph "Event Store"
        MongoDB[(MongoDB<br/>Event Store)]
    end
    
    subgraph "Message Bus"
        Kafka[Apache Kafka<br/>order-events Topic]
        ZK[Zookeeper]
    end
    
    subgraph "Read Databases"
        MySQL[(MySQL<br/>Read Database)]
        PostgreSQL[(PostgreSQL<br/>Read Database)]
    end
    
    subgraph "Event Processing"
        Consumer[Kafka Consumer<br/>EventConsumer]
        Replay[Event Replay Service]
    end
    
    Client -->|HTTP Requests| API
    API -->|Commands| Mediator
    API -->|Queries| Mediator
    Mediator -->|Route| CH
    Mediator -->|Route| QH
    CH -->|Load/Replay Events| MongoDB
    CH -->|Save Events| MongoDB
    CH -->|Publish Events| Kafka
    QH -->|Read| MySQL
    Kafka -->|Consume Events| Consumer
    Consumer -->|Update| MySQL
    Consumer -->|Update| PostgreSQL
    Replay -->|Read Events| MongoDB
    Replay -->|Recreate State| MySQL
    Replay -->|Recreate State| PostgreSQL
    Kafka -.->|Coordinate| ZK
    
    style MongoDB fill:#4ECDC4
    style MySQL fill:#95E1D3
    style PostgreSQL fill:#95E1D3
    style Kafka fill:#FFD93D
    style Domain fill:#FF6B6B
```

### Low-Level Design

```mermaid
graph TB
    subgraph "Presentation Layer"
        CC[OrderCommandController]
        QC[OrderQueryController]
        RC[ReplayController]
    end
    
    subgraph "Application Layer"
        Med[Mediator]
        subgraph "Commands"
            CCH[CreateOrderCommandHandler]
            ACH[AddOrderItemCommandHandler]
            RCH[RemoveOrderItemCommandHandler]
            COCH[ConfirmOrderCommandHandler]
            SCH[ShipOrderCommandHandler]
            CANCH[CancelOrderCommandHandler]
        end
        subgraph "Queries"
            GOH[GetOrderQueryHandler]
            GAOH[GetAllOrdersQueryHandler]
            GOCBH[GetOrdersByCustomerQueryHandler]
        end
        ERS[EventReplayService]
    end
    
    subgraph "Domain Layer"
        Order[Order Aggregate]
        Events[Domain Events<br/>OrderCreatedEvent<br/>OrderItemAddedEvent<br/>OrderConfirmedEvent<br/>etc.]
    end
    
    subgraph "Infrastructure Layer"
        subgraph "Event Store"
            ESR[EventStoreRepository]
            ES[(MongoDB<br/>Event Store)]
        end
        subgraph "Kafka"
            EP[EventPublisher]
            EC[EventConsumer]
            KT[Kafka Topic<br/>order-events]
        end
        subgraph "Read Models"
            ORMR[OrderReadModelRepository<br/>MySQL]
            ORMRPG[OrderReadModelRepositoryPg<br/>PostgreSQL]
            RMDB[(MySQL)]
            RMDBPG[(PostgreSQL)]
        end
    end
    
    CC -->|send| Med
    QC -->|query| Med
    RC -->|replay| ERS
    
    Med -->|dispatch| CCH
    Med -->|dispatch| ACH
    Med -->|dispatch| RCH
    Med -->|dispatch| COCH
    Med -->|dispatch| SCH
    Med -->|dispatch| CANCH
    Med -->|dispatch| GOH
    Med -->|dispatch| GAOH
    Med -->|dispatch| GOCBH
    
    CCH -->|create| Order
    ACH -->|load events| ESR
    ACH -->|replay| Order
    ACH -->|addItem| Order
    RCH -->|load events| ESR
    RCH -->|replay| Order
    RCH -->|removeItem| Order
    COCH -->|load events| ESR
    COCH -->|replay| Order
    COCH -->|confirm| Order
    SCH -->|load events| ESR
    SCH -->|replay| Order
    SCH -->|ship| Order
    CANCH -->|load events| ESR
    CANCH -->|replay| Order
    CANCH -->|cancel| Order
    
    Order -->|raise| Events
    CCH -->|save events| ESR
    ACH -->|save events| ESR
    RCH -->|save events| ESR
    COCH -->|save events| ESR
    SCH -->|save events| ESR
    CANCH -->|save events| ESR
    
    ESR -->|persist| ES
    ESR -->|load| ES
    
    CCH -->|publish| EP
    ACH -->|publish| EP
    RCH -->|publish| EP
    COCH -->|publish| EP
    SCH -->|publish| EP
    CANCH -->|publish| EP
    
    EP -->|send| KT
    KT -->|consume| EC
    
    EC -->|handle OrderCreatedEvent| ORMR
    EC -->|handle OrderCreatedEvent| ORMRPG
    EC -->|handle OrderItemAddedEvent| ORMR
    EC -->|handle OrderItemAddedEvent| ORMRPG
    EC -->|handle OrderItemRemovedEvent| ORMR
    EC -->|handle OrderItemRemovedEvent| ORMRPG
    EC -->|handle OrderConfirmedEvent| ORMR
    EC -->|handle OrderConfirmedEvent| ORMRPG
    EC -->|handle OrderShippedEvent| ORMR
    EC -->|handle OrderShippedEvent| ORMRPG
    EC -->|handle OrderCancelledEvent| ORMR
    EC -->|handle OrderCancelledEvent| ORMRPG
    
    ORMR -->|save/update| RMDB
    ORMRPG -->|save/update| RMDBPG
    
    GOH -->|read| ORMR
    GAOH -->|read| ORMR
    GOCBH -->|read| ORMR
    
    ERS -->|load all events| ESR
    ERS -->|replay aggregate| Order
    ERS -->|recreate| ORMR
    ERS -->|recreate| ORMRPG
    
    style Order fill:#FF6B6B
    style Events fill:#FF6B6B
    style ES fill:#4ECDC4
    style RMDB fill:#95E1D3
    style RMDBPG fill:#95E1D3
    style KT fill:#FFD93D
    style Med fill:#A8E6CF
```

### Data Flow Diagram

```mermaid
sequenceDiagram
    participant Client
    participant Controller
    participant Mediator
    participant CommandHandler
    participant Order
    participant EventStore
    participant Kafka
    participant Consumer
    participant ReadDB

    Note over Client,ReadDB: Write Path (Command)
    Client->>Controller: POST /api/orders
    Controller->>Mediator: send(CreateOrderCommand)
    Mediator->>CommandHandler: handle(command)
    CommandHandler->>Order: create(orderId, customerId)
    Order-->>Order: raise OrderCreatedEvent
    CommandHandler->>EventStore: saveEvents(events, version)
    EventStore-->>EventStore: Check version (OCC)
    EventStore->>EventStore: Persist events
    CommandHandler->>Kafka: publish(OrderCreatedEvent)
    Kafka-->>Kafka: Store in topic
    CommandHandler-->>Controller: orderId
    Controller-->>Client: 201 Created

    Note over Client,ReadDB: Read Path (Query)
    Client->>Controller: GET /api/orders/{id}
    Controller->>Mediator: query(GetOrderQuery)
    Mediator->>QueryHandler: handle(query)
    QueryHandler->>ReadDB: findById(orderId)
    ReadDB-->>QueryHandler: OrderReadModel
    QueryHandler-->>Controller: OrderReadModel
    Controller-->>Client: 200 OK

    Note over Client,ReadDB: Event Consumption Path
    Kafka->>Consumer: consume(OrderCreatedEvent)
    Consumer->>ReadDB: save(OrderReadModel)
    ReadDB-->>Consumer: saved
    Consumer->>Kafka: commit offset

    Note over Client,ReadDB: Replay Path
    Client->>Controller: POST /api/replay/mysql
    Controller->>ReplayService: replayToMySQL()
    ReplayService->>EventStore: getAllEvents()
    EventStore-->>ReplayService: List<DomainEvent>
    loop For each aggregate
        ReplayService->>Order: replay(events)
        Order-->>ReplayService: Order state
        ReplayService->>ReadDB: save(OrderReadModel)
    end
    ReplayService-->>Controller: Success
    Controller-->>Client: 200 OK
```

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
