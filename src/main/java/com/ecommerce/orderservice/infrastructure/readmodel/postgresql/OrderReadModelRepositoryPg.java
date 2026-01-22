package com.ecommerce.orderservice.infrastructure.readmodel.postgresql;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface OrderReadModelRepositoryPg extends JpaRepository<OrderReadModelPg, UUID> {
    List<OrderReadModelPg> findByCustomerId(String customerId);
}
