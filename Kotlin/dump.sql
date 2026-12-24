-- Sportstore, структура и демонстрационные данные
-- Восстанавливать в новой БД без существующих записей
-- аккаунты: admin@sportstore.example / DemoAdmin123, user@sportstore.example / DemoUser123
-- MySQL 8.0+
CREATE DATABASE IF NOT EXISTS sportstore_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE sportstore_db;

CREATE TABLE IF NOT EXISTS brand (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    since INT,
    rating INT
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS category (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(255) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    user_role VARCHAR(16) NOT NULL DEFAULT 'USER'
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS clothing (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    model_name VARCHAR(255) NOT NULL,
    season INT NOT NULL,
    price INT NOT NULL,
    brand_id BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    CONSTRAINT fk_clothing_brand FOREIGN KEY (brand_id) REFERENCES brand(id),
    CONSTRAINT fk_clothing_category FOREIGN KEY (category_id) REFERENCES category(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS orders (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    order_date DATETIME(6) NOT NULL,
    status ENUM('ACTIVE','PAID','FINISHED') NOT NULL,
    CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS order_clothing (
    order_id BIGINT NOT NULL,
    clothing_id BIGINT NOT NULL,
    PRIMARY KEY (order_id, clothing_id),
    CONSTRAINT fk_order_clothing_order FOREIGN KEY (order_id) REFERENCES orders(id),
    CONSTRAINT fk_order_clothing_item FOREIGN KEY (clothing_id) REFERENCES clothing(id)
) ENGINE=InnoDB;

START TRANSACTION;
INSERT INTO brand (id, name, since, rating) VALUES
(1,'Nike',1964,5), (2,'Adidas',1949,5), (3,'Puma',1948,4);
INSERT INTO category (id, category_name) VALUES
(1,'Running Shoes'), (2,'Basketball Apparel'), (3,'Football Jerseys');
INSERT INTO clothing (id, model_name, season, price, brand_id, category_id) VALUES
(1,'Air Max 270',2,150,1,1), (2,'Ultraboost 22',2,180,2,1),
(3,'Basketball Jersey',2,80,1,2);
INSERT INTO users (id, email, password, first_name, last_name, created_at, user_role) VALUES
(1,'admin@sportstore.example','$2b$10$jHRkIhGXwhTskiYI06ygY.cUgOuU/2KFuU6WPdN0yJgztMHz372DW','Test','Admin',NOW(6),'ADMIN'),
(2,'user@sportstore.example','$2b$10$w8sxe6kGS.sOhLDba29YBu1XhiqarJnDPjw6jZLhwn9JbOSyJXAH.','Test','User',NOW(6),'USER');

INSERT INTO orders (id, user_id, order_date, status) VALUES (1,2,NOW(6),'ACTIVE');
INSERT INTO order_clothing (order_id, clothing_id) VALUES (1,1),(1,2);
COMMIT;
