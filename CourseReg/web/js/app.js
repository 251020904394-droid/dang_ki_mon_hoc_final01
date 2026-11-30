/* Khung dùng chung cho mọi trang: sidebar phân quyền, thanh trên, gọi API, thông báo. */
const $ = (s, r = document) => r.querySelector(s);
const $$ = (s, r = document) => [...r.querySelectorAll(s)];
const esc = s => String(s ?? '').replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
const token = () => sessionStorage.getItem('t');
const role = () => sessionStorage.getItem('role');
const COLORS = ['#198754', '#0aa2c0', '#7a1f2b', '#6f42c1', '#d97706', '#0d6efd', '#c2255c', '#2b8a3e'];
const DAY_NAMES = { 2: 'Thứ 2', 3: 'Thứ 3', 4: 'Thứ 4', 5: 'Thứ 5', 6: 'Thứ 6', 7: 'Thứ 7', 8: 'Chủ nhật' };

/** Gọi API. Nếu truyền body (chuỗi) thì gửi POST. Hết phiên hoặc sai quyền sẽ điều hướng. */
async function api(path, params = {}, body = null) {
  const q = new URLSearchParams({ t: token() || '', ...params });
  const res = await fetch(path + '?' + q, body == null ? {} : { method: 'POST', body });
  const j = await res.json();
  if (j.auth === false) { sessionStorage.clear(); location.href = '/login.html'; }
  if (j.forbidden === true) { location.href = '/index.html'; }
  return j;
}

let toastTimer;
function toast(ok, msg) {
  let t = $('#toast');
  if (!t) { t = document.createElement('div'); t.id = 'toast'; document.body.appendChild(t); }
  t.className = ok ? 'ok' : 'err'; t.textContent = msg;
  clearTimeout(toastTimer); toastTimer = setTimeout(() => t.className = '', 4500);
}

const STUDENT_NAV = [
  { id: 'home', icon: '🏠', label: 'Trang chủ', href: '/index.html' },
  { id: 'reg', icon: '📝', label: 'Đăng ký trực tuyến', children: [
    { id: 'register', label: 'Đăng ký học', href: '/register.html' },
    { id: 'results', label: 'Tra cứu kết quả đăng ký', href: '/results.html' },
    { id: 'payment', label: 'Học phí & thanh toán', href: '/payment.html' } ] },
  { id: 'tt', icon: '📅', label: 'Thời khóa biểu', children: [
    { id: 'timetable', label: 'Lịch học', href: '/timetable.html' } ] },
];

function navHtml(active) {
  let h = '';
  if (role() === 'ADMIN') {
    h += `<div class="sep">Quản trị hệ thống</div>
      <a class="item ${active === 'admin' ? 'active' : ''}" href="/admin.html">🗂️ Quản lý dữ liệu</a>`;
    return h;
  }
  for (const n of STUDENT_NAV) {
    if (!n.children) {
      h += `<a class="item ${n.id === active ? 'active' : ''}" href="${n.href}">${n.icon} ${n.label}</a>`;
      continue;
    }
    const open = n.children.some(c => c.id === active);
    h += `<div class="group ${open ? 'open' : ''}"><div class="item ${open ? 'active' : ''}" onclick="this.parentNode.classList.toggle('open')">${n.icon} ${n.label}<span class="arrow">›</span></div>
      <div class="sub">${n.children.map(c => `<a class="${c.id === active ? 'active' : ''}" href="${c.href}">${c.label}</a>`).join('')}</div></div>`;
  }
  return h;
}

/** Dựng khung trang và kiểm tra phân quyền trước khi hiển thị. */
async function boot(active, crumbs, cb, opts = {}) {
  if (!token()) { location.href = '/login.html'; return; }
  if (opts.adminOnly && role() !== 'ADMIN') { location.href = '/index.html'; return; }
  if (!opts.adminOnly && role() === 'ADMIN') { location.href = '/admin.html'; return; }

  const content = $('#content');
  const searchHtml = role() === 'ADMIN'
    ? ''
    : `<form class="search" id="searchForm"><input id="gsearch" placeholder="Tìm kiếm học phần..."><button type="submit">🔍</button></form>`;

  document.body.insertAdjacentHTML('afterbegin', `
    <div class="topbar">
      <button class="menu-btn" id="menuBtn">☰ Menu</button>
      <div class="brand"><div class="logo">🎓</div>ĐĂNG KÝ HỌC</div>
      ${searchHtml}
      <div class="spacer"></div>
      <div class="userbox"><div class="ava">👤</div><span id="uName">...</span><button id="logout">Đăng xuất</button></div>
    </div>
    <div class="layout"><nav class="side" id="side">${navHtml(active)}</nav>
      <main class="main" id="mainArea"><div class="crumb">${crumbs.map((c, i) => i === crumbs.length - 1 ? `<b>${esc(c)}</b>` : esc(c) + ' › ').join('')}</div></main></div>`);
  $('#mainArea').appendChild(content);
  $('#menuBtn').onclick = () => {
    if (innerWidth <= 900) $('#side').classList.toggle('open');
    else { $('#side').classList.toggle('closed'); $('#mainArea').classList.toggle('wide'); }
  };
  $('#logout').onclick = () => { sessionStorage.clear(); location.href = '/login.html'; };
  if ($('#searchForm')) {
    $('#searchForm').onsubmit = e => { e.preventDefault(); location.href = '/register.html?q=' + encodeURIComponent($('#gsearch').value); };
  }
  if (opts.adminOnly) {
    $('#uName').textContent = 'Quản trị viên';
    return cb && cb(null);
  }
  const me = await api('/api/me');
  $('#uName').textContent = me.name;
  return cb && cb(me);
}

function overlaps(a, b) {
  return a.days.some(d => b.days.includes(d)) && a.start <= b.end && b.start <= a.end;
}
function colorFor(code, list) {
  const i = list.findIndex(c => c.code === code);
  return COLORS[(i < 0 ? 0 : i) % COLORS.length];
}
