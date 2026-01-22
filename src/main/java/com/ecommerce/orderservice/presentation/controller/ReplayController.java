package com.ecommerce.orderservice.presentation.controller;

import com.ecommerce.orderservice.application.service.EventReplayService;
import com.ecommerce.orderservice.domain.model.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/replay")
public class ReplayController {
    private final EventReplayService eventReplayService;

    public ReplayController(EventReplayService eventReplayService) {
        this.eventReplayService = eventReplayService;
    }

    @GetMapping("/aggregate/{orderId}")
    public ResponseEntity<Order> replayAggregate(@PathVariable UUID orderId) {
        Order order = eventReplayService.replayAggregate(orderId);
        return ResponseEntity.ok(order);
    }

    @PostMapping("/mysql")
    public ResponseEntity<String> replayToMySQL() {
        eventReplayService.replayToMySQL();
        return ResponseEntity.ok("MySQL read database replayed successfully");
    }

    @PostMapping("/postgresql")
    public ResponseEntity<String> replayToPostgreSQL() {
        eventReplayService.replayToPostgreSQL();
        return ResponseEntity.ok("PostgreSQL read database replayed successfully");
    }
}
