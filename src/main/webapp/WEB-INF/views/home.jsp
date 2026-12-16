<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Trang chủ"/>
<%@ include file="common/header.jspf" %>

<section class="hero">
  <div>
    <h1>Mua mèo chiến binh.<br>Giữ vững bức tường.</h1>
    <p>Sưu tầm đội mèo thủ thành, mua bằng xu (hoặc kim cương cho mèo huyền thoại), rồi mang chúng ra chiến trường đánh bại bầy mèo zombie và boss.</p>
    <div class="actions">
      <a class="btn btn-green" href="${ctx}/shop">Vào cửa hàng</a>
      <a class="btn" href="${ctx}/play">Chơi ngay</a>
    </div>
  </div>
  <div class="right"><img class="logo" src="${ctx}/assets/ui/Logo.png" alt="Logo game"></div>
</section>

<h2>Danh mục</h2>
<div class="catband">
  <c:forEach var="c" items="${categories}">
    <a class="catcard" href="${ctx}/shop?cat=${c.id}">
      <h3><c:out value="${c.name}"/></h3>
      <span class="muted"><c:out value="${c.description}"/></span>
    </a>
  </c:forEach>
</div>

<h2>Mèo mạnh nhất</h2>
<div class="grid" style="margin-bottom:34px">
  <c:forEach var="p" items="${featured}"><%@ include file="common/card.jspf" %></c:forEach>
</div>

<%@ include file="common/footer.jspf" %>
