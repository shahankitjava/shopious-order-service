package org.shahankitturn.shopious.inventory;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.shahankitturn.shopious.domain.event.*;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.time.Instant;
import java.util.UUID;
import java.util.function.Consumer;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class InventoryProcessor {

    private final StreamBridge streamBridge;

    @Bean
    public Consumer<InventoryShouldBeReserved> reserveInventory() {
        return event -> {
            log.info("Received inventory reservation request for order: {}", event.orderId());

            // Mock logic: fail if orderId starts with "FAIL"
            if (event.orderId().startsWith("FAIL_INV")) {
                log.warn("Inventory reservation failed for order: {}", event.orderId());
                streamBridge.send("inventoryReserved-out-0", new InventoryRejected(
                    event.orderId(),
                    "Items out of stock",
                    Instant.now()
                ));
            } else {
                log.info("Inventory reserved successfully for order: {}", event.orderId());
                streamBridge.send("inventoryReserved-out-0", new InventoryReserved(
                    event.orderId(),
                    UUID.randomUUID().toString(),
                    Instant.now()
                ));
            }
        };
    }
}
