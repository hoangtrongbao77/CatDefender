<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Nhân vật"/>
<%@ include file="../common/header.jspf" %>
<h1>${p.id > 0 ? 'Sửa nhân vật' : 'Thêm nhân vật'}</h1>
<%@ include file="nav.jspf" %>
<form class="panel" method="post" action="${ctx}/admin/products" style="max-width:640px">
  <c:if test="${not empty error}"><div class="alert alert-error"><c:out value="${error}"/></div></c:if>
  <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
  <input type="hidden" name="id" value="${p.id}">
  <label for="n">Tên</label>
  <input id="n" type="text" name="name" value="<c:out value='${p.name}'/>" required maxlength="80">
  <label for="c">Danh mục</label>
  <select id="c" name="categoryId" required>
    <option value="">-- chọn --</option>
    <c:forEach var="c" items="${categories}"><option value="${c.id}" ${c.id == p.categoryId ? 'selected' : ''}><c:out value="${c.name}"/>${c.diamondOnly ? ' (bán bằng kim cương)' : ''}</option></c:forEach>
  </select>
  <label for="d">Mô tả</label>
  <textarea id="d" name="description" rows="3" maxlength="500"><c:out value="${p.description}"/></textarea>
  <div class="two">
    <div><label for="pr">Giá</label><input id="pr" type="number" name="price" min="0" max="1000000" value="${p.price}" required></div>
    <div><label for="s">Hình mèo (1-15)</label><input id="s" type="number" name="spriteId" min="1" max="15" value="${p.spriteId}" required></div>
    <div><label for="dm">Sát thương</label><input id="dm" type="number" name="damage" min="1" max="1000" value="${p.damage}" required></div>
    <div><label for="fr">Thời gian giữa 2 phát bắn (ms)</label><input id="fr" type="number" name="fireRateMs" min="100" max="5000" value="${p.fireRateMs}" required></div>
  </div>
  <label class="check"><input type="checkbox" name="active" value="1" ${p.active ? 'checked' : ''}> Đang bán</label>
  <p><button class="btn btn-green" type="submit">Lưu</button> <a class="btn btn-ghost" href="${ctx}/admin/products">Hủy</a></p>
</form>
<%@ include file="../common/footer.jspf" %>
