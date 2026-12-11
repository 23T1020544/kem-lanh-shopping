/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package data.driver;
import data.utils.Constants;
import java.sql.*;

/**
 * Mo ket noi MySQL/TiDB moi cho tung thao tac.
 * Cac lop Impl dung try-with-resources de ket noi duoc dong ngay sau khi
 * dung xong, tranh ro ri ket noi khi chay online lau ngay.
 *
 * @author tinhl
 */
public class MySQLDriver {
    public static Connection getConnection(){
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(Constants.DB_URL,Constants.USER,Constants.PASS);
        } catch (ClassNotFoundException | SQLException ex) {
            System.getLogger(MySQLDriver.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            throw new IllegalStateException("Khong ket noi duoc database", ex);
        }
    }
}
