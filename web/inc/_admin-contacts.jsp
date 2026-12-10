<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<section class="py-5">
  <div class="container">
    <h1 class="mb-4">Tin nhắn liên hệ từ khách</h1>
    <c:if test="${sessionScope.msg_admin != null}">
    <div class="alert alert-success">${sessionScope.msg_admin}</div>
    <c:remove var="msg_admin" scope="session"/>
    </c:if>
    <c:if test="${empty lstContact}">
    <div class="alert alert-info">Chưa có tin nhắn liên hệ nào.</div>
    </c:if>
    <c:if test="${not empty lstContact}">
    <table class="table table-bordered align-middle">
      <thead><tr><th>#</th><th>Ngày gửi</th><th>Người gửi</th><th>Email / SĐT</th><th>Nội dung</th><th></th></tr></thead>
      <tbody>
      <c:forEach items="${lstContact}" var="ct">
        <tr>
          <td>${ct.id}</td>
          <td>${ct.created_at}</td>
          <td>${ct.name}</td>
          <td>${ct.email}<br/>${ct.phone}</td>
          <td>${ct.message}</td>
          <td>
            <form action="contacts" method="post" onsubmit="return confirm('Xóa tin nhắn này?')">
              <input type="hidden" name="action" value="delete"/>
              <input type="hidden" name="id" value="${ct.id}"/>
              <button type="submit" class="btn btn-sm btn-outline-danger">Xóa</button>
            </form>
          </td>
        </tr>
      </c:forEach>
      </tbody>
    </table>
    </c:if>
  </div>
</section>
