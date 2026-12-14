package vn.pawmart.servlet.admin;

import vn.pawmart.dao.VoucherDAO;
import vn.pawmart.model.Voucher;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Date;

/**
 * Quản lý mã giảm giá cho admin: /admin/vouchers
 *
 * GET  → danh sách mọi mã (kể cả đã hết hạn/đã tắt) + form thêm mã
 * POST → action=add (thêm mã mới) hoặc action=toggle (bật/tắt mã)
 * Trang này đã được AdminFilter bảo vệ, khách thường vào sẽ bị chặn 403.
 */
@WebServlet("/admin/vouchers")
public class AdminVoucherServlet extends HttpServlet {

    private final VoucherDAO voucherDAO = new VoucherDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setAttribute("vouchers", voucherDAO.findAll());
        req.getRequestDispatcher("/WEB-INF/views/admin/vouchers.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");
        if ("toggle".equals(action)) {
            int id = parseIntSafe(req.getParameter("id"));
            boolean active = "true".equals(req.getParameter("active"));
            voucherDAO.setActive(id, active);
            req.getSession().setAttribute("message", "Đã cập nhật trạng thái mã giảm giá.");
        } else {
            addVoucher(req);
        }
        resp.sendRedirect(req.getContextPath() + "/admin/vouchers");
    }

    private void addVoucher(HttpServletRequest req) {
        String code = trim(req.getParameter("code")).toUpperCase();
        int percent = parseIntSafe(req.getParameter("discountPercent"));
        int minOrder = parseIntSafe(req.getParameter("minOrder"));
        String expiry = trim(req.getParameter("expiryDate"));

        String error = null;
        if (code.isEmpty()) {
            error = "Vui lòng nhập mã giảm giá.";
        } else if (percent < 1 || percent > 90) {
            error = "Phần trăm giảm phải từ 1 đến 90.";
        } else if (minOrder < 0) {
            error = "Đơn tối thiểu không hợp lệ.";
        } else if (voucherDAO.findByCode(code) != null) {
            error = "Mã " + code + " đã tồn tại, đổi mã khác nhé.";
        }

        if (error != null) {
            req.getSession().setAttribute("message", error);
            return;
        }

        Voucher voucher = new Voucher();
        voucher.setCode(code);
        voucher.setDiscountPercent(percent);
        voucher.setMinOrder(minOrder);
        voucher.setExpiryDate(expiry.isEmpty() ? null : Date.valueOf(expiry));
        voucher.setActive(true);
        voucherDAO.insert(voucher);
        req.getSession().setAttribute("message", "Đã thêm mã giảm giá " + code + ".");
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
