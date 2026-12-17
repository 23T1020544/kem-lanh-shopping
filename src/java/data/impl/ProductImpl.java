/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package data.impl;

import data.dao.ProductDao;
import data.driver.MySQLDriver;
import java.util.List;
import java.sql.*;
import java.util.ArrayList;
import model.Product;

/**
 *
 * @author tinhl
 */
public class ProductImpl implements ProductDao {

    private Product getProduct(ResultSet rs) throws SQLException {
        Product product = new Product(rs.getInt("id"), rs.getInt("id_category"), rs.getString("image"),
                rs.getString("name"), rs.getDouble("price"), rs.getInt("quantity"),
                rs.getBoolean("status"), rs.getString("description"));
        try {
            product.setRating(rs.getDouble("avg_rating"));
            product.setRatingCount(rs.getInt("rating_count"));
        } catch (SQLException ex) {
            // truy van khong co cot danh gia thi bo qua
        }
        try {
            product.setIngredients(rs.getString("ingredients"));
        } catch (SQLException ex) {
            // truy van khong co cot nguyen lieu thi bo qua
        }
        try {
            product.setSold(rs.getInt("sold"));
            product.setBestSeller(rs.getBoolean("best_seller"));
        } catch (SQLException ex) {
            // truy van khong co cot da ban / ban chay thi bo qua
        }
        return product;
    }

    private static final String RATING_JOIN = " left join reviews r on r.id_product = p.id ";
    // So luong da ban (bo qua don da huy) — hien o moi the san pham
    private static final String SOLD_COL = "coalesce((select sum(od.quantity) from order_details od join orders o on o.id = od.id_order where od.id_product = p.id and o.status <> 'CANCELLED'),0) as sold";
    // San pham nam trong top 8 ban chay nhat thi gan nhan "Ban chay" o moi noi hien thi
    private static final String BEST_SELLER_COL = "exists (select 1 from (select od2.id_product as pid from order_details od2 join orders o2 on o2.id = od2.id_order where o2.status <> 'CANCELLED' group by od2.id_product order by sum(od2.quantity) desc limit 8) bs where bs.pid = p.id) as best_seller";
    private static final String PRODUCT_COLS = "p.*, coalesce(avg(r.rating),0) as avg_rating, count(r.id) as rating_count, " + SOLD_COL + ", " + BEST_SELLER_COL;

