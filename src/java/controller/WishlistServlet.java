/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import data.dao.Database;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.User;

/**
 * Danh sach san pham yeu thich cua khach hang.
 */
@WebServlet(name = "WishlistServlet", urlPatterns = {"/wishlist"})
public class WishlistServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        String action = request.getParameter("action");
        String idParam = request.getParameter("id");
        if (action != null && idParam != null) {
            try {
                int id = Integer.parseInt(idParam);
                if (action.equals("add")) {
                    Database.getWishlistDao().add(user.getId(), id);
                } else if (action.equals("remove")) {
                    Database.getWishlistDao().remove(user.getId(), id);
                }
            } catch (NumberFormatException e) {
                // bo qua tham so khong hop le
            }
            String back = request.getParameter("back");
            if ("detail".equals(back) && idParam != null) {
                response.sendRedirect("product-detail?id=" + idParam);
            } else {
                response.sendRedirect("wishlist");
            }
            return;
        }
        request.setAttribute("lstCategory", Database.getCategoryDao().findAll());
        request.setAttribute("lstWishlist", Database.getWishlistDao().findByUser(user.getId()));
        request.setAttribute("title", "Sản phẩm yêu thích");
        request.getRequestDispatcher("/views/wishlist.jsp").forward(request, response);
    }
}
