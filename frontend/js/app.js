/* ResumeAI shared code: API client, auth, navigation, toasts, dialogs, validation */

// Backend address. Change it here if the backend runs somewhere else.
const API_BASE = window.RESUMEAI_API || "http://localhost:8080";
const TOKEN_KEY = "resumeai_token";
const USER_KEY = "resumeai_user";

/* ---------- auth (JWT kept in localStorage) ---------- */
const Auth = {
  token() { return localStorage.getItem(TOKEN_KEY); },
  user() { try { return JSON.parse(localStorage.getItem(USER_KEY)); } catch (e) { return null; } },
  save(token, user) { localStorage.setItem(TOKEN_KEY, token); localStorage.setItem(USER_KEY, JSON.stringify(user)); },
  setUser(user) { localStorage.setItem(USER_KEY, JSON.stringify(user)); },
  clear() { localStorage.removeItem(TOKEN_KEY); localStorage.removeItem(USER_KEY); },
  isLoggedIn() { return !!this.token(); },
  isAdmin() { const u = this.user(); return !!u && u.role === "ADMIN"; }
};

/* ---------- small helpers ---------- */
function esc(value) {
  return String(value === null || value === undefined ? "" : value).replace(/[&<>"']/g, c =>
    ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
}
function fmtDate(iso) {
  if (!iso) return "-";
  const d = new Date(iso);
  if (isNaN(d)) return esc(iso);
  return d.toLocaleString("en-GB", { day: "2-digit", month: "short", year: "numeric", hour: "2-digit", minute: "2-digit" });
}
function fmtSize(bytes) {
  if (bytes < 1024) return bytes + " B";
  if (bytes < 1048576) return (bytes / 1024).toFixed(1) + " KB";
  return (bytes / 1048576).toFixed(2) + " MB";
}
const isEmail = v => /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(v);

/* ---------- API client ---------- */
class ApiError extends Error {
  constructor(status, message, errors) { super(message); this.status = status; this.errors = errors || {}; }
}

async function api(path, { method = "GET", body, form, auth = true } = {}) {
  const headers = {};
  if (auth && Auth.token()) headers["Authorization"] = "Bearer " + Auth.token();
  let payload;
  if (form) { payload = form; }
  else if (body !== undefined) { headers["Content-Type"] = "application/json"; payload = JSON.stringify(body); }

  let res;
  try {
    res = await fetch(API_BASE + path, { method, headers, body: payload });
  } catch (e) {
    throw new ApiError(0, "Cannot reach the server. Please check that the backend is running on " + API_BASE + ".");
  }
  let data = null;
  const text = await res.text();
  if (text) { try { data = JSON.parse(text); } catch (e) { data = { message: text }; } }

  // an expired or invalid token on a protected request sends the user back to login
  if (res.status === 401 && auth) {
    Auth.clear();
    location.href = "login.html?expired=1";
    throw new ApiError(401, "Your session has expired. Please log in again.");
  }
  if (!res.ok) {
    const fallback = { 403: "You do not have permission to do that.", 404: "Not found.", 500: "Something went wrong on the server." };
    throw new ApiError(res.status, (data && data.message) || fallback[res.status] || "Request failed (" + res.status + ").", data && data.errors);
  }
  return data;
}

/* ---------- toasts, notices, loading state ---------- */
function toast(type, message) {
  let box = document.getElementById("toasts");
  if (!box) { box = document.createElement("div"); box.id = "toasts"; box.className = "toast-container"; box.setAttribute("aria-live", "polite"); document.body.appendChild(box); }
  const t = document.createElement("div");
  t.className = "toast " + type; t.textContent = message;
  box.appendChild(t);
  setTimeout(() => t.remove(), 4500);
}
function showNotice(el, type, message) {
  if (!el) return;
  if (!message) { el.innerHTML = ""; return; }
  el.innerHTML = '<div class="notice ' + type + '" role="alert">' + esc(message) + "</div>";
}
function setLoading(btn, on, text) {
  if (on) { btn.dataset.label = btn.innerHTML; btn.disabled = true; btn.innerHTML = '<span class="spinner"></span> ' + esc(text || "Please wait..."); }
  else { btn.disabled = false; btn.innerHTML = btn.dataset.label || btn.innerHTML; }
}
function loadingRow(text) { return '<div class="loading"><span class="spinner lg"></span> ' + esc(text || "Loading...") + "</div>"; }

/* ---------- form validation helpers ---------- */
function setError(input, message) {
  const field = input.closest(".field");
  field.classList.toggle("has-error", !!message);
  let e = field.querySelector(".error-text");
  if (!e) { e = document.createElement("div"); e.className = "error-text"; e.setAttribute("role", "alert"); field.appendChild(e); }
  e.textContent = message || "";
  input.setAttribute("aria-invalid", message ? "true" : "false");
}
function clearErrors(form) {
  form.querySelectorAll(".field").forEach(f => { f.classList.remove("has-error"); const e = f.querySelector(".error-text"); if (e) e.textContent = ""; });
}
function applyServerErrors(form, errors) {
  let any = false;
  Object.keys(errors || {}).forEach(k => {
    const input = form.querySelector('[name="' + k + '"]');
    if (input) { setError(input, errors[k]); any = true; }
  });
  return any;
}

/* ---------- modal + confirmation dialog ---------- */
function showModal({ title, html, buttons = [] }) {
  return new Promise(resolve => {
    const overlay = document.createElement("div");
    overlay.className = "modal-overlay";
    overlay.innerHTML = '<div class="modal" role="dialog" aria-modal="true" aria-label="' + esc(title) + '">' +
      '<div class="modal-head"><h3>' + esc(title) + '</h3><button class="modal-x" aria-label="Close">&times;</button></div>' +
      '<div class="modal-body">' + html + '</div><div class="modal-foot"></div></div>';
    const close = value => { document.removeEventListener("keydown", onKey); overlay.remove(); resolve(value); };
    const onKey = e => { if (e.key === "Escape") close(false); };
    document.addEventListener("keydown", onKey);
    overlay.addEventListener("click", e => { if (e.target === overlay) close(false); });
    overlay.querySelector(".modal-x").addEventListener("click", () => close(false));
    const foot = overlay.querySelector(".modal-foot");
    buttons.forEach(b => {
      const btn = document.createElement("button");
      btn.className = "btn " + (b.className || "btn-outline"); btn.textContent = b.label;
      btn.addEventListener("click", () => close(b.value));
      foot.appendChild(btn);
    });
    document.body.appendChild(overlay);
    const first = foot.querySelector(".btn-danger, .btn-primary") || overlay.querySelector(".modal-x");
    if (first) first.focus();
  });
}
function confirmDialog(title, message, confirmLabel, danger) {
  return showModal({
    title, html: "<p>" + esc(message) + "</p>",
    buttons: [{ label: "Cancel", value: false }, { label: confirmLabel || "Confirm", value: true, className: danger ? "btn-danger" : "btn-primary" }]
  });
}

/* ---------- page shell: guard + header + footer ---------- */
function initPage({ auth = false, admin = false, active = "" } = {}) {
  if (auth && !Auth.isLoggedIn()) { location.replace("login.html"); return false; }
  if (admin && !Auth.isAdmin()) { location.replace("dashboard.html?denied=1"); return false; }
  renderHeader(active);
  renderFooter();
  return true;
}

function renderHeader(active) {
  const el = document.getElementById("site-header");
  if (!el) return;
  const logged = Auth.isLoggedIn();
  const user = Auth.user() || {};
  const links = logged
    ? [["dashboard", "Dashboard", "dashboard.html"], ["upload", "Upload Resume", "upload.html"], ["resumes", "My Resumes", "resumes.html"],
       ["roles", "Job Roles", "job-roles.html"], ["profile", "Profile", "profile.html"]]
    : [["home", "Home", "index.html"], ["login", "Login", "login.html"], ["register", "Register", "register.html"]];
  if (logged && Auth.isAdmin()) links.push(["admin", "Admin", "admin.html"]);

  el.innerHTML = '<header class="topbar"><div class="container nav">' +
    '<a class="brand" href="' + (logged ? "dashboard.html" : "index.html") + '">&#128196; ResumeAI</a>' +
    '<button class="nav-toggle" id="navToggle" aria-label="Open menu" aria-expanded="false" aria-controls="navLinks">&#9776;</button>' +
    '<nav class="nav-links" id="navLinks" aria-label="Main">' +
    links.map(l => '<a href="' + l[2] + '"' + (l[0] === active ? ' class="active" aria-current="page"' : "") + ">" + l[1] + "</a>").join("") +
    (logged ? '<span class="nav-user">' + esc(user.name || "") + '</span><button class="btn btn-outline btn-sm" id="logoutBtn">Logout</button>' : "") +
    "</nav></div></header>";

  const toggle = document.getElementById("navToggle"), menu = document.getElementById("navLinks");
  toggle.addEventListener("click", () => { const open = menu.classList.toggle("open"); toggle.setAttribute("aria-expanded", open); });
  const logout = document.getElementById("logoutBtn");
  if (logout) logout.addEventListener("click", async () => {
    if (!(await confirmDialog("Log out", "Do you want to log out of ResumeAI?", "Log out"))) return;
    try { await api("/api/auth/logout", { method: "POST" }); } catch (e) { /* token is discarded anyway */ }
    Auth.clear();
    location.href = "login.html?loggedout=1";
  });
}

function renderFooter() {
  const el = document.getElementById("site-footer");
  if (el) el.innerHTML = '<footer class="footer"><div class="container">&copy; 2026 ResumeAI | Team CSE4104-7E-T08</div></footer>';
}
