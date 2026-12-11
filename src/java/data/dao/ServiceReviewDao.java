package data.dao;

import java.util.List;
import model.ServiceReview;

/**
 *
 * @author tinhl
 */
public interface ServiceReviewDao {
    public boolean insert(int id_user, int id_order, int rating, String comment);
    public ServiceReview findByOrder(int id_order);
    public List<ServiceReview> findRecent(int limit);
    public double avgRating();
    public int countAll();
}
