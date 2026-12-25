<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<%@taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@taglib uri="jakarta.tags.functions" prefix="fn" %>
<section class="py-5">
  <div class="container-fluid">
    <h1 class="mb-4">Quản lý đơn hàng</h1>
    <input type="text" class="form-control mb-3" placeholder="Tìm đơn theo mã, khách hàng, trạng thái..." data-table-search="adminOrderTable"/>
    <table class="table table-bordered table-striped" id="adminOrderTable">
      <thead><tr><th>Mã đơn</th><th>Khách hàng</th><th>Điện thoại</th><th>Địa chỉ</th><th>Tổng tiền</th><th>Thanh toán</th><th>Ngày đặt</th><th>Trạng thái</th><th></th></tr></thead>
      <tbody>
      <c:forEach items="${lstOrder}" var="order">
        <tr>
          <td>#${order.id}</td><td>${fn:escapeXml(order.customer_name)}</td><td>${fn:escapeXml(order.phone)}</td><td>${fn:escapeXml(order.address)}</td>
          <td><fmt:formatNumber value="${order.total}" type="number"/> VNĐ</td>
          <td>${order.payment_method_label} / ${order.payment_status_label}<c:if test="${order.online_paid}"><br/><span class="badge bg-success">Đã xác nhận tự động</span></c:if></td>
          <td>${order.created_at}</td>
          <td>
            <form action="${pageContext.request.contextPath}/admin/orders" method="post" class="d-flex"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"/>
              <input type="hidden" name="id" value="${order.id}"/>
              <select name="status" class="form-select form-select-sm">
                <option ${order.status=='PENDING' ? 'selected' : ''}>PENDING</option>
                <option ${order.status=='CONFIRMED' ? 'selected' : ''}>CONFIRMED</option>
                <option ${order.status=='SHIPPING' ? 'selected' : ''}>SHIPPING</option>
                <option ${order.status=='COMPLETED' ? 'selected' : ''}>COMPLETED</option>
                <option ${order.status=='CANCELLED' ? 'selected' : ''}>CANCELLED</option>
              </select>
              <button type="submit" class="btn btn-sm btn-primary ms-2">Lưu</button>
            </form>
          </td>
          <td></td>
        </tr>
      </c:forEach>
      </tbody>
    </table>
  </div>
</section>
