package com.pd.boot_order_service.domain;

import com.pd.boot_order_service.domain.models.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;

interface OrderRepository extends JpaRepository<OrderEntity, Long> {}
