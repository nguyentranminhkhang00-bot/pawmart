# PawMart — bản Servlet + JSP + JDBC (Tomcat 9)

Đây là bản **viết lại đầy đủ** của website PawMart bằng đúng công nghệ môn Java Web:
**Servlet + JSP + JDBC + Tomcat**, không dùng Spring Boot, không dùng React, không dùng JPA/Hibernate.

Mục đích: có một bản code **sinh viên năm 2 đọc hiểu được**, đồng thời vẫn giữ đủ chức năng
của một đồ án hoàn chỉnh (khách hàng + quản trị + giỏ hàng + đặt hàng + database).

Dự án đã **tách rõ backend và frontend** ngay trong thư mục `pawmart-jsp/`:
- `backend/` — toàn bộ mã Java (model, DAO, servlet, filter, listener, util) + tài nguyên SQL/cấu hình DB.
- `frontend/` — toàn bộ JSP (giao diện), CSS, JavaScript, ảnh và `WEB-INF/web.xml`.

`pom.xml` ở gốc `pawmart-jsp/` đóng gói cả hai thành một file `pawmart.war` để deploy lên Tomcat 9.

---

## 1. Công nghệ sử dụng

| Thành phần | Công nghệ | Vì sao |
|---|---|---|
| Web | Servlet 4.0 (`javax.servlet`) | công nghệ gốc của Java Web |
| Giao diện | JSP 2.3 + JSTL 1.2 | viết HTML, in dữ liệu bằng `${...}` |
| Truy vấn | JDBC thuần + `PreparedStatement` | hiểu rõ từng câu SQL, chống SQL injection |
| Database | H2 (file, chế độ MySQL) — đổi 4 dòng là sang MySQL | chạy được ngay, không cần cài |
| Server | Apache Tomcat 9 | Tomcat 10 dùng `jakarta.*` sẽ lỗi, xem mục 8 |
| Build | Maven (đã kèm `mvnw`) | đóng gói ra file `.war` |
| Mật khẩu | BCrypt (`jbcrypt`) | không lưu mật khẩu thô |

---

## 2. Chạy project trong 4 bước

### Yêu cầu
- **JDK 11 trở lên** (đã kiểm thử với JDK 25) — kiểm tra: `java -version`
- **Apache Tomcat 9** — tải ở https://tomcat.apache.org/download-90.cgi (file `.zip`)
- Không cần cài Maven: project có sẵn `mvnw.cmd` / `mvnw`

### Bước 1 — Build ra file WAR

```powershell
cd pawmart-jsp
.\mvnw.cmd clean package
```

Kết quả: `pawmart-jsp/target/pawmart.war`

### Bước 2 — Copy WAR vào Tomcat

```powershell
Copy-Item .\target\pawmart.war "C:\đường\dẫn\tomcat\webapps\"
```

### Bước 3 — Bật Tomcat

```powershell
C:\đường\dẫn\tomcat\bin\startup.bat
```

(Nếu Tomcat báo thiếu `JAVA_HOME`, đặt biến môi trường `JAVA_HOME` trỏ tới thư mục JDK,
ví dụ `C:\Program Files\Java\jdk-21`.)

### Bước 4 — Mở trình duyệt

```
http://localhost:8080/pawmart/
```

Lần chạy đầu tiên, ứng dụng **tự tạo bảng và nạp dữ liệu mẫu** (6 danh mục, 16 sản phẩm,
2 tài khoản) — không phải import SQL tay.

> Tắt Tomcat: `bin\shutdown.bat`. Nếu port 8080 bận, xem mục 7.

### Cách khác: chạy trong IntelliJ IDEA Ultimate

1. `File → Open` chọn thư mục `pawmart-jsp` (chọn file `pom.xml`).
2. `Run → Edit Configurations → + → Tomcat Server → Local`.
3. Ở tab **Deployment**, bấm `+` → `Artifact` → chọn `pawmart:war exploded`,
   Application context đặt `/pawmart`.
4. Bấm Run. Sửa code Java hoặc JSP chỉ cần Reload, không phải build lại WAR.

---

## 3. Tài khoản demo

