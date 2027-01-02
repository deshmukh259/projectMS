package com.pd.boot_order_service.domain;

import com.pd.boot_order_service.domain.models.CreateOrderRequest;
import com.pd.boot_order_service.domain.models.CreateOrderResponse;
import com.pd.boot_order_service.domain.models.OrderEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderValidator orderValidator;

    public OrderService(OrderRepository orderRepository, OrderValidator orderValidator) {
        this.orderRepository = orderRepository;
        this.orderValidator = orderValidator;
    }

    public CreateOrderResponse createOrder(String userName, CreateOrderRequest request) {
        orderValidator.validate(request);
        OrderEntity orderEntity = OrderMapper.convertToEntity(request);
        orderEntity.setUserName(userName);
        OrderEntity savedEntity = orderRepository.save(orderEntity);
        log.info("Created order with orderNumber {}", savedEntity.getOrderNumber());
        return new CreateOrderResponse(savedEntity.getOrderNumber());
    }
}
