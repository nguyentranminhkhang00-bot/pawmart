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

        String id = req.getParameter("id") == null ? "" : req.getParameter("id").trim();
        String action = req.getParameter("action");
        User admin = (User) req.getSession().getAttribute("user");

        if ("delete".equals(action)) {
            String details = req.getParameter("details");
            boolean ok = !id.isEmpty() && productAuditDAO.softDelete(id, admin.getId(), admin.getFullName(), details);
            req.getSession().setAttribute(ok ? "message" : "error",
                    ok ? "Đã xoá mềm sản phẩm. Có thể khôi phục lại ở mục đã xoá."
                       : "Không xoá được: sản phẩm không tồn tại hoặc đã bị xoá trước đó.");
            resp.sendRedirect(req.getContextPath() + "/admin/products");
            return;
        }

        if ("restore".equals(action)) {
            boolean ok = !id.isEmpty() && productAuditDAO.restore(id);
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
        String categoryId = req.getParameter("categoryId") == null ? "" : req.getParameter("categoryId").trim();
        String imageUrl = req.getParameter("image") == null ? "/images/products/p1.svg" : req.getParameter("image");

        if (name.isEmpty() || categoryId.isEmpty()) {
            req.setAttribute("error", "Vui lòng nhập tên và chọn danh mục.");
            req.getRequestDispatcher("/WEB-INF/views/admin/product-form.jsp").forward(req, resp);
            return;
        }

        Product p = new Product();
        p.setName(name);
        p.setDescription(req.getParameter("description"));
        p.setImageUrl(imageUrl);
        p.setCategoryId(categoryId);

        if (!id.isEmpty()) {
            p.setId(id);
            productDAO.update(p);
            req.getSession().setAttribute("message", "Đã cập nhật sản phẩm \"" + name + "\".");
        } else {
            p.setId(productDAO.nextGoodId());
            productDAO.insert(p);
            req.getSession().setAttribute("message", "Đã thêm sản phẩm \"" + name + "\".");
        }

        resp.sendRedirect(req.getContextPath() + "/admin/products");
    }
}