    public List<Product> findAll(){
        List<Product> lstProduct = new ArrayList<>();
        String sql="select " + PRODUCT_COLS + " from products p" + RATING_JOIN + " group by p.id";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            ResultSet rs = sttm.executeQuery();
            while(rs.next()){
                lstProduct.add(getProduct(rs));
            }
        } catch (SQLException ex) {
            System.getLogger(ProductImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return lstProduct;
    }
    public List<Product> findByCategory(int id_category){
        List<Product> lstProduct = new ArrayList<>();
        String sql="select " + PRODUCT_COLS + " from products p" + RATING_JOIN + " where p.id_category=? group by p.id";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id_category);
            ResultSet rs = sttm.executeQuery();
            while(rs.next()){
                lstProduct.add(getProduct(rs));
            }
        } catch (SQLException ex) {
            System.getLogger(ProductImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return lstProduct;
    }
    public List<Product> search(String keyword){
        List<Product> lstProduct = new ArrayList<>();
        String sql="select " + PRODUCT_COLS + " from products p" + RATING_JOIN + " where p.name like ? group by p.id";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setString(1, "%" + keyword + "%");
            ResultSet rs = sttm.executeQuery();
            while(rs.next()){
                lstProduct.add(getProduct(rs));
            }
        } catch (SQLException ex) {
            System.getLogger(ProductImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return lstProduct;
    }
    public Product find(int id){
        String sql="select " + PRODUCT_COLS + " from products p" + RATING_JOIN + " where p.id=? group by p.id";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id);
            ResultSet rs = sttm.executeQuery();
            if(rs.next()){
                return getProduct(rs);
            }
        } catch (SQLException ex) {
            System.getLogger(ProductImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return null;
    }
    public void insert(int id_category, String image, String name, double price, int quantity, boolean status, String description, String ingredients){
        String sql="insert into products(id_category, image, name, price, quantity, status, description, ingredients) values(?,?,?,?,?,?,?,?)";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id_category);
            sttm.setString(2, image);
            sttm.setString(3, name);
            sttm.setDouble(4, price);
            sttm.setInt(5, quantity);
            sttm.setBoolean(6, status);
            sttm.setString(7, description);
            sttm.setString(8, ingredients);
            sttm.execute();
        } catch (SQLException ex) {
            System.getLogger(ProductImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
    public void update(int id, int id_category, String image, String name, double price, int quantity, boolean status, String description, String ingredients){
        String sql="update products set id_category=?, image=?, name=?, price=?, quantity=?, status=?, description=?, ingredients=? where id=?";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id_category);
            sttm.setString(2, image);
            sttm.setString(3, name);
            sttm.setDouble(4, price);
            sttm.setInt(5, quantity);
            sttm.setBoolean(6, status);
            sttm.setString(7, description);
            sttm.setString(8, ingredients);
            sttm.setInt(9, id);
            sttm.execute();
        } catch (SQLException ex) {
            System.getLogger(ProductImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
    public void delete(int id){
        String sql="delete from products where id=?";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id);
            sttm.execute();
        } catch (SQLException ex) {
            System.getLogger(ProductImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    public List<Product> findBestSellers(int limit){
        List<Product> lstProduct = new ArrayList<>();
        String sql="select p.*, coalesce(sum(od.quantity),0) as sold, coalesce(avg(r.rating),0) as avg_rating, count(distinct r.id) as rating_count from products p join order_details od on od.id_product = p.id join orders o on o.id = od.id_order left join reviews r on r.id_product = p.id where o.status <> 'CANCELLED' group by p.id order by sold desc limit ?";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, limit);
            ResultSet rs = sttm.executeQuery();
            while(rs.next()){
                Product product = getProduct(rs);
                product.setSold(rs.getInt("sold"));
                product.setBestSeller(true);
                lstProduct.add(product);
            }
        } catch (SQLException ex) {
            System.getLogger(ProductImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return lstProduct;
    }

    public List<Product> findLowStock(int threshold){
        List<Product> lstProduct = new ArrayList<>();
        String sql="select * from products where quantity<=? and status=1 order by quantity asc limit 10";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, threshold);
            ResultSet rs = sttm.executeQuery();
            while(rs.next()){
                lstProduct.add(getProduct(rs));
            }
        } catch (SQLException ex) {
            System.getLogger(ProductImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return lstProduct;
    }

    public List<Product> findFiltered(Integer id_category, Double minPrice, Double maxPrice, String sort, int page, int pageSize){
        List<Product> lstProduct = new ArrayList<>();
        StringBuilder sql = new StringBuilder("select " + PRODUCT_COLS + " from products p" + RATING_JOIN + " where p.status=1");
        List<Object> params = new ArrayList<>();
        if (id_category != null) { sql.append(" and p.id_category=?"); params.add(id_category); }
        if (minPrice != null) { sql.append(" and p.price>=?"); params.add(minPrice); }
        if (maxPrice != null) { sql.append(" and p.price<=?"); params.add(maxPrice); }
        sql.append(" group by p.id");
        if ("price-asc".equals(sort)) sql.append(" order by p.price asc");
        else if ("price-desc".equals(sort)) sql.append(" order by p.price desc");
        else if ("best".equals(sort)) sql.append(" order by sold desc");
        else if ("newest".equals(sort)) sql.append(" order by p.id desc");
        else sql.append(" order by p.id asc");
        sql.append(" limit ? offset ?");
        params.add(pageSize);
        params.add((page - 1) * pageSize);
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                Object param = params.get(i);
                if (param instanceof Integer) sttm.setInt(i + 1, (Integer) param);
                else if (param instanceof Double) sttm.setDouble(i + 1, (Double) param);
                else sttm.setString(i + 1, String.valueOf(param));
            }
            ResultSet rs = sttm.executeQuery();
            while(rs.next()){
                lstProduct.add(getProduct(rs));
            }
        } catch (SQLException ex) {
            System.getLogger(ProductImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return lstProduct;
    }

    public int countFiltered(Integer id_category, Double minPrice, Double maxPrice){
        StringBuilder sql = new StringBuilder("select count(*) from products where status=1");
        List<Object> params = new ArrayList<>();
        if (id_category != null) { sql.append(" and id_category=?"); params.add(id_category); }
        if (minPrice != null) { sql.append(" and price>=?"); params.add(minPrice); }
        if (maxPrice != null) { sql.append(" and price<=?"); params.add(maxPrice); }
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                Object param = params.get(i);
                if (param instanceof Integer) sttm.setInt(i + 1, (Integer) param);
                else if (param instanceof Double) sttm.setDouble(i + 1, (Double) param);
            }
            ResultSet rs = sttm.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException ex) {
            System.getLogger(ProductImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return 0;
    }

    /** Trang chu: chi lay toi da perCategory san pham moi danh muc cho nhe trang. */
    public List<Product> findHomeProducts(int perCategory){
        List<Product> lstProduct = new ArrayList<>();
        String sql = "select " + PRODUCT_COLS + " from products p" + RATING_JOIN
                + " where p.id in (select id from (select id, row_number() over (partition by id_category order by id) as rn from products where status=1) t where rn <= ?)"
                + " group by p.id order by p.id_category, p.id";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, perCategory);
            ResultSet rs = sttm.executeQuery();
            while(rs.next()){
                lstProduct.add(getProduct(rs));
            }
        } catch (SQLException ex) {
            System.getLogger(ProductImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return lstProduct;
    }

    /** Lay nhieu san pham theo danh sach id trong 1 truy van, giu dung thu tu id. */
    public List<Product> findByIds(java.util.List<Integer> ids){
        List<Product> lstProduct = new ArrayList<>();
        if (ids == null || ids.isEmpty()) {
            return lstProduct;
        }
        StringBuilder placeholders = new StringBuilder();
        for (int i = 0; i < ids.size(); i++) {
            placeholders.append(i == 0 ? "?" : ",?");
        }
        String sql = "select " + PRODUCT_COLS + " from products p" + RATING_JOIN
                + " where p.id in (" + placeholders + ") group by p.id";
        java.util.Map<Integer, Product> byId = new java.util.HashMap<>();
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            for (int i = 0; i < ids.size(); i++) {
                sttm.setInt(i + 1, ids.get(i));
            }
            ResultSet rs = sttm.executeQuery();
            while(rs.next()){
                Product p = getProduct(rs);
                byId.put(p.getId(), p);
            }
        } catch (SQLException ex) {
            System.getLogger(ProductImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        for (Integer id : ids) {
            Product p = byId.get(id);
            if (p != null && p.isStatus()) {
                lstProduct.add(p);
            }
        }
        return lstProduct;
    }
}
