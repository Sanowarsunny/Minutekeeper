// 1) LIVE SEARCH on the meetings list: type and cards filter instantly
const search = document.getElementById('search');
if (search) {
  search.addEventListener('input', () => {
    const q = search.value.trim().toLowerCase();
    let visible = 0;
    document.querySelectorAll('[data-search]').forEach(card => {
      const show = card.dataset.search.includes(q);
      card.classList.toggle('d-none', !show);
      if (show) visible++;
    });
    const none = document.getElementById('no-results');
    if (none) none.classList.toggle('d-none', visible !== 0);
  });
}

// 2) DELETE CONFIRMATION modal: buttons with data-delete-url open the modal
const modalEl = document.getElementById('deleteModal');
if (modalEl) {
  modalEl.addEventListener('show.bs.modal', event => {
    const button = event.relatedTarget;
    document.getElementById('deleteForm').action = button.dataset.deleteUrl;
    document.getElementById('deleteTitle').textContent = button.dataset.title;
  });
}

// 3) Success messages disappear after 4 seconds
document.querySelectorAll('.alert-auto').forEach(el => {
  setTimeout(() => bootstrap.Alert.getOrCreateInstance(el).close(), 4000);
});

// =====================================================================
// DAY 2: action items WITHOUT page reload (AJAX with fetch)
// =====================================================================
const csrfToken = document.querySelector('meta[name="_csrf"]')?.content;
const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.content;

// every POST must carry the CSRF token, otherwise Spring Security refuses it
function postHeaders() {
  const h = {
    'Content-Type': 'application/x-www-form-urlencoded',
    'X-Requested-With': 'XMLHttpRequest'      // tells Spring Security: this is AJAX -> answer with JSON, not a login page
  };
  if (csrfToken && csrfHeader) h[csrfHeader] = csrfToken;
  return h;
}

// 401 = session ended -> go to login ; 403 = not allowed -> show the message from the server
async function ajaxFailed(res) {
  if (res.status === 401) {
    alert('Your session has ended. Please log in again.');
    window.location.href = '/login';
    return;
  }
  let msg = 'Something went wrong (HTTP ' + res.status + ').';
  try {
    const body = await res.json();
    if (body.message) msg = body.message;
  } catch (e) { /* the answer was not JSON */ }
  alert(msg);
}

let currentFilter = 'ALL';

function isOverdueRow(row) {
  const b = row.querySelector('.overdue-badge');
  return b && !b.classList.contains('d-none');
}

// show/hide rows according to the filter buttons
function applyFilter() {
  document.querySelectorAll('tr.task-row').forEach(row => {
    let show = true;
    if (currentFilter === 'OVERDUE') show = isOverdueRow(row);
    else if (currentFilter !== 'ALL') show = row.dataset.status === currentFilter;
    row.classList.toggle('d-none', !show);
  });
}

// recount the 5 number cards (only exist on the Action items page)
function refreshStats() {
  const total = document.getElementById('stat-total');
  if (!total) return;
  const rows = [...document.querySelectorAll('tr.task-row')];
  const count = s => rows.filter(r => r.dataset.status === s).length;
  total.textContent = rows.length;
  document.getElementById('stat-todo').textContent = count('TODO');
  document.getElementById('stat-progress').textContent = count('IN_PROGRESS');
  document.getElementById('stat-done').textContent = count('DONE');
  document.getElementById('stat-overdue').textContent = rows.filter(isOverdueRow).length;
}

document.addEventListener('click', async event => {

  // ---- filter buttons ----
  const filterBtn = event.target.closest('.filter-btn');
  if (filterBtn) {
    currentFilter = filterBtn.dataset.filter;
    document.querySelectorAll('.filter-btn').forEach(b => b.classList.toggle('active', b === filterBtn));
    applyFilter();
    return;
  }

  // ---- status buttons: To do / In progress / Done ----
  const statusBtn = event.target.closest('.status-btn');
  if (statusBtn) {
    const row = statusBtn.closest('tr.task-row');
    try {
      const res = await fetch(row.dataset.statusUrl, {
        method: 'POST',
        headers: postHeaders(),
        body: new URLSearchParams({ status: statusBtn.dataset.status })
      });
      if (!res.ok) { await ajaxFailed(res); return; }
      const data = await res.json();

      row.dataset.status = data.status;
      const badge = row.querySelector('.status-badge');
      badge.className = 'badge status-badge text-bg-' + data.badge;
      badge.textContent = data.label;
      row.querySelectorAll('.status-btn').forEach(b => b.classList.toggle('active', b.dataset.status === data.status));
      row.querySelector('.overdue-badge').classList.toggle('d-none', !data.overdue);
      row.querySelector('.task-desc').classList.toggle('text-decoration-line-through', data.status === 'DONE');
      row.querySelector('.task-desc').classList.toggle('text-muted', data.status === 'DONE');

      row.classList.remove('row-flash');
      void row.offsetWidth;               // restart the animation
      row.classList.add('row-flash');
      refreshStats();
      applyFilter();
    } catch (e) {
      alert('Could not update the task. Please try again.');
    }
    return;
  }

  // ---- delete task ----
  const delBtn = event.target.closest('.task-delete');
  if (delBtn) {
    if (!confirm('Delete this task?')) return;
    const row = delBtn.closest('tr.task-row');
    try {
      const res = await fetch(row.dataset.deleteUrl, { method: 'POST', headers: postHeaders() });
      if (!res.ok) { await ajaxFailed(res); return; }
      row.remove();
      refreshStats();
    } catch (e) {
      alert('Could not delete the task. Please try again.');
    }
  }
});

// =====================================================================
// DAY 4: dashboard doughnut chart (numbers come from data-... attributes)
// =====================================================================
const chartCanvas = document.getElementById('statusChart');
if (chartCanvas && typeof Chart !== 'undefined') {
  new Chart(chartCanvas, {
    type: 'doughnut',
    data: {
      labels: ['To do', 'In progress', 'Done'],
      datasets: [{
        data: [Number(chartCanvas.dataset.todo), Number(chartCanvas.dataset.progress), Number(chartCanvas.dataset.done)],
        backgroundColor: ['#6c757d', '#ffc107', '#198754']
      }]
    },
    options: { plugins: { legend: { position: 'bottom' } } }
  });
}
