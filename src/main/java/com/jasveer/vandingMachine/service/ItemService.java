package com.jasveer.vandingMachine.service;

import com.jasveer.vandingMachine.dto.ItemDtos;
import com.jasveer.vandingMachine.entity.Item;
import com.jasveer.vandingMachine.entity.Slot;
import com.jasveer.vandingMachine.exception.BadRequestException;
import com.jasveer.vandingMachine.exception.NotFoundException;
import com.jasveer.vandingMachine.repo.ItemRepository;
import com.jasveer.vandingMachine.repo.SlotRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ItemService {

    private final ItemRepository itemRepository;
    private final SlotRepository slotRepository;

    @Value("${vending.max-items-per-slot:#{null}}")
    private Integer maxItemsPerSlot;

    public ItemService(ItemRepository itemRepository, SlotRepository slotRepository) {
        this.itemRepository = itemRepository;
        this.slotRepository = slotRepository;
    }

    @Transactional
    public Item addItem(Long slotId, ItemDtos.ItemCreateRequest req) {
        Slot slot = slotRepository.findById(slotId).orElseThrow(() -> new NotFoundException("Slot not found"));
        int projected = slot.getCurrentItemCount() + req.quantity();

        if (projected > slot.getCapacity()) throw new BadRequestException("Total items would exceed slot capacity");
        if (maxItemsPerSlot != null && projected > maxItemsPerSlot) {
            throw new BadRequestException("Total items would exceed slot capacity");
        }

        Item item = new Item();
        item.setName(req.name());
        item.setPrice(req.price());
        item.setQuantity(req.quantity());
        item.setSlot(slot);

        slot.setCurrentItemCount(projected);
        slotRepository.save(slot);
        return itemRepository.save(item);
    }

    @Transactional
    public int bulkAdd(Long slotId, ItemDtos.ItemBulkAddRequest req) {
        Slot slot = slotRepository.findById(slotId).orElseThrow(() -> new NotFoundException("Slot not found"));
        int totalNewQty = req.items().stream().mapToInt(ItemDtos.ItemBulkEntry::quantity).sum();
        int projected = slot.getCurrentItemCount() + totalNewQty;

        if (projected > slot.getCapacity()) throw new BadRequestException("Total items would exceed slot capacity");
        if (maxItemsPerSlot != null && projected > maxItemsPerSlot) {
            throw new BadRequestException("Total items would exceed slot capacity");
        }

        for (ItemDtos.ItemBulkEntry e : req.items()) {
            Item i = new Item();
            i.setName(e.name());
            i.setPrice(e.price());
            i.setQuantity(e.quantity());
            i.setSlot(slot);
            itemRepository.save(i);
        }

        slot.setCurrentItemCount(projected);
        slotRepository.save(slot);
        return req.items().size();
    }

    public List<Item> listBySlot(Long slotId) {
        if (!slotRepository.existsById(slotId)) throw new NotFoundException("Slot not found");
        return itemRepository.findBySlotId(slotId);
    }

    public Item getItem(Long itemId) {
        return itemRepository.findById(itemId).orElseThrow(() -> new NotFoundException("Item not found"));
    }

    @Transactional
    public void updatePrice(Long itemId, int price) {
        Item item = getItem(itemId);
        item.setPrice(price);
        itemRepository.save(item);
    }

    @Transactional
    public void removeItemQuantity(Long slotId, Long itemId, Integer quantity) {

        Slot slot = slotRepository.findById(slotId)
                .orElseThrow(() -> new NotFoundException("Slot not found"));

        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new NotFoundException("Item not found"));

        if (item.getSlot() == null || !item.getSlot().getId().equals(slotId)) {
            throw new NotFoundException("Item not found in this slot");
        }

        // Validated the  quantity input
        if (quantity != null && quantity <= 0) {
            throw new BadRequestException("Quantity must be greater than zero");
        }

        if (quantity == null) {
            // if the quantity is empty Remove entire item
            slot.decrementItemCount(item.getQuantity());
            itemRepository.delete(item);

        } else {
            int toRemove = Math.min(quantity, item.getQuantity());

            item.setQuantity(item.getQuantity() - toRemove);
            slot.decrementItemCount(toRemove);

            if (item.getQuantity() <= 0)
                itemRepository.delete(item);
            else
                itemRepository.save(item);
        }

        slotRepository.save(slot);
    }


    @Transactional
    public void bulkRemove(Long slotId, List<Long> itemIds) {
        Slot slot = slotRepository.findById(slotId)
                .orElseThrow(() -> new NotFoundException("Slot not found"));

        List<Item> itemsToDelete;

        if (itemIds == null) {
            // Remove all items
            itemsToDelete = itemRepository.findBySlotId(slotId);
        } else if (itemIds.isEmpty()) {
            throw new BadRequestException("item_ids cannot be empty");
        } else {
            itemsToDelete = itemRepository.findAllById(itemIds).stream()
                    .filter(i -> i.getSlot() != null && i.getSlot().getId().equals(slotId))
                    .toList();
        }

        int totalQty = itemsToDelete.stream().mapToInt(Item::getQuantity).sum();

        itemRepository.deleteAll(itemsToDelete);

        slot.decrementItemCount(totalQty);
        slotRepository.save(slot);
    }

}
