-- ===========================================================
-- STORE E-COMMERCE - DISEÑO COMPLETO v2
-- MariaDB
-- Incluye: roles, usuarios, catálogo, carrito, direcciones,
--          integración Stripe, órdenes multi-vendedor
-- ===========================================================

SHOW DATABASES;

DROP DATABASE IF EXISTS store;
CREATE DATABASE store;
USE store;

-- ---------------------------------------------------------
-- 1. ROLES
-- ---------------------------------------------------------
CREATE TABLE app_role(
    role_id BIGINT AUTO_INCREMENT NOT NULL,
    name VARCHAR(20) NOT NULL UNIQUE, -- CUSTOMER, SELLER, ADMIN

    PRIMARY KEY(role_id)
);

INSERT INTO app_role(name) VALUES ('CUSTOMER'), ('SELLER'), ('ADMIN');

-- ---------------------------------------------------------
-- 2. USUARIOS
-- stripe_customer_id: se crea de forma perezosa (lazy) la
-- primera vez que el usuario agrega un método de pago o
-- realiza un checkout, esto NO sucede al registrarse.
-- ---------------------------------------------------------
CREATE TABLE app_user(
    user_id BIGINT AUTO_INCREMENT NOT NULL,
    name VARCHAR(50) NOT NULL,
    lastname VARCHAR(50) NOT NULL,
    username VARCHAR(30) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    stripe_customer_id VARCHAR(255) UNIQUE,
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
                        ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY(user_id)
);

