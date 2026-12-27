package com.pd.catalog_service.web.controller;

public class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(String s) {
        super(s);
    }

    public static ProductNotFoundException forCode(String code) {

        return new ProductNotFoundException("Product not fount for code : " + code);
    }
}
