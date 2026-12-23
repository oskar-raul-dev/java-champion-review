-- Migración 2 de dataaccess: pedidos (una migración nueva, nunca editar la anterior)
CREATE TABLE orders (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer    VARCHAR(40) NOT NULL,
    total_cents BIGINT      NOT NULL
);

INSERT INTO orders (customer, total_cents) VALUES
    ('ana', 32500), ('ana', 12000), ('luis', 45000);
