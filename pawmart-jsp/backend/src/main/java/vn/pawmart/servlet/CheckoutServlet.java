package vn.pawmart.servlet;

import vn.pawmart.dao.AddressDAO;
import vn.pawmart.dao.OrderDAO;
import vn.pawmart.dao.VariantDAO;
import vn.pawmart.dao.VoucherDAO;
import vn.pawmart.model.CartLine;
import vn.pawmart.model.Order;
import vn.pawmart.model.OrderItem;
import vn.pawmart.model.User;
import vn.pawmart.model.UserAddress;
import vn.pawmart.model.Variant;
import vn.pawmart.model.Voucher;
import vn.pawmart.util.CartUtil;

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

    private final VariantDAO variantDAO = new VariantDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final VoucherDAO voucherDAO = new VoucherDAO();
    private final AddressDAO addressDAO = new AddressDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        Map<String, Integer> cart = CartUtil.getCart(req.getSession());
        if (cart.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/cart");
            return;
        }
        showForm(req, resp, 0, null);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession();
        User user = (User) session.getAttribute("user");
        Map<String, Integer> cart = CartUtil.getCart(session);

        if (cart.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/cart");
            return;
        }

        String receiverName = trim(req.getParameter("receiverName"));
        String phone = trim(req.getParameter("phone"));
        String address = trim(req.getParameter("address"));
        String note = trim(req.getParameter("note"));
        String paymentMethod = "BANK".equals(req.getParameter("paymentMethod")) ? "BANK" : "COD";
        String addressId = trim(req.getParameter("addressId"));
        boolean saveAddress = "true".equals(req.getParameter("saveAddress"));

        String error = null;
        UserAddress selectedAddress = null;
        if (!addressId.isEmpty()) {
            // Khách chọn địa chỉ đã lưu: lấy thông tin từ DB, kiểm tra đúng chủ sở hữu.
            selectedAddress = addressDAO.findByIdAndUser(addressId, user.getId());
            if (selectedAddress == null) {
                error = "Địa chỉ giao hàng đã chọn không tồn tại.";
                addressId = "";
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

        List<CartLine> lines = CartUtil.getLines(cart, variantDAO);
        for (CartLine line : lines) {
            Variant variant = line.getVariant();
            if (!variant.isActive()) {
                error = "Sản phẩm \"" + variant.getGoodName() + "\" không còn được bán.";
                break;
            }
            if (variant.isOutOfStock()) {
                error = "Sản phẩm \"" + variant.getGoodName() + "\" đã hết hàng.";
                break;
            }
        }

        // --- Kiểm tra mã giảm giá (chỉ khi các lỗi trên đã qua) ---
        int subtotal = CartUtil.subtotal(lines);
        String voucherCodeInput = trim(req.getParameter("voucherCode")).toUpperCase();
        Voucher voucher = null;
        int voucherDiscount = 0;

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

        if (error != null) {
            req.setAttribute("error", error);
            req.setAttribute("formAddressId", addressId);
            req.setAttribute("formSaveAddress", saveAddress);
            req.setAttribute("formReceiverName", receiverName);
            req.setAttribute("formPhone", phone);
            req.setAttribute("formAddress", address);
            req.setAttribute("formNote", note);
            req.setAttribute("formVoucherCode", voucherCodeInput);
            showForm(req, resp, voucherDiscount,
                    voucher == null ? voucherCodeInput : voucher.getCode());
            return;
        }

        Order order = new Order();
        order.setCustomerId(user.getId());
        order.setCustomerName(receiverName);
        order.setCustomerPhone(phone);
        order.setShippingAddress(address);
        order.setNote(note);
        order.setPaymentMethod(paymentMethod);
        order.setStatus("PENDING");

        // Tổng phải trả = tạm tính − giảm theo mã (không có phí giao, không dùng điểm)
        order.setSubtotal(subtotal);
        order.setDiscountId(voucher == null ? null : voucher.getId());
        order.setDiscountCodeSnapshot(voucher == null ? null : voucher.getCode());
        order.setDiscountNameSnapshot(voucher == null ? null : voucher.getName());
        order.setDiscountAmount(voucherDiscount);
        order.setTotal(subtotal - voucherDiscount);

        List<OrderItem> items = new ArrayList<>();
        for (CartLine line : lines) {
            Variant variant = line.getVariant();
            OrderItem item = new OrderItem();
            item.setVariantId(variant.getId());
            item.setGoodName(variant.getGoodName());
            item.setVariantDescription(variant.getSpecLabel());
            item.setQuantity(line.getQuantity());
            item.setUnitPrice(variant.getPrice());
            item.setTotalPrice(variant.getPrice() * line.getQuantity());
            items.add(item);
        }

        try {
            orderDAO.create(order, items);
        } catch (IllegalArgumentException e) {
            // Voucher vừa hết lượt / bị khoá / hết hạn trong lúc bấm đặt hàng
            req.setAttribute("error", e.getMessage());
            req.setAttribute("formAddressId", addressId);
            req.setAttribute("formSaveAddress", saveAddress);
            req.setAttribute("formReceiverName", receiverName);
            req.setAttribute("formPhone", phone);
            req.setAttribute("formAddress", address);
            req.setAttribute("formNote", note);
            req.setAttribute("formVoucherCode", voucherCodeInput);
            showForm(req, resp, voucherDiscount, voucherCodeInput);
            return;
        } catch (RuntimeException e) {
            req.getServletContext().log("Lỗi tạo đơn hàng: " + e.getMessage(), e);
            req.setAttribute("error", "Không thể tạo đơn hàng lúc này, vui lòng thử lại.");
            req.setAttribute("formAddressId", addressId);
            req.setAttribute("formSaveAddress", saveAddress);
            req.setAttribute("formReceiverName", receiverName);
            req.setAttribute("formPhone", phone);
            req.setAttribute("formAddress", address);
            req.setAttribute("formNote", note);
            req.setAttribute("formVoucherCode", voucherCodeInput);
            showForm(req, resp, voucherDiscount, voucherCodeInput);
            return;
        }

        // Khách nhập địa chỉ mới và tích "Lưu vào sổ địa chỉ" → lưu sau khi đơn thành công.
        if (saveAddress && addressId.isEmpty()) {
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

        cart.clear();
        session.setAttribute("message", "Đặt hàng thành công! Mã đơn: " + order.getOrderCode());

        resp.sendRedirect(req.getContextPath() + "/orders?code=" + order.getOrderCode() + "&success=1");
    }

    /** Đưa dữ liệu giỏ + tổng tiền + sổ địa chỉ sang checkout.jsp. */
    private void showForm(HttpServletRequest req, HttpServletResponse resp,
                          int voucherDiscount, String voucherCode)
            throws ServletException, IOException {

        Map<String, Integer> cart = CartUtil.getCart(req.getSession());
        List<CartLine> lines = CartUtil.getLines(cart, variantDAO);
        int subtotal = CartUtil.subtotal(lines);

        User sessionUser = (User) req.getSession().getAttribute("user");
        List<UserAddress> addresses = new ArrayList<>();
        if (sessionUser != null) {
            addresses = addressDAO.findByUser(sessionUser.getId());
        }

        req.setAttribute("lines", lines);
        req.setAttribute("subtotal", subtotal);
        req.setAttribute("voucherDiscount", voucherDiscount);
        req.setAttribute("voucherCodeUsed", voucherCode);
        req.setAttribute("total", subtotal - voucherDiscount);
        req.setAttribute("addresses", addresses);

        // Lần đầu mở form: chọn sẵn địa chỉ mặc định trong sổ địa chỉ (nếu có).
        if (req.getAttribute("formAddressId") == null) {
            String defaultId = "";
            for (UserAddress a : addresses) {
                if (a.isDefaultAddress()) {
                    defaultId = a.getId();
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
}
