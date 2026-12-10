package data.dao;

import java.util.List;
import model.Coupon;

/**
 *
 * @author tinhl
 */
public interface CouponDao {
    public List<Coupon> findAll();
    public Coupon findByCode(String code);
    public void insert(String code, int percent, double min_subtotal, double max_discount, String expiry_date);
    public void delete(int id);
    public void setStatus(int id, boolean status);
}
