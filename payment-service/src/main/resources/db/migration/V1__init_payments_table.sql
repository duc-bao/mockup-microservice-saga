CREATE TABLE payments (
    id VARCHAR2(36 CHAR) NOT NULL,
    order_id VARCHAR2(36 CHAR) NOT NULL,
    correlation_id VARCHAR2(100 CHAR) NOT NULL,
    amount NUMBER(19,2) NOT NULL,
    status VARCHAR2(20 CHAR) NOT NULL,
    description VARCHAR2(255 CHAR),
    created_at TIMESTAMP(6) DEFAULT SYSTIMESTAMP NOT NULL,
    created_by VARCHAR2(255 CHAR),
    modified_at TIMESTAMP(6) DEFAULT SYSTIMESTAMP NOT NULL,
    version NUMBER(19,0),
    is_deleted NUMBER(1,0) DEFAULT 0 NOT NULL,

    CONSTRAINT pk_payments PRIMARY KEY (id),
    CONSTRAINT uk_payments_order_id UNIQUE (order_id),
    CONSTRAINT uk_payments_correlation_id UNIQUE (correlation_id),
    CONSTRAINT ck_payments_is_deleted CHECK (is_deleted IN (0, 1))
);

CREATE INDEX idx_payments_status ON payments (status);
