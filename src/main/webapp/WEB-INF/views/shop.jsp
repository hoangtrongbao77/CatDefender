<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Cửa hàng"/>
<%@ include file="common/header.jspf" %>
<h1>Cửa hàng mèo</h1>

<form class="search" method="get" action="${ctx}/shop">
  <c:if test="${cat > 0}"><input type="hidden" name="cat" value="${cat}"></c:if>
  <input type="text" name="q" value="<c:out value='${q}'/>" placeholder="Tìm mèo theo tên..." aria-label="Tìm kiếm">
  <button class="btn" type="submit" style="white-space:nowrap">Tìm</button>
</form>

<div class="tabs">
  <a href="${ctx}/shop" class="${cat == 0 ? 'on' : ''}">Tất cả</a>
  <c:forEach var="c" items="${categories}">
    <a href="${ctx}/shop?cat=${c.id}" class="${cat == c.id ? 'on' : ''}"><c:out value="${c.name}"/></a>
  </c:forEach>
</div>

<c:choose>
  <c:when test="${empty products}"><div class="panel">Không tìm thấy mèo phù hợp.</div></c:when>
  <c:otherwise>
    <div class="grid">
      <c:forEach var="p" items="${products}"><%@ include file="common/card.jspf" %></c:forEach>
    </div>
  </c:otherwise>
</c:choose>
<%@ include file="common/footer.jspf" %>
