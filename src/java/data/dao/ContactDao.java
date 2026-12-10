package data.dao;

import java.util.List;
import model.Contact;

/**
 *
 * @author tinhl
 */
public interface ContactDao {
    public boolean insert(String name, String email, String phone, String message);
    public List<Contact> findAll();
    public void delete(int id);
}
