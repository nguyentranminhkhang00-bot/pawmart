# PawMart — Hướng dẫn đọc code (bản Servlet + JSP + JDBC)

Tài liệu này viết cho người **mới học Java Web**. Đọc từ trên xuống, mỗi mục chỉ 1–2 phút.
Nếu bạn hiểu hết file này, bạn hiểu toàn bộ project.

---

## 1. Mô hình MVC — 3 tầng, đừng học thuộc, hãy nhìn sơ đồ

```
Người dùng bấm link
        │
        ▼
┌──────────────────────────────────────────────────────┐
│ Filter  (lọc trước khi vào servlet)                  │
│   EncodingFilter   → ép UTF-8                        │
│   CommonDataFilter → nạp danh mục + số lượng giỏ     │
│   AuthFilter       → chưa đăng nhập thì đá về /login │
│   AdminFilter      → không phải ADMIN thì 403        │
└──────────────────────────────────────────────────────┘
        │
        ▼
┌──────────────────────────────────────────────────────┐
│ Servlet  (Controller — não của ứng dụng)             │
│   Đọc tham số → gọi DAO → đặt dữ liệu vào request    │
│   → forward sang JSP                                 │
└──────────────────────────────────────────────────────┘
        │
        ▼
┌──────────────────────────────────────────────────────┐
│ DAO  (Model — chỉ nói chuyện với database)           │
│   Viết SQL, dùng PreparedStatement, trả về đối tượng │
│   Java (Product, User, Order...)                     │
└──────────────────────────────────────────────────────┘
        │
        ▼
┌──────────────────────────────────────────────────────┐
│ JSP  (View — chỉ hiển thị, KHÔNG viết SQL)            │
│   Nhận dữ liệu qua ${...} và in ra HTML              │
└──────────────────────────────────────────────────────┘
```

**Câu thần chú:** *Servlet quyết định, DAO truy vấn, JSP trình bày.*

| Tầng | Thư mục | Nhiệm vụ | KHÔNG được làm |
|---|---|---|---|
| Controller | `servlet/` | nhận request, kiểm tra dữ liệu, gọi DAO, chọn trang JSP | viết SQL, viết HTML dài |
| Model | `model/`, `dao/` | dữ liệu + truy vấn database | biết gì về HTTP |
| View | `frontend/WEB-INF/views/` | in HTML từ dữ liệu có sẵn | gọi DAO, mở connection |

---

## 2. Đi theo một request cụ thể (quan trọng nhất)

Giả sử người dùng vào `GET /pawmart/products?q=Royal&sort=price_asc`.

**Bước 1 — Tomcat nhận request**, thấy đường dẫn `/products`.
Tomcat tìm servlet nào được khai báo `@WebServlet("/products")` → đó là `ProductListServlet`.

**Bước 2 — Các filter chạy trước** (theo thứ tự khai báo):
- `EncodingFilter`: `request.setCharacterEncoding("UTF-8")` để tiếng Việt không lỗi font.
- `CommonDataFilter`: nạp `categories` (menu) và `cartCount` (số trên icon giỏ).
- AuthFilter/AdminFilter **không** chạy vì `/products` không nằm trong danh sách bảo vệ.

**Bước 3 — `ProductListServlet.doGet()`** chạy:
```java
String keyword = req.getParameter("q");            // "Royal"
String sort    = req.getParameter("sort");         // "price_asc"
int page       = WebUtil.parseInt(req.getParameter("page"), 1);
int total      = productDAO.count(keyword, null, null);   // đếm để chia trang
List<Product> products = productDAO.search(keyword, null, null, sort, offset, 9);
req.setAttribute("products", products);            // gửi dữ liệu sang JSP
req.getRequestDispatcher("/WEB-INF/views/products.jsp").forward(req, resp);
```

**Bước 4 — `ProductDAO.search()`** dựng câu SQL động:
```java
SELECT ... FROM products p JOIN categories c ON c.id = p.category_id
WHERE p.active = TRUE AND (p.name LIKE ? OR p.brand LIKE ?)
ORDER BY p.price ASC LIMIT ? OFFSET ?
```
Các dấu `?` được gán giá trị bằng `ps.setObject(...)`. Nhờ vậy người dùng gõ gì vào ô tìm kiếm
cũng **không phá được SQL** (chống SQL injection).

**Bước 5 — `products.jsp`** in HTML:
```jsp
<c:forEach var="p" items="${products}">
    <%@ include file="/WEB-INF/views/parts/product-card.jsp" %>
</c:forEach>
```
Vòng lặp này lặp đúng số sản phẩm servlet gửi sang, mỗi sản phẩm vẽ 1 thẻ `<article class="product-card">`.

**Bước 6 — Tomcat trả HTML** về trình duyệt. Xong.

> Vì sao JSP nằm trong `WEB-INF`? Vì thư mục `WEB-INF` **không truy cập trực tiếp bằng URL** được.
> Người dùng bắt buộc phải đi qua servlet, servlet mới có dữ liệu. Đây là cách bảo vệ View.

