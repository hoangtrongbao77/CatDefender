<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Quản trị người dùng"/>
<%@ include file="../common/header.jspf" %>
<h1>Quản trị</h1>
<%@ include file="nav.jspf" %>
<p class="muted">Tổng cộng ${users.size()} tài khoản.</p>
<div class="panel table-wrap">
  <table>
    <tr><th>ID</th><th>Tên đăng nhập</th><th>Họ tên</th><th>Email</th><th>Vai trò</th><th>Trạng thái</th><th class="right">Xu</th><th class="right">Kim cương</th><th class="right">Số mèo</th><th>Ngày tạo</th><th>Thao tác</th></tr>
    <c:forEach var="u" items="${users}">
      <tr>
        <td>${u.id}</td>
        <td><c:out value="${u.username}"/></td>
        <td><c:out value="${u.fullName}"/></td>
        <td><c:out value="${u.email}"/></td>
        <td><span class="status ${u.admin ? '' : 'off'}">${u.admin ? 'Quản trị' : 'Người chơi'}</span></td>
        <td><span class="status ${u.locked ? 'locked' : ''}">${u.locked ? 'Đã khóa' : 'Hoạt động'}</span></td>
        <td class="right"><fmt:formatNumber value="${u.coins}"/></td>
        <td class="right"><fmt:formatNumber value="${u.diamonds}"/></td>
        <td class="right">${u.ownedCount}</td>
        <td><fmt:formatDate value="${u.createdAt}" pattern="dd/MM/yyyy HH:mm"/></td>
        <td style="white-space:nowrap">
          <form class="inline" method="post" action="${ctx}/admin/users" style="display:inline-flex;gap:4px;align-items:center;margin-right:6px">
            <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
            <input type="hidden" name="id" value="${u.id}">
            <input type="hidden" name="action" value="gift">
            <input type="number" name="diamonds" min="1" max="1000000" placeholder="Số KC" required style="width:76px;padding:4px 6px">
            <input type="text" name="note" placeholder="Lý do (tùy chọn)" maxlength="100" style="width:110px;padding:4px 6px">
            <button class="btn btn-sm btn-green" type="submit">+ Tặng KC</button>
          </form>
          <c:if test="${!u.admin}">
            <form class="inline" method="post" action="${ctx}/admin/users"
                  onsubmit="return confirm('${u.locked ? 'Mở khóa' : 'Khóa'} tài khoản ${u.username}?')">
              <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
              <input type="hidden" name="id" value="${u.id}">
              <input type="hidden" name="action" value="${u.locked ? 'unlock' : 'lock'}">
              <button class="btn btn-sm ${u.locked ? 'btn-green' : 'btn-danger'}" type="submit">${u.locked ? 'Mở khóa' : 'Khóa'}</button>
            </form>
          </c:if>
        </td>
      </tr>
    </c:forEach>
  </table>
</div>
<%@ include file="../common/footer.jspf" %>