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
 * Nhan danh gia sao + binh luan tu khach da mua san pham.
 */
@WebServlet(name = "ReviewServlet", urlPatterns = {"/review"})
public class ReviewServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        User user = (User) request.getSession().getAttribute("user");
        String idParam = request.getParameter("id_product");
        String ratingParam = request.getParameter("rating");
        String comment = request.getParameter("comment");
        if (user == null || idParam == null) {
            response.sendRedirect("login");
            return;
        }
        try {
            int id_product = Integer.parseInt(idParam);
            int rating = Integer.parseInt(ratingParam);
            if (rating >= 1 && rating <= 5
                    && comment != null && comment.trim().length() >= 3 && comment.trim().length() <= 500
                    && Database.getReviewDao().hasPurchased(user.getId(), id_product)
                    && Database.getReviewDao().findByUserAndProduct(user.getId(), id_product) == null) {
                Database.getReviewDao().insert(user.getId(), id_product, rating, comment.trim());
            }
            response.sendRedirect("product-detail?id=" + id_product);
        } catch (NumberFormatException e) {
            response.sendRedirect("home");
        }
    }
}
