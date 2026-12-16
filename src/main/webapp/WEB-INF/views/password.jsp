<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Đổi mật khẩu"/>
<%@ include file="common/header.jspf" %>
<form class="panel narrow" method="post" action="${ctx}/password">
  <h1>Đổi mật khẩu</h1>
  <c:if test="${not empty error}"><div class="alert alert-error"><c:out value="${error}"/></div></c:if>
  <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
  <label for="op">Mật khẩu hiện tại</label>
  <input id="op" type="password" name="oldPassword" required autofocus autocomplete="current-password">
  <label for="np">Mật khẩu mới (tối thiểu 6 ký tự)</label>
  <input id="np" type="password" name="password" required minlength="6" autocomplete="new-password">
  <label for="np2">Nhập lại mật khẩu mới</label>
  <input id="np2" type="password" name="confirm" required minlength="6" autocomplete="new-password">
  <p><button class="btn btn-green" type="submit">Lưu mật khẩu</button></p>
</form>
<%@ include file="common/footer.jspf" %>