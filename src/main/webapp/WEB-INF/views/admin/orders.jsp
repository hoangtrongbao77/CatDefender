<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Quản trị đơn hàng"/>
<%@ include file="../common/header.jspf" %>
<h1>Quản trị</h1>
<%@ include file="nav.jspf" %>
<div class="panel table-wrap">
  <table>
    <tr><th>Đơn</th><th>Người mua</th><th>Thời gian</th><th>Mèo</th><th class="right">Tổng</th></tr>
    <c:forEach var="o" items="${orders}">
      <tr>
        <td>#${o.id}</td><td><c:out value="${o.username}"/></td>
        <td><fmt:formatDate value="${o.createdAt}" pattern="dd/MM/yyyy HH:mm"/></td>
        <td><c:forEach var="it" items="${o.items}" varStatus="st"><c:out value="${it.productName}"/><c:if test="${!st.last}">, </c:if></c:forEach></td>
        <td class="right"><fmt:formatNumber value="${o.total}"/> ${o.currency == 'DIAMOND' ? 'kim cương' : 'xu'}</td>
      </tr>
    </c:forEach>
  </table>
</div>
<%@ include file="../common/footer.jspf" %>
