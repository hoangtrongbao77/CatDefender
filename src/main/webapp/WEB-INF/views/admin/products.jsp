<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Quản trị nhân vật"/>
<%@ include file="../common/header.jspf" %>
<h1>Quản trị</h1>
<%@ include file="nav.jspf" %>
<p><a class="btn btn-green" href="${ctx}/admin/products?form=new">+ Thêm nhân vật</a></p>
<div class="panel table-wrap">
  <table>
    <tr><th>ID</th><th>Mèo</th><th>Danh mục</th><th>Giá</th><th>Dame</th><th>Tốc độ (ms)</th><th>Trạng thái</th><th></th></tr>
    <c:forEach var="p" items="${products}">
      <tr>
        <td>${p.id}</td>
        <td><img class="mini" src="${ctx}/assets/ui/Uplogo${p.spriteId}.png" alt=""><c:out value="${p.name}"/></td>
        <td><c:out value="${p.categoryName}"/></td>
        <td><fmt:formatNumber value="${p.price}"/> ${p.diamondOnly ? 'kim cương' : 'xu'}</td>
        <td>${p.damage}</td><td>${p.fireRateMs}</td>
        <td><span class="status ${p.active ? '' : 'off'}">${p.active ? 'Đang bán' : 'Đã ẩn'}</span></td>
        <td class="right">
          <a class="btn btn-sm btn-ghost" href="${ctx}/admin/products?form=${p.id}">Sửa</a>
          <form class="inline" method="post" action="${ctx}/admin/products">
            <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
            <input type="hidden" name="action" value="toggle"><input type="hidden" name="id" value="${p.id}">
            <input type="hidden" name="active" value="${p.active ? '0' : '1'}">
            <button class="btn btn-sm ${p.active ? 'btn-danger' : 'btn-green'}" type="submit">${p.active ? 'Ẩn' : 'Bán lại'}</button>
          </form>
        </td>
      </tr>
    </c:forEach>
  </table>
</div>
<%@ include file="../common/footer.jspf" %>
