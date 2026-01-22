package com.ecommerce.orderservice.application.mediator;

public interface CommandHandler<TCommand, TResult> {
    TResult handle(TCommand command);
}
