package data.dao;

import java.util.List;
import model.PointTransaction;

/**
 *
 * @author tinhl
 */
public interface PointDao {
    public int getBalance(int id_user);
    public List<PointTransaction> findByUser(int id_user);
    /** Cong diem khi don hoan thanh (chi cong 1 lan cho moi don). Tra ve so diem da cong. */
    public int awardForOrder(int id_order);
    /** Hoan diem da dung khi don bi huy (chi hoan 1 lan). */
    public void refundForOrder(int id_order);
}
