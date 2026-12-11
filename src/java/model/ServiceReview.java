package model;

/**
 * Danh gia chat luong giao hang / dich vu cua khach sau khi nhan hang.
 * Moi don hang chi danh gia 1 lan.
 */
public class ServiceReview {
    int id;
    int id_user;
    int id_order;
    int rating;
    String comment;
    String created_at;
    String user_name;

    public ServiceReview(int id, int id_user, int id_order, int rating, String comment, String created_at) {
        this.id = id;
        this.id_user = id_user;
        this.id_order = id_order;
        this.rating = rating;
        this.comment = comment;
        this.created_at = created_at;
    }

    public int getId() { return id; }
    public int getId_user() { return id_user; }
    public int getId_order() { return id_order; }
    public int getRating() { return rating; }
    public String getComment() { return comment; }
    public String getCreated_at() { return created_at; }
    public String getUser_name() { return user_name; }
    public void setUser_name(String user_name) { this.user_name = user_name; }
}
