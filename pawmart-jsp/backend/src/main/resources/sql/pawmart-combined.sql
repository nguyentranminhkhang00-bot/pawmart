-- ============================================================
-- PawMart - cau truc database + du lieu mau (SQL Server)
-- File ket hop: schema.sql + seed.sql
-- ============================================================

-- ========== SCHEMA ==========

CREATE TABLE IF NOT EXISTS categories (
    id INT IDENTITY(1,1) PRIMARY KEY,
    name NVARCHAR(100) NOT NULL,
    pet_type NVARCHAR(10) NOT NULL DEFAULT 'ALL',
    icon NVARCHAR(20),
    sort_order INT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS products (
    id INT IDENTITY(1,1) PRIMARY KEY,
    name NVARCHAR(200) NOT NULL,
    description NVARCHAR(MAX),
    price INT NOT NULL,
    sale_price INT NULL,
    stock INT NOT NULL DEFAULT 0,
    image NVARCHAR(255),
    brand NVARCHAR(100),
    pet_type NVARCHAR(10) NOT NULL DEFAULT 'ALL',
    category_id INT NOT NULL,
    featured BIT NOT NULL DEFAULT 0,
    active BIT NOT NULL DEFAULT 1,
    sold_count INT NOT NULL DEFAULT 0,
    deleted BIT NOT NULL DEFAULT 0,
    created_at DATETIME2 DEFAULT SYSDATETIME(),
    CONSTRAINT fk_products_category FOREIGN KEY (category_id) REFERENCES categories(id)
);

CREATE TABLE IF NOT EXISTS users (
    id INT IDENTITY(1,1) PRIMARY KEY,
    full_name NVARCHAR(100) NOT NULL,
    email NVARCHAR(150) NOT NULL UNIQUE,
    password_hash NVARCHAR(100) NOT NULL,
    phone NVARCHAR(20),
    role NVARCHAR(20) NOT NULL DEFAULT 'CUSTOMER',
    points INT NOT NULL DEFAULT 0,
    created_at DATETIME2 DEFAULT SYSDATETIME()
);

CREATE TABLE IF NOT EXISTS orders (
    id INT IDENTITY(1,1) PRIMARY KEY,
    code NVARCHAR(30) NOT NULL UNIQUE,
    user_id INT NOT NULL,
    receiver_name NVARCHAR(100) NOT NULL,
    phone NVARCHAR(20) NOT NULL,
    address NVARCHAR(255) NOT NULL,
    note NVARCHAR(255),
    subtotal INT NOT NULL,
    shipping_fee INT NOT NULL DEFAULT 0,
    voucher_code NVARCHAR(30),
    discount_amount INT NOT NULL DEFAULT 0,
    points_used INT NOT NULL DEFAULT 0,
    total INT NOT NULL,
    status NVARCHAR(20) NOT NULL DEFAULT 'PENDING',
    payment_method NVARCHAR(20) NOT NULL DEFAULT 'COD',
    created_at DATETIME2 DEFAULT SYSDATETIME(),
    updated_at DATETIME2 DEFAULT SYSDATETIME(),
    CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS vouchers (
    id INT IDENTITY(1,1) PRIMARY KEY,
    code NVARCHAR(30) NOT NULL UNIQUE,
    name NVARCHAR(200),
    discount_type NVARCHAR(20) NOT NULL DEFAULT 'PERCENT',
    discount_percent INT NOT NULL DEFAULT 0,
    discount_value INT NOT NULL DEFAULT 0,
    min_order INT NOT NULL DEFAULT 0,
    start_date DATE,
    expiry_date DATE,
    max_discount_amount INT,
    usage_limit INT,
    max_uses_per_customer INT,
    active BIT NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS order_items (
    id INT IDENTITY(1,1) PRIMARY KEY,
    order_id INT NOT NULL,
    product_id INT,
    product_name NVARCHAR(200) NOT NULL,
    unit_price INT NOT NULL,
    quantity INT NOT NULL,
    CONSTRAINT fk_items_order FOREIGN KEY (order_id) REFERENCES orders(id)
);

-- So dia chi giao hang cua khach (port tu DACS2.CustomerAddresses)
CREATE TABLE IF NOT EXISTS user_addresses (
    id INT IDENTITY(1,1) PRIMARY KEY,
    user_id INT NOT NULL,
    receiver_name NVARCHAR(100) NOT NULL,
    phone NVARCHAR(20) NOT NULL,
    address NVARCHAR(255) NOT NULL,
    is_default BIT NOT NULL DEFAULT 0,
    created_at DATETIME2 DEFAULT SYSDATETIME(),
    CONSTRAINT fk_addresses_user FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Lich su thanh toan (port tu DACS2.Payments)
CREATE TABLE IF NOT EXISTS payments (
    id INT IDENTITY(1,1) PRIMARY KEY,
    order_id INT NOT NULL,
    order_code NVARCHAR(30) NOT NULL,
    payment_method NVARCHAR(20) NOT NULL,
    amount INT NOT NULL,
    status NVARCHAR(20) NOT NULL DEFAULT 'PENDING',
    paid_at DATETIME2,
    confirmed_by_id INT,
    confirmed_by NVARCHAR(100),
    created_at DATETIME2 DEFAULT SYSDATETIME(),
    CONSTRAINT fk_payments_order FOREIGN KEY (order_id) REFERENCES orders(id)
);

-- Ghi chu noi bo cua admin cho tung don hang (port tu DACS2.OrderAdminNotes)
CREATE TABLE IF NOT EXISTS order_admin_notes (
    id INT IDENTITY(1,1) PRIMARY KEY,
    order_id INT NOT NULL,
    admin_id INT,
    admin_name NVARCHAR(100) NOT NULL,
    content NVARCHAR(2000) NOT NULL,
    created_at DATETIME2 DEFAULT SYSDATETIME(),
    CONSTRAINT fk_notes_order FOREIGN KEY (order_id) REFERENCES orders(id)
);

-- Lich su xoa mem san pham (port tu DACS2.GoodsDeleteAudit)
CREATE TABLE IF NOT EXISTS product_delete_audit (
    id INT IDENTITY(1,1) PRIMARY KEY,
    product_id INT NOT NULL,
    product_name NVARCHAR(200) NOT NULL,
    admin_id INT,
    admin_name NVARCHAR(100) NOT NULL,
    details NVARCHAR(2000),
    deleted_at DATETIME2 DEFAULT SYSDATETIME()
);

-- ========== SEED DATA ==========

INSERT INTO categories (name, pet_type, icon, sort_order) VALUES
('Hạt cho mèo', 'CAT', '🌾', 1),
('Pate & thức ăn ướt cho mèo', 'CAT', '🥫', 2),
('Hạt cho chó', 'DOG', '🦴', 3),
('Pate cho chó', 'DOG', '🍖', 4),
('Đồ chơi & phụ kiện', 'ALL', '🎾', 5),
('Chăm sóc & vệ sinh', 'ALL', '🧴', 6);

INSERT INTO products (name, description, price, sale_price, stock, image, brand, pet_type, category_id, featured, active, sold_count) VALUES
('Hạt Whiskas Adult cho mèo 1.1kg', 'Thức ăn hạt cho mèo trưởng thành từ 1 tuổi, vị cá biển, bổ sung vitamin và khoáng chất giúp mèo khoẻ mạnh, lông mượt.', 165000, 145000, 120, '/images/products/p1.svg', 'Whiskas', 'CAT', 1, 1, 1, 2100),
('Hạt Royal Canin Kitten 2kg', 'Hạt cho mèo con 4-12 tháng tuổi, hạt nhỏ dễ nhai, giàu đạm và DHA giúp phát triển não bộ.', 420000, NULL, 45, '/images/products/p2.svg', 'Royal Canin', 'CAT', 1, 1, 1, 860),
('Hạt Me-O cho mèo trưởng thành 1.3kg', 'Hạt mèo vị cá ngừ, bổ sung taurine tốt cho mắt và tim, phù hợp mèo trên 1 tuổi.', 135000, 119000, 200, '/images/products/p3.svg', 'Me-O', 'CAT', 1, 0, 1, 1500),
('Pate Whiskas vị cá ngừ 80g', 'Pate mèo vị cá ngừ thơm ngon, độ ẩm cao giúp mèo dễ tiêu hoá và bổ sung nước mỗi ngày.', 18000, NULL, 500, '/images/products/p4.svg', 'Whiskas', 'CAT', 2, 0, 1, 3200),
('Pate Nekko sốt gravy 70g', 'Pate mèo dạng sốt gravy vị cá hồi, thơm ngon, hấp dẫn cả mèo kén ăn.', 12000, 10500, 420, '/images/products/p5.svg', 'Nekko', 'CAT', 2, 1, 1, 2311),
('Pate Ciao Churu vị gà 4 thanh', 'Snack kem mèo dạng tuýp, tiện lợi để huấn luyện hoặc bổ sung dinh dưỡng.', 45000, NULL, 150, '/images/products/p6.svg', 'Ciao', 'CAT', 2, 0, 1, 980),
('Hạt Pedigree cho chó trưởng thành 1.5kg', 'Hạt chó vị bò và rau củ, cân bằng dưỡng chất cho chó trưởng thành trên 1 tuổi.', 175000, 155000, 90, '/images/products/p7.svg', 'Pedigree', 'DOG', 3, 1, 1, 1200),
('Hạt Royal Canin Mini Adult 1kg', 'Hạt dành cho chó giống nhỏ, hạt nhỏ vừa miệng, hỗ trợ tiêu hoá và lông óng mượt.', 320000, NULL, 35, '/images/products/p8.svg', 'Royal Canin', 'DOG', 3, 0, 1, 640),
('Pate Pedigree vị bò 130g', 'Pate cho chó vị bò mềm mịn, thơm ngon, dùng kèm hạt hoặc ăn riêng.', 22000, NULL, 300, '/images/products/p9.svg', 'Pedigree', 'DOG', 4, 0, 1, 1700),
('Xương gặm cho chó vị sữa', 'Xương gặm dai giúp chó giải toả năng lượng, sạch răng miệng, an toàn cho hệ tiêu hoá.', 35000, 29000, 180, '/images/products/p10.svg', 'PawMart', 'DOG', 4, 0, 1, 540),
('Cần câu đồ chơi cho mèo', 'Cần câu lông vũ giúp mèo vận động, giảm stress và tăng gắn kết với chủ.', 45000, NULL, 220, '/images/products/p11.svg', 'PawMart', 'ALL', 5, 1, 1, 320),
('Bóng nhựa đồ chơi cho chó', 'Bóng nhựa đàn hồi, an toàn, phù hợp chó nhỏ và vừa chơi trong nhà.', 25000, NULL, 260, '/images/products/p12.svg', 'PawMart', 'ALL', 5, 0, 1, 410),
('Cát vệ sinh mèo đậu nành 6L', 'Cát đậu nành thân thiện môi trường, khử mùi tốt, vón nhanh, có thể xả bồn cầu.', 95000, 85000, 80, '/images/products/p13.svg', 'PawMart', 'ALL', 6, 1, 1, 760),
('Sữa tắm cho chó mèo 500ml', 'Sữa tắm chiết xuất thảo mộc, dịu nhẹ, làm sạch và khử mùi cho chó mèo.', 120000, NULL, 110, '/images/products/p14.svg', 'Anivet', 'ALL', 6, 0, 1, 230),
('Bát ăn inox chống trượt', 'Bát inox 2 lớp chống trượt, dễ vệ sinh, dung tích 400ml.', 65000, NULL, 140, '/images/products/p15.svg', 'PawMart', 'ALL', 5, 0, 1, 150),
('Dây dắt chó đi dạo', 'Dây dắt chắc chắn, khoá kim loại, dài 1.5m, phù hợp chó nhỏ và trung bình.', 89000, 79000, 95, '/images/products/p16.svg', 'PawMart', 'DOG', 5, 0, 1, 180);