---

## 3. Thư mục và từng file (backend / frontend tách riêng)

Dự án chia làm 2 thư mục gốc: **`backend/`** (Java + SQL + cấu hình) và **`frontend/`** (JSP + CSS + JS + ảnh).
`pom.xml` ở gốc `pawmart-jsp/` trỏ Maven vào 2 thư mục này nên vẫn build ra 1 file `pawmart.war`.

```
pawmart-jsp/
├── pom.xml                          ← khai báo thư viện + sourceDirectory=backend, warSourceDirectory=frontend
├── mvnw, mvnw.cmd, .mvn/            ← Maven Wrapper
├── README.md
├── HUONG-DAN-CODE.md
│
├── backend/                         ← BACKEND
│   └── src/main/
│       ├── java/vn/pawmart/
│       │   ├── model/               ← lớp dữ liệu thuần (id, tên, giá...)
│       │   │   ├── Category.java, Product.java, User.java, CartLine.java
│       │   │   ├── Order.java       ← có getStatusLabel() tiếng Việt, updatedAt
│       │   │   ├── OrderItem.java, Voucher.java, UserAddress.java
│       │   │   ├── Payment.java, OrderAdminNote.java
│       │   │   ├── ProductDeleteAudit.java
│       │   │   └── RevenuePoint.java ← 1 mốc doanh thu cho dashboard ngày/tháng/năm
│       │   ├── dao/                 ← SQL nằm ở đây
│       │   │   ├── CategoryDAO.java, UserDAO.java
│       │   │   ├── ProductDAO.java  ← tìm kiếm, lọc, phân trang, CRUD, xoá mềm, top bán chạy
│       │   │   ├── OrderDAO.java    ← create()/cancel()/adminUpdateStatus()/doanh thu, transaction
│       │   │   ├── VoucherDAO.java  ← kiểm tra & trừ lượt voucher trong transaction
│       │   │   ├── AddressDAO.java  ← sổ địa chỉ giao hàng
│       │   │   ├── PaymentDAO.java  ← tạo payment PENDING, xác nhận PAID, lịch sử
│       │   │   ├── OrderNoteDAO.java ← ghi chú nội bộ (chỉ thêm)
│       │   │   └── ProductAuditDAO.java ← ghi audit xoá mềm/khôi phục
│       │   ├── servlet/             ← controller phía khách
│       │   │   ├── HomeServlet.java, ProductListServlet.java, ProductDetailServlet.java
│       │   │   ├── CartServlet.java, CheckoutServlet.java
│       │   │   ├── LoginServlet.java, RegisterServlet.java, LogoutServlet.java
│       │   │   ├── AccountServlet.java, AddressServlet.java
│       │   │   ├── OrderDetailServlet.java, OrderCancelServlet.java
│       │   │   ├── PaymentServlet.java
│       │   │   └── VoucherServlet.java
│       │   ├── servlet/admin/       ← controller phía quản trị
│       │   │   ├── AdminDashboardServlet.java
│       │   │   ├── AdminProductServlet.java, AdminProductFormServlet.java
│       │   │   ├── AdminProductSaveServlet.java, AdminProductAuditServlet.java
│       │   │   ├── AdminOrderServlet.java, AdminOrderStatusServlet.java
│       │   │   ├── AdminOrderNoteServlet.java
│       │   │   ├── AdminVoucherServlet.java
│       │   │   └── AdminPaymentServlet.java
│       │   ├── filter/
│       │   │   ├── EncodingFilter.java, CommonDataFilter.java
│       │   │   ├── AuthFilter.java  ← bảo vệ /checkout, /account, /addresses, /orders, /payments...
│       │   │   └── AdminFilter.java
│       │   ├── listener/
│       │   │   └── DatabaseInitializer.java  ← tạo/nâng cấp bảng + nạp dữ liệu mẫu
│       │   └── util/
│       │       ├── DBConnection.java, PasswordUtil.java, WebUtil.java
│       │       ├── CartUtil.java    ← tính tiền, phí ship (giỏ vẫn trong session)
│       │       └── OrderStatusRules.java ← ma trận chuyển trạng thái đơn hợp lệ
│       └── resources/
│           ├── db.properties        ← cấu hình database
│           └── sql/
│               ├── schema.sql       ← CREATE TABLE (+ tự nâng cấp cột/bảng mới)
│               └── seed.sql         ← 6 danh mục + 16 sản phẩm
│
└── frontend/                        ← FRONTEND
    ├── WEB-INF/web.xml              ← khai báo trang lỗi 404/500, session-timeout
    ├── WEB-INF/views/               ← toàn bộ JSP (24 file), không truy cập trực tiếp bằng URL
    │   ├── *.jsp                    ← trang khách: home, products, product-detail, cart,
    │   │                              checkout, login, register, account, payments, vouchers...
    │   ├── admin/*.jsp              ← dashboard, products, product-form, orders, vouchers,
    │   │                              payments, product-audit
    │   └── parts/*.jsp              ← header, footer, admin-nav, product-card
    ├── assets/
    │   ├── style.css                ← CSS thuần
    │   └── app.js                   ← JS thuần (menu, sao chép mã, xoá từ khoá)
    └── images/                      ← favicon.svg + products/*.svg
```

