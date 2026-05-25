CREATE TABLE inventories (
    id VARCHAR2(36 CHAR) NOT NULL,
    sku VARCHAR2(50 CHAR) NOT NULL,
    product_name VARCHAR2(255 CHAR) NOT NULL,
    available_quantity NUMBER(10,0) NOT NULL,
    reserved_quantity NUMBER(10,0) DEFAULT 0 NOT NULL,
    created_at TIMESTAMP(6) DEFAULT SYSTIMESTAMP NOT NULL,
    created_by VARCHAR2(255 CHAR),
    modified_at TIMESTAMP(6) DEFAULT SYSTIMESTAMP NOT NULL,
    version NUMBER(19,0),
    is_deleted NUMBER(1,0) DEFAULT 0 NOT NULL,

    CONSTRAINT pk_inventories PRIMARY KEY (id),
    CONSTRAINT uk_inventories_sku UNIQUE (sku),
    CONSTRAINT ck_inventories_is_deleted CHECK (is_deleted IN (0, 1))
);

CREATE INDEX idx_inventories_available_qty ON inventories (available_quantity);
