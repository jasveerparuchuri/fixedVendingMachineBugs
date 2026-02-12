package com.jasveer.vandingMachine.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public class ItemDtos {

    public record ItemCreateRequest(
            @NotBlank String name,
            @Min(1) int price,
            @Min(1) int quantity
    ) {}

    public record ItemBulkEntry(
            @NotBlank String name,
            @Min(1) int price,
            @Min(1) int quantity
    ) {}

    public record ItemBulkAddRequest(
            @NotEmpty List<@Valid ItemBulkEntry> items
    ) {}

    public record ItemResponse(
            Long id,
            String name,
            int price,
            int quantity
    ) {}

    public record ItemDetailResponse(
            Long id,
            String name,
            int price,
            int quantity,
            Long slot_id
    ) {}

    public record ItemPriceUpdateRequest(
            @Min(1) int price
    ) {}

    public record BulkRemoveBody(
             @NotEmpty List<Long> item_ids // validation error if there is body list cannot be empty
    ) {}
}
