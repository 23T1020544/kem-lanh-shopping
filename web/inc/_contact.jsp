<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<%@taglib uri="jakarta.tags.functions" prefix="fn" %>
<section class="py-5">
  <div class="container">
    <h1 class="mb-4">Liên hệ - Góp ý</h1>
    <div class="row">
      <div class="col-md-5">
        <div class="card p-4 mb-4">
          <h5>Thông tin cửa hàng</h5>
          <p class="mb-1">Địa chỉ: 77 Nguyễn Huệ, TP. Huế</p>
          <p class="mb-1">Hotline: 0901 000 001</p>
          <p class="mb-1">Email: hotro@kemlanh.vn</p>
          <p class="mb-3">Mở cửa: 8h00 - 22h00 hằng ngày</p>
          <div class="d-flex flex-wrap gap-2">
            <a href="tel:0901000001" class="btn btn-success btn-sm">Gọi hotline</a>
            <a href="https://zalo.me/0901000001" target="_blank" rel="noopener" class="btn btn-info btn-sm text-white">Chat Zalo</a>
            <a href="mailto:hotro@kemlanh.vn" class="btn btn-outline-secondary btn-sm">Gửi email</a>
            <a href="faq" class="btn btn-outline-primary btn-sm">Câu hỏi thường gặp</a>
          </div>
        </div>
        <div class="card p-4">
          <h5>Đặt số lượng lớn</h5>
          <p class="mb-0">Quý khách cần đặt kem cho tiệc, sự kiện hoặc công ty, cứ để lại lời nhắn bên cạnh, shop sẽ liên hệ báo giá ưu đãi.</p>
        </div>
      </div>
      <div class="col-md-7">
        <c:if test="${msg_contact != null}">
        <div class="alert alert-success">${fn:escapeXml(msg_contact)}</div>
        </c:if>
        <c:if test="${error_contact != null}">
        <div class="alert alert-danger">${fn:escapeXml(error_contact)}</div>
        </c:if>
        <form action="contact" method="post"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"/>
          <div class="row">
            <div class="col-md-6 mb-3">
              <label class="form-label">Loại nội dung *</label>
              <select name="type" id="contactType" class="form-select" required>
                <option value="GOP_Y">Góp ý</option>
                <option value="KHIEU_NAI">Khiếu nại</option>
                <option value="DON_HANG">Hỏi về đơn hàng</option>
                <option value="KHAC" selected>Khác</option>
              </select>
            </div>
            <div class="col-md-6 mb-3" id="orderIdWrap" style="display:none">
              <label class="form-label">Mã đơn hàng (nếu có)</label>
              <input type="number" name="id_order" min="1" class="form-control" placeholder="Ví dụ: 12"/>
            </div>
          </div>
          <div class="mb-3">
            <label class="form-label">Họ tên *</label>
            <input type="text" name="name" value="${fn:escapeXml(user != null ? user.name : '')}" required minlength="2" class="form-control"/>
          </div>
          <div class="mb-3">
            <label class="form-label">Email *</label>
            <input type="email" name="email" value="${fn:escapeXml(user != null ? user.email : '')}" required class="form-control"/>
          </div>
          <div class="mb-3">
            <label class="form-label">Số điện thoại</label>
            <input type="tel" name="phone" value="${fn:escapeXml(user != null ? user.phone : '')}" pattern="0[0-9]{9}" title="Số điện thoại gồm 10 chữ số, bắt đầu bằng 0" class="form-control"/>
          </div>
          <div class="mb-3">
            <label class="form-label">Nội dung *</label>
            <textarea name="message" required minlength="10" rows="5" class="form-control" placeholder="Bạn cần shop hỗ trợ gì?"></textarea>
          </div>
          <button type="submit" class="btn btn-primary btn-lg">Gửi góp ý</button>
          <c:if test="${user != null}">
          <p class="text-muted mt-2 mb-0">Bạn đang đăng nhập nên góp ý sẽ được lưu vào <a href="profile">Tài khoản của tôi</a> để theo dõi trạng thái xử lý.</p>
          </c:if>
        </form>
      </div>
    </div>
  </div>
</section>
<script>
  (function () {
    var sel = document.getElementById('contactType');
    var wrap = document.getElementById('orderIdWrap');
    function toggle() {
      wrap.style.display = (sel.value === 'KHIEU_NAI' || sel.value === 'DON_HANG') ? '' : 'none';
    }
    sel.addEventListener('change', toggle);
    toggle();
  })();
</script>
