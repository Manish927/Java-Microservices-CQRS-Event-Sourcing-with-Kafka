package com.ecommerce.orderservice.application.mediator;

public interface QueryHandler<TQuery, TResult> {
    TResult handle(TQuery query);
}
