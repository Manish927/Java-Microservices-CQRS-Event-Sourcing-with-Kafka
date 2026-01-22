package com.ecommerce.orderservice.application.handlers;

import com.ecommerce.orderservice.application.commands.ConfirmOrderCommand;
import com.ecommerce.orderservice.application.mediator.CommandHandler;
import com.ecommerce.orderservice.domain.events.DomainEvent;
import com.ecommerce.orderservice.domain.model.Order;
import com.ecommerce.orderservice.infrastructure.eventstore.EventStoreRepository;
import com.ecommerce.orderservice.infrastructure.kafka.EventPublisher;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ConfirmOrderCommandHandler implements CommandHandler<ConfirmOrderCommand, Void> {
    private final EventStoreRepository eventStoreRepository;
    private final EventPublisher eventPublisher;

    public ConfirmOrderCommandHandler(EventStoreRepository eventStoreRepository, EventPublisher eventPublisher) {
        this.eventStoreRepository = eventStoreRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public Void handle(ConfirmOrderCommand command) {
        List<DomainEvent> events = eventStoreRepository.getEvents(command.getOrderId());
        Order order = Order.replay(events);
        
        order.confirm();
        
        eventStoreRepository.saveEvents(order.getOrderId(), order.getUncommittedEvents(), order.getVersion() - order.getUncommittedEvents().size());
        order.getUncommittedEvents().forEach(eventPublisher::publish);
        order.markEventsAsCommitted();
        return null;
    }
}
