package data.dao;

import java.util.List;
import model.Notification;

/**
 *
 * @author tinhl
 */
public interface NotificationDao {
    public void notifyUser(int id_user, String title, String message, String link);
    public void notifyAdmins(String title, String message, String link);
    public List<Notification> findByUser(int id_user, int limit);
    public int countUnread(int id_user);
    public Notification find(int id);
    public void markRead(int id, int id_user);
    public void markAllRead(int id_user);
}
