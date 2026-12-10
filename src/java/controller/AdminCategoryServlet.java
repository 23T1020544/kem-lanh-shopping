package controller;

import data.dao.Database;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Admin quan ly danh muc: them, sua, xoa.
 * Khong cho xoa danh muc van con san pham.
 */
@WebServlet(name = "AdminCategoryServlet", urlPatterns = {"/admin/categories"})
public class AdminCategoryServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("lstCategory", Database.getCategoryDao().findAll());
        request.setAttribute("title", "Quản lý danh mục - Admin");
        request.getRequestDispatcher("/views/admin/categories.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");
        String name = request.getParameter("name");
        try {
            if ("add".equals(action)) {
                if (name != null && name.trim().length() >= 2) {
                    Database.getCategoryDao().insert(name.trim());
                    request.getSession().setAttribute("msg_admin", "Đã thêm danh mục " + name.trim());
                } else {
                    request.getSession().setAttribute("error_admin", "Tên danh mục phải có ít nhất 2 ký tự!");
                }
            } else if ("update".equals(action)) {
                int id = Integer.parseInt(request.getParameter("id"));
                if (name != null && name.trim().length() >= 2) {
                    Database.getCategoryDao().update(id, name.trim());
                    request.getSession().setAttribute("msg_admin", "Đã sửa danh mục thành " + name.trim());
                } else {
                    request.getSession().setAttribute("error_admin", "Tên danh mục phải có ít nhất 2 ký tự!");
                }
            } else if ("delete".equals(action)) {
                int id = Integer.parseInt(request.getParameter("id"));
                int count = Database.getProductDao().findByCategory(id).size();
                if (count > 0) {
                    request.getSession().setAttribute("error_admin",
                            "Danh mục này còn " + count + " sản phẩm, không xóa được. Hãy chuyển sản phẩm sang danh mục khác trước.");
                } else {
                    Database.getCategoryDao().delete(id);
                    request.getSession().setAttribute("msg_admin", "Đã xóa danh mục.");
                }
            }
        } catch (NumberFormatException e) {
            // bo qua id khong hop le
        }
        response.sendRedirect(request.getContextPath() + "/admin/categories");
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }
}
