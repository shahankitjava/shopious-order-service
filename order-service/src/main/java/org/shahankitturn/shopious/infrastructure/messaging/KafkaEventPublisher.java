package org.shahankitturn.shopious.infrastructure.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.shahankitturn.shopious.application.port.OrderEventPublisher;
import org.shahankitturn.shopious.domain.event.*;
import org.shahankitturn.shopious.shared.constant.OrderServiceConstants;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

/**
 * Kafka implementation of OrderEventPublisher.
 * <p>
 * Uses Spring Cloud Stream's StreamBridge to dynamically publish messages to topics.
 * Publishes domain events to Kafka for consumption by other services and SAGA orchestration.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaEventPublisher implements OrderEventPublisher {

    private final StreamBridge streamBridge;

    @Override
    public void publish(OrderEvent event) {
        String topicName = mapEventToTopic(event);

        try {
            // Send message with event type header
            streamBridge.send(
                    topicName,
                    MessageBuilder.withPayload(event)
                            .setHeader(OrderServiceConstants.HEADER_EVENT_TYPE, event.getEventType())
                            .setHeader(OrderServiceConstants.HEADER_TIMESTAMP, event.getTimestamp().toString())
                            .build()
            );

            log.info("Published event {} to topic {}",
                    event.getClass().getSimpleName(), topicName);
        } catch (Exception e) {
            log.error("Failed to publish event to Kafka: {}", event.getClass().getSimpleName(), e);
            throw new RuntimeException("Failed to publish event", e);
        }
    }

    /**
     * Maps event type to Kafka topic name.
     */
    private String mapEventToTopic(OrderEvent event) {
        return switch (event) {
            case OrderCreated _ -> OrderServiceConstants.TOPIC_ORDER_CREATED;
            case PaymentShouldBeAuthorized _ -> OrderServiceConstants.TOPIC_PAYMENT_AUTHORIZATION_REQUESTED;
            case PaymentAuthorized _ -> OrderServiceConstants.TOPIC_PAYMENT_AUTHORIZED;
            case PaymentFailed _ -> OrderServiceConstants.TOPIC_PAYMENT_FAILED;
            case InventoryShouldBeReserved _ -> OrderServiceConstants.TOPIC_INVENTORY_RESERVE_REQUESTED;
            case InventoryReserved _ -> OrderServiceConstants.TOPIC_INVENTORY_RESERVED;
            case InventoryRejected _ -> OrderServiceConstants.TOPIC_INVENTORY_REJECTED;
            case OrderConfirmed _ -> OrderServiceConstants.TOPIC_ORDER_CONFIRMED;
            case OrderFailed _ -> OrderServiceConstants.TOPIC_ORDER_FAILED;
            case OrderCancelled _ -> OrderServiceConstants.TOPIC_ORDER_CANCELLED;
        };
    }
}

