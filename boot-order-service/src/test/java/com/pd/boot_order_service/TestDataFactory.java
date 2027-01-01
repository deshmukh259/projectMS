package com.pd.boot_order_service;

import org.jspecify.annotations.Nullable;

public class TestDataFactory {
    public static String createOrderRequestWithInvalidCustomer() {

        return """
                {
                      "items": [
                        {
                          "code": "P0123",
                          "name": "Shoes",
                          "price": 25,
                          "quantity": 1
                        }
                      ],
                      "customer": {
                        "email": "ram@example.com",
                        "phone": "7841989649"
                      },
                      "deliveryAddress": {
                        "addressLine1": "Mumbai",
                        "addressLine2": "Mumbai",
                        "city": "Mumbai",
                        "state": "Mumbai",
                        "zipCode": "111101",
                        "country": "India"
                      }
                    }
                """;
    }

    public static @Nullable String createOrderRequestWithInvalidDeliveryAddress() {
        return """
                    {
                      "items": [
                        {
                          "code": "P0123",
                          "name": "Shoes",
                          "price": 25,
                          "quantity": 1
                        }
                      ],
                      "customer": {
                        "name": "Ram",
                        "email": "ram@example.com",
                        "phone": "7841989649"
                      },
                      "deliveryAddress": {
                        "addressLine2": "Mumbai",
                        "city": "Mumbai",
                        "state": "Mumbai",
                        "zipCode": "111101",
                        "country": ""
                      }
                    }
                    """;
    }

    public static @Nullable String createOrderRequestWithNoItems() {

        return """
                    {
                      "items": [

                      ],
                      "customer": {
                        "name": "Ram",
                        "email": "ram@example.com",
                        "phone": "7841989649"
                      },
                      "deliveryAddress": {
                        "addressLine1": "Mumbai",
                        "addressLine2": "Mumbai",
                        "city": "Mumbai",
                        "state": "Mumbai",
                        "zipCode": "111101",
                        "country": "India"
                      }
                    }
                    """;
    }
}
