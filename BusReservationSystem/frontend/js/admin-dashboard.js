
/**
 * admin-dashboard.js
 * Complete admin dashboard logic — no booking functionality
 */

// ── AUTH GUARD ────────────────────────────────────────────────
const token = localStorage.getItem('rtr_token');
const role  = localStorage.getItem('rtr_role');
const name  = localStorage.getItem('rtr_name');

if (!token || role !== 'admin') {
  alert('Access denied. Admin login required.');
  window.location.href = 'login.html';
}

document.getElementById('adminName').textContent = name || 'Administrator';

// ── CLOCK ─────────────────────────────────────────────────────
setInterval(() => {
  document.getElementById('tbClock').textContent =
    new Date().toLocaleTimeString('en-US', { hour12: true });
}, 1000);

// ── NAVIGATION ────────────────────────────────────────────────
const SECTIONS = { dashboard:'Dashboard', buses:'Manage Buses', bookings:'All Bookings', seats:'Seat Management' };

document.querySelectorAll('.sb-link[data-sec]').forEach(link => {
  link.addEventListener('click', e => {
    e.preventDefault();
    showSection(link.dataset.sec);
  });
});

function showSection(sec) {
  document.querySelectorAll('.sec').forEach(s => s.classList.remove('active'));
  document.querySelectorAll('.sb-link').forEach(l => l.classList.remove('active'));
  document.getElementById('sec-' + sec).classList.add('active');
  document.querySelector(`.sb-link[data-sec="${sec}"]`)?.classList.add('active');
  document.getElementById('topbarTitle').textContent = SECTIONS[sec] || sec;
  document.getElementById('sidebar').classList.remove('open');

  if (sec === 'dashboard') loadDashboard();
  if (sec === 'buses')     loadBuses();
  if (sec === 'bookings')  loadBookings();
  if (sec === 'seats')     populateBusSelect();
}

function refreshCurrent() {
  const active = document.querySelector('.sb-link.active');
  if (active) showSection(active.dataset.sec);
}

// Hamburger
document.getElementById('hamburger').addEventListener('click', () =>
  document.getElementById('sidebar').classList.toggle('open'));

// Logout
document.getElementById('logoutBtn').addEventListener('click', async () => {
  try { await fetch(`http://localhost:8080/api/auth/admin/logout?token=${token}`, { method:'POST' }); }
  catch(_) {}
  ['rtr_token','rtr_role','rtr_name','rtr_userId'].forEach(k => localStorage.removeItem(k));
  window.location.href = 'login.html';
});

// ── CHARTS ────────────────────────────────────────────────────
let bookingChart, seatChart;

function initCharts(data) {
  // Booking trends — last 7 days (simulated from total)
  const days   = ['Mon','Tue','Wed','Thu','Fri','Sat','Sun'];
  const total  = data.totalBookings || 0;
  const values = days.map((_, i) => Math.max(0, Math.round(total / 7 + (Math.random()-0.5) * 3)));

  const bCtx = document.getElementById('bookingChart').getContext('2d');
  if (bookingChart) bookingChart.destroy();
  bookingChart = new Chart(bCtx, {
    type: 'bar',
    data: {
      labels: days,
      datasets: [{
        label: 'Bookings',
        data: values,
        backgroundColor: 'rgba(124,58,237,0.6)',
        borderColor: '#7c3aed',
        borderWidth: 2,
        borderRadius: 6,
      }]
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      plugins: { legend: { display: false } },
      scales: {
        x: { grid: { color:'rgba(255,255,255,.05)' }, ticks: { color:'#8b8ba7', font:{ size:10 } } },
        y: { grid: { color:'rgba(255,255,255,.05)' }, ticks: { color:'#8b8ba7', font:{ size:10 } }, beginAtZero: true }
      }
    }
  });

  // Seat availability — doughnut
  const sCtx = document.getElementById('seatChart').getContext('2d');
  if (seatChart) seatChart.destroy();
  seatChart = new Chart(sCtx, {
    type: 'doughnut',
    data: {
      labels: ['Available', 'Booked'],
      datasets: [{
        data: [data.availableSeats || 0, data.bookedSeats || 0],
        backgroundColor: ['rgba(16,185,129,0.8)', 'rgba(239,68,68,0.8)'],
        borderColor: ['#10b981','#ef4444'],
        borderWidth: 2,
      }]
    },
    options: {
      responsive: true, maintainAspectRatio: false,
      plugins: {
        legend: { position:'bottom', labels: { color:'#8b8ba7', padding:16 } }
      },
      cutout: '65%'
    }
  });
}

