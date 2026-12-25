<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<%@taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<section class="py-5">
  <div class="container">
    <h1 class="mb-4">Đơn hàng của tôi</h1>
    <c:if test="${lstOrder.size() == 0}">
      <p>Bạn chưa có đơn hàng nào. <a href="home">Mua kem ngay</a></p>
    </c:if>
    <c:if test="${lstOrder.size() > 0}">
    <table class="table table-bordered">
      <thead><tr><th>Mã đơn</th><th>Ngày đặt</th><th>Tổng tiền</th><th>Trạng thái</th><th>Thanh toán</th><th></th></tr></thead>
      <tbody>
      <c:forEach items="${lstOrder}" var="order">
        <tr>
          <td>#${order.id}</td>
          <td>${order.created_at}</td>
          <td><fmt:formatNumber value="${order.total}" type="number"/> VNĐ</td>
          <td>${order.status_label}</td>
          <td>${order.payment_method_label} / ${order.payment_status_label}</td>
          <td>
            <a href="orders?id=${order.id}" class="btn btn-sm btn-primary">Chi tiết</a>
            <a href="orders?action=reorder&id=${order.id}" class="btn btn-sm btn-outline-success">Mua lại</a>
            <c:if test="${order.status == 'PENDING'}">
            <a href="orders?action=cancel&id=${order.id}" class="btn btn-sm btn-outline-danger" onclick="return confirm('Huỷ đơn hàng này? Số lượng kem sẽ được hoàn lại kho.')">Huỷ đơn</a>
            </c:if>
          </td>
        </tr>
      </c:forEach>
      </tbody>
    </table>
    </c:if>
  </div>
</section>
