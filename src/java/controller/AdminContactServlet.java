package controller;

import data.dao.Database;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Admin xem cac tin nhan khach gui tu trang Lien he.
 */
@WebServlet(name = "AdminContactServlet", urlPatterns = {"/admin/contacts"})
public class AdminContactServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("lstContact", Database.getContactDao().findAll());
        request.setAttribute("title", "Tin nhắn liên hệ - Admin");
        request.getRequestDispatcher("/views/admin/contacts.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if ("delete".equals(request.getParameter("action"))) {
            try {
                Database.getContactDao().delete(Integer.parseInt(request.getParameter("id")));
                request.getSession().setAttribute("msg_admin", "Đã xóa tin nhắn liên hệ.");
            } catch (NumberFormatException e) {
                // bo qua id khong hop le
            }
        }
        response.sendRedirect(request.getContextPath() + "/admin/contacts");
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }
}
