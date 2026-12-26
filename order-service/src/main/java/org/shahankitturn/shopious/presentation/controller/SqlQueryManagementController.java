package org.shahankitturn.shopious.presentation.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.shahankitturn.shopious.infrastructure.persistence.config.SqlQueryConfig;
import org.shahankitturn.shopious.infrastructure.persistence.config.SqlQueryProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * SQL Query Management Controller.
 *
 * Provides REST endpoints for managing SQL queries at runtime.
 *
 * ⚠️  WARNING: This endpoint should be secured in production!
 * Only enable when needed and protect with authentication/authorization.
 *
 * Enable with: shopious.order.enable-sql-management=true
 *
 * Endpoints:
 * - GET /api/v1/admin/sql/queries - View current SQL queries
 * - POST /api/v1/admin/sql/queries - Update SQL queries
 * - GET /api/v1/admin/sql/validate - Validate all queries
 */
@RestController
@RequestMapping("/api/v1/admin/sql")
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(
    name = "shopious.order.enable-sql-management",
    havingValue = "true"
)
public class SqlQueryManagementController {

    private final SqlQueryConfig sqlQueryConfig;
    private final SqlQueryProvider sqlQueryProvider;

    /**
     * Retrieves current SQL query configuration.
     */
    @GetMapping("/queries")
    public ResponseEntity<SqlQueryConfig> getQueries() {
        log.warn("SQL queries accessed via admin endpoint");
        return ResponseEntity.ok(sqlQueryConfig);
    }

    /**
     * Updates SQL query configuration.
     *
     * NOTE: This updates the in-memory configuration only.
     * Changes will be lost on restart. For persistent changes,
     * update application.yaml and restart the application.
     */
    @PostMapping("/queries")
    public ResponseEntity<Object> updateQueries(@RequestBody SqlQueryConfig newConfig) {
        try {
            log.warn("SQL queries being updated via admin endpoint");

            // Update order queries
            if (newConfig.getQueries().getOrder().getInsert() != null) {
                sqlQueryConfig.getQueries().getOrder().setInsert(
                    newConfig.getQueries().getOrder().getInsert()
                );
            }
            if (newConfig.getQueries().getOrder().getSelectById() != null) {
                sqlQueryConfig.getQueries().getOrder().setSelectById(
                    newConfig.getQueries().getOrder().getSelectById()
                );
            }
            if (newConfig.getQueries().getOrder().getSelectByCustomerId() != null) {
                sqlQueryConfig.getQueries().getOrder().setSelectByCustomerId(
                    newConfig.getQueries().getOrder().getSelectByCustomerId()
                );
            }

            // Update order item queries
            if (newConfig.getQueries().getOrderItem().getInsert() != null) {
                sqlQueryConfig.getQueries().getOrderItem().setInsert(
                    newConfig.getQueries().getOrderItem().getInsert()
                );
            }
            if (newConfig.getQueries().getOrderItem().getSelectByOrderId() != null) {
                sqlQueryConfig.getQueries().getOrderItem().setSelectByOrderId(
                    newConfig.getQueries().getOrderItem().getSelectByOrderId()
                );
            }

            log.info("SQL queries updated successfully");

            return ResponseEntity.ok()
                .body(new UpdateResponse("success", "SQL queries updated successfully"));
        } catch (Exception e) {
            log.error("Failed to update SQL queries", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new UpdateResponse("error", "Failed to update queries: " + e.getMessage()));
        }
    }

    /**
     * Validates all configured SQL queries.
     */
    @GetMapping("/validate")
    public ResponseEntity<Object> validateQueries() {
        try {
            log.info("Validating SQL queries");
            sqlQueryProvider.validateQueries();
            return ResponseEntity.ok()
                .body(new UpdateResponse("success", "All SQL queries validated successfully"));
        } catch (Exception e) {
            log.error("SQL query validation failed", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new UpdateResponse("error", "Validation failed: " + e.getMessage()));
        }
    }

    /**
     * Response DTO for SQL management operations.
     */
    public record UpdateResponse(String status, String message) {}
}

