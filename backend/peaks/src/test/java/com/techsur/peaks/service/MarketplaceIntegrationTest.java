package com.techsur.peaks.service;

import com.techsur.peaks.entity.Explorer;
import com.techsur.peaks.entity.MarketplaceItem;
import com.techsur.peaks.repository.ExplorerRepository;
import com.techsur.peaks.repository.MarketplaceItemRepository;
import com.techsur.peaks.repository.MarketplacePurchaseRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:marketplace;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;LOCK_TIMEOUT=10000", "spring.datasource.username=sa", "spring.datasource.password=", "spring.jpa.hibernate.ddl-auto=create-drop", "spring.flyway.enabled=false", "neon.auth.url=https://auth.example.test/neondb/auth"})
class MarketplaceIntegrationTest {
    @Autowired MarketplaceService marketplace;
    @Autowired ExplorerRepository explorers;
    @Autowired MarketplaceItemRepository items;
    @Autowired MarketplacePurchaseRepository purchases;

    private Explorer explorer(int tickets) {
        Explorer explorer = new Explorer(); explorer.setFirstName("Test"); explorer.setLastName("Explorer");
        explorer.setTicketsBalance(tickets); return explorers.saveAndFlush(explorer);
    }
    private MarketplaceItem item(int price) {
        MarketplaceItem item = new MarketplaceItem(); item.setName("Test item"); item.setDescription("Test description");
        item.setTicketPrice(price); return items.saveAndFlush(item);
    }

    @Test void purchaseRecordsOwnershipAndRetriesDoNotChargeAgain() {
        Explorer buyer = explorer(150), other = explorer(100);
        MarketplaceItem item = item(100);
        var first = marketplace.purchase(buyer.getId(), item.getId(), 100);
        var retry = marketplace.purchase(buyer.getId(), item.getId(), 100);
        assertEquals(first.purchase().id(), retry.purchase().id());
        assertEquals(50, retry.ticketsBalance());
        assertEquals(100, retry.purchase().ticketsPaid());
        assertEquals(1, marketplace.marketplace(buyer.getId()).purchases().size());
        assertTrue(marketplace.marketplace(other.getId()).purchases().isEmpty());
        assertEquals(1, purchases.findByExplorerIdOrderByPurchasedAtDesc(buyer.getId()).size());
    }

    @Test void rejectsInsufficientTicketsPriceChangesAndInactiveItems() {
        Explorer buyer = explorer(75);
        MarketplaceItem item = item(100);
        assertThrows(ResponseStatusException.class, () -> marketplace.purchase(buyer.getId(), item.getId(), 100));
        assertThrows(ResponseStatusException.class, () -> marketplace.purchase(buyer.getId(), item.getId(), 50));
        item.setActive(false); items.saveAndFlush(item);
        assertThrows(ResponseStatusException.class, () -> marketplace.purchase(buyer.getId(), item.getId(), 100));
        assertEquals(75, explorers.findById(buyer.getId()).orElseThrow().getTicketsBalance());
        assertTrue(purchases.findByExplorerIdOrderByPurchasedAtDesc(buyer.getId()).isEmpty());
    }

    @Test void concurrentPurchasesCannotOverdrawBalance() throws Exception {
        Explorer buyer = explorer(100);
        MarketplaceItem first = item(80), second = item(80);
        var gate = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(2)) {
            var tasks = java.util.List.of(first, second).stream().map(item -> pool.submit(() -> {
                gate.await();
                try { marketplace.purchase(buyer.getId(), item.getId(), 80); return true; }
                catch (ResponseStatusException ex) { return false; }
            })).toList();
            gate.countDown();
            assertNotEquals(tasks.get(0).get(15, TimeUnit.SECONDS), tasks.get(1).get(15, TimeUnit.SECONDS));
        }
        assertEquals(20, explorers.findById(buyer.getId()).orElseThrow().getTicketsBalance());
        assertEquals(1, purchases.findByExplorerIdOrderByPurchasedAtDesc(buyer.getId()).size());
    }

    @Test void simultaneousRetriesForSameItemChargeOnce() throws Exception {
        Explorer buyer = explorer(200);
        MarketplaceItem item = item(80);
        var gate = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(2)) {
            var first = pool.submit(() -> { gate.await(); return marketplace.purchase(buyer.getId(), item.getId(), 80); });
            var second = pool.submit(() -> { gate.await(); return marketplace.purchase(buyer.getId(), item.getId(), 80); });
            gate.countDown();
            assertEquals(first.get(15, TimeUnit.SECONDS).purchase().id(), second.get(15, TimeUnit.SECONDS).purchase().id());
        }
        assertEquals(120, explorers.findById(buyer.getId()).orElseThrow().getTicketsBalance());
        assertEquals(1, purchases.findByExplorerIdOrderByPurchasedAtDesc(buyer.getId()).size());
    }
}
