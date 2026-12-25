/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package data.dao;

import java.util.List;
import model.CartItem;
import model.Order;
import model.OrderDetail;

/**
 *
 * @author tinhl
 */
public interface OrderDao {
    public int insert(Order order, List<CartItem> cart);
    public List<Order> findByUser(int id_user);
    public List<Order> findAll();
    public Order find(int id);
    public List<OrderDetail> findDetails(int id_order);
    public void updateStatus(int id, String status);
    public void updatePaymentStatus(int id, String payment_status);
    public boolean confirmPaidOrder(int id);
    public double revenueToday();
    public double revenueMonth();
    public int countByStatus(String status);
    public java.util.List<model.DailyRevenue> revenueLast7Days();
    public boolean cancelOrder(int id);
    public java.util.List<model.StatRow> revenueLast6Months();
    public java.util.List<model.StatRow> revenueByCategory();
    public java.util.List<model.StatRow> topCustomers(int limit);
}
