package model;

/** Mot dong thong ke: nhan + gia tri (doanh thu, so luong...). */
public class StatRow {
    String label;
    double value;
    long count;

    public StatRow(String label, double value, long count) {
        this.label = label;
        this.value = value;
        this.count = count;
    }

    public String getLabel() { return label; }
    public double getValue() { return value; }
    public long getCount() { return count; }
}
