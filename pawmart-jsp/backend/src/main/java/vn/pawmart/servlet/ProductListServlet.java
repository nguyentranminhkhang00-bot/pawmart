package vn.pawmart.servlet;

import vn.pawmart.dao.ProductDAO;
import vn.pawmart.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import vn.pawmart.model.Product;

/**
 * Danh sách sản phẩm: /products?q=...&category=1&petType=CAT&sort=price_asc&page=1
 *
 * - q: từ khoá tìm theo tên/hãng
 * - category: id danh mục
 * - petType: CAT / DOG / ALL
 * - sort: price_asc, price_desc, best_selling, newest
 * - page: trang hiện tại, bắt đầu từ 1
 */
@WebServlet("/products")
public class ProductListServlet extends HttpServlet {

    private static final int PAGE_SIZE = 9;

    private final ProductDAO productDAO = new ProductDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String keyword = req.getParameter("q");
        Integer categoryId = null;
        if (req.getParameter("category") != null && !req.getParameter("category").isBlank()) {
            categoryId = WebUtil.parseInt(req.getParameter("category"), 0);
        }

        String petType = req.getParameter("petType");
        String sort = req.getParameter("sort");
        int page = Math.max(1, WebUtil.parseInt(req.getParameter("page"), 1));

        int total = productDAO.count(keyword, categoryId, petType);
        int totalPages = Math.max(1, (int) Math.ceil(total / (double) PAGE_SIZE));
        if (page > totalPages) {
            page = totalPages;
        }

        List<Product> products = productDAO.search(
                keyword, categoryId, petType, sort, (page - 1) * PAGE_SIZE, PAGE_SIZE);

        req.setAttribute("products", products);
        req.setAttribute("total", total);
        req.setAttribute("page", page);
        req.setAttribute("totalPages", totalPages);

        req.getRequestDispatcher("/WEB-INF/views/products.jsp").forward(req, resp);
    }
}
