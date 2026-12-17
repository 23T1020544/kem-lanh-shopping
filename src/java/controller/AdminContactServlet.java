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
        request.setAttribute("title", "CSKH - Góp ý - Admin");
        request.getRequestDispatcher("/views/admin/contacts.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if ("update".equals(request.getParameter("action"))) {
            try {
                int id = Integer.parseInt(request.getParameter("id"));
                String status = request.getParameter("status");
                if (!"MOI".equals(status) && !"DANG_XU_LY".equals(status) && !"DA_XONG".equals(status)) {
                    status = "DANG_XU_LY";
                }
                String reply = request.getParameter("reply");
                Database.getContactDao().updateStatus(id, status,
                        reply == null || reply.trim().isEmpty() ? null : reply.trim());
                for (model.Contact ct : Database.getContactDao().findAll()) {
                    if (ct.getId() == id && ct.getId_user() != null) {
                        Database.getNotificationDao().notifyUser(ct.getId_user(),
                                "Shop đã phản hồi góp ý của bạn",
                                reply == null || reply.trim().isEmpty()
                                        ? "Góp ý của bạn đang được shop xử lý."
                                        : reply.trim(),
                                "profile");
                        break;
                    }
                }
                request.getSession().setAttribute("msg_admin", "Đã cập nhật trạng thái xử lý tin nhắn.");
            } catch (NumberFormatException e) {
                // bo qua id khong hop le
            }
        } else if ("delete".equals(request.getParameter("action"))) {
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
