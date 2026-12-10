/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package data.dao;

import java.util.List;
import model.User;

/**
 *
 * @author tinhl
 */
public interface UserDao {
    public User findUser(String emailphone, String password);
    public User findByEmailOrPhone(String email, String phone);
    public User findByEmailAndPhone(String email, String phone);
    public boolean insert(String name, String email, String phone, String password);
    public List<User> findAll();
    public User find(int id);
    public boolean updateProfile(int id, String name, String phone, String address);
    public boolean updatePassword(int id, String password);
    public boolean setStatus(int id, boolean status);
}
