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
@WebServlet(name = "AdminOrderServlet", urlPatterns = {"/admin/orders"})
public class AdminOrderServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("lstOrder", Database.getOrderDao().findAll());
        request.setAttribute("title", "Quản lý đơn hàng");
        request.getRequestDispatcher("/views/admin/orders.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            String status = request.getParameter("status");
            String[] valid = {"PENDING", "CONFIRMED", "SHIPPING", "COMPLETED", "CANCELLED"};
            for (String s : valid) {
                if (s.equals(status)) {
                    Database.getOrderDao().updateStatus(id, status);
                    break;
                }
            }
        } catch (NumberFormatException e) { }
        response.sendRedirect(request.getContextPath() + "/admin/orders");
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }
}
