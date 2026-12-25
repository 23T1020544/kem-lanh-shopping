/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import data.dao.Database;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import model.CartItem;
import model.Coupon;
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
@WebServlet(name = "CheckoutServlet", urlPatterns = {"/checkout"})
public class CheckoutServlet extends HttpServlet {

    // Tinh lai so tien giam tu ma giam gia dang luu trong session (neu con hop le)
    private double currentDiscount(HttpSession session, double subtotal) {
        Coupon coupon = (Coupon) session.getAttribute("coupon");
        if (coupon == null) {
            return 0;
        }
        // Doc lai ma tu database de kiem tra trang thai va luot dung moi nhat
        coupon = Database.getCouponDao().findByCode(coupon.getCode());
        if (coupon == null) {
            session.removeAttribute("coupon");
            return 0;
        }
        session.setAttribute("coupon", coupon);
        if (!coupon.isAvailable() || subtotal < coupon.getMin_subtotal()) {
            return 0;
        }
        if (coupon.getExpiry_date() != null
                && coupon.getExpiry_date().compareTo(java.time.LocalDate.now().toString()) < 0) {
            return 0;
        }
        double discount = subtotal * coupon.getPercent() / 100.0;
        if (coupon.getMax_discount() > 0) {
            discount = Math.min(discount, coupon.getMax_discount());
        }
        return discount;
    }

