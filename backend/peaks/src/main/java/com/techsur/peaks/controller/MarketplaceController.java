package com.techsur.peaks.controller;

import com.techsur.peaks.security.CurrentExplorer;
import com.techsur.peaks.service.MarketplaceService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/marketplace")
@RequiredArgsConstructor
public class MarketplaceController {
    private final MarketplaceService marketplace;
    private final CurrentExplorer current;
    public record PurchaseRequest(@NotNull @Min(0) Integer expectedPrice) {}

    @GetMapping
    public MarketplaceService.Marketplace marketplace() {
        return marketplace.marketplace(current.get().getId());
    }

    @PostMapping("/items/{itemId}/purchase")
    public MarketplaceService.PurchaseResult purchase(@PathVariable long itemId, @Valid @RequestBody PurchaseRequest request) {
        return marketplace.purchase(current.get().getId(), itemId, request.expectedPrice());
    }
}
