package com.pd.boot_order_service;

import com.pd.boot_order_service.config.ApplicationProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/event/")
public class RabbitMRDemoController {

    private final RabbitTemplate rabbitTemplate;
    protected final ApplicationProperties applicationProperties;

    public RabbitMRDemoController(RabbitTemplate rabbitTemplate, ApplicationProperties applicationProperties) {
        this.rabbitTemplate = rabbitTemplate;
        this.applicationProperties = applicationProperties;
    }

    @PostMapping("send")
    public void sendMessage(@RequestBody MyMessage message) {

        rabbitTemplate.convertAndSend(
                applicationProperties.orderEventsExchange(), message.routingKey(), message.payload());
    }
}