// ── DASHBOARD ─────────────────────────────────────────────────
async function loadDashboard() {
  try {
    const data = await apiFetch('/api/admin/dashboard');
    document.getElementById('sBuses').textContent    = data.totalBuses    ?? '0';
    document.getElementById('sBookings').textContent = data.totalBookings ?? '0';
    document.getElementById('sUsers').textContent    = data.totalUsers    ?? '0';
    document.getElementById('sRevenue').textContent  = data.totalRevenue
      ? '₹' + Math.round(data.totalRevenue).toLocaleString() : '₹0';
    document.getElementById('sAvail').textContent    = data.availableSeats ?? '0';
    document.getElementById('sBooked').textContent   = data.bookedSeats   ?? '0';
    document.getElementById('lastRefresh').textContent = 'Updated ' + new Date().toLocaleTimeString();
    initCharts(data);
    renderRecentBookings(data.recentBookings || []);
  } catch(e) {
    console.error('Dashboard error:', e);
    // Show zeros instead of failing silently
    ['sBuses','sBookings','sUsers','sAvail','sBooked'].forEach(id =>
      document.getElementById(id).textContent = '0');
    document.getElementById('sRevenue').textContent = '₹0';
    document.getElementById('lastRefresh').textContent = 'Backend offline — start backend first';
    initCharts({ totalBookings:0, availableSeats:0, bookedSeats:0 });
    renderRecentBookings([]);
    showToast('Backend not reachable. Start the backend server first.', 'error');
  }
}

function renderRecentBookings(list) {
  const tbody = document.getElementById('recentBody');
  if (!list.length) {
    tbody.innerHTML = '<tr><td colspan="7" class="loading-row">No bookings found</td></tr>';
    return;
  }
  tbody.innerHTML = list.map(b => `
    <tr>
      <td><strong>#${b.reservationId}</strong></td>
      <td>${b.passengerName || '—'}</td>
      <td>${b.busName || '—'}</td>
      <td>${b.from || '—'} → ${b.to || '—'}</td>
      <td>${b.date || '—'}</td>
      <td>${b.amount ? '₹' + b.amount : '—'}</td>
      <td><span class="badge ${(b.status||'').toLowerCase()}">${b.status || '—'}</span></td>
    </tr>`).join('');
}

// ── BUSES ─────────────────────────────────────────────────────
let allBuses = [];

async function loadBuses() {
  try {
    allBuses = await apiFetch('/api/admin/buses');
    renderBuses(allBuses);
    document.getElementById('busCount').textContent = allBuses.length + ' buses';
  } catch(e) {
    showToast('Failed to load buses: ' + e.message, 'error');
    document.getElementById('busBody').innerHTML =
      '<tr><td colspan="9" class="loading-row">Failed to load</td></tr>';
  }
}

function renderBuses(list) {
  const tbody = document.getElementById('busBody');
  if (!list.length) {
    tbody.innerHTML = '<tr><td colspan="9" class="loading-row">No buses found</td></tr>';
    return;
  }
  tbody.innerHTML = list.map(b => `
    <tr>
      <td><strong>#${b.busId}</strong></td>
      <td>${b.busName}</td>
      <td><span class="badge confirmed">${b.busType || '—'}</span></td>
      <td>${b.routeFrom} → ${b.routeTo}</td>
      <td>${b.departureTime || '—'}</td>
      <td>${b.arrivalTime || '—'}</td>
      <td>${b.seats || '—'} / <span style="color:#34d399">${b.availableSeats || 0} avail</span></td>
      <td>${b.price ? '₹' + b.price : '—'}</td>
      <td>
        <div style="display:flex;gap:.4rem">
          <button class="btn-icon edit" onclick="openBusModal(${b.busId})" title="Edit">
            <i class="fa-solid fa-pen"></i>
          </button>
          <button class="btn-icon delete" onclick="openDeleteModal(${b.busId},'${b.busName}')" title="Delete">
            <i class="fa-solid fa-trash"></i>
          </button>
        </div>
      </td>
    </tr>`).join('');
}

