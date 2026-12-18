package vn.pawmart.servlet.admin;

import vn.pawmart.dao.PaymentDAO;
import vn.pawmart.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Quản lý thanh toán cho admin: /admin/payments
 *
 * GET  → toàn bộ bản ghi thanh toán (mới nhất trước)
 * POST → action=confirm: xác nhận thủ công một giao dịch chuyển khoản đang PENDING
 *
 * Không tự suy diễn trạng thái thanh toán từ trạng thái đơn hàng.
 */
@WebServlet("/admin/payments")
public class AdminPaymentServlet extends HttpServlet {

    private final PaymentDAO paymentDAO = new PaymentDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setAttribute("payments", paymentDAO.findAll());
        req.getRequestDispatcher("/WEB-INF/views/admin/payments.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User admin = (User) req.getSession().getAttribute("user");
        String payId = req.getParameter("id") == null ? "" : req.getParameter("id").trim();

        if ("confirm".equals(req.getParameter("action"))) {
            boolean ok = payId.isEmpty() ? false : paymentDAO.confirmBankTransfer(payId, admin.getId());
            req.getSession().setAttribute(ok ? "message" : "error",
                    ok ? "Đã xác nhận thanh toán chuyển khoản."
                       : "Không xác nhận được: giao dịch không phải chuyển khoản đang chờ.");
        }

        resp.sendRedirect(req.getContextPath() + "/admin/payments");
    }
}
