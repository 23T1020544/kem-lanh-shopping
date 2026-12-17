package controller;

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
 * Bat buoc dang nhap cho cac trang ca nhan: thanh toan, chuyen khoan,
 * trang thanh cong va lich su don hang. Chua dang nhap thi chuyen ve
 * trang dang nhap, cac servlet khong can lap lai doan kiem tra nay.
 */
@WebFilter(filterName = "LoginFilter", urlPatterns = {"/checkout", "/bank-transfer", "/momo", "/checkout-success", "/orders", "/wishlist", "/review", "/apply-coupon", "/qr-code", "/profile", "/invoice", "/service-review", "/notifications"})
public class LoginFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        User user = (User) req.getSession().getAttribute("user");
        if (user == null) {
            res.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        chain.doFilter(request, response);
    }
}
