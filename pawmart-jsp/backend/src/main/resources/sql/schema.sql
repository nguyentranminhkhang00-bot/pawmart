-- ============================================================
-- PawMart - cau truc database (H2 / SQL Server)
-- Chay tu dong khi Tomcat khoi dong (DatabaseInitializer).
-- Cac cot moi them cho tinh nang port tu DACS2 duoc liet ke o cuoi file.
-- ============================================================

-- Categories
CREATE TABLE IF NOT EXISTS categories (
    id INT IDENTITY(1,1) PRIMARY KEY,
    name NVARCHAR(100) NOT NULL,
    pet_type NVARCHAR(10) NOT NULL DEFAULT 'ALL',
    icon NVARCHAR(20),
    sort_order INT NOT NULL DEFAULT 0
);

-- Products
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

-- Users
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

-- Orders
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

-- Vouchers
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

-- Order Items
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
