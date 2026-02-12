package com.jasveer.vandingMachine.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class PurchaseDtos {

    public record PurchaseRequest(
             @NotNull  Long item_id, // item id cannot be null to purchase
            @Min(0) int cash_inserted
    ) {}

    public record PurchaseResponse(
            String item,
            int price,
            int cash_inserted,
            int change_returned,
            int remaining_quantity,
            String message
    ) {}

    public record ChangeBreakdownResponse(
            int change,
            java.util.Map<String, Integer> denominations
    ) {}
}
