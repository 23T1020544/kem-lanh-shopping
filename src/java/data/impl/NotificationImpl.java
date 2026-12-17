package data.impl;

import data.dao.NotificationDao;
import data.driver.MySQLDriver;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Notification;

/**
 *
 * @author tinhl
 */
public class NotificationImpl implements NotificationDao {

    public void notifyUser(int id_user, String title, String message, String link) {
        String sql = "insert into notifications(id_user, title, message, link) values(?,?,?,?)";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id_user);
            sttm.setString(2, title);
            sttm.setString(3, message);
            sttm.setString(4, link);
            sttm.executeUpdate();
        } catch (SQLException ex) {
            System.getLogger(NotificationImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    public void notifyAdmins(String title, String message, String link) {
        String sql = "insert into notifications(id_user, title, message, link) select id, ?, ?, ? from users where role='admin'";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setString(1, title);
            sttm.setString(2, message);
            sttm.setString(3, link);
            sttm.executeUpdate();
        } catch (SQLException ex) {
            System.getLogger(NotificationImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    private Notification getNotification(ResultSet rs) throws SQLException {
        return new Notification(rs.getInt("id"), rs.getInt("id_user"), rs.getString("title"),
                rs.getString("message"), rs.getString("link"), rs.getBoolean("is_read"),
                rs.getString("created_at"));
    }

    public List<Notification> findByUser(int id_user, int limit) {
        List<Notification> lst = new ArrayList<>();
        String sql = "select * from notifications where id_user=? order by id desc limit ?";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id_user);
            sttm.setInt(2, limit);
            ResultSet rs = sttm.executeQuery();
            while (rs.next()) {
                lst.add(getNotification(rs));
            }
        } catch (SQLException ex) {
            System.getLogger(NotificationImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return lst;
    }

    public int countUnread(int id_user) {
        String sql = "select count(*) from notifications where id_user=? and is_read=0";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id_user);
            ResultSet rs = sttm.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException ex) {
            System.getLogger(NotificationImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return 0;
    }

    public Notification find(int id) {
        String sql = "select * from notifications where id=?";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id);
            ResultSet rs = sttm.executeQuery();
            if (rs.next()) return getNotification(rs);
        } catch (SQLException ex) {
            System.getLogger(NotificationImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return null;
    }

    public void markRead(int id, int id_user) {
        String sql = "update notifications set is_read=1 where id=? and id_user=?";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id);
            sttm.setInt(2, id_user);
            sttm.executeUpdate();
        } catch (SQLException ex) {
            System.getLogger(NotificationImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    public void markAllRead(int id_user) {
        String sql = "update notifications set is_read=1 where id_user=? and is_read=0";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id_user);
            sttm.executeUpdate();
        } catch (SQLException ex) {
            System.getLogger(NotificationImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
}
