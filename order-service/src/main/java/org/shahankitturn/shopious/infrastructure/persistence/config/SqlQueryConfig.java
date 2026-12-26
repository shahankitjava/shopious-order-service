package org.shahankitturn.shopious.infrastructure.persistence.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * SQL Query Configuration Properties.
 *
 * Externalizes all SQL queries to configuration, allowing runtime updates
 * without recompiling code.
 *
 * All SQL queries can be updated in application.yaml under shopious.order.sql.queries
 *
 * Example:
 * shopious:
 *   order:
 *     sql:
 *       queries:
 *         order:
 *           insert: "INSERT INTO orders ..."
 *           select-by-id: "SELECT * FROM orders WHERE order_id = ?"
 */
@Component
@ConfigurationProperties(prefix = "shopious.order.sql")
@Data
public class SqlQueryConfig {

    private Queries queries = new Queries();

    @Data
    public static class Queries {
        private OrderQueries order = new OrderQueries();
        private OrderItemQueries orderItem = new OrderItemQueries();
    }

    @Data
    public static class OrderQueries {
        // Insert or upsert order
        private String insert = """
            INSERT INTO orders (order_id, customer_id, total_amount, status, created_at, updated_at, payment_reference, reservation_reference)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT (order_id) DO UPDATE SET
              status = EXCLUDED.status,
              updated_at = EXCLUDED.updated_at,
              payment_reference = EXCLUDED.payment_reference,
              reservation_reference = EXCLUDED.reservation_reference
            """;

        // Select by ID
        private String selectById = "SELECT * FROM orders WHERE order_id = ?";

        // Select by customer ID with ordering
        private String selectByCustomerId = "SELECT * FROM orders WHERE customer_id = ? ORDER BY created_at DESC";

        // Check if exists
        private String existsById = "SELECT COUNT(*) FROM orders WHERE order_id = ?";

        // Delete by ID (for cleanup/testing)
        private String deleteById = "DELETE FROM orders WHERE order_id = ?";

        // Select all (for reporting)
        private String selectAll = "SELECT * FROM orders ORDER BY created_at DESC";

        // Count total orders
        private String countAll = "SELECT COUNT(*) FROM orders";

        // Select by status
        private String selectByStatus = "SELECT * FROM orders WHERE status = ? ORDER BY created_at DESC";
    }

    @Data
    public static class OrderItemQueries {
        // Insert order item
        private String insert = """
            INSERT INTO order_items (order_id, product_id, product_name, quantity, unit_price, total_price)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        // Select by order ID
        private String selectByOrderId = "SELECT * FROM order_items WHERE order_id = ? ORDER BY id";

        // Delete by order ID
        private String deleteByOrderId = "DELETE FROM order_items WHERE order_id = ?";

        // Count items in order
        private String countByOrderId = "SELECT COUNT(*) FROM order_items WHERE order_id = ?";
    }

    /**
     * Validates that all required queries are configured.
     */
    public void validate() {
        if (queries.order.insert == null || queries.order.insert.isBlank()) {
            throw new IllegalStateException("SQL query 'order.insert' is required");
        }
        if (queries.order.selectById == null || queries.order.selectById.isBlank()) {
            throw new IllegalStateException("SQL query 'order.selectById' is required");
        }
        if (queries.orderItem.selectByOrderId == null || queries.orderItem.selectByOrderId.isBlank()) {
            throw new IllegalStateException("SQL query 'orderItem.selectByOrderId' is required");
        }
    }
}

