ormat Date → "08:30 AM" */
function formatTime(date) {
  return date.toLocaleTimeString('en-US', {
    hour:'2-digit', minute:'2-digit', hour12:true
  });
}
eScheduledTime(timeStr) {
  const now = new Date();
  const [time, period] = timeStr.trim().split(' ');
  let [hours, minutes] = time.split(':').map(Number);

  if (period === 'PM' && hours !== 12) hours += 12;
  if (period === 'AM' && hours === 12) hours = 0;

  const d = new Date(now.getFullYear(), now.getMonth(), now.getDate(), hours, minutes, 0);
  return d;
}

/** Difference in minutes: positive = now is AFTER scheduled */
function diffMinutes(now, scheduled) {
  return (now - scheduled) / 60000;
}

/** F}

// ── TIME HELPERS ──────────────────────────────────────────────

/** Parse "08:30 AM" → today's Date object */
function parsnst currentEl = track.querySelector('.tl-item.current');
  if (currentEl) {
    setTimeout(() => currentEl.scrollIntoView({ behavior:'smooth', block:'center' }), 200);
  }

          Next arrival at <strong>${stop.scheduledTime}</strong>
        </div>` : ''}
      </div>

    </div>`;
  }).join('');

  // Scroll current stop into view
  co      ${stop.status === 'UPCOMING' && i === stops.findIndex(s=>s.status==='UPCOMING') ? `
        <div class="tl-next-msg">
          <i class="fa-solid fa-arrow-right"></i>
          Bus is currently at <strong>${stop.stopName}</strong>
        </div>` : ''}
  "tl-current-msg">
          <i class="fa-solid fa-location-dot"></i>el}</span>
          ${delayHtml}
        </div>
        ${isCurrent ? `
        <div class=v>
        <div class="tl-status-row">
          <span class="tl-status-badge ${statusClass}">${statusLab"tl-stop-name">${stop.stopName}</dio-col">
        <div class=

      <!-- Right: stop info -->
      <div class="tl-infdiv>
        ${!isLast ? `<div class="tl-line ${isPassed?'passed':''}"></div>` : ''}
      </div>lse"></div>' : ''}
          <div class="tl-dot-inner">${statusIcon}</div>
        </l-time">${stop.scheduledTime}</div>
        ${isCurrent ? `<div class="tl-now-label">NOW</div>` : ''}
      </div>

      <!-- Center: dot + line -->
      <div class="tl-center-col">
        <div class="tl-dot ${statusClass}">
          ${isCurrent ? '<div class="tl-dot-pue</span>`;
    }

    return `
    <div class="tl-item ${statusClass}" id="tl-${i}">

      <!-- Left: time -->
      <div class="tl-time-col">
        <div class="tlayHtml = `<span class="tl-delay ontime">On Timly`}
      </span>`;
    } else if (isCurrent) {
      de `${abs} min earMath.round(stop.diffMins));
      const late = stop.diffMins > 0;
      delayHtml = `<span class="tl-delay ${late?'late':'early'}">
        ${late ? `+${abs} min late` :     statusIcon  = '<i class="fa-regular fa-clock"></i>';
      statusLabel = 'Upcoming';
      statusClass = 'upcoming';
    }

    // Delay info for current stop
    let delayHtml = '';
    if (isCurrent && stop.diffMins !== 0) {
      const abs = Math.abs(fa-bus"></i>';
      statusLabel = '🚌 Bus is here';
      statusClass = 'current';
    } else {
 lass="fa-solid on  = '<i cClass = 'passed';
    } else if (isCurrent) {
      statusIcstatusLabel = '✓ Passed';
      status</i>';
      
      statusIcon  = '<i class="fa-solid fa-circle-check">let statusIcon, statusLabel, statusClass;
    if (isPassed) {- 1;

    // Status icon & label
    === 0;
    const isLast     = i === stops.length rst    = i nst isFistop.status === 'UPCOMING';
    coisUpcoming =  const isCurrent  = stop.status === 'CURRENT';
    const </div>`;
}

function renderTimelineTrack(stops) {
  const track = document.getElementById('timelineTrack');

  track.innerHTML = stops.map((stop, i) => {
    const isPassed   = stop.status === 'PASSED';
   ">Stops Remaining</div>
      <div class="sc-labelotal - passedCount}</div>
    num">${ts="sc-    <div clasi></div>
  id fa-route"></"><i class="fa-sol
      <div class="sc-icon="sc-card total-card">xt ? next.scheduledTime : '—'}</div>
    </div>
    <div classext Stop · ${ne"sc-num">${next ? next.stopName : '—'}</div>
      <div class="sc-label">Nt-card">
      <div class="sc-icon"><i class="fa-solid fa-forward"></i></div>
      <div class=exass="sc-card ndiv>
    <div cliv>
    </rent Stop</d="sc-label">Cur      <div class="sc-num">${current ? current.stopName : '—'}</div>
      <div class/i></div>
"fa-solid fa-bus"><ass="sc-icon"><i class=<div clc-card current-card">
      }</div>
      <div class="sc-label">Stops Passed</div>
    </div>
    <div class="s"sc-num">${passedCount   <div class=iv>
   le-check"></i></d="fa-solid fa-circlass="sc-icon"><i classcard">
      <div css="sc-card passed-
    <div cla').innerHTML = `ment.getElementById('summaryCards total = stops.length;
  docuCount, now) {
  constds(stops, current, next, passed
function renderSummaryCarrack(computed);
}
imelineTmeline
  renderTdCount, now);

  // Ti, nextStop, passerds(computed, currentStop Summary cards
  renderSummaryCa───────');

  //──────────────────────nsole.log('────────────@', nextStop.scheduledTime);
  cotopName,    'T STOP]',    nextStop.s   console.log('[NEXurrentStop.scheduledTime);
  if (nextStop) top.stopName, '@', cOP]', currentSonsole.log('[CURRENT ST if (currentStop) c;
  });
 s)} min`)? '+' : ''}${Math.round(s.diffMin ${s.diffMins > 0 tatus: ${s.status} | Diff:.scheduledTime} | SstopName} | Scheduled: ${s(`  Stop ${s.stopOrder}: ${s.
    console.logme(now));
  computed.forEach(s => {────────────────────────────────────────');
  console.log('[TIMELINE] Current time:', formatTisole.log('─;

  // Debug log
  con.status === 'PASSED').length = computed.filter(s => s
  const passedCount 'CURRENT');
  const nextStop     = computed.find(s => s.status === 'UPCOMING');.status ===   = computed.find(s => st currentStoped);

  consd = normalizeCurrent(comput(allStops);
  compute = computeStatuses  let computedt now = new Date();
ne() {
  cons─────
function renderTimeli──────────────────────────LINE ────────────DER TIMEeturn s;
  });
}

// ── RENCOMING' };
    }
    r > 0 ? 'PASSED' : 'UPstatus: s.diffMinsrder) {
      return { ...s, s.stopOrder !== best.stopOtatus === 'CURRENT' && {
    if (s.ssWithStatus.map(s => return stopa : b);

  s(b.diffMins) ? , b) =>
    Math.abs(a.diffMins) < Math.abts.reduce((a with smallest |diffMins|
  const best = currenCURRENT');
  if (currents.length <= 1) return stopsWithStatus;

  // Pick the onethStatus.filter(s => s.status === 'Wi currents = stopszeCurrent(stopsWithStatus) {
  const
 */
function normalihe one closest to now)RENT (t ONE stop is CUR}

/**
 * Ensure only  });
ate: scheduled };
stop, status, diffMins, scheduledDENT stop — if multiple qualify, pick the closest
    return { ...s >= -15) {
      status = 'CURRENT';
    } else {
      status = 'UPCOMING';
    }

    // Only one CURR      status = 'PASSED';
    } else if (diffMin) {
ffMins > 15t status;
    if (diRENT
    leeduled

    // Window: ±15 minutes around scheduled time = CURw, scheduled); // positive = we're past schMinutes(no    const scheduled = parseScheduledTime(stop.scheduledTime);
    const diffMins  = diffcomputeStatuses(stops) {
  const now = new Date();

  return stops.map((stop, i) => {
T | UPCOMING
 */
function URRENturns: PASSED | Cduled time.
 * Rearing current time with sche each stop by comp ofe status──────────────────
/**
 * Determin─────────────────GIC ──────TIMING LO

// ── CORE ;
}
  hideLoader()TimeString();
  }, UPDATE_INTERVAL);
.toLocalete() 'Updated ' + new DalementById('ssUpdated').textContent =
     al(updateTimer);
  updateTimer = setInterval(() => {
    renderTimeline();
    document.getErTimeline();
  if (updateTimer) clearIntervely then start auto-update
  rende

  // Render immediatb.to}`;${fb.from} → ${fbus"></i> ${fb.busName} &nbsp;|&nbsp; olid fa-t.getElementById('ssRoute').innerHTML =
    `<i class="fa-ste label
  const fb = FALLBACK_ROUTES[busId];
  if (fb) documen.display = 'block';

  // Set rouner').styledisplay      = 'flex';
  document.getElementById('timelineContaist('Using demo data for Bus ' + busId,'info');
  }

  document.getElementById('emptyState').style.display       = 'none';
  document.getElementById('statusStrip').style.();
      return;
    }
    allStops = fallback.stops;
    showToaLoader'error');
      hideId,data for Bus ' + buste lback data
    const fallback = FALLBACK_ROUTES[busId];
    if (!fallback) {
      showToast('No rou if (stops && stops.length > 0) {
      allStops = stops;
    } else {
      throw new Error('No stops from backend');
    }
  } catch(_) {
    // Use faltById('busIdInput').value = busId;
  showLoader();

  try {
    // Try backend first
    const stops = await Api.getStops(busId, Session.token());
   eline(busId) {
  currentBusId = busId;
  document.getElemen────────────────────────
async function loadTimime(new Date());
}

// ── LOAD TIMELINE ─────────────────────atT.textContent = formlock')yId('liveCetElementBdocument.gk() {
  ive clock
setInterval(updateClock, 1000);
updateClock();

function updateClocusIdInput').addEventListener('keydown', e => {
  if (e.key === 'Enter') document.getElementById('loadBtn').click();
});

// Start lrvation(rid, Session.token());
    if (res.bus) loadTimeline(res.bus.busId);
  } catch(e) { showToast(e.message,'error'); }
});

document.getElementById('bst res = await Api.getReseoast('No active ticket found','error'); return; }
  try {
    conionId');
  if (!rid) { showTconst rid = localStorage.getItem('rtr_reservat', async () => {
  tListener('click'myTicketBtn').addEvenentById(.getElemadTimeline(id);
});

documentloor'); return; }
  a Bus ID','errusIdInput').value);
  if (!id) { showToast('Please enter  { await Api.userLogout(Session.token()); } catch(_) {}
  Session.clear(); window.location.href = 'login.html';
});

document.getElementById('loadBtn').addEventListener('click', () => {
  const id = parseInt(document.getElementById('btBtn').addEventListener('click', async (e) => {
  e.preventDefault();
  tryList.toggle('open'));

const authLink = document.getElementById('authLink');
authLink.innerHTML = `<a href="#" id="logoutBtn" class="nav-btn"
  style="background:linear-gradient(135deg,var(--secondary),#c0253e)">
  <i class="fa-solid fa-right-from-bracket"></i> Logout</a>`;
document.getElementById('logouion.href = 'login.html';

document.getElementById('hamburger').addEventListener('click', () =>
  document.getElementById('navLinks').classde:73.8636 },
    ]
  }
};

// ── INIT ──────────────────────────────────────────────────────
if (!Session.isLoggedIn()) window.locatopName:'Pune Swargate', scheduledTime:'11:30 AM', latitude:18.5018, longitu  { stopOrder:6, st00 },
    tude:73.38ongititude:18.7600, l:'10:30 AM', lala',      scheduledTimeer:5, stopName:'Khandae:73.4072 },
      { stopOrd longitudtitude:18.7481,'10:15 AM', la      scheduledTime:Order:4, stopName:'Lonavala',:18.7878, longitude:73.3412 },
      { stop, latitude81 },
      { stopOrder:3, stopName:'Khopoli',       scheduledTime:'09:45 AM'ude:19.2183, longitude:72.97me:'Mumbai Dadar',  scheduledTime:'08:00 AM', latitude:19.0178, longitude:72.8478 },
      { stopOrder:2, stopName:'Thane',         scheduledTime:'08:45 AM', latitne',
    stops: [
      { stopOrder:1, stopNausName: 'Shivneri Express',
    from: 'Mumbai', to: 'Puitude:78.0081 },
    ]
  },
  4: {
    b, longM', latitude:27.1767uledTime:'10:30 A',       sched stopName:'AgraOrder:5,737 },
      { stop, longitude:77.6latitude:27.4924me:'09:30 AM', eduledTi'Mathura',    schtopName:      { stopOrder:4, s3320 },
 longitude:77.M', latitude:28.1487,8:30 ApName:'Palwal',     scheduledTime:'0Order:3, stoongitude:77.3178 },
      { stop5 AM', latitude:28.4089, lde:28.6692, longitude:77.2289 },
      { stopOrder:2, stopName:'Faridabad',  scheduledTime:'07:4AM', latitue:'07:00 eduledTime:'Delhi ISBT', schopOrder:1, stopNam   stops: [
      { st: 'Agra',
 from: 'Delhi', tovels',
       busName: 'Rajdhani Tra
  3: {
 itude:78.1198 },
    ]
  },9.9252, longlatitude: ime:'03:30 AM', uledTi',       sched:'MaduraopOrder:7, stopNamegitude:77.9695 },
      { st24, lon0.36ude:1AM', latitcheduledTime:'02:30 :6, stopName:'Dindigul',      s      { stopOrder.7047 },
Trichy',        scheduledTime:'01:30 AM', latitude:10.7905, longitude:784, stopName:'Villupuram',    scheduledTime:'11:30 PM', latitude:11.9401, longitude:79.4861 },
      { stopOrder:5, stopName:'   { stopOrder:9764 },
    longitude:79. PM', latitude:12.6921,:10Time:'10duledattu',  schengalpedTime:'09:30 PM', latitude:12.9249, longitude:80.1000 },
      { stopOrder:3, stopName:'Cherder:1, stopName:'Chennai CMBT',  scheduledTime:'09:00 PM', latitude:13.0694, longitude:80.1948 },
      { stopOrder:2, stopName:'Tambaram',      schedulitude:76.9558 },
    ]
  },
  2: {
    busName: 'SETC Super Express',
    from: 'Chennai', to: 'Madurai',
    stops: [
      { stopOur',             scheduledTime:'12:45 PM', latitude:11.1085, longitude:77.3411 },
      { stopOrder:10,stopName:'Coimbatore',           scheduledTime:'01:30 PM', latitude:11.0168, longledTime:'11:15 AM', latitude:11.2195, longitude:78.1673 },
      { stopOrder:8, stopName:'Erode',                scheduledTime:'12:00 PM', latitude:11.3410, longitude:77.7172 },
      { stopOrder:9, stopName:'TiruppscheduledTime:'10:30 AM', latitude:11.6643, longitude:78.1460 },
      { stopOrder:7, stopName:'Namakkal',             schedu,
      { stopOrder:5, stopName:'Villupuram',           scheduledTime:'08:40 AM', latitude:11.9401, longitude:79.4861 },
      { stopOrder:6, stopName:'Salem',                21, longitude:79.9764 },
      { stopOrder:4, stopName:'Tindivanam',           scheduledTime:'08:00 AM', latitude:12.2340, longitude:79.6530 }9249, longitude:80.1000 },
      { stopOrder:3, stopName:'Chengalpattu',         scheduledTime:'07:10 AM', latitude:12.69pName:'Tambaram',             scheduledTime:'06:30 AM', latitude:12.der:1, stopName:'Koyambedu Bus Stand', scheduledTime:'06:00 AM', latitude:13.0694, longitude:80.1948 },
      { stopOrder:2, stoai', to: 'Coimbatore',
    stops: [
      { stopOr (used when backend is unavailable) ─────────
const FALLBACK_ROUTES = {
  1: {
    busName: 'TNSTC Ultra Deluxe',
    from: 'Chennull;
let currentBusId = null;
let allStops     = [];   // raw stops from backend / fallback data

// ── Fallback data UPDATE_INTERVAL = 10000; // 10 seconds

let updateTimer  = n */

constpares current time with scheduled_time to determine stop status
onds
 * Comeline.js — Dynamic Journey Timeline
 * Auto-updates every 10 sec/**
 * tim