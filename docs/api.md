# PawMart API

Base URL: `http://localhost:8080/api`

- JSON, UTF-8. Ngày giờ dạng ISO-8601 (`2026-12-14T13:11:00`).
- Endpoint cần đăng nhập: gửi header `Authorization: Bearer <token>`.
- Lỗi trả về dạng:

```json
{ "timestamp": "2026-12-14T13:11:00", "status": 400, "message": "..." }
```

- Endpoint gắn `ADMIN` yêu cầu user role `ADMIN`.
- Tiền tệ là `long` VND, không có phần thập phân.

---

## 1. Auth — `/api/auth`

| Method | Path | Auth | Mô tả |
|---|---|---|---|
| POST | `/register` | – | Đăng ký |
| POST | `/login` | – | Đăng nhập |
| GET | `/me` | user | Thông tin user hiện tại |
| PUT | `/me` | user | Cập nhật họ tên / SĐT |

**POST /register**

```json
{
  "fullName": "Nguyễn Văn A",
  "email": "a@example.com",
  "phone": "0912345678",
  "password": "matkhau123"
}
```

**POST /login**

```json
{ "email": "demo@pawmart.vn", "password": "Demo@123" }
```

**Response 200 (cả register & login)**

```json
{
  "token": "eyJhbGciOiJIUzM4NCJ9...",
  "user": {
    "id": 2,
    "fullName": "Nguyễn Minh Anh",
    "email": "demo@pawmart.vn",
    "phone": "0912345678",
    "role": "CUSTOMER",
    "points": 320
  }
}
```

**PUT /me**

```json
{ "fullName": "Nguyễn Minh Anh", "phone": "0909999999" }
```

---

## 2. Trang chủ — `/api/home`

**GET `/api/home`** → `HomeDto`

```json
{
  "bestSellers": [Product],
  "newest": [Product],
  "categories": [Category],
  "brands": [Brand],
  "vouchers": [Voucher],
  "posts": [BlogPost],
  "stores": [Store]
}
```

---

## 3. Sản phẩm — `/api/products`

**GET `/api/products`** → `PageResponse<Product>`

| Query | Kiểu | Mặc định | Ghi chú |
|---|---|---|---|
| `q` | string | – | Tìm theo tên / mô tả |
| `category` | string | – | **slug** danh mục |
| `brand` | string | – | **slug** thương hiệu |
| `petType` | `DOG` \| `CAT` \| `ALL` | – | |
| `minPrice`, `maxPrice` | long | – | Lọc theo `effectivePrice` |
| `featured` | boolean | – | |
| `sort` | string | `default` | `default`, `best_selling`, `newest`, `price_asc`, `price_desc`, `rating` |
| `page` | int | `0` | 0-based |
| `size` | int | `12` | |

```json
{
  "content": [ { "id": 7, "name": "Pate Mèo Dạng Sốt Nekko Gravy 70g", "slug": "pate-meo-dang-sot-nekko-gravy-70g", "price": 12000, "salePrice": 10500, "effectivePrice": 10500, "discountPercent": 13, "...": "..." } ],
  "page": 0,
  "size": 12,
  "totalElements": 24,
  "totalPages": 2,
  "first": true,
  "last": false
}
```

| Method | Path | Auth | Mô tả |
|---|---|---|---|
| GET | `/products/{slug}` | – | Chi tiết theo slug |
| GET | `/products/{slug}/related?limit=6` | – | Sản phẩm cùng danh mục (1–12) |
| GET | `/products/{id}/reviews` | – | Danh sách đánh giá |
| POST | `/products/{id}/reviews` | user | Gửi đánh giá |

**POST `/products/{id}/reviews`**

```json
{ "rating": 5, "comment": "Mèo nhà mình rất thích!" }
```

---

## 4. Danh mục, thương hiệu, blog, cửa hàng

| Method | Path | Mô tả |
|---|---|---|
| GET | `/categories` | Tất cả danh mục (sắp theo `sortOrder`) |
| GET | `/categories/{slug}` | Chi tiết danh mục |
| GET | `/brands` | Tất cả thương hiệu |
| GET | `/stores` | Hệ thống cửa hàng |
| GET | `/posts?category=PROMOTION` | Blog; `category`: `PROMOTION` \| `CARE` \| `NEWS` |
| GET | `/posts/{slug}` | Chi tiết bài viết (tăng `views`) |

