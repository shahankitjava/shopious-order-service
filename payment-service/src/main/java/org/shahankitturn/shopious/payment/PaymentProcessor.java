package org.shahankitturn.shopious.payment;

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
public class PaymentProcessor {

    private final StreamBridge streamBridge;

    @Bean
    public Consumer<PaymentShouldBeAuthorized> authorizePayment() {
        return event -> {
            log.info("Received payment authorization request for order: {}", event.orderId());

            // Mock logic: fail if orderId starts with "FAIL_PAY"
            if (event.orderId().startsWith("FAIL_PAY")) {
                log.warn("Payment authorization failed for order: {}", event.orderId());
                streamBridge.send("paymentAuthorized-out-0", new PaymentFailed(
                    event.orderId(),
                    "Insufficient funds",
                    Instant.now()
                ));
            } else {
                log.info("Payment authorized successfully for order: {}", event.orderId());
                streamBridge.send("paymentAuthorized-out-0", new PaymentAuthorized(
                    event.orderId(),
                    UUID.randomUUID().toString(),
                    Instant.now()
                ));
            }
        };
    }
}
