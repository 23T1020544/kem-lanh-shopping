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

/**
 * Quan ly ma giam gia o trang admin.
 */
@WebServlet(name = "AdminCouponServlet", urlPatterns = {"/admin/coupons"})
public class AdminCouponServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        String idParam = request.getParameter("id");
        if (action != null && idParam != null) {
            try {
                int id = Integer.parseInt(idParam);
                if (action.equals("delete")) {
                    Database.getCouponDao().delete(id);
                } else if (action.equals("toggle")) {
                    boolean status = "1".equals(request.getParameter("status"));
                    Database.getCouponDao().setStatus(id, status);
                }
            } catch (NumberFormatException e) {
                // bo qua
            }
            response.sendRedirect("coupons");
            return;
        }
        request.setAttribute("lstCoupon", Database.getCouponDao().findAll());
        request.setAttribute("title", "Mã giảm giá - Admin");
        request.getRequestDispatcher("/views/admin/coupons.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        try {
            String code = request.getParameter("code").trim().toUpperCase();
            int percent = Integer.parseInt(request.getParameter("percent"));
            double min_subtotal = Double.parseDouble(request.getParameter("min_subtotal"));
            double max_discount = Double.parseDouble(request.getParameter("max_discount"));
            String expiry_date = request.getParameter("expiry_date");
            int usage_limit = 0;
            try { usage_limit = Math.max(0, Integer.parseInt(request.getParameter("usage_limit"))); }
            catch (Exception e) { usage_limit = 0; }
            if (!code.isEmpty() && percent >= 1 && percent <= 90) {
                Database.getCouponDao().insert(code, percent, min_subtotal, max_discount,
                        expiry_date == null || expiry_date.isEmpty() ? null : expiry_date, usage_limit);
            }
        } catch (Exception e) {
            // du lieu khong hop le thi bo qua
        }
        response.sendRedirect("coupons");
    }
}
