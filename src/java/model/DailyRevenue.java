package model;

/**
 *
 * @author tinhl
 */
public class DailyRevenue {
    String date;
    double revenue;

    public DailyRevenue(String date, double revenue) {
        this.date = date;
        this.revenue = revenue;
    }

    public String getDate() { return date; }
    public double getRevenue() { return revenue; }
}
