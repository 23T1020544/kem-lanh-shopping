/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package data.utils;

/**
 * Tao chuoi VietQR (chuan EMVCo/Napas) cho tai khoan Vietcombank cua shop.
 * Ung dung ngan hang quet ma se tu dien so tai khoan, so tien va noi dung.
 *
 * @author tinhl
 */
public class VietQR {
    public static final String BANK_BIN = "970436"; // Vietcombank
    public static final String ACCOUNT_NO = "0161001234567";
    public static final String ACCOUNT_NAME = "KEM LANH SHOP";

    private static String field(String id, String value) {
        return id + String.format("%02d", value.length()) + value;
    }

    private static String crc16(String data) {
        int crc = 0xFFFF;
        for (int i = 0; i < data.length(); i++) {
            crc ^= (data.charAt(i) << 8);
            for (int j = 0; j < 8; j++) {
                if ((crc & 0x8000) != 0) {
                    crc = (crc << 1) ^ 0x1021;
                } else {
                    crc = crc << 1;
                }
                crc &= 0xFFFF;
            }
        }
        return String.format("%04X", crc);
    }

    public static String buildPayload(long amount, String content) {
        String beneficiary = field("00", BANK_BIN) + field("01", ACCOUNT_NO);
        String merchantAccount = field("00", "A000000727")
                + field("01", beneficiary)
                + field("02", "QRIBFTTA");
        String additional = field("08", content);
        StringBuilder payload = new StringBuilder();
        payload.append(field("00", "01"));
        payload.append(field("01", "12"));
        payload.append(field("38", merchantAccount));
        payload.append(field("53", "704"));
        if (amount > 0) {
            payload.append(field("54", String.valueOf(amount)));
        }
        payload.append(field("58", "VN"));
        payload.append(field("59", ACCOUNT_NAME));
        payload.append(field("62", additional));
        payload.append("6304");
        payload.append(crc16(payload.toString()));
        return payload.toString();
    }
}
