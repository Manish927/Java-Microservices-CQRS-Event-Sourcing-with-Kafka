package com.ecommerce.orderservice.application.handlers;

import com.ecommerce.orderservice.application.queries.GetAllOrdersQuery;
import com.ecommerce.orderservice.application.mediator.QueryHandler;
import com.ecommerce.orderservice.infrastructure.readmodel.mysql.OrderReadModel;
import com.ecommerce.orderservice.infrastructure.readmodel.mysql.OrderReadModelRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GetAllOrdersQueryHandler implements QueryHandler<GetAllOrdersQuery, List<OrderReadModel>> {
    private final OrderReadModelRepository orderReadModelRepository;

    public GetAllOrdersQueryHandler(OrderReadModelRepository orderReadModelRepository) {
        this.orderReadModelRepository = orderReadModelRepository;
    }

    @Override
    public List<OrderReadModel> handle(GetAllOrdersQuery query) {
        return orderReadModelRepository.findAll();
    }
}
