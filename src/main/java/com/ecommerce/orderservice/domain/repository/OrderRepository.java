package com.ecommerce.orderservice.domain.repository;

import com.ecommerce.orderservice.domain.model.Order;
import java.util.UUID;

public interface OrderRepository {
    void save(Order order);
    Order findById(UUID orderId);
}
