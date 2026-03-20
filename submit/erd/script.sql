-- MySQL Workbench Forward Engineering


SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- -----------------------------------------------------
-- Schema nhn_academy_46
-- -----------------------------------------------------

-- -----------------------------------------------------
-- Schema nhn_academy_46
-- -----------------------------------------------------
CREATE SCHEMA IF NOT EXISTS `nhn_academy_46` DEFAULT CHARACTER SET utf8 ;
USE `nhn_academy_46` ;


-- -----------------------------------------------------
-- Table `nhn_academy_46`.`users`
-- -----------------------------------------------------
CREATE TABLE `users` (
                         `user_id` varchar(50) NOT NULL COMMENT '아이디',
                         `user_name` varchar(50) NOT NULL COMMENT '이름',
                         `user_password` varchar(200) NOT NULL COMMENT 'mysql password 사용',
                         `user_birth` varchar(8) NOT NULL COMMENT '생년월일 : 19840503',
                         `user_auth` varchar(10) NOT NULL COMMENT '권한: ROLE_ADMIN,ROLE_USER',
                         `user_point` int NOT NULL COMMENT 'default : 1000000',
                         `created_at` datetime NOT NULL COMMENT '가입 일자',
                         `latest_login_at` datetime DEFAULT NULL COMMENT '마지막 로그인 일자',
                         PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='회원';


-- -----------------------------------------------------
-- Table `nhn_academy_46`.`orders`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `nhn_academy_46`.`orders` (
                                               `order_id` INT NOT NULL AUTO_INCREMENT COMMENT '주문번호',
                                               `user_id` VARCHAR(50) NOT NULL,
                                               `total_price` INT NOT NULL COMMENT '총 주문금액',
                                               `point_used` INT NOT NULL DEFAULT 0 COMMENT '사용 포인트',
                                               `point_earned` INT NOT NULL DEFAULT 0 COMMENT '적립 포인트',
                                               `created_at` TIMESTAMP NOT NULL COMMENT '주문일자',
                                               PRIMARY KEY (`order_id`),
                                               INDEX `fk_orders_users_idx` (`user_id` ASC) VISIBLE,
                                               CONSTRAINT `fk_orders_users`
                                                   FOREIGN KEY (`user_id`)
                                                       REFERENCES `nhn_academy_46`.`users` (`user_id`)
                                                       ON DELETE NO ACTION
                                                       ON UPDATE NO ACTION)
    ENGINE = InnoDB
    DEFAULT CHARACTER SET = utf8mb4
    COLLATE = utf8mb4_0900_ai_ci
    COMMENT = '주문';


-- -----------------------------------------------------
-- Table `nhn_academy_46`.`products`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `nhn_academy_46`.`products` (
                                                 `product_id` INT NOT NULL AUTO_INCREMENT,
                                                 `product_name` VARCHAR(45) NOT NULL COMMENT '상품명',
                                                 `description` TEXT NULL COMMENT '상품설명',
                                                 `price` INT NOT NULL COMMENT '가격',
                                                 `thumbnail` VARCHAR(200) NULL DEFAULT NULL COMMENT '썸네일이미지',
                                                 `stock` INT NOT NULL DEFAULT 0 COMMENT '재고',
                                                 `created_at` TIMESTAMP NOT NULL COMMENT '등록일자',
                                                 `vendor` VARCHAR(100) NOT NULL,
                                                 PRIMARY KEY (`product_id`))
    ENGINE = InnoDB
    DEFAULT CHARACTER SET = utf8mb4
    COLLATE = utf8mb4_0900_ai_ci
    COMMENT = '상품';


-- -----------------------------------------------------
-- Table `nhn_academy_46`.`order_items`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `nhn_academy_46`.`order_items` (
                                                    `order_item_id` INT NOT NULL AUTO_INCREMENT COMMENT '주문상세번호',
                                                    `product_id` INT NOT NULL COMMENT '상품번호',
                                                    `order_id` INT NOT NULL,
                                                    `quantity` INT NOT NULL COMMENT '수량',
                                                    `price` INT NOT NULL COMMENT '상품단가',
                                                    PRIMARY KEY (`order_item_id`),
                                                    INDEX `fk_order_items_orders1_idx` (`order_id` ASC) VISIBLE,
                                                    INDEX `fk_order_items_products1_idx` (`product_id` ASC) VISIBLE,
                                                    CONSTRAINT `fk_order_items_orders1`
                                                        FOREIGN KEY (`order_id`)
                                                            REFERENCES `nhn_academy_46`.`orders` (`order_id`)
                                                            ON DELETE NO ACTION
                                                            ON UPDATE NO ACTION,
                                                    CONSTRAINT `fk_order_items_products1`
                                                        FOREIGN KEY (`product_id`)
                                                            REFERENCES `nhn_academy_46`.`products` (`product_id`)
                                                            ON DELETE NO ACTION
                                                            ON UPDATE NO ACTION)
    ENGINE = InnoDB
    DEFAULT CHARACTER SET = utf8mb4
    COLLATE = utf8mb4_0900_ai_ci
    COMMENT = '주문상세';


-- -----------------------------------------------------
-- Table `nhn_academy_46`.`categories`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `nhn_academy_46`.`categories` (
                                                   `category_id` INT NOT NULL AUTO_INCREMENT COMMENT '카테고리 아이디',
                                                   `name` VARCHAR(100) NOT NULL COMMENT '카테고리명',
                                                   PRIMARY KEY (`category_id`))
    ENGINE = InnoDB
    DEFAULT CHARACTER SET = utf8mb4
    COLLATE = utf8mb4_0900_ai_ci
    COMMENT = '카테고리';


-- -----------------------------------------------------
-- Table `nhn_academy_46`.`product_images`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `nhn_academy_46`.`product_images` (
                                                       `image_id` INT NOT NULL AUTO_INCREMENT COMMENT '이미지번호',
                                                       `product_id` INT NOT NULL COMMENT '상품번호',
                                                       `image_url` VARCHAR(200) NOT NULL COMMENT '이미지경로',
                                                       PRIMARY KEY (`image_id`),
                                                       INDEX `fk_product_images_products1_idx` (`product_id` ASC) VISIBLE,
                                                       CONSTRAINT `fk_product_images_products1`
                                                           FOREIGN KEY (`product_id`)
                                                               REFERENCES `nhn_academy_46`.`products` (`product_id`)
                                                               ON DELETE NO ACTION
                                                               ON UPDATE NO ACTION)
    ENGINE = InnoDB
    DEFAULT CHARACTER SET = utf8mb4
    COLLATE = utf8mb4_0900_ai_ci
    COMMENT = '상품이미지';


-- -----------------------------------------------------
-- Table `nhn_academy_46`.`addresses`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `nhn_academy_46`.`addresses` (
                                                  `address_id` INT NOT NULL AUTO_INCREMENT COMMENT '주소번호',
                                                  `user_id` VARCHAR(50) NOT NULL COMMENT '아이디',
                                                  `address` VARCHAR(200) NOT NULL COMMENT '주소',
                                                  PRIMARY KEY (`address_id`),
                                                  INDEX `fk_addresses_users1_idx` (`user_id` ASC) VISIBLE,
                                                  CONSTRAINT `fk_addresses_users1`
                                                      FOREIGN KEY (`user_id`)
                                                          REFERENCES `nhn_academy_46`.`users` (`user_id`)
                                                          ON DELETE NO ACTION
                                                          ON UPDATE NO ACTION)
    ENGINE = InnoDB
    DEFAULT CHARACTER SET = utf8mb4
    COLLATE = utf8mb4_0900_ai_ci
    COMMENT = '주소';


-- -----------------------------------------------------
-- Table `nhn_academy_46`.`point_histories`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `nhn_academy_46`.`point_histories` (
                                                        `point_history_id` INT NOT NULL AUTO_INCREMENT,
                                                        `user_id` VARCHAR(50) NOT NULL COMMENT '아이디',
                                                        `order_id` INT NOT NULL COMMENT '주문번호',
                                                        `point` INT NOT NULL COMMENT '포인트(양수: 적립, 음수: 사용)',
                                                        `description` VARCHAR(100) NOT NULL COMMENT '적립/사용 사유',
                                                        `created_at` TIMESTAMP NOT NULL COMMENT '일자\n',
                                                        PRIMARY KEY (`point_history_id`),
                                                        INDEX `fk_point_histories_users1_idx` (`user_id` ASC) VISIBLE,
                                                        INDEX `fk_point_histories_orders1_idx` (`order_id` ASC) VISIBLE,
                                                        CONSTRAINT `fk_point_histories_users1`
                                                            FOREIGN KEY (`user_id`)
                                                                REFERENCES `nhn_academy_46`.`users` (`user_id`)
                                                                ON DELETE NO ACTION
                                                                ON UPDATE NO ACTION,
                                                        CONSTRAINT `fk_point_histories_orders1`
                                                            FOREIGN KEY (`order_id`)
                                                                REFERENCES `nhn_academy_46`.`orders` (`order_id`)
                                                                ON DELETE NO ACTION
                                                                ON UPDATE NO ACTION)
    ENGINE = InnoDB
    DEFAULT CHARACTER SET = utf8mb4
    COLLATE = utf8mb4_0900_ai_ci
    COMMENT = '포인트 내역';


-- -----------------------------------------------------
-- Table `nhn_academy_46`.`carts`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `nhn_academy_46`.`carts` (
                                              `cart_id` INT NOT NULL AUTO_INCREMENT COMMENT '장바구니 번호',
                                              `user_id` VARCHAR(50) NOT NULL,
                                              `created_at` TIMESTAMP NOT NULL COMMENT '생성일자',
                                              PRIMARY KEY (`cart_id`),
                                              INDEX `fk_carts_users1_idx` (`user_id` ASC) VISIBLE,
                                              UNIQUE INDEX `user_id_UNIQUE` (`user_id` ASC) VISIBLE,
                                              CONSTRAINT `fk_carts_users1`
                                                  FOREIGN KEY (`user_id`)
                                                      REFERENCES `nhn_academy_46`.`users` (`user_id`)
                                                      ON DELETE NO ACTION
                                                      ON UPDATE NO ACTION)
    ENGINE = InnoDB
    DEFAULT CHARACTER SET = utf8mb4
    COLLATE = utf8mb4_0900_ai_ci
    COMMENT = '장바구니';


-- -----------------------------------------------------
-- Table `nhn_academy_46`.`cart_items`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `nhn_academy_46`.`cart_items` (
                                                   `cart_item_id` INT NOT NULL AUTO_INCREMENT COMMENT '장바구니아이템 번호',
                                                   `cart_id` INT NOT NULL COMMENT '장바구니 번호',
                                                   `product_id` INT NOT NULL COMMENT '상품번호',
                                                   `quantity` INT NOT NULL DEFAULT 1 COMMENT '수량',
                                                   `created_at` TIMESTAMP NOT NULL COMMENT '담은일자',
                                                   PRIMARY KEY (`cart_item_id`),
                                                   INDEX `fk_cart_items_carts1_idx` (`cart_id` ASC) VISIBLE,
                                                   INDEX `fk_cart_items_products1_idx` (`product_id` ASC) VISIBLE,
                                                   CONSTRAINT `fk_cart_items_carts1`
                                                       FOREIGN KEY (`cart_id`)
                                                           REFERENCES `nhn_academy_46`.`carts` (`cart_id`)
                                                           ON DELETE CASCADE
                                                           ON UPDATE NO ACTION,
                                                   CONSTRAINT `fk_cart_items_products1`
                                                       FOREIGN KEY (`product_id`)
                                                           REFERENCES `nhn_academy_46`.`products` (`product_id`)
                                                           ON DELETE NO ACTION
                                                           ON UPDATE NO ACTION)
    ENGINE = InnoDB
    DEFAULT CHARACTER SET = utf8mb4
    COLLATE = utf8mb4_0900_ai_ci
    COMMENT = '상세 장바구니';


-- -----------------------------------------------------
-- Table `nhn_academy_46`.`product_categories`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `nhn_academy_46`.`product_categories` (
                                                           `product_category_id` INT NOT NULL AUTO_INCREMENT COMMENT '상품 카테고리 번호',
                                                           `category_id` INT NOT NULL COMMENT '카테고리 번호',
                                                           `product_id` INT NOT NULL COMMENT '상품 번호',
                                                           PRIMARY KEY (`product_category_id`),
                                                           INDEX `fk_product_categories_products1_idx` (`product_id` ASC) VISIBLE,
                                                           INDEX `fk_product_categories_categories1_idx` (`category_id` ASC) VISIBLE,
                                                           UNIQUE INDEX `category_id_UNIQUE` (`category_id` ASC) VISIBLE,
                                                           UNIQUE INDEX `product_id_UNIQUE` (`product_id` ASC) VISIBLE,
                                                           CONSTRAINT `fk_product_categories_products1`
                                                               FOREIGN KEY (`product_id`)
                                                                   REFERENCES `nhn_academy_46`.`products` (`product_id`)
                                                                   ON DELETE NO ACTION
                                                                   ON UPDATE NO ACTION,
                                                           CONSTRAINT `fk_product_categories_categories1`
                                                               FOREIGN KEY (`category_id`)
                                                                   REFERENCES `nhn_academy_46`.`categories` (`category_id`)
                                                                   ON DELETE NO ACTION
                                                                   ON UPDATE NO ACTION)
    ENGINE = InnoDB
    COMMENT = '상품 카테고리';


SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;

show tables;

ALTER TABLE `nhn_academy_46`.`users`
    MODIFY `created_at` DATETIME(6) NOT NULL COMMENT '가입 일자',
    MODIFY `latest_login_at` DATETIME(6) NULL DEFAULT NULL;

ALTER TABLE `nhn_academy_46`.`orders`
    MODIFY `created_at` DATETIME(6) NOT NULL COMMENT '주문일자';

ALTER TABLE `nhn_academy_46`.`products`
    MODIFY `created_at` DATETIME(6) NOT NULL COMMENT '등록일자';

ALTER TABLE `nhn_academy_46`.`point_histories`
    MODIFY `created_at` DATETIME(6) NOT NULL COMMENT '일자';

ALTER TABLE `nhn_academy_46`.`carts`
    MODIFY `created_at` DATETIME(6) NOT NULL COMMENT '생성일자';

ALTER TABLE `nhn_academy_46`.`cart_items`
    MODIFY `created_at` DATETIME(6) NOT NULL COMMENT '담은일자';


ALTER TABLE `nhn_academy_46`.`point_histories`
    MODIFY `order_id` int default NULL COMMENT '주문번호';

alter table 'nhn_academy_46'.'products' add column 'is_deleted' boolean not null default 0 comment '삭제여부 0: 정상, 1: 삭제';

create table `nhn_academy_46`.`point_policy` (
    point_policy_id int not null auto_increment comment '포인트 정책 아이디',
    point_rate double not null comment '포인트 적립률',
    primary key (`point_policy_id`),
    check (0 < `point_rate`),
    check ( `point_rate` < 100 )
)
    ENGINE = InnoDB
    DEFAULT CHARACTER SET = utf8mb4
    COLLATE = utf8mb4_0900_ai_ci
    COMMENT = '포인트 정책';

ALTER TABLE nhn_academy_46.product_categories
    DROP INDEX product_id_UNIQUE;

ALTER TABLE nhn_academy_46.product_categories
    ADD UNIQUE KEY unique_product_category (product_id, category_id);

insert into nhn_academy_46.point_policy (point_rate) values (10);

select * from point_policy;

select * from users;

select * from point_policy;

ALTER TABLE nhn_academy_46.products
    MODIFY COLUMN thumbnail VARCHAR(500);


ALTER TABLE nhn_academy_46.product_images
    MODIFY COLUMN image_url VARCHAR(500);

select * from point_histories;

select * from users;

select * from product_images;

delete from categories where category_id = 2;

select * from products;

select * from product_categories;

select * from categories;

delete from product_categories where category_id = 2;

ALTER TABLE nhn_academy_46.product_categories
    DROP INDEX category_id_UNIQUE;

select * from orders order by created_at desc;

select * from point_histories order by created_at;


