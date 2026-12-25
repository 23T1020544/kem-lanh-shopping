package data.utils;

/**
 * Cong thanh toan the GIA LAP phuc vu mon hoc (khong noi ngan hang that).
 * Chi kiem tra dinh dang the va mo phong ket qua; khong luu so the/CVV o bat ky dau.
 */
public final class CardPayment {
    private CardPayment() { }

    public static String digits(String value) {
        return value == null ? "" : value.replaceAll("[^0-9]", "");
    }

    public static boolean luhnValid(String digits) {
        if (digits == null || digits.length() < 13 || digits.length() > 19) return false;
        int sum = 0;
        boolean dbl = false;
        for (int i = digits.length() - 1; i >= 0; i--) {
            int d = digits.charAt(i) - '0';
            if (d < 0 || d > 9) return false;
            if (dbl) {
                d *= 2;
                if (d > 9) d -= 9;
            }
            sum += d;
            dbl = !dbl;
        }
        return sum % 10 == 0;
    }

    /** Tra ve thong bao loi tieng Viet, hoac null neu the hop le va duoc chap nhan. */
    public static String validate(String number, String holder, String expiry, String cvv) {
        String d = digits(number);
        if (d.length() < 13 || d.length() > 19) {
            return "Số thẻ phải gồm 13 đến 19 chữ số. Vui lòng kiểm tra lại số thẻ thử nghiệm!";
        }
        if (!luhnValid(d)) {
            return "Số thẻ không hợp lệ (sai thuật toán kiểm tra Luhn). Hãy dùng thẻ thử nghiệm 4242 4242 4242 4242!";
        }
        if (holder == null || holder.trim().length() < 2) {
            return "Vui lòng nhập tên chủ thẻ (ít nhất 2 ký tự)!";
        }
        if (expiry == null || !expiry.trim().matches("(0[1-9]|1[0-2])/[0-9]{2}")) {
            return "Hạn dùng thẻ phải đúng định dạng MM/YY, ví dụ 12/30!";
        }
        String[] parts = expiry.trim().split("/");
        int month = Integer.parseInt(parts[0]);
        int year = 2000 + Integer.parseInt(parts[1]);
        java.time.YearMonth exp = java.time.YearMonth.of(year, month);
        if (exp.isBefore(java.time.YearMonth.now())) {
            return "Thẻ đã hết hạn dùng. Vui lòng dùng thẻ thử nghiệm còn hạn, ví dụ 12/30!";
        }
        String c = digits(cvv);
        if (c.length() < 3 || c.length() > 4) {
            return "Mã CVV phải gồm 3 hoặc 4 chữ số ở mặt sau thẻ!";
        }
        if (d.endsWith("0002")) {
            return "Ngân hàng giả lập đã từ chối thẻ này. Đơn chưa được tạo, bạn hãy thử thẻ 4242 4242 4242 4242!";
        }
        return null;
    }
}
