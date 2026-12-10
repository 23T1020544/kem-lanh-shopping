package model;

/**
 * Tin nhan lien he khach gui tu trang Lien he.
 */
public class Contact {
    int id;
    String name, email, phone, message, created_at;

    public Contact(int id, String name, String email, String phone, String message, String created_at) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.message = message;
        this.created_at = created_at;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getMessage() {
        return message;
    }

    public String getCreated_at() {
        return created_at;
    }
}
