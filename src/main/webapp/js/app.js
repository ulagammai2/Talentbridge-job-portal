// ── TalentBridge — app.js ──────────────────────────────────────────────────
'use strict';

// ══ State ══════════════════════════════════════════════════════════════════
const state = {
  user: null,       // { userId, userType, userName, userEmail }
  page: null,
  modal: null,
};

// ══ API helpers ═════════════════════════════════════════════════════════════
const api = {
  _base: 'api',

  async get(endpoint, params = {}) {
    const qs = new URLSearchParams(params).toString();
    const url = `${this._base}/${endpoint}${qs ? '?' + qs : ''}`;
    const r = await fetch(url, { credentials: 'include' });
    return r.json();
  },

  async post(endpoint, body = {}) {
    const params = new URLSearchParams();
    for (const [k, v] of Object.entries(body)) params.append(k, v ?? '');
    const r = await fetch(`${this._base}/${endpoint}`, {
      method: 'POST', 
      body: params,
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
      credentials: 'include'
    });
    return r.json();
  }
};

// ══ Toast notifications ══════════════════════════════════════════════════════
function toast(msg, type = 'info') {
  const tc = document.getElementById('toast-container');
  const t = document.createElement('div');
  t.className = `toast toast-${type}`;
  const icons = { success: '✓', error: '✗', info: 'ℹ' };
  t.innerHTML = `<span>${icons[type]}</span><span>${msg}</span>`;
  tc.appendChild(t);
  setTimeout(() => { t.style.opacity = '0'; t.style.transform = 'translateY(10px)'; t.style.transition = 'all .3s'; }, 3000);
  setTimeout(() => t.remove(), 3400);
}

// ══ Routing / Sidebar ═════════════════════════════════════════════════════════
const navConfig = {
  admin:     [['📊','dashboard','Dashboard'],['👥','recruiters','Recruiters'],['🧑‍💼','seekers','Job Seekers'],['💼','jobs','Job Listings'],['📋','applications','Applications'],['✅','verifications','Verifications'],['🚩','reports','Reports']],
  recruiter: [['📊','rec-dashboard','Dashboard'],['💼','rec-jobs','My Jobs'],['📋','rec-applications','Applications'],['🔐','rec-verify','Verification']],
  jobseeker: [['📊','sk-dashboard','Dashboard'],['🔍','sk-browse','Browse Jobs'],['📋','sk-applications','My Applications'],['👤','sk-profile','My Profile']],
};

function buildSidebar(user) {
  const items = navConfig[user.userType] || [];
  const nav = document.getElementById('sidebar-nav');
  nav.innerHTML = '';
  items.forEach(([icon, pageId, label]) => {
    const btn = document.createElement('button');
    btn.className = 'nav-item';
    btn.dataset.page = pageId;
    btn.innerHTML = `<span class="nav-icon">${icon}</span><span>${label}</span>`;
    btn.addEventListener('click', () => navigate(pageId));
    nav.appendChild(btn);
  });
  document.getElementById('sidebar-role').textContent =
    user.userType === 'jobseeker' ? 'Job Seeker' :
    user.userType.charAt(0).toUpperCase() + user.userType.slice(1);
  document.getElementById('sidebar-name').textContent = user.userName;
}

function navigate(pageId) {
  document.querySelectorAll('.page').forEach(p => p.classList.remove('active'));
  document.querySelectorAll('.nav-item').forEach(n => n.classList.remove('active'));
  const page = document.getElementById('page-' + pageId);
  if (page) {
    page.classList.add('active');
    document.querySelector(`[data-page="${pageId}"]`)?.classList.add('active');
    state.page = pageId;
    loadPage(pageId);
  }
}

async function loadPage(pageId) {
  switch (pageId) {
    case 'dashboard':      return loadAdminDashboard();
    case 'recruiters':     return loadRecruiters();
    case 'seekers':        return loadSeekers();
    case 'jobs':           return loadAdminJobs();
    case 'applications':   return loadAdminApplications();
    case 'verifications':  return loadVerifications();
    case 'reports':        return loadReports();
    case 'rec-dashboard':  return loadRecruiterDashboard();
    case 'rec-jobs':       return loadRecruiterJobs();
    case 'rec-applications': return loadRecruiterApplications();
    case 'rec-verify':     return loadRecruiterVerify();
    case 'sk-dashboard':   return loadSeekerDashboard();
    case 'sk-browse':      return loadBrowseJobs();
    case 'sk-applications': return loadMyApplications();
    case 'sk-profile':     return loadMyProfile();
  }
}

// ══ Auth ════════════════════════════════════════════════════════════════════
async function init() {
  const res = await api.get('auth');
  if (res.loggedIn) {
    state.user = res;
    showApp(res);
  } else {
    showLogin();
  }
}

function showLogin() {
  document.getElementById('login-section').style.display = 'flex';
  document.getElementById('app').style.display = 'none';
}

function showApp(user) {
  document.getElementById('login-section').style.display = 'none';
  document.getElementById('app').style.display = 'flex';
  buildSidebar(user);
  const firstPage = navConfig[user.userType]?.[0]?.[1];
  if (firstPage) navigate(firstPage);
}

async function doLogin(type) {
  const email    = document.getElementById('login-email').value.trim();
  const password = document.getElementById('login-password').value.trim();
  if (!email || !password) { toast('Please enter email and password', 'error'); return; }
  const res = await api.post('auth', { action: 'login', email, password, type });
  if (res.success === false) { toast(res.message, 'error'); return; }
  state.user = res;
  toast(`Welcome back, ${res.name}!`, 'success');
  showApp(res);
}

