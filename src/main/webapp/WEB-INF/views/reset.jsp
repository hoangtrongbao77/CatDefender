<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Đặt lại mật khẩu"/>
<%@ include file="common/header.jspf" %>
<form class="panel narrow" method="post" action="${ctx}/reset">
  <h1>Đặt mật khẩu mới</h1>
  <c:if test="${not empty error}"><div class="alert alert-error"><c:out value="${error}"/></div></c:if>
  <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
  <input type="hidden" name="token" value="<c:out value='${token}'/>">
  <label for="p">Mật khẩu mới (tối thiểu 6 ký tự)</label>
  <input id="p" type="password" name="password" required minlength="6" autofocus autocomplete="new-password">
  <label for="p2">Nhập lại mật khẩu mới</label>
  <input id="p2" type="password" name="confirm" required minlength="6" autocomplete="new-password">
  <p><button class="btn btn-green" type="submit">Lưu mật khẩu</button></p>
</form>
<%@ include file="common/footer.jspf" %>