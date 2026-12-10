package model;

/**
 *
 * @author tinhl
 */
public class Coupon {
    int id;
    String code;
    int percent;
    double min_subtotal;
    double max_discount;
    String expiry_date;
    boolean status;

    public Coupon(int id, String code, int percent, double min_subtotal, double max_discount, String expiry_date, boolean status) {
        this.id = id;
        this.code = code;
        this.percent = percent;
        this.min_subtotal = min_subtotal;
        this.max_discount = max_discount;
        this.expiry_date = expiry_date;
        this.status = status;
    }

    public int getId() { return id; }
    public String getCode() { return code; }
    public int getPercent() { return percent; }
    public double getMin_subtotal() { return min_subtotal; }
    public double getMax_discount() { return max_discount; }
    public String getExpiry_date() { return expiry_date; }
    public boolean isStatus() { return status; }
}
