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

    private Order getOrder(ResultSet rs) throws SQLException {
        Order order = new Order(rs.getInt("id"), rs.getInt("id_user"), rs.getString("customer_name"),
                rs.getString("phone"), rs.getString("address"), rs.getDouble("total"),
                rs.getString("status"), rs.getString("payment_method"), rs.getString("payment_status"),
                String.valueOf(rs.getTimestamp("created_at")));
        try {
            order.setDiscount(rs.getDouble("discount"));
            order.setCoupon_code(rs.getString("coupon_code"));
            order.setPoints_used(rs.getInt("points_used"));
            order.setPoints_earned(rs.getInt("points_earned"));
        } catch (SQLException ex) {
            // database cu chua co cot giam gia thi bo qua
        }
        return order;
    }

    public int insert(Order order, List<CartItem> cart){
        int id_order = -1;
        String sql = "insert into orders(id_user, customer_name, phone, address, total, discount, coupon_code, points_used, status, payment_method, payment_status) values(?,?,?,?,?,?,?,?,?,?,?)";
        String sqlDetail = "insert into order_details(id_order, id_product, product_name, price, quantity) values(?,?,?,?,?)";
        // Chi tru kho khi con du hang, tranh ton kho am khi nhieu khach dat cung luc
        String sqlStock = "update products set quantity = quantity - ? where id=? and quantity >= ?";
        try (Connection con = MySQLDriver.getConnection()) {
            con.setAutoCommit(false);
            try {
                PreparedStatement sttm = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                sttm.setInt(1, order.getId_user());
                sttm.setString(2, order.getCustomer_name());
                sttm.setString(3, order.getPhone());
                sttm.setString(4, order.getAddress());
                sttm.setDouble(5, order.getTotal());
                sttm.setDouble(6, order.getDiscount());
                sttm.setString(7, order.getCoupon_code());
                sttm.setInt(8, order.getPoints_used());
                sttm.setString(9, order.getStatus());
                sttm.setString(10, order.getPayment_method());
                sttm.setString(11, order.getPayment_status());
                sttm.executeUpdate();
                ResultSet rs = sttm.getGeneratedKeys();
                if(rs.next()){
                    id_order = rs.getInt(1);
                }
                PreparedStatement stDetail = con.prepareStatement(sqlDetail);
                PreparedStatement stStock = con.prepareStatement(sqlStock);
                for(CartItem item : cart){
                    stStock.setInt(1, item.getQuantity());
                    stStock.setInt(2, item.getProduct().getId());
                    stStock.setInt(3, item.getQuantity());
                    if (stStock.executeUpdate() == 0) {
                        throw new SQLException("STOCK:San pham " + item.getProduct().getName() + " khong du ton kho");
                    }
                    stDetail.setInt(1, id_order);
                    stDetail.setInt(2, item.getProduct().getId());
                    stDetail.setString(3, item.getProduct().getName());
                    stDetail.setDouble(4, item.getProduct().getPrice());
                    stDetail.setInt(5, item.getQuantity());
                    stDetail.executeUpdate();
                }
                if (order.getCoupon_code() != null && order.getDiscount() > 0) {
                    PreparedStatement stCoupon = con.prepareStatement(
                        "update coupons set used_count = used_count + 1 where code=? and (usage_limit <= 0 or used_count < usage_limit)");
                    stCoupon.setString(1, order.getCoupon_code());
                    if (stCoupon.executeUpdate() == 0) {
                        throw new SQLException("COUPON:Ma giam gia " + order.getCoupon_code() + " da het luot su dung");
                    }
                }
                if (order.getPoints_used() > 0) {
                    PreparedStatement stPoint = con.prepareStatement(
                        "update users set points = points - ? where id=? and points >= ?");
                    stPoint.setInt(1, order.getPoints_used());
                    stPoint.setInt(2, order.getId_user());
                    stPoint.setInt(3, order.getPoints_used());
                    if (stPoint.executeUpdate() == 0) {
                        throw new SQLException("POINTS:Khach khong du diem tich luy");
                    }
                    PreparedStatement stTx = con.prepareStatement(
                        "insert into point_transactions(id_user, id_order, points, type, note) values(?,?,?,?,?)");
                    stTx.setInt(1, order.getId_user());
                    stTx.setInt(2, id_order);
                    stTx.setInt(3, -order.getPoints_used());
                    stTx.setString(4, "USE");
                    stTx.setString(5, "Dùng điểm trừ tiền đơn hàng #" + id_order);
                    stTx.executeUpdate();
                }
                con.commit();
            } catch (SQLException ex) {
                try { con.rollback(); } catch (SQLException e) { }
                // Phan biet nguyen nhan de bao dung loi cho khach:
                // -1 het hang, -2 het luot ma giam gia, -3 khong du diem, -4 loi database
                String m = ex.getMessage() == null ? "" : ex.getMessage();
                id_order = m.startsWith("STOCK:") ? -1
                        : m.startsWith("COUPON:") ? -2
                        : m.startsWith("POINTS:") ? -3 : -4;
                System.getLogger(OrderImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            System.getLogger(OrderImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return id_order;
    }
    public List<Order> findByUser(int id_user){
        List<Order> lstOrder = new ArrayList<>();
        String sql = "select * from orders where id_user=? order by id desc";
        try (Connection con = MySQLDriver.getConnection()) {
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
        try (Connection con = MySQLDriver.getConnection()) {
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
        try (Connection con = MySQLDriver.getConnection()) {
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
        try (Connection con = MySQLDriver.getConnection()) {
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
        try (Connection con = MySQLDriver.getConnection()) {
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
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setString(1, payment_status);
            sttm.setInt(2, id);
            sttm.execute();
        } catch (SQLException ex) {
            System.getLogger(OrderImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    /** Thanh toan online thanh cong: tu ghi DA THANH TOAN + DA XAC NHAN, khong cho admin bam tay. */
    public boolean confirmPaidOrder(int id){
        String sql = "update orders set payment_status='PAID', "
                + "status = case when status='PENDING' then 'CONFIRMED' else status end "
                + "where id=? and status <> 'CANCELLED' and payment_status <> 'PAID'";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id);
            return sttm.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.getLogger(OrderImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            return false;
        }
    }

    public double revenueToday(){
        String sql = "select coalesce(sum(total),0) from orders where date(created_at)=curdate() and status<>'CANCELLED'";
        try (Connection con = MySQLDriver.getConnection()) {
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
        try (Connection con = MySQLDriver.getConnection()) {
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
        try (Connection con = MySQLDriver.getConnection()) {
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
        try (Connection con = MySQLDriver.getConnection()) {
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
        Order order = find(id);
        if (order == null || !"PENDING".equals(order.getStatus())) {
            return false;
        }
        List<OrderDetail> details = findDetails(id);
        try (Connection con = MySQLDriver.getConnection()) {
            con.setAutoCommit(false);
            try {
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
                // Hoan diem da dung (neu co) sau khi huy don thanh cong
                new PointImpl().refundForOrder(id);
                return true;
            } catch (SQLException ex) {
                try { con.rollback(); } catch (SQLException e) { }
                System.getLogger(OrderImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                return false;
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            System.getLogger(OrderImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            return false;
        }
    }

    public java.util.List<model.StatRow> revenueLast6Months(){
        java.util.List<model.StatRow> lst = new ArrayList<>();
        String sql = "select date_format(created_at, '%m/%Y') as label, coalesce(sum(total),0) as revenue, count(*) as cnt "
                + "from orders where status <> 'CANCELLED' and created_at >= date_sub(curdate(), interval 6 month) "
                + "group by year(created_at), month(created_at), label order by year(created_at), month(created_at)";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            ResultSet rs = sttm.executeQuery();
            while (rs.next()) {
                lst.add(new model.StatRow(rs.getString("label"), rs.getDouble("revenue"), rs.getLong("cnt")));
            }
        } catch (SQLException ex) {
            System.getLogger(OrderImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return lst;
    }

    public java.util.List<model.StatRow> revenueByCategory(){
        java.util.List<model.StatRow> lst = new ArrayList<>();
        String sql = "select c.name as label, coalesce(sum(d.price * d.quantity),0) as revenue, coalesce(sum(d.quantity),0) as cnt "
                + "from order_details d join orders o on o.id = d.id_order "
                + "join products p on p.id = d.id_product join categories c on c.id = p.id_category "
                + "where o.status <> 'CANCELLED' group by c.id, c.name order by revenue desc";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            ResultSet rs = sttm.executeQuery();
            while (rs.next()) {
                lst.add(new model.StatRow(rs.getString("label"), rs.getDouble("revenue"), rs.getLong("cnt")));
            }
        } catch (SQLException ex) {
            System.getLogger(OrderImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return lst;
    }

    public java.util.List<model.StatRow> topCustomers(int limit){
        java.util.List<model.StatRow> lst = new ArrayList<>();
        String sql = "select u.name as label, coalesce(sum(o.total),0) as revenue, count(*) as cnt "
                + "from orders o join users u on u.id = o.id_user "
                + "where o.status <> 'CANCELLED' group by u.id, u.name order by revenue desc limit ?";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, limit);
            ResultSet rs = sttm.executeQuery();
            while (rs.next()) {
                lst.add(new model.StatRow(rs.getString("label"), rs.getDouble("revenue"), rs.getLong("cnt")));
            }
        } catch (SQLException ex) {
            System.getLogger(OrderImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return lst;
    }
}
