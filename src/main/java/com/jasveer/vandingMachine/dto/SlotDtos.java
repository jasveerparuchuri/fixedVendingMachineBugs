package com.jasveer.vandingMachine.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.util.List;

public class SlotDtos {

    public record SlotCreateRequest(
            @NotBlank String code,
            @Min(1) int capacity
    ) {}

    public record SlotResponse(
            Long id,
            String code,
            int capacity,
            int current_item_count
    ) {}

    public record SlotFullViewItemResponse(
            Long id,
            String name,
            int price,
            int quantity
    ) {}

    public record SlotFullViewResponse(
            Long id,
            String code,
            int capacity,
            List<SlotFullViewItemResponse> items
    ) {}
}
