# PawMart — bản Servlet + JSP + JDBC (Tomcat 9)

Đây là bản **viết lại đầy đủ** của website PawMart bằng đúng công nghệ môn Java Web:
**Servlet + JSP + JDBC + Tomcat**, không dùng Spring Boot, không dùng React, không dùng JPA/Hibernate.

Mục đích: có một bản code **sinh viên năm 2 đọc hiểu được**, đồng thời vẫn giữ đủ chức năng
của một đồ án hoàn chỉnh (khách hàng + quản trị + giỏ hàng + đặt hàng + database).

> Bản Spring Boot + React vẫn nằm ở thư mục gốc của repo, không bị ảnh hưởng.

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
- Mã giảm giá: mục ở trang chủ + trang `/vouchers` xem tất cả mã còn hạn, bấm sao chép mã
- Tìm kiếm có gợi ý tên sản phẩm (datalist) và nút × xoá từ khoá
- Đăng ký / đăng nhập / đăng xuất
- Tài khoản: sửa họ tên & số điện thoại, xem điểm tích luỹ, danh sách đơn hàng
- Xem chi tiết đơn hàng (chỉ chủ đơn hoặc admin)

**Quản trị (`/admin`)**
- Dashboard: doanh thu, số đơn, số sản phẩm, số khách, đếm đơn theo trạng thái
- Mã giảm giá: xem tất cả mã đã tạo, thêm mã mới, bật/tắt mã
- Sản phẩm: danh sách + tìm kiếm, thêm, sửa, ngừng bán / mở bán (xoá mềm)
- Đơn hàng: lọc theo trạng thái, cập nhật trạng thái
  (Chờ xác nhận → Đã xác nhận → Đang giao → Hoàn thành / Đã huỷ)

**Kỹ thuật**
- Phân quyền bằng `AuthFilter` + `AdminFilter`
- Mật khẩu băm BCrypt, chống SQL injection bằng `PreparedStatement`, chống XSS bằng `<c:out>`
- Đặt hàng chạy trong **transaction** (đơn hàng + chi tiết + trừ kho + cộng điểm)
- Tự khởi tạo database và dữ liệu mẫu khi deploy

---

## 5. Database

### Mặc định: H2 file (không cần cài gì)

`src/main/resources/db.properties`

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

---

## 6. Cấu trúc thư mục

```
pawmart-jsp/
├── pom.xml                       ← khai báo thư viện
├── HUONG-DAN-CODE.md             ← GIẢI THÍCH CODE + câu hỏi bảo vệ (đọc file này!)
└── src/main/
    ├── java/vn/pawmart/
    │   ├── model/                ← Product, Category, User, Order, OrderItem, CartLine
    │   ├── dao/                  ← SQL: ProductDAO, CategoryDAO, UserDAO, OrderDAO
    │   ├── servlet/              ← controller phía khách (10 servlet)
    │   ├── servlet/admin/        ← controller phía quản trị (6 servlet)
    │   ├── filter/               ← Encoding, CommonData, Auth, Admin
    │   ├── listener/             ← DatabaseInitializer (tạo bảng + seed lần đầu)
    │   └── util/                 ← DBConnection, PasswordUtil, CartUtil, WebUtil
    ├── resources/
    │   ├── db.properties         ← cấu hình database
    │   └── sql/                  ← schema.sql, seed.sql
    └── webapp/
        ├── WEB-INF/web.xml       ← khai báo trang lỗi
        ├── WEB-INF/views/        ← toàn bộ JSP (không truy cập trực tiếp bằng URL)
        ├── assets/style.css
        └── images/               ← ảnh sản phẩm SVG
```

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

---

## 10. Ghi chú khi bảo vệ đồ án

- Project cố tình **không dùng thư viện hỗ trợ** (không Hibernate, không Spring) để thấy rõ
  JDBC và Servlet hoạt động thế nào.
- Mọi câu SQL nằm trong `dao/`, mọi JSP nằm trong `WEB-INF/views/` — đúng mô hình MVC.
- Những chỗ đơn giản hoá (connection pool, thanh toán online, upload ảnh...) đã liệt kê ở
  cuối `HUONG-DAN-CODE.md`, kèm hướng nâng cấp — dùng để trả lời câu "nếu làm tiếp em sẽ làm gì".
