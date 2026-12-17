<%@page contentType="text/html" pageEncoding="UTF-8"%>

        <!-- Banner truot 3 anh -->
        <div id="bannerCarousel" class="carousel slide" data-bs-ride="carousel" data-bs-interval="5000">
          <div class="carousel-indicators">
            <button type="button" data-bs-target="#bannerCarousel" data-bs-slide-to="0" class="active" aria-current="true" aria-label="Banner 1"></button>
            <button type="button" data-bs-target="#bannerCarousel" data-bs-slide-to="1" aria-label="Banner 2"></button>
            <button type="button" data-bs-target="#bannerCarousel" data-bs-slide-to="2" aria-label="Banner 3"></button>
          </div>
          <div class="carousel-inner">
            <div class="carousel-item active">
              <div class="text-white py-5" style="background: linear-gradient(90deg, rgba(30,8,18,0.62) 0%, rgba(30,8,18,0.35) 45%, rgba(30,8,18,0.08) 100%), url('${pageContext.request.contextPath}/assets/images/banner.jpg?v=2') center/cover;">
                <div class="container py-5">
                  <h1>Kem Lạnh Shop<br/>Ngon mát mỗi ngày</h1>
                  <p>Kem que, kem ốc quế, kem hộp, combo kem - giao nhanh còn nguyên lạnh</p>
                  <a href="#products" class="btn btn-light shadow-0">Mua kem ngay</a>
                  <a href="home?id_category=10" class="btn btn-outline-light">Xem combo kem</a>
                </div>
              </div>
            </div>
            <div class="carousel-item">
              <div class="text-white py-5" style="background: linear-gradient(90deg, rgba(30,8,18,0.62) 0%, rgba(30,8,18,0.35) 45%, rgba(30,8,18,0.08) 100%), url('${pageContext.request.contextPath}/assets/images/banner-2.jpg') center/cover;">
                <div class="container py-5">
                  <h1>Kem gelato tươi<br/>Làm mới mỗi ngày</h1>
                  <p>Nguyên liệu chọn lọc, vị béo mịn tự nhiên, bảo quản chuẩn -18 độ C</p>
                  <a href="#products" class="btn btn-light shadow-0">Khám phá ngay</a>
                  <a href="home?id_category=3" class="btn btn-outline-light">Xem kem hộp</a>
                </div>
              </div>
            </div>
            <div class="carousel-item">
              <div class="text-white py-5" style="background: linear-gradient(90deg, rgba(30,8,18,0.62) 0%, rgba(30,8,18,0.35) 45%, rgba(30,8,18,0.08) 100%), url('${pageContext.request.contextPath}/assets/images/banner-3.jpg') center/cover;">
                <div class="container py-5">
                  <h1>Tích điểm thành viên<br/>Đổi điểm trừ tiền</h1>
                  <p>Đơn hoàn thành cộng 1 điểm mỗi 10.000đ, dùng điểm trừ tới 50% tiền hàng</p>
                  <a href="register" class="btn btn-light shadow-0">Đăng ký thành viên</a>
                  <a href="profile" class="btn btn-outline-light">Xem điểm của tôi</a>
                </div>
              </div>
            </div>
          </div>
          <button class="carousel-control-prev" type="button" data-bs-target="#bannerCarousel" data-bs-slide="prev">
            <span class="carousel-control-prev-icon" aria-hidden="true"></span>
            <span class="visually-hidden">Trước</span>
          </button>
          <button class="carousel-control-next" type="button" data-bs-target="#bannerCarousel" data-bs-slide="next">
            <span class="carousel-control-next-icon" aria-hidden="true"></span>
            <span class="visually-hidden">Tiếp</span>
          </button>
        </div>
        <!-- /Banner truot -->
