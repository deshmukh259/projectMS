package com.pd.catalog_service.web.controller;

import com.pd.catalog_service.domain.Product;
import com.pd.catalog_service.domain.ProductService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
class ProductController {

    private final ProductService productService;


    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    ProductResult<Product> getProducts(@RequestParam(name = "page", defaultValue = "1") String page) {
        return productService.getAllProducts(Integer.parseInt(page));
    }
}
