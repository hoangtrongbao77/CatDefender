<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Quản trị danh mục"/>
<%@ include file="../common/header.jspf" %>
<h1>Quản trị viên</h1>
<%@ include file="nav.jspf" %>
<div class="two">
  <div class="panel table-wrap">
    <table>
      <tr><th>Thứ tự</th><th>Tên</th><th>Mô tả</th><th>Loại tiền</th><th></th></tr>
      <c:forEach var="c" items="${categories}">
        <tr>
          <td>${c.sortOrder}</td><td><c:out value="${c.name}"/></td><td class="muted"><c:out value="${c.description}"/></td>
          <td>${c.diamondOnly ? 'Kim cương' : 'Xu'}</td>
          <td class="right">
            <a class="btn btn-sm btn-ghost" href="${ctx}/admin/categories?edit=${c.id}">Sửa</a>
            <form class="inline" method="post" action="${ctx}/admin/categories">
              <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
              <input type="hidden" name="action" value="delete"><input type="hidden" name="id" value="${c.id}">
              <button class="btn btn-sm btn-danger" type="submit">Xóa</button>
            </form>
          </td>
        </tr>
      </c:forEach>
    </table>
  </div>
    
  <form class="panel" method="post" action="${ctx}/admin/categories">
    <h3>${not empty editing ? 'Sửa danh mục' : 'Thêm danh mục'}</h3>
    <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
    <input type="hidden" name="action" value="save">
    <input type="hidden" name="id" value="${not empty editing ? editing.id : 0}">
    <label for="n">Tên</label>
    <input id="n" type="text" name="name" value="<c:out value='${editing.name}'/>" required maxlength="80">
    <label for="d">Mô tả</label>
    <input id="d" type="text" name="description" value="<c:out value='${editing.description}'/>" maxlength="255">
    <label for="o">Thứ tự hiển thị</label>
    <input id="o" type="number" name="sortOrder" value="${not empty editing ? editing.sortOrder : 0}">
    <label class="check"><input type="checkbox" name="diamondOnly" value="1" ${not empty editing && editing.diamondOnly ? 'checked' : ''}> Chỉ bán bằng kim cương (mèo huyền thoại)</label>
    <p><button class="btn btn-green" type="submit">Lưu</button>
      <c:if test="${not empty editing}"><a class="btn btn-ghost" href="${ctx}/admin/categories">Hủy</a></c:if></p>
  </form>
</div>
<%@ include file="../common/footer.jspf" %>
