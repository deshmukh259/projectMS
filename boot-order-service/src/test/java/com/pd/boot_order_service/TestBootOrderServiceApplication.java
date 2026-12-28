package com.pd.boot_order_service;

import org.springframework.boot.SpringApplication;

public class TestBootOrderServiceApplication {

    public static void main(String[] args) {
        SpringApplication.from(BootOrderServiceApplication::main)
                .with(TestcontainersConfiguration.class)
                .run(args);
    }
}
