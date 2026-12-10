/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package data.utils;

/**
 * Tao chuoi QR nhan tien cua vi MoMo (dinh dang QR chuyen tien trong app MoMo:
 * 2|99|so dien thoai|ten||0|0|so tien|noi dung|transfer_myqr).
 * App MoMo quet ma se mo man hinh chuyen tien da dien san so tien va noi dung.
 *
 * @author tinhl
 */
public class MomoQR {
    public static final String PHONE = "0901000001";
    public static final String ACCOUNT_NAME = "KEM LANH SHOP";

    public static String buildPayload(long amount, String content) {
        return "2|99|" + PHONE + "|" + ACCOUNT_NAME + "||0|0|" + amount + "|" + content + "|transfer_myqr";
    }
}
