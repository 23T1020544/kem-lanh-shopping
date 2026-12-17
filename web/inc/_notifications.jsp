<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<%@taglib uri="jakarta.tags.functions" prefix="fn" %>
<section class="py-5">
  <div class="container" style="max-width:820px">
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h1 class="mb-0">Thông báo</h1>
      <form action="notifications" method="post"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"/>
        <input type="hidden" name="action" value="read-all"/>
        <button type="submit" class="btn btn-outline-primary btn-sm">Đánh dấu tất cả đã đọc</button>
      </form>
    </div>
    <c:if test="${empty lstAllNotification}">
    <div class="alert alert-info">Bạn chưa có thông báo nào.</div>
    </c:if>
    <c:forEach items="${lstAllNotification}" var="n">
      <a href="notifications?id=${n.id}" class="card mb-2 text-decoration-none ${n.read ? '' : 'border-danger'}">
        <div class="card-body py-3">
          <div class="d-flex justify-content-between">
            <strong class="text-dark">${fn:escapeXml(n.title)}<c:if test="${!n.read}"> <span class="badge bg-danger">Mới</span></c:if></strong>
            <small class="text-muted">${n.created_at}</small>
          </div>
          <div class="text-muted">${fn:escapeXml(n.message)}</div>
        </div>
      </a>
    </c:forEach>
  </div>
</section>