| Vai trò | Email | Mật khẩu |
|---|---|---|
| Quản trị viên | `admin@pawmart.vn` | `Admin@123` |
| Khách hàng | `demo@pawmart.vn` | `Demo@123` |

Hoặc bấm **Đăng ký** để tạo tài khoản mới (mật khẩu tối thiểu 6 ký tự).

---

## 4. Chức năng đã có

**Khách hàng**
- Trang chủ: banner, 6 danh mục, sản phẩm nổi bật
- Danh sách sản phẩm: tìm theo tên/hãng, lọc theo danh mục, lọc chó/mèo,
  sắp xếp theo giá / bán chạy / mới nhất, phân trang 9 sản phẩm/trang
- Chi tiết sản phẩm: giá sau giảm, % giảm, tồn kho, sản phẩm tương tự
- Giỏ hàng: thêm / sửa số lượng / xoá / xoá tất cả, tự tính freeship từ 500.000đ
- Đặt hàng: nhập người nhận, chọn COD hoặc chuyển khoản (trang chi tiết đơn hiện
  số tài khoản + nút sao chép nội dung), nhập **mã giảm giá** và **dùng điểm**
  (1 điểm = 1.000đ) để trừ tiền thật, kiểm tra tồn kho, sinh mã đơn
- Mã giảm giá: mục ở trang chủ + trang `/vouchers` xem tất cả mã còn hạn, bấm sao chép mã.
  Hỗ trợ 2 loại: **PERCENT** (giảm theo %) và **FIXED** (giảm số tiền cố định), có đơn tối thiểu,
  ngày bắt đầu/kết thúc, mức giảm tối đa, tổng lượt dùng và số lượt tối đa mỗi khách
- **Sổ địa chỉ giao hàng** (`/account`): lưu nhiều địa chỉ, đặt mặc định, xoá; khi thanh toán chọn
  địa chỉ đã lưu hoặc nhập địa chỉ mới (có thể tích lưu vào sổ)
- Thanh toán: chọn **COD** hoặc **chuyển khoản ngân hàng**; đơn chuyển khoản hiện thông tin
  tài khoản + nút sao chép, chờ shop xác nhận thủ công
- Tìm kiếm có gợi ý tên sản phẩm (datalist) và nút × xoá từ khoá
- Đăng ký / đăng nhập / đăng xuất
- Tài khoản: sửa họ tên & số điện thoại, xem điểm tích luỹ, danh sách đơn hàng, **tự huỷ đơn khi
  đơn còn "Chờ xác nhận" (PENDING)** — hoàn lại kho và điểm đã dùng
- **Lịch sử thanh toán** (`/payments`): xem từng giao dịch theo đơn, trạng thái và người xác nhận
- Xem chi tiết đơn hàng (chỉ chủ đơn hoặc admin): trạng thái đơn, trạng thái thanh toán

**Quản trị (`/admin`)**
- Dashboard: doanh thu (chỉ tính đơn **COMPLETED**), số đơn, số sản phẩm, số khách, đếm đơn theo
  trạng thái; doanh thu theo **ngày / tháng / năm** (chọn năm) và thống kê sản phẩm + top bán chạy
- Mã giảm giá: xem tất cả mã, thêm/sửa đầy đủ trường, bật/tắt; validate (PERCENT ≤ 100,
  giá trị > 0, ngày bắt đầu ≤ ngày kết thúc, mã không trùng...)
- Sản phẩm: danh sách + tìm kiếm, thêm, sửa, ngừng bán / mở bán, **xoá mềm (có lý do) + khôi phục**
  và trang **lịch sử xoá sản phẩm** (`/admin/product-audit`) ghi ai xoá, lúc nào
- Đơn hàng: lọc theo trạng thái, cập nhật trạng thái theo **ma trận**:
  PENDING → CONFIRMED hoặc CANCELLED; CONFIRMED → SHIPPING; SHIPPING → COMPLETED;
  COMPLETED / CANCELLED là trạng thái kết thúc. Huỷ đơn sẽ hoàn kho + hoàn điểm
- **Ghi chú nội bộ** cho từng đơn (chỉ admin thấy): chỉ thêm mới, lưu tác giả + thời gian,
  không sửa/xoá
