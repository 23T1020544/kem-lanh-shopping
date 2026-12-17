package controller;

import data.dao.Database;
import data.utils.API;
import model.User;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Trang tai khoan ca nhan: sua ho ten, so dien thoai, dia chi giao hang
 * mac dinh va doi mat khau.
 */
@WebServlet(name = "ProfileServlet", urlPatterns = {"/profile"})
public class ProfileServlet extends HttpServlet {

    private void show(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("lstCategory", Database.getCategoryDao().findAll());
        User user = (User) request.getSession().getAttribute("user");
        if (user != null) {
            request.setAttribute("lstMyContact", Database.getContactDao().findByUser(user.getId()));
            request.setAttribute("pointsBalance", Database.getPointDao().getBalance(user.getId()));
            request.setAttribute("lstPointTx", Database.getPointDao().findByUser(user.getId()));
        }
        request.setAttribute("title", "Tài khoản của tôi");
        request.getRequestDispatcher("/views/profile.jsp").forward(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        show(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        String action = request.getParameter("action");
        if ("password".equals(action)) {
            String oldPw = request.getParameter("old_password");
            String newPw = request.getParameter("new_password");
            String confirm = request.getParameter("confirm");
            if (newPw == null || newPw.length() < 6) {
                request.setAttribute("error_profile", "Mật khẩu mới phải có ít nhất 6 ký tự!");
            } else if (!newPw.equals(confirm)) {
                request.setAttribute("error_profile", "Mật khẩu nhập lại không khớp!");
            } else if (Database.getUserDao().findUser(user.getEmail(), oldPw) == null) {
                request.setAttribute("error_profile", "Mật khẩu hiện tại không đúng!");
            } else if (Database.getUserDao().updatePassword(user.getId(), newPw)) {
                request.setAttribute("msg_profile", "Đổi mật khẩu thành công!");
            } else {
                request.setAttribute("error_profile", "Đổi mật khẩu thất bại, vui lòng thử lại!");
            }
        } else {
            String name = request.getParameter("name");
            String phone = request.getParameter("phone");
            String address = request.getParameter("address");
            if (name == null || name.trim().length() < 2) {
                request.setAttribute("error_profile", "Họ tên phải có ít nhất 2 ký tự!");
            } else if (phone == null || !phone.matches("0\\d{9}")) {
                request.setAttribute("error_profile", "Số điện thoại phải gồm 10 chữ số và bắt đầu bằng 0!");
            } else {
                User other = Database.getUserDao().findByEmailOrPhone(user.getEmail(), phone.trim());
                if (other != null && other.getId() != user.getId()
                        && other.getPhone() != null && other.getPhone().equals(phone.trim())) {
                    request.setAttribute("error_profile", "Số điện thoại này đã được dùng bởi tài khoản khác!");
                } else if (Database.getUserDao().updateProfile(user.getId(), name.trim(), phone.trim(),
                        address == null ? null : address.trim())) {
                    User fresh = Database.getUserDao().find(user.getId());
                    session.setAttribute("user", fresh);
                    session.setAttribute("username", API.getName(fresh.getName()));
                    request.setAttribute("msg_profile", "Cập nhật thông tin thành công!");
                } else {
                    request.setAttribute("error_profile", "Cập nhật thất bại, vui lòng thử lại!");
                }
            }
        }
        show(request, response);
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }
}