---

## 4. Servlet — hiểu 5 điều này là đủ

**(1) Servlet là một class Java nhận request HTTP.** Khai báo bằng annotation:

```java
@WebServlet("/login")              // URL nào sẽ gọi class này
public class LoginServlet extends HttpServlet {
```

Không cần khai báo trong `web.xml` nữa — annotation tự đăng ký.

**(2) Có 2 hàm chính:**

| Hàm | Khi nào chạy | Dùng cho |
|---|---|---|
| `doGet()` | người dùng mở link, bấm nút quay lại | hiển thị dữ liệu |
| `doPost()` | submit form `method="post"` | thêm/sửa/xoá, đăng nhập |

**(3) Vòng đời:** Tomcat tạo **một** object servlet duy nhất khi khởi động (`init()`), dùng lại cho
mọi request (nên **không** để dữ liệu riêng của người dùng vào biến thành viên — phải dùng session
hoặc biến local), và gọi `destroy()` khi tắt. Vì vậy `private final ProductDAO productDAO = new ProductDAO();`
là an toàn: DAO không giữ trạng thái.

**(4) Chuyển trang có 2 cách, đừng lẫn:**

```java
// forward: giữ nguyên URL, servlet đưa dữ liệu sang JSP  → dùng khi HIỂN THỊ
req.getRequestDispatcher("/WEB-INF/views/cart.jsp").forward(req, resp);

// redirect: trình duyệt nhận 302 và gọi URL mới → dùng SAU KHI GHI DỮ LIỆU (PRG)
resp.sendRedirect(req.getContextPath() + "/cart");
```

Vì sao sau khi thêm vào giỏ phải redirect? Nếu forward, người dùng bấm F5 trình duyệt sẽ
**gửi lại form** (thêm 2 lần). Mẫu này gọi là **PRG: Post → Redirect → Get**.

**(5) Truyền dữ liệu sang JSP bằng `request attribute`, không phải biến static:**

```java
req.setAttribute("products", products);   // đặt
```
```jsp
<c:forEach var="p" items="${products}">   // lấy
```

---

## 5. JSP + JSTL — chỉ cần 8 thẻ

| Thẻ | Việc nó làm | Ví dụ trong project |
|---|---|---|
| `${...}` | in giá trị (EL) | `${product.name}` |
| `<c:out>` | in và **escape** HTML (chống XSS) | `<c:out value="${p.name}"/>` |
| `<c:if>` | if | `<c:if test="${p.onSale}">` |
| `<c:choose>/<c:when>/<c:otherwise>` | if/else if/else | chọn nhãn trạng thái đơn |
| `<c:forEach>` | for | lặp sản phẩm, danh mục |
| `<fmt:formatNumber>` | định dạng số | `150000` → `150.000` |
| `<jsp:include>` | nhúng header/footer | `<jsp:include page=".../header.jsp"/>` |
| `<%@ include file="..." %>` | nhúng **lúc biên dịch** | nhúng `product-card.jsp` trong vòng lặp |

Khác nhau: `jsp:include` nhúng lúc **chạy** (mỗi trang là 1 phần riêng, dùng được biến request),
`<%@ include %>` nhúng lúc **biên dịch** (dán code vào, nhanh hơn, dùng được biến `p` của vòng lặp).

`product-card.jsp` dùng `<%@ include %>` chính vì nó cần biến `p` của `<c:forEach>` bên ngoài.

---

## 6. Session và giỏ hàng

HTTP **không nhớ** ai vừa gửi request. Vì vậy Tomcat tạo `JSESSIONID` (cookie) và giữ một
`HttpSession` trên server. Mọi thứ trong session tồn tại đến khi đóng trình duyệt / hết 60 phút.

```java
// Đăng nhập xong:
session.setAttribute("user", user);          // header.jsp đọc ${sessionScope.user}

// Giỏ hàng: Map<productId, quantity>
Map<Integer, Integer> cart = CartUtil.getCart(session);
cart.put(5, 2);                              // sản phẩm 5, số lượng 2
```

**Vì sao giỏ là `Map<Integer,Integer>` mà không phải `List<Product>`?**
Vì khi khách bấm "thêm" cùng một sản phẩm 2 lần, ta chỉ cần tăng số lượng: `cart.get(id) + 1`.
Nếu lưu `List` thì phải dò từng phần tử. Và giỏ **không lưu database** vì nó chỉ là tạm;
chỉ khi đặt hàng mới ghi vào bảng `orders` + `order_items`.

Giỏ chỉ chứa **id + số lượng**; tên/giá/ảnh luôn đọc lại từ DB lúc hiển thị
(`CartUtil.getLines`). Nhờ vậy nếu admin đổi giá, giỏ hiện giá mới — không bị dữ liệu cũ.

