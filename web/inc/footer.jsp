<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>

        <!-- Footer -->
        <footer class="text-center text-lg-start text-white" style="background-color: #1c2331">
          <section class="d-flex justify-content-between p-4" style="background-color: #e75480">
            <div class="me-5">
              <span>Kem Lạnh Shop - kem ngon giao nhanh, còn nguyên lạnh khi tới tay bạn</span>
            </div>
          </section>
          <section class="">
            <div class="container text-center text-md-start mt-5">
              <div class="row mt-3">
                <div class="col-md-3 col-lg-4 col-xl-3 mx-auto mb-4">
                  <h6 class="text-uppercase fw-bold">Kem Lạnh Shop</h6>
                  <hr class="mb-4 mt-0 d-inline-block mx-auto" style="width: 60px; background-color: #e75480; height: 2px"/>
                  <p>Cửa hàng mua bán kem lạnh trực tuyến: kem que, kem ốc quế, kem hộp, kem ly, combo kem cho gia đình và tiệc sinh nhật.</p>
                </div>
                <div class="col-md-2 col-lg-2 col-xl-2 mx-auto mb-4">
                  <h6 class="text-uppercase fw-bold">Sản phẩm</h6>
                  <hr class="mb-4 mt-0 d-inline-block mx-auto" style="width: 60px; background-color: #e75480; height: 2px"/>
                  <p><a href="home?id_category=1" class="text-white">Kem que</a></p>
                  <p><a href="home?id_category=2" class="text-white">Kem ốc quế</a></p>
                  <p><a href="home?id_category=3" class="text-white">Kem hộp</a></p>
                  <p><a href="home?id_category=10" class="text-white">Combo kem</a></p>
                </div>
                <div class="col-md-3 col-lg-2 col-xl-2 mx-auto mb-4">
                  <h6 class="text-uppercase fw-bold">Liên kết</h6>
                  <hr class="mb-4 mt-0 d-inline-block mx-auto" style="width: 60px; background-color: #e75480; height: 2px"/>
                  <p><a href="cart" class="text-white">Giỏ hàng</a></p>
                  <p><a href="orders" class="text-white">Đơn hàng của tôi</a></p>
                  <p><a href="about" class="text-white">Giới thiệu</a></p>
                  <p><a href="contact" class="text-white">Liên hệ - Góp ý</a></p>
                  <p><a href="faq" class="text-white">Câu hỏi thường gặp</a></p>
                  <p><a href="policy" class="text-white">Chính sách</a></p>
                  <p><a href="login" class="text-white">Đăng nhập</a></p>
                  <p><a href="register" class="text-white">Đăng ký</a></p>
                </div>
                <div class="col-md-4 col-lg-3 col-xl-3 mx-auto mb-md-0 mb-4">
                  <h6 class="text-uppercase fw-bold">Liên hệ</h6>
                  <hr class="mb-4 mt-0 d-inline-block mx-auto" style="width: 60px; background-color: #e75480; height: 2px"/>
                  <p>77 Nguyễn Huệ, TP. Huế</p>
                  <p><a href="mailto:hotro@kemlanh.vn" class="text-white">hotro@kemlanh.vn</a></p>
                  <p><a href="tel:0901000001" class="text-white">0901 000 001</a></p>
                  <p>Mở cửa: 8h00 - 22h00 hằng ngày</p>
                </div>
              </div>
            </div>
          </section>
          <div class="text-center p-3" style="background-color: rgba(0, 0, 0, 0.2)">
            © 2026 Kem Lạnh Shop
          </div>
        </footer>
        <!-- Footer -->
        <!-- Nut lien he nhanh + len dau trang -->
        <div class="quick-contact">
          <a href="tel:0901000001" class="quick-contact-btn qc-call" aria-label="Gọi hotline 0901 000 001" title="Gọi hotline">
            <svg width="22" height="22" viewBox="0 0 24 24" fill="white"><path d="M6.6 10.8c1.4 2.8 3.8 5.1 6.6 6.6l2.2-2.2c.3-.3.7-.4 1-.2 1.1.4 2.3.6 3.6.6.6 0 1 .4 1 1V20c0 .6-.4 1-1 1C10.6 21 3 13.4 3 4c0-.6.4-1 1-1h3.5c.6 0 1 .4 1 1 0 1.2.2 2.5.6 3.6.1.3 0 .7-.2 1l-2.3 2.2z"/></svg>
          </a>
          <a href="https://zalo.me/0901000001" target="_blank" rel="noopener" class="quick-contact-btn qc-zalo" aria-label="Chat Zalo với shop" title="Chat Zalo">Zalo</a>
        </div>
        <button id="backToTop" class="back-to-top" type="button" aria-label="Lên đầu trang" title="Lên đầu trang">
          <svg width="22" height="22" viewBox="0 0 24 24" fill="white"><path d="M12 4l-8 8h5v8h6v-8h5z"/></svg>
        </button>
        <!-- Chatbox ho tro khach hang -->
        <button id="chatToggle" class="chat-toggle" type="button" aria-label="Chat với shop">
          <svg width="26" height="26" viewBox="0 0 24 24" fill="white"><path d="M12 3C6.5 3 2 6.9 2 11.8c0 2.8 1.5 5.3 3.9 6.9-.2 1.2-.7 2.6-1.5 3.7 0 0 2.9-.1 5-1.4.8.2 1.7.3 2.6.3 5.5 0 10-3.9 10-8.8S17.5 3 12 3z"/></svg>
        </button>
        <div id="chatBox" class="chat-box">
          <div class="chat-header">Kem Lạnh Shop — hỗ trợ trực tuyến</div>
          <div id="chatMessages" class="chat-messages"></div>
          <div class="chat-quick">
            <button type="button" data-q="Phí ship bao nhiêu?">Phí ship</button>
            <button type="button" data-q="Shop thanh toán thế nào?">Thanh toán</button>
            <button type="button" data-q="Kem nào bán chạy nhất?">Kem bán chạy</button>
            <button type="button" data-q="Có mã giảm giá không?">Mã giảm giá</button>
            <button type="button" data-q="Đơn hàng của tôi tới đâu rồi?">Đơn của tôi</button>
            <button type="button" data-q="Kem sầu riêng giá bao nhiêu?">Giá sầu riêng</button>
            <button type="button" id="chatHumanBtn">Gặp nhân viên</button>
          </div>
          <form id="chatForm" class="chat-form">
            <input id="chatInput" type="text" placeholder="Nhập câu hỏi của bạn..." autocomplete="off"/>
            <button type="submit">Gửi</button>
          </form>
        </div>
        <script>window.CTX = '${pageContext.request.contextPath}';</script>
        <script src="${pageContext.request.contextPath}/assets/js/search.js?v=20261211"></script>
        <script src="${pageContext.request.contextPath}/assets/js/hover-video.js?v=20261211"></script>
        <script src="${pageContext.request.contextPath}/assets/js/chat.js?v=20261211"></script>
        <c:if test="${sessionScope.toast_msg != null}">
        <script>window.__toastMsg = ${sessionScope.toast_msg_json}; window.__toastOk = ${sessionScope.toast_ok};</script>
        <c:remove var="toast_msg" scope="session"/><c:remove var="toast_ok" scope="session"/><c:remove var="toast_msg_json" scope="session"/>
        </c:if>
        <script src="${pageContext.request.contextPath}/assets/js/ui.js?v=20261217"></script>
    </body>
</html>
