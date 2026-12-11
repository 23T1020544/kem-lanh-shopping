package controller;

import java.io.IOException;
import java.security.SecureRandom;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Chong tan cong CSRF: moi form POST phai kem token ngau nhien luu trong
 * session (truong an _csrf). Trang web khac khong biet token nay nen khong
 * gia mao duoc yeu cau thay doi du lieu bang trinh duyet cua nguoi dung.
 * Mien tru: file tinh /assets/ va /chat (chi doc du lieu, tra JSON).
 */
@WebFilter(filterName = "CsrfFilter", urlPatterns = {"/*"})
public class CsrfFilter implements Filter {

    private static final SecureRandom RANDOM = new SecureRandom();

    private String newToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        String path = req.getServletPath();
        if (path != null && path.startsWith("/assets/")) {
            chain.doFilter(request, response);
            return;
        }
        HttpSession session = req.getSession(true);
        String token = (String) session.getAttribute("csrfToken");
        if (token == null) {
            token = newToken();
            session.setAttribute("csrfToken", token);
        }
        if ("POST".equalsIgnoreCase(req.getMethod()) && !"/chat".equals(path)) {
            req.setCharacterEncoding("UTF-8");
            String sent = req.getParameter("_csrf");
            if (sent == null || !sent.equals(token)) {
                res.setStatus(HttpServletResponse.SC_FORBIDDEN);
                res.setContentType("text/html; charset=UTF-8");
                res.getWriter().println("<!DOCTYPE html><html lang=\"vi\"><head><meta charset=\"UTF-8\">"
                        + "<title>Yêu cầu không hợp lệ</title></head><body style=\"font-family:sans-serif;text-align:center;padding:60px\">"
                        + "<h2>Yêu cầu không hợp lệ (thiếu mã bảo mật CSRF)</h2>"
                        + "<p>Phiên làm việc có thể đã hết hạn. Vui lòng quay lại trang trước, tải lại trang rồi thử lại.</p>"
                        + "<p><a href=\"" + req.getContextPath() + "/home\">Về trang chủ Kem Lạnh Shop</a></p>"
                        + "</body></html>");
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
