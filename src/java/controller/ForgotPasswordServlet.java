package controller;

import data.dao.Database;
import model.User;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Quen mat khau: khach nhap dung email + so dien thoai da dang ky
 * thi duoc dat lai mat khau moi (ban don gian cho bai tap, chua gui email).
 *
 * Bao mat:
 * - Tai khoan quan tri (role admin) KHONG dat lai mat khau qua trang nay,
 *   admin doi mat khau trong Ho so ca nhan sau khi dang nhap. Trang nay
 *   chi can email + so dien thoai nen neu cho admin dung thi ai biet
 *   email/so dien thoai cua admin cung chiem duoc tai khoan.
 * - Gioi han so lan thu sai trong mot phien de chong do thong tin.
 */
@WebServlet(name = "ForgotPasswordServlet", urlPatterns = {"/forgot-password"})
public class ForgotPasswordServlet extends HttpServlet {

    private static final int MAX_ATTEMPTS = 5;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("lstCategory", Database.getCategoryDao().findAll());
        request.setAttribute("title", "Quên mật khẩu");
        request.getRequestDispatcher("/views/forgot-password.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession();
        Integer attempts = (Integer) session.getAttribute("forgotAttempts");
        int failed = attempts == null ? 0 : attempts;

        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String password = request.getParameter("password");
        String confirm = request.getParameter("confirm");
        String error = null;
        User user = null;
        if (failed >= MAX_ATTEMPTS) {
            error = "Bạn đã thử sai quá nhiều lần. Vui lòng đóng trình duyệt, mở lại sau ít phút rồi thử lại!";
        } else if (email == null || !email.contains("@") || phone == null || !phone.matches("0\\d{9}")) {
            error = "Vui lòng nhập đúng email và số điện thoại đã đăng ký!";
        } else if (password == null || password.length() < 6) {
            error = "Mật khẩu mới phải có ít nhất 6 ký tự!";
        } else if (!password.equals(confirm)) {
            error = "Mật khẩu nhập lại không khớp!";
        } else {
            user = Database.getUserDao().findByEmailAndPhone(email.trim(), phone.trim());
            // Tai khoan admin khong dat lai mat khau qua trang nay.
            // Thong bao chung chung de khong lo thong tin tai khoan.
            if (user == null || "admin".equals(user.getRole())) {
                // Chi dem lan sai thong tin tai khoan, khong dem loi go mat khau
                session.setAttribute("forgotAttempts", failed + 1);
                error = "Không tìm thấy tài khoản nào khớp cả email và số điện thoại này!";
            }
        }
        if (error != null) {
            request.setAttribute("error_forgot", error);
            request.setAttribute("lstCategory", Database.getCategoryDao().findAll());
            request.setAttribute("title", "Quên mật khẩu");
            request.getRequestDispatcher("/views/forgot-password.jsp").forward(request, response);
            return;
        }
        session.removeAttribute("forgotAttempts");
        Database.getUserDao().updatePassword(user.getId(), password);
        session.setAttribute("success_register", "Đặt lại mật khẩu thành công! Anh/chị đăng nhập bằng mật khẩu mới nhé.");
        response.sendRedirect("login");
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }
}
