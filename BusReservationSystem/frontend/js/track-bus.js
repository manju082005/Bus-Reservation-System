/**
 * track-bus.js — Real-time bus tracking with reverse geocoding
 * Uses OpenCage Geocoding API (free tier: 2500 req/day)
 * Falls back to Nominatim (OpenStreetMap) if OpenCage fails
 */

// ── CONFIG ──────────────────────────────────────────────────
// Get free key at: https://opencagedata.com/users/sign_up
const OPENCAGE_KEY = 'YOUR_OPENCAGE_API_KEY';
const POLL_INTERVAL_MS = 5000; // 5 seconds

// City coordinates
const CITY_COORDS = {
  'Chennai':[13.0827,80.2707],'Coimbatore':[11.0168,76.9558],
  'Madurai':[9.9252,78.1198],'Trichy':[10.7905,78.7047],
  'Salem':[11.6643,78.1460],'Tirunelveli':[8.7139,77.7567],
  'Bangalore':[12.9716,77.5946],'Hyderabad':[17.3850,78.4867],
  'Mumbai':[19.0760,72.8777],'Pune':[18.5204,73.8567],
  'Delhi':[28.6139,77.2090],'Agra':[27.1767,78.0081],
  'Jaipur':[26.9124,75.7873],'Kochi':[9.9312,76.2673],
  'Vijayawada':[16.5062,80.6480],'Kolkata':[22.5726,88.3639],
  'Goa':[15.2993,74.1240],'Ooty':[11.4102,76.6950],
  'Kanyakumari':[8.0883,77.5385],'Pondicherry':[11.9416,79.8083],
  'Rameswaram':[9.2876,79.3129],'Nagercoil':[8.1833,77.4119],
  'Erode':[11.3410,77.7172],'Tiruppur':[11.1085,77.3411],
  'Thanjavur':[10.7870,79.1378],'Vellore':[12.9165,79.1325],
  'Thoothukudi':[8.7642,78.1348],'Mysore':[12.2958,76.6394],
  'Nagpur':[21.1458,79.0882],'Ahmedabad':[23.0225,72.5714],
  'Chandigarh':[30.7333,76.7794],'Lucknow':[26.8467,80.9462],
  'Varanasi':[25.3176,82.9739],'Bhopal':[23.2599,77.4126],
  'Tirupati':[13.6288,79.4192],'Visakhapatnam':[17.6868,83.2185],
};

// Route waypoints for timeline
const ROUTE_WAYPOINTS = {
  'Chennai-Coimbatore':['Chennai','Chengalpattu','Villupuram','Salem','Erode','Tiruppur','Coimbatore'],
  'Chennai-Madurai':['Chennai','Tindivanam','Villupuram','Trichy','Dindigul','Madurai'],
  'Chennai-Bangalore':['Chennai','Krishnagiri','Hosur','Electronic City','Bangalore'],
  'Chennai-Trichy':['Chennai','Villupuram','Kumbakonam','Trichy'],
  'Bangalore-Mumbai':['Bangalore','Tumkur','Hubli','Belgaum','Kolhapur','Pune','Mumbai'],
  'Mumbai-Pune':['Mumbai','Thane','Khopoli','Lonavala','Pune'],
  'Delhi-Agra':['Delhi','Faridabad','Mathura','Agra'],
  'Delhi-Jaipur':['Delhi','Gurgaon','Alwar','Jaipur'],
  'Hyderabad-Vijayawada':['Hyderabad','Nalgonda','Miryalaguda','Vijayawada'],
  'Coimbatore-Ooty':['Coimbatore','Mettupalayam','Ooty'],
  'Madurai-Rameswaram':['Madurai','Paramakudi','Rameswaram'],
};

// Nearby landmarks per city
const CITY_LANDMARKS = {
  'Chennai':['Marina Beach','Kapaleeshwarar Temple','Central Railway Station','T. Nagar'],
  'Coimbatore':['Brookefields Mall','Ukkadam Bus Stand','Codissia Trade Fair'],
  'Madurai':['Meenakshi Amman Temple','Thirumalai Nayakkar Palace','Madurai Junction'],
  'Bangalore':['MG Road','Lalbagh','Cubbon Park','Majestic Bus Stand'],
  'Mumbai':['Gateway of India','Chhatrapati Shivaji Terminus','Marine Drive'],
  'Delhi':['India Gate','Red Fort','Connaught Place','ISBT Kashmere Gate'],
  'Hyderabad':['Charminar','Hussain Sagar','Hitech City','Secunderabad Station'],
  'Pune':['Shaniwar Wada','Aga Khan Palace','Swargate Bus Stand'],
  'Jaipur':['Hawa Mahal','Amber Fort','City Palace','Sindhi Camp Bus Stand'],
};

