-- ============================================================
-- PawMart - cau truc database (H2 / MySQL)
-- Chay tu dong khi Tomcat khoi dong (DatabaseInitializer).
-- Cac cot moi them cho tinh nang port tu DACS2 duoc liet ke o cuoi file.
-- ============================================================

CREATE TABLE IF NOT EXISTS categories (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    pet_type VARCHAR(10) NOT NULL DEFAULT 'ALL',
    icon VARCHAR(20),
    sort_order INT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS products (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    price INT NOT NULL,
    sale_price INT,
    stock INT NOT NULL DEFAULT 0,
    image VARCHAR(255),
    brand VARCHAR(100),
    pet_type VARCHAR(10) NOT NULL DEFAULT 'ALL',
    category_id INT NOT NULL,
    featured BOOLEAN NOT NULL DEFAULT FALSE,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    sold_count INT NOT NULL DEFAULT 0,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_products_category FOREIGN KEY (category_id) REFERENCES categories(id)
);

CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    role VARCHAR(20) NOT NULL DEFAULT 'CUSTOMER',
    points INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS orders (
    id INT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(30) NOT NULL UNIQUE,
    user_id INT NOT NULL,
    receiver_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    address VARCHAR(255) NOT NULL,
    note VARCHAR(255),
    subtotal INT NOT NULL,
    shipping_fee INT NOT NULL DEFAULT 0,
    voucher_code VARCHAR(30),
    discount_amount INT NOT NULL DEFAULT 0,
    points_used INT NOT NULL DEFAULT 0,
    total INT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    payment_method VARCHAR(20) NOT NULL DEFAULT 'COD',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS vouchers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(200),
    discount_type VARCHAR(20) NOT NULL DEFAULT 'PERCENT',
    discount_percent INT NOT NULL DEFAULT 0,
    discount_value INT NOT NULL DEFAULT 0,
    min_order INT NOT NULL DEFAULT 0,
    start_date DATE,
    expiry_date DATE,
    max_discount_amount INT,
    usage_limit INT,
    max_uses_per_customer INT,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS order_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    product_id INT,
    product_name VARCHAR(200) NOT NULL,
    unit_price INT NOT NULL,
    quantity INT NOT NULL,
    CONSTRAINT fk_items_order FOREIGN KEY (order_id) REFERENCES orders(id)
);

-- So dia chi giao hang cua khach (port tu DACS2.CustomerAddresses)
CREATE TABLE IF NOT EXISTS user_addresses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    receiver_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    address VARCHAR(255) NOT NULL,
    is_default BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_addresses_user FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Lich su thanh toan (port tu DACS2.Payments)
CREATE TABLE IF NOT EXISTS payments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    order_code VARCHAR(30) NOT NULL,
    payment_method VARCHAR(20) NOT NULL,
    amount INT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    paid_at TIMESTAMP,
    confirmed_by_id INT,
    confirmed_by VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_payments_order FOREIGN KEY (order_id) REFERENCES orders(id)
);

-- Ghi chu noi bo cua admin cho tung don hang (port tu DACS2.OrderAdminNotes)
CREATE TABLE IF NOT EXISTS order_admin_notes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    admin_id INT,
    admin_name VARCHAR(100) NOT NULL,
    content VARCHAR(2000) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notes_order FOREIGN KEY (order_id) REFERENCES orders(id)
);

-- Lich su xoa mem san pham (port tu DACS2.GoodsDeleteAudit)
CREATE TABLE IF NOT EXISTS product_delete_audit (
    id INT AUTO_INCREMENT PRIMARY KEY,
    product_id INT NOT NULL,
    product_name VARCHAR(200) NOT NULL,
    admin_id INT,
    admin_name VARCHAR(100) NOT NULL,
    details VARCHAR(2000),
    deleted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
