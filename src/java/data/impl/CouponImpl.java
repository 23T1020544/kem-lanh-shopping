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

    private Coupon getCoupon(ResultSet rs) throws SQLException {
        Coupon c = new Coupon(rs.getInt("id"), rs.getString("code"), rs.getInt("percent"),
                rs.getDouble("min_subtotal"), rs.getDouble("max_discount"),
                rs.getDate("expiry_date") == null ? null : String.valueOf(rs.getDate("expiry_date")),
                rs.getBoolean("status"));
        c.setUsage_limit(rs.getInt("usage_limit"));
        c.setUsed_count(rs.getInt("used_count"));
        return c;
    }

    public List<Coupon> findAll(){
        List<Coupon> lst = new ArrayList<>();
        String sql = "select * from coupons order by id desc";
        try (Connection con = MySQLDriver.getConnection()) {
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
        try (Connection con = MySQLDriver.getConnection()) {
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

    public boolean insert(String code, int percent, double min_subtotal, double max_discount, String expiry_date, int usage_limit){
        String sql = "insert into coupons(code, percent, min_subtotal, max_discount, expiry_date, status, usage_limit) values(?,?,?,?,?,1,?)";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setString(1, code);
            sttm.setInt(2, percent);
            sttm.setDouble(3, min_subtotal);
            sttm.setDouble(4, max_discount);
            if (expiry_date == null || expiry_date.isEmpty()) sttm.setNull(5, Types.DATE);
            else sttm.setDate(5, Date.valueOf(expiry_date));
            sttm.setInt(6, usage_limit);
            sttm.executeUpdate();
            return true;
        } catch (SQLException ex) {
            System.getLogger(CouponImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            return false;
        }
    }

    public void delete(int id){
        String sql = "delete from coupons where id=?";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id);
            sttm.executeUpdate();
        } catch (SQLException ex) {
            System.getLogger(CouponImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    public void setStatus(int id, boolean status){
        String sql = "update coupons set status=? where id=?";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setBoolean(1, status);
            sttm.setInt(2, id);
            sttm.executeUpdate();
        } catch (SQLException ex) {
            System.getLogger(CouponImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
}
