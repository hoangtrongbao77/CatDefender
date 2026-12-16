<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Ví"/>
<%@ include file="common/header.jspf" %>
<h1>Ví của tôi</h1>
<div class="panel" style="margin-bottom:26px">
  <p>Xu: <span class="coin" style="font-size:2rem"><img src="${ctx}/assets/ui/CoinIcon.png" alt="Xu" style="height:30px"><fmt:formatNumber value="${sessionScope.user.coins}"/></span>
     &nbsp;&nbsp; Kim cương: <span class="coin gem" style="font-size:2rem"><img src="${ctx}/assets/ui/DiamondIcon.svg" alt="Kim cương" style="height:30px"><fmt:formatNumber value="${sessionScope.user.diamonds}"/></span></p>
  <p class="muted">Xu kiếm được khi chơi game, dùng để mua mèo thường. Kim cương dùng để mua mèo huyền thoại.</p>
  <a class="btn btn-green" href="${ctx}/topup">Nạp kim cương</a>
</div>

<h2>Lịch sử giao dịch</h2>
<div class="panel table-wrap">
  <c:choose>
    <c:when test="${empty txs}"><p class="muted">Chưa có giao dịch.</p></c:when>
    <c:otherwise>
      <table>
        <tr><th>Thời gian</th><th>Nội dung</th><th class="right">Số lượng</th></tr>
        <c:forEach var="t" items="${txs}">
          <tr>
            <td><fmt:formatDate value="${t.createdAt}" pattern="dd/MM/yyyy HH:mm"/></td>
            <td><c:out value="${t.note}"/></td>
            <td class="right ${t.amount >= 0 ? 'tx-plus' : 'tx-minus'}">${t.amount >= 0 ? '+' : ''}<fmt:formatNumber value="${t.amount}"/> ${t.currency == 'DIAMOND' ? 'kim cương' : 'xu'}</td>
          </tr>
        </c:forEach>
      </table>
    </c:otherwise>
  </c:choose>
</div>
<%@ include file="common/footer.jspf" %>
