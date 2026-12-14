package vn.pawmart.servlet.admin;

import vn.pawmart.dao.OrderDAO;
import vn.pawmart.util.WebUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Cập nhật trạng thái đơn hàng (POST từ /admin/orders).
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

        if (id > 0 && VALID_STATUS.contains(status)) {
            orderDAO.updateStatus(id, status);
            req.getSession().setAttribute("message", "Đã cập nhật trạng thái đơn hàng.");
        }

        resp.sendRedirect(req.getContextPath() + "/admin/orders");
    }
}
