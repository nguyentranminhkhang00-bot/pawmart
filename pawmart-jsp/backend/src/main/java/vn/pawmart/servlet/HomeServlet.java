package vn.pawmart.servlet;

import vn.pawmart.dao.ProductDAO;
import vn.pawmart.dao.VoucherDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Trang chủ: http://localhost:8080/pawmart/
 *
 * Lấy 8 sản phẩm nổi bật + danh sách thương hiệu rồi đưa sang home.jsp.
 * (Servlet xử lý dữ liệu, JSP chỉ lo hiển thị — đúng mô hình MVC.)
 */
@WebServlet("")
public class HomeServlet extends HttpServlet {

    private final ProductDAO productDAO = new ProductDAO();
    private final VoucherDAO voucherDAO = new VoucherDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setAttribute("featured", productDAO.findFeatured(8));
        req.setAttribute("brands", productDAO.findBrands());
        req.setAttribute("vouchers", voucherDAO.findActiveList());
        req.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(req, resp);
    }
}
