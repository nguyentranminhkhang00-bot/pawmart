# PawMart — Website bán thức ăn & phụ kiện thú cưng

Đồ án Java Web: **Spring Boot 3 (REST API) + React 18 + TypeScript + Tailwind CSS**, giao diện tiếng Việt lấy cảm hứng từ [paddy.vn](https://paddy.vn/), giữ chủ đề thú cưng.

Backend chạy được **ngay không cần cài database** (dùng H2 file), đồng thời có sẵn profile **MySQL** để thành viên khác trong nhóm nối DB thật.

---

## 1. Chức năng

**Khách hàng**
- Trang chủ: banner slider, mã giảm giá, danh mục, sản phẩm nổi bật theo Chó/Mèo, thương hiệu, blog, cửa hàng, khối thành viên.
- Danh sách sản phẩm: tìm kiếm, lọc theo danh mục / thương hiệu / loại thú cưng / khoảng giá, sắp xếp, phân trang.
- Chi tiết sản phẩm: gallery, giá & giá sale, tồn kho, mô tả, đánh giá + gửi đánh giá (cần đăng nhập), sản phẩm tương tự.
- Giỏ hàng (lưu `localStorage`), thanh toán: thông tin giao hàng, sổ địa chỉ, COD / chuyển khoản, áp mã giảm giá.
- Tài khoản: đơn hàng, cập nhật hồ sơ, sổ địa chỉ, điểm PawMart Club.
- Blog (3 chuyên mục), chi tiết bài viết, hệ thống cửa hàng.
- Đăng ký / đăng nhập JWT.

**Quản trị (role ADMIN)**
- Dashboard: doanh thu, số đơn, sản phẩm, khách hàng, biểu đồ doanh thu 6 tháng, trạng thái đơn, top sản phẩm, đơn gần đây.
- Sản phẩm: danh sách, tìm kiếm, thêm/sửa (modal), ngừng bán.
- Đơn hàng: lọc theo trạng thái, cập nhật trạng thái, xem chi tiết từng đơn.
- Danh mục & Nội dung: CRUD danh mục, thương hiệu, bài viết, mã giảm giá.

---

## 2. Công nghệ

| Thành phần | Công nghệ |
|---|---|
| Backend | Java 21, Spring Boot 3.5, Spring Web, Spring Security (JWT stateless), Spring Data JPA, Bean Validation |
| Database | H2 (file, mặc định) · MySQL 8 (profile `mysql`) |
| Frontend | React 18, TypeScript, Vite 6, React Router 6, Axios, Tailwind CSS 3.4, lucide-react |
| Build | Maven Wrapper (`mvnw.cmd`), npm |
| Font / màu | Asap; primary `#054CFF`, gold `#FFD700`, ink `#262B40` |

---

## 3. Cấu trúc thư mục

```
DO AN WEB/
├── backend/                 # Spring Boot API
│   ├── src/main/java/vn/pawmart/
│   │   ├── config/          # SecurityConfig, DataSeeder, JWT filter
│   │   ├── controller/      # REST controllers (public + /api/admin)
│   │   ├── dto/             # request/response records
│   │   ├── entity/          # JPA entities
│   │   ├── repository/      # Spring Data repositories
│   │   ├── service/         # business logic
│   │   └── util/            # Slugify, ...
│   ├── src/main/resources/  # application.yml, application-mysql.yml
│   └── data/                # H2 database file (tự sinh, có thể xoá để seed lại)
├── frontend/                # React app
│   ├── src/pages/           # các trang (kể cả pages/admin)
│   ├── src/components/      # layout, ProductCard, Rating, Pagination...
│   ├── src/context/         # Auth, Cart, Toast
│   ├── src/lib/             # api client, types, format
│   └── public/images/       # ảnh sản phẩm SVG
└── docs/api.md              # hợp đồng API cho thành viên backend/DB
```

---

## 4. Chạy dự án

### Yêu cầu
- JDK 21 trở lên (đã test với JDK 25)
- Node.js 20 trở lên
- Không bắt buộc cài Maven (đã có `mvnw.cmd`)

### 4.1. Backend

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Hoặc build jar rồi chạy:

```powershell
cd backend
.\mvnw.cmd -DskipTests package
java -jar target\pawmart-api-1.0.0.jar
```

- API: <http://localhost:8080/api>
- H2 console: <http://localhost:8080/h2-console> (JDBC URL `jdbc:h2:file:./data/pawmart`, user `sa`, mật khẩu trống)
- Lần chạy đầu tiên sẽ tự tạo schema + seed dữ liệu mẫu (8 danh mục, 10 thương hiệu, 24 sản phẩm, đánh giá, 5 voucher, 6 bài blog, 5 cửa hàng, 1 số đơn demo).
- Muốn seed lại từ đầu: tắt server, xoá thư mục `backend/data/`, chạy lại.

### 4.2. Frontend

```powershell
cd frontend
npm install
npm run dev
```

Mở <http://localhost:5173>. Vite proxy `/api` → `http://localhost:8080` nên không cần cấu hình CORS thêm.

Build production:

```powershell
npm run build     # output: frontend/dist
npm run preview
```

### 4.3. Tài khoản mẫu

| Vai trò | Email | Mật khẩu |
|---|---|---|
| ADMIN | `admin@pawmart.vn` | `Admin@123` |
| CUSTOMER | `demo@pawmart.vn` | `Demo@123` (có 320 điểm) |

Trang đăng nhập có nút **Điền tài khoản khách / admin** để test nhanh.

---

## 5. Chuyển sang MySQL (phần của bạn phụ trách DB)

1. Tạo database rỗng:

```sql
CREATE DATABASE pawmart CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. Chạy backend với profile `mysql` (đặt biến môi trường hoặc sửa trực tiếp `application-mysql.yml`):

```powershell
$env:DB_HOST="localhost"
$env:DB_PORT="3306"
$env:DB_NAME="pawmart"
$env:DB_USER="root"
$env:DB_PASSWORD="matkhau"
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=mysql"
```

Hoặc với jar:

```powershell
java -jar target\pawmart-api-1.0.0.jar --spring.profiles.active=mysql
```

- `spring.jpa.hibernate.ddl-auto=update` nên chỉ cần database rỗng, Hibernate tự tạo bảng.
- `DataSeeder` idempotent: nếu bảng `products` đã có dữ liệu thì bỏ qua seed.
- Driver `com.mysql:mysql-connector-j` đã có sẵn trong `pom.xml`.

---

## 6. Biến môi trường / cấu hình

`backend/src/main/resources/application.yml`

| Key | Ý nghĩa | Mặc định |
|---|---|---|
| `app.jwt.secret` | khoá ký JWT (≥ 32 bytes) | chuỗi demo, **đổi khi deploy** |
| `app.jwt.expiration-ms` | hạn token | 7 ngày |
| `app.cors.allowed-origins` | origin frontend được phép | `localhost:5173`, `127.0.0.1:5173`, `localhost:4173` |
| `app.shipping.free-threshold` | ngưỡng freeship | 500.000đ |
| `app.shipping.fee` | phí ship | 25.000đ |

Frontend gọi API qua `/api` (proxy Vite). Nếu deploy tách domain, sửa `baseURL` trong `frontend/src/lib/api.ts` và thêm origin vào CORS.

---

## 7. Một số ghi chú kỹ thuật

- Giỏ hàng nằm ở client (`localStorage`), khi đặt hàng frontend gửi `items[{productId, quantity}]` lên `POST /api/orders`; backend kiểm tra tồn kho, tính giá theo DB, trừ kho, cộng điểm.
- Giá bán thực tế dùng `effectivePrice = salePrice ?? price`, `discountPercent` tính bằng `@Formula` trên entity `Product`.
- Ảnh sản phẩm là SVG sinh sẵn trong `frontend/public/images/products/p1.svg … p24.svg` (không phụ thuộc mạng).
- `Product`/`Voucher`/`Order`... trả về trực tiếp entity; với đồ án có thể bọc DTO nếu giảng viên yêu cầu.
- JWT gửi qua header `Authorization: Bearer <token>`; axios interceptor tự gắn token từ `localStorage`.
- Các route `/api/admin/**` yêu cầu role `ADMIN`, phần còn lại public trừ `/api/orders`, `/api/account`, `/api/auth/me`, `POST /api/products/{id}/reviews`.

---

## 8. Kiểm thử nhanh API

```powershell
# Trang chủ
curl http://localhost:8080/api/home

# Danh sách sản phẩm + lọc + sắp xếp
curl "http://localhost:8080/api/products?petType=CAT&sort=price_asc&page=0&size=12"

# Đăng nhập
curl -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" `
  -d '{\"email\":\"admin@pawmart.vn\",\"password\":\"Admin@123\"}'
```

Xem đầy đủ danh sách endpoint trong [`docs/api.md`](docs/api.md).

---

## 9. Deploy lên web — Render (1 link duy nhất)

Repo đã có sẵn `Dockerfile` (multi-stage: build React → nhúng vào jar Spring Boot) và `render.yaml`, nên chỉ cần:

1. Vào <https://dashboard.render.com> → đăng nhập bằng GitHub.
2. **New +** → **Blueprint** → chọn repo `pawmart` → **Apply** (Render đọc `render.yaml`).
3. Chờ build (~5–10 phút), sau đó mở link dạng `https://pawmart-xxxx.onrender.com`.

Kết quả: **một địa chỉ duy nhất** phục vụ cả giao diện lẫn `/api`, không cần CORS, không cần cấu hình gì thêm.

Chạy thử bản production ở máy trước khi deploy:

```powershell
cd frontend
npm run build
robocopy .\dist ..\backend\src\main\resources\static /MIR
cd ..\backend
.\mvnw.cmd -DskipTests package
java -jar target\pawmart-api-1.0.0.jar
# mở http://localhost:8080 — vẫn là giao diện React nhưng chung cổng với API
```

Lưu ý của gói free Render:
- Sau ~15 phút không có truy cập, service **ngủ**; lần mở đầu tiên chờ ~30–60 giây.
- Ổ đĩa là tạm: mỗi lần deploy/khởi động lại, DB H2 về dữ liệu seed ban đầu (sản phẩm, blog, voucher vẫn đủ; đơn hàng tạo trong lúc demo có thể mất).
- Muốn giữ dữ liệu lâu dài: dùng Render Postgres/MySQL hoặc VPS như mục 5.

---

## 10. Ghi công

- Bố cục & phong cách tham khảo từ Paddy.vn; thương hiệu, hình ảnh và dữ liệu chỉ dùng cho mục đích học tập.
- Font Asap (Google Fonts), icon Lucide.
