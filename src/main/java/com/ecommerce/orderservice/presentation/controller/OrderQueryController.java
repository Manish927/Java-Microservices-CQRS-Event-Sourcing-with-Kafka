package com.ecommerce.orderservice.presentation.controller;

import com.ecommerce.orderservice.application.queries.*;
import com.ecommerce.orderservice.application.mediator.Mediator;
import com.ecommerce.orderservice.infrastructure.readmodel.mysql.OrderReadModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderQueryController {
    private final Mediator mediator;

    public OrderQueryController(Mediator mediator) {
        this.mediator = mediator;
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderReadModel> getOrder(@PathVariable UUID orderId) {
        GetOrderQuery query = new GetOrderQuery(orderId);
        Optional<OrderReadModel> order = mediator.query(query);
        return order.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<OrderReadModel>> getAllOrders() {
        GetAllOrdersQuery query = new GetAllOrdersQuery();
        List<OrderReadModel> orders = mediator.query(query);
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<OrderReadModel>> getOrdersByCustomer(@PathVariable String customerId) {
        GetOrdersByCustomerQuery query = new GetOrdersByCustomerQuery(customerId);
        List<OrderReadModel> orders = mediator.query(query);
        return ResponseEntity.ok(orders);
    }
}
