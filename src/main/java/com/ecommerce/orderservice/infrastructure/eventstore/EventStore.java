package com.ecommerce.orderservice.infrastructure.eventstore;

import com.ecommerce.orderservice.domain.events.DomainEvent;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface EventStore extends MongoRepository<StoredEvent, String> {
    List<StoredEvent> findByAggregateIdOrderByVersionAsc(UUID aggregateId);
    List<StoredEvent> findAllByOrderByOccurredAtAsc();
}