- **Quản lý thanh toán** (`/admin/payments`): xem mọi giao dịch, xác nhận thủ công giao dịch
  chuyển khoản đang PENDING → PAID (chỉ BANK_TRANSFER + PENDING; ghi người xác nhận + thời điểm)

**Kỹ thuật**
- Phân quyền bằng `AuthFilter` + `AdminFilter`
- Mật khẩu băm BCrypt, chống SQL injection bằng `PreparedStatement`, chống XSS bằng `<c:out>`
- Các thao tác nhiều bước chạy trong **transaction**: đặt hàng (đơn + chi tiết + trừ kho + điểm
  + bản ghi thanh toán PENDING + kiểm tra voucher lần cuối), huỷ đơn (hoàn kho/điểm), đổi trạng
  thái, sổ địa chỉ (đặt/xoá mặc định), xoá mềm sản phẩm + ghi audit
- Tự khởi tạo database, **tự nâng cấp DB cũ** (thêm cột/bảng mới, giữ dữ liệu) và nạp dữ liệu mẫu khi deploy

---

## 5. Database

### Mặc định: H2 file (không cần cài gì)

`backend/src/main/resources/db.properties`

```properties
driver=org.h2.Driver
url=jdbc:h2:file:~/pawmart-data/pawmart;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH
user=sa
password=
```

Dữ liệu nằm ở `C:\Users\<tên-bạn>\pawmart-data\pawmart.mv.db`.

Muốn **reset về dữ liệu gốc**: tắt Tomcat, xoá thư mục `pawmart-data`, bật Tomcat lại.

### Chuyển sang MySQL

1. Cài MySQL, tạo database:
   ```sql
   CREATE DATABASE pawmart CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```
2. Trong `db.properties`, bỏ comment 4 dòng MySQL và comment 4 dòng H2:
   ```properties
   driver=com.mysql.cj.jdbc.Driver
   url=jdbc:mysql://localhost:3306/pawmart?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Ho_Chi_Minh
   user=root
   password=matkhau_cua_ban
   ```
3. Build lại WAR, deploy lại. Bảng và dữ liệu mẫu vẫn được tự tạo.

Driver MySQL đã được đóng gói sẵn trong WAR, không cần copy jar vào `tomcat/lib`.

### Các bảng dữ liệu (schema.sql)

| Nhóm | Bảng / cột | Ghi chú |
|---|---|---|
| Người dùng | `users` | có `points` (1 điểm = 1.000đ khi checkout), `role` ADMIN/CUSTOMER |
| Danh mục & sản phẩm | `categories`, `products` | `products.deleted` = xoá mềm; `sold_count`, giảm giá theo % |
| Giỏ & đơn | `orders`, `order_items` | `orders.updated_at` lưu lần đổi trạng thái gần nhất; `points_used`, `discount_amount` |
| Địa chỉ | `user_addresses` | sổ địa chỉ giao hàng của khách (nhiều dòng / khách, có `is_default`) |
| Thanh toán | `payments` | mỗi đơn sinh 1 giao dịch PENDING; COD hoặc BANK_TRANSFER; xác nhận thủ công → PAID |
| Voucher | `vouchers` | `discount_type` PERCENT/FIXED, `discount_value`, `discount_percent` (tương thích), `start_date`, `expiry_date`, `max_discount_amount`, `usage_limit`, `max_uses_per_customer`, `active` |
| Ghi chú nội bộ | `order_admin_notes` | chỉ admin xem; lưu `admin_id`, `admin_name`, `created_at`, không sửa/xoá |
| Lịch sử xoá mềm | `product_delete_audit` | ghi ai xoá (`admin_id`, `admin_name`), lý do, thời điểm, `restored_at` |

`DatabaseInitializer` tự tạo bảng nếu chưa có, **tự nâng cấp DB cũ** (thêm cột/bảng còn thiếu, điền lại tên voucher mẫu, đưa `updated_at` đơn cũ về `created_at`) và nạp dữ liệu mẫu — không cần import SQL tay.

---

## 6. Cấu trúc thư mục (backend / frontend tách riêng)

