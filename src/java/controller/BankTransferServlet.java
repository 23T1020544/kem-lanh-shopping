/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import data.dao.Database;
import model.Order;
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
@WebServlet(name = "BankTransferServlet", urlPatterns = {"/bank-transfer"})
public class BankTransferServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            Order order = Database.getOrderDao().find(id);
            if (order == null || order.getId_user() != user.getId()) {
                response.sendRedirect("home");
                return;
            }
            request.setAttribute("order", order);
        } catch (NumberFormatException e) {
            response.sendRedirect("home");
            return;
        }
        request.setAttribute("lstCategory", Database.getCategoryDao().findAll());
        request.setAttribute("title", "Chuyển khoản ngân hàng");
        request.getRequestDispatcher("/views/bank-transfer.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            Order order = Database.getOrderDao().find(id);
            if (order != null && order.getId_user() == user.getId()
                    && Database.getOrderDao().confirmPaidOrder(id)) {
                Database.getNotificationDao().notifyUser(user.getId(), "Thanh toán thành công đơn #" + id,
                        "Đơn hàng #" + id + " đã thanh toán bằng chuyển khoản ngân hàng (giả lập) và được xác nhận tự động, shop sẽ giao hàng sớm cho bạn.",
                        "orders?id=" + id);
                Database.getNotificationDao().notifyAdmins("Đơn #" + id + " đã thanh toán tự động",
                        "Khách đã thanh toán đơn #" + id + " bằng chuyển khoản ngân hàng (giả lập); đơn đã tự xác nhận, không cần xác nhận thủ công.",
                        "admin/orders");
            }
            response.sendRedirect("checkout-success?id=" + id);
        } catch (NumberFormatException e) {
            response.sendRedirect("home");
        }
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }
}
