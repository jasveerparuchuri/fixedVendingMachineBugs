package com.jasveer.vandingMachine.exception;

public class OutOfStockException extends BadRequestException {
    public OutOfStockException() {
        super("Item out of stock");
    }
}
