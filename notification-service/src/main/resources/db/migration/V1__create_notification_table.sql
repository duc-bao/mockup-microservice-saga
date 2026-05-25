CREATE TABLE notification (
    id VARCHAR2(255) NOT NULL,
    name VARCHAR2(512),
    description VARCHAR2(512),
    created_at TIMESTAMP(6) DEFAULT SYSTIMESTAMP NOT NULL,
    created_by VARCHAR2(255),
    modified_at TIMESTAMP(6) DEFAULT SYSTIMESTAMP NOT NULL,
    version NUMBER(19,0),
    is_deleted NUMBER(1,0) DEFAULT 0 NOT NULL,
    CONSTRAINT pk_notification PRIMARY KEY (id),
    CONSTRAINT chk_notification_is_deleted CHECK (is_deleted IN (0, 1))
);
