package com.pd.catalog_service;

import com.pd.catalog_service.domain.ProductEntity;
import com.pd.catalog_service.domain.ProductRepository;
import java.util.List;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.jdbc.Sql;

@DataJpaTest(
        properties = {
            "spring.test.database.replace=none",
            // "spring.datasource.url=jdbc:tc:postgresql:16-alpine:///db"
        } // default data jap test use in-memory db like
        )
@Import(TestcontainersConfiguration.class)
@Sql("/test-data.sql") // we have commented above use of test container and her we are using already configured test
// container
// sql file here for each test case it will truncate the table and insert the data.
class ProductRepositoryTest {
    @Autowired
    private ProductRepository productRepository;

    @Test
    void shouldGetAllProducts() {
        List<ProductEntity> all = productRepository.findAll();
        Assertions.assertThat(all).hasSize(15);
    }
}
