/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package data.impl;

import data.dao.CategoryDao;
import data.driver.MySQLDriver;
import java.util.List;
import java.sql.*;
import java.util.ArrayList;
import model.Category;

/**
 *
 * @author tinhl
 */
public class CategoryImpl implements CategoryDao {

    public List<Category> findAll(){
        List<Category> lstCategory = new ArrayList<>();
        String str = "select * from categories";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(str);
            ResultSet rs = sttm.executeQuery();
            while(rs.next()){
                int id = rs.getInt("id");
                String name =  rs.getString("name");
                lstCategory.add(new Category(id, name));
            }
        } catch (SQLException ex) {
            System.getLogger(CategoryImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return lstCategory;
    }
    public void insert(String name){
        String sql = "insert into categories(name) values(?)";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setString(1, name);
            sttm.execute();
        } catch (SQLException ex) {
            System.getLogger(CategoryImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
    public void delete(int id){
        String sql = "delete from categories where id=?";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id);
            sttm.execute();
        } catch (SQLException ex) {
            System.getLogger(CategoryImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
    public void update(int id, String newName){
        String sql = "update categories set name=? where id=?";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setString(1, newName);
            sttm.setInt(2, id);
            sttm.execute();
        } catch (SQLException ex) {
            System.getLogger(CategoryImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
    public Category find(int id){
        String sql = "select * from categories where id=?";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id);
            ResultSet rs = sttm.executeQuery();
            if(rs.next()){
                return new Category(rs.getInt("id"), rs.getString("name"));
            }
        } catch (SQLException ex) {
            System.getLogger(CategoryImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return null;
    }
}
