/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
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
 *
 * @author tinhl
 */
@WebServlet(name = "RegisterServlet", urlPatterns = {"/register"})
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("lstCategory", Database.getCategoryDao().findAll());
        request.setAttribute("title", "Đăng ký");
        request.getRequestDispatcher("/views/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String password = request.getParameter("password");
        String confirm = request.getParameter("confirm_password");
        String error = null;
        if (name == null || name.trim().length() < 2) {
            error = "Họ tên phải có ít nhất 2 ký tự!";
        } else if (email == null || !email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            error = "Email không đúng định dạng!";
        } else if (phone == null || !phone.matches("0\\d{9}")) {
            error = "Số điện thoại phải gồm 10 chữ số và bắt đầu bằng 0!";
        } else if (password == null || password.length() < 6) {
            error = "Mật khẩu phải có ít nhất 6 ký tự!";
        } else if (!password.equals(confirm)) {
            error = "Mật khẩu nhập lại không khớp!";
        } else if (Database.getUserDao().findByEmailOrPhone(email.trim(), phone.trim()) != null) {
            error = "Email hoặc số điện thoại đã được đăng ký!";
        }
        if (error != null) {
            request.setAttribute("error_register", error);
            request.setAttribute("name", name);
            request.setAttribute("email", email);
            request.setAttribute("phone", phone);
            request.setAttribute("lstCategory", Database.getCategoryDao().findAll());
            request.setAttribute("title", "Đăng ký");
            request.getRequestDispatcher("/views/register.jsp").forward(request, response);
            return;
        }
        boolean ok = Database.getUserDao().insert(name.trim(), email.trim(), phone.trim(), password);
        if (ok) {
            request.getSession().setAttribute("success_register", "Đăng ký thành công! Mời bạn đăng nhập.");
            response.sendRedirect("login");
        } else {
            request.setAttribute("error_register", "Đăng ký thất bại, vui lòng thử lại!");
            request.setAttribute("lstCategory", Database.getCategoryDao().findAll());
            request.setAttribute("title", "Đăng ký");
            request.getRequestDispatcher("/views/register.jsp").forward(request, response);
        }
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }
}
