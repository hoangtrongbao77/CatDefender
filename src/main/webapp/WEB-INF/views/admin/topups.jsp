<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Duyệt nạp kim cương"/>
<%@ include file="../common/header.jspf" %>
<h1>Quản trị</h1>
<%@ include file="nav.jspf" %>
<p class="muted">Tổng cộng ${requests.size()} yêu cầu nạp.</p>
<div class="panel table-wrap">
  <c:choose>
    <c:when test="${empty requests}"><p class="muted">Chưa có yêu cầu nạp nào.</p></c:when>
    <c:otherwise>
      <table>
        <tr><th>#</th><th>Người chơi</th><th class="right">Kim cương</th><th class="right">Số tiền</th><th>PT</th><th>Thời gian</th><th>Trạng thái</th><th>Thao tác</th></tr>
        <c:forEach var="r" items="${requests}">
          <tr>
            <td>${r.id}</td>
            <td><strong><c:out value="${r.username}"/></strong><br><span class="muted"><c:out value="${r.fullName}"/></span></td>
            <td class="right">+<fmt:formatNumber value="${r.diamonds}"/></td>
            <td class="right"><fmt:formatNumber value="${r.amountVnd}"/>đ</td>
            <td><c:out value="${r.method}"/></td>
            <td><fmt:formatDate value="${r.createdAt}" pattern="dd/MM/yyyy HH:mm"/></td>
            <td>
              <c:choose>
                <c:when test="${r.status == 'PENDING'}"><span class="status off">Chờ duyệt</span></c:when>
                <c:when test="${r.status == 'APPROVED'}"><span class="status">Đã duyệt</span></c:when>
                <c:otherwise><span class="status locked">Từ chối</span></c:otherwise>
              </c:choose>
            </td>
            <td style="white-space:nowrap">
              <c:if test="${r.status == 'PENDING'}">
                <form class="inline" method="post" action="${ctx}/admin/topups">
                  <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
                  <input type="hidden" name="id" value="${r.id}">
                  <button class="btn btn-sm btn-green" type="submit" name="action" value="approve">Duyệt</button>
                  <button class="btn btn-sm btn-danger" type="submit" name="action" value="reject"
                          onclick="return confirm('Từ chối đơn nạp #${r.id}?')">Từ chối</button>
                </form>
              </c:if>
            </td>
          </tr>
        </c:forEach>
      </table>
    </c:otherwise>
  </c:choose>
</div>
<%@ include file="../common/footer.jspf" %>