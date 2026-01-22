package com.ecommerce.orderservice.application.queries;

import lombok.AllArgsConstructor;
import lombok.Getter;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class GetOrderQuery {
    private UUID orderId;
}
