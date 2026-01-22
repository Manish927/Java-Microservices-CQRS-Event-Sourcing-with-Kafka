package com.ecommerce.orderservice.domain.model;

import com.ecommerce.orderservice.domain.events.*;
import lombok.Getter;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
public class Order {
    private UUID orderId;
    private String customerId;
    private OrderStatus status;
    private BigDecimal totalAmount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private int version; // For optimistic concurrency control
    private List<OrderItem> items;

    // Uncommitted events for event sourcing
    private final List<DomainEvent> uncommittedEvents = new ArrayList<>();

    private Order() {
        this.items = new ArrayList<>();
        this.version = 0;
    }

    public static Order create(UUID orderId, String customerId) {
        Order order = new Order();
        order.orderId = orderId;
        order.customerId = customerId;
        order.status = OrderStatus.CREATED;
        order.totalAmount = BigDecimal.ZERO;
        order.createdAt = LocalDateTime.now();
        order.updatedAt = LocalDateTime.now();

        order.raiseEvent(new OrderCreatedEvent(orderId, customerId, LocalDateTime.now()));
        return order;
    }

    public void addItem(String productId, String productName, int quantity, BigDecimal price) {
        if (this.status != OrderStatus.CREATED) {
            throw new IllegalStateException("Cannot add items to order in " + status + " status");
        }

        OrderItem item = new OrderItem(productId, productName, quantity, price);
        this.items.add(item);
        this.totalAmount = this.totalAmount.add(item.getSubtotal());
        this.updatedAt = LocalDateTime.now();

        raiseEvent(new OrderItemAddedEvent(orderId, productId, productName, quantity, price, LocalDateTime.now()));
    }

    public void removeItem(String productId) {
        if (this.status != OrderStatus.CREATED) {
            throw new IllegalStateException("Cannot remove items from order in " + status + " status");
        }

        OrderItem itemToRemove = items.stream()
                .filter(item -> item.getProductId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Item not found: " + productId));

        this.items.remove(itemToRemove);
        this.totalAmount = this.totalAmount.subtract(itemToRemove.getSubtotal());
        this.updatedAt = LocalDateTime.now();

        raiseEvent(new OrderItemRemovedEvent(orderId, productId, LocalDateTime.now()));
    }

    public void confirm() {
        if (this.status != OrderStatus.CREATED) {
            throw new IllegalStateException("Cannot confirm order in " + status + " status");
        }
        if (this.items.isEmpty()) {
            throw new IllegalStateException("Cannot confirm order without items");
        }

        this.status = OrderStatus.CONFIRMED;
        this.updatedAt = LocalDateTime.now();

        raiseEvent(new OrderConfirmedEvent(orderId, customerId, totalAmount, LocalDateTime.now()));
    }

    public void ship() {
        if (this.status != OrderStatus.CONFIRMED) {
            throw new IllegalStateException("Cannot ship order in " + status + " status");
        }

        this.status = OrderStatus.SHIPPED;
        this.updatedAt = LocalDateTime.now();

        raiseEvent(new OrderShippedEvent(orderId, LocalDateTime.now()));
    }

    public void cancel() {
        if (this.status == OrderStatus.SHIPPED || this.status == OrderStatus.DELIVERED) {
            throw new IllegalStateException("Cannot cancel order in " + status + " status");
        }

        this.status = OrderStatus.CANCELLED;
        this.updatedAt = LocalDateTime.now();

        raiseEvent(new OrderCancelledEvent(orderId, LocalDateTime.now()));
    }

    // Replay events to recreate aggregate state
    public static Order replay(List<DomainEvent> events) {
        Order order = new Order();
        for (DomainEvent event : events) {
            order.apply(event);
        }
        order.uncommittedEvents.clear(); // Clear after replay
        return order;
    }

    public void apply(DomainEvent event) {
        if (event instanceof OrderCreatedEvent e) {
            this.orderId = e.getOrderId();
            this.customerId = e.getCustomerId();
            this.status = OrderStatus.CREATED;
            this.totalAmount = BigDecimal.ZERO;
            this.createdAt = e.getOccurredAt();
            this.updatedAt = e.getOccurredAt();
            this.version++;
        } else if (event instanceof OrderItemAddedEvent e) {
            OrderItem item = new OrderItem(e.getProductId(), e.getProductName(), e.getQuantity(), e.getPrice());
            this.items.add(item);
            this.totalAmount = this.totalAmount.add(item.getSubtotal());
            this.updatedAt = e.getOccurredAt();
            this.version++;
        } else if (event instanceof OrderItemRemovedEvent e) {
            this.items.removeIf(item -> item.getProductId().equals(e.getProductId()));
            // Recalculate total
            this.totalAmount = items.stream()
                    .map(OrderItem::getSubtotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            this.updatedAt = e.getOccurredAt();
            this.version++;
        } else if (event instanceof OrderConfirmedEvent e) {
            this.status = OrderStatus.CONFIRMED;
            this.updatedAt = e.getOccurredAt();
            this.version++;
        } else if (event instanceof OrderShippedEvent e) {
            this.status = OrderStatus.SHIPPED;
            this.updatedAt = e.getOccurredAt();
            this.version++;
        } else if (event instanceof OrderCancelledEvent e) {
            this.status = OrderStatus.CANCELLED;
            this.updatedAt = e.getOccurredAt();
            this.version++;
        }
    }

    private void raiseEvent(DomainEvent event) {
        this.uncommittedEvents.add(event);
        apply(event);
    }

    public void markEventsAsCommitted() {
        this.uncommittedEvents.clear();
    }

    public List<DomainEvent> getUncommittedEvents() {
        return new ArrayList<>(uncommittedEvents);
    }
}
