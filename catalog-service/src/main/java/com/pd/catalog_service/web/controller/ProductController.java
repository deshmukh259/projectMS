package com.pd.catalog_service.web.controller;

import com.pd.catalog_service.domain.Product;
import com.pd.catalog_service.domain.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

    @GetMapping("/{code}")
    ResponseEntity<Product> getProductsByCode(@PathVariable String code) {

        return productService
                .getProductByCode(code)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> ProductNotFoundException.forCode(code));
    }

    //    void sleep() {
    //        try {
    //            Thread.sleep(1000);
    //        } catch (InterruptedException e) {
    //            e.printStackTrace();
    //        }
    //    }
}
