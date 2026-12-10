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
    Connection con = MySQLDriver.getConnection();

    public boolean insert(String name, String email, String phone, String message) {
        String sql = "insert into contacts(name, email, phone, message) values(?,?,?,?)";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setString(1, name);
            sttm.setString(2, email);
            sttm.setString(3, phone);
            sttm.setString(4, message);
            return sttm.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.getLogger(ContactImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return false;
    }

    public List<Contact> findAll() {
        List<Contact> lst = new ArrayList<>();
        String sql = "select * from contacts order by id desc";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            ResultSet rs = sttm.executeQuery();
            while (rs.next()) {
                lst.add(new Contact(rs.getInt("id"), rs.getString("name"), rs.getString("email"),
                        rs.getString("phone"), rs.getString("message"), rs.getString("created_at")));
            }
        } catch (SQLException ex) {
            System.getLogger(ContactImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return lst;
    }

    public void delete(int id) {
        String sql = "delete from contacts where id=?";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id);
            sttm.execute();
        } catch (SQLException ex) {
            System.getLogger(ContactImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
}
