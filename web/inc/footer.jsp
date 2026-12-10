<%@page contentType="text/html" pageEncoding="UTF-8"%>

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
                  <p><a href="contact" class="text-white">Liên hệ</a></p>
                  <p><a href="policy" class="text-white">Chính sách</a></p>
                  <p><a href="login" class="text-white">Đăng nhập</a></p>
                  <p><a href="register" class="text-white">Đăng ký</a></p>
                </div>
                <div class="col-md-4 col-lg-3 col-xl-3 mx-auto mb-md-0 mb-4">
                  <h6 class="text-uppercase fw-bold">Liên hệ</h6>
                  <hr class="mb-4 mt-0 d-inline-block mx-auto" style="width: 60px; background-color: #e75480; height: 2px"/>
                  <p>77 Nguyễn Huệ, TP. Huế</p>
                  <p>hotro@kemlanh.vn</p>
                  <p>0901 000 001</p>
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
          </div>
          <form id="chatForm" class="chat-form">
            <input id="chatInput" type="text" placeholder="Nhập câu hỏi của bạn..." autocomplete="off"/>
            <button type="submit">Gửi</button>
          </form>
        </div>
        <script>window.CTX = '${pageContext.request.contextPath}';</script>
        <script src="${pageContext.request.contextPath}/assets/js/search.js"></script>
        <script src="${pageContext.request.contextPath}/assets/js/hover-video.js"></script>
        <script src="${pageContext.request.contextPath}/assets/js/chat.js"></script>
    </body>
</html>
