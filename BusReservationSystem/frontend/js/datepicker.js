
/**
 * DatePicker — custom calendar with disabled past dates
 * Usage:
 *   const dp = new DatePicker('#myWrapper', { onChange: (dateStr) => {} });
 *   dp.getValue()  → "2024-12-25"
 *   dp.setValue("2024-12-25")
 */
class DatePicker {
  constructor(selector, options = {}) {
    this.wrapper   = document.querySelector(selector);
    this.onChange  = options.onChange  || (() => {});
    this.minDate   = options.minDate   || new Date().toISOString().split('T')[0];
    this.maxDate   = options.maxDate   || null;
    this.today     = new Date();
    this.today.setHours(0,0,0,0);

    // State
    this.selected  = null;
    this.viewYear  = this.today.getFullYear();
    this.viewMonth = this.today.getMonth();
    this.open      = false;

    this._build();
    this._bindOutsideClick();
  }

  // ── Build DOM ──────────────────────────────────────────────
  _build() {
    this.wrapper.classList.add('dp-wrapper');
    this.wrapper.innerHTML = `
      <div class="dp-input" id="dpInput">
        <i class="fa-solid fa-calendar-days"></i>
        <span class="dp-display">Select date</span>
        <i class="fa-solid fa-chevron-down dp-chevron"></i>
      </div>
      <div class="dp-calendar" id="dpCalendar" style="display:none">
        <div class="dp-header">
          <button class="dp-nav" id="dpPrev"><i class="fa-solid fa-chevron-left"></i></button>
          <span class="dp-month-year" id="dpMonthYear"></span>
          <button class="dp-nav" id="dpNext"><i class="fa-solid fa-chevron-right"></i></button>
        </div>
        <div class="dp-weekdays">
          ${['Su','Mo','Tu','We','Th','Fr','Sa'].map(d=>`<div class="dp-weekday">${d}</div>`).join('')}
        </div>
        <div class="dp-days" id="dpDays"></div>
        <div class="dp-footer" id="dpFooter"></div>
      </div>`;

    this.inputEl    = this.wrapper.querySelector('#dpInput');
    this.calendarEl = this.wrapper.querySelector('#dpCalendar');
    this.displayEl  = this.wrapper.querySelector('.dp-display');
    this.monthYearEl= this.wrapper.querySelector('#dpMonthYear');
    this.daysEl     = this.wrapper.querySelector('#dpDays');
    this.footerEl   = this.wrapper.querySelector('#dpFooter');

    this.inputEl.addEventListener('click', () => this._toggle());
    this.wrapper.querySelector('#dpPrev').addEventListener('click', () => this._prevMonth());
    this.wrapper.querySelector('#dpNext').addEventListener('click', () => this._nextMonth());

    this._buildFooter();
    this._renderCalendar();
  }

  _buildFooter() {
    const today    = new Date();
    const tomorrow = new Date(today); tomorrow.setDate(today.getDate() + 1);
    const dayAfter = new Date(today); dayAfter.setDate(today.getDate() + 2);
    const weekend  = this._nextWeekend();

    const picks = [
      { label: 'Today',     date: today },
      { label: 'Tomorrow',  date: tomorrow },
      { label: 'Day After', date: dayAfter },
      { label: 'Weekend',   date: weekend },
    ];

    this.footerEl.innerHTML = picks.map(p =>
      `<button class="dp-quick" data-date="${this._fmt(p.date)}">${p.label}</button>`
    ).join('');

    this.footerEl.querySelectorAll('.dp-quick').forEach(btn => {
      btn.addEventListener('click', () => {
        this.setValue(btn.dataset.date);
        this._close();
      });
    });
  }

  _nextWeekend() {
    const d = new Date();
    const day = d.getDay();
    const daysToSat = day === 6 ? 7 : (6 - day);
    d.setDate(d.getDate() + daysToSat);
    return d;
  }

  // ── Render calendar grid ───────────────────────────────────
  _renderCalendar() {
    const months = ['January','February','March','April','May','June',
                    'July','August','September','October','November','December'];
    this.monthYearEl.textContent = `${months[this.viewMonth]} ${this.viewYear}`;

    // Disable prev if we're at current month
    const prevBtn = this.wrapper.querySelector('#dpPrev');
    const isCurrentMonth = this.viewYear === this.today.getFullYear() &&
                           this.viewMonth === this.today.getMonth();
    prevBtn.disabled = isCurrentMonth;

    const firstDay = new Date(this.viewYear, this.viewMonth, 1).getDay();
    const daysInMonth = new Date(this.viewYear, this.viewMonth + 1, 0).getDate();

    let html = '';

    // Empty cells before first day
    for (let i = 0; i < firstDay; i++) {
      html += `<div class="dp-day empty"></div>`;
    }

    // Day cells
    for (let d = 1; d <= daysInMonth; d++) {
      const date    = new Date(this.viewYear, this.viewMonth, d);
      date.setHours(0,0,0,0);
      const dateStr = this._fmt(date);
      const isPast  = date < this.today;
      const isToday = date.getTime() === this.today.getTime();
      const isSel   = dateStr === this.selected;
      const isMax   = this.maxDate && dateStr > this.maxDate;

      let cls = 'dp-day';
      if (isPast || isMax) cls += ' past';
      if (isToday)         cls += ' today';
      if (isSel)           cls += ' selected';

      const clickable = !isPast && !isMax;
      html += `<div class="${cls}" ${clickable ? `data-date="${dateStr}"` : ''}>${d}</div>`;
    }

    this.daysEl.innerHTML = html;

    // Click handlers
    this.daysEl.querySelectorAll('.dp-day[data-date]').forEach(el => {
      el.addEventListener('click', () => {
        this.setValue(el.dataset.date);
        this._close();
      });
    });
  }

  // ── Navigation ─────────────────────────────────────────────
  _prevMonth() {
    if (this.viewMonth === 0) { this.viewMonth = 11; this.viewYear--; }
    else this.viewMonth--;
    this._renderCalendar();
  }

  _nextMonth() {
    if (this.viewMonth === 11) { this.viewMonth = 0; this.viewYear++; }
    else this.viewMonth++;
    this._renderCalendar();
  }

  // ── Open / Close ───────────────────────────────────────────
  _toggle() {
    this.open ? this._close() : this._openCal();
  }

  _openCal() {
    this.open = true;
    this.calendarEl.style.display = 'block';
    this.inputEl.classList.add('open');
  }

  _close() {
    this.open = false;
    this.calendarEl.style.display = 'none';
    this.inputEl.classList.remove('open');
  }

  _bindOutsideClick() {
    document.addEventListener('click', (e) => {
      if (this.open && !this.wrapper.contains(e.target)) this._close();
    });
  }

  // ── Public API ─────────────────────────────────────────────
  getValue() { return this.selected; }

  setValue(dateStr) {
    this.selected   = dateStr;
    const d         = new Date(dateStr + 'T00:00:00');
    this.viewYear   = d.getFullYear();
    this.viewMonth  = d.getMonth();
    this.displayEl.textContent = d.toLocaleDateString('en-US', { weekday:'short', month:'short', day:'numeric', year:'numeric' });
    this.displayEl.style.color = '#f0efff';
    this._renderCalendar();
    this.onChange(dateStr);
  }

  // ── Helper ─────────────────────────────────────────────────
  _fmt(date) {
    const y = date.getFullYear();
    const m = String(date.getMonth() + 1).padStart(2,'0');
    const d = String(date.getDate()).padStart(2,'0');
    return `${y}-${m}-${d}`;
  }
}
