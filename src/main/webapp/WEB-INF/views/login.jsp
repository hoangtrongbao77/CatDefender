<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Đăng nhập"/>
<%@ include file="common/header.jspf" %>
<form class="panel narrow" method="post" action="${ctx}/login">
  <h1>Đăng nhập</h1>
  <c:if test="${not empty error}"><div class="alert alert-error"><c:out value="${error}"/></div></c:if>
  <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
  <input type="hidden" name="next" value="<c:out value='${next}'/>">
  <label for="u">Tên đăng nhập</label>
  <input id="u" type="text" name="username" value="<c:out value='${username}'/>" required autofocus autocomplete="username">
  <label for="p">Mật khẩu</label>
  <input id="p" type="password" name="password" required autocomplete="current-password">
  <p><button class="btn btn-green" type="submit">Đăng nhập</button></p>
  <p class="muted"><a href="${ctx}/forgot">Quên mật khẩu?</a></p>
  <p class="muted">Chưa có tài khoản? <a href="${ctx}/register">Đăng ký</a></p>
</form>
<%@ include file="common/footer.jspf" %>
