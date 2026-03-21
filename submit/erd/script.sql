create table categories
(
    category_id int auto_increment comment '카테고리 아이디'
        primary key,
    name        varchar(100)      not null comment '카테고리명',
    is_deleted  tinyint default 0 not null
)
    comment '카테고리';

create table point_policy
(
    point_policy_id int auto_increment comment '포인트 정책 아이디'
        primary key,
    point_rate      double not null comment '포인트 적립률',
    check (0 < `point_rate`),
    check (`point_rate` < 100)
)
    comment '포인트 정책';

create table products
(
    product_id   int auto_increment
        primary key,
    product_name varchar(45)          not null comment '상품명',
    description  text                 null comment '상품설명',
    price        int                  not null comment '가격',
    thumbnail    varchar(500)         null,
    stock        int        default 0 not null comment '재고',
    created_at   datetime(6)          not null comment '등록일자',
    vendor       varchar(100)         not null,
    is_deleted   tinyint(1) default 0 not null
)
    comment '상품';

create table product_categories
(
    product_category_id int auto_increment comment '상품 카테고리 번호'
        primary key,
    category_id         int not null comment '카테고리 번호',
    product_id          int not null comment '상품 번호',
    constraint unique_product_category
        unique (product_id, category_id),
    constraint fk_product_categories_categories1
        foreign key (category_id) references categories (category_id),
    constraint fk_product_categories_products1
        foreign key (product_id) references products (product_id)
)
    comment '상품 카테고리';

create index fk_product_categories_categories1_idx
    on product_categories (category_id);

create index fk_product_categories_products1_idx
    on product_categories (product_id);

create table product_images
(
    image_id   int auto_increment comment '이미지번호'
        primary key,
    product_id int               not null comment '상품번호',
    image_url  varchar(500)      null,
    is_deleted tinyint default 0 not null,
    constraint fk_product_images_products1
        foreign key (product_id) references products (product_id)
)
    comment '상품이미지';

create index fk_product_images_products1_idx
    on product_images (product_id);

create table users
(
    user_id         varchar(50)       not null comment '아이디'
        primary key,
    user_name       varchar(50)       not null comment '이름',
    user_password   varchar(200)      not null comment 'mysql password 사용',
    user_birth      varchar(8)        not null comment '생년월일 : 19840503',
    user_auth       varchar(10)       not null comment '권한: ROLE_ADMIN,ROLE_USER',
    user_point      int               not null comment 'default : 1000000',
    created_at      datetime(6)       not null comment '가입 일자',
    latest_login_at datetime(6)       null,
    is_deleted      tinyint default 0 not null
)
    comment '회원';

create table addresses
(
    address_id int auto_increment comment '주소번호'
        primary key,
    user_id    varchar(50)  not null comment '아이디',
    address    varchar(200) not null comment '주소',
    constraint fk_addresses_users1
        foreign key (user_id) references users (user_id)
)
    comment '주소';

create index fk_addresses_users1_idx
    on addresses (user_id);

create table carts
(
    cart_id    int auto_increment comment '장바구니 번호'
        primary key,
    user_id    varchar(50) not null,
    created_at datetime(6) not null comment '생성일자',
    constraint user_id_UNIQUE
        unique (user_id),
    constraint fk_carts_users1
        foreign key (user_id) references users (user_id)
)
    comment '장바구니';

create table cart_items
(
    cart_item_id int auto_increment comment '장바구니아이템 번호'
        primary key,
    cart_id      int           not null comment '장바구니 번호',
    product_id   int           not null comment '상품번호',
    quantity     int default 1 not null comment '수량',
    created_at   datetime(6)   not null comment '담은일자',
    constraint fk_cart_items_carts1
        foreign key (cart_id) references carts (cart_id)
            on delete cascade,
    constraint fk_cart_items_products1
        foreign key (product_id) references products (product_id)
)
    comment '상세 장바구니';

create index fk_cart_items_carts1_idx
    on cart_items (cart_id);

create index fk_cart_items_products1_idx
    on cart_items (product_id);

create index fk_carts_users1_idx
    on carts (user_id);

create table orders
(
    order_id         int auto_increment comment '주문번호'
        primary key,
    user_id          varchar(50)                                                                  not null,
    total_price      int                                                                          not null comment '총 주문금액',
    point_used       int                                                      default 0           not null comment '사용 포인트',
    point_earned     int                                                      default 0           not null comment '적립 포인트',
    created_at       datetime(6)                                                                  not null comment '주문일자',
    status           enum ('CONFIRMED', 'SHIPPING', 'DELIVERED', 'CANCELLED') default 'CONFIRMED' not null,
    delivery_address varchar(200)                                                                 not null comment '주문 시점 배송지 스냅샷',
    constraint fk_orders_users
        foreign key (user_id) references users (user_id)
)
    comment '주문';

create table order_items
(
    order_item_id int auto_increment comment '주문상세번호'
        primary key,
    product_id    int not null comment '상품번호',
    order_id      int not null,
    quantity      int not null comment '수량',
    price         int not null comment '상품단가',
    constraint fk_order_items_orders1
        foreign key (order_id) references orders (order_id),
    constraint fk_order_items_products1
        foreign key (product_id) references products (product_id)
)
    comment '주문상세';

create index fk_order_items_orders1_idx
    on order_items (order_id);

create index fk_order_items_products1_idx
    on order_items (product_id);

create index fk_orders_users_idx
    on orders (user_id);

create table point_histories
(
    point_history_id int auto_increment
        primary key,
    user_id          varchar(50)  not null comment '아이디',
    order_id         int          null comment '주문번호',
    point            int          not null comment '포인트(양수: 적립, 음수: 사용)',
    description      varchar(100) not null comment '적립/사용 사유',
    created_at       datetime(6)  not null comment '일자',
    constraint fk_point_histories_orders1
        foreign key (order_id) references orders (order_id),
    constraint fk_point_histories_users1
        foreign key (user_id) references users (user_id)
)
    comment '포인트 내역';

create index fk_point_histories_orders1_idx
    on point_histories (order_id);

create index fk_point_histories_users1_idx
    on point_histories (user_id);

