package com.pd.boot_order_service.domain;

import com.pd.boot_order_service.domain.models.CreateOrderRequest;
import com.pd.boot_order_service.domain.models.OrderEntity;
import com.pd.boot_order_service.domain.models.OrderItemEntity;
import com.pd.boot_order_service.domain.models.OrderStatus;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

class OrderMapper {
    public static OrderEntity convertToEntity(CreateOrderRequest request) {
        OrderEntity newEntity = new OrderEntity();
        newEntity.setOrderNumber(UUID.randomUUID().toString());
        newEntity.setStatus(OrderStatus.NEW);
        newEntity.setCustomer(request.customer());
        newEntity.setDeliveryAddress(request.deliveryAddress());
        Set<OrderItemEntity> orderItems = new HashSet<>();
        for (OrderItem item : request.items()) {
            OrderItemEntity itemEntity = new OrderItemEntity();
            itemEntity.setCode(item.code());
            itemEntity.setName(item.name());
            itemEntity.setPrice(item.price());
            itemEntity.setQuantity(item.quantity());
            itemEntity.setOrder(newEntity);
            orderItems.add(itemEntity);
        }
        newEntity.setItems(orderItems);
        return newEntity;
    }
}
