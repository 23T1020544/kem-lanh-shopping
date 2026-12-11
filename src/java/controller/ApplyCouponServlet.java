/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import data.dao.Database;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.CartItem;
import model.Coupon;

/**
 * Ap dung hoac huy ma giam gia cho don hang dang thanh toan.
 */
@WebServlet(name = "ApplyCouponServlet", urlPatterns = {"/apply-coupon"})
public class ApplyCouponServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Huy ma giam gia
        request.getSession().removeAttribute("coupon");
        request.getSession().setAttribute("coupon_msg", "Đã huỷ mã giảm giá.");
        response.sendRedirect("checkout");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        String code = request.getParameter("code");
        if (cart == null || cart.isEmpty() || code == null || code.trim().isEmpty()) {
            response.sendRedirect("checkout");
            return;
        }
        double subtotal = 0;
        for (CartItem item : cart) {
            subtotal += item.getSubtotal();
        }
        Coupon coupon = Database.getCouponDao().findByCode(code.trim().toUpperCase());
        String msg;
        if (coupon == null || !coupon.isStatus()) {
            msg = "Mã giảm giá không tồn tại hoặc đã bị tắt!";
            session.removeAttribute("coupon");
        } else if (coupon.getExpiry_date() != null
                && coupon.getExpiry_date().compareTo(java.time.LocalDate.now().toString()) < 0) {
            msg = "Mã giảm giá đã hết hạn sử dụng!";
            session.removeAttribute("coupon");
        } else if (!coupon.isAvailable()) {
            msg = "Mã giảm giá đã hết lượt sử dụng!";
            session.removeAttribute("coupon");
        } else if (subtotal < coupon.getMin_subtotal()) {
            msg = "Đơn hàng chưa đạt giá trị tối thiểu để dùng mã này!";
            session.removeAttribute("coupon");
        } else {
            session.setAttribute("coupon", coupon);
            msg = "Đã áp dụng mã " + coupon.getCode() + " (giảm " + coupon.getPercent() + "%).";
        }
        session.setAttribute("coupon_msg", msg);
        response.sendRedirect("checkout");
    }
}
