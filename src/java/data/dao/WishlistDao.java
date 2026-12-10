package data.dao;

import java.util.List;
import model.Product;

/**
 *
 * @author tinhl
 */
public interface WishlistDao {
    public void add(int id_user, int id_product);
    public void remove(int id_user, int id_product);
    public boolean contains(int id_user, int id_product);
    public List<Product> findByUser(int id_user);
}
