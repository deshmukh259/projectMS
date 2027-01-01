package com.pd.boot_order_service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.pd.boot_order_service.domain.OrderService;
import com.pd.boot_order_service.domain.SecurityService;
import com.pd.boot_order_service.domain.models.CreateOrderRequest;
import com.pd.boot_order_service.web.controllers.OrderController;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import tools.jackson.databind.ObjectMapper;

@WebMvcTest(OrderController.class)
public class OrderControllerUnitest {

    @MockitoBean
    private OrderService orderService;

    @MockitoBean
    private SecurityService securityService;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        Mockito.when(securityService.getLoginUserName()).thenReturn("Ram");
    }

    @ParameterizedTest(name = "[{index}]-{0}")
    @MethodSource("createOrderRequestProvider")
    void shouldReturnBadRequestWhenOrderPayloadIsInvalid(String createOrderRequest) throws Exception {

        Mockito.when(orderService.createOrder(eq("Ram"), any(CreateOrderRequest.class)))
                .thenReturn(null);

        mockMvc.perform(MockMvcRequestBuilders.post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content((createOrderRequest)))
                .andExpect(status().isBadRequest());
    }

    static Stream<Arguments> createOrderRequestProvider() {
        return Stream.of(
                Arguments.arguments(Named.named(
                        "Order with invalid Customer", TestDataFactory.createOrderRequestWithInvalidCustomer())),
                Arguments.arguments(Named.named(
                        "Order with invalid Delivery Address",
                        TestDataFactory.createOrderRequestWithInvalidDeliveryAddress())),
                Arguments.arguments(
                        Named.named("Order with invalid No Items", TestDataFactory.createOrderRequestWithNoItems())));
    }
}
