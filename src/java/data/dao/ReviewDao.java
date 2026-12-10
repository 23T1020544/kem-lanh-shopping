package data.dao;

import java.util.List;
import model.Review;

/**
 *
 * @author tinhl
 */
public interface ReviewDao {
    public List<Review> findByProduct(int id_product);
    public void insert(int id_user, int id_product, int rating, String comment);
    public Review findByUserAndProduct(int id_user, int id_product);
    public boolean hasPurchased(int id_user, int id_product);
}
