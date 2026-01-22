package com.ecommerce.orderservice.application.commands;

import lombok.AllArgsConstructor;
import lombok.Getter;
import java.math.BigDecimal;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class AddOrderItemCommand {
    private UUID orderId;
    private String productId;
    private String productName;
    private int quantity;
    private BigDecimal price;
}
