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
import jakarta.servlet.http.HttpServletResponse;
import model.User;

/**
 * Bao ve khu vuc quan tri: chi tai khoan co role "admin" moi duoc vao.
 * Chua dang nhap hoac khong phai admin thi chuyen ve trang dang nhap.
 * Nho co filter nay, cac servlet admin khong can lap lai doan kiem tra.
 */
@WebFilter(filterName = "AdminFilter", urlPatterns = {"/admin", "/admin/products", "/admin/orders", "/admin/coupons", "/admin/users", "/admin/categories", "/admin/contacts", "/admin/export-report", "/admin/profile"})
public class AdminFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        User user = (User) req.getSession().getAttribute("user");
        if (user == null || !"admin".equals(user.getRole())) {
            res.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        try {
            req.setAttribute("newContactCount", Database.getContactDao().countNew());
        } catch (Exception e) {
            req.setAttribute("newContactCount", 0);
        }
        chain.doFilter(request, response);
    }
}
