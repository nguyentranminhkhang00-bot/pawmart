package vn.pawmart.servlet.admin;

import vn.pawmart.dao.OrderNoteDAO;
import vn.pawmart.model.User;
import vn.pawmart.util.WebUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Admin thêm ghi chú nội bộ cho một đơn hàng: POST /admin/order-note
 *
 * - Tác giả lấy từ tài khoản đang đăng nhập trong session (không tin form gửi lên).
 * - Ghi chú chỉ thêm mới, không sửa/xoá để giữ lịch sử.
 */
@WebServlet("/admin/order-note")
public class AdminOrderNoteServlet extends HttpServlet {

    private final OrderNoteDAO orderNoteDAO = new OrderNoteDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User admin = (User) req.getSession().getAttribute("user");
        int orderId = WebUtil.parseInt(req.getParameter("orderId"), 0);
        String code = req.getParameter("code");
        String content = req.getParameter("content") == null ? "" : req.getParameter("content").trim();

        if (orderId <= 0) {
            req.getSession().setAttribute("error", "Không tìm thấy đơn hàng cần ghi chú.");
        } else if (content.isEmpty()) {
            req.getSession().setAttribute("error", "Vui lòng nhập nội dung ghi chú.");
        } else if (content.length() > 2000) {
            req.getSession().setAttribute("error", "Ghi chú tối đa 2.000 ký tự.");
        } else if (orderNoteDAO.add(orderId, admin.getId(), admin.getFullName(), content)) {
            req.getSession().setAttribute("message", "Đã thêm ghi chú nội bộ cho đơn hàng.");
        } else {
            req.getSession().setAttribute("error", "Không tìm thấy đơn hàng cần ghi chú.");
        }

        if (code != null && code.matches("[A-Za-z0-9_-]{1,30}")) {
            resp.sendRedirect(req.getContextPath() + "/orders?code="
                    + URLEncoder.encode(code, StandardCharsets.UTF_8));
        } else {
            resp.sendRedirect(req.getContextPath() + "/admin/orders");
        }
    }
}
