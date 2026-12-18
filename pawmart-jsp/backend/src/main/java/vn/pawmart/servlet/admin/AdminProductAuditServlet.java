package vn.pawmart.servlet.admin;

import vn.pawmart.dao.ProductAuditDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Lịch sử xoá mềm sản phẩm (audit): /admin/product-audit
 * Hiển thị ai xoá sản phẩm nào, lúc nào, lý do gì.
 */
@WebServlet("/admin/product-audit")
public class AdminProductAuditServlet extends HttpServlet {

    private final ProductAuditDAO productAuditDAO = new ProductAuditDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setAttribute("audits", productAuditDAO.findAllAudit());
        req.getRequestDispatcher("/WEB-INF/views/admin/product-audit.jsp").forward(req, resp);
    }
}
