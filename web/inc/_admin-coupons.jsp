<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<%@taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@taglib uri="jakarta.tags.functions" prefix="fn" %>
<section class="py-5">
  <div class="container">
    <h1 class="mb-4">Quản lý mã giảm giá</h1>
    <c:if test="${sessionScope.msg_coupon != null}">
    <div class="alert ${sessionScope.msg_coupon_ok ? 'alert-success' : 'alert-danger'}">${fn:escapeXml(sessionScope.msg_coupon)}</div>
    <c:remove var="msg_coupon" scope="session"/><c:remove var="msg_coupon_ok" scope="session"/>
    </c:if>
    <div class="card p-3 mb-4">
      <h5>Thêm mã mới</h5>
      <form action="coupons" method="post" class="row g-2"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"/>
        <div class="col-md-2"><input type="text" name="code" class="form-control" placeholder="Mã, vd KEM30" required maxlength="20"/></div>
        <div class="col-md-2"><input type="number" name="percent" class="form-control" placeholder="% giảm" min="1" max="90" required/></div>
        <div class="col-md-2"><input type="number" name="min_subtotal" class="form-control" placeholder="Đơn tối thiểu, vd 100000" min="0" step="1000" value="0" required/></div>
        <div class="col-md-2"><input type="number" name="max_discount" class="form-control" placeholder="Giảm tối đa, vd 50000 (0 = không giới hạn)" min="0" step="1000" value="0" required/></div>
        <div class="col-md-2"><input type="date" name="expiry_date" class="form-control" title="Hạn dùng"/></div>
        <div class="col-md-2"><input type="number" name="usage_limit" class="form-control" placeholder="Giới hạn lượt dùng (0 = không giới hạn)" min="0" value="0" required/></div>
        <div class="col-md-2"><button type="submit" class="btn btn-primary w-100">Thêm mã</button></div>
      </form>
    </div>
    <input type="text" class="form-control mb-3" placeholder="Tìm mã giảm giá..." data-table-search="adminCouponTable"/>
    <table class="table table-bordered align-middle" id="adminCouponTable">
      <thead><tr><th>Mã</th><th>% giảm</th><th>Đơn tối thiểu</th><th>Giảm tối đa</th><th>Hạn dùng</th><th>Lượt dùng</th><th>Trạng thái</th><th></th></tr></thead>
      <tbody>
      <c:forEach items="${lstCoupon}" var="cp">
        <tr>
          <td><strong>${fn:escapeXml(cp.code)}</strong></td>
          <td>${cp.percent}%</td>
          <td><fmt:formatNumber value="${cp.min_subtotal}" type="number"/> VNĐ</td>
          <td><c:if test="${cp.max_discount > 0}"><fmt:formatNumber value="${cp.max_discount}" type="number"/> VNĐ</c:if><c:if test="${cp.max_discount == 0}">Không giới hạn</c:if></td>
          <td>${cp.expiry_date == null ? 'Không hạn' : cp.expiry_date}</td>
          <td>${cp.used_count}<c:if test="${cp.usage_limit > 0}"> / ${cp.usage_limit}</c:if><c:if test="${cp.usage_limit == 0}"> (không giới hạn)</c:if><c:if test="${cp.usage_limit > 0 && cp.used_count >= cp.usage_limit}"> <span class="badge bg-danger">Hết lượt</span></c:if></td>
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
