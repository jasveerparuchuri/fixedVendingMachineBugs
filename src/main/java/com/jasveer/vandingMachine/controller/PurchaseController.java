package com.jasveer.vandingMachine.controller;

import com.jasveer.vandingMachine.dto.PurchaseDtos;
import com.jasveer.vandingMachine.service.PurchaseService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.web.bind.annotation.*;

@RestController
public class PurchaseController {

    private final PurchaseService purchaseService;

    public PurchaseController(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }

    @PostMapping("/purchase")
    public PurchaseDtos.PurchaseResponse purchase(@Valid @RequestBody PurchaseDtos.PurchaseRequest req) {
        return purchaseService.purchase(req.item_id(), req.cash_inserted());
    }

    @GetMapping("/purchase/change-breakdown")
    public PurchaseDtos.ChangeBreakdownResponse changeBreakdown(
            @RequestParam @Min(0) int change
    ) {
        return purchaseService.changeBreakdown(change);
    }
}
