<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Quên mật khẩu"/>
<%@ include file="common/header.jspf" %>
<form class="panel narrow" method="post" action="${ctx}/forgot">
  <h1>Quên mật khẩu</h1>
  <p class="muted">Nhập Gmail/email bạn đã dùng khi đăng ký để lấy liên kết đặt mật khẩu mới.</p>
  <c:if test="${not empty error}"><div class="alert alert-error"><c:out value="${error}"/></div></c:if>
  <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
  <label for="em">Gmail / Email</label>
  <input id="em" type="email" name="email" value="<c:out value='${email}'/>" required maxlength="120" placeholder="tenban@gmail.com" autofocus autocomplete="email">
  <p><button class="btn btn-green" type="submit">Gửi liên kết</button>
     <a class="btn btn-ghost" href="${ctx}/login">Quay lại đăng nhập</a></p>
</form>

<%-- Hop thu GIA LAP: hien link thay vi gui email that --%>
<c:if test="${not empty resetLink}">
  <div class="panel narrow" style="margin-top:18px">
    <h3>📧 Hộp thư giả lập</h3>
    <p class="muted">Email (giả lập) đã được gửi tới <b><c:out value="${sentTo}"/></b>:</p>
    <p>Bạn vừa yêu cầu đặt lại mật khẩu Cat Defender. Liên kết có hiệu lực trong 30 phút và chỉ dùng một lần.</p>
    <p><a class="btn btn-green" href="${resetLink}">Đặt lại mật khẩu</a></p>
  </div>
</c:if>
<%@ include file="common/footer.jspf" %>