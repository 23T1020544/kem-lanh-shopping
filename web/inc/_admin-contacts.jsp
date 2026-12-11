<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<%@taglib uri="jakarta.tags.functions" prefix="fn" %>
<section class="py-5">
  <div class="container">
    <h1 class="mb-4">CSKH - Góp ý của khách</h1>
    <c:if test="${sessionScope.msg_admin != null}">
    <div class="alert alert-success">${fn:escapeXml(sessionScope.msg_admin)}</div>
    <c:remove var="msg_admin" scope="session"/>
    </c:if>
    <c:if test="${empty lstContact}">
    <div class="alert alert-info">Chưa có góp ý / tin nhắn nào từ khách.</div>
    </c:if>
    <input type="text" class="form-control mb-3" placeholder="Tìm theo tên, email, nội dung..." data-table-search="contactList"/>
    <div id="contactList">
    <c:forEach items="${lstContact}" var="ct">
      <div class="card mb-3 ${ct.status == 'MOI' ? 'border-danger' : ''}" data-search-row>
        <div class="card-body">
          <div class="d-flex flex-wrap justify-content-between align-items-center mb-2">
            <div>
              <span class="badge ${ct.type == 'KHIEU_NAI' ? 'bg-danger' : ct.type == 'GOP_Y' ? 'bg-success' : ct.type == 'DON_HANG' ? 'bg-warning text-dark' : 'bg-secondary'}">${ct.typeLabel}</span>
              <span class="badge ${ct.status == 'MOI' ? 'bg-danger' : ct.status == 'DANG_XU_LY' ? 'bg-warning text-dark' : 'bg-success'}">${ct.statusLabel}</span>
              <strong class="ms-2">${fn:escapeXml(ct.name)}</strong>
              <span class="text-muted">- ${fn:escapeXml(ct.email)}<c:if test="${ct.phone != null}"> - ${fn:escapeXml(ct.phone)}</c:if></span>
              <c:if test="${ct.id_order != null}"><span class="badge bg-info text-dark ms-1">Đơn #${ct.id_order}</span></c:if>
            </div>
            <small class="text-muted">#${ct.id} - ${ct.created_at}</small>
          </div>
          <p class="mb-3">${fn:escapeXml(ct.message)}</p>
          <form action="contacts" method="post" class="row g-2 align-items-end"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"/>
            <input type="hidden" name="action" value="update"/>
            <input type="hidden" name="id" value="${ct.id}"/>
            <div class="col-md-3">
              <label class="form-label small mb-1">Trạng thái xử lý</label>
              <select name="status" class="form-select form-select-sm">
                <option value="MOI" ${ct.status == 'MOI' ? 'selected' : ''}>Mới</option>
                <option value="DANG_XU_LY" ${ct.status == 'DANG_XU_LY' ? 'selected' : ''}>Đang xử lý</option>
                <option value="DA_XONG" ${ct.status == 'DA_XONG' ? 'selected' : ''}>Đã xong</option>
              </select>
            </div>
            <div class="col-md-7">
              <label class="form-label small mb-1">Phản hồi của shop (khách đăng nhập sẽ xem được)</label>
              <input type="text" name="reply" value="${fn:escapeXml(ct.reply)}" class="form-control form-control-sm" placeholder="Nhập nội dung phản hồi..."/>
            </div>
            <div class="col-md-2 d-flex gap-2">
              <button type="submit" class="btn btn-sm btn-primary">Lưu</button>
            </div>
          </form>
          <form action="contacts" method="post" class="mt-2" onsubmit="return confirm('Xóa tin nhắn này?')"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"/>
            <input type="hidden" name="action" value="delete"/>
            <input type="hidden" name="id" value="${ct.id}"/>
            <button type="submit" class="btn btn-sm btn-outline-danger">Xóa tin nhắn</button>
          </form>
        </div>
      </div>
    </c:forEach>
    </div>
  </div>
</section>
