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

/**
 * Cho trinh duyet luu file tinh (anh, css, js) 7 ngay de lan vao sau tai nhanh hon.
 * File css/js da co dau phien ban ?v= nen doi giao dien van nhan ban moi.
 */
@WebFilter(filterName = "CacheFilter", urlPatterns = {"/assets/*"})
public class CacheFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletResponse res = (HttpServletResponse) response;
        res.setHeader("Cache-Control", "public, max-age=604800");
        chain.doFilter(request, response);
    }
}
