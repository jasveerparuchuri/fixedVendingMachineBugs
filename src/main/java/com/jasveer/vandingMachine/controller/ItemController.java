package com.jasveer.vandingMachine.controller;

import com.jasveer.vandingMachine.dto.CommonDtos;
import com.jasveer.vandingMachine.dto.ItemDtos;
import com.jasveer.vandingMachine.mapper.ApiMapper;
import com.jasveer.vandingMachine.service.ItemService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController

public class ItemController {

    private final ItemService itemService;
    private final ApiMapper mapper;

    public ItemController(ItemService itemService, ApiMapper mapper) {
        this.itemService = itemService;
        this.mapper = mapper;
    }

    @GetMapping("/items/{itemId}")
    public ItemDtos.ItemDetailResponse getItem(@PathVariable Long itemId) {
        return mapper.toItemDetail(itemService.getItem(itemId));
    }

    @PatchMapping("/items/{itemId}/price")
    public CommonDtos.MessageResponse updatePrice(
            @PathVariable Long itemId,
            @Valid @RequestBody ItemDtos.ItemPriceUpdateRequest req
    ) {
        itemService.updatePrice(itemId, req.price());
        return new CommonDtos.MessageResponse("Price updated successfully");
    }

    @DeleteMapping("/slots/{slotId}/items/{itemId}")
    public CommonDtos.MessageResponse removeItem(
            @PathVariable Long slotId,
            @PathVariable Long itemId,
            @RequestParam(required = false) Integer quantity
    ) {
        itemService.removeItemQuantity(slotId, itemId, quantity);
        return new CommonDtos.MessageResponse("Item(s) removed successfully");
    }

//    HTTP DELETE + Body Issue
//
//    According to the HTTP spec, DELETE can have a body, but many HTTP clients (Postman, curl, browsers, proxies) ignore or block bodies on DELETE requests.
//
//    Spring allows it (@RequestBody(required=false)), but the body often doesn’t reach the controller.
    @PostMapping("/slots/{slotId}/bulk-remove")
    public CommonDtos.MessageResponse bulkRemove(
            @PathVariable Long slotId,
            @Valid @RequestBody ItemDtos.BulkRemoveBody body
    ) {
        itemService.bulkRemove(slotId, body.item_ids());
        return new CommonDtos.MessageResponse("Items removed successfully");
    }
}
