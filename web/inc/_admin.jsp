<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<%@taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@taglib uri="jakarta.tags.functions" prefix="fn" %>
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
            <tr><td>${fn:escapeXml(p.name)}</td><td>${p.sold}</td></tr>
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
            <tr><td>${fn:escapeXml(p.name)}</td><td class="text-danger fw-bold">${p.quantity}</td></tr>
          </c:forEach>
          <c:if test="${lstLowStock.size() == 0}"><tr><td colspan="2">Không có sản phẩm nào sắp hết.</td></tr></c:if>
          </tbody>
        </table>
      </div>
    </div>

    <div class="row mt-4">
      <div class="col-md-6">
        <h3>Chất lượng giao hàng</h3>
        <p class="fs-5 mb-2"><span class="text-warning">★</span> <strong><fmt:formatNumber value="${serviceAvg}" maxFractionDigits="1"/></strong>/5 từ ${serviceCount} đánh giá của khách</p>
        <c:if test="${empty lstServiceReview}"><p class="text-muted">Chưa có đánh giá dịch vụ nào.</p></c:if>
        <c:forEach items="${lstServiceReview}" var="sr">
          <div class="border rounded p-2 mb-2">
            <span class="text-warning"><c:forEach begin="1" end="5" var="i">${i <= sr.rating ? '★' : '☆'}</c:forEach></span>
            <strong>${fn:escapeXml(sr.user_name)}</strong> <small class="text-muted">(đơn #${sr.id_order})</small>
            <div>${fn:escapeXml(sr.comment)}</div>
          </div>
        </c:forEach>
      </div>
      <div class="col-md-6">
        <h3>CSKH - Góp ý</h3>
        <p>Có <strong class="text-danger">${newContactCount}</strong> góp ý / tin nhắn mới chưa xử lý.</p>
        <a href="admin/contacts" class="btn btn-outline-danger">Xem và xử lý góp ý</a>
      </div>
    </div>

    <h3 class="mt-5">Báo cáo thống kê nâng cao</h3>
    <p>Tỉ lệ đơn bị hủy: <strong class="text-danger"><fmt:formatNumber value="${cancelRate}" maxFractionDigits="1"/>%</strong> trên tổng số đơn.</p>
    <div class="row">
      <div class="col-md-6">
        <h5>Doanh thu 6 tháng gần nhất</h5>
        <c:if test="${empty revenue6Months}"><p class="text-muted">Chưa có dữ liệu.</p></c:if>
        <c:forEach items="${revenue6Months}" var="r">
          <div class="d-flex align-items-center gap-2 mb-2">
            <span style="width:64px">${r.label}</span>
            <div class="progress flex-grow-1" style="height:20px">
              <div class="progress-bar" role="progressbar" style="width:${maxRevenue6 > 0 ? r.value * 100 / maxRevenue6 : 0}%;background-color:#d6336c"></div>
            </div>
            <span style="min-width:150px" class="text-end"><fmt:formatNumber value="${r.value}" type="number"/> VNĐ (${r.count} đơn)</span>
          </div>
        </c:forEach>
      </div>
      <div class="col-md-6">
        <h5>Doanh thu theo danh mục</h5>
        <c:if test="${empty revenueByCategory}"><p class="text-muted">Chưa có dữ liệu.</p></c:if>
        <c:forEach items="${revenueByCategory}" var="r">
          <div class="d-flex align-items-center gap-2 mb-2">
            <span style="width:130px">${fn:escapeXml(r.label)}</span>
            <div class="progress flex-grow-1" style="height:20px">
              <div class="progress-bar" role="progressbar" style="width:${maxRevenueCat > 0 ? r.value * 100 / maxRevenueCat : 0}%;background-color:#e75480"></div>
            </div>
            <span style="min-width:150px" class="text-end"><fmt:formatNumber value="${r.value}" type="number"/> VNĐ (${r.count} món)</span>
          </div>
        </c:forEach>
      </div>
    </div>
    <div class="row mt-3">
      <div class="col-md-6">
        <h5>Khách mua nhiều nhất (top 5)</h5>
        <table class="table table-bordered">
          <thead><tr><th>Khách hàng</th><th>Số đơn</th><th>Tổng chi tiêu</th></tr></thead>
          <tbody>
          <c:forEach items="${topCustomers}" var="r">
            <tr><td>${fn:escapeXml(r.label)}</td><td>${r.count}</td><td><fmt:formatNumber value="${r.value}" type="number"/> VNĐ</td></tr>
          </c:forEach>
          <c:if test="${empty topCustomers}"><tr><td colspan="3">Chưa có dữ liệu.</td></tr></c:if>
          </tbody>
        </table>
      </div>
    </div>
    <h3 class="mt-5">Đơn hàng gần đây</h3>
    <table class="table table-bordered">
      <thead><tr><th>Mã đơn</th><th>Khách hàng</th><th>Tổng tiền</th><th>Trạng thái</th></tr></thead>
      <tbody>
      <c:forEach items="${lstOrder}" var="order" end="9">
        <tr><td>#${order.id}</td><td>${fn:escapeXml(order.customer_name)}</td>
            <td><fmt:formatNumber value="${order.total}" type="number"/> VNĐ</td><td>${order.status_label}</td></tr>
      </c:forEach>
      </tbody>
    </table>
    <a href="admin/products" class="btn btn-primary">Quản lý sản phẩm</a>
    <a href="admin/orders" class="btn btn-outline-primary">Quản lý đơn hàng</a>
    <a href="admin/export-report" class="btn btn-outline-success">Xuất báo cáo đơn hàng (Excel)</a>
  </div>
</section>
