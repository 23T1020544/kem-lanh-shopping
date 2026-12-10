package data.utils;

/**
 * Ban deploy cua Constants.java — CHI dung cho ban chay online (Render + TiDB).
 * Chep de len src/java/data/utils/Constants.java trong BAN DEPLOY, KHONG chep
 * vao ban o nha. O nha chay XAMPP thi giu nguyen file goc.
 *
 * Doc ket noi tu bien moi truong tren Render, neu khong co thi roi ve gia tri
 * localhost nhu cu, nen van chay duoc o nha neu quen khong doi lai.
 *   DATABASE_URL : toan bo JDBC URL (khuyen dung — lay tu TiDB Cloud, dang
 *                  jdbc:mysql://<host>:4000/kem_lanh_shopping?...sslMode=...)
 *   DB_URL       : JDBC URL neu khong dung DATABASE_URL
 *   DB_USER      : user TiDB (dang <prefix>.root)
 *   DB_PASS      : mat khau TiDB
 * Luu y TiDB Cloud bat buoc TLS (cong 4000) — URL do TiDB cap da gom tham so
 * sslMode, cu paste nguyen chuoi do vao DATABASE_URL, dung tu sua.
 */
public class Constants {
    private static String env(String name, String fallback) {
        String v = System.getenv(name);
        return (v == null || v.isBlank()) ? fallback : v;
    }

    public static final String DB_URL = env("DATABASE_URL",
            env("DB_URL", "jdbc:mysql://localhost:3306/kem_lanh_shopping?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Ho_Chi_Minh"));
    public static final String USER = env("DB_USER", "root");
    public static final String PASS = env("DB_PASS", "");

    // Phi giao hang (VND) va muc tam tinh duoc mien phi giao hang
    public static final double SHIPPING_FEE = 25000;
    public static final double FREE_SHIPPING_THRESHOLD = 300000;

    public static double shippingFee(double subtotal) {
        if (subtotal <= 0 || subtotal >= FREE_SHIPPING_THRESHOLD) {
            return 0;
        }
        return SHIPPING_FEE;
    }
}
