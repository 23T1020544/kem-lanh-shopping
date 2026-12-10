<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<%@taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<section class="py-5">
  <div class="container">
    <h1 class="mb-4">Chi tiết đơn hàng #${order.id}</h1>
    <p>Người nhận: <strong>${order.customer_name}</strong> - ${order.phone}</p>
    <p>Địa chỉ: ${order.address}</p>
    <p>Ngày đặt: ${order.created_at} - Trạng thái: <strong>${order.status}</strong></p>
    <p>Thanh toán: ${order.payment_method} / ${order.payment_status}</p>
    <c:choose>
      <c:when test="${order.status == 'CANCELLED'}">
        <div class="alert alert-danger">Đơn hàng này đã bị hủy.</div>
      </c:when>
      <c:otherwise>
        <c:set var="step" value="${order.status == 'PENDING' ? 1 : order.status == 'CONFIRMED' ? 2 : order.status == 'SHIPPING' ? 3 : 4}"/>
        <div class="card p-3 mb-4">
          <div class="progress mb-2" style="height:10px">
            <div class="progress-bar" role="progressbar" style="width:${(step - 1) * 33.34}%;background-color:#d6336c"></div>
          </div>
          <div class="d-flex justify-content-between text-center">
            <div style="flex:1" class="${step >= 1 ? 'fw-bold' : 'text-muted'}">1. Chờ xác nhận</div>
            <div style="flex:1" class="${step >= 2 ? 'fw-bold' : 'text-muted'}">2. Đã xác nhận</div>
            <div style="flex:1" class="${step >= 3 ? 'fw-bold' : 'text-muted'}">3. Đang giao</div>
            <div style="flex:1" class="${step >= 4 ? 'fw-bold' : 'text-muted'}">4. Hoàn thành</div>
          </div>
        </div>
      </c:otherwise>
    </c:choose>
    <table class="table table-bordered">
      <thead><tr><th>Sản phẩm</th><th>Giá</th><th>Số lượng</th><th>Thành tiền</th></tr></thead>
      <tbody>
      <c:forEach items="${lstDetail}" var="d">
        <tr><td>${d.product_name}</td>
            <td><fmt:formatNumber value="${d.price}" type="number"/> VNĐ</td>
            <td>${d.quantity}</td>
            <td><fmt:formatNumber value="${d.subtotal}" type="number"/> VNĐ</td></tr>
      </c:forEach>
      </tbody>
    </table>
    <h4 class="text-end">Tổng cộng: <span class="text-danger"><fmt:formatNumber value="${order.total}" type="number"/> VNĐ</span></h4>
    <a href="invoice?id=${order.id}" class="btn btn-primary">In hóa đơn</a>
    <a href="orders" class="btn btn-outline-secondary">Quay lại danh sách đơn</a>
  </div>
</section>