-- ---------------------------------------------------------
-- 3. RELACIÓN USUARIO <-> ROL (many-to-many)
-- ---------------------------------------------------------
CREATE TABLE app_user_role(
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    assigned_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY(user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES app_user(user_id),
    FOREIGN KEY (role_id) REFERENCES app_role(role_id)
);

-- ---------------------------------------------------------
-- 4. PERFIL DE VENDEDOR
-- ---------------------------------------------------------
CREATE TABLE app_seller_profile(
    user_id BIGINT NOT NULL,
    store_name VARCHAR(50) NOT NULL,
    tax_id VARCHAR(20),
    verified BOOLEAN NOT NULL DEFAULT false,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY(user_id),
    FOREIGN KEY(user_id) REFERENCES app_user(user_id)
);

-- ---------------------------------------------------------
-- 5. CATEGORÍAS
-- ---------------------------------------------------------
CREATE TABLE app_category(
    category_id BIGINT AUTO_INCREMENT NOT NULL,
    name VARCHAR(50) NOT NULL,
    description VARCHAR(150),
    code VARCHAR(20) UNIQUE,
    status BOOLEAN NOT NULL DEFAULT true,

    PRIMARY KEY (category_id)
);

-- ---------------------------------------------------------
-- 6. PRODUCTOS
-- is_active: soft delete. Un producto vendido NUNCA se borra
-- físicamente porque rompería la integridad de app_order_item.
-- ---------------------------------------------------------
CREATE TABLE app_product(
    product_id BIGINT AUTO_INCREMENT NOT NULL,
    name VARCHAR(200) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    category_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL, -- vendedor dueño del producto
    description TEXT,
    image_url VARCHAR(200),
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
                        ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (product_id),
    FOREIGN KEY (category_id) REFERENCES app_category(category_id),
    FOREIGN KEY (user_id) REFERENCES app_user(user_id),

    CHECK (price > 0),
    CHECK (stock >= 0)
);

CREATE INDEX idx_product_category ON app_product(category_id);
CREATE INDEX idx_product_seller ON app_product(user_id);

-- ---------------------------------------------------------
-- 7. CARRITO
-- ---------------------------------------------------------
CREATE TABLE app_cart(
    cart_id BIGINT AUTO_INCREMENT NOT NULL,
    user_id BIGINT NOT NULL,

    PRIMARY KEY (cart_id),
    FOREIGN KEY (user_id) REFERENCES app_user(user_id),

    UNIQUE (user_id)
);

-- ---------------------------------------------------------
-- 8. PRODUCTOS EN CARRITO
-- ---------------------------------------------------------
CREATE TABLE app_product_cart(
    product_cart_id BIGINT AUTO_INCREMENT NOT NULL,
    product_id BIGINT NOT NULL,
    cart_id BIGINT NOT NULL,
    amount INT NOT NULL,
    added_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (product_cart_id),
    FOREIGN KEY (product_id) REFERENCES app_product(product_id),
    FOREIGN KEY (cart_id) REFERENCES app_cart(cart_id),

    UNIQUE (product_id, cart_id),
    CHECK (amount > 0)
);

-- ---------------------------------------------------------
-- 9. DIRECCIONES DE USUARIO
-- ---------------------------------------------------------
CREATE TABLE app_address(
    address_id BIGINT AUTO_INCREMENT NOT NULL,
    user_id BIGINT NOT NULL,
    alias VARCHAR(30),
    recipient_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    street VARCHAR(150) NOT NULL,
    ext_number VARCHAR(10),
    int_number VARCHAR(10),
    neighborhood VARCHAR(100),
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    zip_code VARCHAR(10) NOT NULL,
    country VARCHAR(60) NOT NULL DEFAULT 'México',
    is_default BOOLEAN NOT NULL DEFAULT false,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
                        ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (address_id),
    FOREIGN KEY (user_id) REFERENCES app_user(user_id)
);

CREATE INDEX idx_address_user ON app_address(user_id);

-- ---------------------------------------------------------
-- 10. MÉTODOS DE PAGO (Stripe) 
-- NUNCA se guarda el número de tarjeta ni CVV.
-- stripe_payment_method_id es el ID que devuelve Stripe (pm_xxx)
-- brand/last_four/exp_* son solo para MOSTRAR en el frontend,
-- Stripe te los da al crear el Payment Method.
-- ---------------------------------------------------------
CREATE TABLE app_payment_method(
    payment_method_id BIGINT AUTO_INCREMENT NOT NULL,
    user_id BIGINT NOT NULL,
    stripe_payment_method_id VARCHAR(255) NOT NULL UNIQUE, -- pm_xxx
    brand VARCHAR(20),
    last_four CHAR(4),
    exp_month TINYINT,
    exp_year SMALLINT,
    is_default BOOLEAN NOT NULL DEFAULT false,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (payment_method_id),
    FOREIGN KEY (user_id) REFERENCES app_user(user_id)
);

CREATE INDEX idx_payment_method_user ON app_payment_method(user_id);

-- ---------------------------------------------------------
-- 11. ÓRDENES
-- payment_status: describe el pago GLOBAL de la orden.
-- una orden puede tener productos de varios vendedores
-- y cada uno gestiona su propio envío.
-- shipping_address_id apunta a app_address, pero además
-- guardamos un snapshot en JSON por si el usuario edita/borra
-- su dirección después de comprar (la orden no debe cambiar).
-- ---------------------------------------------------------
CREATE TABLE app_order(
    order_id BIGINT AUTO_INCREMENT NOT NULL,
    user_id BIGINT NOT NULL,
    shipping_address_id BIGINT NOT NULL,
    shipping_snapshot JSON NOT NULL, -- copia inmutable de la dirección al comprar
    create_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total DECIMAL(10,2) NOT NULL,
    payment_status ENUM('PENDING', 'PAID', 'CANCELLED', 'REFUNDED')
                    NOT NULL DEFAULT 'PENDING',
    cancelled_at DATETIME,

    PRIMARY KEY (order_id),
    FOREIGN KEY (user_id) REFERENCES app_user(user_id),
    FOREIGN KEY (shipping_address_id) REFERENCES app_address(address_id),

    CHECK (total > 0)
);

CREATE INDEX idx_order_user ON app_order(user_id);
CREATE INDEX idx_order_status ON app_order(payment_status);

-- ---------------------------------------------------------
-- 12. DETALLE DE ÓRDENES (item por producto)
-- Aunque ya se puede llegar al vendedor vía product_id -> app_product.user_id,
-- guardarlo aquí directo:
--   a) hace las consultas de "ventas por vendedor" mucho más
--      rápidas (sin JOIN extra) y son las que más se van a
--      correr en el dashboard de estadísticas.
--   b) congela quién era el vendedor al momento de la venta
--      (por si en el futuro un producto pudiera transferirse
--      de dueño, cosa que hoy no pasa, pero es buena práctica
--      de auditoría en un historial de ventas).
--
-- fulfillment_status: aquí SÍ vive el estado de envío,
-- por vendedor, ya que cada item pertenece a un solo vendedor.
-- Como decidimos NO manejar devoluciones por producto todavía,
-- CANCELLED aquí solo se usa cuando se cancela la ORDEN COMPLETA
-- (antes de que cualquier vendedor haya enviado). La lógica de
-- backend debe bloquear la cancelación si algún item ya está
-- en SHIPPED o DELIVERED.
-- ---------------------------------------------------------
CREATE TABLE app_order_item(
    detail_id BIGINT AUTO_INCREMENT NOT NULL,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    seller_id BIGINT NOT NULL,
    amount INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    fulfillment_status ENUM('PENDING', 'PROCESSING', 'SHIPPED',
                             'DELIVERED', 'CANCELLED')
                        NOT NULL DEFAULT 'PENDING',
    tracking_number VARCHAR(100),
    carrier VARCHAR(50),
    shipped_at DATETIME,
    delivered_at DATETIME,

    PRIMARY KEY (detail_id),
    FOREIGN KEY (order_id) REFERENCES app_order(order_id),
    FOREIGN KEY (product_id) REFERENCES app_product(product_id),
    FOREIGN KEY (seller_id) REFERENCES app_user(user_id),

    CHECK (amount > 0),
    CHECK (unit_price > 0)
);

