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
        String msg;
        boolean ok = false;
        try {
            String code = request.getParameter("code") == null ? ""
                    : request.getParameter("code").trim().toUpperCase().replaceAll("\\s+", "");
            int percent = (int) parseMoney(request.getParameter("percent"));
            double min_subtotal = parseMoney(request.getParameter("min_subtotal"));
            double max_discount = parseMoney(request.getParameter("max_discount"));
            String expiry_date = request.getParameter("expiry_date");
            int usage_limit = 0;
            try { usage_limit = Math.max(0, (int) parseMoney(request.getParameter("usage_limit"))); }
            catch (Exception e) { usage_limit = 0; }
            if (code.isEmpty()) {
                msg = "Chưa nhập mã giảm giá!";
            } else if (percent < 1 || percent > 90) {
                msg = "Phần trăm giảm phải từ 1 đến 90!";
            } else if (Database.getCouponDao().findByCode(code) != null) {
                msg = "Mã " + code + " đã tồn tại, hãy chọn mã khác!";
            } else {
                ok = Database.getCouponDao().insert(code, percent, min_subtotal, max_discount,
                        expiry_date == null || expiry_date.isEmpty() ? null : expiry_date, usage_limit);
                msg = ok ? "Đã thêm mã giảm giá " + code + " (" + percent + "%) thành công!"
                        : "Thêm mã thất bại, kiểm tra lại dữ liệu hoặc database!";
            }
        } catch (Exception e) {
            msg = "Dữ liệu không hợp lệ: các ô số chỉ nhập số, ví dụ đơn tối thiểu nhập 100000!";
        }
        request.getSession().setAttribute("msg_coupon", msg);
        request.getSession().setAttribute("msg_coupon_ok", ok);
        response.sendRedirect("coupons");
    }

    /** Doc so tien chap nhan ca dang 100000, 100.000 va 100,000. */
    private double parseMoney(String value) {
        if (value == null || value.trim().isEmpty()) {
            return 0;
        }
        return Double.parseDouble(value.trim().replace(".", "").replace(",", "").replace(" ", ""));
    }
}
