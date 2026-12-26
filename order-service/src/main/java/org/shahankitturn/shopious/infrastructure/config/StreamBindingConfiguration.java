package org.shahankitturn.shopious.infrastructure.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.shahankitturn.shopious.application.service.SagaOrchestratorService;
import org.shahankitturn.shopious.domain.event.InventoryRejected;
import org.shahankitturn.shopious.domain.event.InventoryReserved;
import org.shahankitturn.shopious.domain.event.PaymentAuthorized;
import org.shahankitturn.shopious.domain.event.PaymentFailed;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;

import java.util.function.Consumer;

/**
 * Spring Cloud Stream configuration for message bindings and consumers.
 * <p>
 * Configures functional consumers for handling domain events from RabbitMQ.
 * Uses Spring Cloud Stream functional programming model for binding consumers to topics.
 * <p>
 * Spring Cloud Stream bindings are configured in application.yaml:
 * - paymentAuthorized-in-0: receives PaymentAuthorized events
 * - paymentFailed-in-0: receives PaymentFailed events
 * - inventoryReserved-in-0: receives InventoryReserved events
 * - inventoryRejected-in-0: receives InventoryRejected events
 */
@Configuration
@RequiredArgsConstructor
@Slf4j
public class StreamBindingConfiguration {

    private final SagaOrchestratorService sagaOrchestrator;

    /**
     * Consumer for PaymentAuthorized events.
     */
    @Bean
    public Consumer<Message<PaymentAuthorized>> paymentAuthorizedConsumer() {
        return message -> {
            try {
                PaymentAuthorized event = message.getPayload();
                log.info("Received PaymentAuthorized event for order: {}", event.getOrderId());
                sagaOrchestrator.handlePaymentAuthorized(event);
            } catch (Exception e) {
                log.error("Error processing PaymentAuthorized event", e);
                // In production, send to DLQ
                throw e;
            }
        };
    }

    /**
     * Consumer for PaymentFailed events.
     */
    @Bean
    public Consumer<Message<PaymentFailed>> paymentFailedConsumer() {
        return message -> {
            try {
                PaymentFailed event = message.getPayload();
                log.warn("Received PaymentFailed event for order: {}", event.getOrderId());
                sagaOrchestrator.handlePaymentFailed(event);
            } catch (Exception e) {
                log.error("Error processing PaymentFailed event", e);
                throw e;
            }
        };
    }

    /**
     * Consumer for InventoryReserved events.
     */
    @Bean
    public Consumer<Message<InventoryReserved>> inventoryReservedConsumer() {
        return message -> {
            try {
                InventoryReserved event = message.getPayload();
                log.info("Received InventoryReserved event for order: {}", event.getOrderId());
                sagaOrchestrator.handleInventoryReserved(event);
            } catch (Exception e) {
                log.error("Error processing InventoryReserved event", e);
                throw e;
            }
        };
    }

    /**
     * Consumer for InventoryRejected events.
     */
    @Bean
    public Consumer<Message<InventoryRejected>> inventoryRejectedConsumer() {
        return message -> {
            try {
                InventoryRejected event = message.getPayload();
                log.warn("Received InventoryRejected event for order: {}", event.getOrderId());
                sagaOrchestrator.handleInventoryRejected(event);
            } catch (Exception e) {
                log.error("Error processing InventoryRejected event", e);
                throw e;
            }
        };
    }
}

