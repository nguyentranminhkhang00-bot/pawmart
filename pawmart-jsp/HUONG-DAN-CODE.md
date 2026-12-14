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
| View | `webapp/WEB-INF/views/` | in HTML từ dữ liệu có sẵn | gọi DAO, mở connection |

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

## 3. Thư mục và từng file

```
pawmart-jsp/
├── pom.xml                          ← khai báo thư viện (servlet, jstl, h2, jbcrypt)
└── src/main/
    ├── java/vn/pawmart/
    │   ├── model/                   ← lớp dữ liệu thuần (id, tên, giá...)
    │   │   ├── Category.java
    │   │   ├── Product.java         ← có getEffectivePrice() giá sau giảm
    │   │   ├── User.java            ← có isAdmin()
    │   │   ├── Order.java           ← có getStatusLabel() tiếng Việt
    │   │   ├── OrderItem.java
    │   │   └── CartLine.java        ← 1 dòng trong giỏ (sản phẩm + số lượng)
    │   ├── dao/                     ← SQL nằm ở đây
    │   │   ├── CategoryDAO.java
    │   │   ├── ProductDAO.java      ← tìm kiếm, lọc, phân trang, CRUD
    │   │   ├── UserDAO.java
    │   │   └── OrderDAO.java        ← create() chạy trong transaction
    │   ├── servlet/                 ← controller phía khách
    │   │   ├── HomeServlet.java
    │   │   ├── ProductListServlet.java
    │   │   ├── ProductDetailServlet.java
    │   │   ├── CartServlet.java
    │   │   ├── CheckoutServlet.java
    │   │   ├── LoginServlet.java
    │   │   ├── RegisterServlet.java
    │   │   ├── LogoutServlet.java
    │   │   ├── AccountServlet.java
    │   │   └── OrderDetailServlet.java
    │   ├── servlet/admin/           ← controller phía quản trị
    │   │   ├── AdminDashboardServlet.java
    │   │   ├── AdminProductServlet.java
    │   │   ├── AdminProductFormServlet.java
    │   │   ├── AdminProductSaveServlet.java
    │   │   ├── AdminOrderServlet.java
    │   │   └── AdminOrderStatusServlet.java
    │   ├── filter/
    │   │   ├── EncodingFilter.java
    │   │   ├── CommonDataFilter.java
    │   │   ├── AuthFilter.java
    │   │   └── AdminFilter.java
    │   ├── listener/
    │   │   └── DatabaseInitializer.java  ← tạo bảng + nạp dữ liệu mẫu lần đầu
    │   └── util/
    │       ├── DBConnection.java     ← đọc db.properties, mở Connection
    │       ├── PasswordUtil.java     ← băm/kiểm tra mật khẩu BCrypt
    │       ├── CartUtil.java         ← tính tiền, phí ship
    │       └── WebUtil.java          ← parseInt, sinh mã đơn
    ├── resources/
    │   ├── db.properties             ← cấu hình database
    │   └── sql/
    │       ├── schema.sql            ← CREATE TABLE
    │       └── seed.sql              ← 6 danh mục + 16 sản phẩm
    └── webapp/
        ├── WEB-INF/web.xml           ← khai báo trang lỗi 404/500, session-timeout
        ├── WEB-INF/views/            ← toàn bộ JSP
        ├── assets/style.css
        └── images/products/*.svg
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

`OrderDAO.create()` ghi vào 3 bảng: `orders`, `order_items`, và trừ `products.stock`, cộng `users.points`.
Nếu ghi đơn xong mà trừ kho lỗi thì dữ liệu sai. Vì vậy:

```java
conn.setAutoCommit(false);   // tắt tự lưu
... INSERT order, INSERT items, UPDATE stock, UPDATE points ...
conn.commit();               // tất cả cùng thành công
// nếu catch (SQLException) → conn.rollback();  huỷ sạch
```

Đây là **tính nguyên tử (atomicity)** của transaction — bài giảng CSDL gọi là ACID.

---

## 8. Filter — code dùng chung chạy trước mọi trang

`AuthFilter` khai báo:

```java
@WebFilter(urlPatterns = {"/checkout", "/account", "/orders"})
```

Nghĩa là 3 đường dẫn này bị chặn nếu `session.getAttribute("user") == null`:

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
| Chưa đăng nhập vào trang riêng | `AuthFilter` | filter |
| Khách thường vào `/admin` | `AdminFilter` + kiểm tra trong `OrderDetailServlet` | filter, servlet |
| Xem đơn của người khác | so `order.getUserId() != user.getId()` | `OrderDetailServlet` |
| Sửa giỏ quá tồn kho | `Math.min(quantity, product.getStock())` ở CartServlet và kiểm tra lại lúc checkout | `CartServlet`, `CheckoutServlet` |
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
5. `webapp/WEB-INF/views/products.jsp` + `parts/product-card.jsp` — xem dữ liệu hiện ra thế nào.
6. `servlet/CartServlet.java` + `util/CartUtil.java` — giỏ hàng trong session.
7. `servlet/CheckoutServlet.java` + `dao/OrderDAO.create()` — luồng đặt hàng và transaction.
8. `filter/AuthFilter.java` → `servlet/LoginServlet.java` — đăng nhập và chặn trang.
9. `listener/DatabaseInitializer.java` — vì sao chạy lần đầu đã có dữ liệu.
10. `servlet/admin/*` — CRUD sản phẩm, đổi trạng thái đơn. So sánh với phần khách để thấy
    cùng một khuôn mẫu lặp lại.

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
cộng `points`. Tắt auto-commit, nếu một bước lỗi thì `rollback()` để không có đơn "nửa vời".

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
Code hiện kiểm tra tồn kho trước khi tạo đơn và trừ kho trong transaction. Với đồ án là đủ.
Muốn chặt hơn thì `UPDATE products SET stock = stock - ? WHERE id = ? AND stock >= ?` và kiểm tra
số dòng cập nhật = 1, hoặc khoá dòng bằng `SELECT ... FOR UPDATE`.

**12. Tại sao ảnh sản phẩm lưu đường dẫn chứ không lưu file vào database?**
Database chỉ nên lưu text/số. Ảnh là file nặng, lưu vào ổ đĩa (hoặc cloud) và lưu đường dẫn
`/images/products/p1.svg` trong cột `image`. Như vậy query nhẹ hơn rất nhiều.

**13. Dữ liệu mẫu được nạp khi nào?**
`DatabaseInitializer` là `ServletContextListener`, chạy một lần khi Tomcat start: tạo bảng nếu
chưa có, nếu bảng `products` trống thì chạy `seed.sql`, nếu bảng `users` trống thì tạo 2 tài khoản
(admin và demo) với mật khẩu băm BCrypt.

**14. Vì sao `category_id` là khoá ngoại? Xoá danh mục thì sao?**
Để đảm bảo mỗi sản phẩm thuộc một danh mục có thật. Project không cho xoá danh mục; sản phẩm
muốn "xoá" thì dùng `active = FALSE` (xoá mềm) để lịch sử đơn hàng cũ vẫn đúng.

**15. Muốn thêm chức năng đánh giá sản phẩm thì làm sao?**
Thêm bảng `reviews(id, product_id, user_id, rating, comment, created_at)`, thêm `ReviewDAO`
theo đúng khuôn mẫu DAO hiện có, thêm servlet `POST /review` kiểm tra đã đăng nhập và đã mua hàng,
rồi hiển thị bằng `<c:forEach>` trong `product-detail.jsp`. Không cần đổi kiến trúc.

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
