/**
 * api.js — Centralised API helper for ReadyToRide frontend
 * All fetch calls go through here so the base URL is one place.
 */

const API_BASE = 'http://localhost:8080/api';

const Api = {
    async request(method, path, body = null, params = {}) {
        const url = new URL(API_BASE + path);
        Object.entries(params).forEach(([k, v]) => url.searchParams.append(k, v));

        const opts = {
            method,
            headers: { 'Content-Type': 'application/json' },
        };
        if (body) opts.body = JSON.stringify(body);

        const res = await fetch(url.toString(), opts);
        const data = await res.json();
        if (!res.ok) throw new Error(data.message || 'Request failed');
        return data;
    },

    get:    (path, params)       => Api.request('GET',    path, null, params),
    post:   (path, body, params) => Api.request('POST',   path, body, params),
    put:    (path, body, params) => Api.request('PUT',    path, body, params),
    delete: (path, params)       => Api.request('DELETE', path, null, params),

    // Auth
    userLogin:   (dto)   => Api.post('/auth/user/login',  dto),
    userLogout:  (token) => Api.post('/auth/user/logout', null, { token }),
    adminLogin:  (dto)   => Api.post('/auth/admin/login', dto),
    adminLogout: (token) => Api.post('/auth/admin/logout', null, { token }),

    // Users
    register:    (user)  => Api.post('/users/register', user),

    // Buses
    searchBuses:   (from, to, token) => Api.get('/buses/search', { from, to, token }),
    getAllBuses:   (token)            => Api.get('/buses', { token }),
    getBusStatus:  (busId, token)    => Api.get(`/buses/${busId}/status`, { token }),

    // Reservations
    bookTicket:   (busId, body, token) => Api.post(`/reservations/book/${busId}`, body, { token }),
    cancelTicket: (id, token)          => Api.put(`/reservations/cancel/${id}`, null, { token }),
    getReservation: (id, token)        => Api.get(`/reservations/${id}`, { token }),

    // Payment
    processPayment: (body, token)      => Api.post('/payment/process', body, { token }),
    getBooking:     (bookingId, token) => Api.get(`/payment/booking/${bookingId}`, { token }),

    // Seats
    getSeatLayout: (busId, token)      => Api.get(`/seats/${busId}`, { token }),
    bookSeats:     (body)              => Api.post('/seats/book', body),

    // Tracking
    getBusLocation:    (busId, token) => Api.get(`/tracking/${busId}`, { token }),

    // Schedule & timing
    getScheduleStatus: (busId, token) => Api.get(`/schedule/${busId}/status`, { token }),
    getStops:          (busId, token) => Api.get(`/schedule/${busId}/stops`,  { token }),
};

// Session helpers
const Session = {
    save(data) {
        localStorage.setItem('rtr_token',    data.uuid);
        localStorage.setItem('rtr_role',     data.role);
        localStorage.setItem('rtr_name',     data.name);
        localStorage.setItem('rtr_userId',   data.userId);
    },
    clear() {
        ['rtr_token','rtr_role','rtr_name','rtr_userId'].forEach(k => localStorage.removeItem(k));
    },
    token()  { return localStorage.getItem('rtr_token'); },
    role()   { return localStorage.getItem('rtr_role'); },
    name()   { return localStorage.getItem('rtr_name'); },
    userId() { return localStorage.getItem('rtr_userId'); },
    isLoggedIn() { return !!this.token(); },
    isAdmin()    { return this.role() === 'admin'; },
};

// Toast helper
function showToast(message, type = 'info') {
    let container = document.getElementById('toast-container');
    if (!container) {
        container = document.createElement('div');
        container.id = 'toast-container';
        document.body.appendChild(container);
    }
    const toast = document.createElement('div');
    toast.className = `toast ${type}`;
    toast.textContent = message;
    container.appendChild(toast);
    setTimeout(() => toast.remove(), 3000);
}

// Loader helper
function showLoader() {
    let el = document.getElementById('loader');
    if (!el) {
        el = document.createElement('div');
        el.id = 'loader';
        el.className = 'loader-overlay';
        el.innerHTML = '<div class="spinner"></div>';
        document.body.appendChild(el);
    }
    el.style.display = 'flex';
}
function hideLoader() {
    const el = document.getElementById('loader');
    if (el) el.style.display = 'none';
}