async function doLogout() {
  await api.post('auth', { action: 'logout' });
  state.user = null;
  showLogin();
}

async function doRegister() {
  const type = document.getElementById('reg-type').value;
  const data = {
    action: 'register',
    type,
    fullName:   document.getElementById('reg-name').value,
    email:      document.getElementById('reg-email').value,
    password:   document.getElementById('reg-password').value,
    phoneNo:    document.getElementById('reg-phone').value,
  };
  if (type === 'jobseeker') {
    data.education  = document.getElementById('reg-education').value;
    data.experience = document.getElementById('reg-experience').value;
    data.skills     = document.getElementById('reg-skills').value;
    data.resumeLink = document.getElementById('reg-resume').value;
  } else if (type === 'recruiter') {
    data.designation  = document.getElementById('reg-designation').value;
    data.companyName  = document.getElementById('reg-company-name').value;
    data.companyEmail = document.getElementById('reg-company-email').value;
    data.address      = document.getElementById('reg-company-address').value;
  }
  const res = await api.post('auth', data);
  if (res.success === false) { toast(res.message, 'error'); return; }
  toast(res.message, 'success');
  switchLoginTab(type);
  document.getElementById('register-form').style.display = 'none';
  document.getElementById('login-form').style.display = 'block';
}

function renderRegisterFields() {
  const type = document.getElementById('reg-type').value;
  document.getElementById('reg-jobseeker-fields').style.display = type === 'jobseeker' ? 'block' : 'none';
  document.getElementById('reg-recruiter-fields').style.display = type === 'recruiter' ? 'block' : 'none';
}

// ══ Login Tab UI ═════════════════════════════════════════════════════════════
let currentLoginType = 'jobseeker';
const hints = {
  admin:     { email: 'admin@talentbridge.com', pass: 'admin123' },
  recruiter: { email: 'sarah@novatech.io',      pass: 'rec123' },
  jobseeker: { email: 'alex@gmail.com',          pass: 'seek123' },
};

function switchLoginTab(type) {
  currentLoginType = type;
  document.querySelectorAll('.login-tab').forEach(t => t.classList.toggle('active', t.dataset.type === type));
  const h = hints[type];
  document.getElementById('hint-email').textContent = h.email;
  document.getElementById('hint-pass').textContent  = h.pass;
  document.getElementById('login-email').placeholder = h.email;
  document.getElementById('register-link-row').style.display = 'block';
  document.getElementById('register-link-text').textContent = type === 'jobseeker' ? 'Job Seeker' : type === 'recruiter' ? 'Recruiter' : 'Admin';
}

function showRegister() {
  document.getElementById('login-form').style.display = 'none';
  document.getElementById('register-form').style.display = 'block';
  const type = currentLoginType || 'jobseeker';
  document.getElementById('reg-type').value = type;
  renderRegisterFields();
}
function showLoginForm() {
  document.getElementById('register-form').style.display = 'none';
  document.getElementById('login-form').style.display = 'block';
}

// ══ Modal helpers ════════════════════════════════════════════════════════════
function openModal(id) {
  document.getElementById(id).style.display = 'flex';
}
function closeModal(id) {
  document.getElementById(id).style.display = 'none';
}

// ══ Rendering helpers ════════════════════════════════════════════════════════
const statusBadge = s => {
  const m = {
    'active':       'badge-green',  'verified':    'badge-green',  'Accepted':      'badge-green',
    'pending':      'badge-orange', 'Under Review':'badge-blue',
    'suspended':    'badge-red',    'rejected':    'badge-red',    'Rejected':      'badge-red',
    'Withdrawn':    'badge-gray',   'open':        'badge-red',    'reviewed':      'badge-blue',
    'dismissed':    'badge-gray',   'Full-time':   'badge-green',  'Part-time':     'badge-orange',
    'Contract':     'badge-purple', 'Internship':  'badge-blue',
  };
  return `<span class="badge ${m[s]||'badge-gray'}">${s||''}</span>`;
};

const skillTags = str => (str||'').split(',').filter(Boolean).map(s =>
  `<span class="skill-tag">${s.trim()}</span>`).join('');