function filterTable(tbodyId, query) {
  const q = query.toLowerCase();
  document.querySelectorAll(`#${tbodyId} tr`).forEach(row => {
    row.style.display = row.textContent.toLowerCase().includes(q) ? '' : 'none';
  });
}

// ── BUS MODAL ─────────────────────────────────────────────────
function openBusModal(busId) {
  document.getElementById('editBusId').value = busId || '';
  document.getElementById('modalTitle').innerHTML =
    busId ? '<i class="fa-solid fa-pen"></i> Edit Bus'
          : '<i class="fa-solid fa-plus"></i> Add New Bus';

  if (busId) {
    const bus = allBuses.find(b => b.busId === busId);
    if (bus) {
      document.getElementById('fBusName').value = bus.busName || '';
      document.getElementById('fBusType').value = bus.busType || 'AC Seater';
      document.getElementById('fDriver').value  = bus.driverName || '';
      document.getElementById('fPrice').value   = bus.price || '';
      document.getElementById('fFrom').value    = bus.routeFrom || '';
      document.getElementById('fTo').value      = bus.routeTo || '';
      document.getElementById('fDep').value     = bus.departureTime || '';
      document.getElementById('fArr').value     = bus.arrivalTime || '';
      document.getElementById('fSeats').value   = bus.seats || '';
    }
  } else {
    ['fBusName','fDriver','fPrice','fFrom','fTo','fDep','fArr','fSeats'].forEach(id =>
      document.getElementById(id).value = '');
    document.getElementById('fBusType').value = 'AC Seater';
  }
  document.getElementById('busModal').style.display = 'flex';
}

function closeBusModal(e) {
  if (!e || e.target === document.getElementById('busModal'))
    document.getElementById('busModal').style.display = 'none';
}

async function saveBus() {
  const busId = document.getElementById('editBusId').value;
  const name  = document.getElementById('fBusName').value.trim();
  const from  = document.getElementById('fFrom').value.trim();
  const to    = document.getElementById('fTo').value.trim();
  const seats = document.getElementById('fSeats').value;

  if (!name || !from || !to || !seats) {
    showToast('Please fill all required fields', 'error'); return;
  }

  const body = {
    busName:       name,
    busType:       document.getElementById('fBusType').value,
    driverName:    document.getElementById('fDriver').value.trim(),
    price:         parseFloat(document.getElementById('fPrice').value) || 400,
    routeFrom:     from,
    routeTo:       to,
    departureTime: document.getElementById('fDep').value.trim(),
    arrivalTime:   document.getElementById('fArr').value.trim(),
    seats:         parseInt(seats),
  };

  try {
    if (busId) {
      await apiFetch(`/api/admin/buses/${busId}`, 'PUT', body);
      showToast('Bus updated successfully', 'success');
    } else {
      await apiFetch('/api/admin/buses', 'POST', body);
      showToast('Bus added successfully', 'success');
    }
    document.getElementById('busModal').style.display = 'none';
    loadBuses();
  } catch(e) {
    showToast('Error: ' + e.message, 'error');
  }
}

// ── DELETE ────────────────────────────────────────────────────
let deleteBusId = null;

function openDeleteModal(busId, busName) {
  deleteBusId = busId;
  document.getElementById('deleteBusName').textContent = busName;
  document.getElementById('deleteModal').style.display = 'flex';
}

function closeDeleteModal() {
  document.getElementById('deleteModal').style.display = 'none';
  deleteBusId = null;
}

async function confirmDelete() {
  if (!deleteBusId) return;
  try {
    await apiFetch(`/api/admin/buses/${deleteBusId}`, 'DELETE');
    showToast('Bus deleted', 'success');
    closeDeleteModal();
    loadBuses();
  } catch(e) {
    showToast('Delete failed: ' + e.message, 'error');
  }
}

// ── BOOKINGS ──────────────────────────────────────────────────
let allBookings = [];

async function loadBookings() {
  try {
    allBookings = await apiFetch('/api/admin/bookings');
    renderBookings(allBookings);
    document.getElementById('bookingCount').textContent = allBookings.length + ' bookings';
  } catch(e) {
    showToast('Failed to load bookings: ' + e.message, 'error');
    document.getElementById('bookingBody').innerHTML =
      '<tr><td colspan="8" class="loading-row">Failed to load</td></tr>';
  }
}