```
pawmart-jsp/
├── pom.xml                          ← khai báo thư viện + trỏ Maven vào backend/ và frontend/
├── mvnw, mvnw.cmd, .mvn/            ← Maven Wrapper
├── README.md
├── HUONG-DAN-CODE.md                ← GIẢI THÍCH CODE + câu hỏi bảo vệ (đọc file này!)
│
├── backend/                         ← BACKEND (Java + SQL + cấu hình)
│   └── src/main/
│       ├── java/vn/pawmart/
│       │   ├── model/               ← Product, Category, User, Order, OrderItem, CartLine,
│       │   │                          Voucher, UserAddress, Payment, OrderAdminNote,
│       │   │                          ProductDeleteAudit, RevenuePoint
│       │   ├── dao/                 ← SQL: CategoryDAO, ProductDAO, UserDAO, OrderDAO,
│       │   │                          VoucherDAO, AddressDAO, PaymentDAO, OrderNoteDAO,
│       │   │                          ProductAuditDAO
│       │   ├── servlet/             ← controller phía khách (Home, Product, Cart, Checkout,
│       │   │                          Address, Payment, OrderCancel, OrderDetail, Account...)
│       │   ├── servlet/admin/       ← controller quản trị (Dashboard, Product, Order,
│       │   │                          Voucher, Payment, OrderNote, ProductAudit...)
│       │   ├── filter/              ← Encoding, CommonData, Auth, Admin
│       │   ├── listener/            ← DatabaseInitializer (tạo/nâng cấp bảng + seed)
│       │   └── util/                ← DBConnection, PasswordUtil, CartUtil, WebUtil,
│       │                              OrderStatusRules (ma trận trạng thái đơn)
│       └── resources/
│           ├── db.properties        ← cấu hình database
│           └── sql/                 ← schema.sql, seed.sql
│
└── frontend/                        ← FRONTEND (JSP + CSS + JS + ảnh)
    ├── WEB-INF/web.xml              ← khai báo trang lỗi
    ├── WEB-INF/views/               ← 24 file JSP (không truy cập trực tiếp bằng URL)
    │   ├── *.jsp                    ← trang khách: home, products, product-detail, cart,
    │   │                              checkout, login, register, account, payments, vouchers...
    │   ├── admin/*.jsp              ← trang quản trị: dashboard, products, product-form,
    │   │                              orders, vouchers, payments, product-audit
    │   └── parts/*.jsp              ← header, footer, admin-nav, product-card
    ├── assets/
    │   ├── style.css                ← toàn bộ CSS
    │   └── app.js                   ← JavaScript thuần (menu, sao chép mã, xoá từ khoá)
    └── images/                      ← favicon + ảnh sản phẩm SVG
```

**Vì sao vẫn build được khi tách 2 thư mục?** `pom.xml` khai báo:
- `<sourceDirectory>backend/src/main/java</sourceDirectory>`
- `<resources><resource><directory>backend/src/main/resources</directory></resource></resources>`
- `maven-war-plugin` với `<warSourceDirectory>frontend</warSourceDirectory>`

Nhờ vậy lệnh `.\mvnw.cmd clean package` vẫn tạo đúng `target/pawmart.war` (Java nằm trong `WEB-INF/classes`, JSP/CSS/JS nằm thẳng trong WAR).

Giải thích chi tiết từng tầng và luồng request: xem **[HUONG-DAN-CODE.md](HUONG-DAN-CODE.md)**.

---

## 7. Đổi port hoặc đường dẫn

**Đổi port** (ví dụ 8080 → 8081): sửa `conf/server.xml` trong Tomcat

```xml
<Connector port="8081" protocol="HTTP/1.1" ... />
```

**Đổi context path** (`/pawmart` → `/`): sửa `pom.xml`

```xml
<finalName>ROOT</finalName>
```

rồi build lại và copy `ROOT.war` vào `webapps` (nhớ xoá thư mục `ROOT` cũ của Tomcat).

---

## 8. Lỗi thường gặp

