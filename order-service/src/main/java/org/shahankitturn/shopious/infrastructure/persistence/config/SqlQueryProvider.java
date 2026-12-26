package org.shahankitturn.shopious.infrastructure.persistence.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * SQL Query Provider.
 *
 * Provides access to SQL queries that are loaded from configuration.
 * Supports runtime updates of queries via property refresh.
 *
 * Usage in repositories:
 * @Autowired
 * private SqlQueryProvider sqlQueryProvider;
 *
 * String sql = sqlQueryProvider.getOrderInsertQuery();
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class SqlQueryProvider {

    private final SqlQueryConfig sqlQueryConfig;

    // ============= ORDER QUERIES =============

    /**
     * Gets the insert/upsert order query.
     */
    public String getOrderInsertQuery() {
        String query = sqlQueryConfig.getQueries().getOrder().getInsert();
        logQueryAccess("order.insert");
        return query;
    }

    /**
     * Gets the select order by ID query.
     */
    public String getOrderSelectByIdQuery() {
        String query = sqlQueryConfig.getQueries().getOrder().getSelectById();
        logQueryAccess("order.selectById");
        return query;
    }

    /**
     * Gets the select orders by customer ID query.
     */
    public String getOrderSelectByCustomerIdQuery() {
        String query = sqlQueryConfig.getQueries().getOrder().getSelectByCustomerId();
        logQueryAccess("order.selectByCustomerId");
        return query;
    }

    /**
     * Gets the check if order exists query.
     */
    public String getOrderExistsByIdQuery() {
        String query = sqlQueryConfig.getQueries().getOrder().getExistsById();
        logQueryAccess("order.existsById");
        return query;
    }

    /**
     * Gets the delete order query.
     */
    public String getOrderDeleteByIdQuery() {
        String query = sqlQueryConfig.getQueries().getOrder().getDeleteById();
        logQueryAccess("order.deleteById");
        return query;
    }

    /**
     * Gets the select all orders query.
     */
    public String getOrderSelectAllQuery() {
        String query = sqlQueryConfig.getQueries().getOrder().getSelectAll();
        logQueryAccess("order.selectAll");
        return query;
    }

    /**
     * Gets the count all orders query.
     */
    public String getOrderCountAllQuery() {
        String query = sqlQueryConfig.getQueries().getOrder().getCountAll();
        logQueryAccess("order.countAll");
        return query;
    }

    /**
     * Gets the select orders by status query.
     */
    public String getOrderSelectByStatusQuery() {
        String query = sqlQueryConfig.getQueries().getOrder().getSelectByStatus();
        logQueryAccess("order.selectByStatus");
        return query;
    }

    // ============= ORDER ITEM QUERIES =============

    /**
     * Gets the insert order item query.
     */
    public String getOrderItemInsertQuery() {
        String query = sqlQueryConfig.getQueries().getOrderItem().getInsert();
        logQueryAccess("orderItem.insert");
        return query;
    }

    /**
     * Gets the select order items by order ID query.
     */
    public String getOrderItemSelectByOrderIdQuery() {
        String query = sqlQueryConfig.getQueries().getOrderItem().getSelectByOrderId();
        logQueryAccess("orderItem.selectByOrderId");
        return query;
    }

    /**
     * Gets the delete order items by order ID query.
     */
    public String getOrderItemDeleteByOrderIdQuery() {
        String query = sqlQueryConfig.getQueries().getOrderItem().getDeleteByOrderId();
        logQueryAccess("orderItem.deleteByOrderId");
        return query;
    }

    /**
     * Gets the count order items by order ID query.
     */
    public String getOrderItemCountByOrderIdQuery() {
        String query = sqlQueryConfig.getQueries().getOrderItem().getCountByOrderId();
        logQueryAccess("orderItem.countByOrderId");
        return query;
    }

    /**
     * Validates all configured queries.
     * Should be called during application startup.
     */
    public void validateQueries() {
        sqlQueryConfig.validate();
        log.info("SQL queries validated successfully");
    }

    /**
     * Logs query access for audit and monitoring purposes.
     */
    private void logQueryAccess(String queryKey) {
        if (log.isTraceEnabled()) {
            log.trace("Accessing SQL query: {}", queryKey);
        }
    }
}

