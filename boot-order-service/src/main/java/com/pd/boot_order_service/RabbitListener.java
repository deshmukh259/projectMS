package com.pd.boot_order_service;

import org.springframework.stereotype.Service;

@Service
public class RabbitListener {

    @org.springframework.amqp.rabbit.annotation.RabbitListener(queues = "${orders.new-orders-queue}")
    public void handleNewOrder(MyPayload payload) {
        System.out.println("new order payload = " + payload.content());
    }

    @org.springframework.amqp.rabbit.annotation.RabbitListener(queues = "${orders.delivered-orders-queue}")
    public void handleDeliveredOrder(MyPayload payload) {
        System.out.println("delivered payload = " + payload.content());
    }
}
