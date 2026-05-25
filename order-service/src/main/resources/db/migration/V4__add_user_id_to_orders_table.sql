ALTER TABLE orders
ADD user_id VARCHAR2(36 CHAR);

CREATE INDEX idx_orders_user_id ON orders (user_id);
