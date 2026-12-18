package vn.pawmart.servlet.admin;

import vn.pawmart.dao.CategoryDAO;
import vn.pawmart.dao.ProductDAO;
import vn.pawmart.model.Product;
import vn.pawmart.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Form thêm/sửa sản phẩm: /admin/product-form?id=5
 * Không có id → thêm mới; có id → sửa.
 */
@WebServlet("/admin/product-form")
public class AdminProductFormServlet extends HttpServlet {

    private final ProductDAO productDAO = new ProductDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        int id = WebUtil.parseInt(req.getParameter("id"), 0);
        Product product = id > 0 ? productDAO.findById(id) : null;

        if (product == null) {
            // Sản phẩm mới với giá trị mặc định
            product = new Product();
            product.setPetType("ALL");
            product.setActive(true);
            product.setStock(10);
        }

        req.setAttribute("product", product);
        req.setAttribute("categories", categoryDAO.findAll());
        req.getRequestDispatcher("/WEB-INF/views/admin/product-form.jsp").forward(req, resp);
    }
}
