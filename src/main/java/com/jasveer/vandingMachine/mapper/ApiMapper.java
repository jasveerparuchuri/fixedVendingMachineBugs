package com.jasveer.vandingMachine.mapper;


import com.jasveer.vandingMachine.dto.ItemDtos;
import com.jasveer.vandingMachine.dto.SlotDtos;
import com.jasveer.vandingMachine.entity.Item;
import com.jasveer.vandingMachine.entity.Slot;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ApiMapper {

    public SlotDtos.SlotResponse toSlotResponse(Slot s) {
        return new SlotDtos.SlotResponse(
                s.getId(),
                s.getCode(),
                s.getCapacity(),
                s.getCurrentItemCount()
        );
    }

    public SlotDtos.SlotFullViewResponse toSlotFullView(Slot s) {
        List<SlotDtos.SlotFullViewItemResponse> items = s.getItems().stream()
                .map(i -> new SlotDtos.SlotFullViewItemResponse(
                        i.getId(), i.getName(), i.getPrice(), i.getQuantity()
                ))
                .toList();

        return new SlotDtos.SlotFullViewResponse(
                s.getId(),
                s.getCode(),
                s.getCapacity(),
                items
        );
    }

    public ItemDtos.ItemResponse toItemResponse(Item i) {
        return new ItemDtos.ItemResponse(i.getId(), i.getName(), i.getPrice(), i.getQuantity());
    }

    public ItemDtos.ItemDetailResponse toItemDetail(Item i) {
        Long slotId = i.getSlot() == null ? null : i.getSlot().getId();
        return new ItemDtos.ItemDetailResponse(i.getId(), i.getName(), i.getPrice(), i.getQuantity(), slotId);
    }
}
