package com.pd.boot_order_service.web.exception;

public class InvalidOrderException extends RuntimeException {
    public InvalidOrderException(String s) {
        super(s);
    }
}
