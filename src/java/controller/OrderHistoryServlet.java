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
@WebServlet(name = "OrderHistoryServlet", urlPatterns = {"/orders"})
public class OrderHistoryServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        request.setAttribute("lstCategory", Database.getCategoryDao().findAll());
        String action = request.getParameter("action");
        if (action != null && request.getParameter("id") != null) {
            try {
                int idAction = Integer.parseInt(request.getParameter("id"));
                model.Order orderAction = Database.getOrderDao().find(idAction);
                if (orderAction != null && orderAction.getId_user() == user.getId()) {
                    if (action.equals("cancel") && "PENDING".equals(orderAction.getStatus())) {
                        Database.getOrderDao().cancelOrder(idAction);
                    } else if (action.equals("reorder")) {
                        jakarta.servlet.http.HttpSession session = request.getSession();
                        java.util.List<model.CartItem> cart = (java.util.List<model.CartItem>) session.getAttribute("cart");
                        if (cart == null) {
                            cart = new java.util.ArrayList<>();
                            session.setAttribute("cart", cart);
                        }
                        for (model.OrderDetail detail : Database.getOrderDao().findDetails(idAction)) {
                            model.Product product = Database.getProductDao().find(detail.getId_product());
                            if (product == null || !product.isStatus()) {
                                continue;
                            }
                            boolean found = false;
                            for (model.CartItem item : cart) {
                                if (item.getProduct().getId() == product.getId()) {
                                    item.setQuantity(item.getQuantity() + detail.getQuantity());
                                    found = true;
                                    break;
                                }
                            }
                            if (!found) {
                                cart.add(new model.CartItem(product, detail.getQuantity()));
                            }
                        }
                        int count = 0;
                        double total = 0;
                        for (model.CartItem item : cart) {
                            count += item.getQuantity();
                            total += item.getSubtotal();
                        }
                        session.setAttribute("cartCount", count);
                        session.setAttribute("cartTotal", total);
                        response.sendRedirect("cart");
                        return;
                    }
                }
            } catch (NumberFormatException e) {
                // bo qua
            }
            response.sendRedirect("orders");
            return;
        }
        String idParam = request.getParameter("id");
        if (idParam != null) {
            try {
                int id = Integer.parseInt(idParam);
                Order order = Database.getOrderDao().find(id);
                if (order == null || order.getId_user() != user.getId()) {
                    response.sendRedirect("orders");
                    return;
                }
                request.setAttribute("order", order);
                request.setAttribute("lstDetail", Database.getOrderDao().findDetails(id));
                request.setAttribute("serviceReview", Database.getServiceReviewDao().findByOrder(id));
                request.setAttribute("title", "Chi tiết đơn hàng #" + id);
                request.getRequestDispatcher("/views/order-detail.jsp").forward(request, response);
                return;
            } catch (NumberFormatException e) {
                response.sendRedirect("orders");
                return;
            }
        }
        request.setAttribute("lstOrder", Database.getOrderDao().findByUser(user.getId()));
        request.setAttribute("title", "Đơn hàng của tôi");
        request.getRequestDispatcher("/views/order-history.jsp").forward(request, response);
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }
}
