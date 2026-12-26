package org.shahankitturn.shopious.application.port;

import org.shahankitturn.shopious.domain.event.OrderEvent;

/**
 * Port for publishing domain events.
 *
 * Following Hexagonal Architecture (Ports and Adapters pattern),
 * this defines how the application publishes events to external systems.
 *
 * Implementation in infrastructure layer using RabbitMQ/Spring Cloud Stream.
 */
public interface OrderEventPublisher {

    /**
     * Publishes a domain event to the message broker.
     *
     * @param event the event to publish
     */
    void publish(OrderEvent event);
}

