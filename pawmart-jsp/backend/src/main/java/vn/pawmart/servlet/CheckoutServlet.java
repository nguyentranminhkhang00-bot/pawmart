package vn.pawmart.servlet;

import vn.pawmart.dao.AddressDAO;
import vn.pawmart.dao.OrderDAO;
import vn.pawmart.dao.ProductDAO;
import vn.pawmart.dao.UserDAO;
import vn.pawmart.dao.VoucherDAO;
import vn.pawmart.model.CartLine;
import vn.pawmart.model.Order;
import vn.pawmart.model.OrderItem;
import vn.pawmart.model.User;
import vn.pawmart.model.UserAddress;
import vn.pawmart.model.Voucher;
import vn.pawmart.util.CartUtil;
import vn.pawmart.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Thanh toán: /checkout (AuthFilter đã đảm bảo đã đăng nhập)
 *
 * GET  → form chọn địa chỉ giao hàng + tóm tắt giỏ
 * POST → kiểm tra dữ liệu, tạo đơn + thanh toán trong transaction, xoá giỏ, sang trang đơn hàng
 */
@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {

    private final ProductDAO productDAO = new ProductDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final VoucherDAO voucherDAO = new VoucherDAO();
    private final UserDAO userDAO = new UserDAO();
    private final AddressDAO addressDAO = new AddressDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        Map<Integer, Integer> cart = CartUtil.getCart(req.getSession());
        if (cart.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/cart");
            return;
        }
        showForm(req, resp, 0, 0, null);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession();
        User user = (User) session.getAttribute("user");
        Map<Integer, Integer> cart = CartUtil.getCart(session);

        if (cart.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/cart");
            return;
        }

        String receiverName = trim(req.getParameter("receiverName"));
        String phone = trim(req.getParameter("phone"));
        String address = trim(req.getParameter("address"));
        String note = trim(req.getParameter("note"));
        String paymentMethod = "BANK_TRANSFER".equals(req.getParameter("paymentMethod"))
                ? "BANK_TRANSFER" : "COD";
        int addressId = parseIntSafe(req.getParameter("addressId"));
        boolean saveAddress = "true".equals(req.getParameter("saveAddress"));

        String error = null;
        UserAddress selectedAddress = null;
        if (addressId > 0) {
            // Khách chọn địa chỉ đã lưu: lấy thông tin từ DB, kiểm tra đúng chủ sở hữu.
            selectedAddress = addressDAO.findByIdAndUser(addressId, user.getId());
            if (selectedAddress == null) {
                error = "Địa chỉ giao hàng đã chọn không tồn tại.";
                addressId = 0;
            } else {
                receiverName = selectedAddress.getReceiverName();
                phone = selectedAddress.getPhone();
                address = selectedAddress.getAddress();
            }
        }

        if (error == null && receiverName.isEmpty()) {
            error = "Vui lòng nhập tên người nhận.";
        } else if (error == null && !phone.matches("0\\d{9,10}")) {
            error = "Số điện thoại không hợp lệ (bắt đầu bằng 0, 10-11 số).";
        } else if (error == null && address.isEmpty()) {
            error = "Vui lòng nhập địa chỉ giao hàng.";
        }

        List<CartLine> lines = CartUtil.getLines(cart, productDAO);
        for (CartLine line : lines) {
            if (line.getProduct().isDeleted() || !line.getProduct().isActive()) {
                error = "Sản phẩm \"" + line.getProduct().getName() + "\" không còn được bán.";
                break;
            }
            if (line.getQuantity() > line.getProduct().getStock()) {
                error = "Sản phẩm \"" + line.getProduct().getName() + "\" chỉ còn "
                        + line.getProduct().getStock() + " trong kho.";
                break;
            }
        }

        // --- Kiểm tra mã giảm giá + điểm (chỉ khi các lỗi trên đã qua) ---
        int subtotal = CartUtil.subtotal(lines);
        int shippingFee = CartUtil.shippingFee(subtotal);
        String voucherCodeInput = trim(req.getParameter("voucherCode")).toUpperCase();
        Voucher voucher = null;
        int voucherDiscount = 0;
        int pointsUsed = parseIntSafe(req.getParameter("pointsUsed"));
        int pointsValue = 0;
        int pointsBalance = user.getPoints();

        if (error == null && !voucherCodeInput.isEmpty()) {
            voucher = voucherDAO.findByCode(voucherCodeInput);
            Date today = Date.valueOf(LocalDate.now());
            if (voucher == null || !voucher.isActive()) {
                error = "Mã giảm giá không tồn tại hoặc đã bị khoá.";
            } else if (voucher.getStartDate() != null && voucher.getStartDate().after(today)) {
                error = "Mã giảm giá " + voucherCodeInput + " chưa đến ngày sử dụng.";
            } else if (voucher.getExpiryDate() != null && voucher.getExpiryDate().before(today)) {
                error = "Mã giảm giá " + voucherCodeInput + " đã hết hạn.";
            } else if (subtotal < voucher.getMinOrder()) {
                error = "Mã " + voucherCodeInput + " cần đơn tối thiểu "
                        + voucher.getMinOrder() + "đ, đơn của bạn chưa đủ.";
            } else if (voucher.getUsageLimit() != null
                    && voucherDAO.countUses(voucher.getCode()) >= voucher.getUsageLimit()) {
                error = "Mã giảm giá " + voucherCodeInput + " đã hết lượt sử dụng.";
            } else if (voucher.getMaxUsesPerCustomer() != null
                    && voucherDAO.countUsesByUser(voucher.getCode(), user.getId()) >= voucher.getMaxUsesPerCustomer()) {
                error = "Bạn đã dùng mã " + voucherCodeInput + " tối đa "
                        + voucher.getMaxUsesPerCustomer() + " lần.";
            } else {
                voucherDiscount = voucher.discountFor(subtotal);
            }
        }

        if (error == null) {
            // Lấy số điểm mới nhất từ DB (session có thể cũ nếu khách mở 2 tab)
            User freshUser = userDAO.findById(user.getId());
            if (freshUser != null) {
                pointsBalance = freshUser.getPoints();
            }
            if (pointsUsed < 0) {
                error = "Số điểm không hợp lệ.";
            } else if (pointsUsed > pointsBalance) {
                error = "Bạn chỉ có " + pointsBalance + " điểm, không dùng được " + pointsUsed + " điểm.";
            } else if (pointsUsed > (subtotal - voucherDiscount) / 1000) {
                // 1 điểm = 1.000đ, không cho trừ quá giá trị hàng hoá của đơn
                error = "Số điểm vượt quá giá trị đơn hàng.";
            } else {
                pointsValue = pointsUsed * 1000;
            }
        }

        if (error != null) {
            req.setAttribute("error", error);
            req.setAttribute("formAddressId", String.valueOf(addressId));
            req.setAttribute("formSaveAddress", saveAddress);
            req.setAttribute("formReceiverName", receiverName);
            req.setAttribute("formPhone", phone);
            req.setAttribute("formAddress", address);
            req.setAttribute("formNote", note);
            req.setAttribute("formVoucherCode", voucherCodeInput);
            req.setAttribute("formPointsUsed", String.valueOf(pointsUsed));
            showForm(req, resp, voucherDiscount, pointsValue,
                    voucher == null ? voucherCodeInput : voucher.getCode());
            return;
        }

        Order order = new Order();
        order.setCode(WebUtil.generateOrderCode());
        order.setUserId(user.getId());
        order.setReceiverName(receiverName);
        order.setPhone(phone);
        order.setAddress(address);
        order.setNote(note);
        order.setPaymentMethod(paymentMethod);
        order.setStatus("PENDING");

        // Tổng phải trả = tạm tính − giảm theo mã − giảm theo điểm + phí giao
        order.setSubtotal(subtotal);
        order.setShippingFee(shippingFee);
        order.setVoucherCode(voucher == null ? null : voucher.getCode());
        order.setDiscountAmount(voucherDiscount);
        order.setPointsUsed(pointsUsed);
        order.setTotal(subtotal - voucherDiscount - pointsValue + shippingFee);

        List<OrderItem> items = new ArrayList<>();
        for (CartLine line : lines) {
            OrderItem item = new OrderItem();
            item.setProductId(line.getProduct().getId());
            item.setProductName(line.getProduct().getName());
            item.setUnitPrice(line.getProduct().getEffectivePrice());
            item.setQuantity(line.getQuantity());
            items.add(item);
        }

        try {
            orderDAO.create(order, items);
        } catch (IllegalArgumentException e) {
            // Voucher vừa hết lượt / bị khoá / hết hạn trong lúc bấm đặt hàng
            req.setAttribute("error", e.getMessage());
            req.setAttribute("formAddressId", String.valueOf(addressId));
            req.setAttribute("formSaveAddress", saveAddress);
            req.setAttribute("formReceiverName", receiverName);
            req.setAttribute("formPhone", phone);
            req.setAttribute("formAddress", address);
            req.setAttribute("formNote", note);
            req.setAttribute("formVoucherCode", voucherCodeInput);
            req.setAttribute("formPointsUsed", String.valueOf(pointsUsed));
            showForm(req, resp, voucherDiscount, pointsValue, voucherCodeInput);
            return;
        } catch (RuntimeException e) {
            req.getServletContext().log("Lỗi tạo đơn hàng: " + e.getMessage(), e);
            req.setAttribute("error", "Không thể tạo đơn hàng lúc này, vui lòng thử lại.");
            req.setAttribute("formAddressId", String.valueOf(addressId));
            req.setAttribute("formSaveAddress", saveAddress);
            req.setAttribute("formReceiverName", receiverName);
            req.setAttribute("formPhone", phone);
            req.setAttribute("formAddress", address);
            req.setAttribute("formNote", note);
            req.setAttribute("formVoucherCode", voucherCodeInput);
            req.setAttribute("formPointsUsed", String.valueOf(pointsUsed));
            showForm(req, resp, voucherDiscount, pointsValue, voucherCodeInput);
            return;
        }

        // Khách nhập địa chỉ mới và tích "Lưu vào sổ địa chỉ" → lưu sau khi đơn thành công.
        if (saveAddress && addressId == 0) {
            try {
                UserAddress newAddress = new UserAddress();
                newAddress.setUserId(user.getId());
                newAddress.setReceiverName(receiverName);
                newAddress.setPhone(phone);
                newAddress.setAddress(address);
                newAddress.setDefaultAddress(false);
                addressDAO.insert(newAddress);
            } catch (RuntimeException e) {
                req.getServletContext().log("Không lưu được địa chỉ mới: " + e.getMessage(), e);
            }
        }

        // Cập nhật điểm trong session cho khớp DB: trừ điểm đã tiêu, cộng điểm tích luỹ mới
        user.setPoints(pointsBalance - pointsUsed + order.getTotal() / 10000);

        cart.clear();
        session.setAttribute("message", "Đặt hàng thành công! Mã đơn: " + order.getCode());

        resp.sendRedirect(req.getContextPath() + "/orders?code=" + order.getCode() + "&success=1");
    }

    /** Đưa dữ liệu giỏ + tổng tiền + sổ địa chỉ sang checkout.jsp. */
    private void showForm(HttpServletRequest req, HttpServletResponse resp,
                          int voucherDiscount, int pointsValue, String voucherCode)
            throws ServletException, IOException {

        Map<Integer, Integer> cart = CartUtil.getCart(req.getSession());
        List<CartLine> lines = CartUtil.getLines(cart, productDAO);
        int subtotal = CartUtil.subtotal(lines);
        int shippingFee = CartUtil.shippingFee(subtotal);

        User sessionUser = (User) req.getSession().getAttribute("user");
        int pointsBalance = 0;
        List<UserAddress> addresses = new ArrayList<>();
        if (sessionUser != null) {
            User freshUser = userDAO.findById(sessionUser.getId());
            pointsBalance = freshUser != null ? freshUser.getPoints() : sessionUser.getPoints();
            addresses = addressDAO.findByUser(sessionUser.getId());
        }

        req.setAttribute("lines", lines);
        req.setAttribute("subtotal", subtotal);
        req.setAttribute("shippingFee", shippingFee);
        req.setAttribute("voucherDiscount", voucherDiscount);
        req.setAttribute("pointsValue", pointsValue);
        req.setAttribute("voucherCodeUsed", voucherCode);
        req.setAttribute("pointsBalance", pointsBalance);
        req.setAttribute("total", subtotal - voucherDiscount - pointsValue + shippingFee);
        req.setAttribute("addresses", addresses);

        // Lần đầu mở form: chọn sẵn địa chỉ mặc định trong sổ địa chỉ (nếu có).
        if (req.getAttribute("formAddressId") == null) {
            String defaultId = "0";
            for (UserAddress a : addresses) {
                if (a.isDefaultAddress()) {
                    defaultId = String.valueOf(a.getId());
                    break;
                }
            }
            req.setAttribute("formAddressId", defaultId);
        }

        req.getRequestDispatcher("/WEB-INF/views/checkout.jsp").forward(req, resp);
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private int parseIntSafe(String value) {
        try {
            return Integer.parseInt(trim(value));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