function renderBookings(list) {
  const tbody = document.getElementById('bookingBody');
  if (!list.length) {
    tbody.innerHTML = '<tr><td colspan="9" class="loading-row">No bookings found</td></tr>';
    return;
  }
  tbody.innerHTML = list.map(b => {
    const isCancelled = (b.reservationStatus || '').toLowerCase() === 'cancelled';
    return `
    <tr id="booking-row-${b.reservationId}">
      <td><strong>#${b.reservationId}</strong></td>
      <td>—</td>
      <td>${b.bus ? b.bus.busName : '—'}</td>
      <td>${b.source || '—'} → ${b.destination || '—'}</td>
      <td>${b.seatNumbers || b.seatsBooked || '—'}</td>
      <td>${b.reservationDate || '—'}</td>
      <td>${b.totalPrice ? '₹' + b.totalPrice : '—'}</td>
      <td><span class="badge ${(b.reservationStatus||'').toLowerCase()}" id="status-badge-${b.reservationId}">${b.reservationStatus || '—'}</span></td>
      <td>
        ${isCancelled
          ? '<span style="color:#6b6b8a;font-size:.78rem">Cancelled</span>'
          : `<button class="btn btn-sm btn-cancel" onclick="openCancelConfirm(${b.reservationId})">
               <i class="fa-solid fa-xmark"></i> Cancel
             </button>`
        }
      </td>
    </tr>`;
  }).join('');
}

function filterBookings() {
  const q      = document.getElementById('bookingSearch').value.toLowerCase();
  const status = document.getElementById('statusFilter').value;
  const filtered = allBookings.filter(b => {
    const matchQ = !q || JSON.stringify(b).toLowerCase().includes(q);
    const matchS = !status || b.reservationStatus === status;
    return matchQ && matchS;
  });
  renderBookings(filtered);
}

// ── CANCEL TICKET ─────────────────────────────────────────────
let cancelTargetId = null;

function openCancelConfirm(reservationId) {
  cancelTargetId = reservationId;
  document.getElementById('cancelTicketId').textContent = '#' + String(reservationId).padStart(6, '0');
  document.getElementById('cancelModal').style.display = 'flex';
}

function closeCancelModal() {
  document.getElementById('cancelModal').style.display = 'none';
  cancelTargetId = null;
}

async function confirmCancelTicket() {
  if (!cancelTargetId) return;

  const btn = document.getElementById('confirmCancelBtn');
  btn.disabled = true;
  btn.innerHTML = '<i class="fa-solid fa-spinner fa-spin"></i> Cancelling...';

  try {
    // Call backend cancel API
    await apiFetch(`/api/reservations/cancel/${cancelTargetId}`, 'PUT');

    // Update local state immediately (no full reload)
    const booking = allBookings.find(b => b.reservationId === cancelTargetId);
    if (booking) booking.reservationStatus = 'Cancelled';

    // Update the row in DOM without re-rendering entire table
    const badge = document.getElementById(`status-badge-${cancelTargetId}`);
    if (badge) {
      badge.textContent = 'Cancelled';
      badge.className   = 'badge cancelled';
    }
    const row = document.getElementById(`booking-row-${cancelTargetId}`);
    if (row) {
      const actionCell = row.querySelector('td:last-child');
      if (actionCell) actionCell.innerHTML = '<span style="color:#6b6b8a;font-size:.78rem">Cancelled</span>';
    }

    // Update booking count badge
    const confirmed = allBookings.filter(b => b.reservationStatus === 'Confirmed').length;
    document.getElementById('bookingCount').textContent = allBookings.length + ' bookings';

    closeCancelModal();
    showToast(`Ticket #${cancelTargetId} cancelled — seat freed`, 'success');

    // Refresh dashboard stats silently
    loadDashboard();

  } catch(e) {
    showToast('Cancel failed: ' + e.message, 'error');
  } finally {
    btn.disabled = false;
    btn.innerHTML = '<i class="fa-solid fa-xmark"></i> Yes, Cancel Ticket';
  }
}

// ── SEATS ─────────────────────────────────────────────────────
async function populateBusSelect() {
  try {
    const buses = await apiFetch('/api/admin/buses');
    const sel   = document.getElementById('seatBusSelect');
    sel.innerHTML = '<option value="">— Select a Bus —</option>' +
      buses.map(b => `<option value="${b.busId}">${b.busName} (${b.routeFrom}→${b.routeTo})</option>`).join('');
  } catch(e) {
    showToast('Failed to load buses', 'error');
  }
}

