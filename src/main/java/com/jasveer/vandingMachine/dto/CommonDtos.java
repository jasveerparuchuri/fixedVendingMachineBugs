package com.jasveer.vandingMachine.dto;

public class CommonDtos {

    public record MessageResponse(String message) {}

    public record BulkAddResponse(String message, int added_count) {}

    public record InsufficientCashError(String error, int required, int inserted) {}

    public record OutOfStockError(String error) {}
}
