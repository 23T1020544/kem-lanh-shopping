package data.impl;

import data.dao.ContactDao;
import data.driver.MySQLDriver;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Contact;

/**
 *
 * @author tinhl
 */
public class ContactImpl implements ContactDao {

    private Contact getContact(ResultSet rs) throws SQLException {
        Contact c = new Contact(rs.getInt("id"), rs.getString("name"), rs.getString("email"),
                rs.getString("phone"), rs.getString("message"), rs.getString("created_at"));
        int idUser = rs.getInt("id_user");
        c.setId_user(rs.wasNull() ? null : idUser);
        int idOrder = rs.getInt("id_order");
        c.setId_order(rs.wasNull() ? null : idOrder);
        c.setType(rs.getString("type"));
        c.setStatus(rs.getString("status"));
        c.setReply(rs.getString("reply"));
        c.setReplied_at(rs.getString("replied_at"));
        return c;
    }

    public boolean insert(Integer id_user, Integer id_order, String type, String name, String email, String phone, String message) {
        String sql = "insert into contacts(id_user, id_order, type, name, email, phone, message) values(?,?,?,?,?,?,?)";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            if (id_user == null) sttm.setNull(1, Types.INTEGER); else sttm.setInt(1, id_user);
            if (id_order == null) sttm.setNull(2, Types.INTEGER); else sttm.setInt(2, id_order);
            sttm.setString(3, type);
            sttm.setString(4, name);
            sttm.setString(5, email);
            sttm.setString(6, phone);
            sttm.setString(7, message);
            return sttm.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.getLogger(ContactImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return false;
    }

    public List<Contact> findAll() {
        List<Contact> lst = new ArrayList<>();
        String sql = "select * from contacts order by (status='MOI') desc, id desc";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            ResultSet rs = sttm.executeQuery();
            while (rs.next()) {
                lst.add(getContact(rs));
            }
        } catch (SQLException ex) {
            System.getLogger(ContactImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return lst;
    }

    public List<Contact> findByUser(int id_user) {
        List<Contact> lst = new ArrayList<>();
        String sql = "select * from contacts where id_user=? order by id desc";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id_user);
            ResultSet rs = sttm.executeQuery();
            while (rs.next()) {
                lst.add(getContact(rs));
            }
        } catch (SQLException ex) {
            System.getLogger(ContactImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return lst;
    }

    public int countNew() {
        String sql = "select count(*) from contacts where status='MOI'";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            ResultSet rs = sttm.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException ex) {
            System.getLogger(ContactImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return 0;
    }

    public void updateStatus(int id, String status, String reply) {
        String sql = "update contacts set status=?, reply=?, replied_at=now() where id=?";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setString(1, status);
            sttm.setString(2, reply);
            sttm.setInt(3, id);
            sttm.executeUpdate();
        } catch (SQLException ex) {
            System.getLogger(ContactImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    public void delete(int id) {
        String sql = "delete from contacts where id=?";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id);
            sttm.execute();
        } catch (SQLException ex) {
            System.getLogger(ContactImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
}
