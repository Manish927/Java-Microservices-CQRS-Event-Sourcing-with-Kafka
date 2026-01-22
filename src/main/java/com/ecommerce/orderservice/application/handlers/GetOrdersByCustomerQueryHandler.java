package com.ecommerce.orderservice.application.handlers;

import com.ecommerce.orderservice.application.queries.GetOrdersByCustomerQuery;
import com.ecommerce.orderservice.application.mediator.QueryHandler;
import com.ecommerce.orderservice.infrastructure.readmodel.mysql.OrderReadModel;
import com.ecommerce.orderservice.infrastructure.readmodel.mysql.OrderReadModelRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GetOrdersByCustomerQueryHandler implements QueryHandler<GetOrdersByCustomerQuery, List<OrderReadModel>> {
    private final OrderReadModelRepository orderReadModelRepository;

    public GetOrdersByCustomerQueryHandler(OrderReadModelRepository orderReadModelRepository) {
        this.orderReadModelRepository = orderReadModelRepository;
    }

    @Override
    public List<OrderReadModel> handle(GetOrdersByCustomerQuery query) {
        return orderReadModelRepository.findByCustomerId(query.getCustomerId());
    }
}
