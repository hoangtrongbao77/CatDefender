<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Chơi game"/>
<%@ include file="common/header.jspf" %>
<h1>Thủ thành cùng đội mèo</h1>
<div class="gamebox">
  <div class="canvas-holder">
    <canvas id="game" width="960" height="540" data-base="${ctx}" data-csrf="${sessionScope.csrf}"
            aria-label="Màn chơi: mèo bắn zombie"></canvas>

    <div id="menu" class="overlay">
      <h2>Chọn đội hình (tối đa 5 mèo)</h2>
      <div id="picker" class="picker"><span class="muted">Đang tải kho mèo...</span></div>
      <p class="howto">Mèo tự động ngắm bắn quái gần nhất. Bảo vệ bức tường qua 5 đợt, đợt 3 và đợt 5 có boss.
        Hạ càng nhiều quái, thưởng xu càng cao.</p>
      <button id="startBtn" class="btn btn-green" disabled>Bắt đầu</button>
      <a href="${ctx}/shop" class="muted">Cần mèo mạnh hơn? Vào cửa hàng</a>
    </div>

        <div id="result" class="overlay hidden" role="alertdialog" aria-live="polite" aria-labelledby="resTitle">
      <div id="resCard" class="result-card">
        <div class="res-banner"><h2 id="resTitle"></h2></div>
        <div id="resStars" class="res-stars" aria-hidden="true"></div>
        <div class="res-stats">
          <div class="res-stat"><span class="lbl">Đợt đạt được</span><b id="resWave">-</b></div>
          <div class="res-stat"><span class="lbl">Quái đã hạ</span><b id="resKills">-</b></div>
          <div class="res-stat reward"><span class="lbl">Thưởng</span><b><img src="${ctx}/assets/ui/CoinIcon.png" alt="Xu"><span id="resReward">-</span></b></div>
        </div>
        <p id="resText" class="res-note"></p>
        <div class="res-actions">
          <button id="againBtn" class="btn btn-green">Chơi lại</button>
          <a class="btn btn-ghost" href="${ctx}/shop">Cửa hàng</a>
        </div>
      </div>
    </div>
  </div>
  <p class="howto">Thưởng được server tính theo kết quả, tối đa 400 xu mỗi lượt. Chơi tối thiểu 10 giây mới được tính thưởng.</p>
</div>
<script src="${ctx}/assets/js/game.js"></script>
<%@ include file="common/footer.jspf" %>