---

## 7. JDBC — mẫu code dùng đi dùng lại

Mọi hàm DAO đều có dạng:

```java
public Product findById(int id) {
    String sql = "SELECT ... FROM products WHERE id = ?";

    try (Connection conn = DBConnection.getConnection();        // 1. mở kết nối
         PreparedStatement ps = conn.prepareStatement(sql)) {   // 2. chuẩn bị câu SQL

        ps.setInt(1, id);                                       // 3. gán tham số
        try (ResultSet rs = ps.executeQuery()) {                 // 4. chạy SELECT
            if (rs.next()) {                                    // 5. đọc từng dòng
                return mapProduct(rs);
            }
        }
    } catch (SQLException e) {
        throw new RuntimeException("Lỗi...", e);
    }
    return null;
}
```

4 điều cần nhớ:

1. **`try (...)` là try-with-resources**: tự động `close()` cả `Connection`, `PreparedStatement`,
   `ResultSet` kể cả khi có exception. Không đóng connection → Tomcat hết connection pool → treo web.
2. **`?` + `setXxx()` thay vì nối chuỗi.** Nối chuỗi kiểu
   `"WHERE email = '" + email + "'"` sẽ bị chèn `' OR '1'='1` và mất tài khoản.
3. **`SELECT` dùng `executeQuery()`** trả về `ResultSet` (có `next()`), **`INSERT/UPDATE/DELETE`
   dùng `executeUpdate()`** trả về số dòng bị ảnh hưởng.
4. **Kết quả là đối tượng Java**, không phải `ResultSet` đem đi khắp nơi. Hàm `mapProduct(rs)`
   chuyển 1 dòng thành 1 object `Product` rồi đóng `ResultSet`.

### Transaction — chỗ hay bị hỏi

Đặt hàng (`OrderDAO.create()`) ghi/ sửa nhiều bảng trong **một** transaction:
`orders` → `order_items` → trừ `products.stock` (kèm điều kiện `stock >= ?` và `active = TRUE AND deleted = FALSE`)
→ trừ `users.points` (nếu dùng điểm) → kiểm tra lại voucher lần cuối (`VoucherDAO`) → tạo `payments` PENDING.
Nếu bất kỳ bước nào lỗi (hết hàng, voucher vừa hết lượt, điểm không đủ...) thì rollback toàn bộ:

```java
conn.setAutoCommit(false);   // tắt tự lưu
... INSERT order, INSERT items, UPDATE stock, UPDATE points, INSERT payment ...
conn.commit();               // tất cả cùng thành công
// nếu có lỗi → conn.rollback();  huỷ sạch
```

Các nghiệp vụ nhiều bước khác cũng dùng transaction:
- **Huỷ đơn PENDING** (`OrderDAO.cancel`): đổi trạng thái + hoàn `stock`/`sold_count` + hoàn `users.points`.
- **Admin đổi trạng thái** (`OrderDAO.adminUpdateStatus`): kiểm tra ma trận `OrderStatusRules`, cập nhật `status` + `updated_at`.
- **Sổ địa chỉ** (`AddressDAO`): đặt mặc định mới thì bỏ mặc định cũ trong cùng transaction.
- **Xoá mềm sản phẩm + audit** (`ProductAuditDAO`): cập nhật `deleted`/lý do và ghi `product_delete_audit` cùng lúc.

Đây là **tính nguyên tử (atomicity)** của transaction — bài giảng CSDL gọi là ACID.

---

## 8. Filter — code dùng chung chạy trước mọi trang

`AuthFilter` khai báo (rút gọn):

```java
@WebFilter(urlPatterns = {"/checkout", "/account", "/account/addresses", "/orders",
        "/payments", "/order-cancel"})
```

Nghĩa là các đường dẫn này bị chặn nếu `session.getAttribute("user") == null`:

```java
resp.sendRedirect(req.getContextPath() + "/login?next=" + URLEncoder.encode(next, "UTF-8"));
```

Sau khi đăng nhập, `LoginServlet` đọc `next` và quay lại đúng trang khách muốn vào.
Hàm `safeNext()` chặn trường hợp `next=https://evil.com` (lỗi **open redirect**).

`AdminFilter` kiểm tra thêm `user.isAdmin()`, nếu không phải ADMIN thì trả **403 Forbidden**
(chứ không phải 404) vì người dùng đã đăng nhập nhưng không đủ quyền.

`CommonDataFilter` là mẹo giảm lặp code: mọi trang đều cần menu danh mục và số lượng giỏ,
thay vì 16 servlet đều phải `setAttribute`, ta đặt 1 lần trong filter.

---

## 9. Bảo mật trong project (nói được là điểm cộng)

