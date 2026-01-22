package com.ecommerce.orderservice.infrastructure.kafka;

import com.ecommerce.orderservice.domain.events.*;
import com.ecommerce.orderservice.infrastructure.readmodel.mysql.*;
import com.ecommerce.orderservice.infrastructure.readmodel.postgresql.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class EventConsumer {
    private static final Logger logger = LoggerFactory.getLogger(EventConsumer.class);
    
    private final OrderReadModelRepository orderReadModelRepository;
    private final OrderReadModelRepositoryPg orderReadModelRepositoryPg;

    public EventConsumer(OrderReadModelRepository orderReadModelRepository,
                        OrderReadModelRepositoryPg orderReadModelRepositoryPg) {
        this.orderReadModelRepository = orderReadModelRepository;
        this.orderReadModelRepositoryPg = orderReadModelRepositoryPg;
    }

    @KafkaListener(topics = "order-events", groupId = "order-service-group", 
                   containerFactory = "kafkaListenerContainerFactory")
    public void consumeEvent(DomainEvent event) {
        logger.info("Consuming event: {}", event.getClass().getSimpleName());
        
        if (event instanceof OrderCreatedEvent e) {
            handleOrderCreated(e);
        } else if (event instanceof OrderItemAddedEvent e) {
            handleOrderItemAdded(e);
        } else if (event instanceof OrderItemRemovedEvent e) {
            handleOrderItemRemoved(e);
        } else if (event instanceof OrderConfirmedEvent e) {
            handleOrderConfirmed(e);
        } else if (event instanceof OrderShippedEvent e) {
            handleOrderShipped(e);
        } else if (event instanceof OrderCancelledEvent e) {
            handleOrderCancelled(e);
        }
    }

    private void handleOrderCreated(OrderCreatedEvent event) {
        try {
            // MySQL
            OrderReadModel order = new OrderReadModel();
            order.setOrderId(event.getOrderId());
            order.setCustomerId(event.getCustomerId());
            order.setStatus(OrderStatusReadModel.CREATED);
            order.setTotalAmount(BigDecimal.ZERO);
            order.setCreatedAt(event.getOccurredAt());
            order.setUpdatedAt(event.getOccurredAt());
            orderReadModelRepository.save(order);
        } catch (Exception e) {
            logger.error("Error saving to MySQL", e);
        }

        try {
            // PostgreSQL
            OrderReadModelPg orderPg = new OrderReadModelPg();
            orderPg.setOrderId(event.getOrderId());
            orderPg.setCustomerId(event.getCustomerId());
            orderPg.setStatus(OrderStatusReadModelPg.CREATED);
            orderPg.setTotalAmount(BigDecimal.ZERO);
            orderPg.setCreatedAt(event.getOccurredAt());
            orderPg.setUpdatedAt(event.getOccurredAt());
            orderReadModelRepositoryPg.save(orderPg);
        } catch (Exception e) {
            logger.error("Error saving to PostgreSQL", e);
        }
    }

    private void handleOrderItemAdded(OrderItemAddedEvent event) {
        try {
            // MySQL
            OrderReadModel order = orderReadModelRepository.findById(event.getOrderId())
                    .orElseThrow(() -> new RuntimeException("Order not found: " + event.getOrderId()));
            
            OrderItemReadModel item = new OrderItemReadModel();
            item.setOrderId(event.getOrderId());
            item.setProductId(event.getProductId());
            item.setProductName(event.getProductName());
            item.setQuantity(event.getQuantity());
            item.setPrice(event.getPrice());
            order.getItems().add(item);
            
            order.setTotalAmount(order.getTotalAmount().add(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()))));
            order.setUpdatedAt(event.getOccurredAt());
            orderReadModelRepository.save(order);
        } catch (Exception e) {
            logger.error("Error saving to MySQL", e);
        }

        try {
            // PostgreSQL
            OrderReadModelPg orderPg = orderReadModelRepositoryPg.findById(event.getOrderId())
                    .orElseThrow(() -> new RuntimeException("Order not found: " + event.getOrderId()));
            
            OrderItemReadModelPg itemPg = new OrderItemReadModelPg();
            itemPg.setOrderId(event.getOrderId());
            itemPg.setProductId(event.getProductId());
            itemPg.setProductName(event.getProductName());
            itemPg.setQuantity(event.getQuantity());
            itemPg.setPrice(event.getPrice());
            orderPg.getItems().add(itemPg);
            
            orderPg.setTotalAmount(orderPg.getTotalAmount().add(itemPg.getPrice().multiply(BigDecimal.valueOf(itemPg.getQuantity()))));
            orderPg.setUpdatedAt(event.getOccurredAt());
            orderReadModelRepositoryPg.save(orderPg);
        } catch (Exception e) {
            logger.error("Error saving to PostgreSQL", e);
        }
    }

    private void handleOrderItemRemoved(OrderItemRemovedEvent event) {
        try {
            // MySQL
            OrderReadModel order = orderReadModelRepository.findById(event.getOrderId())
                    .orElseThrow(() -> new RuntimeException("Order not found: " + event.getOrderId()));
            
            order.getItems().removeIf(item -> item.getProductId().equals(event.getProductId()));
            order.setTotalAmount(order.getItems().stream()
                    .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
            order.setUpdatedAt(event.getOccurredAt());
            orderReadModelRepository.save(order);
        } catch (Exception e) {
            logger.error("Error saving to MySQL", e);
        }

        try {
            // PostgreSQL
            OrderReadModelPg orderPg = orderReadModelRepositoryPg.findById(event.getOrderId())
                    .orElseThrow(() -> new RuntimeException("Order not found: " + event.getOrderId()));
            
            orderPg.getItems().removeIf(item -> item.getProductId().equals(event.getProductId()));
            orderPg.setTotalAmount(orderPg.getItems().stream()
                    .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
            orderPg.setUpdatedAt(event.getOccurredAt());
            orderReadModelRepositoryPg.save(orderPg);
        } catch (Exception e) {
            logger.error("Error saving to PostgreSQL", e);
        }
    }

    private void handleOrderConfirmed(OrderConfirmedEvent event) {
        updateOrderStatus(event.getOrderId(), OrderStatusReadModel.CONFIRMED, OrderStatusReadModelPg.CONFIRMED, event.getOccurredAt());
    }

    private void handleOrderShipped(OrderShippedEvent event) {
        updateOrderStatus(event.getOrderId(), OrderStatusReadModel.SHIPPED, OrderStatusReadModelPg.SHIPPED, event.getOccurredAt());
    }

    private void handleOrderCancelled(OrderCancelledEvent event) {
        updateOrderStatus(event.getOrderId(), OrderStatusReadModel.CANCELLED, OrderStatusReadModelPg.CANCELLED, event.getOccurredAt());
    }

    private void updateOrderStatus(UUID orderId, OrderStatusReadModel mysqlStatus, OrderStatusReadModelPg pgStatus, LocalDateTime occurredAt) {
        try {
            // MySQL
            OrderReadModel order = orderReadModelRepository.findById(orderId)
                    .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));
            order.setStatus(mysqlStatus);
            order.setUpdatedAt(occurredAt);
            orderReadModelRepository.save(order);
        } catch (Exception e) {
            logger.error("Error saving to MySQL", e);
        }

        try {
            // PostgreSQL
            OrderReadModelPg orderPg = orderReadModelRepositoryPg.findById(orderId)
                    .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));
            orderPg.setStatus(pgStatus);
            orderPg.setUpdatedAt(occurredAt);
            orderReadModelRepositoryPg.save(orderPg);
        } catch (Exception e) {
            logger.error("Error saving to PostgreSQL", e);
        }
    }
}
