CREATE TABLE customer_types (
    id VARCHAR2(36 CHAR) NOT NULL,
    code VARCHAR2(100 CHAR) NOT NULL,
    name VARCHAR2(150 CHAR),
    created_at TIMESTAMP(6) DEFAULT SYSTIMESTAMP NOT NULL,
    created_by VARCHAR2(255 CHAR),
    modified_at TIMESTAMP(6) DEFAULT SYSTIMESTAMP NOT NULL,
    version NUMBER(19,0),
    is_deleted NUMBER(1,0) DEFAULT 0 NOT NULL,

    CONSTRAINT pk_customer_types PRIMARY KEY (id),
    CONSTRAINT uk_customer_types_code UNIQUE (code),
    CONSTRAINT ck_customer_types_is_deleted CHECK (is_deleted IN (0, 1))
);

CREATE TABLE companies (
    id VARCHAR2(36 CHAR) NOT NULL,
    code VARCHAR2(100 CHAR) NOT NULL,
    name VARCHAR2(150 CHAR),
    created_at TIMESTAMP(6) DEFAULT SYSTIMESTAMP NOT NULL,
    created_by VARCHAR2(255 CHAR),
    modified_at TIMESTAMP(6) DEFAULT SYSTIMESTAMP NOT NULL,
    version NUMBER(19,0),
    is_deleted NUMBER(1,0) DEFAULT 0 NOT NULL,

    CONSTRAINT pk_companies PRIMARY KEY (id),
    CONSTRAINT uk_companies_code UNIQUE (code),
    CONSTRAINT ck_companies_is_deleted CHECK (is_deleted IN (0, 1))
);

ALTER TABLE users
    ADD customer_type_id VARCHAR2(36 CHAR);

ALTER TABLE users
    ADD company_id VARCHAR2(36 CHAR);

CREATE INDEX idx_users_customer_type_id ON users (customer_type_id);
CREATE INDEX idx_users_company_id ON users (company_id);
