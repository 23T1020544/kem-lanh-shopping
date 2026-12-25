<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<%@taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<section class="py-5">
  <div class="container">
    <div class="row justify-content-center">
      <div class="col-md-8">
        <h1 class="mb-4" style="color:#a50064">Thanh toán bằng ví MoMo (giả lập)</h1>
        <div class="alert alert-info">Đây là chức năng thanh toán MoMo giả lập phục vụ học tập, không chuyển tiền thật.</div>
        <table class="table table-bordered">
          <tr><th>Ví MoMo</th><td>Kem Lạnh Shop</td></tr>
          <tr><th>Số điện thoại</th><td>0901 000 001</td></tr>
          <tr><th>Chủ tài khoản</th><td>KEM LANH SHOP</td></tr>
          <tr><th>Số tiền</th><td class="fw-bold" style="color:#a50064"><fmt:formatNumber value="${order.total}" type="number"/> VNĐ</td></tr>
          <tr><th>Nội dung chuyển tiền</th><td><strong>KEMLANH ${order.id}</strong></td></tr>
          <tr><th>Mã đơn hàng</th><td>#${order.id}</td></tr>
          <tr><th>Trạng thái thanh toán</th><td>${order.payment_status_label}</td></tr>
        </table>
        <div class="text-center my-4">
          <img src="${pageContext.request.contextPath}/qr-code?id=${order.id}&type=momo" alt="Mã QR MoMo" width="260" height="260" class="border rounded p-2 bg-white"/>
          <p class="text-muted mt-2">Quét mã QR bằng ứng dụng MoMo: app sẽ mở màn hình chuyển tiền đã điền sẵn số tiền và nội dung đúng theo đơn hàng này. Nếu app không tự điền, bạn chuyển thủ công tới số 0901 000 001 với nội dung <strong>KEMLANH ${order.id}</strong>.</p>
        </div>
        <form action="momo" method="post"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"/>
          <input type="hidden" name="id" value="${order.id}"/>
          <button type="submit" class="btn btn-lg text-white" style="background-color:#a50064">Tôi đã thanh toán MoMo</button>
          <p class="text-muted mt-2">Bấm xác nhận xong, đơn sẽ tự chuyển Đã thanh toán và Đã xác nhận, không cần chờ shop duyệt thủ công.</p>
          <a href="orders" class="btn btn-outline-secondary btn-lg">Để sau, xem đơn hàng</a>
        </form>
      </div>
    </div>
  </div>
</section>
