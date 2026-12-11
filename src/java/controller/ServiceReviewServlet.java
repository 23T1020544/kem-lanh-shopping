package controller;

import data.dao.Database;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Order;
import model.User;

/**
 * Khach danh gia chat luong giao hang / dich vu sau khi don hoan thanh.
 * Moi don hang chi danh gia 1 lan.
 */
@WebServlet(name = "ServiceReviewServlet", urlPatterns = {"/service-review"})
public class ServiceReviewServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        User user = (User) request.getSession().getAttribute("user");
        int id_order = 0;
        int rating = 0;
        try {
            id_order = Integer.parseInt(request.getParameter("id_order"));
            rating = Integer.parseInt(request.getParameter("rating"));
        } catch (Exception e) {
            // du lieu khong hop le
        }
        String comment = request.getParameter("comment");
        Order order = id_order > 0 ? Database.getOrderDao().find(id_order) : null;
        boolean valid = user != null && order != null
                && order.getId_user() == user.getId()
                && "COMPLETED".equals(order.getStatus())
                && rating >= 1 && rating <= 5
                && Database.getServiceReviewDao().findByOrder(id_order) == null;
        if (valid) {
            boolean ok = Database.getServiceReviewDao().insert(user.getId(), id_order, rating,
                    comment == null ? null : comment.trim());
            request.getSession().setAttribute("msg_order", ok
                    ? "Cảm ơn bạn đã đánh giá chất lượng giao hàng của shop!"
                    : "Đánh giá thất bại, vui lòng thử lại!");
        }
        response.sendRedirect("orders?id=" + id_order);
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }
}
