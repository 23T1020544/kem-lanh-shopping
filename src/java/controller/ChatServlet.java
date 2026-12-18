package controller;

import data.dao.Database;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Category;
import model.Coupon;
import model.Order;
import model.Product;
import model.User;

/**
 * Chatbox ho tro tra loi bang du lieu that trong database:
 * - Tra gia / tim san pham theo vi kem (bang products)
 * - Kem ban chay nhat (order_details)
 * - Ma giam gia dang con hieu luc (bang coupons)
 * - Trang thai don hang cua chinh khach dang dang nhap (bang orders)
 * - Cac cau hoi co dinh: phi ship, thanh toan, gio mo cua, dia chi
 * Cau hoi tu van tu nhien duoc bo sung bang AI Gemini neu co bien moi truong
 * GEMINI_API_KEY; khong co khoa hoac AI loi thi van tra loi bang SQL nhu cu.
 * Tra ve JSON {reply, products:[...]} de chat.js hien kem the san pham.
 */
@WebServlet(name = "ChatServlet", urlPatterns = {"/chat"})
public class ChatServlet extends HttpServlet {

    // Tu khoa vi kem (khong dau) -> cac tu tim trong ten san pham (co dau)
    private static final Map<String, String[]> FLAVORS = new LinkedHashMap<>();
    static {
        FLAVORS.put("sau rieng", new String[]{"sầu riêng"});
        FLAVORS.put("matcha", new String[]{"matcha", "trà xanh"});
        FLAVORS.put("tra xanh", new String[]{"trà xanh", "matcha"});
        FLAVORS.put("socola", new String[]{"socola"});
        FLAVORS.put("chocolate", new String[]{"socola"});
        FLAVORS.put("vani", new String[]{"vani"});
        FLAVORS.put("dau tay", new String[]{"dâu tây"});
        FLAVORS.put("dau xanh", new String[]{"đậu xanh"});
        FLAVORS.put("dau do", new String[]{"đậu đỏ"});
        FLAVORS.put("khoai mon", new String[]{"khoai môn"});
        FLAVORS.put("xoai", new String[]{"xoài"});
        FLAVORS.put("dua hau", new String[]{"dưa hấu"});
        FLAVORS.put("dua", new String[]{"dừa"});
        FLAVORS.put("viet quat", new String[]{"việt quất"});
        FLAVORS.put("mam xoi", new String[]{"mâm xôi"});
        FLAVORS.put("chanh day", new String[]{"chanh dây"});
        FLAVORS.put("chanh leo", new String[]{"chanh leo"});
        FLAVORS.put("thanh long", new String[]{"thanh long"});
        FLAVORS.put("bac ha", new String[]{"bạc hà"});
        FLAVORS.put("ca phe", new String[]{"cà phê"});
        FLAVORS.put("pho mai", new String[]{"phô mai"});
        FLAVORS.put("oreo", new String[]{"oreo"});
        FLAVORS.put("caramel", new String[]{"caramel"});
        FLAVORS.put("me den", new String[]{"mè đen"});
        FLAVORS.put("tiramisu", new String[]{"tiramisu"});
        FLAVORS.put("com mau", new String[]{"cốm màu"});
        FLAVORS.put("cau vong", new String[]{"cầu vồng"});
        FLAVORS.put("cookies", new String[]{"cookies"});
        FLAVORS.put("sundae", new String[]{"sundae"});
        FLAVORS.put("houjicha", new String[]{"houjicha"});
        FLAVORS.put("waffle", new String[]{"waffle"});
        FLAVORS.put("marshmallow", new String[]{"marshmallow"});
        FLAVORS.put("hat phi", new String[]{"hạt phỉ"});
        FLAVORS.put("hanh nhan", new String[]{"hạnh nhân"});
        FLAVORS.put("hat de", new String[]{"hạt dẻ"});
        FLAVORS.put("yogurt", new String[]{"yogurt"});
        FLAVORS.put("sua chua", new String[]{"yogurt"});
        FLAVORS.put("oc que", new String[]{"ốc quế"});
        FLAVORS.put("combo", new String[]{"combo"});
    }

    private String noAccent(String s) {
        if (s == null) {
            return "";
        }
        String n = Normalizer.normalize(s.toLowerCase(), Normalizer.Form.NFD);
        return n.replaceAll("\\p{M}+", "").replace('đ', 'd').replace('Đ', 'd');
    }

