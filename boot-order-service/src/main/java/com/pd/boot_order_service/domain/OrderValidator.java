package com.pd.boot_order_service.domain;

import com.pd.boot_order_service.client.Product;
import com.pd.boot_order_service.client.ProductServiceClient;
import com.pd.boot_order_service.domain.models.CreateOrderRequest;
import com.pd.boot_order_service.web.exception.InvalidOrderException;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class OrderValidator {

    private final ProductServiceClient client;

    public OrderValidator(ProductServiceClient client) {
        this.client = client;
    }

    public void validate(CreateOrderRequest request) {
        Set<OrderItem> items = request.items();
        for (OrderItem item : items) {
            Product product = client.getProductByCode(item.code())
                    .orElseThrow(() -> new InvalidOrderException("Invalid product code : " + item.code()));
            if (item.price().compareTo(product.price()) != 0) {
                log.error(
                        "Product price not matching, actial price  :{} and received price {}",
                        product.price(),
                        item.price());
                throw new InvalidOrderException("Product proce not matching, code :" + item.code());
            }
        }
    }
}