| Vấn đề | Cách xử lý | File |
|---|---|---|
| Mật khẩu lưu thô | băm BCrypt, không thể dịch ngược | `PasswordUtil` |
| SQL injection | `PreparedStatement` + `?` | tất cả DAO |
| XSS | `<c:out>` escape HTML khi in dữ liệu người dùng | JSP |
| Chưa đăng nhập vào trang riêng | `AuthFilter` (gồm cả `/payments`, `/account/addresses`, `/order-cancel`) | filter |
| Khách thường vào `/admin` | `AdminFilter` trả 403; `Admin*Servlet` cũng kiểm tra quyền | filter, servlet |
| Xem đơn của người khác | so `order.getUserId() != user.getId()` (trừ admin) → 403 | `OrderDetailServlet` |
| Xem lịch sử thanh toán người khác | `PaymentDAO` chỉ truy vấn theo `userId` của session | `PaymentServlet` |
| Sửa giỏ quá tồn kho | `Math.min(quantity, product.getStock())` ở CartServlet + kiểm tra lại lúc checkout | `CartServlet`, `CheckoutServlet` |
| Hai khách mua cùng sản phẩm cuối / dùng quá điểm | transaction + `UPDATE ... WHERE stock >= ?` + khoá user, kiểm tra số dòng cập nhật | `OrderDAO` |
| Dùng voucher quá lượt / quá số lần mỗi khách / hết hạn | kiểm tra trong transaction (`VoucherDAO`), đếm đơn không tính CANCELLED | `VoucherDAO`, `OrderDAO` |
| Voucher giảm quá giá trị đơn | giới hạn `<= subtotal`, có thêm `maxDiscountAmount` cho loại PERCENT | `CheckoutServlet`, `OrderDAO` |
| Sản phẩm đã xoá mềm vẫn mua được | lọc `deleted = FALSE` ở trang khách, chặn thêm giỏ & trừ kho | `ProductDAO`, `CartServlet`, `OrderDAO` |
| Trạng thái đơn nhảy cóc / sửa đơn đã kết thúc | ma trận `OrderStatusRules` kiểm tra cả servlet và DAO | `OrderStatusRules`, `OrderDAO` |
| Xác nhận thanh toán sai loại / lần 2 | chỉ `BANK_TRANSFER` + `PENDING` → `PAID`, ghi `paid_at`, `confirmed_by` | `PaymentDAO`, `AdminPaymentServlet` |
| Open redirect | `safeNext()` chỉ nhận đường dẫn bắt đầu bằng `/` | `LoginServlet` |
| Lỗi font tiếng Việt | `EncodingFilter` + `charset=UTF-8` | filter, JSP |

BCrypt có **salt** ngẫu nhiên nên hai người cùng mật khẩu `123456` sẽ có 2 chuỗi hash khác nhau —
đó là lý do không thể tra bảng hash có sẵn để đoán mật khẩu.

---

## 10. Đọc code theo thứ tự này (30–45 phút là hiểu)

1. `model/Product.java` — xem `getEffectivePrice()`: giá bán = `salePrice` nếu có, không thì `price`.
2. `util/DBConnection.java` — 20 dòng, hiểu cách mở kết nối.
3. `dao/ProductDAO.java` → hàm `findById()` và `mapProduct()`. Đây là khuôn mẫu của mọi DAO.
4. `servlet/ProductListServlet.java` — xem cách đọc `q`, `category`, `page` và tính phân trang.
5. `frontend/WEB-INF/views/products.jsp` + `parts/product-card.jsp` — xem dữ liệu hiện ra thế nào.
6. `servlet/CartServlet.java` + `util/CartUtil.java` — giỏ hàng trong session.
7. `servlet/CheckoutServlet.java` + `dao/OrderDAO.create()` — luồng đặt hàng, voucher, điểm và transaction.
8. `filter/AuthFilter.java` → `servlet/LoginServlet.java` — đăng nhập và chặn trang.
9. `listener/DatabaseInitializer.java` — vì sao chạy lần đầu đã có dữ liệu, và cách nâng cấp DB cũ.
10. `servlet/admin/*` — CRUD sản phẩm, đổi trạng thái đơn, voucher, thanh toán, ghi chú.
11. `util/OrderStatusRules.java` → `OrderDAO.adminUpdateStatus()` — ma trận trạng thái đơn.
12. `dao/AddressDAO.java`, `PaymentDAO.java`, `OrderNoteDAO.java`, `ProductAuditDAO.java` — phần port từ DACS2.
13. `servlet/admin/AdminDashboardServlet.java` + `OrderDAO.revenueBy*()` — doanh thu ngày/tháng/năm.

---

## 11. Câu hỏi bảo vệ thường gặp — trả lời mẫu

**1. MVC là gì? Project của em thể hiện thế nào?**
Model–View–Controller là cách tách 3 việc: dữ liệu, giao diện, điều khiển.
Trong project: `model/` + `dao/` là Model, `WEB-INF/views/*.jsp` là View, `servlet/` là Controller.
Ví dụ khi xem sản phẩm, `ProductDetailServlet` nhận `id`, gọi `ProductDAO.findById()`, gửi sang
`product-detail.jsp`. JSP không có một dòng SQL nào.

