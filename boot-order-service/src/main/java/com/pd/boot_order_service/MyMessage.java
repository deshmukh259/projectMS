package com.pd.boot_order_service;

public record MyMessage(String routingKey, MyPayload payload) {}
