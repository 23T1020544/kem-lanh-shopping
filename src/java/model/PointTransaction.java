package model;

/** Lich su diem tich luy: EARN cong diem, USE dung diem, REFUND hoan diem. */
public class PointTransaction {
    int id;
    int id_user;
    Integer id_order;
    int points;
    String type;
    String note;
    String created_at;

    public PointTransaction(int id, int id_user, Integer id_order, int points, String type, String note, String created_at) {
        this.id = id;
        this.id_user = id_user;
        this.id_order = id_order;
        this.points = points;
        this.type = type;
        this.note = note;
        this.created_at = created_at;
    }

    public int getId() { return id; }
    public int getId_user() { return id_user; }
    public Integer getId_order() { return id_order; }
    public int getPoints() { return points; }
    public String getType() { return type; }
    public String getNote() { return note; }
    public String getCreated_at() { return created_at; }

    public String getTypeLabel() {
        if ("EARN".equals(type)) return "Tích điểm";
        if ("USE".equals(type)) return "Dùng điểm";
        if ("REFUND".equals(type)) return "Hoàn điểm";
        return type;
    }
}
