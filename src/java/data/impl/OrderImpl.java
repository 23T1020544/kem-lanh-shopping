/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package data.impl;

import data.dao.OrderDao;
import data.driver.MySQLDriver;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.CartItem;
import model.Order;
import model.OrderDetail;

/**
 *
 * @author tinhl
 */
public class OrderImpl implements OrderDao {
    Connection con = MySQLDriver.getConnection();

    private Order getOrder(ResultSet rs) throws SQLException {
        Order order = new Order(rs.getInt("id"), rs.getInt("id_user"), rs.getString("customer_name"),
                rs.getString("phone"), rs.getString("address"), rs.getDouble("total"),
                rs.getString("status"), rs.getString("payment_method"), rs.getString("payment_status"),
                String.valueOf(rs.getTimestamp("created_at")));
        try {
            order.setDiscount(rs.getDouble("discount"));
            order.setCoupon_code(rs.getString("coupon_code"));
        } catch (SQLException ex) {
            // database cu chua co cot giam gia thi bo qua
        }
        return order;
    }

    public int insert(Order order, List<CartItem> cart){
        int id_order = -1;
        String sql = "insert into orders(id_user, customer_name, phone, address, total, discount, coupon_code, status, payment_method, payment_status) values(?,?,?,?,?,?,?,'PENDING',?,?)";
        String sqlDetail = "insert into order_details(id_order, id_product, product_name, price, quantity) values(?,?,?,?,?)";
        String sqlStock = "update products set quantity = quantity - ? where id=?";
        try {
            con.setAutoCommit(false);
            PreparedStatement sttm = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            sttm.setInt(1, order.getId_user());
            sttm.setString(2, order.getCustomer_name());
            sttm.setString(3, order.getPhone());
            sttm.setString(4, order.getAddress());
            sttm.setDouble(5, order.getTotal());
            sttm.setDouble(6, order.getDiscount());
            sttm.setString(7, order.getCoupon_code());
            sttm.setString(8, order.getPayment_method());
            sttm.setString(9, order.getPayment_status());
            sttm.executeUpdate();
            ResultSet rs = sttm.getGeneratedKeys();
            if(rs.next()){
                id_order = rs.getInt(1);
            }
            PreparedStatement stDetail = con.prepareStatement(sqlDetail);
            PreparedStatement stStock = con.prepareStatement(sqlStock);
            for(CartItem item : cart){
                stDetail.setInt(1, id_order);
                stDetail.setInt(2, item.getProduct().getId());
                stDetail.setString(3, item.getProduct().getName());
                stDetail.setDouble(4, item.getProduct().getPrice());
                stDetail.setInt(5, item.getQuantity());
                stDetail.executeUpdate();
                stStock.setInt(1, item.getQuantity());
                stStock.setInt(2, item.getProduct().getId());
                stStock.executeUpdate();
            }
            con.commit();
            con.setAutoCommit(true);
        } catch (SQLException ex) {
            try { con.rollback(); } catch (SQLException e) { }
            System.getLogger(OrderImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return id_order;
    }
    public List<Order> findByUser(int id_user){
        List<Order> lstOrder = new ArrayList<>();
        String sql = "select * from orders where id_user=? order by id desc";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id_user);
            ResultSet rs = sttm.executeQuery();
            while(rs.next()){
                lstOrder.add(getOrder(rs));
            }
        } catch (SQLException ex) {
            System.getLogger(OrderImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return lstOrder;
    }
    public List<Order> findAll(){
        List<Order> lstOrder = new ArrayList<>();
        String sql = "select * from orders order by id desc";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            ResultSet rs = sttm.executeQuery();
            while(rs.next()){
                lstOrder.add(getOrder(rs));
            }
        } catch (SQLException ex) {
            System.getLogger(OrderImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return lstOrder;
    }
    public Order find(int id){
        String sql = "select * from orders where id=?";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id);
            ResultSet rs = sttm.executeQuery();
            if(rs.next()){
                return getOrder(rs);
            }
        } catch (SQLException ex) {
            System.getLogger(OrderImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return null;
    }
    public List<OrderDetail> findDetails(int id_order){
        List<OrderDetail> lstDetail = new ArrayList<>();
        String sql = "select * from order_details where id_order=?";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id_order);
            ResultSet rs = sttm.executeQuery();
            while(rs.next()){
                lstDetail.add(new OrderDetail(rs.getInt("id"), rs.getInt("id_order"), rs.getInt("id_product"),
                        rs.getString("product_name"), rs.getDouble("price"), rs.getInt("quantity")));
            }
        } catch (SQLException ex) {
            System.getLogger(OrderImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return lstDetail;
    }
    public void updateStatus(int id, String status){
        String sql = "update orders set status=? where id=?";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setString(1, status);
            sttm.setInt(2, id);
            sttm.execute();
        } catch (SQLException ex) {
            System.getLogger(OrderImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
    public void updatePaymentStatus(int id, String payment_status){
        String sql = "update orders set payment_status=? where id=?";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setString(1, payment_status);
            sttm.setInt(2, id);
            sttm.execute();
        } catch (SQLException ex) {
            System.getLogger(OrderImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    public double revenueToday(){
        String sql = "select coalesce(sum(total),0) from orders where date(created_at)=curdate() and status<>'CANCELLED'";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            ResultSet rs = sttm.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException ex) {
            System.getLogger(OrderImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return 0;
    }

    public double revenueMonth(){
        String sql = "select coalesce(sum(total),0) from orders where month(created_at)=month(curdate()) and year(created_at)=year(curdate()) and status<>'CANCELLED'";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            ResultSet rs = sttm.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException ex) {
            System.getLogger(OrderImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return 0;
    }

    public int countByStatus(String status){
        String sql = "select count(*) from orders where status=?";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setString(1, status);
            ResultSet rs = sttm.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException ex) {
            System.getLogger(OrderImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return 0;
    }

    public java.util.List<model.DailyRevenue> revenueLast7Days(){
        java.util.List<model.DailyRevenue> lst = new java.util.ArrayList<>();
        String sql = "select date(created_at) as d, coalesce(sum(total),0) as r from orders where created_at >= curdate() - interval 6 day and status<>'CANCELLED' group by date(created_at) order by d";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            ResultSet rs = sttm.executeQuery();
            while (rs.next()) {
                lst.add(new model.DailyRevenue(String.valueOf(rs.getDate("d")), rs.getDouble("r")));
            }
        } catch (SQLException ex) {
            System.getLogger(OrderImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return lst;
    }

    public boolean cancelOrder(int id){
        try {
            Order order = find(id);
            if (order == null || !"PENDING".equals(order.getStatus())) {
                return false;
            }
            List<OrderDetail> details = findDetails(id);
            con.setAutoCommit(false);
            PreparedStatement stStock = con.prepareStatement("update products set quantity = quantity + ? where id=?");
            for (OrderDetail d : details) {
                stStock.setInt(1, d.getQuantity());
                stStock.setInt(2, d.getId_product());
                stStock.executeUpdate();
            }
            PreparedStatement sttm = con.prepareStatement("update orders set status='CANCELLED' where id=?");
            sttm.setInt(1, id);
            sttm.executeUpdate();
            con.commit();
            con.setAutoCommit(true);
            return true;
        } catch (SQLException ex) {
            try { con.rollback(); con.setAutoCommit(true); } catch (SQLException e) { }
            System.getLogger(OrderImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            return false;
        }
    }
}
