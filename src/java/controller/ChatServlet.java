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
import model.CartItem;
import model.User;

/**
 * Chatbox ho tro tra loi bang du lieu that trong database:
 * - Tra gia / tim san pham theo vi kem (bang products)
 * - Kem ban chay nhat (order_details)
 * - Ma giam gia dang con hieu luc (bang coupons)
 * - Trang thai don hang cua chinh khach dang dang nhap (bang orders)
 * - Cac cau hoi co dinh: phi ship, thanh toan, gio mo cua, dia chi
 * Moi cau hoi deu duoc AI Gemini tra loi neu co bien moi truong
 * GEMINI_API_KEY, dua tren du lieu that truy van tu database kem theo;
 * khong co khoa hoac AI loi thi van tra loi bang SQL nhu cu.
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



    private boolean has(String q, String... keys) {
        for (String k : keys) if (q.contains(k)) return true;
        return false;
    }

    /** San pham dang ban, sap xep theo gia tang dan. */
    private List<Product> activeByPrice() {
        List<Product> all = new ArrayList<>();
        for (Product p : Database.getProductDao().findAll()) {
            if (p.isStatus()) all.add(p);
        }
        all.sort((a, b) -> Double.compare(a.getPrice(), b.getPrice()));
        return all;
    }

    private String listText(List<Product> ps) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ps.size(); i++) {
            if (i > 0) sb.append(" | ");
            sb.append(ps.get(i).getName()).append(" - ").append(money(ps.get(i).getPrice()));
        }
        return sb.toString();
    }

    /** Doc so tien trong cau hoi: "duoi 50 nghin", "50k", "100.000", "1 trieu". */
    private double parseBudget(String q) {
        Matcher m = Pattern.compile("(\\d[\\d.]*)(\\s*(nghin|ngan|k|trieu|tr))?").matcher(q);
        while (m.find()) {
            try {
                double v = Double.parseDouble(m.group(1).replace(".", ""));
                String unit = m.group(3);
                if (unit != null) {
                    if (unit.startsWith("tr")) v *= 1000000;
                    else v *= 1000;
                } else if (v < 1000) {
                    continue;
                }
                if (v >= 10000) return v;
            } catch (NumberFormatException ignored) { }
        }
        return 0;
    }


    // ===== Ngu canh hoi thoai trong session =====
    private String cleanForHistory(String text) {
        if (text == null) return "";
        String t = text.replaceAll("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}", "[email]")
                       .replaceAll("\\b0\\d{9}\\b", "[so dien thoai]")
                       .replaceAll("\\s+", " ").trim();
        return t.length() > 220 ? t.substring(0, 220) : t;
    }

    @SuppressWarnings("unchecked")
    private List<String> chatHistory(jakarta.servlet.http.HttpSession session) {
        Object v = session.getAttribute("chat_history");
        if (v instanceof List) return (List<String>) v;
        List<String> h = new ArrayList<>();
        session.setAttribute("chat_history", h);
        return h;
    }

    private void rememberTurn(jakarta.servlet.http.HttpSession session, String userMsg, String botReply) {
        List<String> h = chatHistory(session);
        h.add("Khach: " + cleanForHistory(userMsg));
        h.add("Shop: " + cleanForHistory(botReply));
        while (h.size() > 12) h.remove(0); // giu toi da 6 luot hoi-dap
    }

    private Product lastProduct(jakarta.servlet.http.HttpSession session) {
        Object id = session.getAttribute("chat_last_product_id");
        if (id instanceof Integer) {
            try { return Database.getProductDao().find((Integer) id); } catch (Exception e) { return null; }
        }
        return null;
    }

    /** Them vao gio ngay trong chat, ton trong ton kho; tra ve cau thong bao. */
    private String addToChatCart(jakarta.servlet.http.HttpSession session, Product p, int qty) {
        @SuppressWarnings("unchecked")
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        if (cart == null) { cart = new ArrayList<>(); session.setAttribute("cart", cart); }
        if (!p.isStatus() || p.getQuantity() <= 0) {
            return p.getName() + " hiện đã hết hàng hoặc ngừng bán nên mình chưa thêm vào giỏ được.";
        }
        boolean capped = false;
        boolean found = false;
        for (CartItem item : cart) {
            if (item.getProduct().getId() == p.getId()) {
                int wanted = item.getQuantity() + qty;
                if (wanted > p.getQuantity()) { wanted = p.getQuantity(); capped = true; }
                item.setQuantity(wanted);
                found = true;
                break;
            }
        }
        if (!found) {
            if (qty > p.getQuantity()) { qty = p.getQuantity(); capped = true; }
            cart.add(new CartItem(p, qty));
        }
        int count = 0; double total = 0;
        for (CartItem item : cart) { count += item.getQuantity(); total += item.getSubtotal(); }
        session.setAttribute("cartCount", count);
        session.setAttribute("cartTotal", total);
        return capped
            ? p.getName() + " chỉ còn " + p.getQuantity() + " trong kho, mình đã lấy tối đa vào giỏ cho bạn."
            : "Đã thêm " + qty + " x " + p.getName() + " (" + money(p.getPrice()) + "/cái) vào giỏ hàng cho bạn.";
    }

    private List<String> suggestionsFor(List<Product> products, String q) {
        List<String> out = new ArrayList<>();
        if (products != null && !products.isEmpty()) {
            out.add("Cái đó còn hàng không?");
            out.add("Thêm 2 cái vào giỏ");
            out.add("Kem bán chạy");
            out.add("Có mã giảm giá không?");
        } else if (q.contains("don")) {
            out.add("Đơn hàng của tôi tới đâu rồi?");
            out.add("Phí ship bao nhiêu?");
            out.add("Kem bán chạy");
        } else {
            out.add("Kem bán chạy");
            out.add("Có mã giảm giá không?");
            out.add("Kem dưới 50 nghìn");
            out.add("Đơn hàng của tôi tới đâu rồi?");
            out.add("Phí ship bao nhiêu?");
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
        sb.append("Don hoan thanh duoc tich 1 diem moi 10.000d, 1 diem = 1.000d, dung diem tru toi da 50% tien hang sau giam gia, huy don duoc hoan diem. ");
        sb.append("Kem giao trong hop giu lanh, bao quan ngan da -18 do C. Kem chay, giao sai mon hoac hong thi bao shop trong 24 gio de duoc doi/hoan. ");
        sb.append("Khach dang ky tai khoan tren web de dat hang, xem don, tich diem; quen mat khau dung muc Quen mat khau bang email va so dien thoai da dang ky.\n");
        try {
            sb.append("Danh muc: ");
            boolean first = true;
            for (Category c : Database.getCategoryDao().findAll()) {
                if (!first) sb.append(", ");
                sb.append(c.getName());
                first = false;
            }
            List<Product> byPrice = activeByPrice();
            if (!byPrice.isEmpty()) {
                sb.append(".\nShop co ").append(byPrice.size()).append(" san pham dang ban, gia tu ")
                  .append(money(byPrice.get(0).getPrice())).append(" (").append(byPrice.get(0).getName())
                  .append(") den ").append(money(byPrice.get(byPrice.size() - 1).getPrice()))
                  .append(" (").append(byPrice.get(byPrice.size() - 1).getName()).append(").");
            }
            sb.append("\nKem ban chay: ");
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

    /**
     * Hoi AI Gemini tra loi dua tren du kien that vua truy van tu database.
     * Khong co khoa hoac AI loi thi tra null de dung cau tra loi SQL.
     */
    private String askAi(String message, String facts, List<Product> products,
            jakarta.servlet.http.HttpSession session) {
        if (!data.utils.GeminiChat.isEnabled()) {
            return null;
        }
        StringBuilder ctx = new StringBuilder(shopContext());
        List<String> history = chatHistory(session);
        if (!history.isEmpty()) {
            ctx.append("\nLich su hoi thoai gan day (dung de hieu cau hoi tiep nhu 'cai do', 'mon nay'):\n");
            for (String line : history) ctx.append(line).append("\n");
        }
        Product last = lastProduct(session);
        if (last != null) {
            ctx.append("\nSan pham gan nhat dang duoc nhac toi: ").append(last.getName())
               .append(" - ").append(money(last.getPrice()))
               .append(last.isStatus() && last.getQuantity() > 0
                       ? ", con " + last.getQuantity() + " trong kho." : ", hien het hang/ngung ban.");
        }
        ctx.append("\nDu lieu truy van that lien quan cau hoi nay (chi duoc dung cac du kien nay "
                + "cho gia, ma giam gia, san pham va don hang, khong tu them du kien khac): ")
           .append(facts);
        if (products != null && !products.isEmpty()) {
            ctx.append("\nSan pham se hien kem the ben duoi cau tra loi: ").append(listText(products)).append(".");
        }
        return data.utils.GeminiChat.ask(message, ctx.toString());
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
        jakarta.servlet.http.HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        boolean isAdmin = user != null && "admin".equals(user.getRole());
        String reply;
        List<Product> products = new ArrayList<>();
        Product lastP = lastProduct(session);
        boolean pronoun = has(q, "cai do", "cai nay", "mon do", "mon nay", "kem do", "kem nay", "no con", "con hang khong");
        boolean addIntent = has(q, "them vao gio", "cho vao gio", "mua cai", "lay cai", "them 1", "them 2", "them 3", "them 4", "them 5");
        boolean followUp = lastP != null && (pronoun || addIntent
                || (q.length() <= 40 && has(q, "con hang", "con khong", "gia sao", "bao nhieu tien")));

        if (q.isEmpty()) {
            reply = "Bạn cứ nhắn câu hỏi cho mình nhé, ví dụ: kem sầu riêng giá bao nhiêu, đơn hàng của tôi tới đâu, có mã giảm giá không...";
        } else if (followUp) {
            // ===== Cau hoi tiep ve san pham gan nhat (ngu canh session) =====
            products.add(lastP);
            if (addIntent) {
                if (isAdmin) {
                    reply = "Tài khoản quản trị chỉ dùng để quản lý shop nên mình không thêm vào giỏ được. Bạn đăng xuất và dùng tài khoản khách để mua hàng nhé.";
                } else {
                    int qty = 1;
                    Matcher qm = Pattern.compile("them\\s*(\\d+)").matcher(q);
                    if (qm.find()) qty = Math.max(1, Math.min(99, Integer.parseInt(qm.group(1))));
                    reply = addToChatCart(session, lastP, qty);
                }
            } else if (has(q, "gia", "bao nhieu")) {
                reply = lastP.getName() + " giá " + money(lastP.getPrice()) + " bạn nhé"
                        + (lastP.isStatus() && lastP.getQuantity() > 0
                            ? ", hiện còn " + lastP.getQuantity() + " trong kho." : ", nhưng hiện đã hết hàng hoặc ngừng bán.");
            } else {
                reply = lastP.isStatus() && lastP.getQuantity() > 0
                        ? lastP.getName() + " còn hàng bạn nhé, trong kho còn " + lastP.getQuantity()
                          + ", giá " + money(lastP.getPrice()) + ". Bạn bấm Thêm vào giỏ ngay dưới thẻ sản phẩm, hoặc nhắn 'thêm 2 cái vào giỏ' để mình thêm giúp."
                        : lastP.getName() + " hiện đã hết hàng hoặc ngừng bán rồi bạn. Bạn xem thử mấy vị bán chạy khác nhé.";
                if (!(lastP.isStatus() && lastP.getQuantity() > 0)) {
                    products = Database.getProductDao().findBestSellers(4);
                }
            }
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
                                + ", đặt lúc " + order.getCreated_at() + ".";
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
        } else if (has(q, "cam on", "thank", "thanks")) {
            reply = "Không có chi! Cần gì thêm bạn cứ nhắn mình nhé. Chúc bạn chọn được vị kem ưng ý!";
        } else if (has(q, "tam biet", "bye", "hen gap lai")) {
            reply = "Tạm biệt bạn nhé! Khi nào thèm kem cứ ghé Kem Lạnh Shop, mình luôn ở đây hỗ trợ bạn.";
        } else if (q.length() <= 30 && has(q, "chao", "hello", "hi", "alo", "hey", "shop oi", "ban oi")) {
            reply = "Chào bạn! Mình là trợ lý của Kem Lạnh Shop. Mình giúp bạn tra giá kem, gợi ý vị ngon theo sở thích, xem mã giảm giá và trạng thái đơn hàng. Hôm nay bạn muốn ăn kem vị gì?";
        } else if (has(q, "re nhat", "gia thap nhat", "it tien nhat", "re hay mac", "re hay dat", "gia ca", "khoang gia", "gia tu bao nhieu", "dat nhat", "mac nhat", "gia cao nhat", "sang nhat")) {
            // ===== Gia re nhat / dat nhat / khoang gia (du lieu that) =====
            List<Product> byPrice = activeByPrice();
            if (byPrice.isEmpty()) {
                reply = "Hiện shop chưa có sản phẩm nào đang bán bạn nhé.";
            } else if (has(q, "dat nhat", "mac nhat", "gia cao nhat", "sang nhat")) {
                products = new ArrayList<>(byPrice.subList(Math.max(0, byPrice.size() - 4), byPrice.size()));
                java.util.Collections.reverse(products);
                reply = "Món cao cấp nhất của shop là " + byPrice.get(byPrice.size() - 1).getName() + " giá "
                        + money(byPrice.get(byPrice.size() - 1).getPrice()) + ". Mấy món giá cao khác: " + listText(products) + ".";
            } else if (has(q, "re nhat", "gia thap nhat", "it tien nhat")) {
                products = new ArrayList<>(byPrice.subList(0, Math.min(4, byPrice.size())));
                reply = "Rẻ nhất shop là " + byPrice.get(0).getName() + " chỉ " + money(byPrice.get(0).getPrice())
                        + ". Mấy món giá mềm khác: " + listText(products) + ".";
            } else {
                products = new ArrayList<>(byPrice.subList(0, Math.min(4, byPrice.size())));
                reply = "Giá kem ở shop từ " + money(byPrice.get(0).getPrice()) + " (" + byPrice.get(0).getName()
                        + ") tới " + money(byPrice.get(byPrice.size() - 1).getPrice()) + " ("
                        + byPrice.get(byPrice.size() - 1).getName() + "), tùy loại que, ốc quế, ly, hộp hay combo. "
                        + "Mấy món giá dễ chịu nhất: " + listText(products) + ". Bạn cho mình biết tầm giá mong muốn, mình lọc đúng món cho bạn.";
            }
        } else if (has(q, "duoi", "tam gia", "khoang", "khong qua", "toi da") && parseBudget(q) > 0) {
            // ===== Kem theo tam gia (du lieu that) =====
            double budget = parseBudget(q);
            List<Product> fit = new ArrayList<>();
            for (Product p : activeByPrice()) {
                if (p.getPrice() <= budget) fit.add(p);
            }
            if (fit.isEmpty()) {
                List<Product> byPrice = activeByPrice();
                products = byPrice.isEmpty() ? fit : new ArrayList<>(byPrice.subList(0, Math.min(4, byPrice.size())));
                reply = "Tầm " + money(budget) + " shop chưa có món nào, món rẻ nhất là "
                        + (byPrice.isEmpty() ? "" : byPrice.get(0).getName() + " " + money(byPrice.get(0).getPrice()))
                        + ". Bạn xem thử mấy món giá mềm nhất này nhé:";
            } else {
                products = new ArrayList<>(fit.subList(0, Math.min(4, fit.size())));
                reply = "Với tầm " + money(budget) + " shop có " + fit.size() + " món, ví dụ: " + listText(products)
                        + ". Bấm vào sản phẩm để xem chi tiết nhé.";
            }
        } else if (has(q, "sinh nhat", "tre em", "cho be", "nguoi lon tuoi", "an kieng", "it ngot", "giam can", "troi nong", "tiec", "dong nguoi", "lien hoan", "tang")) {
            // ===== Goi y theo dip (du lieu that + AI dien giai neu co) =====
            String[] terms;
            String intro;
            if (has(q, "sinh nhat", "tang")) { terms = new String[]{"combo", "hộp"}; intro = "Sinh nhật thì combo hoặc kem hộp là hợp nhất, nhiều vị để mọi người cùng chọn: "; }
            else if (has(q, "tre em", "cho be")) { terms = new String[]{"cầu vồng", "cốm màu", "ốc quế"}; intro = "Cho bé thì mấy vị màu sắc, dễ ăn này được các bé thích lắm: "; }
            else if (has(q, "nguoi lon tuoi")) { terms = new String[]{"đậu xanh", "mè đen", "sầu riêng"}; intro = "Người lớn tuổi thường thích vị truyền thống, béo thơm vừa phải: "; }
            else if (has(q, "an kieng", "it ngot", "giam can")) { terms = new String[]{"yogurt", "trà xanh", "chanh dây"}; intro = "Muốn ít ngọt, nhẹ bụng thì bạn thử nhóm yogurt và trái cây chua thanh: "; }
            else if (has(q, "tiec", "dong nguoi", "lien hoan")) { terms = new String[]{"combo"}; intro = "Đông người thì combo là tiết kiệm và đủ vị nhất: "; }
            else { terms = new String[]{"chanh dây", "dưa hấu", "xoài"}; intro = "Trời nóng ăn kem trái cây chua mát là đã nhất: "; }
            products = searchByTerms(terms, 4);
            if (products.isEmpty()) products = Database.getProductDao().findBestSellers(4);
            reply = intro + listText(products) + ".";
        } else if (has(q, "di ung", "nguyen lieu", "thanh phan", "co sua khong", "chay")) {
            reply = "Mỗi sản phẩm trên web đều ghi rõ nguyên liệu ở trang chi tiết, bạn bấm vào món mình thích để xem trước khi đặt nhé. Nếu bạn dị ứng sữa, đậu phộng hay thành phần nào, cứ nhắn tên món hoặc gọi hotline 0901 000 001, shop kiểm tra giúp bạn cho chắc.";
        } else if (has(q, "bao quan", "de tu lanh", "de duoc bao lau", "han su dung", "chay nuoc")) {
            reply = "Kem bạn bảo quản trong ngăn đá ở khoảng -18 độ C, tránh mở tủ nhiều lần. Khi giao, shop đóng hộp giữ lạnh nên kem tới tay vẫn nguyên lạnh; nhận xong bạn cho vào ngăn đá ngay nhé.";
        } else if (has(q, "doi tra", "kem chay", "sai mon", "giao sai", "hong", "vo", "khieu nai", "hoan tien")) {
            reply = "Nếu kem bị chảy, giao sai món hoặc hư hỏng, bạn báo shop trong vòng 24 giờ kèm ảnh chụp, shop đổi món mới hoặc hoàn tiền cho bạn. Bạn nhắn ở trang Liên hệ, gọi hotline 0901 000 001 hoặc để lại góp ý trong tài khoản nhé.";
        } else if (has(q, "bao lau", "may ngay", "khi nao giao", "giao nhanh", "khu vuc", "giao toi", "co giao")) {
            reply = "Shop giao trong khu vực TP. Huế và vùng lân cận, kem đóng hộp giữ lạnh. Thời gian giao tùy khoảng cách và giờ bạn đặt trong khung 8h00 - 22h00; đặt xong shop xác nhận đơn rồi giao ngay lượt gần nhất. Phí giao " + money(data.utils.Constants.SHIPPING_FEE) + ", miễn phí đơn từ " + money(data.utils.Constants.FREE_SHIPPING_THRESHOLD) + " bạn nhé.";
        } else if (has(q, "diem tich luy", "tich diem", "dung diem", "diem thuong", "thanh vien")) {
            reply = "Đơn hoàn thành bạn được tích 1 điểm cho mỗi 10.000đ. Khi thanh toán, 1 điểm trừ được 1.000đ, tối đa 50% tiền hàng sau giảm giá; hủy đơn thì điểm được hoàn lại. Bạn xem số điểm và lịch sử điểm trong mục Tài khoản nhé.";
        } else if (has(q, "dang ky", "tao tai khoan", "dang nhap", "quen mat khau", "doi mat khau")) {
            reply = "Bạn bấm Đăng ký ở góc trên để tạo tài khoản bằng email, xong đăng nhập là đặt hàng, xem đơn và tích điểm được. Quên mật khẩu thì bấm Quên mật khẩu ở trang đăng nhập, nhập đúng email và số điện thoại đã đăng ký để đặt lại mật khẩu mới nhé.";
        } else if (has(q, "co bao nhieu loai", "bao nhieu san pham", "co nhung loai", "danh muc", "co vi gi", "menu")) {
            StringBuilder sb = new StringBuilder("Shop có các danh mục: ");
            boolean first = true;
            for (Category c : Database.getCategoryDao().findAll()) {
                if (!first) sb.append(", ");
                sb.append(c.getName());
                first = false;
            }
            products = Database.getProductDao().findBestSellers(4);
            reply = sb.append(". Đây là mấy vị bán chạy nhất để bạn bắt đầu: ").append(listText(products)).append(".").toString();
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
            boolean consult = has(q, "goi y", "tu van", "nen mua", "nen chon", "ngon", "an gi", "chon gi",
                    "thich", "muon an", "them", "vi nao", "loai nao", "kem gi", "the nao", "sao", "khong");
            if (!products.isEmpty()) {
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
                products = Database.getProductDao().findBestSellers(4);
                reply = "Câu này mình chưa chắc ý bạn lắm, nhưng mình gợi ý trước mấy vị đang bán chạy nhất ở shop nhé. Bạn cũng có thể hỏi mình kiểu: kem rẻ nhất là gì, kem dưới 50 nghìn, có mã giảm giá không, đơn hàng của tôi tới đâu. Cần gấp bạn gọi hotline 0901 000 001 nhé.";
            }
        }

        // AI tra loi tat ca cau hoi hop le, dua tren du kien that o tren;
        // AI loi/khong khoa thi giu nguyen cau tra loi SQL lam du phong.
        if (!q.isEmpty()) {
            String aiReply = askAi(message, reply, products, session);
            if (aiReply != null) {
                reply = aiReply;
            }
            rememberTurn(session, message, reply);
            if (!products.isEmpty()) {
                session.setAttribute("chat_last_product_id", products.get(0).getId());
                session.setAttribute("chat_last_product_name", products.get(0).getName());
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
                .append(",\"image\":\"").append(escapeJson(p.getImage())).append("\"")
                .append(",\"stock\":").append(p.getQuantity())
                .append(",\"inStock\":").append(p.isStatus() && p.getQuantity() > 0)
                .append("}");
        }
        json.append("],\"canBuy\":").append(!isAdmin);
        Object cc = session.getAttribute("cartCount");
        json.append(",\"cartCount\":").append(cc instanceof Integer ? cc : 0);
        json.append(",\"suggestions\":[");
        List<String> sugg = suggestionsFor(products, q);
        for (int i = 0; i < sugg.size(); i++) {
            if (i > 0) json.append(",");
            json.append("\"").append(escapeJson(sugg.get(i))).append("\"");
        }
        json.append("]}");
        try (PrintWriter out = response.getWriter()) {
            out.print(json.toString());
        }
    }
}