---

## 5. Mã giảm giá — `/api/vouchers`

| Method | Path | Auth | Mô tả |
|---|---|---|---|
| GET | `/vouchers` | – | Danh sách voucher đang hiển thị |
| POST | `/vouchers/apply` | – | Kiểm tra & tính tiền giảm |

**POST `/vouchers/apply`**

```json
{ "code": "PAW10", "subtotal": 155500 }
```

```json
{
  "code": "PAW10",
  "title": "Giảm 10% cho mọi đơn hàng",
  "discount": 15550,
  "message": "Đã áp dụng mã PAW10"
}
```

Mã không hợp lệ / hết hạn / chưa đủ đơn tối thiểu → `400` kèm `message`.

---

## 6. Đơn hàng — `/api/orders` (cần đăng nhập)

| Method | Path | Mô tả |
|---|---|---|
| POST | `/orders` | Tạo đơn |
| GET | `/orders` | Đơn của tôi (mới nhất trước) |
| GET | `/orders/{code}` | Chi tiết theo mã đơn |
| POST | `/orders/{code}/cancel` | Huỷ (chỉ `PENDING` / `CONFIRMED`) |

**POST `/orders`**

```json
{
  "receiverName": "Nguyễn Minh Anh",
  "phone": "0912345678",
  "address": "17 Tô Hiến Thành, Phường 13, Quận 10, TP.HCM",
  "note": "Gọi trước khi giao",
  "paymentMethod": "COD",
  "voucherCode": "PAW10",
  "items": [
    { "productId": 7, "quantity": 1 },
    { "productId": 1, "quantity": 1 }
  ]
}
```

- `paymentMethod`: `COD` \| `BANK_TRANSFER`.
- Backend tự tính `subtotal`, `discount`, `shippingFee`, `total`; kiểm tra tồn kho, trừ kho, cộng điểm (10.000đ = 1 điểm), tăng `soldCount`.
- Freeship khi `subtotal >= 500.000đ`, ngược lại phí `25.000đ`.

**Order response (rút gọn)**

```json
{
  "id": 10,
  "code": "PM202612144525",
  "receiverName": "Nguyễn Minh Anh",
  "phone": "0912345678",
  "address": "17 Tô Hiến Thành, Phường 13, Quận 10, TP.HCM",
  "note": "Gọi trước khi giao",
  "subtotal": 155500,
  "discount": 15550,
  "shippingFee": 25000,
  "total": 164950,
  "status": "PENDING",
  "paymentMethod": "COD",
  "voucherCode": "PAW10",
  "items": [
    { "id": 1, "productId": 7, "productName": "Pate ...", "unitPrice": 10500, "quantity": 1, "lineTotal": 10500 }
  ],
  "createdAt": "2026-12-14T13:11:00"
}
```

`status`: `PENDING` → `CONFIRMED` → `SHIPPING` → `COMPLETED`, hoặc `CANCELLED`.

---

## 7. Tài khoản — `/api/account` (cần đăng nhập)

| Method | Path | Mô tả |
|---|---|---|
| GET | `/account/addresses` | Sổ địa chỉ |
| POST | `/account/addresses` | Thêm địa chỉ |
| DELETE | `/account/addresses/{id}` | Xoá địa chỉ |

**POST `/account/addresses`**

```json
{
  "receiverName": "Nguyễn Minh Anh",
  "phone": "0912345678",
  "line": "17 Tô Hiến Thành",
  "ward": "Phường 13",
  "district": "Quận 10",
  "city": "TP.HCM",
  "defaultAddress": true
}
```

---

## 8. Quản trị — `/api/admin/**` (role `ADMIN`)

### 8.1. Thống kê

**GET `/admin/stats`**

