package com.ecommerce.orderservice.application.commands;

import lombok.AllArgsConstructor;
import lombok.Getter;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class ConfirmOrderCommand {
    private UUID orderId;
}
