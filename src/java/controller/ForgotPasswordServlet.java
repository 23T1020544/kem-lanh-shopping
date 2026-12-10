package controller;

import data.dao.Database;
import model.User;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Quen mat khau: khach nhap dung email + so dien thoai da dang ky
 * thi duoc dat lai mat khau moi (ban don gian cho bai tap, chua gui email).
 */
@WebServlet(name = "ForgotPasswordServlet", urlPatterns = {"/forgot-password"})
public class ForgotPasswordServlet extends HttpServlet {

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
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String password = request.getParameter("password");
        String confirm = request.getParameter("confirm");
        String error = null;
        User user = null;
        if (email == null || !email.contains("@") || phone == null || !phone.matches("0\\d{9}")) {
            error = "Vui lòng nhập đúng email và số điện thoại đã đăng ký!";
        } else if (password == null || password.length() < 6) {
            error = "Mật khẩu mới phải có ít nhất 6 ký tự!";
        } else if (!password.equals(confirm)) {
            error = "Mật khẩu nhập lại không khớp!";
        } else {
            user = Database.getUserDao().findByEmailAndPhone(email.trim(), phone.trim());
            if (user == null) {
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
        Database.getUserDao().updatePassword(user.getId(), password);
        request.getSession().setAttribute("success_register", "Đặt lại mật khẩu thành công! Anh/chị đăng nhập bằng mật khẩu mới nhé.");
        response.sendRedirect("login");
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }
}
