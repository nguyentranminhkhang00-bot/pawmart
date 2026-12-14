package vn.pawmart.servlet.admin;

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
 * Lưu sản phẩm (POST từ form) và bật/tắt bán.
 *
 * - POST /admin/product-save        → thêm hoặc sửa
 * - POST /admin/product-save?action=toggle → đổi active
 */
@WebServlet("/admin/product-save")
public class AdminProductSaveServlet extends HttpServlet {

    private final ProductDAO productDAO = new ProductDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        int id = WebUtil.parseInt(req.getParameter("id"), 0);

        if ("toggle".equals(req.getParameter("action"))) {
            boolean active = "true".equals(req.getParameter("active"));
            productDAO.setActive(id, active);
            req.getSession().setAttribute("message",
                    active ? "Đã mở bán sản phẩm." : "Đã ngừng bán sản phẩm.");
            resp.sendRedirect(req.getContextPath() + "/admin/products");
            return;
        }

        String name = req.getParameter("name") == null ? "" : req.getParameter("name").trim();
        int price = WebUtil.parseInt(req.getParameter("price"), 0);
        int stock = WebUtil.parseInt(req.getParameter("stock"), 0);
        int categoryId = WebUtil.parseInt(req.getParameter("categoryId"), 0);

        if (name.isEmpty() || price <= 0 || categoryId <= 0) {
            req.setAttribute("error", "Vui lòng nhập tên, giá (> 0) và chọn danh mục.");
            req.getRequestDispatcher("/WEB-INF/views/admin/product-form.jsp").forward(req, resp);
            return;
        }

        Product p = new Product();
        p.setId(id);
        p.setName(name);
        p.setDescription(req.getParameter("description"));
        p.setPrice(price);

        int salePrice = WebUtil.parseInt(req.getParameter("salePrice"), 0);
        p.setSalePrice(salePrice > 0 ? salePrice : null);

        p.setStock(stock);
        p.setImage(req.getParameter("image") == null ? "/images/products/p1.svg" : req.getParameter("image"));
        p.setBrand(req.getParameter("brand"));
        p.setPetType(req.getParameter("petType") == null ? "ALL" : req.getParameter("petType"));
        p.setCategoryId(categoryId);
        p.setFeatured("true".equals(req.getParameter("featured")));
        p.setActive(!"false".equals(req.getParameter("active")));

        if (id > 0) {
            productDAO.update(p);
            req.getSession().setAttribute("message", "Đã cập nhật sản phẩm \"" + name + "\".");
        } else {
            productDAO.insert(p);
            req.getSession().setAttribute("message", "Đã thêm sản phẩm \"" + name + "\".");
        }

        resp.sendRedirect(req.getContextPath() + "/admin/products");
    }
}
