<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Có lỗi"/>
<%@ include file="common/header.jspf" %>
<div class="panel narrow" style="text-align:center">
  <h1>Ối! Mèo làm đổ gì đó rồi</h1>
  <p class="muted">Trang bạn tìm không tồn tại, bạn không có quyền xem, hoặc hệ thống đang gặp sự cố (kiểm tra MySQL đã bật trong XAMPP chưa).</p>
  <a class="btn" href="${ctx}/home">Về trang chủ</a>
</div>
<%@ include file="common/footer.jspf" %>
