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
 * Trang hoa don dang in duoc cua mot don hang (chinh chu don hoac admin).
 */
@WebServlet(name = "InvoiceServlet", urlPatterns = {"/invoice"})
public class InvoiceServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            Order order = Database.getOrderDao().find(id);
            if (order == null || (order.getId_user() != user.getId() && !"admin".equals(user.getRole()))) {
                response.sendRedirect("orders");
                return;
            }
            request.setAttribute("order", order);
            request.setAttribute("lstDetail", Database.getOrderDao().findDetails(id));
        } catch (NumberFormatException e) {
            response.sendRedirect("orders");
            return;
        }
        request.setAttribute("title", "Hóa đơn đơn hàng");
        request.getRequestDispatcher("/views/invoice.jsp").forward(request, response);
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }
}
