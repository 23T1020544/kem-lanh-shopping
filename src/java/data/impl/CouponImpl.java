package data.impl;

import data.dao.CouponDao;
import data.driver.MySQLDriver;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Coupon;

/**
 *
 * @author tinhl
 */
public class CouponImpl implements CouponDao {
    Connection con = MySQLDriver.getConnection();

    private Coupon getCoupon(ResultSet rs) throws SQLException {
        return new Coupon(rs.getInt("id"), rs.getString("code"), rs.getInt("percent"),
                rs.getDouble("min_subtotal"), rs.getDouble("max_discount"),
                rs.getDate("expiry_date") == null ? null : String.valueOf(rs.getDate("expiry_date")),
                rs.getBoolean("status"));
    }

    public List<Coupon> findAll(){
        List<Coupon> lst = new ArrayList<>();
        String sql = "select * from coupons order by id desc";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            ResultSet rs = sttm.executeQuery();
            while (rs.next()) {
                lst.add(getCoupon(rs));
            }
        } catch (SQLException ex) {
            System.getLogger(CouponImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return lst;
    }

    public Coupon findByCode(String code){
        String sql = "select * from coupons where code=?";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setString(1, code);
            ResultSet rs = sttm.executeQuery();
            if (rs.next()) {
                return getCoupon(rs);
            }
        } catch (SQLException ex) {
            System.getLogger(CouponImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return null;
    }

    public void insert(String code, int percent, double min_subtotal, double max_discount, String expiry_date){
        String sql = "insert into coupons(code, percent, min_subtotal, max_discount, expiry_date, status) values(?,?,?,?,?,1)";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setString(1, code);
            sttm.setInt(2, percent);
            sttm.setDouble(3, min_subtotal);
            sttm.setDouble(4, max_discount);
            if (expiry_date == null || expiry_date.isEmpty()) sttm.setNull(5, Types.DATE);
            else sttm.setDate(5, Date.valueOf(expiry_date));
            sttm.executeUpdate();
        } catch (SQLException ex) {
            System.getLogger(CouponImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    public void delete(int id){
        String sql = "delete from coupons where id=?";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id);
            sttm.executeUpdate();
        } catch (SQLException ex) {
            System.getLogger(CouponImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    public void setStatus(int id, boolean status){
        String sql = "update coupons set status=? where id=?";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setBoolean(1, status);
            sttm.setInt(2, id);
            sttm.executeUpdate();
        } catch (SQLException ex) {
            System.getLogger(CouponImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
}
