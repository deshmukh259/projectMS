package com.pd.catalog_service;

import static org.assertj.core.api.Assertions.*;
import static org.hamcrest.Matchers.*;

import com.pd.catalog_service.domain.Product;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.jdbc.Sql;

@Sql("/test-data.sql") // for every time for each test it will execute the sql,
// given, so our test wont fail due to insert/delete by other test
// IMP default resource is folder where it present
public class ProductControllerTest extends AbstractIT {

    @Test
    void shouldReturnProducts() {

        RestAssured.given()
                .contentType(ContentType.JSON)
                .when()
                .get("/api/products")
                .then()
                .statusCode(200)
                .body("data", hasSize(10))
                .body("totalElements", is(15))
                .body("pageNumber", is(1))
                .body("totalPages", is(2))
                .body("isFirst", is(true))
                .body("isLast", is(false))
                .body("hasNext", is(true))
                .body("hasPrevious", is(false));
    }

    @Test
    void shouldReturnProductByCode() {

        Product product = RestAssured.given()
                .contentType(ContentType.JSON)
                .when()
                .get("/api/products/B015")
                .then()
                .statusCode(200)
                .extract()
                .body()
                .as(Product.class);

        assertThat(product.price()).isEqualByComparingTo(new BigDecimal("879"));
    }

    @Test
    void sholudReturnNotFoundWhenProductCodeNotExist() {

        RestAssured.given()
                .contentType(ContentType.JSON)
                .when()
                .get("/api/products/4444")
                .then()
                .statusCode(404)
                .body("title", is("Product Not Found"));
    }
}
