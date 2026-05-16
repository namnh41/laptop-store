-- ============================================================
-- LAPTOP STORE - DATABASE V2 (có Product Variant)
-- Stack: Java Spring Boot + MySQL
-- ============================================================

CREATE DATABASE IF NOT EXISTS laptop_store CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE laptop_store;

-- ============================================================
-- 1. PHÂN QUYỀN (ROLES)
-- ============================================================

CREATE TABLE roles (
    id          INT PRIMARY KEY AUTO_INCREMENT,
    name        ENUM('ADMIN', 'STAFF', 'CUSTOMER', 'GUEST') NOT NULL UNIQUE,
    description VARCHAR(255)
);

-- ============================================================
-- 2. NGƯỜI DÙNG (USERS)
-- ============================================================

CREATE TABLE users (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    email           VARCHAR(255) NOT NULL UNIQUE,
    password_hash   VARCHAR(255),                    -- NULL nếu chỉ dùng OAuth
    full_name       VARCHAR(255),
    phone           VARCHAR(20),
    avatar_url      VARCHAR(500),
    role_id         INT NOT NULL DEFAULT 3,           -- Mặc định CUSTOMER
    is_active       BOOLEAN NOT NULL DEFAULT TRUE,

    -- Google OAuth
    google_id       VARCHAR(255) UNIQUE,
    auth_provider   ENUM('LOCAL', 'GOOGLE') NOT NULL DEFAULT 'LOCAL',

    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at      TIMESTAMP NULL,

    FOREIGN KEY (role_id) REFERENCES roles(id)
);

