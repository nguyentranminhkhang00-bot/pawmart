package vn.pawmart.servlet;

import vn.pawmart.dao.VoucherDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Trang /vouchers: khách xem TẤT CẢ mã giảm giá đang còn hạn,
 * bấm "Sao chép mã" rồi dán vào ô nhập mã ở trang thanh toán.
 */
@WebServlet("/vouchers")
public class VoucherServlet extends HttpServlet {

    private final VoucherDAO voucherDAO = new VoucherDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setAttribute("vouchers", voucherDAO.findActiveList());
        req.getRequestDispatcher("/WEB-INF/views/vouchers.jsp").forward(req, resp);
    }
}
