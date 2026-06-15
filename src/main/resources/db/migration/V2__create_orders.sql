-- Flyway handles creating the physical table structure in Oracle SQL
CREATE TABLE orders (
                        id NUMBER(19,0) NOT NULL,
                        product_name VARCHAR2(255) NOT NULL,
                        price NUMBER(10,2) NOT NULL,
                        status VARCHAR2(50) NOT NULL,
                        CONSTRAINT pk_orders PRIMARY KEY (id)
);

-- Hibernate Envers needs these specific tables to track history automatically
CREATE TABLE revinfo (
                         rev NUMBER(10,0) NOT NULL,
                         revtstmp NUMBER(19,0),
                         CONSTRAINT pk_revinfo PRIMARY KEY (rev)
);

CREATE TABLE orders_aud (
                            id NUMBER(19,0) NOT NULL,
                            rev NUMBER(10,0) NOT NULL,
                            revtype NUMBER(3,0),
                            product_name VARCHAR2(255),
                            status VARCHAR2(50),
                            CONSTRAINT pk_orders_aud PRIMARY KEY (id, rev)
);

CREATE SEQUENCE hibernate_sequence START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE revinfo_seq START WITH 1 INCREMENT BY 1;