// ── STATE ────────────────────────────────────────────────────
let map, busMarker, routeLine, stompClient;
let trackInterval = null;
let isPaused      = false;
let currentBusId  = null;
let currentBusData = null;
let geocodeCache  = {};  // cache lat,lng → location name
let progress      = 0;

// ── INIT ─────────────────────────────────────────────────────
if (!Session.isLoggedIn()) window.location.href = 'login.html';

window.addEventListener('scroll', () =>
  document.getElementById('navbar').classList.toggle('scrolled', window.scrollY > 20));

document.getElementById('hamburger').addEventListener('click', () =>
  document.getElementById('navLinks').classList.toggle('open'));

const authLink = document.getElementById('authLink');
authLink.innerHTML = `<a href="#" id="logoutBtn" class="nav-btn"
  style="background:linear-gradient(135deg,var(--secondary),#c0253e)">
  <i class="fa-solid fa-right-from-bracket"></i> Logout</a>`;
document.getElementById('logoutBtn').addEventListener('click', async (e) => {
  e.preventDefault();
  try { await Api.userLogout(Session.token()); } catch(_) {}
  Session.clear(); window.location.href = 'login.html';
});

// Track my ticket button
document.getElementById('trackMyTicketBtn').addEventListener('click', async () => {
  const savedId = localStorage.getItem('rtr_reservationId');
  if (!savedId) { showToast('No active ticket found. Book a ticket first.','error'); return; }
  document.getElementById('trackInput').value = savedId;
  startTracking(savedId);
});

document.getElementById('trackBtn').addEventListener('click', () => {
  const id = document.getElementById('trackInput').value.trim();
  if (!id) { showToast('Please enter a Ticket ID','error'); return; }
  startTracking(id);
});

document.getElementById('trackInput').addEventListener('keydown', (e) => {
  if (e.key === 'Enter') document.getElementById('trackBtn').click();
});

// ── START TRACKING ───────────────────────────────────────────
async function startTracking(ticketId) {
  showLoader();
  try {
    const reservation = await Api.getReservation(ticketId, Session.token());
    const bus = reservation.bus;
    if (!bus) throw new Error('Bus information not found for this ticket');

    currentBusId   = bus.busId;
    currentBusData = { ...bus, reservationDate: reservation.reservationDate };

    document.getElementById('emptyTrack').style.display    = 'none';
    document.getElementById('trackingPanel').style.display = 'block';

    initUI(bus);
    initMap(bus);
    buildTimeline(bus.routeFrom, bus.routeTo);
    buildLandmarks(bus.routeFrom, bus.routeTo);

    // Start polling
    if (trackInterval) clearInterval(trackInterval);
    progress = getInitialProgress();
    pollLocation();
    trackInterval = setInterval(pollLocation, POLL_INTERVAL_MS);

    // Try WebSocket
    connectWebSocket(bus.busId);

  } catch (err) {
    showToast(err.message, 'error');
  } finally {
    hideLoader();
  }
}

// ── INIT UI ──────────────────────────────────────────────────
function initUI(bus) {
  document.getElementById('rsFrom').textContent    = bus.routeFrom;
  document.getElementById('rsTo').textContent      = bus.routeTo;
  document.getElementById('progressFrom').textContent = bus.routeFrom;
  document.getElementById('progressTo').textContent   = bus.routeTo;
  document.getElementById('busNameVal').textContent   = bus.busName;
}

