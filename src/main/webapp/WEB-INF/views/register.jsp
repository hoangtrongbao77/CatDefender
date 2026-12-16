<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Đăng ký"/>
<%@ include file="common/header.jspf" %>
<form class="panel narrow" method="post" action="${ctx}/register">
  <h1>Đăng ký</h1>
  <p class="muted">Nhận ngay chú mèo khởi đầu và 150 xu.</p>
  <c:if test="${not empty error}"><div class="alert alert-error"><c:out value="${error}"/></div></c:if>
  <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
  <label for="fn">Họ và tên</label>
  <input id="fn" type="text" name="fullName" value="<c:out value='${fullName}'/>" required maxlength="60">
  <label for="em">Gmail</label>
<input id="em" type="email" name="email" value="<c:out value='${email}'/>" required maxlength="120" placeholder="tenban@gmail.com" autocomplete="email">
  <label for="u">Tên đăng nhập</label>
  <input id="u" type="text" name="username" value="<c:out value='${username}'/>" required pattern="[A-Za-z0-9_]{3,20}" autocomplete="username">
  <label for="p">Mật khẩu (tối thiểu 6 ký tự)</label>
  <input id="p" type="password" name="password" required minlength="6" autocomplete="new-password">
  <label for="p2">Nhập lại mật khẩu</label>
  <input id="p2" type="password" name="confirm" required minlength="6" autocomplete="new-password">
  <p><button class="btn btn-green" type="submit">Tạo tài khoản</button></p>
</form>
<%@ include file="common/footer.jspf" %>
