package controller;

import data.dao.Database;
import model.User;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Admin quan ly nguoi dung: xem danh sach va khoa/mo khoa tai khoan khach.
 */
@WebServlet(name = "AdminUserServlet", urlPatterns = {"/admin/users"})
public class AdminUserServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("lstUser", Database.getUserDao().findAll());
        request.setAttribute("title", "Quản lý người dùng - Admin");
        request.getRequestDispatcher("/views/admin/users.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");
        if ("toggle".equals(action)) {
            try {
                int id = Integer.parseInt(request.getParameter("id"));
                User target = Database.getUserDao().find(id);
                if (target != null && !"admin".equals(target.getRole())) {
                    Database.getUserDao().setStatus(id, !target.isStatus());
                    request.getSession().setAttribute("msg_admin",
                            (target.isStatus() ? "Đã khóa tài khoản " : "Đã mở khóa tài khoản ") + target.getEmail());
                } else {
                    request.getSession().setAttribute("error_admin", "Không thể khóa tài khoản quản trị viên!");
                }
            } catch (NumberFormatException e) {
                // bo qua id khong hop le
            }
        }
        response.sendRedirect(request.getContextPath() + "/admin/users");
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }
}
