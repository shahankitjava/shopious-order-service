-- Order Service Database Schema
-- PostgreSQL

-- Create orders table (Aggregate Root)
CREATE TABLE IF NOT EXISTS orders (
    order_id VARCHAR(36) PRIMARY KEY,
    customer_id VARCHAR(50) NOT NULL,
    total_amount NUMERIC(10, 2) NOT NULL,
    status VARCHAR(50) NOT NULL,
    payment_reference VARCHAR(255),
    reservation_reference VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT check_total_amount_positive CHECK (total_amount > 0)
);

-- Index on customer_id for faster lookups
CREATE INDEX IF NOT EXISTS idx_orders_customer_id ON orders(customer_id);

-- Index on status for filtering by order status
CREATE INDEX IF NOT EXISTS idx_orders_status ON orders(status);

-- Index on created_at for time-based queries
CREATE INDEX IF NOT EXISTS idx_orders_created_at ON orders(created_at);

-- Create order_items table (Child Entity)
CREATE TABLE IF NOT EXISTS order_items (
    id SERIAL PRIMARY KEY,
    order_id VARCHAR(36) NOT NULL,
    product_id VARCHAR(50) NOT NULL,
    product_name VARCHAR(255) NOT NULL,
    quantity INT NOT NULL,
    unit_price NUMERIC(10, 2) NOT NULL,
    total_price NUMERIC(10, 2) NOT NULL,
    CONSTRAINT fk_order_items_order_id FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE,
    CONSTRAINT check_quantity_positive CHECK (quantity > 0),
    CONSTRAINT check_unit_price_positive CHECK (unit_price > 0),
    CONSTRAINT check_total_price_positive CHECK (total_price > 0)
);

-- Index on order_id for efficient lookups
CREATE INDEX IF NOT EXISTS idx_order_items_order_id ON order_items(order_id);

-- SAGA state tracking table (optional but recommended)
CREATE TABLE IF NOT EXISTS saga_state (
    id SERIAL PRIMARY KEY,
    order_id VARCHAR(36) NOT NULL UNIQUE,
    current_state VARCHAR(50) NOT NULL,
    saga_data JSONB,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_saga_state_order_id FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE
);

-- Audit log table for tracking order state changes
CREATE TABLE IF NOT EXISTS order_audit_log (
    id SERIAL PRIMARY KEY,
    order_id VARCHAR(36) NOT NULL,
    old_status VARCHAR(50),
    new_status VARCHAR(50) NOT NULL,
    changed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    change_reason VARCHAR(500),
    CONSTRAINT fk_audit_log_order_id FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE
);

-- Index on order_id for audit log queries
CREATE INDEX IF NOT EXISTS idx_order_audit_log_order_id ON order_audit_log(order_id);

-- Index on changed_at for time-based filtering
CREATE INDEX IF NOT EXISTS idx_order_audit_log_changed_at ON order_audit_log(changed_at);

