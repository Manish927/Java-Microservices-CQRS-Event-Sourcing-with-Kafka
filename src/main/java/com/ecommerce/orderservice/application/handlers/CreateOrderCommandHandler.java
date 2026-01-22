package com.ecommerce.orderservice.application.handlers;

import com.ecommerce.orderservice.application.commands.CreateOrderCommand;
import com.ecommerce.orderservice.application.mediator.CommandHandler;
import com.ecommerce.orderservice.domain.model.Order;
import com.ecommerce.orderservice.infrastructure.eventstore.EventStoreRepository;
import com.ecommerce.orderservice.infrastructure.kafka.EventPublisher;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class CreateOrderCommandHandler implements CommandHandler<CreateOrderCommand, UUID> {
    private final EventStoreRepository eventStoreRepository;
    private final EventPublisher eventPublisher;

    public CreateOrderCommandHandler(EventStoreRepository eventStoreRepository,
                                    EventPublisher eventPublisher) {
        this.eventStoreRepository = eventStoreRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public UUID handle(CreateOrderCommand command) {
        Order order = Order.create(command.getOrderId(), command.getCustomerId());
        
        // Save events to event store
        eventStoreRepository.saveEvents(order.getOrderId(), order.getUncommittedEvents(), 0);
        
        // Publish events to Kafka
        order.getUncommittedEvents().forEach(eventPublisher::publish);
        
        order.markEventsAsCommitted();
        return order.getOrderId();
    }
}
