package com.techsur.peaks.service;

import com.techsur.peaks.entity.Explorer;
import com.techsur.peaks.entity.MarketplaceItem;
import com.techsur.peaks.entity.MarketplacePurchase;
import com.techsur.peaks.repository.ExplorerRepository;
import com.techsur.peaks.repository.MarketplaceItemRepository;
import com.techsur.peaks.repository.MarketplacePurchaseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MarketplaceService {
    private final MarketplaceItemRepository items;
    private final MarketplacePurchaseRepository purchases;
    private final ExplorerRepository explorers;

    public record Item(long id, String name, String description, int ticketPrice, String imageUrl, boolean owned) {}
    public record Purchase(long id, long itemId, String itemName, String description, String imageUrl, int ticketsPaid, OffsetDateTime purchasedAt) {}
    public record Marketplace(int ticketsBalance, List<Item> items, List<Purchase> purchases) {}
    public record PurchaseResult(Purchase purchase, int ticketsBalance) {}

    @Transactional(readOnly = true)
    public Marketplace marketplace(long explorerId) {
        Explorer explorer = explorers.findById(explorerId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Explorer not found"));
        List<MarketplacePurchase> owned = purchases.findByExplorerIdOrderByPurchasedAtDesc(explorerId);
        Set<Long> ownedIds = owned.stream().map(purchase -> purchase.getItem().getId()).collect(Collectors.toSet());
        List<Item> catalog = items.findByActiveTrueOrderByIdAsc().stream()
            .map(item -> new Item(item.getId(), item.getName(), item.getDescription(), item.getTicketPrice(), item.getImageUrl(), ownedIds.contains(item.getId())))
            .toList();
        return new Marketplace(explorer.getTicketsBalance(), catalog, owned.stream().map(this::toPurchase).toList());
    }

    @Transactional
    public PurchaseResult purchase(long explorerId, long itemId, int expectedPrice) {
        // Lock the balance before checking ownership so concurrent retries cannot charge twice.
        Explorer explorer = explorers.findByIdForUpdate(explorerId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Explorer not found"));
        var existing = purchases.findByExplorerIdAndItemId(explorerId, itemId);
        if (existing.isPresent()) return new PurchaseResult(toPurchase(existing.get()), explorer.getTicketsBalance());
        MarketplaceItem item = items.findByIdForUpdate(itemId)
            .filter(MarketplaceItem::isActive)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item is no longer available"));
        if (item.getTicketPrice() != expectedPrice) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The item price has changed. Please review it again.");
        }
        if (explorer.getTicketsBalance() < item.getTicketPrice()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Not enough tickets to purchase this item.");
        }
        explorer.setTicketsBalance(explorer.getTicketsBalance() - item.getTicketPrice());
        MarketplacePurchase purchase = new MarketplacePurchase();
        purchase.setExplorer(explorer);
        purchase.setItem(item);
        purchase.setTicketsPaid(item.getTicketPrice());
        purchase.setPurchasedAt(OffsetDateTime.now());
        purchases.saveAndFlush(purchase);
        return new PurchaseResult(toPurchase(purchase), explorer.getTicketsBalance());
    }

    private Purchase toPurchase(MarketplacePurchase purchase) {
        MarketplaceItem item = purchase.getItem();
        return new Purchase(purchase.getId(), item.getId(), item.getName(), item.getDescription(), item.getImageUrl(), purchase.getTicketsPaid(), purchase.getPurchasedAt());
    }
}