    private String money(double v) {
        String digits = String.valueOf((long) v);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < digits.length(); i++) {
            if (i > 0 && (digits.length() - i) % 3 == 0) {
                sb.append('.');
            }
            sb.append(digits.charAt(i));
        }
        return sb.append("đ").toString();
    }

    private String statusText(String status) {
        switch (status == null ? "" : status) {
            case "PENDING": return "Chờ xác nhận";
            case "CONFIRMED": return "Đã xác nhận";
            case "SHIPPING": return "Đang giao hàng";
            case "COMPLETED": return "Đã hoàn thành";
            case "CANCELLED": return "Đã hủy";
            default: return status;
        }
    }

    private String escapeJson(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", " ").replace("\r", " ");
    }

    private List<Product> searchByTerms(String[] terms, int cap) {
        List<Product> out = new ArrayList<>();
        for (String term : terms) {
            for (Product p : Database.getProductDao().search(term)) {
                boolean dup = false;
                for (Product q : out) {
                    if (q.getId() == p.getId()) {
                        dup = true;
                        break;
                    }
                }
                if (!dup) {
                    out.add(p);
                }
                if (out.size() >= cap) {
                    return out;
                }
            }
        }
        return out;
    }


    /** Ngu canh du lieu that gui kem cho AI, khong chua thong tin ca nhan cua khach. */
    private String shopContext() {
        StringBuilder sb = new StringBuilder();
        sb.append("Kem Lanh Shop, 77 Nguyen Hue, TP. Hue. Hotline 0901 000 001, email hotro@kemlanh.vn. ");
        sb.append("Mo cua 8h00-22h00 hang ngay. Phi giao hang ").append(money(data.utils.Constants.SHIPPING_FEE))
          .append(", mien phi don tu ").append(money(data.utils.Constants.FREE_SHIPPING_THRESHOLD)).append(". ");
        sb.append("Thanh toan COD, chuyen khoan VietQR va MoMo (gia lap). ");
        sb.append("Don hoan thanh duoc tich 1 diem moi 10.000d, dung diem tru toi da 50% tien hang.\n");
        try {
            sb.append("Danh muc: ");
            boolean first = true;
            for (Category c : Database.getCategoryDao().findAll()) {
                if (!first) sb.append(", ");
                sb.append(c.getName());
                first = false;
            }
            sb.append(".\nKem ban chay: ");
            first = true;
            for (Product p : Database.getProductDao().findBestSellers(8)) {
                if (!first) sb.append(" | ");
                sb.append(p.getName()).append(" - ").append(money(p.getPrice()));
                first = false;
            }
            sb.append(".\n");
            String today = java.time.LocalDate.now().toString();
            sb.append("Ma giam gia dang chay: ");
            first = true;
            for (Coupon c : Database.getCouponDao().findAll()) {
                if (c.isStatus() && (c.getExpiry_date() == null || c.getExpiry_date().compareTo(today) >= 0)) {
                    if (!first) sb.append(" | ");
                    sb.append(c.getCode()).append(" giam ").append(c.getPercent())
                      .append("% don tu ").append(money(c.getMin_subtotal()));
                    first = false;
                }
            }
            if (first) sb.append("khong co");
            sb.append(".");
        } catch (Exception e) {
            // Thieu ngu canh van de AI tra loi phan thong tin shop co dinh.
        }
        return sb.toString();
    }

    /** Thu hoi AI Gemini; khong co khoa hoac AI loi thi tra null de dung SQL. */
    private String askAi(String message) {
        if (!data.utils.GeminiChat.isEnabled()) {
            return null;
        }
        return data.utils.GeminiChat.ask(message, shopContext());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        String message = request.getParameter("message");
        if (message != null && message.length() > 500) {
            message = message.substring(0, 500);
        }
        String q = noAccent(message == null ? "" : message.trim());
        User user = (User) request.getSession().getAttribute("user");
        String reply;
        List<Product> products = new ArrayList<>();

        if (q.isEmpty()) {
            reply = "Bạn cứ nhắn câu hỏi cho mình nhé, ví dụ: kem sầu riêng giá bao nhiêu, đơn hàng của tôi tới đâu, có mã giảm giá không...";
        } else if (q.contains("don hang") || q.contains("don cua") || q.contains("kiem tra don") || q.contains("theo doi don")) {
            // ===== Trang thai don hang (du lieu that theo tai khoan) =====
            if (user == null) {
                reply = "Để mình tra đúng đơn của bạn thì bạn cần đăng nhập trước nhé. Đăng nhập xong bạn hỏi lại mình, hoặc vào mục Đơn hàng của tôi để xem trực tiếp.";
            } else {
                Matcher m = Pattern.compile("(?:don|#)\\s*(\\d+)").matcher(q);
                if (m.find()) {
                    int id = Integer.parseInt(m.group(1));
                    Order order = Database.getOrderDao().find(id);
                    if (order == null || order.getId_user() != user.getId()) {
                        reply = "Mình không thấy đơn #" + id + " trong tài khoản của bạn. Bạn kiểm tra lại mã đơn trong mục Đơn hàng của tôi giúp mình nhé.";
                    } else {
                        reply = "Đơn #" + order.getId() + " của bạn: trạng thái " + statusText(order.getStatus())
                                + ", tổng tiền " + money(order.getTotal())
                                + ", thanh toán " + order.getPayment_method() + " (" + ("PAID".equals(order.getPayment_status()) ? "đã thanh toán" : "chưa thanh toán")
                                + "), đặt lúc " + order.getCreated_at() + ".";
                    }
                } else {
                    List<Order> orders = Database.getOrderDao().findByUser(user.getId());
                    if (orders == null || orders.isEmpty()) {
                        reply = "Tài khoản của bạn chưa có đơn hàng nào. Bạn ghé trang chủ chọn vài vị kem ngon rồi đặt thử nhé!";
                    } else {
                        StringBuilder sb = new StringBuilder("Các đơn gần nhất của bạn: ");
                        int n = Math.min(3, orders.size());
                        for (int i = 0; i < n; i++) {
                            Order o = orders.get(i);
                            if (i > 0) {
                                sb.append(" | ");
                            }
                            sb.append("#").append(o.getId()).append(": ").append(statusText(o.getStatus()))
                              .append(", ").append(money(o.getTotal()));
                        }
                        sb.append(". Bạn muốn xem kỹ đơn nào thì nhắn mã đơn, ví dụ: đơn ").append(orders.get(0).getId()).append(" tới đâu rồi.");
                        reply = sb.toString();
                    }
                }
            }
        } else if (q.contains("ma giam") || q.contains("khuyen mai") || q.contains("voucher") || q.contains("coupon") || q.contains("giam gia")) {
            // ===== Ma giam gia dang hieu luc (bang coupons) =====
            String today = java.time.LocalDate.now().toString();
            StringBuilder sb = new StringBuilder();
            for (Coupon c : Database.getCouponDao().findAll()) {
                if (c.isStatus() && (c.getExpiry_date() == null || c.getExpiry_date().compareTo(today) >= 0)) {
                    if (sb.length() > 0) {
                        sb.append(" ");
                    }
                    sb.append("Mã ").append(c.getCode()).append(": giảm ").append(c.getPercent())
                      .append("% cho đơn từ ").append(money(c.getMin_subtotal()));
                    if (c.getMax_discount() > 0) {
                        sb.append(", giảm tối đa ").append(money(c.getMax_discount()));
                    }
                    sb.append(", hạn dùng ").append(c.getExpiry_date()).append(".");
                }
            }
            reply = sb.length() > 0
                    ? "Shop đang có các mã giảm giá này bạn nhé: " + sb + " Bạn nhập mã ở bước thanh toán."
                    : "Hiện shop chưa có mã giảm giá nào đang chạy. Nhưng đơn từ 300.000đ được miễn phí giao hàng đó bạn.";
        } else if (q.contains("ban chay") || q.contains("hot nhat") || q.contains("pho bien") || q.contains("nhieu nguoi mua")) {
            // ===== San pham ban chay nhat (order_details) =====
            products = Database.getProductDao().findBestSellers(4);
            reply = products.isEmpty()
                    ? "Hiện chưa có dữ liệu bán chạy, bạn xem toàn bộ sản phẩm ở trang chủ nhé."
                    : "Đây là những vị kem đang bán chạy nhất ở shop, bạn tham khảo nhé:";
        } else if (q.contains("ship") || q.contains("giao hang") || q.contains("phi giao") || q.contains("van chuyen")) {
            reply = "Phí giao hàng là " + money(data.utils.Constants.SHIPPING_FEE) + ", và MIỄN PHÍ cho đơn từ "
                    + money(data.utils.Constants.FREE_SHIPPING_THRESHOLD) + " bạn nhé. Kem được giao trong hộp giữ lạnh nên vẫn nguyên lạnh khi tới tay bạn.";
        } else if (q.contains("thanh toan") || q.contains("momo") || q.contains("chuyen khoan") || q.contains("cod")) {
            reply = "Shop nhận thanh toán khi nhận hàng (COD), chuyển khoản ngân hàng hoặc ví MoMo (giả lập) bạn nhé, hai cách sau đều có mã QR để quét. Bạn chọn phương thức ở bước thanh toán.";
        } else if (q.contains("mo cua") || q.contains("may gio") || q.contains("gio mo")) {
            reply = "Shop mở cửa 8h00 - 22h00 hằng ngày bạn nhé.";
        } else if (q.contains("dia chi") || q.contains("o dau") || q.contains("cua hang")) {
            reply = "Shop ở 77 Nguyễn Huệ, TP. Huế. Hotline 0901 000 001, email hotro@kemlanh.vn bạn nhé.";
        } else if (q.contains("hotline") || q.contains("lien he") || q.contains("so dien thoai")) {
            reply = "Bạn gọi hotline 0901 000 001 (8h00 - 22h00) hoặc gửi email hotro@kemlanh.vn, shop hỗ trợ ngay. Bạn cũng có thể để lại lời nhắn ở trang Liên hệ.";
        } else if (q.contains("cam on")) {
            reply = "Không có chi! Cần gì thêm bạn cứ nhắn mình nhé. Chúc bạn chọn được vị kem ưng ý!";
        } else if (q.equals("chao") || q.startsWith("xin chao") || q.startsWith("hello") || q.equals("hi") || q.startsWith("chao shop")) {
            reply = "Chào bạn! Mình là trợ lý của Kem Lạnh Shop, mình tra được giá kem, kem bán chạy, mã giảm giá và trạng thái đơn hàng cho bạn. Bạn cần gì cứ nhắn nhé.";
        } else {
            // ===== Tim san pham theo vi / tu khoa (bang products) =====
            String matchedFlavor = null;
            for (Map.Entry<String, String[]> e : FLAVORS.entrySet()) {
                if (q.contains(e.getKey())) {
                    matchedFlavor = e.getKey();
                    products = searchByTerms(e.getValue(), 4);
                    break;
                }
            }
            if (products.isEmpty() && matchedFlavor == null) {
                // Thu tim theo tung tu co nghia trong cau hoi (giu nguyen dau tieng Viet)
                String[] stop = {"kem", "gia", "bao", "nhieu", "co", "khong", "shop", "oi", "cho", "minh", "toi", "mua", "tim", "xem", "loai", "nao", "gi", "voi", "va", "cua", "duoc", "muon", "hay", "ngon", "re", "dat", "hang"};
                for (String w : (message == null ? "" : message.trim()).split("\\s+")) {
                    String nw = noAccent(w);
                    boolean isStop = false;
                    for (String s : stop) {
                        if (nw.equals(s)) {
                            isStop = true;
                            break;
                        }
                    }
                    if (isStop || w.length() < 3) {
                        continue;
                    }
                    List<Product> found = Database.getProductDao().search(w);
                    if (!found.isEmpty()) {
                        products = found.size() > 4 ? found.subList(0, 4) : found;
                        break;
                    }
                }
            }
            boolean consult = q.contains("goi y") || q.contains("tu van") || q.contains("nen mua")
                    || q.contains("nen chon") || q.contains("ngon") || q.contains("an gi") || q.contains("chon gi");
            String aiReply = (consult || products.isEmpty()) ? askAi(message) : null;
            if (aiReply != null) {
                if (products.isEmpty() && consult) {
                    products = Database.getProductDao().findBestSellers(4);
                }
                reply = aiReply;
            } else if (!products.isEmpty()) {
                StringBuilder sb = new StringBuilder();
                sb.append(matchedFlavor != null ? "Shop có các món vị này, bạn xem thử: " : "Mình tìm thấy các sản phẩm này cho bạn: ");
                for (int i = 0; i < products.size(); i++) {
                    Product p = products.get(i);
                    if (i > 0) {
                        sb.append(" | ");
                    }
                    sb.append(p.getName()).append(" - ").append(money(p.getPrice()));
                }
                sb.append(". Bấm vào sản phẩm để xem chi tiết và đặt hàng nhé.");
                reply = sb.toString();
            } else if (consult) {
                products = Database.getProductDao().findBestSellers(4);
                reply = "Để mình gợi ý mấy vị đang được khách mua nhiều nhất nhé:";
            } else {
                reply = "Câu này mình chưa tra được. Bạn thử hỏi mình kiểu: kem sầu riêng giá bao nhiêu, kem nào bán chạy nhất, có mã giảm giá không, đơn hàng của tôi tới đâu... Hoặc gọi hotline 0901 000 001, shop hỗ trợ ngay.";
            }
        }

        StringBuilder json = new StringBuilder("{\"reply\":\"").append(escapeJson(reply)).append("\",\"products\":[");
        for (int i = 0; i < products.size(); i++) {
            Product p = products.get(i);
            if (i > 0) {
                json.append(",");
            }
            json.append("{\"id\":").append(p.getId())
                .append(",\"name\":\"").append(escapeJson(p.getName())).append("\"")
                .append(",\"price\":").append((long) p.getPrice())
                .append(",\"image\":\"").append(escapeJson(p.getImage())).append("\"}");
        }
        json.append("]}");
        try (PrintWriter out = response.getWriter()) {
            out.print(json.toString());
        }
    }
}
