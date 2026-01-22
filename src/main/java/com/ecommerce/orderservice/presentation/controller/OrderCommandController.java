package com.ecommerce.orderservice.presentation.controller;

import com.ecommerce.orderservice.application.commands.*;
import com.ecommerce.orderservice.application.mediator.Mediator;
import com.ecommerce.orderservice.presentation.controller.dto.AddItemRequest;
import com.ecommerce.orderservice.presentation.controller.dto.CreateOrderRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderCommandController {
    private final Mediator mediator;

    public OrderCommandController(Mediator mediator) {
        this.mediator = mediator;
    }

    @PostMapping
    public ResponseEntity<UUID> createOrder(@RequestBody CreateOrderRequest request) {
        UUID orderId = request.getOrderId() != null ? request.getOrderId() : UUID.randomUUID();
        CreateOrderCommand command = new CreateOrderCommand(orderId, request.getCustomerId());
        UUID result = mediator.send(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @PostMapping("/{orderId}/items")
    public ResponseEntity<Void> addItem(@PathVariable UUID orderId, @RequestBody AddItemRequest request) {
        AddOrderItemCommand command = new AddOrderItemCommand(
            orderId,
            request.getProductId(),
            request.getProductName(),
            request.getQuantity(),
            request.getPrice()
        );
        mediator.send(command);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{orderId}/items/{productId}")
    public ResponseEntity<Void> removeItem(@PathVariable UUID orderId, @PathVariable String productId) {
        RemoveOrderItemCommand command = new RemoveOrderItemCommand(orderId, productId);
        mediator.send(command);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{orderId}/confirm")
    public ResponseEntity<Void> confirmOrder(@PathVariable UUID orderId) {
        ConfirmOrderCommand command = new ConfirmOrderCommand(orderId);
        mediator.send(command);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{orderId}/ship")
    public ResponseEntity<Void> shipOrder(@PathVariable UUID orderId) {
        ShipOrderCommand command = new ShipOrderCommand(orderId);
        mediator.send(command);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{orderId}/cancel")
    public ResponseEntity<Void> cancelOrder(@PathVariable UUID orderId) {
        CancelOrderCommand command = new CancelOrderCommand(orderId);
        mediator.send(command);
        return ResponseEntity.ok().build();
    }
}
