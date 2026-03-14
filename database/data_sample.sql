INSERT INTO roles (name, description) VALUES
('ADMIN',    'Quản trị viên toàn hệ thống'),
('STAFF',    'Nhân viên quản lý đơn hàng, sản phẩm'),
('CUSTOMER', 'Khách hàng đã đăng ký'),
('GUEST',    'Khách vãng lai chưa đăng nhập');

INSERT INTO categories (name, slug) VALUES
('Laptop Gaming',     'gaming'),
('Laptop Văn Phòng',  'van-phong'),
('Laptop Đồ Họa',     'do-hoa'),
('Laptop Sinh Viên',  'sinh-vien'),
('Laptop Doanh Nhân', 'doanh-nhan');

INSERT INTO brands (name, slug) VALUES
('Dell', 'dell'), ('HP', 'hp'), ('Asus', 'asus'),
('Lenovo', 'lenovo'), ('Acer', 'acer'), ('MSI', 'msi'),
('Apple', 'apple'), ('LG', 'lg');

INSERT INTO option_types (name, display_name, sort_order) VALUES
('CPU',         'Bộ vi xử lý',      1),
('RAM',         'Dung lượng RAM',   2),
('Storage',     'Ổ cứng',           3),
('Screen Size', 'Kích thước màn',   4),
('Color',       'Màu sắc',          5);

-- OptionValues
INSERT INTO option_values (option_type_id, value, display_order) VALUES
-- CPU (id=1)
(1, 'Intel Core i5-13500H', 1),
(1, 'Intel Core i7-13700H', 2),
(1, 'Intel Core i9-13900H', 3),
(1, 'AMD Ryzen 5 7535HS',   4),
(1, 'AMD Ryzen 7 7745HX',   5),
-- RAM (id=2)
(2, '8GB',  1),
(2, '16GB', 2),
(2, '32GB', 3),
(2, '64GB', 4),
-- Storage (id=3)
(3, '256GB SSD', 1),
(3, '512GB SSD', 2),
(3, '1TB SSD',   3),
(3, '2TB SSD',   4),
-- Screen Size (id=4)
(4, '13.3 inch', 1),
(4, '14 inch',   2),
(4, '15.6 inch', 3),
(4, '16 inch',   4),
(4, '17.3 inch', 5),
-- Color (id=5)
(5, 'Silver', 1),
(5, 'Black',  2),
(5, 'White',  3),
(5, 'Blue',   4),
(5, 'Gold',   5);

-- Tạo user admin (password: admin123)
INSERT INTO users (email, password_hash, full_name, role_id, auth_provider, is_active)
VALUES (
    'admin@laptopstore.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lkjO',
    'Admin',
    1,
    'LOCAL',
    1
);

-- Thêm Laptops
INSERT INTO laptops (name, slug, brand_id, category_id, base_price, thumbnail, description, panel_type, os, weight, is_touchscreen, is_active) VALUES
(
    'MacBook Pro 14 M3',
    'macbook-pro-14-m3',
    (SELECT id FROM brands WHERE slug='apple'),
    (SELECT id FROM categories WHERE slug='do-hoa'),
    49990000,
    'https://store.storeimages.cdn-apple.com/4982/as-images.apple.com/is/mbp14-spacegray-select-202310',
    'MacBook Pro 14 inch với chip M3 mạnh mẽ, màn hình Liquid Retina XDR sắc nét.',
    'Liquid Retina XDR', 'macOS Sonoma', 1.55, 0, 1
),
(
    'Asus ROG Strix G16',
    'asus-rog-strix-g16',
    (SELECT id FROM brands WHERE slug='asus'),
    (SELECT id FROM categories WHERE slug='gaming'),
    35990000,
    'https://dlcdnwebimgs.asus.com/gain/B14BC6BB-3F44-4BBC-B7A8-3D65E7E33E1C',
    'Laptop gaming cao cấp với RTX 4060, màn hình 165Hz cho trải nghiệm gaming mượt mà.',
    'IPS 165Hz', 'Windows 11 Home', 2.30, 0, 1
),
(
    'Lenovo ThinkPad X1 Carbon',
    'lenovo-thinkpad-x1-carbon',
    (SELECT id FROM brands WHERE slug='lenovo'),
    (SELECT id FROM categories WHERE slug='van-phong'),
    38990000,
    'https://p3-ofp.static.pub/ShareResource/na/subseries/hero/lenovo-laptop-thinkpad-x1-carbon-gen-11',
    'Laptop doanh nhân siêu nhẹ, bàn phím tuyệt vời, pin trâu, bảo mật tốt.',
    'IPS', 'Windows 11 Pro', 1.12, 0, 1
),
(
    'HP Spectre x360 14',
    'hp-spectre-x360-14',
    (SELECT id FROM brands WHERE slug='hp'),
    (SELECT id FROM categories WHERE slug='sinh-vien'),
    32990000,
    'https://ssl-product-images.www8-hp.com/digmedialib/prodimg/knowledgebase/c08227492.png',
    'Laptop 2-in-1 cao cấp, màn hình OLED cảm ứng, thiết kế sang trọng.',
    'OLED', 'Windows 11 Home', 1.36, 1, 1
);

-- Thêm Variants cho MacBook Pro 14 M3
INSERT INTO laptop_variants (laptop_id, sku, price, sale_price, stock, is_active) VALUES
((SELECT id FROM laptops WHERE slug='macbook-pro-14-m3'), 'MBP14-M3-8-512-SILVER',  49990000, NULL,     8,  1),
((SELECT id FROM laptops WHERE slug='macbook-pro-14-m3'), 'MBP14-M3-16-1TB-SILVER', 62990000, NULL,     5,  1),
((SELECT id FROM laptops WHERE slug='macbook-pro-14-m3'), 'MBP14-M3-8-512-BLACK',   49990000, NULL,     6,  1);