    private void setTotals(HttpServletRequest request, HttpSession session, List<CartItem> cart) {
        double subtotal = 0;
        for (CartItem item : cart) {
            subtotal += item.getSubtotal();
        }
        double shippingFee = data.utils.Constants.shippingFee(subtotal);
        double discount = currentDiscount(session, subtotal);
        User user = (User) session.getAttribute("user");
        int pointsBalance = user == null ? 0 : Database.getPointDao().getBalance(user.getId());
        int pointsMax = (int) Math.min(pointsBalance,
                Math.floor((subtotal - discount) * data.utils.Constants.POINTS_MAX_RATIO
                        / data.utils.Constants.POINT_VALUE_VND));
        request.setAttribute("pointsBalance", pointsBalance);
        request.setAttribute("pointsMax", Math.max(0, pointsMax));
        request.setAttribute("subtotal", subtotal);
        request.setAttribute("shippingFee", shippingFee);
        request.setAttribute("discount", discount);
        request.setAttribute("grandTotal", Math.max(0, subtotal + shippingFee - discount));
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        if (cart == null || cart.isEmpty()) {
            response.sendRedirect("cart");
            return;
        }
        setTotals(request, session, cart);
        request.setAttribute("lstCategory", Database.getCategoryDao().findAll());
        request.setAttribute("cart", cart);
        request.setAttribute("title", "Thanh toán");
        request.getRequestDispatcher("/views/checkout.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        if (cart == null || cart.isEmpty()) {
            response.sendRedirect("cart");
            return;
        }
        String name = request.getParameter("name");
        String phone = request.getParameter("phone");
        String address = request.getParameter("address");
        String payment_method = request.getParameter("payment_method");
        String error = null;
        if (name == null || name.trim().length() < 2) {
            error = "Vui lòng nhập họ tên người nhận (ít nhất 2 ký tự)!";
        } else if (phone == null || !phone.matches("0\\d{9}")) {
            error = "Số điện thoại phải gồm 10 chữ số và bắt đầu bằng 0!";
        } else if (address == null || address.trim().length() < 10) {
            error = "Vui lòng nhập địa chỉ giao hàng đầy đủ (ít nhất 10 ký tự)!";
        } else if (payment_method == null || (!payment_method.equals("COD") && !payment_method.equals("BANK_TRANSFER") && !payment_method.equals("MOMO") && !payment_method.equals("CARD"))) {
            error = "Vui lòng chọn phương thức thanh toán!";
        }
        if (error == null && "CARD".equals(payment_method)) {
            // Kiem tra the GIA LAP truoc khi tao don: the sai thi khong tao don,
            // khong tru kho/diem/ma. So the va CVV khong luu, khong ghi log.
            error = data.utils.CardPayment.validate(
                    request.getParameter("card_number"), request.getParameter("card_holder"),
                    request.getParameter("card_expiry"), request.getParameter("card_cvv"));
        }
        if (error != null) {
            request.setAttribute("error_checkout", error);
            request.setAttribute("form_name", name);
            request.setAttribute("form_phone", phone);
            request.setAttribute("form_address", address);
            request.setAttribute("form_payment_method", payment_method);
            request.setAttribute("form_card_holder", request.getParameter("card_holder"));
            request.setAttribute("form_card_expiry", request.getParameter("card_expiry"));
            setTotals(request, session, cart);
            request.setAttribute("lstCategory", Database.getCategoryDao().findAll());
            request.setAttribute("cart", cart);
            request.setAttribute("title", "Thanh toán");
            request.getRequestDispatcher("/views/checkout.jsp").forward(request, response);
            return;
        }
        double subtotal = 0;
        for (CartItem item : cart) {
            subtotal += item.getSubtotal();
        }
        double discount = currentDiscount(session, subtotal);
        Coupon coupon = (Coupon) session.getAttribute("coupon");
        int pointsUsed = 0;
        try {
            pointsUsed = Math.max(0, Integer.parseInt(request.getParameter("points_used")));
        } catch (Exception e) {
            pointsUsed = 0;
        }
        int pointsBalance = Database.getPointDao().getBalance(user.getId());
        int pointsMax = (int) Math.min(pointsBalance,
                Math.floor((subtotal - discount) * data.utils.Constants.POINTS_MAX_RATIO
                        / data.utils.Constants.POINT_VALUE_VND));
        pointsUsed = Math.min(pointsUsed, Math.max(0, pointsMax));
        double pointsValue = pointsUsed * data.utils.Constants.POINT_VALUE_VND;
        double total = Math.max(0, subtotal + data.utils.Constants.shippingFee(subtotal) - discount - pointsValue);
        boolean cardPaid = "CARD".equals(payment_method);
        // The thanh toan thanh cong: don tu DA THANH TOAN + DA XAC NHAN ngay trong
        // transaction tao don, admin khong phai xac nhan thu cong.
        Order order = new Order(0, user.getId(), name.trim(), phone.trim(), address.trim(), total,
                cardPaid ? "CONFIRMED" : "PENDING", payment_method, cardPaid ? "PAID" : "UNPAID", null);
        order.setDiscount(discount);
        order.setPoints_used(pointsUsed);
        order.setCoupon_code(discount > 0 && coupon != null ? coupon.getCode() : null);
        int id_order = Database.getOrderDao().insert(order, cart);
        if (id_order < 0) {
            String errMsg = id_order == -2 ? "Đặt hàng thất bại: mã giảm giá đã hết lượt sử dụng. Vui lòng huỷ mã và thử lại!"
                    : id_order == -3 ? "Đặt hàng thất bại: điểm tích lũy của bạn không đủ. Vui lòng giảm số điểm sử dụng!"
                    : id_order == -4 ? "Đặt hàng thất bại do lỗi hệ thống. Nếu bạn là quản trị viên, hãy kiểm tra đã chạy file cập nhật database mới nhất chưa!"
                    : "Đặt hàng thất bại: một sản phẩm trong giỏ đã hết hàng hoặc không đủ số lượng tồn kho. Vui lòng kiểm tra lại giỏ hàng!";
            request.setAttribute("error_checkout", errMsg);
            setTotals(request, session, cart);
            request.setAttribute("lstCategory", Database.getCategoryDao().findAll());
            request.setAttribute("cart", cart);
            request.setAttribute("title", "Thanh toán");
            request.getRequestDispatcher("/views/checkout.jsp").forward(request, response);
            return;
        }
        String payLabel = cardPaid ? "Thẻ online (giả lập) - đã thanh toán, đã xác nhận tự động"
                : "BANK_TRANSFER".equals(payment_method) ? "Chuyển khoản ngân hàng (giả lập)"
                : "MOMO".equals(payment_method) ? "Ví MoMo (giả lập)" : "COD";
        Database.getNotificationDao().notifyAdmins("Đơn hàng mới #" + id_order,
                "Khách " + name.trim() + " vừa đặt đơn " + String.format("%,.0f", total) + " VNĐ (" + payLabel + ").",
                "admin/orders");
        if (cardPaid) {
            Database.getNotificationDao().notifyUser(user.getId(), "Thanh toán thành công đơn #" + id_order,
                    "Đơn hàng #" + id_order + " đã thanh toán bằng thẻ online (giả lập) và được xác nhận tự động, shop sẽ giao hàng sớm cho bạn.",
                    "orders?id=" + id_order);
        }
        session.removeAttribute("cart");
        session.removeAttribute("coupon");
        session.setAttribute("cartCount", 0);
        session.setAttribute("cartTotal", 0.0);
        if (payment_method.equals("BANK_TRANSFER")) {
            response.sendRedirect("bank-transfer?id=" + id_order);
        } else if (payment_method.equals("MOMO")) {
            response.sendRedirect("momo?id=" + id_order);
        } else {
            response.sendRedirect("checkout-success?id=" + id_order);
        }
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }
}
