CREATE TABLE orders (
    id VARCHAR2(36 CHAR) NOT NULL,
    customer_name VARCHAR2(150 CHAR),
    status VARCHAR2(2 CHAR) NOT NULL,
    correlation_id VARCHAR2(100 CHAR) NOT NULL,
    total_amount NUMBER(19,2),
    sku VARCHAR2(50 CHAR) NOT NULL,
    quantity NUMBER(10,0) NOT NULL,
    unit_price NUMBER(19,2),
    line_total NUMBER(19,2),
    created_at TIMESTAMP(6) DEFAULT SYSTIMESTAMP NOT NULL,
    created_by VARCHAR2(255 CHAR),
    modified_at TIMESTAMP(6) DEFAULT SYSTIMESTAMP NOT NULL,
    version NUMBER(19,0),
    is_deleted NUMBER(1,0) DEFAULT 0 NOT NULL,

    CONSTRAINT pk_orders PRIMARY KEY (id),
    CONSTRAINT uk_orders_correlation_id UNIQUE (correlation_id),
    CONSTRAINT uk_orders_customer_sku UNIQUE (customer_name, sku),
    CONSTRAINT ck_orders_is_deleted CHECK (is_deleted IN (0, 1))
);

CREATE INDEX idx_orders_status ON orders (status);
CREATE INDEX idx_orders_customer_name ON orders (customer_name);
CREATE INDEX idx_orders_status_created ON orders (status, created_at);
