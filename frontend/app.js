const API = 'http://localhost:8080/api';

// ─── Toast ───────────────────────────────────
const toastContainer = (() => {
  const el = document.createElement('div');
  el.id = 'toast-container';
  document.body.appendChild(el);
  return el;
})();

function showToast(msg, type = 'info') {
  const t = document.createElement('div');
  t.className = `toast toast-${type}`;
  t.textContent = msg;
  toastContainer.appendChild(t);
  setTimeout(() => t.remove(), 3500);
}

// ─── Fetch helpers ────────────────────────────
async function apiPost(path, body) {
  const r = await fetch(API + path, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body)
  });
  return r.json();
}
async function apiPut(path, body) {
  const r = await fetch(API + path, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body)
  });
  return r.json();
}
async function apiDelete(path, body) {
  const r = await fetch(API + path, {
    method: 'DELETE',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body)
  });
  return r.json();
}
async function apiGet(path) {
  const r = await fetch(API + path);
  return r.json();
}

// ─── Session ──────────────────────────────────
function saveSession(key, data) { sessionStorage.setItem(key, JSON.stringify(data)); }
function getSession(key) {
  const d = sessionStorage.getItem(key);
  return d ? JSON.parse(d) : null;
}
function clearSession() { sessionStorage.clear(); }

// ─── Score badge ──────────────────────────────
function scoreBadge(score) {
  const cls = score >= 70 ? 'score-high' : score >= 40 ? 'score-mid' : 'score-low';
  const emoji = score >= 70 ? '🔥' : score >= 40 ? '⚡' : '📊';
  return `<span class="score-badge ${cls}">${emoji} ${score}%</span>`;
}

// ─── Tags ─────────────────────────────────────
function tagsHtml(csv) {
  if (!csv) return '';
  return csv.split(',').map(s => `<span class="tag">${s.trim()}</span>`).join(' ');
}

// ─── Particles ───────────────────────────────
function initParticles() {
  const el = document.getElementById('particles');
  if (!el) return;
  for (let i = 0; i < 40; i++) {
    const p = document.createElement('div');
    p.className = 'particle';
    p.style.left = Math.random() * 100 + 'vw';
    p.style.top = Math.random() * 100 + 'vh';
    p.style.animationDelay = Math.random() * 8 + 's';
    p.style.animationDuration = (6 + Math.random() * 8) + 's';
    p.style.width = p.style.height = (2 + Math.random() * 4) + 'px';
    el.appendChild(p);
  }
}
document.addEventListener('DOMContentLoaded', initParticles);
