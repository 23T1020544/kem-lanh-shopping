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
@WebServlet(name = "AdminServlet", urlPatterns = {"/admin"})
public class AdminServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("countProduct", Database.getProductDao().findAll().size());
        request.setAttribute("countCategory", Database.getCategoryDao().findAll().size());
        request.setAttribute("countUser", Database.getUserDao().findAll().size());
        request.setAttribute("lstOrder", Database.getOrderDao().findAll());
        request.setAttribute("countOrder", Database.getOrderDao().findAll().size());
        request.setAttribute("lstProduct", Database.getProductDao().findAll());
        request.setAttribute("revenueToday", Database.getOrderDao().revenueToday());
        request.setAttribute("revenueMonth", Database.getOrderDao().revenueMonth());
        request.setAttribute("countPending", Database.getOrderDao().countByStatus("PENDING"));
        request.setAttribute("countConfirmed", Database.getOrderDao().countByStatus("CONFIRMED"));
        request.setAttribute("countShipping", Database.getOrderDao().countByStatus("SHIPPING"));
        request.setAttribute("countCompleted", Database.getOrderDao().countByStatus("COMPLETED"));
        request.setAttribute("countCancelled", Database.getOrderDao().countByStatus("CANCELLED"));
        // Doanh thu 7 ngay gan nhat (dien du ngay khong co don)
        java.util.Map<String, Double> byDate = new java.util.HashMap<>();
        for (model.DailyRevenue d : Database.getOrderDao().revenueLast7Days()) {
            byDate.put(d.getDate(), d.getRevenue());
        }
        java.util.List<model.DailyRevenue> revenue7 = new java.util.ArrayList<>();
        double maxRevenue = 0;
        java.time.LocalDate today = java.time.LocalDate.now();
        for (int i = 6; i >= 0; i--) {
            String date = today.minusDays(i).toString();
            double revenue = byDate.getOrDefault(date, 0.0);
            if (revenue > maxRevenue) {
                maxRevenue = revenue;
            }
            revenue7.add(new model.DailyRevenue(date, revenue));
        }
        request.setAttribute("revenue7", revenue7);
        request.setAttribute("maxRevenue", maxRevenue);
        request.setAttribute("lstLowStock", Database.getProductDao().findLowStock(5));
        request.setAttribute("lstBestSeller", Database.getProductDao().findBestSellers(5));
        request.setAttribute("serviceAvg", Database.getServiceReviewDao().avgRating());
        request.setAttribute("serviceCount", Database.getServiceReviewDao().countAll());
        request.setAttribute("lstServiceReview", Database.getServiceReviewDao().findRecent(5));
        request.setAttribute("title", "Quản trị - Kem Lạnh Shop");
        request.getRequestDispatcher("/views/admin/dashboard.jsp").forward(request, response);
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }
}
