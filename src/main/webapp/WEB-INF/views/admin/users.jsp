<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Quản trị người dùng"/>
<%@ include file="../common/header.jspf" %>
<h1>Quản trị</h1>
<%@ include file="nav.jspf" %>
<p class="muted">Tổng cộng ${users.size()} tài khoản.</p>
<div class="panel table-wrap">
  <table>
    <tr>
      <th>ID</th>
      <th>Tài khoản</th>
      <th style="white-space:nowrap">Vai trò</th>
      <th style="white-space:nowrap">Trạng thái</th>
      <th class="right" style="white-space:nowrap">Xu</th>
      <th class="right" style="white-space:nowrap">KC</th>
      <th class="right" style="white-space:nowrap">Mèo</th>
      <th style="white-space:nowrap">Ngày tạo</th>
      <th style="white-space:nowrap">Thao tác</th>
    </tr>
    <c:forEach var="u" items="${users}">
      <tr>
        <td>${u.id}</td>
        <td>
          <strong><c:out value="${u.username}"/></strong> — <c:out value="${u.fullName}"/>
          <c:if test="${not empty u.email}">
            <br><span class="muted" style="font-size:0.85em"><c:out value="${u.email}"/></span>
          </c:if>
        </td>
        <td style="white-space:nowrap">
          <span class="status ${u.admin ? '' : 'off'}" style="display:inline-block;white-space:nowrap">
            ${u.admin ? 'Quản trị' : 'Người chơi'}
          </span>
        </td>
        <td style="white-space:nowrap">
          <span class="status ${u.locked ? 'locked' : ''}" style="display:inline-block;white-space:nowrap">
            ${u.locked ? 'Đã khóa' : 'Hoạt động'}
          </span>
        </td>
        <td class="right" style="white-space:nowrap"><fmt:formatNumber value="${u.coins}"/></td>
        <td class="right" style="white-space:nowrap"><fmt:formatNumber value="${u.diamonds}"/></td>
        <td class="right" style="white-space:nowrap">${u.ownedCount}</td>
        <td style="white-space:nowrap"><fmt:formatDate value="${u.createdAt}" pattern="dd/MM/yyyy HH:mm"/></td>
        <td style="white-space:nowrap">
          <form method="post" action="${ctx}/admin/users" style="display:flex;gap:4px;align-items:center;margin-bottom:4px">
            <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
            <input type="hidden" name="id" value="${u.id}">
            <input type="hidden" name="action" value="gift">
            <input type="number" name="diamonds" min="1" max="1000000" placeholder="Số KC" required style="width:72px;padding:4px 6px">
            <input type="text" name="note" placeholder="Lý do" maxlength="100" style="width:90px;padding:4px 6px">
            <button class="btn btn-sm btn-green" type="submit" style="white-space:nowrap">+ Tặng KC</button>
          </form>
          <c:if test="${!u.admin}">
            <form method="post" action="${ctx}/admin/users"
                  onsubmit="return confirm('${u.locked ? 'Mở khóa' : 'Khóa'} tài khoản ${u.username}?')">
              <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
              <input type="hidden" name="id" value="${u.id}">
              <input type="hidden" name="action" value="${u.locked ? 'unlock' : 'lock'}">
              <button class="btn btn-sm ${u.locked ? 'btn-green' : 'btn-danger'}" type="submit" style="white-space:nowrap">
                ${u.locked ? 'Mở khóa' : 'Khóa'}
              </button>
            </form>
          </c:if>
        </td>
      </tr>
    </c:forEach>
  </table>
</div>
<%@ include file="../common/footer.jspf" %>