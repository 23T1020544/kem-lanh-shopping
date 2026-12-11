package data.dao;

import java.util.List;
import model.Contact;

/**
 *
 * @author tinhl
 */
public interface ContactDao {
    public boolean insert(Integer id_user, Integer id_order, String type, String name, String email, String phone, String message);
    public List<Contact> findAll();
    public List<Contact> findByUser(int id_user);
    public int countNew();
    public void updateStatus(int id, String status, String reply);
    public void delete(int id);
}
