CREATE DATABASE IF NOT EXISTS insurance_quotation
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE insurance_quotation;


-- =========================================================
-- TABLA DE USUARIOS
-- Almacena los usuarios que pueden autenticarse en la API
-- =========================================================

CREATE TABLE IF NOT EXISTS users (

    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,

    username VARCHAR(50) NOT NULL,

    password_hash VARCHAR(100) NOT NULL,

    identification VARCHAR(30) NOT NULL,

    full_name VARCHAR(120) NOT NULL,

    active BOOLEAN NOT NULL DEFAULT TRUE,

    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    updated_at TIMESTAMP(6) NOT NULL
        DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

    PRIMARY KEY (id),

    CONSTRAINT uk_users_username
        UNIQUE (username),

    CONSTRAINT uk_users_identification
        UNIQUE (identification)

);


-- =========================================================
-- TABLA DE PRODUCTOS
-- Contiene los productos de seguros disponibles
-- =========================================================

CREATE TABLE IF NOT EXISTS products (

    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,

    code VARCHAR(30) NOT NULL,

    name VARCHAR(100) NOT NULL,

    coverage_type VARCHAR(20) NOT NULL,

    description TEXT NOT NULL,

    min_price DECIMAL(12,2) NOT NULL,

    max_price DECIMAL(12,2) NOT NULL,

    conditions TEXT NOT NULL,

    active BOOLEAN NOT NULL DEFAULT TRUE,

    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    updated_at TIMESTAMP(6) NOT NULL
        DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

    PRIMARY KEY (id),

    CONSTRAINT uk_products_code
        UNIQUE (code),

    CONSTRAINT chk_products_coverage_type
        CHECK (
            coverage_type IN (
                'BASIC',
                'EXTENDED',
                'FULL'
            )
        ),

    CONSTRAINT chk_products_min_price
        CHECK (min_price >= 0),

    CONSTRAINT chk_products_max_price
        CHECK (max_price >= min_price),

    INDEX idx_products_active (active),

    INDEX idx_products_coverage_type (coverage_type)

);


-- =========================================================
-- TABLA DE COTIZACIONES
-- Almacena las cotizaciones realizadas por los usuarios
-- =========================================================

CREATE TABLE IF NOT EXISTS quotations (

    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,

    reference_code VARCHAR(32) NOT NULL,

    user_id BIGINT UNSIGNED NOT NULL,

    product_id BIGINT UNSIGNED NOT NULL,

    vehicle_year SMALLINT UNSIGNED NOT NULL,

    vehicle_brand VARCHAR(60) NOT NULL,

    vehicle_model VARCHAR(80) NOT NULL,

    vehicle_value DECIMAL(15,2) NOT NULL,

    quoted_price DECIMAL(15,2) NOT NULL,

    status VARCHAR(20) NOT NULL DEFAULT 'CREATED',

    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    updated_at TIMESTAMP(6) NOT NULL
        DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

    PRIMARY KEY (id),

    CONSTRAINT uk_quotations_reference_code
        UNIQUE (reference_code),

    CONSTRAINT fk_quotations_user
        FOREIGN KEY (user_id)
        REFERENCES users(id),

    CONSTRAINT fk_quotations_product
        FOREIGN KEY (product_id)
        REFERENCES products(id),

    CONSTRAINT chk_quotations_vehicle_year
        CHECK (vehicle_year >= 1900),

    CONSTRAINT chk_quotations_vehicle_value
        CHECK (vehicle_value > 0),

    CONSTRAINT chk_quotations_quoted_price
        CHECK (quoted_price >= 0),

    CONSTRAINT chk_quotations_status
        CHECK (
            status IN (
                'CREATED',
                'CANCELLED'
            )
        ),

    INDEX idx_quotations_user (user_id),

    INDEX idx_quotations_product (product_id),

    INDEX idx_quotations_status (status),

    INDEX idx_quotations_created_at (created_at),

    INDEX idx_quotations_user_created (
        user_id,
        created_at
    )

);


-- =========================================================
-- PRODUCTOS INICIALES
-- Datos de prueba utilizados para realizar cotizaciones
-- =========================================================

INSERT IGNORE INTO products (
    code,
    name,
    coverage_type,
    description,
    min_price,
    max_price,
    conditions,
    active
)
VALUES
(
    'AUTO-BASIC',
    'Seguro Auto Básico',
    'BASIC',
    'Cobertura esencial para responsabilidad frente a terceros.',
    150.00,
    350.00,
    'Sujeto a inspección y políticas de suscripción.',
    TRUE
),
(
    'AUTO-EXT',
    'Seguro Auto Extendido',
    'EXTENDED',
    'Cobertura ampliada para el vehículo y responsabilidad frente a terceros.',
    350.00,
    650.00,
    'Sujeto a inspección, antigüedad del vehículo y políticas de suscripción.',
    TRUE
),
(
    'AUTO-FULL',
    'Seguro Auto Completo',
    'FULL',
    'Cobertura completa para el vehículo incluyendo daños propios y responsabilidad frente a terceros.',
    650.00,
    1200.00,
    'Sujeto a inspección, valor comercial del vehículo y políticas de suscripción.',
    TRUE
);


-- =========================================================
-- CONSULTAS PARA VALIDAR LA CREACIÓN
-- =========================================================

SELECT * FROM products;

SELECT * FROM users;

SELECT * FROM quotations;