package com.ecommerce.orderservice.application.service;

import com.ecommerce.orderservice.domain.events.DomainEvent;
import com.ecommerce.orderservice.domain.model.Order;
import com.ecommerce.orderservice.infrastructure.eventstore.EventStoreRepository;
import com.ecommerce.orderservice.infrastructure.readmodel.mysql.*;
import com.ecommerce.orderservice.infrastructure.readmodel.postgresql.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class EventReplayService {
    private static final Logger logger = LoggerFactory.getLogger(EventReplayService.class);
    
    private final EventStoreRepository eventStoreRepository;
    private final OrderReadModelRepository orderReadModelRepository;
    private final OrderReadModelRepositoryPg orderReadModelRepositoryPg;

    public EventReplayService(EventStoreRepository eventStoreRepository,
                             OrderReadModelRepository orderReadModelRepository,
                             OrderReadModelRepositoryPg orderReadModelRepositoryPg) {
        this.eventStoreRepository = eventStoreRepository;
        this.orderReadModelRepository = orderReadModelRepository;
        this.orderReadModelRepositoryPg = orderReadModelRepositoryPg;
    }

    /**
     * Replay events to recreate the state of a specific aggregate
     */
    public Order replayAggregate(UUID orderId) {
        logger.info("Replaying events for aggregate: {}", orderId);
        List<DomainEvent> events = eventStoreRepository.getEvents(orderId);
        return Order.replay(events);
    }

    /**
     * Replay all events to recreate the entire MySQL read database
     */
    @Transactional
    public void replayToMySQL() {
        logger.info("Replaying all events to MySQL read database");
        
        // Clear existing read models
        orderReadModelRepository.deleteAll();
        
        // Get all events from event store
        List<DomainEvent> allEvents = eventStoreRepository.getAllEvents();
        
        // Group events by aggregate ID and replay
        java.util.Map<UUID, List<DomainEvent>> eventsByAggregate = allEvents.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                    event -> getAggregateId(event)
                ));
        
        // Replay each aggregate
        eventsByAggregate.forEach((orderId, events) -> {
            Order order = Order.replay(events);
            saveToMySQL(order);
        });
        
        logger.info("Successfully replayed {} aggregates to MySQL", eventsByAggregate.size());
    }

    /**
     * Replay all events to recreate the entire PostgreSQL read database
     */
    @Transactional(transactionManager = "postgresqlTransactionManager")
    public void replayToPostgreSQL() {
        logger.info("Replaying all events to PostgreSQL read database");
        
        // Clear existing read models
        orderReadModelRepositoryPg.deleteAll();
        
        // Get all events from event store
        List<DomainEvent> allEvents = eventStoreRepository.getAllEvents();
        
        // Group events by aggregate ID and replay
        java.util.Map<UUID, List<DomainEvent>> eventsByAggregate = allEvents.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                    event -> getAggregateId(event)
                ));
        
        // Replay each aggregate
        eventsByAggregate.forEach((orderId, events) -> {
            Order order = Order.replay(events);
            saveToPostgreSQL(order);
        });
        
        logger.info("Successfully replayed {} aggregates to PostgreSQL", eventsByAggregate.size());
    }

    private UUID getAggregateId(DomainEvent event) {
        if (event instanceof com.ecommerce.orderservice.domain.events.OrderCreatedEvent e) {
            return e.getOrderId();
        } else if (event instanceof com.ecommerce.orderservice.domain.events.OrderItemAddedEvent e) {
            return e.getOrderId();
        } else if (event instanceof com.ecommerce.orderservice.domain.events.OrderItemRemovedEvent e) {
            return e.getOrderId();
        } else if (event instanceof com.ecommerce.orderservice.domain.events.OrderConfirmedEvent e) {
            return e.getOrderId();
        } else if (event instanceof com.ecommerce.orderservice.domain.events.OrderShippedEvent e) {
            return e.getOrderId();
        } else if (event instanceof com.ecommerce.orderservice.domain.events.OrderCancelledEvent e) {
            return e.getOrderId();
        }
        throw new IllegalArgumentException("Unknown event type: " + event.getClass().getName());
    }

    private void saveToMySQL(Order order) {
        OrderReadModel readModel = new OrderReadModel();
        readModel.setOrderId(order.getOrderId());
        readModel.setCustomerId(order.getCustomerId());
        readModel.setStatus(mapStatus(order.getStatus()));
        readModel.setTotalAmount(order.getTotalAmount());
        readModel.setCreatedAt(order.getCreatedAt());
        readModel.setUpdatedAt(order.getUpdatedAt());
        
        order.getItems().forEach(item -> {
            OrderItemReadModel itemReadModel = new OrderItemReadModel();
            itemReadModel.setOrderId(order.getOrderId());
            itemReadModel.setProductId(item.getProductId());
            itemReadModel.setProductName(item.getProductName());
            itemReadModel.setQuantity(item.getQuantity());
            itemReadModel.setPrice(item.getPrice());
            readModel.getItems().add(itemReadModel);
        });
        
        orderReadModelRepository.save(readModel);
    }

    private void saveToPostgreSQL(Order order) {
        OrderReadModelPg readModel = new OrderReadModelPg();
        readModel.setOrderId(order.getOrderId());
        readModel.setCustomerId(order.getCustomerId());
        readModel.setStatus(mapStatusPg(order.getStatus()));
        readModel.setTotalAmount(order.getTotalAmount());
        readModel.setCreatedAt(order.getCreatedAt());
        readModel.setUpdatedAt(order.getUpdatedAt());
        
        order.getItems().forEach(item -> {
            OrderItemReadModelPg itemReadModel = new OrderItemReadModelPg();
            itemReadModel.setOrderId(order.getOrderId());
            itemReadModel.setProductId(item.getProductId());
            itemReadModel.setProductName(item.getProductName());
            itemReadModel.setQuantity(item.getQuantity());
            itemReadModel.setPrice(item.getPrice());
            readModel.getItems().add(itemReadModel);
        });
        
        orderReadModelRepositoryPg.save(readModel);
    }

    private OrderStatusReadModel mapStatus(com.ecommerce.orderservice.domain.model.OrderStatus status) {
        return switch (status) {
            case CREATED -> OrderStatusReadModel.CREATED;
            case CONFIRMED -> OrderStatusReadModel.CONFIRMED;
            case SHIPPED -> OrderStatusReadModel.SHIPPED;
            case DELIVERED -> OrderStatusReadModel.DELIVERED;
            case CANCELLED -> OrderStatusReadModel.CANCELLED;
        };
    }

    private OrderStatusReadModelPg mapStatusPg(com.ecommerce.orderservice.domain.model.OrderStatus status) {
        return switch (status) {
            case CREATED -> OrderStatusReadModelPg.CREATED;
            case CONFIRMED -> OrderStatusReadModelPg.CONFIRMED;
            case SHIPPED -> OrderStatusReadModelPg.SHIPPED;
            case DELIVERED -> OrderStatusReadModelPg.DELIVERED;
            case CANCELLED -> OrderStatusReadModelPg.CANCELLED;
        };
    }
}
