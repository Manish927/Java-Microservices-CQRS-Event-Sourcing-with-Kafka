package com.ecommerce.orderservice.application.handlers;

import com.ecommerce.orderservice.application.queries.GetOrderQuery;
import com.ecommerce.orderservice.application.mediator.QueryHandler;
import com.ecommerce.orderservice.infrastructure.readmodel.mysql.OrderReadModel;
import com.ecommerce.orderservice.infrastructure.readmodel.mysql.OrderReadModelRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class GetOrderQueryHandler implements QueryHandler<GetOrderQuery, Optional<OrderReadModel>> {
    private final OrderReadModelRepository orderReadModelRepository;

    public GetOrderQueryHandler(OrderReadModelRepository orderReadModelRepository) {
        this.orderReadModelRepository = orderReadModelRepository;
    }

    @Override
    public Optional<OrderReadModel> handle(GetOrderQuery query) {
        return orderReadModelRepository.findById(query.getOrderId());
    }
}
