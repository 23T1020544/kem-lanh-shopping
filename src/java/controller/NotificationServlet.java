package controller;

import data.dao.Database;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Notification;
import model.User;

/**
 * Trang thong bao: xem danh sach, bam vao mot thong bao thi danh dau da doc
 * va chuyen toi trang lien quan.
 */
@WebServlet(name = "NotificationServlet", urlPatterns = {"/notifications"})
public class NotificationServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        String idParam = request.getParameter("id");
        if (idParam != null) {
            try {
                int id = Integer.parseInt(idParam);
                Notification n = Database.getNotificationDao().find(id);
                if (n != null && user != null && n.getId_user() == user.getId()) {
                    Database.getNotificationDao().markRead(id, user.getId());
                    String link = n.getLink();
                    if (link != null && !link.isEmpty() && !link.startsWith("http")) {
                        response.sendRedirect(request.getContextPath() + "/" + link);
                        return;
                    }
                }
            } catch (NumberFormatException e) {
                // bo qua id khong hop le
            }
            response.sendRedirect("notifications");
            return;
        }
        request.setAttribute("lstCategory", Database.getCategoryDao().findAll());
        request.setAttribute("lstAllNotification",
                Database.getNotificationDao().findByUser(user.getId(), 50));
        request.setAttribute("title", "Thông báo");
        request.getRequestDispatcher("/views/notifications.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        if (user != null && "read-all".equals(request.getParameter("action"))) {
            Database.getNotificationDao().markAllRead(user.getId());
        }
        response.sendRedirect("notifications");
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }
}
