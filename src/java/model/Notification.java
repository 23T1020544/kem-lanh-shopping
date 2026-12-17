package model;

/** Thong bao trong web gui cho khach hoac admin. */
public class Notification {
    int id;
    int id_user;
    String title;
    String message;
    String link;
    boolean read;
    String created_at;

    public Notification(int id, int id_user, String title, String message, String link, boolean read, String created_at) {
        this.id = id;
        this.id_user = id_user;
        this.title = title;
        this.message = message;
        this.link = link;
        this.read = read;
        this.created_at = created_at;
    }

    public int getId() { return id; }
    public int getId_user() { return id_user; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public String getLink() { return link; }
    public boolean isRead() { return read; }
    public String getCreated_at() { return created_at; }
}
