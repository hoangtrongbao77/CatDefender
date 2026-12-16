<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Nạp game"/>
<%@ include file="common/header.jspf" %>
<h1>Nạp game</h1>
<p>Số dư kim cương: <span class="coin gem" style="font-size:2rem"><img src="${ctx}/assets/ui/DiamondIcon.svg" alt="Kim cương" style="height:30px"><fmt:formatNumber value="${sessionScope.user.diamonds}"/></span></p>

<form class="panel" method="post" action="${ctx}/topup" style="margin-bottom:26px">
  <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
  <h3>Chọn gói kim cương</h3>
  <p class="muted">Kim cương dùng để mua mèo huyền thoại. Sau khi gửi yêu cầu, Admin sẽ kiểm tra và duyệt cộng kim cương vào tài khoản của bạn.</p>
  <div class="packs" role="radiogroup" aria-label="Gói kim cương">
    <c:forEach var="k" items="${packs}">
      <label class="pack"><input type="radio" name="pack" value="${k[0]}" required>
        <span class="box"><img src="${ctx}/assets/ui/ShopIcon${k[3]}.png" alt="">
          <span class="coin gem" style="display:flex;justify-content:center"><img src="${ctx}/assets/ui/DiamondIcon.svg" alt="">+<fmt:formatNumber value="${k[1]}"/></span>
          <span class="bonus"><c:if test="${k[4] > 0}">Tặng thêm +${k[4]}</c:if></span>
          <span class="muted"><fmt:formatNumber value="${k[2]}"/>đ</span></span></label>
    </c:forEach>
  </div>
  <label>Phương thức thanh toán</label>
  <div class="methods">
    <label><input type="radio" name="method" value="MOMO" required><span>Ví MoMo (giả lập)</span></label>
    <label><input type="radio" name="method" value="BANK"><span>Thẻ ngân hàng (giả lập)</span></label>
    <label><input type="radio" name="method" value="QR"><span>Quét mã QR (giả lập)</span></label>
  </div>
  <p><button class="btn btn-green" type="submit">Gửi yêu cầu nạp</button>
     <a class="btn btn-ghost" href="${ctx}/wallet">Lịch sử ví</a></p>
</form>

<h2>Lịch sử yêu cầu nạp</h2>
<div class="panel table-wrap">
  <c:choose>
    <c:when test="${empty requests}"><p class="muted">Chưa có yêu cầu nạp nào.</p></c:when>
    <c:otherwise>
      <table>
        <tr><th>Thời gian</th><th>Gói kim cương</th><th>Số tiền</th><th>Phương thức</th><th>Trạng thái</th></tr>
        <c:forEach var="r" items="${requests}">
          <tr>
            <td><fmt:formatDate value="${r.createdAt}" pattern="dd/MM/yyyy HH:mm"/></td>
            <td>+<fmt:formatNumber value="${r.diamonds}"/> kim cương</td>
            <td><fmt:formatNumber value="${r.amountVnd}"/>đ</td>
            <td><c:out value="${r.method}"/></td>
            <td>
              <c:choose>
                <c:when test="${r.status == 'PENDING'}"><span style="color:#f59e0b;font-weight:bold">Chờ Admin duyệt</span></c:when>
                <c:when test="${r.status == 'APPROVED'}"><span class="tx-plus" style="font-weight:bold">Đã duyệt</span></c:when>
                <c:otherwise><span class="tx-minus">Từ chối</span></c:otherwise>
              </c:choose>
            </td>
          </tr>
        </c:forEach>
      </table>
    </c:otherwise>
  </c:choose>
</div>
<%@ include file="common/footer.jspf" %>