```json
{
  "revenue": 1470950,
  "orderCount": 7,
  "productCount": 24,
  "customerCount": 1,
  "pendingOrders": 2,
  "statusCounts": [ { "status": "PENDING", "count": 2 } ],
  "monthlyRevenue": [ { "month": "07/2026", "revenue": 336000 } ],
  "topProducts": [ { "id": 7, "name": "Pate ...", "image": "/images/products/p7.svg", "soldCount": 2311, "price": 10500 } ]
}
```

### 8.2. Sản phẩm

| Method | Path | Mô tả |
|---|---|---|
| GET | `/admin/products?q=&page=0&size=10&sort=newest` | Danh sách (gồm cả ngừng bán) |
| POST | `/admin/products` | Thêm |
| PUT | `/admin/products/{id}` | Sửa |
| DELETE | `/admin/products/{id}` | Ngừng bán (`active = false`) |

**Body (ProductRequest)**

```json
{
  "name": "Hạt Whiskas Adult 1.1kg",
  "slug": "",
  "sku": "PM-0001",
  "shortDescription": "Hạt cho mèo trưởng thành",
  "description": "Mô tả dài...",
  "price": 165000,
  "salePrice": 145000,
  "stock": 120,
  "unit": "Túi 1.1kg",
  "image": "/images/products/p1.svg",
  "images": ["/images/products/p1.svg"],
  "categoryId": 1,
  "brandId": 1,
  "featured": true,
  "active": true
}
```

- `slug` để trống → backend tự sinh từ `name` (đảm bảo duy nhất).
- `salePrice: null` nếu không giảm giá.

### 8.3. Đơn hàng

| Method | Path | Mô tả |
|---|---|---|
| GET | `/admin/orders?status=PENDING` | Tất cả đơn, lọc theo trạng thái |
| PATCH | `/admin/orders/{id}/status` | Đổi trạng thái |

```json
{ "status": "CONFIRMED" }
```

### 8.4. Danh mục / thương hiệu / bài viết / voucher

| Method | Path | Body |
|---|---|---|
| GET/POST | `/admin/categories` | `CategoryRequest` |
| PUT/DELETE | `/admin/categories/{id}` | |
| GET/POST | `/admin/brands` | `BrandRequest` |
| PUT/DELETE | `/admin/brands/{id}` | |
| GET/POST | `/admin/posts` | `PostRequest` |
| PUT/DELETE | `/admin/posts/{id}` | |
| GET/POST | `/admin/vouchers` | `VoucherRequest` |
| PUT/DELETE | `/admin/vouchers/{id}` | |

**CategoryRequest**

```json
{ "name": "Hạt cho mèo", "slug": "", "petType": "CAT", "icon": "🐱", "image": "", "description": "", "sortOrder": 1 }
```

**BrandRequest**

```json
{ "name": "Royal Canin", "slug": "", "logo": "", "origin": "Pháp", "description": "" }
```

**PostRequest**

```json
{
  "title": "Tiêu đề bài viết",
  "slug": "",
  "excerpt": "Mô tả ngắn",
  "content": "Nội dung, xuống dòng bằng \\n",
  "image": "",
  "author": "PawMart Team",
  "category": "CARE"
}
```

**VoucherRequest**

```json
{
  "code": "PAW10",
  "title": "Giảm 10% cho mọi đơn hàng",
  "description": "",
  "type": "PERCENT",
  "value": 10,
  "minOrder": 0,
  "maxDiscount": 50000,
  "startAt": null,
  "endAt": null,
  "usageLimit": 100,
  "active": true
}
```

- `type`: `PERCENT` (value = %) \| `FIXED` (value = VND).
- `maxDiscount` chỉ áp dụng cho `PERCENT`.

---

## 9. Enum dùng chung

| Enum | Giá trị |
|---|---|
| `PetType` | `DOG`, `CAT`, `ALL` |
| `Role` | `CUSTOMER`, `ADMIN` |
| `OrderStatus` | `PENDING`, `CONFIRMED`, `SHIPPING`, `COMPLETED`, `CANCELLED` |
| `PaymentMethod` | `COD`, `BANK_TRANSFER` |
| `VoucherType` | `PERCENT`, `FIXED` |
| `PostCategory` | `PROMOTION`, `CARE`, `NEWS` |
