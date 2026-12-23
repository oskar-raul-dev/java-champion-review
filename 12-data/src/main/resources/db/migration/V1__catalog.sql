-- Migración 1 de dataaccess: el catálogo
CREATE TABLE product (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    sku         VARCHAR(8)   NOT NULL UNIQUE,
    name        VARCHAR(80)  NOT NULL,
    price_cents BIGINT       NOT NULL CHECK (price_cents >= 0)
);

INSERT INTO product (sku, name, price_cents) VALUES
    ('CAF-0001', 'Café de Chiapas 500 g', 12000),
    ('CAF-0002', 'Café de Veracruz 1 kg', 21000),
    ('TAZ-0001', 'Taza de barro', 8500),
    ('PRE-0001', 'Prensa francesa', 45000);