**2. Servlet và JSP khác nhau thế nào?**
Servlet là class Java, mạnh về xử lý logic nhưng viết HTML rất cực. JSP là trang HTML được
Tomcat biên dịch thành servlet, mạnh về hiển thị. Nên chia: servlet xử lý, JSP hiển thị.

**3. Vòng đời servlet?**
`init()` một lần khi Tomcat khởi động → `service()` (tự gọi `doGet`/`doPost`) cho mỗi request →
`destroy()` khi tắt. Một object servlet phục vụ nhiều request nên phải tránh biến thành viên
dùng chung.

**4. `forward` và `redirect` khác gì?**
`forward` xảy ra phía server, URL không đổi, request và attribute còn nguyên. `redirect` trả 302,
trình duyệt gửi request mới, attribute mất. Dùng forward để hiển thị, redirect sau khi ghi dữ liệu
(PRG) để F5 không gửi lại form.

**5. Session hoạt động thế nào? Giỏ hàng lưu ở đâu?**
Tomcat tạo `JSESSIONID` lưu ở cookie, dữ liệu session nằm trên server. Giỏ hàng là
`Map<Integer,Integer>` (id sản phẩm → số lượng) đặt trong session, không lưu database vì chỉ tạm thời.

**6. Vì sao dùng `PreparedStatement` mà không `Statement`?**
`PreparedStatement` tách câu SQL khỏi dữ liệu nên chống SQL injection, và được database
chuẩn bị trước nên chạy nhanh hơn khi gọi nhiều lần.

**7. Transaction dùng ở đâu?**
Trong `OrderDAO.create()`. Một lần đặt hàng phải ghi `orders`, ghi `order_items`, trừ `stock`,
trừ `points` (nếu dùng), kiểm tra lại voucher và tạo `payments` PENDING. Tắt auto-commit, nếu một bước lỗi
thì `rollback()` để không có đơn "nửa vời". Huỷ đơn, đổi trạng thái, sổ địa chỉ, xoá mềm + audit cũng chạy transaction.

**8. Filter khác servlet ở đâu?**
Filter chạy trước servlet và có thể chặn request (`chain.doFilter` không gọi). Dùng cho việc
chung: UTF-8, dữ liệu menu, kiểm tra đăng nhập/phân quyền.

**9. Làm sao biết người dùng là admin?**
Cột `users.role` có giá trị `ADMIN`/`CUSTOMER`. Khi đăng nhập, cả object `User` được đặt vào
session; `AdminFilter` gọi `user.isAdmin()`.

**10. Mật khẩu có bị lộ không?**
Không. Database chỉ lưu hash BCrypt có salt, ví dụ `$2a$10$...`. Khi đăng nhập, dùng
`BCrypt.checkpw(mậtKhẩuNgườiDùngNhập, hash)` để so sánh. Không thể dịch hash ngược thành mật khẩu.

**11. Nếu hai khách cùng mua sản phẩm cuối cùng thì sao?**
`OrderDAO.create()` trừ kho bằng câu có điều kiện:
`UPDATE products SET stock = stock - ?, sold_count = sold_count + ? WHERE id = ? AND stock >= ? AND active = TRUE AND deleted = FALSE`.
Nếu số dòng cập nhật = 0 thì báo lỗi và rollback toàn bộ đơn. Với điểm, DAO khoá dòng user
(`SELECT points FROM users WHERE id = ? FOR UPDATE`) rồi kiểm tra số dư ngay trong transaction.

**12. Tại sao ảnh sản phẩm lưu đường dẫn chứ không lưu file vào database?**
Database chỉ nên lưu text/số. Ảnh là file nặng, lưu vào ổ đĩa (hoặc cloud) và lưu đường dẫn
`/images/products/p1.svg` trong cột `image`. Như vậy query nhẹ hơn rất nhiều.

**13. Dữ liệu mẫu được nạp khi nào?**
`DatabaseInitializer` là `ServletContextListener`, chạy một lần khi Tomcat start: tạo bảng nếu
chưa có, nâng cấp cột/bảng mới cho DB cũ (`upgradeSchema()`), nếu bảng `products` trống thì chạy
`seed.sql`, nếu bảng `users` trống thì tạo 2 tài khoản (admin và demo) với mật khẩu băm BCrypt,
và bù các voucher mẫu còn thiếu tên (`WELCOME15`, `PAW10`, `GIAM20`).

**14. Vì sao `category_id` là khoá ngoại? Xoá danh mục thì sao?**
Để đảm bảo mỗi sản phẩm thuộc một danh mục có thật. Project không cho xoá danh mục; sản phẩm
muốn "xoá" thì dùng `active = FALSE` (xoá mềm) để lịch sử đơn hàng cũ vẫn đúng.

**15. Muốn thêm chức năng đánh giá sản phẩm thì làm sao?**
Thêm bảng `reviews(id, product_id, user_id, rating, comment, created_at)`, thêm `ReviewDAO`
theo đúng khuôn mẫu DAO hiện có, thêm servlet `POST /review` kiểm tra đã đăng nhập và đã mua hàng,
rồi hiển thị bằng `<c:forEach>` trong `product-detail.jsp`. Không cần đổi kiến trúc.