| Hiện tượng | Nguyên nhân | Cách sửa |
|---|---|---|
| `404` khi mở `localhost:8080/pawmart` | WAR chưa deploy xong / sai tên file | xem `logs/catalina.*.log`, file phải là `pawmart.war` |
| Trang trắng, log báo `ClassNotFoundException: javax.servlet...` | đang dùng **Tomcat 10/11** (đổi sang `jakarta.*`) | dùng **Tomcat 9** |
| `Port 8080 required by ... is already in use` | app khác đang chạy (ví dụ bản Spring Boot) | tắt app đó hoặc đổi port |
| `Database may be already in use` (H2) | còn 1 Tomcat khác đang giữ file DB | tắt hết Tomcat rồi bật lại |
| Tiếng Việt thành `?` hoặc `�` | sai encoding | kiểm tra `EncodingFilter` và `charset=UTF-8` trong JSP |
| Tomcat báo thiếu `JAVA_HOME` | chưa đặt biến môi trường | đặt `JAVA_HOME` trỏ tới thư mục JDK |
| Sửa JSP không thấy đổi | Tomcat còn cache | xoá `work/Catalina/localhost/pawmart`, hoặc restart |
| Mở `/WEB-INF/views/home.jsp` bị 404 | đúng thiết kế | phải đi qua servlet, xem mục 4 của HUONG-DAN-CODE.md |

---

## 9. Đã kiểm thử

Chạy thật trên Tomcat 9.0.125 + JDK 25, H2 file:

| Trường hợp | Kết quả |
|---|---|
| Trang chủ, danh sách, chi tiết sản phẩm | OK |
| Tìm kiếm + lọc danh mục + lọc chó/mèo + sắp xếp + phân trang | OK |
| Sản phẩm không tồn tại → trang 404 tuỳ chỉnh | OK (HTTP 404) |
| Đăng ký → tự đăng nhập → hiện tên trên header | OK |
| Thêm 2 sản phẩm, badge giỏ = 3 | OK |
| Đặt hàng COD → sinh mã `PM...`, xoá giỏ, hiện "Đặt hàng thành công" | OK |
| Điểm tích luỹ = tổng tiền / 10.000 | OK |
| Khách chưa đăng nhập vào `/checkout` → chuyển `/login` | OK |
| Khách thường vào `/admin` → 403 | OK |
| Admin: dashboard, thêm/sửa/ngừng bán sản phẩm | OK |
| Admin: lọc đơn, đổi trạng thái đơn | OK |
| Ảnh, CSS tĩnh tải đúng | OK |
| Sổ địa chỉ: thêm/sửa? (thêm, đặt mặc định, xoá), địa chỉ sai bị từ chối | OK |
| Checkout: chọn địa chỉ đã lưu hoặc nhập mới + tích lưu vào sổ | OK |
| Voucher: WELCOME15/PAW10/GIAM20; tạo FIXED/PERCENT, validate %, giá trị, ngày, trùng mã, sửa, bật/tắt | OK |
| Voucher: giới hạn lượt/khách (ONCE10 dùng lần 2 bị chặn), giảm tối đa (cap 5.000đ) | OK |
| Voucher: không tính đơn CANCELLED vào lượt dùng; hoàn lượt khi khách huỷ đơn PENDING | OK |
| Điểm: dùng 1 điểm = 1.000đ khi checkout, trừ trong transaction; nhập quá số dư bị chặn; huỷ đơn hoàn lại điểm và session cập nhật đúng | OK |
| Thanh toán: tạo payment PENDING cùng đơn; admin xác nhận BANK_TRANSFER → PAID, lần 2 bị chặn; /payments chỉ xem của mình | OK |
| Khách tự huỷ đơn PENDING; không huỷ được đơn CONFIRMED; hoàn kho + điểm | OK |
| Ma trận trạng thái admin: chặn nhảy cóc PENDING→COMPLETED, chặn rời trạng thái kết thúc COMPLETED/CANCELLED | OK |
| Ghi chú nội bộ: admin thêm được (lưu tác giả + thời gian), khách không thấy | OK |
| Xoá mềm sản phẩm + lý do → ẩn khỏi trang khách (404), chặn thêm vào giỏ, khôi phục được, audit còn nguyên | OK |
| Dashboard: doanh thu ngày/tháng/năm chỉ tính đơn COMPLETED, thống kê sản phẩm, top bán chạy, chọn năm, năm sai fallback | OK |
| Phân quyền: khách ẩn danh bị redirect `/login?next=...` ở `/checkout`, `/account`, `/payments`, `/orders`; demo không vào `/admin`, xem đơn người khác bị **403** | OK |
| Nâng cấp DB cũ: thêm bảng/cột, giữ dữ liệu, `orders.updated_at` đơn cũ = `created_at`, seed bù voucher cũ còn thiếu tên | OK |
| Reset DB trống: tự tạo bảng + seed đủ 3 voucher có tên, 16 sản phẩm, 2 tài khoản; empty state các trang admin | OK |
| Kiểm thử HTTP tự động (2 script, DB sạch): **71 + 44 = 115 kiểm tra PASS, 0 FAIL** | OK |
| Responsive 320 / 360 / 390 / 520 / 768 / 900 / 1024 / 1280 / 1440 / 1920px trên các trang khách + admin: không tràn ngang (`scrollWidth` = `innerWidth`) | OK |

