/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package data.dao;

import java.util.List;
import model.Product;

/**
 *
 * @author tinhl
 */
public interface ProductDao {
    public List<Product> findAll();
    public List<Product> findHomeProducts(int perCategory);
    public List<Product> findByIds(java.util.List<Integer> ids);
    public List<Product> findByCategory(int id_category);
    public List<Product> search(String keyword);
    public List<Product> findBestSellers(int limit);
    public List<Product> findLowStock(int threshold);
    public List<Product> findFiltered(Integer id_category, Double minPrice, Double maxPrice, String sort, int page, int pageSize);
    public int countFiltered(Integer id_category, Double minPrice, Double maxPrice);
    public Product find(int id);
    public void insert(int id_category, String image, String name, double price, int quantity, boolean status, String description, String ingredients);
    public void update(int id, int id_category, String image, String name, double price, int quantity, boolean status, String description, String ingredients);
    public void delete(int id);
}
