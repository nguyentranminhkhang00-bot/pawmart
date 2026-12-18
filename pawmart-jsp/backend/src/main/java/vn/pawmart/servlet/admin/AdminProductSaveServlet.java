package vn.pawmart.servlet.admin;

import vn.pawmart.dao.ProductAuditDAO;
import vn.pawmart.dao.ProductDAO;
import vn.pawmart.model.Product;
import vn.pawmart.model.User;
import vn.pawmart.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Lưu sản phẩm (POST từ form) + bật/tắt bán + xoá mềm / khôi phục.
 *
 * - POST /admin/product-save                    → thêm hoặc sửa
 * - POST /admin/product-save (action=toggle)    → đổi active
 * - POST /admin/product-save (action=delete)    → xoá mềm + ghi audit (actor lấy từ session)
 * - POST /admin/product-save (action=restore)   → khôi phục sản phẩm đã xoá mềm
 */
@WebServlet("/admin/product-save")
public class AdminProductSaveServlet extends HttpServlet {

    private final ProductDAO productDAO = new ProductDAO();
    private final ProductAuditDAO productAuditDAO = new ProductAuditDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        int id = WebUtil.parseInt(req.getParameter("id"), 0);
        String action = req.getParameter("action");
        User admin = (User) req.getSession().getAttribute("user");

        if ("delete".equals(action)) {
            String details = req.getParameter("details");
            boolean ok = productAuditDAO.softDelete(id, admin.getId(), admin.getFullName(), details);
            req.getSession().setAttribute(ok ? "message" : "error",
                    ok ? "Đã xoá mềm sản phẩm. Có thể khôi phục lại ở mục đã xoá."
                       : "Không xoá được: sản phẩm không tồn tại hoặc đã bị xoá trước đó.");
            resp.sendRedirect(req.getContextPath() + "/admin/products");
            return;
        }

        if ("restore".equals(action)) {
            boolean ok = productAuditDAO.restore(id);
            req.getSession().setAttribute(ok ? "message" : "error",
                    ok ? "Đã khôi phục sản phẩm." : "Không tìm thấy sản phẩm đã xoá cần khôi phục.");
            resp.sendRedirect(req.getContextPath() + "/admin/products");
            return;
        }

        if ("toggle".equals(action)) {
            Product current = productDAO.findById(id);
            if (current == null) {
                req.getSession().setAttribute("error", "Không tìm thấy sản phẩm.");
            } else if (current.isDeleted()) {
                req.getSession().setAttribute("error", "Sản phẩm đã xoá mềm, hãy khôi phục trước khi mở/ngừng bán.");
            } else {
                boolean active = "true".equals(req.getParameter("active"));
                productDAO.setActive(id, active);
                req.getSession().setAttribute("message",
                        active ? "Đã mở bán sản phẩm." : "Đã ngừng bán sản phẩm.");
            }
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
