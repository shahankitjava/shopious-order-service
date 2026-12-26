package org.shahankitturn.shopious.infrastructure.persistence;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.shahankitturn.shopious.domain.aggregate.Order;
import org.shahankitturn.shopious.domain.entity.OrderItem;
import org.shahankitturn.shopious.domain.repository.OrderRepository;
import org.shahankitturn.shopious.domain.valueobject.CustomerId;
import org.shahankitturn.shopious.domain.valueobject.OrderId;
import org.shahankitturn.shopious.domain.valueobject.OrderStatus;
import org.shahankitturn.shopious.infrastructure.persistence.config.SqlQueryProvider;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

/**
 * JDBC-based implementation of OrderRepository.
 *
 * Uses Spring Data JDBC for database operations.
 * Maps between domain models and database entities.
 *
 * SQL queries are externalized via SqlQueryProvider and can be updated
 * at runtime by modifying application.yaml configuration.
 */
@Repository
@RequiredArgsConstructor
@Slf4j
public class JdbcOrderRepository implements OrderRepository {

    private final JdbcTemplate jdbcTemplate;
    private final SqlQueryProvider sqlQueryProvider;

    private RowMapper<Order> createOrderRowMapper() {
        return (rs, rowNum) -> {
            String orderId = rs.getString("order_id");
            String customerId = rs.getString("customer_id");
            BigDecimal totalAmount = rs.getBigDecimal("total_amount");
            String status = rs.getString("status");

            // Fetch order items
            List<OrderItem> items = fetchOrderItems(orderId);

            return new Order(
                new OrderId(orderId),
                new CustomerId(customerId),
                items,
                totalAmount,
                rs.getTimestamp("created_at").toInstant(),
                rs.getTimestamp("updated_at").toInstant(),
                OrderStatus.valueOf(status),
                rs.getString("payment_reference"),
                rs.getString("reservation_reference")
            );
        };
    }

    @Override
    public void save(Order order) {
        String insertOrderSql = sqlQueryProvider.getOrderInsertQuery();

        jdbcTemplate.update(
            insertOrderSql,
            order.orderId().value(),
            order.customerId().value(),
            order.totalAmount(),
            order.status().toString(),
            order.createdAt(),
            order.updatedAt(),
            order.paymentReference(),
            order.reservationReference()
        );

        log.debug("Order saved: {}", order.orderId().value());

        // Delete existing items and insert new ones
        String deleteItemsSql = sqlQueryProvider.getOrderItemDeleteByOrderIdQuery();
        jdbcTemplate.update(deleteItemsSql, order.orderId().value());

        String insertItemSql = sqlQueryProvider.getOrderItemInsertQuery();
        for (OrderItem item : order.getOrderItems()) {
            jdbcTemplate.update(
                insertItemSql,
                order.orderId().value(),
                item.productId(),
                item.productName(),
                item.quantity(),
                item.unitPrice(),
                item.totalPrice()
            );
        }
        
        log.debug("Order items saved for order: {}", order.orderId().value());
    }

    @Override
    public Optional<Order> findById(OrderId orderId) {
        String sql = sqlQueryProvider.getOrderSelectByIdQuery();

        try {
            RowMapper<Order> rowMapper = createOrderRowMapper();
            Order order = jdbcTemplate.queryForObject(sql, rowMapper, orderId.value());
            log.debug("Order found: {}", orderId.value());
            return Optional.of(order);
        } catch (EmptyResultDataAccessException e) {
            log.debug("Order not found: {}", orderId.value());
            return Optional.empty();
        }
    }

    @Override
    public List<Order> findByCustomerId(CustomerId customerId) {
        String sql = sqlQueryProvider.getOrderSelectByCustomerIdQuery();
        RowMapper<Order> rowMapper = createOrderRowMapper();
        List<Order> orders = jdbcTemplate.query(sql, rowMapper, customerId.value());
        log.debug("Found {} orders for customer: {}", orders.size(), customerId.value());
        return orders;
    }

    @Override
    public boolean existsById(OrderId orderId) {
        String sql = sqlQueryProvider.getOrderExistsByIdQuery();
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, orderId.value());
        boolean exists = count != null && count > 0;
        log.debug("Order exists check for {}: {}", orderId.value(), exists);
        return exists;
    }

    /**
     * Helper method to fetch order items for a given order ID.
     */
    private List<OrderItem> fetchOrderItems(String orderId) {
        String sql = sqlQueryProvider.getOrderItemSelectByOrderIdQuery();

        return jdbcTemplate.query(sql, (rs, rowNum) -> new OrderItem(
            rs.getString("product_id"),
            rs.getString("product_name"),
            rs.getInt("quantity"),
            rs.getBigDecimal("unit_price"),
            rs.getBigDecimal("total_price")
        ), orderId);
    }
}

