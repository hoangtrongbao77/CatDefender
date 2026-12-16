<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Kho mèo"/>
<%@ include file="common/header.jspf" %>
<h1>Kho mèo của tôi</h1>
<div class="grid">
  <c:forEach var="p" items="${cats}">
    <article class="card">
      <div class="pic"><img src="${ctx}/assets/sprites/cat${p.spriteId}_thumb.png" alt="Mèo <c:out value='${p.name}'/>"></div>
      <div class="body">
        <span class="cat"><c:out value="${p.categoryName}"/></span>
        <h3><c:out value="${p.name}"/></h3>
        <div class="stats"><span class="stat">Dame <b>${p.damage}</b></span>
          <span class="stat">Tốc độ <b><fmt:formatNumber value="${1000 / p.fireRateMs}" maxFractionDigits="1"/>/s</b></span></div>
      </div>
    </article>
  </c:forEach>
</div>
<p style="margin-top:24px"><a class="btn" href="${ctx}/play">Mang đội mèo ra trận</a> <a class="btn btn-ghost" href="${ctx}/shop">Mua thêm mèo</a></p>
<%@ include file="common/footer.jspf" %>
