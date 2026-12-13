package com.ecom.order.exception;

public class OrderAlreadyReturnedException extends RuntimeException {
    public OrderAlreadyReturnedException(String message) {
        super(message);
    }
}