// ── INIT MAP ─────────────────────────────────────────────────
function initMap(bus) {
  if (map) { map.remove(); map = null; }

  const from = CITY_COORDS[bus.routeFrom] || [20.5937, 78.9629];
  const to   = CITY_COORDS[bus.routeTo]   || [20.5937, 78.9629];
  const mid  = [(from[0]+to[0])/2, (from[1]+to[1])/2];

  map = L.map('map').setView(mid, 7);

  // Dark tile
  L.tileLayer('https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}{r}.png', {
    attribution: '&copy; OpenStreetMap &copy; CARTO', maxZoom: 18
  }).addTo(map);

  // Route line
  routeLine = L.polyline([from, to], {
    color:'#7c3aed', weight:4, opacity:0.7, dashArray:'8,4'
  }).addTo(map);

  // From marker
  L.marker(from, { icon: cityIcon('🟢') }).addTo(map)
   .bindPopup(`<b>🚌 Departure</b><br>${bus.routeFrom}`);

  // To marker
  L.marker(to, { icon: cityIcon('🏁') }).addTo(map)
   .bindPopup(`<b>🏁 Destination</b><br>${bus.routeTo}`);

  // Bus marker
  busMarker = L.marker(from, { icon: busIcon() }).addTo(map);
  busMarker.bindPopup(`<b>🚌 ${bus.busName}</b><br>Loading location...`);

  map.fitBounds(routeLine.getBounds(), { padding:[50,50] });

  // Controls
  document.getElementById('centerBtn').onclick = () =>
    map.fitBounds(routeLine.getBounds(), { padding:[50,50] });

  document.getElementById('pauseBtn').onclick = () => {
    isPaused = !isPaused;
    const btn = document.getElementById('pauseBtn');
    btn.innerHTML = isPaused ? '<i class="fa-solid fa-play"></i>' : '<i class="fa-solid fa-pause"></i>';
    document.getElementById('liveLabel').textContent = isPaused ? 'Paused' : 'Live Tracking';
  };
}

function cityIcon(emoji) {
  return L.divIcon({ html:`<div style="font-size:1.4rem">${emoji}</div>`, className:'', iconSize:[28,28], iconAnchor:[14,14] });
}

function busIcon() {
  return L.divIcon({
    html:`<div class="map-bus-icon"><i class="fa-solid fa-bus"></i></div>`,
    className:'bus-map-marker', iconSize:[40,40], iconAnchor:[20,20]
  });
}

// ── POLL LOCATION ────────────────────────────────────────────
async function pollLocation() {
  if (isPaused) return;

  try {
    // Try backend first
    const loc = await Api.getBusLocation(currentBusId, Session.token());
    updateTrackingUI(loc.latitude, loc.longitude, loc);
  } catch(_) {
    // Fallback: simulate movement
    simulateMovement();
  }
}

// ── SIMULATE MOVEMENT (fallback) ─────────────────────────────
function simulateMovement() {
  if (!currentBusData) return;

  progress = Math.min(0.99, progress + 0.003 + Math.random()*0.004);

  const from = CITY_COORDS[currentBusData.routeFrom] || [13.0827,80.2707];
  const to   = CITY_COORDS[currentBusData.routeTo]   || [11.0168,76.9558];

  const lat = from[0] + (to[0]-from[0])*progress + (Math.random()-0.5)*0.008;
  const lng = from[1] + (to[1]-from[1])*progress + (Math.random()-0.5)*0.008;

  const speed = 45 + Math.random()*25;
  const etaMins = Math.round((1-progress)*240);
  const eta = etaMins > 60 ? `${Math.floor(etaMins/60)}h ${etaMins%60}m` : `${etaMins} min`;

  updateTrackingUI(lat, lng, {
    speedKmh: Math.round(speed*10)/10,
    progressPercent: Math.round(progress*1000)/10,
    estimatedArrival: eta,
    status: progress >= 0.98 ? 'ARRIVED' : 'ON_ROUTE',
    busName: currentBusData.busName,
  });
}

// ── UPDATE ALL UI ────────────────────────────────────────────
async function updateTrackingUI(lat, lng, data) {
  // Move bus marker on map
  if (busMarker) busMarker.setLatLng([lat, lng]);

  // Update stats
  const speed = data.speedKmh || 0;
  const pct   = data.progressPercent || Math.round(progress*1000)/10;
  const eta   = data.estimatedArrival || '—';
  const status = data.status || 'ON_ROUTE';

  document.getElementById('speedVal').textContent  = speed + ' km/h';
  document.getElementById('etaVal').textContent    = eta;
  document.getElementById('statusVal').textContent = formatStatus(status);
  document.getElementById('bannerSpeed').textContent = speed + ' km/h';
  document.getElementById('bannerEta').textContent   = 'ETA: ' + eta;

  // Progress bar
  document.getElementById('progressFill').style.width = pct + '%';
  document.getElementById('progressPct').textContent  = pct + '%';
  document.getElementById('rsProgress').style.width   = pct + '%';
  document.getElementById('rsBusIcon').style.left     = Math.min(pct, 95) + '%';

  // Update timeline
  updateTimeline(pct);

  // Timestamp
  const now = new Date().toLocaleTimeString();
  document.getElementById('lastUpdated').textContent = 'Updated ' + now;
  document.getElementById('bannerUpdated').textContent = 'Last updated: ' + now;

  // Reverse geocode
  await reverseGeocode(lat, lng, data);
}

