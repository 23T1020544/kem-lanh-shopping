<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<%@taglib uri="jakarta.tags.functions" prefix="fn" %>
<div class="promo-strip">Miễn phí giao hàng cho đơn từ 300.000đ &nbsp;•&nbsp; Mã <strong>KEM10</strong> giảm 10% đơn từ 100.000đ &nbsp;•&nbsp; Mã <strong>KEMMOI15</strong> giảm 15% đơn từ 150.000đ &nbsp;•&nbsp; Mã <strong>CUOITUAN20</strong> giảm 20% đơn từ 250.000đ &nbsp;•&nbsp; Hotline: <a href="tel:0901000001">0901 000 001</a></div>
<nav class="navbar navbar-expand-lg bg-body-tertiary">
            <div class="container-fluid">
                <a class="navbar-brand" href="home">
                    <img src="${pageContext.request.contextPath}/assets/icon/logo.png" width="75" height="75" alt="Kem Lanh Shop"/>
                </a>
              <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarSupportedContent" aria-controls="navbarSupportedContent" aria-expanded="false" aria-label="Toggle navigation">
                <span class="navbar-toggler-icon"></span>
              </button>
              <div class="collapse navbar-collapse" id="navbarSupportedContent">
                <ul class="navbar-nav me-auto mb-2 mb-lg-0" style="margin: 0 auto">
                  <li class="nav-item">
                    <a class="nav-link active" aria-current="page" href="home">Trang chủ</a>
                  </li>
                  <li class="nav-item dropdown">
                    <a class="nav-link dropdown-toggle" href="#" role="button" data-bs-toggle="dropdown" aria-expanded="false">
                      Danh mục kem
                    </a>
                    <ul class="dropdown-menu">
                      <c:forEach items="${lstCategory}" var="category">
                        <li><a class="dropdown-item" href="home?id_category=${category.id}">${fn:escapeXml(category.name)}</a></li>
                      </c:forEach>
                    </ul>
                  </li>
                  <c:if test="${user==null}">
                  <li class="nav-item">
                    <a class="nav-link" href="login">Đăng nhập</a>
                  </li>
                  <li class="nav-item">
                    <a class="nav-link" href="register">Đăng ký</a>
                  </li>
                  </c:if>
                  <c:if test="${user!=null}">
                  <li class="nav-item dropdown">
                    <a class="nav-link dropdown-toggle" href="#" role="button" data-bs-toggle="dropdown" aria-expanded="false">
                      Hi ${fn:escapeXml(username)}
                    </a>
                    <ul class="dropdown-menu">
                        <li><a class="dropdown-item" href="profile">Tài khoản của tôi</a></li>
                        <li><a class="dropdown-item" href="orders">Đơn hàng của tôi</a></li>
                        <c:if test="${user.role=='admin'}">
                        <li><a class="dropdown-item" href="admin">Trang quản trị</a></li>
                        </c:if>
                        <li><a class="dropdown-item" href="logout">Đăng xuất</a></li>
                    </ul>
                  </li>
                  </c:if>
                  <c:if test="${user!=null}">
                  <li class="nav-item dropdown">
                    <a class="nav-link dropdown-toggle position-relative" href="#" role="button" data-bs-toggle="dropdown" aria-expanded="false" title="Thông báo">
                      &#128276;<c:if test="${notifCount > 0}"><span class="badge bg-danger">${notifCount}</span></c:if>
                    </a>
                    <ul class="dropdown-menu dropdown-menu-end" style="min-width:320px">
                      <c:if test="${empty lstNotification}">
                        <li><span class="dropdown-item-text text-muted">Chưa có thông báo nào.</span></li>
                      </c:if>
                      <c:forEach items="${lstNotification}" var="n">
                        <li><a class="dropdown-item ${n.read ? '' : 'fw-bold'}" href="notifications?id=${n.id}" style="white-space:normal">
                          ${fn:escapeXml(n.title)}<br/><small class="text-muted">${fn:escapeXml(n.message)}</small>
                        </a></li>
                      </c:forEach>
                      <li><hr class="dropdown-divider"/></li>
                      <li><a class="dropdown-item text-center" href="notifications">Xem tất cả thông báo</a></li>
                    </ul>
                  </li>
                  </c:if>
                  <li class="nav-item">
                    <a class="nav-link" href="wishlist" title="Sản phẩm yêu thích">&#10084; Yêu thích</a>
                  </li>
                  <li class="nav-item">
                      <a class="nav-link" href="cart">
                          <img src="${pageContext.request.contextPath}/assets/icon/cart.png" width="25" height="25"/>
                          <i id="cartCountBadge">${sessionScope.cartCount == null ? 0 : sessionScope.cartCount}</i>
                      </a>
                  </li>
                </ul>
                <form class="d-flex position-relative" role="search" action="home" method="get">
                  <input class="form-control me-2" type="search" name="q" id="searchInput" data-ctx="${pageContext.request.contextPath}" value="${fn:escapeXml(q)}" placeholder="Tìm kem..." aria-label="Search" autocomplete="off"/>
                  <button class="btn btn-outline-success" type="submit">Tìm</button>
                  <div id="searchSuggest" class="search-suggest"></div>
                </form>
              </div>
            </div>
          </nav>