const htmlEscape = str => String(str||'')
  .replace(/&/g, '&amp;')
  .replace(/</g, '&lt;')
  .replace(/>/g, '&gt;')
  .replace(/"/g, '&quot;')
  .replace(/'/g, '&#39;');

const emptyState = (icon, msg) =>
  `<div class="empty-state"><div class="empty-icon">${icon}</div><p>${msg}</p></div>`;

// ══════════════════════════════════════════════════════════════════════════════
//  ADMIN PAGES
// ══════════════════════════════════════════════════════════════════════════════

async function loadAdminDashboard() {
  const s = await api.get('admin', { action: 'dashboard' });
  document.getElementById('stat-recruiters').textContent   = s.recruiters   ?? 0;
  document.getElementById('stat-seekers').textContent      = s.seekers      ?? 0;
  document.getElementById('stat-jobs').textContent         = s.jobs         ?? 0;
  document.getElementById('stat-applications').textContent = s.applications ?? 0;
  document.getElementById('stat-reports').textContent      = s.reports      ?? 0;
  document.getElementById('stat-pendingverif').textContent = s.pendingVerif ?? 0;
}

// ── Recruiters ──────────────────────────────────────────────────────────────
async function loadRecruiters() {
  const search = document.getElementById('recruiter-search')?.value.trim() || '';
  const list = await api.get('admin', { action: 'recruiters', search });
  const tbody = document.getElementById('recruiter-tbody');
  if (!list.length) { tbody.innerHTML = `<tr><td colspan="7">${emptyState('👥','No recruiters yet')}</td></tr>`; return; }
  tbody.innerHTML = list.map(r => `
    <tr>
      <td>${r.recruiter_name}</td>
      <td>${r.email}</td>
      <td>${r.company_name||'—'}</td>
      <td>${r.designation||'—'}</td>
      <td>${statusBadge(r.status)}</td>
      <td>${statusBadge(r.verification_status||'pending')}</td>
      <td>
        ${r.status==='active'
          ? `<button class="btn btn-ghost btn-sm" onclick="toggleRecruiterStatus(${r.recruiter_id},'suspended')">Suspend</button>`
          : `<button class="btn btn-success btn-sm" onclick="toggleRecruiterStatus(${r.recruiter_id},'active')">Activate</button>`}
        <button class="btn btn-danger btn-sm" onclick="deleteRecruiter(${r.recruiter_id})">Remove</button>
      </td>
    </tr>`).join('');
}

async function toggleRecruiterStatus(id, status) {
  const r = await api.post('admin', { action: 'updateRecruiterStatus', id, status });
  if (r.success) { toast(r.message, 'success'); loadRecruiters(); }
  else toast(r.message, 'error');
}

async function deleteRecruiter(id) {
  if (!confirm('Remove this recruiter?')) return;
  const r = await api.post('admin', { action: 'deleteRecruiter', id });
  if (r.success) { toast(r.message, 'success'); loadRecruiters(); loadAdminDashboard(); }
  else toast(r.message, 'error');
}

// ── Job Seekers ─────────────────────────────────────────────────────────────
async function loadSeekers() {
  const search = document.getElementById('seeker-search')?.value.trim() || '';
  const list = await api.get('admin', { action: 'seekers', search });
  const tbody = document.getElementById('seeker-tbody');
  if (!list.length) { tbody.innerHTML = `<tr><td colspan="6">${emptyState('🧑‍💼','No seekers registered')}</td></tr>`; return; }
  tbody.innerHTML = list.map(s => `
    <tr>
      <td>${s.full_name}</td>
      <td>${s.email}</td>
      <td>${s.education||'—'}</td>
      <td><div style="display:flex;flex-wrap:wrap;gap:4px">${skillTags(s.skills)}</div></td>
      <td>${statusBadge(s.status)}</td>
      <td>
        ${s.status==='active'
          ? `<button class="btn btn-ghost btn-sm" onclick="toggleSeekerStatus(${s.user_id},'suspended')">Suspend</button>`
          : `<button class="btn btn-success btn-sm" onclick="toggleSeekerStatus(${s.user_id},'active')">Activate</button>`}
        <button class="btn btn-danger btn-sm" onclick="deleteSeeker(${s.user_id})">Remove</button>
      </td>
    </tr>`).join('');
}

async function toggleSeekerStatus(id, status) {
  const r = await api.post('admin', { action: 'updateSeekerStatus', id, status });
  if (r.success) { toast(r.message, 'success'); loadSeekers(); } else toast(r.message, 'error');
}
async function deleteSeeker(id) {
  if (!confirm('Remove this job seeker?')) return;
  const r = await api.post('admin', { action: 'deleteSeeker', id });
  if (r.success) { toast(r.message, 'success'); loadSeekers(); loadAdminDashboard(); } else toast(r.message, 'error');
}

// ── Admin Jobs ───────────────────────────────────────────────────────────────
async function loadAdminJobs() {
  const search = document.getElementById('admin-jobs-search')?.value.trim() || '';
  const list = await api.get('admin', { action: 'jobs', search });
  const ct = document.getElementById('admin-jobs-container');
  if (!list.length) { ct.innerHTML = emptyState('💼','No job listings'); return; }
  ct.innerHTML = list.map(j => `
    <div class="job-card card-grid" style="margin-bottom:12px">
      <div class="job-card-top">
        <div>
          <div class="job-title">${j.title}</div>
          <div class="job-meta">🏢 ${j.company_name} &nbsp;·&nbsp; 📍 ${j.location||'—'} &nbsp;·&nbsp; 💰 ${j.salary||'—'}</div>
          <div class="job-desc">${j.job_description||''}</div>
          <div class="skills-row">${skillTags(j.skills_required)}</div>
        </div>
        <div class="job-actions">
          ${statusBadge(j.job_type)}
          <button class="btn btn-danger btn-sm" onclick="adminRemoveJob(${j.job_id})">Remove</button>
        </div>
      </div>
    </div>`).join('');
}

async function adminRemoveJob(id) {
  if (!confirm('Remove this job listing?')) return;
  const r = await api.post('admin', { action: 'deleteJob', id });
  if (r.success) { toast(r.message, 'success'); loadAdminJobs(); loadAdminDashboard(); } else toast(r.message, 'error');
}

// ── Admin Applications ───────────────────────────────────────────────────────
async function loadAdminApplications() {
  const list = await api.get('admin', { action: 'applications' });
  const tbody = document.getElementById('admin-app-tbody');
  if (!list.length) { tbody.innerHTML = `<tr><td colspan="5">${emptyState('📋','No applications yet')}</td></tr>`; return; }
  tbody.innerHTML = list.map(a => `
    <tr>
      <td>${a.job_title}</td>
      <td>${a.company_name||'—'}</td>
      <td>${a.applicant_name}</td>
      <td>${new Date(a.applied_at).toLocaleDateString()}</td>
      <td>${statusBadge(a.status)}</td>
    </tr>`).join('');
}

// ── Verifications ────────────────────────────────────────────────────────────
async function loadVerifications() {
  const list = await api.get('admin', { action: 'verifications' });
  const ct = document.getElementById('verifications-container');
  if (!list.length) { ct.innerHTML = emptyState('✅','No verification requests'); return; }
  ct.innerHTML = list.map(v => `
    <div class="card verif-card ${v.verification_status}" style="margin-bottom:12px">
      <div style="display:flex;justify-content:space-between;align-items:flex-start;flex-wrap:wrap;gap:12px">
        <div>
          <div style="font-weight:700;font-size:16px;margin-bottom:4px">${v.recruiter_name}</div>
          <div style="font-size:13px;color:var(--subtle)">🏢 ${v.company_name||'—'} &nbsp;·&nbsp; ✉️ ${v.recruiter_email}</div>
          <div style="margin-top:10px;display:grid;grid-template-columns:1fr 1fr;gap:8px;font-size:13px">
            <div><span style="color:var(--muted)">License ID:</span><b>${v.license_id||'—'}</b></div>
            <div><span style="color:var(--muted)">Company Email:</span><b>${v.com_email||'—'}</b></div>
            <div><span style="color:var(--muted)">Website:</span>${v.com_website ? `<a href="${v.com_website}" target="_blank">${v.com_website}</a>` : '—'}</div>
            <div><span style="color:var(--muted)">Submitted:</span><b>${new Date(v.created_at).toLocaleDateString()}</b></div>
            <div><span style="color:var(--muted)">CIN:</span><b>${v.cin||'—'}</b></div>
            <div><span style="color:var(--muted)">Incorporation:</span><b>${v.incorporation_date||'—'}</b></div>
            <div><span style="color:var(--muted)">Company Status:</span><b>${v.company_status||'—'}</b></div>
            <div><span style="color:var(--muted)">Registered Office:</span><b>${v.registered_office||'—'}</b></div>
            <div style="grid-column:span 2"><span style="color:var(--muted)">Director Details:</span><div style="margin-top:4px">${v.director_details||'—'}</div></div>
            <div style="grid-column:span 2"><span style="color:var(--muted)">Capital Details:</span><div style="margin-top:4px">${v.capital_details||'—'}</div></div>
            <div style="grid-column:span 2"><span style="color:var(--muted)">Charges:</span><div style="margin-top:4px">${v.charges||'—'}</div></div>
          </div>
          ${v.remarks ? `<div style="margin-top:8px;font-size:13px;color:var(--orange)">Remarks: ${v.remarks}</div>` : ''}
        </div>
        <div style="display:flex;flex-direction:column;gap:8px;align-items:flex-end">
          ${statusBadge(v.verification_status)}
          ${v.verification_status==='pending' ? `
            <button class="btn btn-success btn-sm" onclick="openVerifyModal(${v.verification_id},'verified','${v.recruiter_name}')">✓ Verify</button>
            <button class="btn btn-danger btn-sm"  onclick="openVerifyModal(${v.verification_id},'rejected','${v.recruiter_name}')">✗ Reject</button>
          ` : `
            <button class="btn btn-ghost btn-sm" onclick="openVerifyModal(${v.verification_id},'pending','${v.recruiter_name}')">Re-review</button>
          `}
        </div>
      </div>
    </div>`).join('');
}

function openVerifyModal(vid, action, name) {
  document.getElementById('verify-id').value     = vid;
  document.getElementById('verify-action').value = action;
  document.getElementById('verify-modal-title').textContent = `${action==='verified'?'Verify':'Reject'} — ${name}`;
  document.getElementById('verify-remarks').value = '';
  openModal('modal-verify');
}

async function submitVerifyDecision() {
  const verificationId = document.getElementById('verify-id').value;
  const status  = document.getElementById('verify-action').value;
  const remarks = document.getElementById('verify-remarks').value;
  const r = await api.post('admin', { action: 'verify', verificationId, status, remarks });
  if (r.success) { toast(r.message, 'success'); closeModal('modal-verify'); loadVerifications(); loadAdminDashboard(); }
  else toast(r.message, 'error');
}

// ── Reports ──────────────────────────────────────────────────────────────────
async function loadReports() {
  const list = await api.get('admin', { action: 'reports' });
  const ct = document.getElementById('reports-container');
  if (!list.length) { ct.innerHTML = emptyState('✅','No open reports'); return; }
  ct.innerHTML = list.map(r => `
    <div class="card" style="margin-bottom:12px;border-left:3px solid var(--${r.status==='open'?'red':r.status==='reviewed'?'accent':'muted'})">
      <div style="display:flex;justify-content:space-between;align-items:flex-start;flex-wrap:wrap;gap:12px">
        <div>
          <div style="font-weight:700;font-size:15px">${r.job_title}</div>
          <div style="font-size:13px;color:var(--subtle)">
            Reported by: ${r.reporter_name} · ${new Date(r.reported_at).toLocaleDateString()}
            ${r.report_type==='resume' ? ` · <strong>Candidate:</strong> ${r.reported_candidate||'—'}` : ''}
          </div>
          <div style="font-size:13px;margin-top:6px"><b>Type:</b> ${r.report_type==='resume' ? 'Fake Resume' : 'Job Listing'}</div>
          <div style="font-size:13px;margin-top:6px"><b>Reason:</b> ${r.reason||'—'}</div>
          ${r.description ? `<div style="font-size:13px;color:var(--muted);margin-top:4px">${r.description}</div>` : ''}
        </div>
        <div style="display:flex;gap:8px;align-items:center">
          ${statusBadge(r.status)}
          ${r.report_type === 'job' ? `<button class="btn btn-danger btn-sm" onclick="adminRemoveJob(${r.job_id})">Remove Job</button>` : `<button class="btn btn-danger btn-sm" onclick="deleteSeeker(${r.reported_user_id})">Remove Seeker</button>`}
          ${r.status==='open' ? `
            <button class="btn btn-ghost btn-sm" onclick="updateReport(${r.report_id},'reviewed')">Mark Reviewed</button>
            <button class="btn btn-ghost btn-sm" onclick="updateReport(${r.report_id},'dismissed')">Dismiss</button>
          ` : ''}
        </div>
      </div>
    </div>`).join('');
}

async function updateReport(id, status) {
  const r = await api.post('admin', { action: 'updateReport', id, status });
  if (r.success) { toast(r.message, 'success'); loadReports(); loadAdminDashboard(); } else toast(r.message, 'error');
}

// ══════════════════════════════════════════════════════════════════════════════
//  RECRUITER PAGES
// ══════════════════════════════════════════════════════════════════════════════

async function loadRecruiterDashboard() {
  const [jobs, allApps] = await Promise.all([
    api.get('recruiter', { action: 'jobs' }),
    api.get('recruiter', { action: 'allApplications' }),
  ]);
  document.getElementById('rec-stat-jobs').textContent         = jobs.length;
  document.getElementById('rec-stat-apps').textContent         = allApps.length;
  document.getElementById('rec-stat-review').textContent       = allApps.filter(a=>a.status==='Under Review').length;
  document.getElementById('rec-stat-accepted').textContent     = allApps.filter(a=>a.status==='Accepted').length;
  const tbody = document.getElementById('rec-recent-apps');
  tbody.innerHTML = allApps.slice(0,6).map(a => `
    <tr>
      <td>${a.job_title||'—'}</td>
      <td>${a.applicant_name||'—'}</td>
      <td>${new Date(a.applied_at).toLocaleDateString()}</td>
      <td>${statusBadge(a.status)}</td>
    </tr>`).join('') || `<tr><td colspan="4">${emptyState('📭','No applications yet')}</td></tr>`;
}

async function loadRecruiterJobs() {
  const list = await api.get('recruiter', { action: 'jobs' });
  const ct = document.getElementById('rec-jobs-container');
  if (!list.length) { ct.innerHTML = emptyState('💼','No jobs posted yet. Create your first!'); return; }
  ct.innerHTML = list.map(j => `
    <div class="job-card" style="margin-bottom:12px">
      <div class="job-card-top">
        <div>
          <div class="job-title">${j.title}</div>
          <div class="job-meta">🏢 ${j.company_name} &nbsp;·&nbsp; 📍 ${j.location||'—'} &nbsp;·&nbsp; 💰 ${j.salary||'—'}</div>
          <div class="job-desc">${j.job_description||''}</div>
          <div class="skills-row">${skillTags(j.skills_required)}</div>
        </div>
        <div class="job-actions">
          ${statusBadge(j.job_type)}
          <span style="font-size:13px;color:var(--muted)">${j.app_count||0} applicant(s)</span>
          <button class="btn btn-ghost btn-sm rec-view-apps-btn" data-job-id="${j.job_id}" data-job-title="${htmlEscape(j.title)}">View Applicants</button>
          <button class="btn btn-danger btn-sm" onclick="recRemoveJob(${j.job_id})">Remove</button>
        </div>
      </div>
    </div>`).join('');
  ct.querySelectorAll('.rec-view-apps-btn').forEach(btn =>
    btn.addEventListener('click', () => viewApplicants(btn.dataset.jobId, btn.dataset.jobTitle)));
}

async function recRemoveJob(id) {
  if (!confirm('Remove this job listing?')) return;
  const r = await api.post('recruiter', { action: 'deleteJob', id });
  if (r.success) { toast(r.message, 'success'); loadRecruiterJobs(); loadRecruiterDashboard(); } else toast(r.message, 'error');
}

async function viewApplicants(jobId, jobTitle) {
  document.getElementById('applicants-modal-title').textContent = `Applicants — ${jobTitle}`;
  document.getElementById('applicants-container').innerHTML = '<div style="text-align:center;padding:30px;color:var(--muted)">Loading...</div>';
  openModal('modal-applicants');
  const list = await api.get('recruiter', { action: 'applications', jobId });
  if (!list.length) { document.getElementById('applicants-container').innerHTML = emptyState('📭','No applicants yet'); return; }
  document.getElementById('applicants-container').innerHTML = list.map(a => `
    <div class="card" style="margin-bottom:10px">
      <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:10px">
        <div>
          <div style="font-weight:600">${a.applicant_name}</div>
          <div style="font-size:13px;color:var(--muted)">${a.applicant_email} · Applied: ${new Date(a.applied_at).toLocaleDateString()}</div>
          <div class="skills-row" style="margin-top:6px">${skillTags(a.skills)}</div>
          ${a.resume_link ? `<a href="${a.resume_link}" target="_blank" style="font-size:12px;margin-top:4px;display:inline-block">📎 View Resume</a>` : ''}
        </div>
        <div style="display:flex;gap:8px;align-items:center">
          ${statusBadge(a.status)}
          <select onchange="updateAppStatus(${a.application_id},this.value)" style="background:var(--surface);border:1px solid var(--border);border-radius:6px;padding:5px 8px;color:var(--text);font-size:12px">
            ${['Under Review','Accepted','Rejected'].map(s=>`<option ${a.status===s?'selected':''}>${s}</option>`).join('')}
          </select>
          <button class="btn btn-warning btn-sm rec-resume-report-btn" data-job-id="${a.job_id}" data-seeker-name="${htmlEscape(a.applicant_name)}" data-seeker-id="${a.user_id}">🚩 Fake Resume</button>
        </div>
      </div>
    </div>`).join('');
  document.getElementById('applicants-container').querySelectorAll('.rec-resume-report-btn').forEach(btn =>
    btn.addEventListener('click', () => openResumeReportModal(btn.dataset.jobId, btn.dataset.seekerName, btn.dataset.seekerId)));
}

async function updateAppStatus(appId, status) {
  const r = await api.post('recruiter', { action: 'updateAppStatus', appId, status });
  if (r.success) toast(r.message, 'success'); else toast(r.message, 'error');
}

async function loadRecruiterApplications() {
  const list = await api.get('recruiter', { action: 'allApplications' });
  const tbody = document.getElementById('rec-app-tbody');
  if (!list.length) { tbody.innerHTML = `<tr><td colspan="5">${emptyState('📭','No applications yet')}</td></tr>`; return; }
  tbody.innerHTML = list.map(a => `
    <tr>
      <td>${a.job_title||'—'}</td>
      <td>${a.applicant_name||'—'}</td>
      <td>${a.applicant_email||'—'}</td>
      <td>${new Date(a.applied_at).toLocaleDateString()}</td>
      <td>${statusBadge(a.status)}</td>
    </tr>`).join('');
}

async function loadRecruiterVerify() {
  const v = await api.get('recruiter', { action: 'verificationStatus' });
  const ct = document.getElementById('rec-verify-container');
  const hasData = v && v.verification_id;
  ct.innerHTML = `
    <div class="card verif-card ${v?.verification_status||'pending'}" style="max-width:700px">
      <h4 style="font-family:var(--font-head);font-weight:700;margin-bottom:16px">My Verification Status</h4>
      ${hasData ? `
        <div style="display:grid;gap:10px;font-size:14px">
          <div style="display:flex;justify-content:space-between"><span style="color:var(--muted)">Status</span>${statusBadge(v.verification_status)}</div>
          <div style="display:flex;justify-content:space-between"><span style="color:var(--muted)">License ID</span><b>${v.license_id||'—'}</b></div>
          <div style="display:flex;justify-content:space-between"><span style="color:var(--muted)">Company Email</span><b>${v.com_email||'—'}</b></div>
          <div style="display:flex;justify-content:space-between"><span style="color:var(--muted)">Website</span>${v.com_website?`<a href="${v.com_website}" target="_blank">${v.com_website}</a>`:'—'}</div>
          <div style="display:flex;justify-content:space-between"><span style="color:var(--muted)">CIN</span><b>${v.cin||'—'}</b></div>
          <div style="display:flex;justify-content:space-between"><span style="color:var(--muted)">Date of Incorporation</span><b>${v.incorporation_date||'—'}</b></div>
          <div style="display:flex;justify-content:space-between"><span style="color:var(--muted)">Company Status</span><b>${v.company_status||'—'}</b></div>
          <div style="display:flex;justify-content:space-between"><span style="color:var(--muted)">Registered Office</span><b>${v.registered_office||'—'}</b></div>
          <div style="display:flex;justify-content:space-between"><span style="color:var(--muted)">Director Details</span><b>${v.director_details||'—'}</b></div>
          <div style="display:flex;justify-content:space-between"><span style="color:var(--muted)">Capital Details</span><b>${v.capital_details||'—'}</b></div>
          <div style="display:flex;justify-content:space-between"><span style="color:var(--muted)">Charges</span><b>${v.charges||'—'}</b></div>
          ${v.remarks ? `<div style="padding:10px;background:var(--surface);border-radius:8px;color:var(--orange);font-size:13px">Admin Remarks: ${v.remarks}</div>`:''}
        </div>
      ` : '<p style="color:var(--muted);font-size:14px">No verification request submitted yet.</p>'}
    </div>
    ${v?.verification_status !== 'verified' ? `
    <div class="card" style="max-width:700px;margin-top:16px">
      <h4 style="font-family:var(--font-head);font-weight:700;margin-bottom:16px">${hasData?'Update':'Submit'} Verification</h4>
      <p style="font-size:13px;color:var(--muted);margin-bottom:12px">Use the MCA company master data details to complete this form.</p>
      <div class="form-row">
        <div class="form-group"><label class="form-label">CIN</label><input id="rv-cin" class="form-control" value="${v?.cin||''}" placeholder="Enter CIN from MCA"></div>
        <div class="form-group"><label class="form-label">Date of Incorporation</label><input id="rv-incorporation" class="form-control" value="${v?.incorporation_date||''}" placeholder="DD-MM-YYYY or YYYY-MM-DD"></div>
        <div class="form-group"><label class="form-label">Company Status</label><input id="rv-company-status" class="form-control" value="${v?.company_status||''}" placeholder="Active / Inactive"></div>
        <div class="form-group"><label class="form-label">Registered Office Address</label><textarea id="rv-office" class="form-control" placeholder="Registered office address">${v?.registered_office||''}</textarea></div>
        <div class="form-group"><label class="form-label">Director Details</label><textarea id="rv-directors" class="form-control" placeholder="Director names, DIN, designation">${v?.director_details||''}</textarea></div>
        <div class="form-group"><label class="form-label">Capital Details</label><textarea id="rv-capital" class="form-control" placeholder="Paid-up capital / authorized capital">${v?.capital_details||''}</textarea></div>
        <div class="form-group"><label class="form-label">Charges</label><textarea id="rv-charges" class="form-control" placeholder="Charges or liabilities">${v?.charges||''}</textarea></div>
        <div class="form-group"><label class="form-label">License / Business ID</label><input id="rv-license" class="form-control" value="${v?.license_id||''}" placeholder="LIC-2024-001"></div>
        <div class="form-group"><label class="form-label">Company Email</label><input id="rv-comemail" class="form-control" type="email" value="${v?.com_email||''}" placeholder="hr@company.com"></div>
        <div class="form-group"><label class="form-label">Company Website</label><input id="rv-website" class="form-control" value="${v?.com_website||''}" placeholder="https://company.com"></div>
        <button class="btn btn-primary" onclick="submitRecruiterVerification()">Submit for Verification</button>
      </div>
    </div>` : ''}
  `;
}

async function submitRecruiterVerification() {
  const data = {
    action: 'submitVerification',
    cin:              document.getElementById('rv-cin')?.value,
    incorporationDate:document.getElementById('rv-incorporation')?.value,
    companyStatus:    document.getElementById('rv-company-status')?.value,
    registeredOffice: document.getElementById('rv-office')?.value,
    directorDetails:  document.getElementById('rv-directors')?.value,
    capitalDetails:   document.getElementById('rv-capital')?.value,
    charges:          document.getElementById('rv-charges')?.value,
    licenseId:        document.getElementById('rv-license')?.value,
    comEmail:         document.getElementById('rv-comemail')?.value,
    comWebsite:       document.getElementById('rv-website')?.value,
  };
  const r = await api.post('recruiter', data);
  if (r.success) { toast(r.message, 'success'); loadRecruiterVerify(); } else toast(r.message, 'error');
}

async function submitAddJob() {
  const data = {
    action: 'addJob',
    title:          document.getElementById('aj-title').value,
    companyName:    document.getElementById('aj-company').value,
    companyEmail:   document.getElementById('aj-cemail').value,
    location:       document.getElementById('aj-location').value,
    salary:         document.getElementById('aj-salary').value,
    jobType:        document.getElementById('aj-type').value,
    jobDescription: document.getElementById('aj-desc').value,
    skillsRequired: document.getElementById('aj-skills').value,
  };
  const r = await api.post('recruiter', data);
  if (r.success) { toast(r.message, 'success'); closeModal('modal-add-job'); loadRecruiterJobs(); loadRecruiterDashboard(); }
  else toast(r.message, 'error');
}

// ══════════════════════════════════════════════════════════════════════════════
//  JOB SEEKER PAGES
// ══════════════════════════════════════════════════════════════════════════════

async function loadSeekerDashboard() {
  const apps = await api.get('seeker', { action: 'applications' });
  document.getElementById('sk-stat-applied').textContent   = apps.length;
  document.getElementById('sk-stat-review').textContent    = apps.filter(a=>a.status==='Under Review').length;
  document.getElementById('sk-stat-accepted').textContent  = apps.filter(a=>a.status==='Accepted').length;
  document.getElementById('sk-stat-rejected').textContent  = apps.filter(a=>a.status==='Rejected').length;
  const tbody = document.getElementById('sk-recent-apps');
  tbody.innerHTML = apps.slice(0,5).map(a => `
    <tr>
      <td>${a.job_title}</td>
      <td>${a.company_name}</td>
      <td>${new Date(a.applied_at).toLocaleDateString()}</td>
      <td>${statusBadge(a.status)}</td>
    </tr>`).join('') || `<tr><td colspan="4">${emptyState('📭','No applications yet')}</td></tr>`;
}

let allJobs = [];
async function loadBrowseJobs(search = '', type = 'all') {
  const list = await api.get('seeker', { action: 'jobs', search, type });
  allJobs = list;
  const apps = await api.get('seeker', { action: 'applications' });
  const applied = apps.map(a => a.job_id);
  const ct = document.getElementById('browse-jobs-container');
  document.getElementById('browse-count').textContent = `${list.length} listing(s) found`;
  if (!list.length) { ct.innerHTML = emptyState('🔍','No jobs match your search'); return; }
  ct.innerHTML = list.map(j => `
    <div class="job-card" style="margin-bottom:12px">
      <div class="job-card-top">
        <div>
          <div style="display:flex;align-items:center;gap:8px;flex-wrap:wrap;margin-bottom:4px">
            <span class="job-title">${j.title}</span>${statusBadge(j.job_type)}
          </div>
          <div class="job-meta">🏢 ${j.company_name} &nbsp;·&nbsp; 📍 ${j.location||'—'} &nbsp;·&nbsp; 💰 ${j.salary||'—'}</div>
          <div class="job-desc">${j.job_description||''}</div>
          <div class="skills-row">${skillTags(j.skills_required)}</div>
        </div>
        <div class="job-actions">
          ${applied.includes(j.job_id)
            ? `<span class="badge badge-green">✓ Applied</span>`
            : `<button class="btn btn-primary btn-sm browse-apply-btn" data-job-id="${j.job_id}" data-job-title="${htmlEscape(j.title)}">Apply Now</button>`}
          <button class="btn btn-sm browse-report-btn" style="background:transparent;border:1px solid rgba(239,68,68,.4);color:var(--red)" data-job-id="${j.job_id}" data-job-title="${htmlEscape(j.title)}">🚩 Report</button>
        </div>
      </div>
    </div>`).join('');
  ct.querySelectorAll('.browse-apply-btn').forEach(btn =>
    btn.addEventListener('click', () => openApplyModal(btn.dataset.jobId, btn.dataset.jobTitle)));
  ct.querySelectorAll('.browse-report-btn').forEach(btn =>
    btn.addEventListener('click', () => openReportModal(btn.dataset.jobId, btn.dataset.jobTitle)));
}

function openApplyModal(jobId, title) {
  document.getElementById('apply-job-id').value = jobId;
  document.getElementById('apply-modal-title').textContent = `Apply — ${title}`;
  document.getElementById('apply-resume').value = '';
  openModal('modal-apply');
}
async function submitApplication() {
  const jobId     = document.getElementById('apply-job-id').value;
  const resumeLink = document.getElementById('apply-resume').value;
  const r = await api.post('seeker', { action: 'apply', jobId, resumeLink });
  if (r.success) { toast(r.message, 'success'); closeModal('modal-apply'); loadBrowseJobs(); loadSeekerDashboard(); }
  else toast(r.message, 'error');
}

function openReportModal(jobId, title) {
  document.getElementById('report-job-id').value = jobId;
  document.getElementById('report-type').value = 'job';
  document.getElementById('report-user-id').value = '';
  document.getElementById('report-modal-title').textContent = `Report — ${title}`;
  document.getElementById('report-reason').value = '';
  document.getElementById('report-desc').value = '';
  openModal('modal-report');
}
function openResumeReportModal(jobId, seekerName, seekerId) {
  document.getElementById('report-job-id').value = jobId;
  document.getElementById('report-type').value = 'resume';
  document.getElementById('report-user-id').value = seekerId;
  document.getElementById('report-modal-title').textContent = `Report Fake Resume — ${seekerName}`;
  document.getElementById('report-reason').value = 'Fake Resume';
  document.getElementById('report-desc').value = '';
  openModal('modal-report');
}
async function submitReport() {
  const jobId  = document.getElementById('report-job-id').value;
  const type   = document.getElementById('report-type').value;
  const userId = document.getElementById('report-user-id').value;
  const reason = document.getElementById('report-reason').value;
  const description = document.getElementById('report-desc').value;
  if (!reason) { toast('Please select a reason', 'error'); return; }
  let r;
  if (type === 'resume') {
    r = await api.post('recruiter', { action: 'reportCandidate', jobId, userId, reason, description });
  } else {
    r = await api.post('seeker', { action: 'report', jobId, reason, description });
  }
  if (r.success) { toast(r.message, 'success'); closeModal('modal-report'); } else toast(r.message, 'error');
}

async function loadMyApplications() {
  const list = await api.get('seeker', { action: 'applications' });
  const ct = document.getElementById('my-apps-container');
  if (!list.length) { ct.innerHTML = emptyState('📭','No applications yet. Browse jobs to get started!'); return; }
  ct.innerHTML = list.map(a => `
    <div class="card" style="margin-bottom:12px">
      <div class="job-card-top">
        <div>
          <div class="job-title">${a.job_title}</div>
          <div class="job-meta">🏢 ${a.company_name} &nbsp;·&nbsp; 📍 ${a.location||'—'}</div>
          <div style="font-size:12px;color:var(--muted);margin-top:4px">Applied: ${new Date(a.applied_at).toLocaleDateString()}</div>
        </div>
        <div class="job-actions">
          ${statusBadge(a.status)}
          ${a.status!=='Withdrawn'&&a.status!=='Rejected'
            ? `<button class="btn btn-ghost btn-sm" style="color:var(--red)" onclick="withdrawApp(${a.application_id})">Withdraw</button>` : ''}
        </div>
      </div>
    </div>`).join('');
}

async function withdrawApp(appId) {
  if (!confirm('Withdraw this application?')) return;
  const r = await api.post('seeker', { action: 'withdraw', appId });
  if (r.success) { toast(r.message, 'success'); loadMyApplications(); loadSeekerDashboard(); } else toast(r.message, 'error');
}

async function loadMyProfile() {
  const profile = await api.get('seeker', { action: 'profile' });
  if (!profile) return;
  document.getElementById('prof-avatar').textContent = (profile.full_name||'?')[0].toUpperCase();
  document.getElementById('prof-name').textContent   = profile.full_name||'—';
  document.getElementById('prof-email').textContent  = profile.email||'—';
  // Fill form fields
  const fields = {
    'pf-name': profile.full_name, 'pf-phone': profile.phone_no,
    'pf-edu': profile.education, 'pf-exp': profile.experience,
    'pf-skills': profile.skills, 'pf-resume': profile.resume_link,
  };
  for (const [id, val] of Object.entries(fields)) {
    const el = document.getElementById(id);
    if (el) el.value = val||'';
  }
}

async function saveProfile() {
  const data = {
    action: 'updateProfile',
    fullName:   document.getElementById('pf-name').value,
    phoneNo:    document.getElementById('pf-phone').value,
    education:  document.getElementById('pf-edu').value,
    experience: document.getElementById('pf-exp').value,
    skills:     document.getElementById('pf-skills').value,
    resumeLink: document.getElementById('pf-resume').value,
  };
  const r = await api.post('seeker', data);
  if (r.success) {
    toast(r.message, 'success');
    state.user.userName = data.fullName;
    document.getElementById('sidebar-name').textContent = data.fullName;
    loadMyProfile();
  } else toast(r.message, 'error');
}

// ══ Hamburger ════════════════════════════════════════════════════════════════
document.addEventListener('DOMContentLoaded', () => {
  const ham = document.getElementById('hamburger');
  const sb  = document.getElementById('sidebar');
  ham?.addEventListener('click', () => sb.classList.toggle('open'));
  document.addEventListener('click', e => {
    if (!sb.contains(e.target) && e.target !== ham) sb.classList.remove('open');
  });
  init();
});