// ── REVERSE GEOCODING ────────────────────────────────────────
async function reverseGeocode(lat, lng, data) {
  const cacheKey = `${lat.toFixed(3)},${lng.toFixed(3)}`;

  if (geocodeCache[cacheKey]) {
    displayLocation(geocodeCache[cacheKey], lat, lng, data);
    return;
  }

  // Show loading while fetching
  setLocationLoading();

  // Try OpenCage first (if key provided)
  if (OPENCAGE_KEY !== 'YOUR_OPENCAGE_API_KEY') {
    try {
      const result = await geocodeOpenCage(lat, lng);
      if (result) {
        geocodeCache[cacheKey] = result;
        displayLocation(result, lat, lng, data);
        console.log('[OpenCage Response]', result);
        return;
      }
    } catch(e) { console.warn('[OpenCage failed]', e.message); }
  }

  // Fallback: Nominatim (OpenStreetMap) — free, no key needed
  try {
    const result = await geocodeNominatim(lat, lng);
    if (result) {
      geocodeCache[cacheKey] = result;
      displayLocation(result, lat, lng, data);
      console.log('[Nominatim Response]', result);
      return;
    }
  } catch(e) { console.warn('[Nominatim failed]', e.message); }

  // Final fallback: nearest known city
  const nearest = getNearestCity(lat, lng);
  const fallback = { area: 'Near ' + nearest.city, city: nearest.city, state: '', formatted: 'Near ' + nearest.city };
  geocodeCache[cacheKey] = fallback;
  displayLocation(fallback, lat, lng, data);
}

// ── OpenCage Geocoding ───────────────────────────────────────
async function geocodeOpenCage(lat, lng) {
  const url = `https://api.opencagedata.com/geocode/v1/json?q=${lat}+${lng}&key=${OPENCAGE_KEY}&language=en&pretty=1&limit=1`;
  const res  = await fetch(url);
  const json = await res.json();
  console.log('[OpenCage Raw]', json);

  if (!json.results || json.results.length === 0) return null;

  const r    = json.results[0];
  const comp = r.components;

  const area  = comp.suburb || comp.neighbourhood || comp.village ||
                comp.town   || comp.county || comp.road || '';
  const city  = comp.city   || comp.town || comp.state_district || comp.county || '';
  const state = comp.state  || '';
  const formatted = r.formatted || '';

  return { area, city, state, formatted };
}

// ── Nominatim Geocoding (OpenStreetMap) ─────────────────────
async function geocodeNominatim(lat, lng) {
  const url = `https://nominatim.openstreetmap.org/reverse?lat=${lat}&lon=${lng}&format=json&addressdetails=1`;
  const res  = await fetch(url, { headers: { 'Accept-Language': 'en' } });
  const json = await res.json();
  console.log('[Nominatim Raw]', json);

  if (!json.address) return null;

  const addr  = json.address;
  const area  = addr.suburb || addr.neighbourhood || addr.village ||
                addr.hamlet || addr.road || addr.county || '';
  const city  = addr.city   || addr.town || addr.state_district || addr.county || '';
  const state = addr.state  || '';
  const formatted = json.display_name || '';

  return { area, city, state, formatted };
}

// ── Display Location ─────────────────────────────────────────
function displayLocation(loc, lat, lng, data) {
  const area  = loc.area  || '';
  const city  = loc.city  || '';
  const state = loc.state || '';

  // Build display string
  let displayParts = [];
  if (area)  displayParts.push(area);
  if (city && city !== area) displayParts.push(city);
  if (state) displayParts.push(state);

  const locationStr = displayParts.length > 0
    ? displayParts.join(', ')
    : loc.formatted || 'En Route';

  // Banner
  document.getElementById('bannerLocation').innerHTML =
    `<i class="fa-solid fa-location-dot"></i> Bus is currently at <strong>${locationStr}</strong>`;

  // Location card
  document.getElementById('locMain').innerHTML =
    `<i class="fa-solid fa-location-dot"></i> ${area || city || 'En Route'}`;
  document.getElementById('locSub').textContent =
    [city, state].filter(Boolean).join(', ');
  document.getElementById('locCoords').textContent =
    `${lat.toFixed(5)}°N, ${lng.toFixed(5)}°E`;

  // Map popup
  if (busMarker) {
    busMarker.setPopupContent(
      `<b>🚌 ${data.busName || currentBusData?.busName || 'Bus'}</b><br>
       📍 ${locationStr}<br>
       🚀 ${data.speedKmh || 0} km/h<br>
       ⏱ ETA: ${data.estimatedArrival || '—'}`
    );
  }
}

