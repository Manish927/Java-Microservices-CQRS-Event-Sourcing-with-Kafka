package com.ecommerce.orderservice.application.handlers;

import com.ecommerce.orderservice.application.commands.AddOrderItemCommand;
import com.ecommerce.orderservice.application.mediator.CommandHandler;
import com.ecommerce.orderservice.domain.events.DomainEvent;
import com.ecommerce.orderservice.domain.model.Order;
import com.ecommerce.orderservice.infrastructure.eventstore.EventStoreRepository;
import com.ecommerce.orderservice.infrastructure.kafka.EventPublisher;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class AddOrderItemCommandHandler implements CommandHandler<AddOrderItemCommand, Void> {
    private final EventStoreRepository eventStoreRepository;
    private final EventPublisher eventPublisher;

    public AddOrderItemCommandHandler(EventStoreRepository eventStoreRepository, EventPublisher eventPublisher) {
        this.eventStoreRepository = eventStoreRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public Void handle(AddOrderItemCommand command) {
        // Load aggregate from event store
        List<DomainEvent> events = eventStoreRepository.getEvents(command.getOrderId());
        Order order = Order.replay(events);
        
        // Execute command
        order.addItem(command.getProductId(), command.getProductName(), 
                     command.getQuantity(), command.getPrice());
        
        // Save new events
        eventStoreRepository.saveEvents(order.getOrderId(), order.getUncommittedEvents(), order.getVersion() - order.getUncommittedEvents().size());
        
        // Publish events to Kafka
        order.getUncommittedEvents().forEach(eventPublisher::publish);
        
        order.markEventsAsCommitted();
        return null;
    }
}
