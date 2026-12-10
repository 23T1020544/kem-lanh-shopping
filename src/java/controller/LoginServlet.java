/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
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

/**
 *
 * @author tinhl
 */
@WebServlet(name = "LoginServlet", urlPatterns = {"/login"})
public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("lstCategory", Database.getCategoryDao().findAll());
        request.setAttribute("title", "Đăng nhập");
        request.getRequestDispatcher("/views/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String emailphone = request.getParameter("emailphone");
        String password = request.getParameter("password");
        User user = null;
        if (emailphone != null && password != null && !emailphone.trim().isEmpty() && !password.isEmpty()) {
            user = Database.getUserDao().findUser(emailphone.trim(), password);
        }
        if (user == null) {
            request.getSession().setAttribute("error_login", "Thông tin đăng nhập không đúng!");
            response.sendRedirect("login");
        } else if (!user.isStatus()) {
            request.getSession().setAttribute("error_login", "Tài khoản của bạn đã bị khóa, vui lòng liên hệ shop qua hotline 0901 000 001!");
            response.sendRedirect("login");
        } else {
            request.getSession().removeAttribute("error_login");
            request.getSession().setAttribute("user", user);
            request.getSession().setAttribute("username", API.getName(user.getName()));
            if (user.getRole().equals("admin")) {
                response.sendRedirect("admin");
            } else {
                response.sendRedirect("home");
            }
        }
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }
}
