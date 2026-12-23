DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
                       id           INT AUTO_INCREMENT PRIMARY KEY,
                       username     VARCHAR(50)  NOT NULL UNIQUE,
                       password     VARCHAR(100) NOT NULL,
                       full_name    VARCHAR(100),
                       email        VARCHAR(100),
                       role         VARCHAR(20)  NOT NULL DEFAULT 'CUSTOMER'
);

CREATE TABLE products (
                          id          INT AUTO_INCREMENT PRIMARY KEY,
                          name        VARCHAR(255) NOT NULL,
                          category    VARCHAR(50),
                          price       INT NOT NULL,
                          stock       INT NOT NULL DEFAULT 0,
                          description TEXT
);

CREATE TABLE orders (
                        code     VARCHAR(30) PRIMARY KEY,
                        username VARCHAR(50) NOT NULL,
                        total    INT NOT NULL,
                        status   VARCHAR(20) NOT NULL DEFAULT 'PENDING'
);
