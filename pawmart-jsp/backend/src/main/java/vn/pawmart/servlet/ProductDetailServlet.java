package vn.pawmart.servlet;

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
 * Chi tiết sản phẩm: /product?id=5
 */
@WebServlet("/product")
public class ProductDetailServlet extends HttpServlet {

    private final ProductDAO productDAO = new ProductDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        int id = WebUtil.parseInt(req.getParameter("id"), 0);
        Product product = productDAO.findById(id);

        if (product == null || !product.isActive() || product.isDeleted()) {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            req.getRequestDispatcher("/WEB-INF/views/404.jsp").forward(req, resp);
            return;
        }

        req.setAttribute("product", product);
        req.setAttribute("related", productDAO.findRelated(product.getCategoryId(), product.getId(), 4));
        req.getRequestDispatcher("/WEB-INF/views/product-detail.jsp").forward(req, resp);
    }
}