**16. Ma trận chuyển trạng thái đơn hoạt động thế nào?**
`OrderStatusRules` quy định: `PENDING → CONFIRMED | CANCELLED`; `CONFIRMED → SHIPPING`;
`SHIPPING → COMPLETED`; `COMPLETED` và `CANCELLED` là trạng thái kết thúc (không chuyển tiếp).
Khách chỉ được tự huỷ khi đơn còn `PENDING` (`OrderCancelServlet`). Admin đổi trạng thái qua
`AdminOrderStatusServlet`, DAO cập nhật có điều kiện `WHERE id = ? AND status = ?` để tránh ghi đè.

**17. Voucher được kiểm tra những gì? Cách tính lượt dùng?**
Mã được chuẩn hoá chữ hoa, không trùng; `discountValue > 0`, PERCENT ≤ 100; `minOrder ≥ 0`;
`start_date ≤ expiry_date`; `usageLimit`/`maxUsesPerCustomer` > 0 nếu nhập; `maxDiscountAmount` > 0 nếu nhập.
Lượt đã dùng **không lưu cột riêng** mà đếm từ bảng `orders` (bỏ đơn `CANCELLED`) nên huỷ đơn tự hoàn lượt.
PERCENT có thể bị chặn bởi `maxDiscountAmount`; cả hai loại đều không giảm quá giá trị hàng (`subtotal`).
Giới hạn mỗi khách đếm số đơn của đúng `userId` dùng mã đó (trừ CANCELLED). Việc kiểm tra lần cuối chạy
trong transaction tạo đơn để tránh 2 tab cùng dùng một lượt cuối.

**18. Xoá mềm sản phẩm khác xoá cứng thế nào?**
Xoá mềm chỉ đặt `products.deleted = TRUE` (kèm lý do) nên lịch sử `order_items` cũ vẫn giữ nguyên.
Sản phẩm bị ẩn khỏi trang khách (`ProductDAO` lọc `deleted = FALSE`), không xem chi tiết được (404)
và không thêm được vào giỏ. Admin khôi phục bằng `deleted = FALSE`; mọi lần xoá/khôi phục ghi vào
`product_delete_audit` (ai làm, lúc nào, lý do) và không sửa/xoá bản ghi audit.

**19. Ghi chú nội bộ và thanh toán được lưu thế nào?**
`order_admin_notes` chỉ admin đọc thấy (khách xem chi tiết đơn không thấy khối này), chỉ cho thêm mới,
lưu `admin_id`, `admin_name`, `created_at`. Mỗi đơn tạo 1 dòng `payments` ở trạng thái `PENDING` trong
cùng transaction đặt hàng. Admin chỉ xác nhận được giao dịch `BANK_TRANSFER` đang `PENDING` → `PAID`
(kèm `paid_at`, `confirmed_by`); xác nhận lần 2 hoặc COD sẽ bị từ chối. Khách xem lịch sử tại `/payments`
(chỉ giao dịch của chính mình).

**20. Dashboard tính doanh thu thế nào?**
Chỉ cộng các đơn có `status = 'COMPLETED'` (đơn huỷ/chưa xong không tính). `OrderDAO` có
`revenueByDay(year)`, `revenueByMonth(year)`, `revenueByYear()` nhóm theo ngày/tháng/năm của
`orders.created_at`; `AdminDashboardServlet` kiểm tra tham số `year` (năm hợp lệ, sai thì fallback năm hiện tại)
và đưa sang `admin/dashboard.jsp` cùng thống kê sản phẩm + top bán chạy.

---

## 12. Những chỗ cố tình làm đơn giản (nói trước khi bị hỏi)

| Chỗ | Hiện tại | Bản thật sẽ làm |
|---|---|---|
| Connection | mở mới mỗi lần gọi DAO | dùng connection pool (HikariCP) |
| Giỏ hàng | trong session | lưu DB để đăng nhập máy khác vẫn còn giỏ |
| Thanh toán | COD / chuyển khoản ghi nhận tay | tích hợp VNPay/MoMo |
| Tìm kiếm | `LIKE %...%` | full-text search |
| Ảnh sản phẩm | file SVG có sẵn | upload ảnh, lưu cloud |
| Phân quyền | 2 role | phân quyền chi tiết theo chức năng |
| CSRF token | form chưa có token chống CSRF | thêm token ẩn + kiểm tra ở filter |
| Biến thể sản phẩm | 1 giá/tồn kho cho mỗi sản phẩm | bảng product variants/SKU như DACS2 |
| Phạm vi port DACS2 | 7 nhóm tính năng backend chính | không port product variants, REST/auth riêng, giỏ DB |

Nói được bảng này chứng tỏ bạn hiểu giới hạn của đồ án — giảng viên rất thích điều đó.

---

