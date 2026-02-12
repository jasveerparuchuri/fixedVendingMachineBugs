package com.jasveer.vandingMachine.exception;

public class InsufficientCashException extends BadRequestException {
    private final int required;
    private final int inserted;

    public InsufficientCashException(int required, int inserted) {
        super("Insufficient cash");
        this.required = required;
        this.inserted = inserted;
    }

    public int getRequired() { return required; }
    public int getInserted() { return inserted; }
}
