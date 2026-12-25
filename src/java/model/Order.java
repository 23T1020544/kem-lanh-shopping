/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author tinhl
 */
public class Order {
    int id;
    int id_user;
    String customer_name;
    String phone;
    String address;
    double total;
    String status;
    String payment_method;
    String payment_status;
    String created_at;
    double discount;
    String coupon_code;
    int points_used;
    int points_earned;

    public Order(int id, int id_user, String customer_name, String phone, String address, double total, String status, String payment_method, String payment_status, String created_at) {
        this.discount = 0;
        this.coupon_code = null;
        this.id = id;
        this.id_user = id_user;
        this.customer_name = customer_name;
        this.phone = phone;
        this.address = address;
        this.total = total;
        this.status = status;
        this.payment_method = payment_method;
        this.payment_status = payment_status;
        this.created_at = created_at;
    }

    public int getId() { return id; }
    public int getId_user() { return id_user; }
    public String getCustomer_name() { return customer_name; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public double getTotal() { return total; }
    public String getStatus() { return status; }
    public String getPayment_method() { return payment_method; }
    public String getPayment_status() { return payment_status; }
    public String getPayment_method_label() {
        if ("CARD".equals(payment_method)) return "Thẻ online (giả lập)";
        if ("BANK_TRANSFER".equals(payment_method)) return "Chuyển khoản ngân hàng (giả lập)";
        if ("MOMO".equals(payment_method)) return "Ví MoMo (giả lập)";
        return "Thanh toán khi nhận hàng (COD)";
    }
    public String getPayment_status_label() {
        if ("PAID".equals(payment_status)) return "Đã thanh toán";
        if ("REFUNDED".equals(payment_status)) return "Đã hoàn tiền (giả lập)";
        return "Chưa thanh toán";
    }
    public String getStatus_label() {
        if ("CONFIRMED".equals(status)) return "Đã xác nhận";
        if ("SHIPPING".equals(status)) return "Đang giao";
        if ("COMPLETED".equals(status)) return "Hoàn thành";
        if ("CANCELLED".equals(status)) return "Đã hủy";
        return "Chờ xác nhận";
    }
    public boolean isOnline_paid() {
        return "PAID".equals(payment_status)
                && ("CARD".equals(payment_method) || "BANK_TRANSFER".equals(payment_method) || "MOMO".equals(payment_method));
    }
    public String getCreated_at() { return created_at; }

    public double getDiscount() {
        return discount;
    }

    public void setDiscount(double discount) {
        this.discount = discount;
    }

    public String getCoupon_code() {
        return coupon_code;
    }

    public int getPoints_used() { return points_used; }
    public void setPoints_used(int points_used) { this.points_used = points_used; }
    public int getPoints_earned() { return points_earned; }
    public void setPoints_earned(int points_earned) { this.points_earned = points_earned; }
    public void setCoupon_code(String coupon_code) {
        this.coupon_code = coupon_code;
    }
}
