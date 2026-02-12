package com.jasveer.vandingMachine.service;

import com.jasveer.vandingMachine.dto.PurchaseDtos;
import com.jasveer.vandingMachine.entity.Item;
import com.jasveer.vandingMachine.entity.Slot;
import com.jasveer.vandingMachine.exception.ConflictException;
import com.jasveer.vandingMachine.exception.InsufficientCashException;
import com.jasveer.vandingMachine.exception.NotFoundException;
import com.jasveer.vandingMachine.exception.OutOfStockException;
import com.jasveer.vandingMachine.repo.ItemRepository;
import com.jasveer.vandingMachine.repo.SlotRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class PurchaseService {

    private final ItemRepository itemRepository;
    private final SlotRepository slotRepository;

    @Value("${vending.supported-denominations:1,2,5,10,20,50,100}")
    private List<Integer> supportedDenominations;

    public PurchaseService(ItemRepository itemRepository, SlotRepository slotRepository) {
        this.itemRepository = itemRepository;
        this.slotRepository = slotRepository;
    }

    @Transactional
    public PurchaseDtos.PurchaseResponse purchase(Long itemId, int cashInserted) {

        Item item = itemRepository.findByIdForUpdate(itemId)
                .orElseThrow(() -> new NotFoundException("Item not found"));


        if (item.getSlot() == null) {
            throw new ConflictException("Item is not assigned to any slot");
        }


        if (item.getQuantity() <= 0) {
            throw new OutOfStockException();
        }


        if (cashInserted < item.getPrice()) {
            throw new InsufficientCashException(item.getPrice(), cashInserted);
        }

        int change = cashInserted - item.getPrice();


        item.setQuantity(item.getQuantity() - 1);

        //  helper method instead of setter to decrement item count
        Slot slot = item.getSlot();
        slot.decrementItemCount(1);

        slotRepository.save(slot);
        itemRepository.save(item);

        return new PurchaseDtos.PurchaseResponse(
                item.getName(),
                item.getPrice(),
                cashInserted,
                change,
                item.getQuantity(),
                "Purchase successful"
        );
    }




    public PurchaseDtos.ChangeBreakdownResponse changeBreakdown(int change) {
        List<Integer> denoms = new ArrayList<>(supportedDenominations);
        denoms.sort(Comparator.reverseOrder());

        Map<String, Integer> result = new LinkedHashMap<>();
        int remaining = change;
        for (int d : denoms) {
            if (remaining <= 0) break;
            int count = remaining / d;
            if (count > 0) {
                result.put(String.valueOf(d), count);
                remaining -= count * d;
            }
        }
        return new PurchaseDtos.ChangeBreakdownResponse(change, result);
    }
}
