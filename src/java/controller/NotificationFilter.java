package controller;

import data.dao.Database;
import java.io.IOException;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import model.User;

/**
 * Nap so thong bao chua doc + 5 thong bao moi nhat cho chuong thong bao
 * o thanh menu (khach va admin dung chung).
 */
@WebFilter(filterName = "NotificationFilter", urlPatterns = {"/*"})
public class NotificationFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        String path = req.getServletPath();
        if (path == null || !path.startsWith("/assets/")) {
            try {
                User user = (User) req.getSession(false) == null ? null
                        : (User) req.getSession(false).getAttribute("user");
                if (user != null) {
                    req.setAttribute("notifCount", Database.getNotificationDao().countUnread(user.getId()));
                    req.setAttribute("lstNotification", Database.getNotificationDao().findByUser(user.getId(), 5));
                }
            } catch (Exception e) {
                // database chua co bang notifications thi bo qua, khong lam hong trang
            }
        }
        chain.doFilter(request, response);
    }
}
