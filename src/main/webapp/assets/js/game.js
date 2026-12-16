/* Cat Defender - game canvas. Meo (da mua tu shop) ban zombie dang tien toi buc tuong. */
(() => {
  'use strict';
  const cv = document.getElementById('game');
  const g = cv.getContext('2d');
  const BASE = cv.dataset.base, CSRF = cv.dataset.csrf;
  const W = cv.width, H = cv.height;

  const LANES = [200, 270, 340, 410, 480];       // y cua chan nhan vat theo lan
  const CAT_X = 120, WALL_X = 215, SPAWN_X = W + 60;
  const MAX_WAVE = 5, WALL_MAX = 250, MAX_TEAM = 5;
  const REG = ['reg1', 'reg2', 'reg3', 'reg4', 'reg5', 'reg6', 'reg7', 'reg8'];
  const BOSS_WAVES = { 3: { key: 'boss1', hp: 500, speed: 20, dmg: 15 }, 5: { key: 'boss7', hp: 1200, speed: 15, dmg: 20 } };
  const WAVE_COUNT = [0, 8, 12, 16, 20, 24];      // so quai thuong moi dot (chi so = so dot)
  const WAVE_HP    = [0, 80, 120, 160, 200, 240]; // mau quai thuong moi dot

  const $ = id => document.getElementById(id);
  const menu = $('menu'), picker = $('picker'), startBtn = $('startBtn'), result = $('result');

  let meta = null, loadout = null, selected = [];
  const done = {};                                 // file -> HTMLImageElement da tai xong
  const img = file => done[file];

  /* ---------- tai du lieu ---------- */
  const loadImg = file => done[file] ? Promise.resolve(done[file]) : new Promise((res, rej) => {
    const im = new Image();
    im.onload = () => { done[file] = im; res(im); };
    im.onerror = () => rej(new Error(file));
    im.src = file;
  });
  const sprite = f => BASE + '/assets/sprites/' + f;

  async function init() {
    try {
      const [m, l] = await Promise.all([
        fetch(sprite('meta.json')).then(r => r.json()),
        fetch(BASE + '/api/game/loadout', { credentials: 'same-origin' }).then(r => r.json())
      ]);
      meta = m; loadout = l;
    } catch (e) {
      picker.textContent = 'Không tải được dữ liệu game. Hãy thử tải lại trang.'; return;
    }
    buildPicker();
  }

  function buildPicker() {
    picker.innerHTML = '';
    const sorted = [...loadout.cats].sort((a, b) => b.damage / b.rate - a.damage / a.rate);
    selected = sorted.slice(0, MAX_TEAM).map(c => c.id);
    loadout.cats.forEach(c => {
      const b = document.createElement('button');
      b.type = 'button'; b.className = 'pick'; b.dataset.id = c.id;
      const img = document.createElement('img');
      img.src = sprite('cat' + c.sprite + '_thumb.png'); img.alt = '';
      const name = document.createElement('strong'); name.textContent = c.name;
      const st = document.createElement('small'); st.textContent = Math.round(c.damage * 1000 / c.rate) + ' DPS';
      b.append(img, name, st);
      b.addEventListener('click', () => {
        const i = selected.indexOf(c.id);
        if (i >= 0) selected.splice(i, 1); else if (selected.length < MAX_TEAM) selected.push(c.id);
        refreshPicker();
      });
      picker.appendChild(b);
    });
    refreshPicker();
  }
  function refreshPicker() {
    picker.querySelectorAll('.pick').forEach(b => b.setAttribute('aria-pressed', selected.includes(+b.dataset.id)));
    startBtn.disabled = selected.length === 0;
  }

  /* ---------- trang thai tran dau ---------- */
  let S = null, raf = 0, last = 0;

  async function startGame() {
    startBtn.disabled = true; startBtn.textContent = 'Đang tải...';
    const team = selected.map(id => loadout.cats.find(c => c.id === id));
    const files = [];
    team.forEach(c => { const m = meta.cats[c.sprite]; files.push(m.idle.file, m.shoot.file); });
    REG.forEach(k => ['walk', 'attack', 'dead'].forEach(a => files.push(meta.enemies[k][a].file)));
    Object.values(BOSS_WAVES).forEach(b => ['walk', 'attack', 'dead'].forEach(a => files.push(meta.enemies[b.key][a].file)));
    files.push(meta.fx.explosion.file, meta.fx.shoot.file);
    try {
      await Promise.all([...new Set(files)].map(f => loadImg(sprite(f))));
      await loadImg(BASE + '/assets/ui/WallIcon.png');
      const r = await fetch(BASE + '/api/game/start', { method: 'POST', credentials: 'same-origin', headers: { 'X-CSRF-Token': CSRF } });
      if (!r.ok) throw new Error('start');
    } catch (e) {
      startBtn.textContent = 'Bắt đầu'; startBtn.disabled = false;
      alert('Không bắt đầu được lượt chơi. Hãy thử lại.'); return;
    }
    startBtn.textContent = 'Bắt đầu';
    menu.classList.add('hidden');
    S = {
      t: 0, wave: 0, kills: 0, wall: WALL_MAX, shake: 0,
      phase: 'banner', phaseT: 0, toSpawn: [], spawnT: 0,
      enemies: [], bullets: [], fx: [], over: false, win: false,
      cats: team.map((c, i) => ({ def: c, lane: i, cd: 0.4 + i * 0.12, shootT: 99, m: meta.cats[c.sprite] }))
    };
    nextWave();
    last = performance.now();
    cancelAnimationFrame(raf); raf = requestAnimationFrame(loop);
  }

  function nextWave() {
    S.wave++; S.phase = 'banner'; S.phaseT = 0;
    const w = S.wave, count = WAVE_COUNT[w], hp = WAVE_HP[w];
    const pool = REG.slice(0, Math.min(REG.length, 2 + Math.floor(w * 1.5)));
    S.toSpawn = [];
    for (let i = 0; i < count; i++) {
      S.toSpawn.push({ key: pool[Math.floor(Math.random() * pool.length)], hp: hp,
        speed: 34 + Math.random() * 22 + w * 3, dmg: 6 + w, boss: false });
    }
    const b = BOSS_WAVES[w];
    if (b) S.toSpawn.splice(Math.floor(count / 2), 0, { key: b.key, hp: b.hp, speed: b.speed, dmg: b.dmg, boss: true });
    S.spawnGap = Math.max(0.65, 1.7 - 0.18 * w); S.spawnT = 0;
  }

  function spawn(d) {
    const lane = Math.floor(Math.random() * LANES.length);
    S.enemies.push({ ...d, max: d.hp, lane, x: SPAWN_X, state: 'walk', t: Math.random(), scale: d.boss ? 1.55 : 1.25 });
  }

  /* ---------- cap nhat ---------- */
  function update(dt) {
    S.t += dt; S.phaseT += dt; S.shake = Math.max(0, S.shake - dt * 4);

    if (S.phase === 'banner') {
      if (S.phaseT > 2.4) { S.phase = 'fight'; S.phaseT = 0; }
    } else {
      S.spawnT -= dt;
      if (S.toSpawn.length && S.spawnT <= 0) { spawn(S.toSpawn.shift()); S.spawnT = S.spawnGap; }
      const alive = S.enemies.some(e => e.state !== 'dead');
      if (!S.toSpawn.length && !alive) {
        if (S.wave >= MAX_WAVE) return end(true); else nextWave();
      }
    }

    // meo ban
    for (const c of S.cats) {
      c.shootT += dt; c.cd -= dt;
      if (c.cd > 0 || S.phase === 'banner') continue;
      const cx = CAT_X + 40, cy = LANES[c.lane] - 40;
      let best = null, bd = 1e9;
      for (const e of S.enemies) {
        if (e.state === 'dead' || e.x > W - 10) continue;
        const d = Math.hypot(e.x - cx, LANES[e.lane] - 30 - cy);
        if (d < bd) { bd = d; best = e; }
      }
      if (!best) continue;
      const tx = best.x, ty = LANES[best.lane] - 30 * best.scale, ang = Math.atan2(ty - cy, tx - cx);
      S.bullets.push({ x: cx, y: cy, vx: Math.cos(ang) * 640, vy: Math.sin(ang) * 640, dmg: c.def.damage });
      c.cd = c.def.rate / 1000; c.shootT = 0;
      S.fx.push({ type: 'shoot', x: cx + 6, y: cy, t: 0, rot: ang });
    }

    // dan
    for (const b of S.bullets) {
      b.x += b.vx * dt; b.y += b.vy * dt;
      for (const e of S.enemies) {
        if (e.state === 'dead') continue;
        const ey = LANES[e.lane] - 30 * e.scale, rx = 26 * e.scale, ry = 34 * e.scale;
        if (Math.abs(b.x - e.x) < rx && Math.abs(b.y - ey) < ry) {
          e.hp -= b.dmg; b.dead = true;
          S.fx.push({ type: 'boom', x: b.x, y: b.y, t: 0, s: e.boss ? 0.3 : 0.22 });
          if (e.hp <= 0) { e.state = 'dead'; e.t = 0; S.kills++; }
          break;
        }
      }
      if (b.x > W + 30 || b.x < -30 || b.y < -30 || b.y > H + 30) b.dead = true;
    }
    S.bullets = S.bullets.filter(b => !b.dead);

    // quai
    for (const e of S.enemies) {
      e.t += dt;
      if (e.state === 'walk') {
        e.x -= e.speed * dt;
        if (e.x <= WALL_X + 30) { e.state = 'attack'; e.t = 0; }
      } else if (e.state === 'attack') {
        S.wall -= e.dmg * dt; S.shake = Math.max(S.shake, 0.25);
      }
    }
    S.enemies = S.enemies.filter(e => !(e.state === 'dead' && e.t > 2.2));
    S.fx.forEach(f => f.t += dt);
    S.fx = S.fx.filter(f => f.t < (f.type === 'boom' ? 0.55 : 0.35));
    if (S.wall <= 0) { S.wall = 0; end(false); }
  }

  /* ---------- ve ---------- */
  function drawBackground() {
    const road = g.createLinearGradient(0, 110, 0, H);
    road.addColorStop(0, '#3d4d5f'); road.addColorStop(1, '#2a3745');
    g.fillStyle = road; g.fillRect(0, 0, W, H);
    // tuong gach tren cung
    g.fillStyle = '#53493d'; g.fillRect(0, 0, W, 112);
    g.fillStyle = '#463d33';
    for (let x = 0; x < W; x += 96) { g.fillRect(x, 0, 4, 112); }
    for (let y = 28; y < 112; y += 28) g.fillRect(0, y, W, 3);
    g.fillStyle = '#2b2620'; g.fillRect(0, 108, W, 8);
    // vach lan duong
    g.strokeStyle = 'rgba(255,255,255,.10)'; g.lineWidth = 3; g.setLineDash([26, 22]);
    for (let i = 0; i < LANES.length - 1; i++) {
      const y = (LANES[i] + LANES[i + 1]) / 2 + 6; g.beginPath(); g.moveTo(0, y); g.lineTo(W, y); g.stroke();
    }
    g.setLineDash([]);
    // vung dat meo
    g.fillStyle = 'rgba(0,0,0,.18)'; g.fillRect(0, 116, WALL_X - 30, H - 116);
  }

  function draw() {
    g.save();
    if (S && S.shake > 0) g.translate((Math.random() - .5) * 5 * S.shake, (Math.random() - .5) * 5 * S.shake);
    drawBackground();
    if (S) {
      drawWallImages(0.35 + 0.65 * (S.wall / WALL_MAX));
      // vat the: sap xep theo lan de chong lap dung thu tu
      const items = [];
      S.cats.forEach(c => items.push({ y: LANES[c.lane], f: () => drawCat(c) }));
      S.enemies.forEach(e => items.push({ y: LANES[e.lane] + (e.state === 'dead' ? -5 : 0), f: () => drawEnemy(e) }));
      items.sort((a, b) => a.y - b.y).forEach(it => it.f());
      S.bullets.forEach(b => {
        g.fillStyle = '#ffe27a'; g.strokeStyle = '#ff9d1c'; g.lineWidth = 3;
        g.beginPath(); g.arc(b.x, b.y, 5, 0, 7); g.fill(); g.stroke();
      });
      S.fx.forEach(drawFx);
      drawHud();
    }
    g.restore();
  }

  function drawWallImages(alpha) {
    const im = done[BASE + '/assets/ui/WallIcon.png']; if (!im) return;
    g.globalAlpha = alpha;
    LANES.forEach(y => g.drawImage(im, WALL_X - 38, y - 58, 66, 66));
    g.globalAlpha = 1;
  }
  function drawCat(c) {
    const shootM = c.m.shoot, idleM = c.m.idle;
    const shooting = c.shootT < shootM.n / 24;
    const m = shooting ? shootM : idleM;
    const i = shooting ? Math.min(shootM.n - 1, Math.floor(c.shootT * 24)) : Math.floor(S.t * 10 + c.lane * 3) % idleM.n;
    const im = img(sprite(m.file)); if (!im) return;
    const sc = 0.9, w = m.w * sc, h = m.h * sc;
    g.drawImage(im, i * m.w, 0, m.w, m.h, CAT_X - w / 2, LANES[c.lane] + 8 - h, w, h);
  }
  function drawEnemy(e) {
    const set = meta.enemies[e.key];
    const m = set[e.state], im = img(sprite(m.file)); if (!im) return;
    const i = e.state === 'dead' ? Math.min(m.n - 1, Math.floor(e.t * 18)) : Math.floor(e.t * 15) % m.n;
    const w = m.w * e.scale, h = m.h * e.scale, y = LANES[e.lane] + 8;
    if (e.state === 'dead' && e.t > 1.6) g.globalAlpha = Math.max(0, 1 - (e.t - 1.6) / 0.6);
    g.drawImage(im, i * m.w, 0, m.w, m.h, e.x - w / 2, y - h, w, h);
    g.globalAlpha = 1;
    if (e.state !== 'dead') {
      const bw = 46 * e.scale, bx = e.x - bw / 2, by = y - h - 6;
      g.fillStyle = '#0008'; g.fillRect(bx - 1, by - 1, bw + 2, 7);
      g.fillStyle = e.boss ? '#ff6a3d' : '#8dc63f'; g.fillRect(bx, by, bw * Math.max(0, e.hp / e.max), 5);
    }
  }
  function drawFx(f) {
    if (f.type === 'boom') {
      const m = meta.fx.explosion, im = img(sprite(m.file)); if (!im) return;
      const i = Math.min(m.n - 1, Math.floor(f.t * 38)), w = m.w * f.s, h = m.h * f.s;
      g.drawImage(im, i * m.w, 0, m.w, m.h, f.x - w / 2, f.y - h / 2, w, h);
    } else {
      const m = meta.fx.shoot, im = img(sprite(m.file)); if (!im) return;
      const i = Math.min(m.n - 1, Math.floor(f.t * 45));
      g.save(); g.translate(f.x, f.y); g.rotate(f.rot);
      g.drawImage(im, i * m.w, 0, m.w, m.h, 0, -m.h * 0.35 / 2, m.w * 0.7, m.h * 0.35);
      g.restore();
    }
  }
  function txt(s, x, y, size, color, align = 'left') {
    g.font = '800 ' + size + 'px "Baloo 2", "Nunito", sans-serif'; g.textAlign = align; g.textBaseline = 'middle';
    g.lineWidth = 5; g.strokeStyle = '#1a1208'; g.strokeText(s, x, y); g.fillStyle = color; g.fillText(s, x, y);
  }
  function drawHud() {
    // thanh mau tuong
    const bx = 24, by = 22, bw = 280, bh = 22, p = S.wall / WALL_MAX;
    g.fillStyle = '#0009'; g.fillRect(bx - 3, by - 3, bw + 6, bh + 6);
    g.fillStyle = p > .5 ? '#8dc63f' : p > .25 ? '#ffb02e' : '#e65a50'; g.fillRect(bx, by, bw * p, bh);
    txt('TƯỜNG ' + Math.ceil(S.wall) + '/' + WALL_MAX, bx + 8, by + bh / 2 + 1, 20, '#fff');
    txt('WAVE ' + Math.min(S.wave, MAX_WAVE) + '/' + MAX_WAVE, W / 2, 36, 34, '#ffd23f', 'center');
    txt('HẠ ' + S.kills, W - 24, 36, 30, '#fff', 'right');
    if (S.phase === 'banner') {
      g.fillStyle = 'rgba(0,0,0,.35)'; g.fillRect(0, H / 2 - 60, W, 120);
      txt('ĐỢT ' + S.wave, W / 2, H / 2 - 12, 64, '#ffd23f', 'center');
      txt(BOSS_WAVES[S.wave] ? '⚠ BOSS XUẤT HIỆN!' : 'Chuẩn bị chiến đấu', W / 2, H / 2 + 34, 30, BOSS_WAVES[S.wave] ? '#ff7a5c' : '#fff', 'center');
    }
  }

  /* ---------- vong lap + ket thuc ---------- */
  function loop(now) {
    const dt = Math.min(0.05, (now - last) / 1000); last = now;
    if (S && !S.over) update(dt);
    draw();
    if (S && !S.over) raf = requestAnimationFrame(loop);
  }

    async function end(win) {
      if (S.over) return;
      S.over = true; S.win = win;
      draw();
      $('resCard').className = 'result-card ' + (win ? 'win' : 'lose');
      $('resTitle').textContent = win ? 'Chiến thắng!' : 'Tường đã thất thủ';
      // so sao theo mau tuong con lai (chi de trang tri; thuong xu van do server tinh)
      const pct = S.wall / WALL_MAX;
      const stars = win ? (pct >= 0.66 ? 3 : pct >= 0.33 ? 2 : 1) : 0;
      $('resStars').innerHTML = [1, 2, 3].map(i =>
        '<span class="star' + (i <= stars ? ' on' : '') + '" style="animation-delay:' + (0.25 + i * 0.18) + 's">★</span>').join('');
      $('resWave').textContent = S.wave + '/' + MAX_WAVE;
      $('resKills').textContent = S.kills;
      $('resReward').textContent = '...';
      $('resText').textContent = 'Đang gửi kết quả...';
      result.classList.remove('hidden');
      try {
        const body = new URLSearchParams({ wave: S.wave, kills: S.kills, win: win ? '1' : '0' });
        const r = await fetch(BASE + '/api/game/finish', {
        method: 'POST', credentials: 'same-origin', body,
        headers: { 'X-CSRF-Token': CSRF, 'Content-Type': 'application/x-www-form-urlencoded' }
      });
        const d = await r.json();
        if (!d.ok) throw new Error(d.error || 'finish');
        $('resWave').textContent = d.wave + '/' + MAX_WAVE;
        $('resKills').textContent = d.kills;
        $('resReward').textContent = '+' + Number(d.reward).toLocaleString('vi-VN');
        $('resText').textContent = 'Số dư hiện tại: ' + Number(d.balance).toLocaleString('vi-VN') + ' xu';
      } catch (e) {
        $('resReward').textContent = '0';
        $('resText').textContent = 'Không ghi nhận được kết quả (' + e.message + ').';
      }
    }

  startBtn.addEventListener('click', startGame);
  $('againBtn').addEventListener('click', () => location.reload());
  init();
})();
