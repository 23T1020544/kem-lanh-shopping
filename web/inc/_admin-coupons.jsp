<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<%@taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<section class="py-5">
  <div class="container">
    <h1 class="mb-4">Quản lý mã giảm giá</h1>
    <div class="card p-3 mb-4">
      <h5>Thêm mã mới</h5>
      <form action="coupons" method="post" class="row g-2">
        <div class="col-md-2"><input type="text" name="code" class="form-control" placeholder="Mã, vd KEM30" required maxlength="20"/></div>
        <div class="col-md-2"><input type="number" name="percent" class="form-control" placeholder="% giảm" min="1" max="90" required/></div>
        <div class="col-md-2"><input type="number" name="min_subtotal" class="form-control" placeholder="Đơn tối thiểu" min="0" step="1000" value="0" required/></div>
        <div class="col-md-2"><input type="number" name="max_discount" class="form-control" placeholder="Giảm tối đa (0 = không giới hạn)" min="0" step="1000" value="0" required/></div>
        <div class="col-md-2"><input type="date" name="expiry_date" class="form-control"/></div>
        <div class="col-md-2"><button type="submit" class="btn btn-primary w-100">Thêm mã</button></div>
      </form>
    </div>
    <table class="table table-bordered align-middle">
      <thead><tr><th>Mã</th><th>% giảm</th><th>Đơn tối thiểu</th><th>Giảm tối đa</th><th>Hạn dùng</th><th>Trạng thái</th><th></th></tr></thead>
      <tbody>
      <c:forEach items="${lstCoupon}" var="cp">
        <tr>
          <td><strong>${cp.code}</strong></td>
          <td>${cp.percent}%</td>
          <td><fmt:formatNumber value="${cp.min_subtotal}" type="number"/> VNĐ</td>
          <td><c:if test="${cp.max_discount > 0}"><fmt:formatNumber value="${cp.max_discount}" type="number"/> VNĐ</c:if><c:if test="${cp.max_discount == 0}">Không giới hạn</c:if></td>
          <td>${cp.expiry_date == null ? 'Không hạn' : cp.expiry_date}</td>
          <td>${cp.status ? 'Đang bật' : 'Đã tắt'}</td>
          <td>
            <a href="coupons?action=toggle&id=${cp.id}&status=${cp.status ? 0 : 1}" class="btn btn-sm btn-outline-secondary">${cp.status ? 'Tắt' : 'Bật'}</a>
            <a href="coupons?action=delete&id=${cp.id}" class="btn btn-sm btn-danger" onclick="return confirm('Xoá mã này?')">Xoá</a>
          </td>
        </tr>
      </c:forEach>
      </tbody>
    </table>
  </div>
</section>
