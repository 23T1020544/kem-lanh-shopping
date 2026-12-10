package model;

/**
 *
 * @author tinhl
 */
public class Review {
    int id;
    int id_user;
    int id_product;
    int rating;
    String comment;
    String created_at;
    String user_name;

    public Review(int id, int id_user, int id_product, int rating, String comment, String created_at, String user_name) {
        this.id = id;
        this.id_user = id_user;
        this.id_product = id_product;
        this.rating = rating;
        this.comment = comment;
        this.created_at = created_at;
        this.user_name = user_name;
    }

    public int getId() { return id; }
    public int getId_user() { return id_user; }
    public int getId_product() { return id_product; }
    public int getRating() { return rating; }
    public String getComment() { return comment; }
    public String getCreated_at() { return created_at; }
    public String getUser_name() { return user_name; }
}
