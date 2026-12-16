<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="${p.name}"/>
<%@ include file="common/header.jspf" %>
<p><a href="${ctx}/shop?cat=${p.categoryId}">← <c:out value="${p.categoryName}"/></a></p>
<div class="detail">
  <div class="pic"><img src="${ctx}/assets/sprites/cat${p.spriteId}_thumb.png" alt="Mèo <c:out value='${p.name}'/>"></div>
  <div>
    <span class="muted"><c:out value="${p.categoryName}"/></span>
    <h1><c:out value="${p.name}"/></h1>
    <p><c:out value="${p.description}"/></p>
    <div class="stats" style="margin:14px 0">
      <span class="stat">Sát thương <b>${p.damage}</b></span>
      <span class="stat">Tốc độ bắn <b><fmt:formatNumber value="${1000 / p.fireRateMs}" maxFractionDigits="1"/> viên/giây</b></span>
      <span class="stat">Sức mạnh <b><fmt:formatNumber value="${p.damage * 1000 / p.fireRateMs}" maxFractionDigits="0"/> DPS</b></span>
    </div>
    <div class="coin price-big ${p.diamondOnly ? 'gem' : ''}">
      <c:choose>
        <c:when test="${p.diamondOnly}"><img src="${ctx}/assets/ui/DiamondIcon.svg" alt="Kim cương" style="height:34px"></c:when>
        <c:otherwise><img src="${ctx}/assets/ui/CoinIcon.png" alt="Xu" style="height:34px"></c:otherwise>
      </c:choose>
      <c:choose><c:when test="${p.free}">Miễn phí</c:when><c:otherwise><fmt:formatNumber value="${p.price}"/></c:otherwise></c:choose></div>
    <c:if test="${p.diamondOnly}"><p class="muted">Mèo huyền thoại chỉ mua được bằng kim cương.</p></c:if>
    <div style="margin-top:20px">
      <c:choose>
        <c:when test="${owned || p.free}"><span class="tag-owned">Đã sở hữu</span> <a class="btn btn-sm" href="${ctx}/play">Chơi ngay</a></c:when>
        <c:when test="${p.diamondOnly && sessionScope.user.diamonds < p.price}"><a class="btn btn-ghost" href="${ctx}/topup">Không đủ kim cương · Nạp ngay</a></c:when>
        <c:otherwise>
          <form class="inline" method="post" action="${ctx}/buy">
            <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
            <input type="hidden" name="id" value="${p.id}">
            <input type="hidden" name="back" value="/product?id=${p.id}">
            <button class="btn btn-green" type="submit">Mua ngay</button>
          </form>
        </c:otherwise>
      </c:choose>
    </div>
  </div>
</div>
<%@ include file="common/footer.jspf" %>
