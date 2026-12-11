package data.impl;

import data.dao.WishlistDao;
import data.driver.MySQLDriver;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Product;

/**
 *
 * @author tinhl
 */
public class WishlistImpl implements WishlistDao {

    public void add(int id_user, int id_product){
        String sql = "insert ignore into wishlists(id_user, id_product) values(?,?)";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id_user);
            sttm.setInt(2, id_product);
            sttm.executeUpdate();
        } catch (SQLException ex) {
            System.getLogger(WishlistImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    public void remove(int id_user, int id_product){
        String sql = "delete from wishlists where id_user=? and id_product=?";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id_user);
            sttm.setInt(2, id_product);
            sttm.executeUpdate();
        } catch (SQLException ex) {
            System.getLogger(WishlistImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    public boolean contains(int id_user, int id_product){
        String sql = "select count(*) from wishlists where id_user=? and id_product=?";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id_user);
            sttm.setInt(2, id_product);
            ResultSet rs = sttm.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException ex) {
            System.getLogger(WishlistImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return false;
    }

    public List<Product> findByUser(int id_user){
        List<Product> lst = new ArrayList<>();
        String sql = "select p.*, coalesce(avg(r.rating),0) as avg_rating, count(r.id) as rating_count, coalesce((select sum(od.quantity) from order_details od join orders o on o.id = od.id_order where od.id_product = p.id and o.status <> 'CANCELLED'),0) as sold, exists (select 1 from (select od2.id_product as pid from order_details od2 join orders o2 on o2.id = od2.id_order where o2.status <> 'CANCELLED' group by od2.id_product order by sum(od2.quantity) desc limit 8) bs where bs.pid = p.id) as best_seller from wishlists wl join products p on p.id = wl.id_product left join reviews r on r.id_product = p.id where wl.id_user=? group by p.id order by wl.created_at desc";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id_user);
            ResultSet rs = sttm.executeQuery();
            while (rs.next()) {
                Product product = new Product(rs.getInt("id"), rs.getInt("id_category"), rs.getString("image"),
                        rs.getString("name"), rs.getDouble("price"), rs.getInt("quantity"),
                        rs.getBoolean("status"), rs.getString("description"));
                product.setRating(rs.getDouble("avg_rating"));
                product.setRatingCount(rs.getInt("rating_count"));
                product.setSold(rs.getInt("sold"));
                product.setBestSeller(rs.getBoolean("best_seller"));
                lst.add(product);
            }
        } catch (SQLException ex) {
            System.getLogger(WishlistImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return lst;
    }
}
