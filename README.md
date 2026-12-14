# PawMart — Website bán thức ăn & phụ kiện thú cưng

Đồ án Java Web viết bằng **Servlet + JSP + JDBC trên Tomcat 9** — đúng công nghệ môn học.
Frontend là **HTML + CSS + JavaScript cơ bản** (JSP chỉ là cách viết HTML có chèn dữ liệu
từ server, trình duyệt vẫn nhận HTML thuần). **Không dùng React, không dùng TypeScript,
không dùng Spring Boot / JPA.**

Toàn bộ code nằm trong thư mục [`pawmart-jsp/`](pawmart-jsp/).

---

## Chạy nhanh

Yêu cầu: **JDK 11+** và **Apache Tomcat 9** (không dùng Tomcat 10+ vì đổi sang `jakarta.*`).

```powershell
cd pawmart-jsp
.\mvnw.cmd clean package
Copy-Item .\target\pawmart.war "C:\đường\dẫn\tomcat\webapps\"
# bật Tomcat, rồi mở:
# http://localhost:8080/pawmart/
```

Lần chạy đầu tiên ứng dụng **tự tạo bảng và nạp dữ liệu mẫu** (H2 file, không cần cài
database). Muốn dùng MySQL thật chỉ cần sửa 4 dòng trong
[`pawmart-jsp/src/main/resources/db.properties`](pawmart-jsp/src/main/resources/db.properties).

Chi tiết từng bước: xem [`pawmart-jsp/README.md`](pawmart-jsp/README.md).

## Tài khoản demo

| Vai trò | Email | Mật khẩu |
|---|---|---|
| Quản trị | `admin@pawmart.vn` | `Admin@123` |
| Khách hàng | `demo@pawmart.vn` | `Demo@123` |

## Code viết bằng gì?

| Phần | File | Ghi chú |
|---|---|---|
| Giao diện (HTML) | `pawmart-jsp/src/main/webapp/WEB-INF/views/*.jsp` | 19 file JSP, viết như HTML thường, chỉ thêm vài thẻ JSTL để lặp dữ liệu |
| Giao diện (CSS) | `pawmart-jsp/src/main/webapp/assets/style.css` | CSS thuần, không Tailwind, không preprocessor |
| Xử lý web | `pawmart-jsp/src/main/java/vn/pawmart/servlet/` | Servlet nhận request, gọi DAO, đưa dữ liệu sang JSP |
| Database | `pawmart-jsp/src/main/java/vn/pawmart/dao/` | JDBC thuần + `PreparedStatement` |
| Cấu hình DB | `pawmart-jsp/src/main/resources/db.properties` | mặc định H2, có sẵn cấu hình MySQL để đổi |

> **Đọc code từ đâu?** Bắt đầu ở
> [`pawmart-jsp/HUONG-DAN-CODE.md`](pawmart-jsp/HUONG-DAN-CODE.md) — file này giải thích
> luồng chạy của web, vai trò từng thư mục và chuẩn bị sẵn câu hỏi bảo vệ.

## Chức năng

- **Khách hàng:** trang chủ, danh sách sản phẩm (tìm kiếm, lọc danh mục/chó-mèo, sắp xếp,
  phân trang), chi tiết sản phẩm, giỏ hàng, đặt hàng COD/chuyển khoản, đăng ký/đăng nhập,
  tài khoản + điểm tích luỹ + lịch sử đơn hàng.
- **Quản trị:** dashboard doanh thu, thêm/sửa/ngừng bán sản phẩm, lọc đơn hàng và đổi
  trạng thái đơn (Chờ xác nhận → Đã xác nhận → Đang giao → Hoàn thành / Đã huỷ).
