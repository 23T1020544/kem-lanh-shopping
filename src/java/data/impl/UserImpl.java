/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package data.impl;

import data.dao.UserDao;
import data.driver.MySQLDriver;
import model.User;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author tinhl
 */
public class UserImpl implements UserDao {

    private User getUser(ResultSet rs) throws SQLException {
        User user = new User(rs.getInt("id"), rs.getString("name"), rs.getString("email"),
                rs.getString("phone"), rs.getString("password"), rs.getString("role"));
        try {
            user.setAddress(rs.getString("address"));
        } catch (SQLException ex) {
            // DB chua co cot address thi bo qua
        }
        try {
            user.setPoints(rs.getInt("points"));
        } catch (SQLException ex) {
            user.setPoints(0);
        }
        try {
            user.setStatus(rs.getBoolean("status"));
        } catch (SQLException ex) {
            // DB chua co cot status thi mac dinh dang hoat dong
            user.setStatus(true);
        }
        return user;
    }

    public User findUser(String emailphone, String password){
        String sql;
        if(emailphone.contains("@"))
            sql = "select * from users where email=?";
        else
            sql = "select * from users where phone=?";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setString(1, emailphone);
            ResultSet rs = sttm.executeQuery();
            if(rs.next()){
                String stored = rs.getString("password");
                boolean ok = false;
                try {
                    ok = org.mindrot.jbcrypt.BCrypt.checkpw(password, stored);
                } catch (IllegalArgumentException ex) {
                    // mat khau cu dang tho (chua ma hoa) thi so sanh truc tiep
                    ok = password.equals(stored);
                }
                if (ok) {
                    return getUser(rs);
                }
            }
        } catch (SQLException ex) {
            System.getLogger(UserImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return null;
    }
    public User findByEmailOrPhone(String email, String phone){
        String sql = "select * from users where email=? or phone=?";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setString(1, email);
            sttm.setString(2, phone);
            ResultSet rs = sttm.executeQuery();
            if(rs.next()){
                return getUser(rs);
            }
        } catch (SQLException ex) {
            System.getLogger(UserImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return null;
    }
    public boolean insert(String name, String email, String phone, String password){
        String sql = "insert into users(name, email, phone, password, role) values(?,?,?,?,'user')";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setString(1, name);
            sttm.setString(2, email);
            sttm.setString(3, phone);
            sttm.setString(4, org.mindrot.jbcrypt.BCrypt.hashpw(password, org.mindrot.jbcrypt.BCrypt.gensalt(10)));
            return sttm.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.getLogger(UserImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return false;
    }
    public List<User> findAll(){
        List<User> lstUser = new ArrayList<>();
        String sql = "select * from users";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            ResultSet rs = sttm.executeQuery();
            while(rs.next()){
                lstUser.add(getUser(rs));
            }
        } catch (SQLException ex) {
            System.getLogger(UserImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return lstUser;
    }
    public User find(int id){
        String sql = "select * from users where id=?";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id);
            ResultSet rs = sttm.executeQuery();
            if(rs.next()){
                return getUser(rs);
            }
        } catch (SQLException ex) {
            System.getLogger(UserImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return null;
    }
    public User findByEmailAndPhone(String email, String phone){
        String sql = "select * from users where email=? and phone=?";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setString(1, email);
            sttm.setString(2, phone);
            ResultSet rs = sttm.executeQuery();
            if(rs.next()){
                return getUser(rs);
            }
        } catch (SQLException ex) {
            System.getLogger(UserImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return null;
    }
    public boolean updateProfile(int id, String name, String phone, String address){
        String sql = "update users set name=?, phone=?, address=? where id=?";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setString(1, name);
            sttm.setString(2, phone);
            sttm.setString(3, address);
            sttm.setInt(4, id);
            return sttm.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.getLogger(UserImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return false;
    }
    public boolean updatePassword(int id, String password){
        String sql = "update users set password=? where id=?";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setString(1, org.mindrot.jbcrypt.BCrypt.hashpw(password, org.mindrot.jbcrypt.BCrypt.gensalt(10)));
            sttm.setInt(2, id);
            return sttm.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.getLogger(UserImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return false;
    }
    public boolean setStatus(int id, boolean status){
        String sql = "update users set status=? where id=?";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setBoolean(1, status);
            sttm.setInt(2, id);
            return sttm.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.getLogger(UserImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return false;
    }
}
