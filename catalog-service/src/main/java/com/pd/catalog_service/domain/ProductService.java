package com.pd.catalog_service.domain;

import com.pd.catalog_service.ApplicationConfiguration;
import com.pd.catalog_service.web.controller.ProductResult;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final ApplicationConfiguration applicationConfiguration;

    public ProductService(ProductRepository productRepository, ApplicationConfiguration applicationConfiguration) {
        this.productRepository = productRepository;
        this.applicationConfiguration = applicationConfiguration;
    }

    public ProductResult<Product> getAllProducts(int pageNo) {
        Sort s = Sort.by("name").ascending();
        pageNo = pageNo <= 1 ? 0 : pageNo - 1;
        Pageable page = PageRequest.of(pageNo, applicationConfiguration.pageSize(), s);
        Page<Product> productEntities = productRepository.findAll(page).map(ProductMapper::toProduct);
        return new ProductResult<>(
                productEntities.getContent(),
                productEntities.getTotalElements(),
                productEntities.getNumber() + 1,
                productEntities.getTotalPages(),
                productEntities.isFirst(),
                productEntities.isLast(),
                productEntities.hasNext(),
                productEntities.hasPrevious());
    }

    public Optional<Product> getProductByCode(String code) {
        return productRepository.findByCode(code).map(ProductMapper::toProduct);
    }
}
