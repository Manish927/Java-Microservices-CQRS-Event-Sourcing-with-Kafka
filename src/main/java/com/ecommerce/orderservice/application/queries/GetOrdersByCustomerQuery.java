package com.ecommerce.orderservice.application.queries;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class GetOrdersByCustomerQuery {
    private String customerId;
}
