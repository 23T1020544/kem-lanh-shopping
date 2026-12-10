/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author tinhl
 */
public class OrderDetail {
    int id;
    int id_order;
    int id_product;
    String product_name;
    double price;
    int quantity;

    public OrderDetail(int id, int id_order, int id_product, String product_name, double price, int quantity) {
        this.id = id;
        this.id_order = id_order;
        this.id_product = id_product;
        this.product_name = product_name;
        this.price = price;
        this.quantity = quantity;
    }

    public int getId() { return id; }
    public int getId_order() { return id_order; }
    public int getId_product() { return id_product; }
    public String getProduct_name() { return product_name; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public double getSubtotal() { return price * quantity; }
}