function setLocationLoading() {
  document.getElementById('bannerLocation').innerHTML =
    `<i class="fa-solid fa-spinner fa-spin"></i> Fetching location...`;
  document.getElementById('locMain').innerHTML =
    `<i class="fa-solid fa-spinner fa-spin"></i> Fetching location...`;
}

// ── TIMELINE ─────────────────────────────────────────────────
function buildTimeline(from, to) {
  const key   = `${from}-${to}`;
  const stops = ROUTE_WAYPOINTS[key] || [from, to];
  const list  = document.getElementById('stopsList');

  list.innerHTML = stops.map((stop, i) => `
    <div class="stop-item" id="stop-${i}">
      <div class="stop-dot" id="stop-dot-${i}"></div>
      <div class="stop-info">
        <div class="stop-name">${stop}</div>
        <div class="stop-status" id="stop-status-${i}">
          ${i === 0 ? 'Departed' : i === stops.length-1 ? 'Destination' : 'Upcoming'}
        </div>
      </div>
      ${i < stops.length-1 ? `<div class="stop-line" id="stop-line-${i}"></div>` : ''}
    </div>`).join('');
}

function updateTimeline(pct) {
  const items = document.querySelectorAll('.stop-item');
  const total = items.length;
  const passed = Math.floor((pct/100) * total);

  items.forEach((_, i) => {
    const dot    = document.getElementById(`stop-dot-${i}`);
    const line   = document.getElementById(`stop-line-${i}`);
    const status = document.getElementById(`stop-status-${i}`);
    if (!dot) return;

    if (i < passed) {
      dot.className = 'stop-dot passed';
      if (line) line.className = 'stop-line passed';
      if (status) status.textContent = '✓ Passed';
    } else if (i === passed) {
      dot.className = 'stop-dot current';
      if (status) status.innerHTML = '<span class="current-label">🚌 Bus is here</span>';
    }
  });
}

// ── LANDMARKS ────────────────────────────────────────────────
function buildLandmarks(from, to) {
  const landmarks = [
    ...(CITY_LANDMARKS[from] || []),
    ...(CITY_LANDMARKS[to]   || [])
  ].slice(0, 6);

  const list = document.getElementById('landmarksList');
  if (landmarks.length === 0) {
    list.innerHTML = '<p class="no-landmarks">No landmarks data available</p>';
    return;
  }
  list.innerHTML = landmarks.map(l =>
    `<div class="landmark-item"><i class="fa-solid fa-map-pin"></i> ${l}</div>`
  ).join('');
}

// ── WEBSOCKET ────────────────────────────────────────────────
function connectWebSocket(busId) {
  try {
    const socket = new SockJS('http://localhost:8080/ws-tracking');
    stompClient  = Stomp.over(socket);
    stompClient.debug = null; // suppress logs

    stompClient.connect({}, () => {
      stompClient.subscribe(`/topic/bus/${busId}`, (msg) => {
        if (isPaused) return;
        const loc = JSON.parse(msg.body);
        updateTrackingUI(loc.latitude, loc.longitude, loc);
      });
    }, () => {
      console.log('[WebSocket] Disconnected — using polling fallback');
    });
  } catch(e) {
    console.log('[WebSocket] Not available — using polling');
  }
}

// ── HELPERS ──────────────────────────────────────────────────
function getInitialProgress() {
  const h = new Date().getHours() + new Date().getMinutes()/60;
  return Math.min(0.7, Math.max(0.05, (h % 12)/12 * 0.8));
}

function getNearestCity(lat, lng) {
  let nearest = { city:'En Route', dist:Infinity };
  for (const [city, coords] of Object.entries(CITY_COORDS)) {
    const d = Math.sqrt(Math.pow(lat-coords[0],2) + Math.pow(lng-coords[1],2));
    if (d < nearest.dist) nearest = { city, dist:d };
  }
  return nearest;
}

function formatStatus(s) {
  const map = { ON_ROUTE:'🟢 On Route', ARRIVED:'🏁 Arrived', DEPARTING:'🚌 Departing', AT_STOP:'🛑 At Stop' };
  return map[s] || s;
}
