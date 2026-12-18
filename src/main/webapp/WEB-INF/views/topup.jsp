<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Nạp game"/>
<%@ include file="common/header.jspf" %>
<h1>Nạp game</h1>
<p>Số dư kim cương: <span class="coin gem" style="font-size:2rem"><img src="${ctx}/assets/ui/DiamondIcon.svg" alt="Kim cương" style="height:30px"><fmt:formatNumber value="${sessionScope.user.diamonds}"/></span></p>

<form id="topupForm" class="panel" method="post" action="${ctx}/topup" style="margin-bottom:26px">
  <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
  <h3>Chọn gói kim cương</h3>
  <p class="muted">Kim cương dùng để mua mèo huyền thoại. Sau khi quét QR và bấm Hoàn tất, Admin sẽ kiểm tra và duyệt cộng kim cương vào tài khoản của bạn.</p>
  <div class="packs" role="radiogroup" aria-label="Gói kim cương">
    <c:forEach var="k" items="${packs}">
      <label class="pack">
        <input type="radio" name="pack" value="${k[0]}"
               data-diamonds="${k[1] + k[4]}"
               data-amount="${k[2]}" required>
        <span class="box"><img src="${ctx}/assets/ui/ShopIcon${k[3]}.png" alt="">
          <span class="coin gem" style="display:flex;justify-content:center"><img src="${ctx}/assets/ui/DiamondIcon.svg" alt="">+<fmt:formatNumber value="${k[1]}"/></span>
          <span class="bonus"><c:if test="${k[4] > 0}">Tặng thêm +${k[4]}</c:if></span>
          <span class="muted"><fmt:formatNumber value="${k[2]}"/>đ</span></span></label>
    </c:forEach>
  </div>
  <label>Phương thức thanh toán</label>
  <div class="methods">
    <label><input type="radio" name="method" value="MOMO" required><span>Ví MoMo</span></label>
    <label><input type="radio" name="method" value="BANK"><span>Thẻ ngân hàng</span></label>
    <label><input type="radio" name="method" value="QR"><span>Quét mã QR</span></label>
  </div>
  <p><button id="btnOpenQr" class="btn btn-green" type="button">Gửi yêu cầu nạp</button>
     <a class="btn btn-ghost" href="${ctx}/wallet">Lịch sử ví</a></p>
</form>

<!-- Modal hiển thị mã QR tương ứng gói nạp -->
<div id="qrModal" style="display:none;position:fixed;inset:0;background:rgba(0,0,0,0.7);z-index:999;align-items:center;justify-content:center;padding:16px">
  <div class="panel" style="max-width:400px;width:100%;text-align:center;position:relative">
    <h3 style="margin-top:0">Quét mã QR thanh toán</h3>
    <p class="muted" style="margin-bottom:8px">
      Gói: <strong id="qrDiamonds" style="color:#38bdf8"></strong> kim cương &middot;
      Số tiền: <strong id="qrAmount" style="color:#f59e0b"></strong>
    </p>
    <p class="muted" style="font-size:0.85rem;margin-top:0">
      Phương thức: <strong id="qrMethod"></strong> &middot;
      Nội dung CK: <strong id="qrNote" style="color:#fff"></strong>
    </p>
    <div style="background:#fff;padding:12px;border-radius:12px;display:inline-block;margin:8px 0 14px">
      <img id="qrImage" src="" alt="Mã QR thanh toán" style="width:220px;height:220px;object-fit:contain;display:block">
    </div>
    <p class="muted" style="font-size:0.82rem;margin:0 0 14px">
      Sau khi chuyển khoản xong, bấm <strong>Hoàn tất</strong> để gửi yêu cầu cho Admin duyệt.
    </p>
    <div style="display:flex;gap:8px;justify-content:center">
      <button id="btnConfirmTopup" class="btn btn-green" type="button">Hoàn tất</button>
      <button id="btnCloseQr" class="btn btn-ghost" type="button">Hủy</button>
    </div>
  </div>
</div>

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
                <c:when test="${r.status == 'PENDING'}"><span class="status off">Chờ Admin duyệt</span></c:when>
                <c:when test="${r.status == 'APPROVED'}"><span class="status">Đã duyệt</span></c:when>
                <c:otherwise><span class="status locked">Từ chối</span></c:otherwise>
              </c:choose>
            </td>
          </tr>
        </c:forEach>
      </table>
    </c:otherwise>
  </c:choose>
</div>

<script>
  (function () {
    const form = document.getElementById('topupForm');
    const modal = document.getElementById('qrModal');
    const btnOpen = document.getElementById('btnOpenQr');
    const btnConfirm = document.getElementById('btnConfirmTopup');
    const btnClose = document.getElementById('btnCloseQr');

    // Thay thông tin tài khoản nhận tiền thật của bạn tại đây (dùng cho VietQR)
    const BANK_ID = 'MB';              // VD: MB, VCB, TCB, BIDV, ACB...
    const ACCOUNT_NO = '0123456789';   // Số tài khoản nhận tiền
    const ACCOUNT_NAME = 'CAT DEFENDER'; // Tên chủ tài khoản (không dấu)
    const USERNAME = '<c:out value="${sessionScope.user.username}"/>';

    const methodLabels = { MOMO: 'Ví MoMo', BANK: 'Thẻ ngân hàng', QR: 'Quét mã QR' };

    btnOpen.addEventListener('click', function () {
      const pack = form.querySelector('input[name="pack"]:checked');
      const method = form.querySelector('input[name="method"]:checked');
      if (!pack || !method) {
        alert('Vui lòng chọn gói kim cương và phương thức thanh toán.');
        return;
      }
      const diamonds = pack.dataset.diamonds;
      const amount = Number(pack.dataset.amount);
      const note = 'NAP ' + USERNAME + ' ' + diamonds + 'KC';

      document.getElementById('qrDiamonds').textContent = '+' + Number(diamonds).toLocaleString('vi-VN');
      document.getElementById('qrAmount').textContent = amount.toLocaleString('vi-VN') + 'đ';
      document.getElementById('qrMethod').textContent = methodLabels[method.value] || method.value;
      document.getElementById('qrNote').textContent = note;

      // Tự sinh mã QR động theo đúng số tiền và nội dung chuyển khoản qua VietQR
      const qrUrl = 'https://img.vietqr.io/image/' + BANK_ID + '-' + ACCOUNT_NO + '-compact2.png'
        + '?amount=' + amount
        + '&addInfo=' + encodeURIComponent(note)
        + '&accountName=' + encodeURIComponent(ACCOUNT_NAME);
      document.getElementById('qrImage').src = qrUrl;

      modal.style.display = 'flex';
    });

    btnClose.addEventListener('click', function () {
      modal.style.display = 'none';
    });

    // Bấm bên ngoài hộp thoại cũng đóng modal
    modal.addEventListener('click', function (e) {
      if (e.target === modal) modal.style.display = 'none';
    });

    // Bấm Hoàn tất -> gửi form lên TopupServlet để tạo đơn PENDING cho Admin duyệt
    btnConfirm.addEventListener('click', function () {
      btnConfirm.disabled = true;
      btnConfirm.textContent = 'Đang gửi...';
      form.submit();
    });
  })();
</script>
<%@ include file="common/footer.jspf" %>