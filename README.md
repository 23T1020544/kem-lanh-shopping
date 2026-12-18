# Kem Lạnh Shopping — Website mua bán kem lạnh

Project Java Web (JSP / Servlet / MySQL) làm theo đúng cấu trúc project mẫu `shopping`:
Model – DAO (interface) – Impl – Servlet Controller – JSP View (JSTL/EL, Bootstrap 5).

- IDE: Apache NetBeans IDE 29
- Java: 21
- Server: Tomcat 10 (Jakarta EE 10, dùng `jakarta.servlet`, JSTL `jakarta.tags`)
- Database: MySQL chạy bằng XAMPP

## Cách chạy

1. Mở **XAMPP Control Panel**, Start **MySQL** (và Apache nếu muốn dùng phpMyAdmin).
2. Vào **phpMyAdmin** (`http://localhost/phpmyadmin`), chọn tab **Import**, chọn file
   `database.sql` ở thư mục gốc của project rồi bấm **Go**.
   File này tự tạo database `kem_lanh_shopping` cùng toàn bộ bảng và dữ liệu mẫu
   (10 danh mục, 80 sản phẩm kem, 32 người dùng, 44 đơn hàng).
3. Mở **NetBeans IDE 29** → File → Open Project → chọn thư mục `kem_lanh_shopping`.
4. Kiểm tra kết nối DB trong `src/java/data/utils/Constants.java`:
   - `DB_URL = jdbc:mysql://localhost:3306/kem_lanh_shopping`
   - `USER = root`, `PASS = ""` (nếu MySQL của bạn có mật khẩu thì sửa lại `PASS`).
5. Chuột phải vào project → **Run** (chọn Tomcat 10). Trình duyệt mở tại:
   `http://localhost:8080/kem_lanh_shopping/` → tự chuyển tới trang chủ `home`.

> Lưu ý thư viện: project tham chiếu 3 file jar giống project mẫu
> (`jakarta.servlet.jsp.jstl-3.0.1.jar`, `jakarta.servlet.jsp.jstl-api-3.0.1.jar`,
> `mysql-connector-j-8.4.0.jar`) trong `nbproject/project.properties`.
> Nếu NetBeans báo thiếu thư viện, trỏ lại đường dẫn tới thư mục jar trên máy của bạn.

## Tài khoản mẫu

Project có sẵn tài khoản admin và khách hàng mẫu trong `database.sql` để chạy thử ở máy
cá nhân. Mật khẩu mẫu không ghi ở đây vì repo này công khai — khi deploy online, hãy đổi
mật khẩu của các tài khoản admin ngay sau lần đăng nhập đầu tiên (trang Hồ sơ cá nhân).

Đăng nhập bằng **email hoặc số điện thoại** đều được. Admin đăng nhập sẽ vào thẳng `/admin`,
khách hàng vào trang chủ.

## Chức năng

**Phía khách hàng**
- Trang chủ: xem kem theo 10 danh mục, tìm kiếm theo tên (ô tìm ở navbar có gợi ý ngay khi gõ), mục Sản phẩm bán chạy nhất
- Lọc sản phẩm theo khoảng giá, sắp xếp (giá tăng/giảm, bán chạy, mới nhất), phân trang 12 sản phẩm/trang
- Xem chi tiết sản phẩm: video cận cảnh riêng của từng sản phẩm khi đưa chuột vào ảnh, tên nguyên liệu của sản phẩm, sản phẩm cùng loại, đánh giá sao
- Đánh giá sản phẩm: chỉ khách đã mua và nhận hàng thành công (đơn COMPLETED) mới được đánh giá, mỗi khách 1 lần/sản phẩm
- Sản phẩm yêu thích (wishlist): lưu theo tài khoản, xem ở mục Yêu thích trên navbar
- Chatbox hỗ trợ ở góc phải dưới: hỏi đáp bằng dữ liệu thật trong database (tra giá sản phẩm theo vị kem, kem bán chạy nhất, mã giảm giá đang hiệu lực, trạng thái đơn hàng của chính khách đang đăng nhập) kèm thẻ sản phẩm bấm vào xem chi tiết
- Quên mật khẩu (xác minh bằng email + số điện thoại đã đăng ký) và đổi mật khẩu trong trang tài khoản
- Trang tài khoản cá nhân: sửa họ tên, số điện thoại, lưu địa chỉ giao hàng mặc định (tự điền khi thanh toán)
- Trang tĩnh: Giới thiệu, Liên hệ (tin nhắn lưu vào database, admin đọc được), Chính sách giao hàng/đổi trả/thanh toán
- In hóa đơn cho từng đơn hàng (trang in riêng, lưu PDF được) và thanh tiến trình trạng thái đơn ở trang chi tiết đơn hàng
- Trang lỗi 404/500 riêng của shop
- Admin quản lý thêm: người dùng (khóa/mở khóa tài khoản), danh mục (thêm/sửa/xóa), tin nhắn liên hệ, xuất báo cáo đơn hàng ra file CSV mở bằng Excel
- Giỏ hàng (lưu trong Session): thêm / tăng giảm số lượng / xóa / xóa toàn bộ, phí giao hàng 25.000đ, miễn phí cho đơn từ 300.000đ, đếm số lượng trên navbar
- Mã giảm giá khi thanh toán: `KEM10` giảm 10% (đơn từ 100.000đ, giảm tối đa 50.000đ), `KEM20` giảm 20% (đơn từ 300.000đ, giảm tối đa 100.000đ), `KEMNGON` giảm 15% (đơn từ 200.000đ)
- Tự huỷ đơn khi đơn còn PENDING (tồn kho được hoàn lại), nút Mua lại ở lịch sử đơn hàng
- Đăng ký (kiểm tra trùng email/số điện thoại, định dạng, mật khẩu ≥ 6 ký tự) / Đăng nhập / Đăng xuất
- Đặt hàng + thanh toán:
  - **COD**: thanh toán khi nhận hàng
  - **Chuyển khoản giả lập**: hiện trang thông tin ngân hàng (Vietcombank, số tài khoản,
    nội dung chuyển khoản là mã đơn) kèm mã QR VietQR, bấm **“Tôi đã chuyển khoản”** thì đơn chuyển
    trạng thái thanh toán `PAID`
  - **Ví MoMo giả lập**: hiện trang thông tin ví MoMo của shop (số điện thoại, số tiền,
    nội dung là mã đơn) kèm mã QR MoMo, bấm **“Tôi đã thanh toán MoMo”** thì đơn chuyển
    trạng thái thanh toán `PAID`
