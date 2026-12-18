package vn.pawmart.servlet.admin;

import vn.pawmart.dao.OrderDAO;
import vn.pawmart.model.Order;
import vn.pawmart.util.WebUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Admin cập nhật trạng thái đơn hàng: POST /admin/order-status
 *
 * Chỉ cho phép các bước chuyển trong ma trận OrderStatusRules:
 *   PENDING → CONFIRMED | CANCELLED
 *   CONFIRMED → SHIPPING
 *   SHIPPING → COMPLETED
 * COMPLETED / CANCELLED là trạng thái kết thúc.
 *
 * Trạng thái hiện tại được đọc lại trong transaction (OrderDAO.adminUpdateStatus)
 * để tránh hai admin cùng bấm hoặc ghi đè trạng thái vừa đổi.
 */
@WebServlet("/admin/order-status")
public class AdminOrderStatusServlet extends HttpServlet {

    private static final List<String> VALID_STATUS =
            List.of("PENDING", "CONFIRMED", "SHIPPING", "COMPLETED", "CANCELLED");

    private final OrderDAO orderDAO = new OrderDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int id = WebUtil.parseInt(req.getParameter("id"), 0);
        String status = req.getParameter("status");
        String code = req.getParameter("code");

        if (id > 0 && status != null && VALID_STATUS.contains(status)) {
            Order order = orderDAO.findById(id);
            if (order != null && orderDAO.adminUpdateStatus(id, order.getStatus(), status)) {
                req.getSession().setAttribute("message", "Đã cập nhật trạng thái đơn hàng.");
            } else {
                req.getSession().setAttribute("error",
                        "Không thể chuyển sang trạng thái này theo quy trình xử lý đơn.");
            }
        } else {
            req.getSession().setAttribute("error", "Yêu cầu cập nhật trạng thái không hợp lệ.");
        }

        // Nếu form gửi kèm mã đơn (trang chi tiết) thì quay lại đúng đơn đó.
        if (code != null && code.matches("[A-Za-z0-9_-]{1,30}")) {
            resp.sendRedirect(req.getContextPath() + "/orders?code="
                    + URLEncoder.encode(code, StandardCharsets.UTF_8));
        } else {
            resp.sendRedirect(req.getContextPath() + "/admin/orders");
        }
    }
}
