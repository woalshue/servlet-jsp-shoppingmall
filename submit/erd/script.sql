SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

USE `nhn_academy_46`;

-- users
DROP TABLE IF EXISTS `users`;
CREATE TABLE IF NOT EXISTS `users` (
                                       `user_id`          VARCHAR(50)  NOT NULL COMMENT '아이디',
                                       `user_name`        VARCHAR(50)  NOT NULL COMMENT '이름',
                                       `user_password`    VARCHAR(200) NOT NULL COMMENT 'mysql password 사용',
                                       `user_birth`       VARCHAR(8)   NOT NULL COMMENT '생년월일 : 19840503',
                                       `user_auth`        VARCHAR(10)  NOT NULL COMMENT '권한: ROLE_ADMIN,ROLE_USER',
                                       `user_point`       INT          NOT NULL DEFAULT 1000000 COMMENT 'default : 1000000',
                                       `created_at`       DATETIME     NOT NULL COMMENT '가입 일자',
                                       `latest_login_at` DATETIME     NULL DEFAULT NULL COMMENT '마지막 로그인 일자',
                                       PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='회원';

-- categories
DROP TABLE IF EXISTS `categories`;
CREATE TABLE IF NOT EXISTS `categories` (
                                            `category_id` INT          NOT NULL AUTO_INCREMENT COMMENT '카테고리번호',
                                            `name`        VARCHAR(100) NOT NULL COMMENT '카테고리명',
                                            `sort_order`  INT          NOT NULL DEFAULT 0 COMMENT '정렬순서',
                                            PRIMARY KEY (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='카테고리';

-- products
DROP TABLE IF EXISTS `products`;
CREATE TABLE IF NOT EXISTS `products` (
                                          `product_id`   INT          NOT NULL AUTO_INCREMENT COMMENT '상품번호',
                                          `product_name` VARCHAR(45)  NOT NULL COMMENT '상품명',
                                          `description`  TEXT         NULL COMMENT '상품설명',
                                          `price`        INT          NOT NULL COMMENT '가격',
                                          `thumbnail`    VARCHAR(200) NULL DEFAULT NULL COMMENT '썸네일이미지',
                                          `stock`        INT          NOT NULL DEFAULT 0 COMMENT '재고',
                                          `created_at`   DATETIME     NOT NULL COMMENT '등록일자',
                                          `vendor`       VARCHAR(100) NOT NULL COMMENT '공급업체',
                                          PRIMARY KEY (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='상품';

-- product_categories
DROP TABLE IF EXISTS `product_categories`;
CREATE TABLE IF NOT EXISTS `product_categories` (
                                                    `product_category_id` INT NOT NULL AUTO_INCREMENT COMMENT '상품카테고리번호',
                                                    `product_id`          INT NOT NULL COMMENT '상품번호',
                                                    `category_id`         INT NOT NULL COMMENT '카테고리번호',
                                                    PRIMARY KEY (`product_category_id`),
                                                    INDEX `fk_product_categories_products1_idx` (`product_id` ASC),
                                                    INDEX `fk_product_categories_categories1_idx` (`category_id` ASC),
                                                    CONSTRAINT `fk_product_categories_products1`
                                                        FOREIGN KEY (`product_id`) REFERENCES `products`(`product_id`)
                                                            ON DELETE NO ACTION ON UPDATE NO ACTION,
                                                    CONSTRAINT `fk_product_categories_categories1`
                                                        FOREIGN KEY (`category_id`) REFERENCES `categories`(`category_id`)
                                                            ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='상품카테고리';

-- product_images
DROP TABLE IF EXISTS `product_images`;
CREATE TABLE IF NOT EXISTS `product_images` (
                                                `image_id`   INT          NOT NULL AUTO_INCREMENT COMMENT '이미지번호',
                                                `product_id` INT          NOT NULL COMMENT '상품번호',
                                                `image_url`  VARCHAR(200) NOT NULL COMMENT '이미지경로',
                                                PRIMARY KEY (`image_id`),
                                                INDEX `fk_product_images_products1_idx` (`product_id` ASC),
                                                CONSTRAINT `fk_product_images_products1`
                                                    FOREIGN KEY (`product_id`) REFERENCES `products`(`product_id`)
                                                        ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='상품이미지';

-- orders
DROP TABLE IF EXISTS `orders`;
CREATE TABLE IF NOT EXISTS `orders` (
                                        `order_id`     INT         NOT NULL AUTO_INCREMENT COMMENT '주문번호',
                                        `user_id`      VARCHAR(50) NOT NULL COMMENT '아이디',
                                        `total_price`  INT         NOT NULL COMMENT '총 주문금액',
                                        `point_used`   INT         NOT NULL DEFAULT 0 COMMENT '사용 포인트',
                                        `point_earned` INT         NOT NULL DEFAULT 0 COMMENT '적립 포인트',
                                        `created_at`   DATETIME    NOT NULL COMMENT '주문일자',
                                        PRIMARY KEY (`order_id`),
                                        INDEX `fk_orders_users_idx` (`user_id` ASC),
                                        CONSTRAINT `fk_orders_users`
                                            FOREIGN KEY (`user_id`) REFERENCES `users`(`user_id`)
                                                ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='주문';

-- order_items
DROP TABLE IF EXISTS `order_items`;
CREATE TABLE IF NOT EXISTS `order_items` (
                                             `order_item_id` INT NOT NULL AUTO_INCREMENT COMMENT '주문상세번호',
                                             `order_id`      INT NOT NULL COMMENT '주문번호',
                                             `product_id`    INT NOT NULL COMMENT '상품번호',
                                             `quantity`      INT NOT NULL COMMENT '수량',
                                             `price`         INT NOT NULL COMMENT '상품단가',
                                             PRIMARY KEY (`order_item_id`),
                                             INDEX `fk_order_items_orders1_idx` (`order_id` ASC),
                                             INDEX `fk_order_items_products1_idx` (`product_id` ASC),
                                             CONSTRAINT `fk_order_items_orders1`
                                                 FOREIGN KEY (`order_id`) REFERENCES `orders`(`order_id`)
                                                     ON DELETE NO ACTION ON UPDATE NO ACTION,
                                             CONSTRAINT `fk_order_items_products1`
                                                 FOREIGN KEY (`product_id`) REFERENCES `products`(`product_id`)
                                                     ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='주문상세';

-- addresses
DROP TABLE IF EXISTS `addresses`;
CREATE TABLE IF NOT EXISTS `addresses` (
                                           `address_id` INT          NOT NULL AUTO_INCREMENT COMMENT '주소번호',
                                           `user_id`    VARCHAR(50)  NOT NULL COMMENT '아이디',
                                           `address`    VARCHAR(200) NOT NULL COMMENT '주소',
                                           PRIMARY KEY (`address_id`),
                                           INDEX `fk_addresses_users1_idx` (`user_id` ASC),
                                           CONSTRAINT `fk_addresses_users1`
                                               FOREIGN KEY (`user_id`) REFERENCES `users`(`user_id`)
                                                   ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='주소';

-- carts
DROP TABLE IF EXISTS `carts`;
CREATE TABLE IF NOT EXISTS `carts` (
                                       `cart_id`    INT         NOT NULL AUTO_INCREMENT COMMENT '장바구니번호',
                                       `user_id`    VARCHAR(50) NOT NULL COMMENT '아이디',
                                       `created_at` DATETIME    NOT NULL COMMENT '생성일자',
                                       PRIMARY KEY (`cart_id`),
                                       UNIQUE INDEX `uq_carts_user` (`user_id` ASC),
                                       CONSTRAINT `fk_carts_users1`
                                           FOREIGN KEY (`user_id`) REFERENCES `users`(`user_id`)
                                               ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='장바구니';

-- cart_items
DROP TABLE IF EXISTS `cart_items`;
CREATE TABLE IF NOT EXISTS `cart_items` (
                                            `cart_item_id` INT      NOT NULL AUTO_INCREMENT COMMENT '장바구니아이템번호',
                                            `cart_id`      INT      NOT NULL COMMENT '장바구니번호',
                                            `product_id`   INT      NOT NULL COMMENT '상품번호',
                                            `quantity`     INT      NOT NULL DEFAULT 1 COMMENT '수량',
                                            `created_at`   DATETIME NOT NULL COMMENT '담은일자',
                                            PRIMARY KEY (`cart_item_id`),
                                            UNIQUE INDEX `uq_cart_items` (`cart_id` ASC, `product_id` ASC),
                                            INDEX `fk_cart_items_products1_idx` (`product_id` ASC),
                                            CONSTRAINT `fk_cart_items_carts1`
                                                FOREIGN KEY (`cart_id`) REFERENCES `carts`(`cart_id`)
                                                    ON DELETE NO ACTION ON UPDATE NO ACTION,
                                            CONSTRAINT `fk_cart_items_products1`
                                                FOREIGN KEY (`product_id`) REFERENCES `products`(`product_id`)
                                                    ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='장바구니아이템';

-- point_histories
DROP TABLE IF EXISTS `point_histories`;
CREATE TABLE IF NOT EXISTS `point_histories` (
                                                 `point_history_id` INT          NOT NULL AUTO_INCREMENT COMMENT '포인트내역번호',
                                                 `user_id`          VARCHAR(50)  NOT NULL COMMENT '아이디',
                                                 `point`            INT          NOT NULL COMMENT '포인트(양수: 적립, 음수: 사용)',
                                                 `description`      VARCHAR(100) NOT NULL COMMENT '적립/사용 사유',
                                                 `created_at`       DATETIME     NOT NULL COMMENT '일자',
                                                 PRIMARY KEY (`point_history_id`),
                                                 INDEX `fk_point_histories_users1_idx` (`user_id` ASC),
                                                 CONSTRAINT `fk_point_histories_users1`
                                                     FOREIGN KEY (`user_id`) REFERENCES `users`(`user_id`)
                                                         ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='포인트내역';

SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;


ALTER TABLE users
    MODIFY created_at DATETIME(6) NOT NULL COMMENT '가입 일자',
    MODIFY latest_login_at DATETIME(6) NULL DEFAULT NULL COMMENT '마지막 로그인 일자';

select created_at, latest_login_at from users;