CREATE INDEX idx_order_item_order ON app_order_item(order_id);
CREATE INDEX idx_order_item_seller ON app_order_item(seller_id);
CREATE INDEX idx_order_item_seller_status ON app_order_item(seller_id, fulfillment_status);

-- ---------------------------------------------------------
-- 13. TRANSACCIONES DE PAGO (Stripe Payment Intents)
-- Una orden puede tener VARIOS intentos si la tarjeta falla
-- y el usuario reintenta. Este historial es indispensable
-- para soporte al cliente y conciliación contable.
-- ---------------------------------------------------------
CREATE TABLE app_payment_transaction(
    transaction_id BIGINT AUTO_INCREMENT NOT NULL,
    order_id BIGINT NOT NULL,
    stripe_payment_intent_id VARCHAR(255) NOT NULL UNIQUE, -- pi_xxx
    amount DECIMAL(10,2) NOT NULL,
    currency CHAR(3) NOT NULL DEFAULT 'MXN',
    status ENUM('REQUIRES_PAYMENT_METHOD', 'REQUIRES_ACTION',
                'PROCESSING', 'SUCCEEDED', 'CANCELED', 'FAILED')
           NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
                        ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (transaction_id),
    FOREIGN KEY (order_id) REFERENCES app_order(order_id)
);

CREATE INDEX idx_payment_transaction_order ON app_payment_transaction(order_id);

-- ---------------------------------------------------------
-- 14. EVENTOS DE WEBHOOK DE STRIPE (idempotencia)
-- Stripe puede reenviar el mismo evento más de una vez.
-- stripe_event_id UNIQUE evita procesar un pago dos veces.
-- No tiene FK porque un evento puede llegar antes de que
-- exista lógica que lo relacione, se procesa async.
-- ---------------------------------------------------------
CREATE TABLE app_stripe_event(
    event_id BIGINT AUTO_INCREMENT NOT NULL,
    stripe_event_id VARCHAR(255) NOT NULL UNIQUE, -- evt_xxx
    type VARCHAR(100) NOT NULL,
    payload JSON NOT NULL,
    processed_at DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (event_id)
);

SHOW TABLES;