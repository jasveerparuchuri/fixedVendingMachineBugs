package com.jasveer.vandingMachine.controller;

import com.jasveer.vandingMachine.dto.CommonDtos;
import com.jasveer.vandingMachine.dto.ItemDtos;
import com.jasveer.vandingMachine.dto.SlotDtos;
import com.jasveer.vandingMachine.mapper.ApiMapper;
import com.jasveer.vandingMachine.service.ItemService;
import com.jasveer.vandingMachine.service.SlotService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class SlotController {

    private final SlotService slotService;
    private final ItemService itemService;
    private final ApiMapper mapper;

    public SlotController(SlotService slotService, ItemService itemService, ApiMapper mapper) {
        this.slotService = slotService;
        this.itemService = itemService;
        this.mapper = mapper;
    }

    @PostMapping("/slots")
    @ResponseStatus(HttpStatus.CREATED)
    public SlotDtos.SlotResponse createSlot(@Valid @RequestBody SlotDtos.SlotCreateRequest req) {
        return mapper.toSlotResponse(slotService.createSlot(req));
    }

    @GetMapping("/slots")
    public List<SlotDtos.SlotResponse> listSlots() {
        return slotService.listSlots().stream().map(mapper::toSlotResponse).toList();
    }


    @GetMapping("/slots/full-view")
    public List<SlotDtos.SlotFullViewResponse> fullView() {
        return slotService.listSlotsFullView()
                .stream()
                .map(mapper::toSlotFullView)
                .toList();
    }


    @DeleteMapping("/slots/{slotId}")
    public CommonDtos.MessageResponse deleteSlot(@PathVariable Long slotId) {
        slotService.deleteSlot(slotId);
        return new CommonDtos.MessageResponse("Slot removed successfully");
    }

    @PostMapping("/slots/{slotId}/items")
    @ResponseStatus(HttpStatus.CREATED)
    public ItemDtos.ItemResponse addItem(
            @PathVariable Long slotId,
            @Valid @RequestBody ItemDtos.ItemCreateRequest req
    ) {
        return mapper.toItemResponse(itemService.addItem(slotId, req));
    }

    @PostMapping("/slots/{slotId}/items/bulk")
    public CommonDtos.BulkAddResponse bulkAdd(
            @PathVariable Long slotId,
            @Valid @RequestBody ItemDtos.ItemBulkAddRequest req
    ) {
        int added = itemService.bulkAdd(slotId, req);
        return new CommonDtos.BulkAddResponse("Items added successfully", added);
    }

    @GetMapping("/slots/{slotId}/items")
    public List<ItemDtos.ItemResponse> listSlotItems(@PathVariable Long slotId) {
        return itemService.listBySlot(slotId).stream().map(mapper::toItemResponse).toList();
    }
}
