package com.pd.boot_order_service;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import java.math.BigDecimal;
import org.hamcrest.CoreMatchers;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

public class OrderControllerTests extends AbstractIT {

    @Nested
    class CreateOrderTests {
        @Test
        void shouldCreateOrderSuccessfully() {
            mockGetProductByCode("P0123", "Shoes", new BigDecimal("25"));
            var payload = """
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
                        "addressLine1": "Mumbai",
                        "addressLine2": "Mumbai",
                        "city": "Mumbai",
                        "state": "Mumbai",
                        "zipCode": "111101",
                        "country": "India"
                      }
                    }
                    """;
            RestAssured.given()
                    .contentType(ContentType.JSON)
                    .body(payload)
                    .when()
                    .post("/api/orders")
                    .then()
                    .statusCode(HttpStatus.CREATED.value())
                    .body("orderNumber", CoreMatchers.notNullValue());
        }

        @Test
        void shouldReturnBadRequestWhenMandatoryDataIsMissing() {
            var payload = TestDataFactory.createOrderRequestWithInvalidCustomer();
            RestAssured.given()
                    .contentType(ContentType.JSON)
                    .body(payload)
                    .when()
                    .post("api/orders")
                    .then()
                    .statusCode(HttpStatus.BAD_REQUEST.value());
        }
    }
}
