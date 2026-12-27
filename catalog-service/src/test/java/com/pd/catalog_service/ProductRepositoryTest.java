package com.pd.catalog_service;

import static org.assertj.core.api.Assertions.*;

import com.pd.catalog_service.domain.ProductEntity;
import com.pd.catalog_service.domain.ProductRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.jdbc.Sql;

@DataJpaTest(
        properties = {"spring.test.database.replace=none", "spring.datasource.url=jdbc:tc:postgresql:16-alpine:///db"
        } // default data jap test use in-memory db like
        )
// @Import(TestcontainersConfiguration.class)
@Sql("/test-data.sql") // we have commented above use of test container and her we are using already configured test
// container
// sql file here for each test case it will truncate the table and insert the data.
class ProductRepositoryTest {
    @Autowired
    private ProductRepository productRepository;

    @Test
    void shouldGetAllProducts() {
        List<ProductEntity> all = productRepository.findAll();
        assertThat(all).hasSize(15);
    }

    @Test
    void shouldGetProductByICode() {
        ProductEntity productEntity = productRepository.findByCode("B015").orElseThrow();
        assertThat(productEntity.getCode()).isEqualTo("B015");
        assertThat(productEntity.getName()).isEqualTo("Site Reliability Engineering");
        assertThat(productEntity.getDescription()).isEqualTo("Running reliable services at scale");
        // B015
        // ('B015', 'Site Reliability Engineering', 'Running reliable services at scale',
        // 'https://example.com/images/b015.jpg', 879.00);

    }

    @Test
    void shouldReturnEmpty() {
        assertThat(productRepository.findByCode("111fdf")).isEmpty();
    }
}