-- Thêm Variants cho Asus ROG Strix G16
INSERT INTO laptop_variants (laptop_id, sku, price, sale_price, stock, is_active) VALUES
((SELECT id FROM laptops WHERE slug='asus-rog-strix-g16'), 'ROG-G16-I7-16-512-BLACK', 35990000, 33990000, 10, 1),
((SELECT id FROM laptops WHERE slug='asus-rog-strix-g16'), 'ROG-G16-I9-32-1TB-BLACK', 45990000, 42990000, 5,  1),
((SELECT id FROM laptops WHERE slug='asus-rog-strix-g16'), 'ROG-G16-I7-16-512-GREY',  35990000, 33990000, 7,  1);

-- Thêm Variants cho ThinkPad X1 Carbon
INSERT INTO laptop_variants (laptop_id, sku, price, sale_price, stock, is_active) VALUES
((SELECT id FROM laptops WHERE slug='lenovo-thinkpad-x1-carbon'), 'X1C-I5-16-512-BLACK', 38990000, NULL,     12, 1),
((SELECT id FROM laptops WHERE slug='lenovo-thinkpad-x1-carbon'), 'X1C-I7-32-1TB-BLACK', 52990000, 49990000, 6,  1);

-- Thêm Variants cho HP Spectre x360
INSERT INTO laptop_variants (laptop_id, sku, price, sale_price, stock, is_active) VALUES
((SELECT id FROM laptops WHERE slug='hp-spectre-x360-14'), 'SPECTRE-I5-16-512-SILVER', 32990000, 30990000, 8, 1),
((SELECT id FROM laptops WHERE slug='hp-spectre-x360-14'), 'SPECTRE-I7-16-1TB-BLACK',  38990000, 35990000, 5, 1);

-- Gán OptionValues cho Variants (dùng id từ bảng option_values của bạn)
-- MacBook Pro M3 8GB 512GB Silver
INSERT INTO variant_option_values (variant_id, option_value_id)
SELECT v.id, ov.id FROM laptop_variants v, option_values ov
WHERE v.sku = 'MBP14-M3-8-512-SILVER'
AND ov.value IN ('8GB', '512GB SSD', '13.3 inch', 'Silver');

-- MacBook Pro M3 16GB 1TB Silver
INSERT INTO variant_option_values (variant_id, option_value_id)
SELECT v.id, ov.id FROM laptop_variants v, option_values ov
WHERE v.sku = 'MBP14-M3-16-1TB-SILVER'
AND ov.value IN ('16GB', '1TB SSD', '13.3 inch', 'Silver');

-- ROG Strix i7 16GB 512GB Black
INSERT INTO variant_option_values (variant_id, option_value_id)
SELECT v.id, ov.id FROM laptop_variants v, option_values ov
WHERE v.sku = 'ROG-G16-I7-16-512-BLACK'
AND ov.value IN ('Intel Core i7-13700H', '16GB', '512GB SSD', '16 inch', 'Black');

-- ROG Strix i9 32GB 1TB Black
INSERT INTO variant_option_values (variant_id, option_value_id)
SELECT v.id, ov.id FROM laptop_variants v, option_values ov
WHERE v.sku = 'ROG-G16-I9-32-1TB-BLACK'
AND ov.value IN ('Intel Core i9-13900H', '32GB', '1TB SSD', '16 inch', 'Black');

-- ThinkPad i5 16GB 512GB Black
INSERT INTO variant_option_values (variant_id, option_value_id)
SELECT v.id, ov.id FROM laptop_variants v, option_values ov
WHERE v.sku = 'X1C-I5-16-512-BLACK'
AND ov.value IN ('Intel Core i5-13500H', '16GB', '512GB SSD', '14 inch', 'Black');

-- ThinkPad i7 32GB 1TB Black
INSERT INTO variant_option_values (variant_id, option_value_id)
SELECT v.id, ov.id FROM laptop_variants v, option_values ov
WHERE v.sku = 'X1C-I7-32-1TB-BLACK'
AND ov.value IN ('Intel Core i7-13700H', '32GB', '1TB SSD', '14 inch', 'Black');

-- HP Spectre i5 16GB 512GB Silver
INSERT INTO variant_option_values (variant_id, option_value_id)
SELECT v.id, ov.id FROM laptop_variants v, option_values ov
WHERE v.sku = 'SPECTRE-I5-16-512-SILVER'
AND ov.value IN ('Intel Core i5-13500H', '16GB', '512GB SSD', '14 inch', 'Silver');

-- HP Spectre i7 16GB 1TB Black
INSERT INTO variant_option_values (variant_id, option_value_id)
SELECT v.id, ov.id FROM laptop_variants v, option_values ov
WHERE v.sku = 'SPECTRE-I7-16-1TB-BLACK'
AND ov.value IN ('Intel Core i7-13700H', '16GB', '1TB SSD', '14 inch', 'Black');

-- Dữ liệu mẫu
INSERT INTO coupons (code, description, discount_type, discount_value, max_discount, min_order_amount, usage_limit, start_date, end_date) VALUES
('WELCOME10',  'Giảm 10% cho đơn hàng đầu tiên',   'PERCENT', 10,      500000,  0,        100, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY)),
('SALE200K',   'Giảm 200.000đ cho đơn từ 5 triệu',  'FIXED',   200000,  NULL,    5000000,  50,  NOW(), DATE_ADD(NOW(), INTERVAL 15 DAY)),
('SUMMER30',   'Giảm 30% mùa hè, tối đa 1 triệu',   'PERCENT', 30,      1000000, 2000000,  NULL, NOW(), DATE_ADD(NOW(), INTERVAL 60 DAY));