async function loadSeats() {
  const busId = document.getElementById('seatBusSelect').value;
  if (!busId) {
    document.getElementById('seatContent').style.display = 'none';
    document.getElementById('seatEmpty').style.display   = 'block';
    return;
  }

  try {
    const layout = await apiFetch(`/api/admin/seats/${busId}`);
    document.getElementById('seatContent').style.display = 'block';
    document.getElementById('seatEmpty').style.display   = 'none';

    document.getElementById('seatInfoBar').innerHTML = `
      <span><i class="fa-solid fa-bus"></i> <strong>${layout.busName}</strong></span>
      <span>Type: <strong>${layout.busType || '—'}</strong></span>
      <span>Total: <strong>${layout.totalSeats}</strong></span>
      <span style="color:#34d399">Available: <strong>${layout.availableSeats}</strong></span>
      <span style="color:#f87171">Booked: <strong>${layout.bookedSeats}</strong></span>`;

    renderSeatGrid(layout, busId);
  } catch(e) {
    showToast('Failed to load seats: ' + e.message, 'error');
  }
}

function renderSeatGrid(layout, busId) {
  const grid = document.getElementById('seatGrid');
  const rows = {};
  layout.seats.forEach(s => {
    if (!rows[s.row]) rows[s.row] = [];
    rows[s.row].push(s);
  });

  // Column headers
  document.getElementById('seatColLabels').innerHTML =
    '<span class="row-label"></span>' +
    '<span>1</span><span>2</span>' +
    '<span class="aisle-gap"></span>' +
    '<span>3</span><span>4</span>';

  grid.innerHTML = Object.keys(rows).sort().map(rowKey => {
    const rowSeats = rows[rowKey].sort((a,b) => a.col - b.col);
    const left  = rowSeats.filter(s => s.col <= 2);
    const right = rowSeats.filter(s => s.col > 2);

    const seatHtml = (s) => {
      const cls = s.status === 'BOOKED' ? 'booked' : 'available';
      const icon = s.status === 'BOOKED' ? 'fa-ban' : 'fa-couch';
      return `<div class="seat ${cls}" data-num="${s.seatNumber}"
        onclick="${s.status !== 'BOOKED' ? `toggleSeat(${busId},'${s.seatNumber}')` : ''}"
        title="${s.seatNumber} — ${s.status}">
        <i class="fa-solid ${icon}"></i>
        <span>${s.seatNumber}</span>
      </div>`;
    };

    return `<div class="seat-row">
      <div class="row-label">${rowKey}</div>
      ${left.map(seatHtml).join('')}
      <div class="aisle-gap"></div>
      ${right.map(seatHtml).join('')}
    </div>`;
  }).join('');
}

async function toggleSeat(busId, seatNum) {
  try {
    await apiFetch(`/api/admin/seats/${busId}/${seatNum}`, 'PUT');
    showToast(`Seat ${seatNum} toggled`, 'success');
    loadSeats();
  } catch(e) {
    showToast('Failed to toggle seat: ' + e.message, 'error');
  }
}

// ── API HELPER ────────────────────────────────────────────────
async function apiFetch(path, method = 'GET', body = null) {
  const url = new URL('http://localhost:8080' + path);
  url.searchParams.set('token', token);

  const opts = { method, headers: { 'Content-Type': 'application/json' } };
  if (body) opts.body = JSON.stringify(body);

  const res  = await fetch(url.toString(), opts);
  const data = await res.json().catch(() => ({}));
  if (!res.ok) throw new Error(data.message || `HTTP ${res.status}`);
  return data;
}

// ── TOAST ─────────────────────────────────────────────────────
function showToast(msg, type = 'info') {
  let c = document.getElementById('toast-container');
  const t = document.createElement('div');
  t.className = `toast ${type}`;
  const icons = { success:'circle-check', error:'circle-xmark', info:'circle-info', warning:'triangle-exclamation' };
  t.innerHTML = `<i class="fa-solid fa-${icons[type]||'circle-info'}"></i> ${msg}`;
  c.appendChild(t);
  setTimeout(() => t.remove(), 3000);
}

// ── INIT ──────────────────────────────────────────────────────
loadDashboard();
