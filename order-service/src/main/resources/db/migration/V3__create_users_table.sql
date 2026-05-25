CREATE TABLE users (
    id VARCHAR2(36 CHAR) NOT NULL,
    username VARCHAR2(100 CHAR) NOT NULL,
    full_name VARCHAR2(150 CHAR),
    email VARCHAR2(255 CHAR),
    created_at TIMESTAMP(6) DEFAULT SYSTIMESTAMP NOT NULL,
    created_by VARCHAR2(255 CHAR),
    modified_at TIMESTAMP(6) DEFAULT SYSTIMESTAMP NOT NULL,
    version NUMBER(19,0),
    is_deleted NUMBER(1,0) DEFAULT 0 NOT NULL,

    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uk_users_username UNIQUE (username),
    CONSTRAINT uk_users_email UNIQUE (email),
    CONSTRAINT ck_users_is_deleted CHECK (is_deleted IN (0, 1))
);

CREATE INDEX idx_users_full_name ON users (full_name);
