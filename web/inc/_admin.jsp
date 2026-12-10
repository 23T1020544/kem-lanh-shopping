<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<%@taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<section class="py-5">
  <div class="container">
    <h1 class="mb-4">Trang quản trị</h1>
    <div class="row text-center">
      <div class="col-md-3"><div class="card p-3"><h2>${countProduct}</h2><p>Sản phẩm</p></div></div>
      <div class="col-md-3"><div class="card p-3"><h2>${countCategory}</h2><p>Danh mục</p></div></div>
      <div class="col-md-3"><div class="card p-3"><h2>${countUser}</h2><p>Người dùng</p></div></div>
      <div class="col-md-3"><div class="card p-3"><h2>${countOrder}</h2><p>Đơn hàng</p></div></div>
    </div>
    <div class="row text-center mt-4">
      <div class="col-md-4"><div class="card p-3 bg-light"><h2 class="text-success"><fmt:formatNumber value="${revenueToday}" type="number"/> VNĐ</h2><p>Doanh thu hôm nay</p></div></div>
      <div class="col-md-4"><div class="card p-3 bg-light"><h2 class="text-success"><fmt:formatNumber value="${revenueMonth}" type="number"/> VNĐ</h2><p>Doanh thu tháng này</p></div></div>
      <div class="col-md-4"><div class="card p-3 bg-light"><h2>${countPending}</h2><p>Đơn đang chờ xác nhận</p></div></div>
    </div>
    <p class="mt-3">
      <span class="badge bg-warning text-dark">PENDING: ${countPending}</span>
      <span class="badge bg-info text-dark">CONFIRMED: ${countConfirmed}</span>
      <span class="badge bg-primary">SHIPPING: ${countShipping}</span>
      <span class="badge bg-success">COMPLETED: ${countCompleted}</span>
      <span class="badge bg-danger">CANCELLED: ${countCancelled}</span>
    </p>
    <h3 class="mt-4">Doanh thu 7 ngày gần nhất</h3>
    <div class="d-flex align-items-end gap-2 border rounded p-3" style="height: 210px">
      <c:forEach items="${revenue7}" var="d">
      <div class="text-center flex-fill">
        <div class="mx-auto rounded-top" style="width: 55%; background: var(--kem-pink, #d6336c); height: ${maxRevenue > 0 ? d.revenue * 120 / maxRevenue : 0}px" title="${d.date}: ${d.revenue}"></div>
        <small class="d-block mt-1">${d.date.substring(5)}</small>
        <small class="text-muted"><fmt:formatNumber value="${d.revenue}" type="number"/></small>
      </div>
      </c:forEach>
    </div>
    <div class="row mt-4">
      <div class="col-md-6">
        <h3>Sản phẩm bán chạy (top 5)</h3>
        <table class="table table-bordered">
          <thead><tr><th>Sản phẩm</th><th>Đã bán</th></tr></thead>
          <tbody>
          <c:forEach items="${lstBestSeller}" var="p">
            <tr><td>${p.name}</td><td>${p.sold}</td></tr>
          </c:forEach>
          </tbody>
        </table>
      </div>
      <div class="col-md-6">
        <h3 class="text-danger">Sắp hết hàng (còn từ 5)</h3>
        <table class="table table-bordered">
          <thead><tr><th>Sản phẩm</th><th>Tồn kho</th></tr></thead>
          <tbody>
          <c:forEach items="${lstLowStock}" var="p">
            <tr><td>${p.name}</td><td class="text-danger fw-bold">${p.quantity}</td></tr>
          </c:forEach>
          <c:if test="${lstLowStock.size() == 0}"><tr><td colspan="2">Không có sản phẩm nào sắp hết.</td></tr></c:if>
          </tbody>
        </table>
      </div>
    </div>
    <h3 class="mt-5">Đơn hàng gần đây</h3>
    <table class="table table-bordered">
      <thead><tr><th>Mã đơn</th><th>Khách hàng</th><th>Tổng tiền</th><th>Trạng thái</th></tr></thead>
      <tbody>
      <c:forEach items="${lstOrder}" var="order" end="9">
        <tr><td>#${order.id}</td><td>${order.customer_name}</td>
            <td><fmt:formatNumber value="${order.total}" type="number"/> VNĐ</td><td>${order.status}</td></tr>
      </c:forEach>
      </tbody>
    </table>
    <a href="admin/products" class="btn btn-primary">Quản lý sản phẩm</a>
    <a href="admin/orders" class="btn btn-outline-primary">Quản lý đơn hàng</a>
    <a href="admin/export-report" class="btn btn-outline-success">Xuất báo cáo đơn hàng (Excel)</a>
  </div>
</section>
