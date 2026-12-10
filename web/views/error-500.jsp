<%@page contentType="text/html" pageEncoding="UTF-8" isErrorPage="true"%>
<!DOCTYPE html>
<html lang="vi">
<head>
<meta charset="UTF-8"/>
<title>500 - Lỗi hệ thống | Kem Lạnh Shop</title>
<style>
  body{font-family:Arial,Helvetica,sans-serif;background:#fff5f8;color:#333;display:flex;align-items:center;justify-content:center;min-height:100vh;margin:0;}
  .box{text-align:center;padding:24px;}
  .code{font-size:96px;font-weight:800;color:#d6336c;line-height:1;}
  a{display:inline-block;margin-top:16px;padding:12px 22px;background:#d6336c;color:#fff;text-decoration:none;border-radius:999px;font-weight:600;}
</style>
</head>
<body>
  <div class="box">
    <div class="code">500</div>
    <h1>Hệ thống đang bận một chút!</h1>
    <p>Đã xảy ra lỗi trong lúc xử lý yêu cầu của bạn. Bạn quay lại sau ít phút, hoặc gọi hotline 0901 000 001 để shop hỗ trợ nhé.</p>
    <a href="${pageContext.request.contextPath}/home">Về trang chủ Kem Lạnh Shop</a>
  </div>
</body>
</html>
