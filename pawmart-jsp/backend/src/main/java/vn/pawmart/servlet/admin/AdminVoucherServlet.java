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
 * GET  → danh sách mọi mã + form thêm mới (hoặc form sửa khi có ?editId=)
 * POST → action=save   : thêm mới (id trống/0) hoặc cập nhật (có id)
 *        action=toggle : bật/tắt nhanh một mã
 *
 * Các trường theo bảng vouchers: mã, tên, loại giảm PERCENT/FIXED, giá trị giảm,
 * đơn tối thiểu, ngày bắt đầu/kết thúc, giảm tối đa, tổng lượt dùng, lượt/khách.
 */
@WebServlet("/admin/vouchers")
public class AdminVoucherServlet extends HttpServlet {

    private static final String TYPE_PERCENT = "PERCENT";
    private static final String TYPE_FIXED = "FIXED";

    private final VoucherDAO voucherDAO = new VoucherDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String editId = req.getParameter("editId") == null ? "" : req.getParameter("editId").trim();
        Voucher editing = null;
        if (!editId.isEmpty()) {
            editing = voucherDAO.findById(editId);
            if (editing == null) {
                req.setAttribute("error", "Không tìm thấy mã giảm giá cần sửa.");
            }
        }
        showForm(req, resp, editing);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");
        if ("toggle".equals(action)) {
            String voucherId = req.getParameter("id") == null ? "" : req.getParameter("id").trim();
            boolean active = "true".equals(req.getParameter("active"));
            if (!voucherId.isEmpty()) {
                voucherDAO.setActive(voucherId, active);
                req.getSession().setAttribute("message",
                        active ? "Đã bật mã giảm giá." : "Đã tắt mã giảm giá.");
            }
            resp.sendRedirect(req.getContextPath() + "/admin/vouchers");
            return;
        }

        saveVoucher(req, resp);
    }

    /** Validate form rồi thêm mới hoặc cập nhật; nếu lỗi thì giữ nguyên dữ liệu đã nhập. */
    private void saveVoucher(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String voucherId = req.getParameter("id") == null ? "" : req.getParameter("id").trim();
        String code = trim(req.getParameter("code")).toUpperCase();
        String name = trim(req.getParameter("name"));
        String type = trim(req.getParameter("discountType")).toUpperCase();
        int discountValue = parseIntSafe(req.getParameter("discountValue"));
        int minOrder = parseIntSafe(req.getParameter("minOrder"));
        String startInput = trim(req.getParameter("startDate"));
        String expiryInput = trim(req.getParameter("expiryDate"));
        String maxDiscountInput = trim(req.getParameter("maxDiscountAmount"));
        String usageLimitInput = trim(req.getParameter("usageLimit"));
        String perCustomerInput = trim(req.getParameter("maxUsesPerCustomer"));
        boolean active = "true".equals(req.getParameter("active"));

        if (!TYPE_PERCENT.equals(type) && !TYPE_FIXED.equals(type)) {
            type = TYPE_PERCENT;
        }

        String error = null;

        // --- Ngày tháng ---
        Date startDate = null;
        Date expiryDate = null;
        if (!startInput.isEmpty()) {
            try {
                startDate = Date.valueOf(startInput);
            } catch (IllegalArgumentException e) {
                error = "Ngày bắt đầu không hợp lệ.";
            }
        }
        if (error == null && !expiryInput.isEmpty()) {
            try {
                expiryDate = Date.valueOf(expiryInput);
            } catch (IllegalArgumentException e) {
                error = "Ngày kết thúc không hợp lệ.";
            }
        }

        // --- Các giới hạn số (để trống = không giới hạn) ---
        Integer maxDiscount = null;
        Integer usageLimit = null;
        Integer maxPerCustomer = null;
        if (error == null && !maxDiscountInput.isEmpty()) {
            int parsed = parseIntSafe(maxDiscountInput);
            if (parsed <= 0) {
                error = "Mức giảm tối đa phải lớn hơn 0 (hoặc để trống nếu không giới hạn).";
            } else {
                maxDiscount = parsed;
            }
        }
        if (error == null && !usageLimitInput.isEmpty()) {
            int parsed = parseIntSafe(usageLimitInput);
            if (parsed <= 0) {
                error = "Tổng lượt sử dụng phải lớn hơn 0 (hoặc để trống nếu không giới hạn).";
            } else {
                usageLimit = parsed;
            }
        }
        if (error == null && !perCustomerInput.isEmpty()) {
            int parsed = parseIntSafe(perCustomerInput);
            if (parsed <= 0) {
                error = "Số lượt mỗi khách phải lớn hơn 0 (hoặc để trống nếu không giới hạn).";
            } else {
                maxPerCustomer = parsed;
            }
        }

        // --- Các điều kiện nghiệp vụ ---
        if (error == null && code.isEmpty()) {
            error = "Vui lòng nhập mã giảm giá.";
        } else if (error == null && code.length() > 30) {
            error = "Mã giảm giá tối đa 30 ký tự.";
        } else if (error == null && name.isEmpty()) {
            error = "Vui lòng nhập tên chương trình giảm giá.";
        } else if (error == null && name.length() > 200) {
            error = "Tên chương trình tối đa 200 ký tự.";
        } else if (error == null && (minOrder < 0)) {
            error = "Đơn tối thiểu không hợp lệ.";
        } else if (error == null && discountValue <= 0) {
            error = "Giá trị giảm phải lớn hơn 0.";
        } else if (error == null && TYPE_PERCENT.equals(type) && discountValue > 100) {
            error = "Mức giảm theo phần trăm phải từ 1 đến 100.";
        } else if (error == null && startDate != null && expiryDate != null
                && startDate.after(expiryDate)) {
            error = "Ngày bắt đầu phải trước hoặc bằng ngày kết thúc.";
        } else {
            Voucher sameCode = voucherDAO.findByCode(code);
            if (sameCode != null && !voucherId.equals(sameCode.getId())) {
                error = "Mã " + code + " đã tồn tại, đổi mã khác nhé.";
            } else if (!voucherId.isEmpty() && voucherDAO.findById(voucherId) == null) {
                error = "Mã giảm giá cần sửa không tồn tại.";
            }
        }

        Voucher voucher = new Voucher();
        voucher.setId(voucherId);
        voucher.setCode(code);
        voucher.setName(name);
        voucher.setDiscountType(type);
        voucher.setDiscountValue(discountValue);
        voucher.setMinOrder(minOrder);
        voucher.setStartDate(startDate);
        voucher.setExpiryDate(expiryDate);
        voucher.setMaxDiscountAmount(maxDiscount);
        voucher.setUsageLimit(usageLimit);
        voucher.setMaxUsesPerCustomer(maxPerCustomer);
        voucher.setActive(active);

        if (error != null) {
            req.setAttribute("error", error);
            showForm(req, resp, voucher);
            return;
        }

        if (!voucherId.isEmpty()) {
            voucherDAO.update(voucher);
            req.getSession().setAttribute("message", "Đã cập nhật mã giảm giá " + code + ".");
        } else {
            voucherDAO.insert(voucher);
            req.getSession().setAttribute("message", "Đã thêm mã giảm giá " + code + ".");
        }
        resp.sendRedirect(req.getContextPath() + "/admin/vouchers");
    }

    private void showForm(HttpServletRequest req, HttpServletResponse resp, Voucher editing)
            throws ServletException, IOException {
        req.setAttribute("vouchers", voucherDAO.findAll());
        if (editing != null) {
            req.setAttribute("editing", editing);
        }
        req.getRequestDispatcher("/WEB-INF/views/admin/vouchers.jsp").forward(req, resp);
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
