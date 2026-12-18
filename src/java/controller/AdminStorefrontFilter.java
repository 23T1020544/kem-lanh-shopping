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
 * Tai khoan admin chi lam quan tri, khong dung cac trang ban hang nhu khach.
 * Neu session dang la admin ma truy cap trang ban hang (trang chu, chi tiet
 * san pham, gio hang, thanh toan, yeu thich, don hang cua khach...) thi
 * chuyen huong ve trang quan tri. Admin van vao duoc toan bo /admin*,
 * ho so quan tri (/admin/profile), thong bao, dang xuat va tai nguyen tinh /assets/*.
 * Khach chua dang nhap va khach thuong khong bi anh huong.
 */
@WebFilter(filterName = "AdminStorefrontFilter", urlPatterns = {
    "/", "/index.html", "/home", "/product-detail", "/cart", "/checkout",
    "/bank-transfer", "/momo", "/checkout-success", "/wishlist", "/orders",
    "/apply-coupon", "/review", "/service-review", "/invoice", "/qr-code",
    "/search-suggest", "/chat", "/about", "/contact", "/policy", "/faq",
    "/login", "/register", "/forgot-password", "/profile"
})
public class AdminStorefrontFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        User user = (User) req.getSession().getAttribute("user");
        if (user != null && "admin".equals(user.getRole())) {
            // Ho so cua admin nam rieng trong khu quan tri, khong dung chung
            // trang tai khoan cua khach.
            if ("/profile".equals(req.getServletPath())) {
                res.sendRedirect(req.getContextPath() + "/admin/profile");
            } else {
                res.sendRedirect(req.getContextPath() + "/admin");
            }
            return;
        }
        chain.doFilter(request, response);
    }
}
