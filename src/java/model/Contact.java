package model;

/**
 * Tin nhan lien he / gop y khach gui tu trang Lien he.
 * type: GOP_Y, KHIEU_NAI, DON_HANG, KHAC.
 * status: MOI, DANG_XU_LY, DA_XONG.
 */
public class Contact {
    int id;
    Integer id_user;
    Integer id_order;
    String type;
    String name, email, phone, message, created_at;
    String status;
    String reply, replied_at;

    public Contact(int id, String name, String email, String phone, String message, String created_at) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.message = message;
        this.created_at = created_at;
    }

    public int getId() { return id; }
    public Integer getId_user() { return id_user; }
    public void setId_user(Integer id_user) { this.id_user = id_user; }
    public Integer getId_order() { return id_order; }
    public void setId_order(Integer id_order) { this.id_order = id_order; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getMessage() { return message; }
    public String getCreated_at() { return created_at; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getReply() { return reply; }
    public void setReply(String reply) { this.reply = reply; }
    public String getReplied_at() { return replied_at; }
    public void setReplied_at(String replied_at) { this.replied_at = replied_at; }

    /** Ten hien thi cua loai tin nhan. */
    public String getTypeLabel() {
        if ("GOP_Y".equals(type)) return "Góp ý";
        if ("KHIEU_NAI".equals(type)) return "Khiếu nại";
        if ("DON_HANG".equals(type)) return "Hỏi về đơn hàng";
        return "Khác";
    }

    /** Ten hien thi cua trang thai xu ly. */
    public String getStatusLabel() {
        if ("DANG_XU_LY".equals(status)) return "Đang xử lý";
        if ("DA_XONG".equals(status)) return "Đã xong";
        return "Mới";
    }
}