- Lịch sử đơn hàng của mình và chi tiết từng đơn

**Phía admin** (`/admin`, chỉ tài khoản role = admin)
- Dashboard: tổng số sản phẩm / danh mục / người dùng / đơn hàng, doanh thu hôm nay và tháng này, biểu đồ doanh thu 7 ngày, số đơn theo từng trạng thái, top 5 bán chạy, cảnh báo sản phẩm sắp hết hàng (tồn kho ≤ 5), đơn hàng gần đây
- Quản lý sản phẩm: thêm (form Nhập), sửa, xóa
- Quản lý đơn hàng: đổi trạng thái đơn (PENDING → CONFIRMED → SHIPPING → COMPLETED / CANCELLED)
- Quản lý mã giảm giá: thêm mã (% giảm, đơn tối thiểu, giảm tối đa, hạn dùng), bật/tắt, xóa

**Kỹ thuật**
- Mọi truy vấn SQL đều dùng `PreparedStatement` (chống SQL Injection)
- Mật khẩu được mã hoá bằng BCrypt (thư viện jBCrypt trong `WEB-INF/lib`), đăng nhập kiểm tra bằng `checkpw`
- Validation 2 lớp: HTML5 + `web/assets/js/validation.js` ở client, kiểm tra lại ở Servlet ở server
- Đặt hàng dùng transaction: tạo đơn + chi tiết đơn + trừ tồn kho, lỗi thì rollback

## Cấu trúc project

```
kem_lanh_shopping/
├── database.sql            <- 1 file SQL duy nhất: tạo DB + dữ liệu mẫu lớn
├── README.md
├── nbproject/              <- cấu hình NetBeans (copy từ project mẫu)
├── src/java/
│   ├── controller/         <- HomeServlet, LoginServlet, RegisterServlet, CartServlet,
│   │                          CheckoutServlet, BankTransferServlet, OrderHistoryServlet,
│   │                          AdminServlet, AdminProductServlet, AdminOrderServlet, ...
│   ├── model/              <- Category, Product, User, Order, OrderDetail, CartItem
│   └── data/
│       ├── dao/            <- CategoryDao, ProductDao, UserDao, OrderDao, Database (factory)
│       ├── impl/           <- CategoryImpl, ProductImpl, UserImpl, OrderImpl
│       ├── driver/         <- MySQLDriver
│       └── utils/          <- Constants, API
└── web/
    ├── index.html          <- tự chuyển hướng tới /home
    ├── META-INF/context.xml
    ├── assets/
    │   ├── css/ , js/      <- Bootstrap 5 + validation.js
    │   ├── icon/           <- icon giao diện
    │   └── images/         <- ảnh kem thật (kem-que-1.jpg, kem-oc-que-1.jpg, ...)
    ├── inc/                <- header, navbar, jumbotron, body, footer,
    │                          _login, _register, _cart, _checkout, ... và các file admin
    └── views/              <- mỗi file chỉ gồm vài dòng <jsp:include> tới inc/
        ├── home.jsp, login.jsp, register.jsp, product-detail.jsp, cart.jsp,
        ├── checkout.jsp, bank-transfer.jsp, checkout-success.jsp,
        ├── order-history.jsp, order-detail.jsp
        └── admin/          <- dashboard.jsp, products.jsp, product-form.jsp, orders.jsp
```

## Ghi chú

- Mật khẩu người dùng lưu dạng văn bản thuần giống project mẫu (phục vụ học tập,
  không dùng cho hệ thống thật).
- Ảnh sản phẩm là ảnh thật tải từ Unsplash (nguồn ảnh miễn phí), lưu trong
  `web/assets/images/` nên chạy offline vẫn hiển thị.

## Bật AI Gemini cho chatbox (tùy chọn)

Đặt biến môi trường `GEMINI_API_KEY` (khóa Gemini miễn phí từ Google AI
Studio) trong Render > Environment để chatbox dùng AI. Không đặt khóa thì
chatbox vẫn trả lời bằng dữ liệu database. Không commit khóa vào repo.