## 13. Đối chiếu 14 ý feedback của giảng viên (đợt rà soát giao diện)

| # | Ý kiến | Đã xử lý trong bản nộp |
|---|---|---|
| 1 | Trang chủ có mục Mã giảm giá nhưng không xem/chọn được tất cả voucher | Thêm mục **Mã giảm giá** ở trang chủ + link "Xem tất cả voucher →" sang trang `/vouchers` hiện mọi mã còn hạn, mỗi mã có nút Sao chép (`vouchers.jsp`, `VoucherServlet`) |
| 2 | Thêm mã không thấy tất cả mã đã có, phụ thuộc nhập tay | Admin có trang `/admin/vouchers`: bảng liệt kê **mọi** mã (kể cả đã tắt/hết hạn) + form thêm + nút bật/tắt (`AdminVoucherServlet`, `admin/vouchers.jsp`). Mã mẫu nạp sẵn lúc khởi động (`DatabaseInitializer.seedVouchers`) nên không phải nhập tay từ đầu |
| 3 | Icon banner trang chủ đè lên dòng mô tả | `.hero-text` thêm `min-width: 0`, `.hero-art` giữ nguyên kích thước riêng; cỡ màn hình trung gian (≤1100px) icon tự thu nhỏ, ≤900px xếp xuống dưới chữ (`style.css`) |
| 4 | Tích điểm vô dụng, không có trong mô tả đầu | **Cho tiêu điểm thật**: ở checkout nhập số điểm muốn dùng (1 điểm = 1.000đ), server kiểm tra số dư + không vượt giá trị đơn, trừ điểm trong cùng transaction đặt hàng (`CheckoutServlet`, `OrderDAO.create`). Trang chủ/bài đăng ký bỏ lời hứa "đổi điểm thành voucher", ghi rõ dùng trừ tiền |
| 5 | Phân hạng thành viên cũng vậy | Web **không có** phân hạng — chỉ có thẻ PawMart Club hiện số điểm. Đã rà soát toàn bộ JSP, không còn chữ nào hứa hạng thành viên |
| 6 | Khung "Giao đến: TP.HCM" nhỏ và vô dụng | Đã bỏ khỏi topbar, thay bằng **Hotline + giờ hỗ trợ** (thông tin khách cần thật). Địa chỉ giao do khách nhập ở từng đơn (`checkout.jsp`) hoặc sửa SĐT/họ tên ở tài khoản |
| 7 | "Xem tất cả" ở mục danh mục lại ra toàn bộ sản phẩm, sai logic | Link đó đổi nhãn thành **"Xem tất cả sản phẩm →"** cho đúng ý định; các thẻ danh mục bấm vào lọc đúng danh mục (`/products?category=id`) như cũ |
| 8 | Tính năng Yêu thích vô dụng | Bản nộp **không có** tính năng Yêu thích (không có nút tim) — tính năng này chỉ có ở bản React cũ, đã không mang sang bản JSP |
| 9 | Tính năng Tạp chí không có trong mô tả đầu | Bản nộp **không có** Tạp chí/Blog — đã rà soát, không còn link nào trỏ tới trang không tồn tại |
| 10 | Danh mục cửa hàng vô dụng với shop online 1 cửa hàng | Bản nộp **không có** trang cửa hàng; thay vào đó footer ghi 1 địa chỉ kho/hotline. Toàn bộ link trong web đều mở được trang thật (đã rà soát, không còn `href="#"`) |
| 11 | Thanh tìm kiếm không gợi ý, không nút xoá, mobile hạn chế | Thêm **gợi ý tự điền** tên sản phẩm (`<datalist>` + `CommonDataFilter` đặt biến `searchNames`), nút **× xoá từ khoá** (`assets/app.js`), điện thoại ô tìm kiếm chiếm trọn hàng và cỡ chữ 16px tránh iPhone tự phóng to |
| 12 | Danh mục chỉ bán lẻ, thiếu đa dạng | Đúng với phạm vi đồ án: 6 danh mục / 16 sản phẩm bán lẻ là dữ liệu mẫu, thêm sản phẩm mới qua trang admin không cần sửa code. Câu trả lời bảo vệ: bán sỉ cần bảng giá theo số lượng — ngoài phạm vi mô tả đầu |
| 13 | Chuyển khoản còn hạn chế, không thực tế | Làm theo quy trình shop thật thu nhỏ: đơn chuyển khoản hiện **số tài khoản, số tiền, nội dung = mã đơn** kèm nút Sao chép từng dòng (`order-detail.jsp`). Nói thẳng trong giao diện: shop đối chiếu thủ công rồi xác nhận — cổng thanh toán tự động nằm ở mục 12 |
| 14 | Liên hệ Zalo ổn nhưng cần khai thác triệt để | Thêm **nút Zalo nổi** góc phải dưới mọi trang + dòng chat Zalo trong cột Liên hệ ở footer (`parts/footer.jsp`). Số điện thoại trong link là số demo — khi chạy thật thay bằng số/OA của shop |