CREATE TABLE user_addresses (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id     BIGINT NOT NULL,
    full_name   VARCHAR(255) NOT NULL,
    phone       VARCHAR(20) NOT NULL,
    province    VARCHAR(100) NOT NULL,
    district    VARCHAR(100) NOT NULL,
    ward        VARCHAR(100) NOT NULL,
    address     VARCHAR(500) NOT NULL,
    is_default  BOOLEAN NOT NULL DEFAULT FALSE,

    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE refresh_tokens (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id     BIGINT NOT NULL,
    token       VARCHAR(500) NOT NULL UNIQUE,
    expired_at  TIMESTAMP NOT NULL,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ============================================================
-- 3. DANH MỤC & THƯƠNG HIỆU
-- ============================================================

CREATE TABLE categories (
    id          INT PRIMARY KEY AUTO_INCREMENT,
    name        VARCHAR(100) NOT NULL,
    slug        VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    image_url   VARCHAR(500),
    is_active   BOOLEAN NOT NULL DEFAULT TRUE,
    sort_order  INT DEFAULT 0
);


CREATE TABLE brands (
    id          INT PRIMARY KEY AUTO_INCREMENT,
    name        VARCHAR(100) NOT NULL UNIQUE,
    slug        VARCHAR(100) NOT NULL UNIQUE,
    logo_url    VARCHAR(500),
    is_active   BOOLEAN NOT NULL DEFAULT TRUE
);

-- ============================================================
-- 4. SẢN PHẨM LAPTOP (thông tin chung, không đổi theo variant)
-- ============================================================

CREATE TABLE laptops (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    brand_id        INT NOT NULL,
    category_id     INT NOT NULL,

    name            VARCHAR(255) NOT NULL,           -- "Dell XPS 15"
    slug            VARCHAR(255) NOT NULL UNIQUE,
    sku_prefix      VARCHAR(100),                    -- "DELL-XPS15"
    description     TEXT,

    -- Thông số CHUNG (không thay đổi theo variant)
    panel_type      VARCHAR(50),                     -- IPS, OLED, TN
    refresh_rate    INT,                             -- Hz: 60, 120, 144, 165
    is_touchscreen  BOOLEAN DEFAULT FALSE,
    gpu             VARCHAR(255),                    -- "NVIDIA RTX 4060 6GB"
    os              VARCHAR(100),                    -- "Windows 11 Home"
    weight          DECIMAL(4,2),                    -- kg

    -- Giá base để hiển thị "Từ X đồng" trên trang danh sách
    base_price      DECIMAL(15,2) NOT NULL,

    is_active       BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at      TIMESTAMP NULL,

    FOREIGN KEY (brand_id)    REFERENCES brands(id),
    FOREIGN KEY (category_id) REFERENCES categories(id)
);

-- Ảnh CHUNG của laptop (không phụ thuộc màu sắc)
CREATE TABLE laptop_images (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    laptop_id   BIGINT NOT NULL,
    image_url   VARCHAR(500) NOT NULL,
    alt_text    VARCHAR(255),
    sort_order  INT DEFAULT 0,

    FOREIGN KEY (laptop_id) REFERENCES laptops(id) ON DELETE CASCADE
);

-- ============================================================
-- 5. VARIANT 
-- ============================================================

CREATE TABLE laptop_variants (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    laptop_id       BIGINT NOT NULL,
    sku             VARCHAR(100) UNIQUE,             -- "DELL-XPS15-I7-16-512-SLV-156"

    -- Các thuộc tính có thể tùy chọn (ảnh hưởng giá & stock)
    cpu             VARCHAR(255) NOT NULL,            -- "Intel Core i7-13700H"
    ram             INT NOT NULL,                    -- GB: 8, 16, 32
    ram_type        VARCHAR(50),                     -- DDR4, DDR5
    storage         INT NOT NULL,                    -- GB: 256, 512, 1024
    storage_type    VARCHAR(50),                     -- SSD, NVMe
    color           VARCHAR(100) NOT NULL,           -- "Silver", "Black"
    color_hex       VARCHAR(7),                      -- "#C0C0C0" hiển thị ô màu trên UI
    screen_size     DECIMAL(4,1) NOT NULL,           -- 13.3, 14.0, 15.6

    -- Giá & tồn kho riêng cho từng variant
    price           DECIMAL(15,2) NOT NULL,
    sale_price      DECIMAL(15,2),                   -- NULL = không giảm giá
    stock           INT NOT NULL DEFAULT 0,

    is_active       BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (laptop_id) REFERENCES laptops(id) ON DELETE CASCADE
);

-- Ảnh RIÊNG theo màu sắc
-- VD: Silver có bộ ảnh riêng, Black có bộ ảnh riêng
CREATE TABLE variant_images (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    laptop_id   BIGINT NOT NULL,
    color       VARCHAR(100) NOT NULL,               -- khớp với laptop_variants.color
    image_url   VARCHAR(500) NOT NULL,
    alt_text    VARCHAR(255),
    sort_order  INT DEFAULT 0,

    FOREIGN KEY (laptop_id) REFERENCES laptops(id) ON DELETE CASCADE
);

-- ============================================================
-- 6. GIỎ HÀNG (CART)
--    cart_items trỏ vào variant thay vì laptop
-- ============================================================

CREATE TABLE carts (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id     BIGINT,                              -- NULL nếu là guest
    session_id  VARCHAR(255),                        -- dùng cho guest
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE cart_items (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    cart_id     BIGINT NOT NULL,
    variant_id  BIGINT NOT NULL,                     -- trỏ vào variant cụ thể
    quantity    INT NOT NULL DEFAULT 1,
    added_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    UNIQUE KEY uq_cart_variant (cart_id, variant_id),
    FOREIGN KEY (cart_id)    REFERENCES carts(id) ON DELETE CASCADE,
    FOREIGN KEY (variant_id) REFERENCES laptop_variants(id)
);

-- ============================================================
-- 7. ĐƠN HÀNG (ORDERS)
-- ============================================================

CREATE TABLE orders (
    id                  BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id             BIGINT,                      -- NULL nếu guest
    order_code          VARCHAR(50) NOT NULL UNIQUE, -- "ORD-20240224-0001"

    recipient_name      VARCHAR(255) NOT NULL,
    recipient_phone     VARCHAR(20) NOT NULL,
    shipping_address    TEXT NOT NULL,

    subtotal            DECIMAL(15,2) NOT NULL,
    shipping_fee        DECIMAL(15,2) DEFAULT 0,
    discount_amount     DECIMAL(15,2) DEFAULT 0,
    total               DECIMAL(15,2) NOT NULL,

    status              ENUM(
                            'PENDING',
                            'CONFIRMED',
                            'SHIPPING',
                            'DELIVERED',
                            'CANCELLED',
                            'RETURNED'
                        ) NOT NULL DEFAULT 'PENDING',

    payment_method      ENUM('COD', 'BANK_TRANSFER', 'VNPAY', 'MOMO') NOT NULL DEFAULT 'COD',
    payment_status      ENUM('UNPAID', 'PAID', 'REFUNDED') NOT NULL DEFAULT 'UNPAID',

    note                TEXT,
    cancelled_reason    TEXT,
    staff_id            BIGINT,

    created_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id)  REFERENCES users(id) ON DELETE SET NULL,
    FOREIGN KEY (staff_id) REFERENCES users(id) ON DELETE SET NULL
);

CREATE TABLE order_items (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id        BIGINT NOT NULL,
    variant_id      BIGINT NOT NULL,

    -- Snapshot tại thời điểm đặt hàng (tránh sai lệch khi giá thay đổi sau)
    laptop_name     VARCHAR(255) NOT NULL,           -- "Dell XPS 15"
    variant_info    VARCHAR(500) NOT NULL,           -- "i7 / 16GB DDR5 / 512GB NVMe / Silver / 15.6""
    unit_price      DECIMAL(15,2) NOT NULL,
    quantity        INT NOT NULL DEFAULT 1,
    subtotal        DECIMAL(15,2) NOT NULL,

    FOREIGN KEY (order_id)   REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (variant_id) REFERENCES laptop_variants(id)
);

-- ============================================================
-- 8. INDEX
-- ============================================================

CREATE INDEX idx_laptops_brand       ON laptops(brand_id);
CREATE INDEX idx_laptops_category    ON laptops(category_id);
CREATE INDEX idx_laptops_active      ON laptops(is_active, deleted_at);
CREATE INDEX idx_variants_laptop     ON laptop_variants(laptop_id);
CREATE INDEX idx_variants_price      ON laptop_variants(price);
CREATE INDEX idx_variants_stock      ON laptop_variants(stock);
CREATE INDEX idx_orders_user         ON orders(user_id);
CREATE INDEX idx_orders_status       ON orders(status);
CREATE INDEX idx_users_email         ON users(email);
CREATE INDEX idx_users_google        ON users(google_id);

-- tao lai table
-- Xóa theo thứ tự (tránh lỗi foreign key)
DROP TABLE IF EXISTS variant_option_values;
DROP TABLE IF EXISTS laptop_images;
DROP TABLE IF EXISTS cart_items;
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS laptop_variants;

-- Tạo lại laptop_variants theo schema V2
CREATE TABLE laptop_variants (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    laptop_id   BIGINT NOT NULL,
    sku         VARCHAR(100) NOT NULL UNIQUE,
    price       DECIMAL(15,2) NOT NULL,
    sale_price  DECIMAL(15,2),
    stock       INT NOT NULL DEFAULT 0,
    is_active   BOOLEAN NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (laptop_id) REFERENCES laptops(id) ON DELETE CASCADE
);

-- Tạo lại variant_option_values
CREATE TABLE variant_option_values (
    variant_id      BIGINT NOT NULL,
    option_value_id INT NOT NULL,
    PRIMARY KEY (variant_id, option_value_id),
    FOREIGN KEY (variant_id)      REFERENCES laptop_variants(id) ON DELETE CASCADE,
    FOREIGN KEY (option_value_id) REFERENCES option_values(id)
);

-- Tạo lại laptop_images
CREATE TABLE laptop_images (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    laptop_id   BIGINT NOT NULL,
    variant_id  BIGINT,
    image_url   VARCHAR(500) NOT NULL,
    alt_text    VARCHAR(255),
    sort_order  INT DEFAULT 0,
    FOREIGN KEY (laptop_id)  REFERENCES laptops(id) ON DELETE CASCADE,
    FOREIGN KEY (variant_id) REFERENCES laptop_variants(id) ON DELETE SET NULL
);

-- Tạo lại cart_items
CREATE TABLE cart_items (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    cart_id     BIGINT NOT NULL,
    variant_id  BIGINT NOT NULL,
    quantity    INT NOT NULL DEFAULT 1,
    added_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_cart_variant (cart_id, variant_id),
    FOREIGN KEY (cart_id)    REFERENCES carts(id) ON DELETE CASCADE,
    FOREIGN KEY (variant_id) REFERENCES laptop_variants(id)
);

-- Tạo lại order_items
CREATE TABLE order_items (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id        BIGINT NOT NULL,
    variant_id      BIGINT NOT NULL,
    laptop_name     VARCHAR(255) NOT NULL,
    variant_info    VARCHAR(500) NOT NULL,
    unit_price      DECIMAL(15,2) NOT NULL,
    quantity        INT NOT NULL DEFAULT 1,
    subtotal        DECIMAL(15,2) NOT NULL,
    FOREIGN KEY (order_id)   REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (variant_id) REFERENCES laptop_variants(id)
);

-- Index
CREATE INDEX idx_variants_laptop ON laptop_variants(laptop_id);
CREATE INDEX idx_variants_price  ON laptop_variants(price);
CREATE INDEX idx_variants_stock  ON laptop_variants(stock);

-- Sửa kiểu dữ liệu của thumbnail
ALTER TABLE laptops MODIFY COLUMN thumbnail LONGTEXT;

-- Tạo table coupons
CREATE TABLE IF NOT EXISTS coupons (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    code             VARCHAR(50)    NOT NULL UNIQUE,
    description      VARCHAR(255)   NOT NULL,
    discount_type    VARCHAR(10)    NOT NULL COMMENT 'PERCENT hoặc FIXED',
    discount_value   DECIMAL(15,2)  NOT NULL,
    max_discount     DECIMAL(15,2)  NULL COMMENT 'Giảm tối đa khi dùng %',
    min_order_amount DECIMAL(15,2)  NULL COMMENT 'Đơn hàng tối thiểu',
    usage_limit      INT            NULL COMMENT 'NULL = không giới hạn',
    used_count       INT            NOT NULL DEFAULT 0,
    start_date       DATETIME       NULL,
    end_date         DATETIME       NULL,
    is_active        TINYINT(1)     NOT NULL DEFAULT 1,
    created_at       DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Tạo table serialnumber
CREATE TABLE IF NOT EXISTS serial_numbers (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    variant_id      BIGINT         NOT NULL,
    serial_number   VARCHAR(100)   NOT NULL UNIQUE COMMENT 'Service tag / Serial number',
    import_price    DECIMAL(15,2)  NOT NULL COMMENT 'Giá nhập để tính doanh thu',
    status          VARCHAR(20)    NOT NULL DEFAULT 'AVAILABLE' COMMENT 'AVAILABLE / SOLD / DEFECTIVE / RETURNED',
    order_item_id   BIGINT         NULL COMMENT 'Đơn hàng đã bán (nếu có)',
    note            VARCHAR(255)   NULL,
    imported_at     DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    sold_at         DATETIME       NULL,
    CONSTRAINT fk_serial_variant    FOREIGN KEY (variant_id)    REFERENCES laptop_variants(id) ON DELETE CASCADE,
    CONSTRAINT fk_serial_orderitem  FOREIGN KEY (order_item_id) REFERENCES order_items(id)     ON DELETE SET NULL
);

-- Index tìm kiếm nhanh
CREATE INDEX idx_serial_variant  ON serial_numbers(variant_id);
CREATE INDEX idx_serial_status   ON serial_numbers(status);
CREATE INDEX idx_serial_number   ON serial_numbers(serial_number);

-- 1. Thêm expires_at vào orders
ALTER TABLE orders ADD COLUMN expires_at DATETIME NULL;

-- 2. Thêm hold_id vào serial_numbers (lock serial khi draft)
ALTER TABLE serial_numbers ADD COLUMN hold_id BIGINT NULL;

-- 3. Thêm CASH và DRAFT vào enum
ALTER TABLE orders MODIFY COLUMN payment_method ENUM('COD','CASH','BANK_TRANSFER','VNPAY','MOMO');
ALTER TABLE orders MODIFY COLUMN status ENUM('DRAFT','PENDING','CONFIRMED','SHIPPING','DELIVERED','CANCELLED','RETURNED','EXPIRED');

-- 4. Index để job scan nhanh
CREATE INDEX idx_orders_status_expires ON orders(status, expires_at);
CREATE INDEX idx_serial_hold ON serial_numbers(hold_id);

-- 1. Thêm expires_at vào orders
ALTER TABLE orders ADD COLUMN expires_at DATETIME NULL;

-- 2. Thêm hold_id vào serial_numbers (lock serial khi draft)
ALTER TABLE serial_numbers ADD COLUMN hold_id BIGINT NULL;

-- 3. Thêm CASH và DRAFT vào enum (nếu dùng VARCHAR thì không cần)
-- Kiểm tra kiểu cột trước:
-- SHOW COLUMNS FROM orders LIKE 'payment_method';
-- SHOW COLUMNS FROM orders LIKE 'status';

-- Nếu là VARCHAR thì không cần ALTER, chỉ cần thêm xử lý ở Java
-- Nếu là ENUM thì chạy:
-- ALTER TABLE orders MODIFY COLUMN payment_method ENUM('COD','CASH','BANK_TRANSFER','VNPAY','MOMO');
-- ALTER TABLE orders MODIFY COLUMN status ENUM('DRAFT','PENDING','CONFIRMED','SHIPPING','DELIVERED','CANCELLED','RETURNED','EXPIRED');

-- 4. Index để job scan nhanh
CREATE INDEX idx_orders_status_expires ON orders(status, expires_at);
CREATE INDEX idx_serial_hold ON serial_numbers(hold_id);

-- Fix email column: cho phép NULL (unique vẫn giữ nhưng nhiều NULL được phép)
ALTER TABLE users MODIFY COLUMN email VARCHAR(255) NULL;
-- 1. Thêm expires_at vào orders
ALTER TABLE orders ADD COLUMN expires_at DATETIME NULL;

-- 2. Thêm hold_id vào serial_numbers (lock serial khi draft)
ALTER TABLE serial_numbers ADD COLUMN hold_id BIGINT NULL;

-- 3. Thêm CASH và DRAFT vào enum (nếu dùng VARCHAR thì không cần)
-- Kiểm tra kiểu cột trước:
-- SHOW COLUMNS FROM orders LIKE 'payment_method';
-- SHOW COLUMNS FROM orders LIKE 'status';

-- Nếu là VARCHAR thì không cần ALTER, chỉ cần thêm xử lý ở Java
-- Nếu là ENUM thì chạy:
-- ALTER TABLE orders MODIFY COLUMN payment_method ENUM('COD','CASH','BANK_TRANSFER','VNPAY','MOMO');
-- ALTER TABLE orders MODIFY COLUMN status ENUM('DRAFT','PENDING','CONFIRMED','SHIPPING','DELIVERED','CANCELLED','RETURNED','EXPIRED');

-- 4. Index để job scan nhanh
CREATE INDEX idx_orders_status_expires ON orders(status, expires_at);
CREATE INDEX idx_serial_hold ON serial_numbers(hold_id);

-- Fix email column: cho phép NULL (nunique vẫn giữ nhưng nhiều NULL được phép)
ALTER TABLE users MODIFY COLUMN email VARCHAR(255) NULL;

-- Thêm cột channel vào orders
ALTER TABLE orders ADD COLUMN channel VARCHAR(10) NOT NULL DEFAULT 'ONLINE';

-- Cập nhật đơn POS cũ (có note 'Bán tại quầy')
UPDATE orders SET channel = 'POS' WHERE id > 0 AND note LIKE '%tại quầy%';
UPDATE orders SET channel = 'ONLINE' WHERE id > 0 AND channel IS NULL AND (note IS NULL OR note NOT LIKE '%tại quầy%');

-- 1. Thêm expires_at vào orders
ALTER TABLE orders ADD COLUMN expires_at DATETIME NULL;

-- 2. Thêm hold_id vào serial_numbers (lock serial khi draft)
ALTER TABLE serial_numbers ADD COLUMN hold_id BIGINT NULL;

-- 3. Thêm CASH và DRAFT vào enum (nếu dùng VARCHAR thì không cần)
-- Kiểm tra kiểu cột trước:
-- SHOW COLUMNS FROM orders LIKE 'payment_method';
-- SHOW COLUMNS FROM orders LIKE 'status';

-- Nếu là VARCHAR thì không cần ALTER, chỉ cần thêm xử lý ở Java
-- Nếu là ENUM thì chạy:
-- ALTER TABLE orders MODIFY COLUMN payment_method ENUM('COD','CASH','BANK_TRANSFER','VNPAY','MOMO');
-- ALTER TABLE orders MODIFY COLUMN status ENUM('DRAFT','PENDING','CONFIRMED','SHIPPING','DELIVERED','CANCELLED','RETURNED','EXPIRED');

-- 4. Index để job scan nhanh
CREATE INDEX idx_orders_status_expires ON orders(status, expires_at);
CREATE INDEX idx_serial_hold ON serial_numbers(hold_id);

-- Fix email column: cho phép NULL (unique vẫn giữ nhưng nhiều NULL được phép)
ALTER TABLE users MODIFY COLUMN email VARCHAR(255) NULL;

-- Thêm cột channel vào orders
ALTER TABLE orders ADD COLUMN channel VARCHAR(10) NOT NULL DEFAULT 'ONLINE';

-- Cập nhật đơn POS cũ (có note 'Bán tại quầy')
UPDATE orders SET channel = 'POS' WHERE id > 0 AND note LIKE '%tại quầy%';

-- Set channel = 'ONLINE' cho các đơn cũ chưa có channel
UPDATE orders SET channel = 'ONLINE' WHERE id > 0 AND channel IS NULL AND (note IS NULL OR note NOT LIKE '%tại quầy%');

-- Thêm cart_hold_expires_at vào serial_numbers
ALTER TABLE serial_numbers ADD COLUMN cart_hold_expires_at DATETIME NULL;

-- Mở rộng bảng coupons
ALTER TABLE coupons 
    ADD COLUMN coupon_type    VARCHAR(20)  NOT NULL DEFAULT 'GENERAL'
        COMMENT 'GENERAL / WELCOME / BIRTHDAY / BRAND / CATEGORY',
    ADD COLUMN brand_id       INT          NULL COMMENT 'Chỉ áp dụng cho thương hiệu này',
    ADD COLUMN category_id    INT          NULL COMMENT 'Chỉ áp dụng cho danh mục này',
    ADD COLUMN auto_issue     TINYINT(1)   NOT NULL DEFAULT 0
        COMMENT 'Tự động phát (mã chào mừng, sinh nhật)',
    ADD INDEX idx_coupon_type (coupon_type);

-- Bảng lưu mã đã phát cho từng user (WELCOME, BIRTHDAY)
CREATE TABLE IF NOT EXISTS user_coupons (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT       NOT NULL,
    coupon_id   BIGINT       NOT NULL,
    issued_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    used_at     DATETIME     NULL,
    is_used     TINYINT(1)   NOT NULL DEFAULT 0,
    UNIQUE KEY uq_user_coupon (user_id, coupon_id),
    FOREIGN KEY (user_id)   REFERENCES users(id),
    FOREIGN KEY (coupon_id) REFERENCES coupons(id)
);