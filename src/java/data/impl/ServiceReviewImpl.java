package data.impl;

import data.dao.ServiceReviewDao;
import data.driver.MySQLDriver;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.ServiceReview;

/**
 *
 * @author tinhl
 */
public class ServiceReviewImpl implements ServiceReviewDao {

    public boolean insert(int id_user, int id_order, int rating, String comment) {
        String sql = "insert into service_reviews(id_user, id_order, rating, comment) values(?,?,?,?)";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id_user);
            sttm.setInt(2, id_order);
            sttm.setInt(3, rating);
            sttm.setString(4, comment);
            return sttm.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.getLogger(ServiceReviewImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return false;
    }

    public ServiceReview findByOrder(int id_order) {
        String sql = "select * from service_reviews where id_order=?";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id_order);
            ResultSet rs = sttm.executeQuery();
            if (rs.next()) {
                return new ServiceReview(rs.getInt("id"), rs.getInt("id_user"), rs.getInt("id_order"),
                        rs.getInt("rating"), rs.getString("comment"), rs.getString("created_at"));
            }
        } catch (SQLException ex) {
            System.getLogger(ServiceReviewImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return null;
    }

    public List<ServiceReview> findRecent(int limit) {
        List<ServiceReview> lst = new ArrayList<>();
        String sql = "select sr.*, u.name as user_name from service_reviews sr join users u on u.id = sr.id_user order by sr.id desc limit ?";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, limit);
            ResultSet rs = sttm.executeQuery();
            while (rs.next()) {
                ServiceReview sr = new ServiceReview(rs.getInt("id"), rs.getInt("id_user"), rs.getInt("id_order"),
                        rs.getInt("rating"), rs.getString("comment"), rs.getString("created_at"));
                sr.setUser_name(rs.getString("user_name"));
                lst.add(sr);
            }
        } catch (SQLException ex) {
            System.getLogger(ServiceReviewImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return lst;
    }

    public double avgRating() {
        String sql = "select coalesce(avg(rating),0) from service_reviews";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            ResultSet rs = sttm.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException ex) {
            System.getLogger(ServiceReviewImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return 0;
    }

    public int countAll() {
        String sql = "select count(*) from service_reviews";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            ResultSet rs = sttm.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException ex) {
            System.getLogger(ServiceReviewImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return 0;
    }
}
