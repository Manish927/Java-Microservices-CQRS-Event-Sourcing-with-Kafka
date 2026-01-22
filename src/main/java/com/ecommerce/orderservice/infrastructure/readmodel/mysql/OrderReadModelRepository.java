package com.ecommerce.orderservice.infrastructure.readmodel.mysql;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface OrderReadModelRepository extends JpaRepository<OrderReadModel, UUID> {
    List<OrderReadModel> findByCustomerId(String customerId);
}
