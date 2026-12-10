/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import data.dao.Database;
import model.Product;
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
@WebServlet(name = "ProductDetailServlet", urlPatterns = {"/product-detail"})
public class ProductDetailServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("lstCategory", Database.getCategoryDao().findAll());
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            Product product = Database.getProductDao().find(id);
            if (product == null) {
                response.sendRedirect("home");
                return;
            }
            request.setAttribute("product", product);
            request.setAttribute("lstRelated", Database.getProductDao().findByCategory(product.getId_category()));
            request.setAttribute("lstReview", Database.getReviewDao().findByProduct(id));
            model.User user = (model.User) request.getSession().getAttribute("user");
            boolean canReview = false;
            boolean inWishlist = false;
            if (user != null) {
                canReview = Database.getReviewDao().hasPurchased(user.getId(), id)
                        && Database.getReviewDao().findByUserAndProduct(user.getId(), id) == null;
                inWishlist = Database.getWishlistDao().contains(user.getId(), id);
            }
            request.setAttribute("canReview", canReview);
            request.setAttribute("inWishlist", inWishlist);
            request.setAttribute("title", product.getName());
            request.getRequestDispatcher("/views/product-detail.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendRedirect("home");
        }
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }
}
