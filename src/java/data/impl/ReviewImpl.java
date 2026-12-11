package data.impl;

import data.dao.ReviewDao;
import data.driver.MySQLDriver;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Review;

/**
 *
 * @author tinhl
 */
public class ReviewImpl implements ReviewDao {

    public List<Review> findByProduct(int id_product){
        List<Review> lst = new ArrayList<>();
        String sql = "select rv.*, u.name as user_name from reviews rv join users u on u.id = rv.id_user where rv.id_product=? order by rv.id desc";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id_product);
            ResultSet rs = sttm.executeQuery();
            while (rs.next()) {
                lst.add(new Review(rs.getInt("id"), rs.getInt("id_user"), rs.getInt("id_product"),
                        rs.getInt("rating"), rs.getString("comment"),
                        String.valueOf(rs.getTimestamp("created_at")), rs.getString("user_name")));
            }
        } catch (SQLException ex) {
            System.getLogger(ReviewImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return lst;
    }

    public void insert(int id_user, int id_product, int rating, String comment){
        String sql = "insert into reviews(id_user, id_product, rating, comment) values(?,?,?,?)";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id_user);
            sttm.setInt(2, id_product);
            sttm.setInt(3, rating);
            sttm.setString(4, comment);
            sttm.executeUpdate();
        } catch (SQLException ex) {
            System.getLogger(ReviewImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    public Review findByUserAndProduct(int id_user, int id_product){
        String sql = "select rv.*, u.name as user_name from reviews rv join users u on u.id = rv.id_user where rv.id_user=? and rv.id_product=?";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id_user);
            sttm.setInt(2, id_product);
            ResultSet rs = sttm.executeQuery();
            if (rs.next()) {
                return new Review(rs.getInt("id"), rs.getInt("id_user"), rs.getInt("id_product"),
                        rs.getInt("rating"), rs.getString("comment"),
                        String.valueOf(rs.getTimestamp("created_at")), rs.getString("user_name"));
            }
        } catch (SQLException ex) {
            System.getLogger(ReviewImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return null;
    }

    public boolean hasPurchased(int id_user, int id_product){
        String sql = "select count(*) from order_details od join orders o on o.id = od.id_order where o.id_user=? and od.id_product=? and o.status='COMPLETED'";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id_user);
            sttm.setInt(2, id_product);
            ResultSet rs = sttm.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException ex) {
            System.getLogger(ReviewImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return false;
    }
}