---

## 10. Phạm vi port từ DACS2 (đã làm & chỗ cố tình giản lược)

Đã port các nghiệp vụ backend chính từ DACS2 sang PawMart:
1. **Sổ địa chỉ giao hàng** đơn giản (`user_addresses`) + chọn địa chỉ khi checkout.
2. **Khách tự huỷ đơn PENDING** + **ma trận chuyển trạng thái** (`OrderStatusRules`).
3. **Thanh toán** (`payments`): ghi nhận giao dịch, lịch sử `/payments`, admin xác nhận chuyển khoản thủ công.
4. **Voucher nâng cao**: PERCENT/FIXED, ngày bắt đầu/kết thúc, đơn tối thiểu, giảm tối đa, tổng lượt dùng, lượt/khách, sửa mã.
5. **Ghi chú nội bộ** admin theo đơn (`order_admin_notes`), chỉ thêm mới, lưu tác giả/thời gian.
6. **Xoá mềm sản phẩm** có lý do (`products.deleted`) + khôi phục + audit (`product_delete_audit`).
7. **Dashboard doanh thu** theo ngày/tháng/năm (chỉ đơn COMPLETED) + thống kê sản phẩm/top bán chạy.

Cố tình **không port** (và nói rõ khi bảo vệ):
- **Product variants / SKU** — PawMart chỉ có 1 dòng sản phẩm/giá tồn kho, không tách biến thể.
- **Sổ địa chỉ kiểu DACS2 nhiều ràng buộc phức tạp** — dùng bảng `user_addresses` gọn, dễ hiểu cho sinh viên năm 2.
- **Giỏ hàng lưu DB** — vẫn dùng `CartUtil` lưu trong session như bản gốc PawMart.
- **Manager/auth REST** — giữ `AuthFilter`/`AdminFilter` và JSP session như hiện tại, không thêm REST API.
- **Cổng thanh toán tự động (VNPay/MoMo)** — mới ghi nhận + admin xác nhận chuyển khoản thủ công.
- **CSRF token** trong form — ngoài phạm vi đồ án, đã ghi ở mục giản lược của `HUONG-DAN-CODE.md`.

> Lưu ý: thư mục tham chiếu `DACS2/` đã được xoá khỏi workspace; mọi tính năng cần thiết đã nằm trong PawMart (`backend/` + `frontend/`).

---

## 11. Ghi chú khi bảo vệ đồ án

- Project cố tình **không dùng thư viện hỗ trợ** (không Hibernate, không Spring) để thấy rõ
  JDBC và Servlet hoạt động thế nào.
- Mọi câu SQL nằm trong `dao/`, mọi JSP nằm trong `WEB-INF/views/` — đúng mô hình MVC.
- Những chỗ đơn giản hoá (connection pool, thanh toán online, upload ảnh...) đã liệt kê ở
  cuối `HUONG-DAN-CODE.md`, kèm hướng nâng cấp — dùng để trả lời câu "nếu làm tiếp em sẽ làm gì".
