package com.pd.boot_order_service.web.controllers;

import com.pd.boot_order_service.domain.OrderService;
import com.pd.boot_order_service.domain.SecurityService;
import com.pd.boot_order_service.domain.models.CreateOrderRequest;
import com.pd.boot_order_service.domain.models.CreateOrderResponse;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@Slf4j
public class OrderController {

    private final OrderService orderService;
    private final SecurityService securityService;

    public OrderController(OrderService orderService, SecurityService securityService) {
        this.orderService = orderService;
        this.securityService = securityService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    CreateOrderResponse createOrder(@Valid @RequestBody CreateOrderRequest request) {

        String userName = securityService.getLoginUserName();
        log.info("Create order for user : {}", userName);
        return orderService.createOrder(userName, request);
    }
}
