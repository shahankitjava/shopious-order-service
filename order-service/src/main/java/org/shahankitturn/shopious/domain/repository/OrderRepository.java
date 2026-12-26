package org.shahankitturn.shopious.domain.repository;

import java.util.Optional;
import java.util.List;
import org.shahankitturn.shopious.domain.aggregate.Order;
import org.shahankitturn.shopious.domain.valueobject.OrderId;
import org.shahankitturn.shopious.domain.valueobject.CustomerId;

/**
 * Repository interface for Order aggregate (following DDD and Dependency Inversion Principle).
 *
 * The repository abstracts data persistence logic, allowing the domain layer
 * to remain independent of infrastructure concerns.
 *
 * Implementation details are in the infrastructure layer.
 */
public interface OrderRepository {

    /**
     * Saves an order (insert or update).
     *
     * @param order the order to save
     */
    void save(Order order);

    /**
     * Retrieves an order by its ID.
     *
     * @param orderId the order ID
     * @return an Optional containing the order if found
     */
    Optional<Order> findById(OrderId orderId);

    /**
     * Retrieves all orders for a specific customer.
     *
     * @param customerId the customer ID
     * @return a list of orders for the customer
     */
    List<Order> findByCustomerId(CustomerId customerId);

    /**
     * Checks if an order exists.
     *
     * @param orderId the order ID
     * @return true if the order exists, false otherwise
     */
    boolean existsById(OrderId orderId);
}

