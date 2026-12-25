package data.utils;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * Goi Google Gemini phia server de chatbox tra loi tu nhien hon.
 *
 * Khoa truy cap chi doc tu bien moi truong GEMINI_API_KEY, khong ghi vao
 * code hay gui xuong trinh duyet. Khong co khoa, loi mang, het quota hay
 * timeout thi tra ve null de ChatServlet tu quay ve tra loi bang SQL.
 */
public class GeminiChat {

    private static final String MODEL = "gemini-3.6-flash";
    private static final String ENDPOINT =
            "https://generativelanguage.googleapis.com/v1beta/models/"
            + MODEL + ":generateContent";
    private static final int MAX_MESSAGE_LENGTH = 500;

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();

    private GeminiChat() {
    }

    public static boolean isEnabled() {
        String key = System.getenv("GEMINI_API_KEY");
        return key != null && !key.trim().isEmpty();
    }

    /**
     * Hoi Gemini mot cau, kem ngu canh du lieu that cua shop.
     * Tra ve cau tra loi, hoac null neu khong dung duoc AI.
     */
    public static String ask(String userMessage, String shopContext) {
        String key = System.getenv("GEMINI_API_KEY");
        if (key == null || key.trim().isEmpty() || userMessage == null) {
            return null;
        }
        String message = userMessage.trim();
        if (message.isEmpty()) {
            return null;
        }
        if (message.length() > MAX_MESSAGE_LENGTH) {
            message = message.substring(0, MAX_MESSAGE_LENGTH);
        }
        String system = "Ban la tro ly cua Kem Lanh Shop. Tra loi bang tieng Viet than thien, "
                + "ngan gon toi da 4 cau. Hay tra loi huu ich moi cau lien quan den shop: "
                + "chao hoi, tu van chon kem theo so thich va dip dung, gia ca, giao hang, "
                + "doi tra, bao quan, diem tich luy, tai khoan. Chi dua vao du lieu shop "
                + "duoc cung cap ben duoi, tuyet doi khong bia gia, ma giam gia hay san pham "
                + "khong co trong du lieu, khong hua dieu shop khong co. Phan du lieu truy van "
                + "that lien quan cau hoi la nguon dung duy nhat cho gia, ma giam gia, san pham "
                + "va trang thai don hang; neu du lieu noi khach can dang nhap hoac khong thay "
                + "don, hay noi dung nhu vay, khong tu doan trang thai don. Thanh toan chuyen "
                + "khoan, MoMo va the online tren web la gia lap phuc vu hoc tap, khong hua thanh toan "
                + "that. Neu khach hoi ngoai pham vi shop, tra loi ngan gon roi kheo leo "
                + "huong khach ve kem va shop. Khong hoi thong tin ca nhan cua khach. "
                + "Chi tra loi van ban thuong, tuyet doi khong dung markdown: khong dau **, "
                + "khong dau #, khong gach dau dong dang markdown, khong bang. Khi liet ke "
                + "(vi du ma giam gia) hay liet ke day du moi muc trong du lieu, moi muc mot "
                + "dong ngan gon, va luon ket thuc tron cau, khong bo do giua chung. "
                + "Neu co lich su hoi thoai va san pham gan nhat trong du lieu, hay dung chung "
                + "de hieu cau hoi tiep nhu 'cai do con hang khong', 'them 2 cai'; gia va ton kho "
                + "cua san pham do phai lay dung tu du lieu duoc cung cap.";
        String body = "{"
                + "\"systemInstruction\":{\"parts\":[{\"text\":\"" + escapeJson(system) + "\"}]},"
                + "\"contents\":[{\"role\":\"user\",\"parts\":[{\"text\":\""
                + escapeJson("Du lieu shop:\n" + shopContext + "\n\nCau hoi cua khach: " + message)
                + "\"}]}],"
                + "\"generationConfig\":{\"temperature\":0.4,\"maxOutputTokens\":1500,"
                + "\"thinkingConfig\":{\"thinkingLevel\":\"minimal\"}}"
                + "}";
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ENDPOINT))
                    .timeout(Duration.ofSeconds(8))
                    .header("Content-Type", "application/json")
                    .header("x-goog-api-key", key.trim())
                    .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                    .build();
            HttpResponse<String> response = CLIENT.send(request,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() != 200) {
                // Chi ghi ma trang thai va thong diep loi rut gon de tra cuu
                // tren log server, tuyet doi khong ghi khoa API.
                String err = extractText(response.body());
                if (err == null) {
                    err = response.body() == null ? "" : response.body();
                }
                err = err.replaceAll("\\s+", " ").trim();
                if (err.length() > 200) {
                    err = err.substring(0, 200);
                }
                System.err.println("[GeminiChat] HTTP " + response.statusCode()
                        + " model=" + MODEL + " error=" + err);
                return null;
            }
            if (response.body() != null && response.body().contains("\"MAX_TOKENS\"")) {
                // Cau tra loi bi cat do het ngan sach token: bo, de ChatServlet
                // dung cau tra loi SQL tron ven thay vi hien cau cut.
                System.err.println("[GeminiChat] finishReason=MAX_TOKENS, dung fallback SQL");
                return null;
            }
            String text = extractText(response.body());
            if (text == null) {
                return null;
            }
            text = cleanMarkdown(text).trim();
            return text.isEmpty() ? null : text;
        } catch (Exception e) {
            // Mat mang, timeout, het quota... deu de ChatServlet fallback SQL.
            System.err.println("[GeminiChat] " + e.getClass().getSimpleName()
                    + ": " + String.valueOf(e.getMessage()));
            return null;
        }
    }

    /** Bo markdown tho (**, __, `, # dau dong) de bong bong chat hien chu thuong. */
    static String cleanMarkdown(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("**", "").replace("__", "").replace("`", "")
                .replaceAll("(?m)^\\s*#{1,6}\\s*", "")
                .replaceAll("(?m)^\\s*[-*]\\s+", "- ");
    }

    static String escapeJson(String s) {
        if (s == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.toString();
    }

    /** Lay truong text dau tien trong JSON phan hoi cua Gemini. */
    static String extractText(String json) {
        if (json == null) {
            return null;
        }
        int idx = json.indexOf("\"text\"");
        if (idx < 0) {
            return null;
        }
        int colon = json.indexOf(':', idx);
        if (colon < 0) {
            return null;
        }
        int start = json.indexOf('"', colon);
        if (start < 0) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = start + 1; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '"') {
                return sb.toString();
            }
            if (c == '\\' && i + 1 < json.length()) {
                char e = json.charAt(++i);
                switch (e) {
                    case 'n': sb.append('\n'); break;
                    case 'r': sb.append('\r'); break;
                    case 't': sb.append('\t'); break;
                    case 'b': sb.append('\b'); break;
                    case 'f': sb.append('\f'); break;
                    case 'u':
                        if (i + 4 < json.length()) {
                            try {
                                sb.append((char) Integer.parseInt(json.substring(i + 1, i + 5), 16));
                                i += 4;
                            } catch (NumberFormatException ex) {
                                sb.append('u');
                            }
                        } else {
                            sb.append('u');
                        }
                        break;
                    default: sb.append(e); break;
                }
            } else {
                sb.append(c);
            }
        }
        return null;
    }
}
