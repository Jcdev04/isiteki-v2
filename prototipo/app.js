/* Isiteki v2 · prototipo de diseño.
   Sin servidor: los datos son de ejemplo y viven en la memoria del navegador.
   Es una referencia visual desechable, no el inicio de la app. */
'use strict';

/* ---------- Fecha fija del ejemplo ---------- */

const TODAY = '2026-12-23'; // miércoles, igual que los dibujos de la guía
const WD = ['Dom', 'Lun', 'Mar', 'Mié', 'Jue', 'Vie', 'Sáb'];
const WDL = ['domingo', 'lunes', 'martes', 'miércoles', 'jueves', 'viernes', 'sábado'];
const MON = ['ene', 'feb', 'mar', 'abr', 'may', 'jun', 'jul', 'ago', 'sep', 'oct', 'nov', 'dic'];

const toDate = (s) => { const [y, m, d] = s.split('-').map(Number); return new Date(y, m - 1, d); };
const iso = (dt) => `${dt.getFullYear()}-${String(dt.getMonth() + 1).padStart(2, '0')}-${String(dt.getDate()).padStart(2, '0')}`;
const addDays = (s, n) => { const dt = toDate(s); dt.setDate(dt.getDate() + n); return iso(dt); };
const diffDays = (a, b) => Math.round((toDate(a) - toDate(b)) / 864e5);
const monday = (s) => addDays(s, -((toDate(s).getDay() + 6) % 7));
const cap = (s) => s.charAt(0).toUpperCase() + s.slice(1);
const TOM = addDays(TODAY, 1);

const wd = (s) => WD[toDate(s).getDay()];
const wdl = (s) => WDL[toDate(s).getDay()];
const dnum = (s) => toDate(s).getDate();
const dayShort = (s) => `${wd(s)} ${dnum(s)}`;
const dayWord = (s) => `${wdl(s)} ${dnum(s)}`;
const inDays = (s) => {
  const n = diffDays(s, TODAY);
  if (n === 0) return 'hoy';
  if (n === 1) return 'mañana';
  if (n === -1) return 'ayer';
  return n > 1 ? `en ${n} días` : `hace ${-n} días`;
};
const weekLabel = (start) => {
  const end = addDays(start, 6);
  const a = toDate(start), b = toDate(end);
  return a.getMonth() === b.getMonth()
    ? `${a.getDate()} – ${b.getDate()} ${MON[b.getMonth()]}`
    : `${a.getDate()} ${MON[a.getMonth()]} – ${b.getDate()} ${MON[b.getMonth()]}`;
};
const fmtClock = (h, m) => `${h % 12 || 12}:${String(m).padStart(2, '0')} ${h < 12 ? 'am' : 'pm'}`;
const nowLabel = () => { const n = new Date(); return fmtClock(n.getHours(), n.getMinutes()); };

/* ---------- Áreas ---------- */

const AREAS = {
  trabajo: { name: 'Trabajo', icon: 'briefcase' },
  tindivo: { name: 'Tindivo', icon: 'rocket' },
  finanzas: { name: 'Finanzas', icon: 'coin' },
  personal: { name: 'Personal', icon: 'user' },
  none: { name: 'Sin área', icon: null },
};
const AREA_ORDER = ['trabajo', 'tindivo', 'personal', 'finanzas', 'none'];

/* ---------- Íconos Tabler (trazos copiados de tabler.io/icons, licencia MIT) ---------- */

const ICONS = {
  sun: ['M8 12a4 4 0 1 0 8 0a4 4 0 1 0 -8 0', 'M3 12h1m8 -9v1m8 8h1m-9 8v1m-6.4 -15.4l.7 .7m12.1 -.7l-.7 .7m0 11.4l.7 .7m-12.1 -.7l-.7 .7'],
  inbox: ['M4 6a2 2 0 0 1 2 -2h12a2 2 0 0 1 2 2v12a2 2 0 0 1 -2 2h-12a2 2 0 0 1 -2 -2l0 -12', 'M4 13h3l3 3h4l3 -3h3'],
  calendar: ['M4 7a2 2 0 0 1 2 -2h12a2 2 0 0 1 2 2v12a2 2 0 0 1 -2 2h-12a2 2 0 0 1 -2 -2v-12', 'M16 3v4', 'M8 3v4', 'M4 11h16'],
  flame: ['M12 10.941c2.333 -3.308 .167 -7.823 -1 -8.941c0 3.395 -2.235 5.299 -3.667 6.706c-1.43 1.408 -2.333 3.294 -2.333 5.588c0 3.704 3.134 6.706 7 6.706c3.866 0 7 -3.002 7 -6.706c0 -1.712 -1.232 -4.403 -2.333 -5.588c-2.084 3.353 -3.257 3.353 -4.667 2.235'],
  star: ['M12 17.75l-6.172 3.245l1.179 -6.873l-5 -4.867l6.9 -1l3.086 -6.253l3.086 6.253l6.9 1l-5 4.867l1.179 6.873l-6.158 -3.245'],
  plus: ['M12 5l0 14', 'M5 12l14 0'],
  'circle-check': ['M3 12a9 9 0 1 0 18 0a9 9 0 1 0 -18 0', 'M9 12l2 2l4 -4'],
  circle: ['M3 12a9 9 0 1 0 18 0a9 9 0 1 0 -18 0'],
  'calendar-plus': ['M12.5 21h-6.5a2 2 0 0 1 -2 -2v-12a2 2 0 0 1 2 -2h12a2 2 0 0 1 2 2v5', 'M16 3v4', 'M8 3v4', 'M4 11h16', 'M16 19h6', 'M19 16v6'],
  trash: ['M4 7l16 0', 'M10 11l0 6', 'M14 11l0 6', 'M5 7l1 12a2 2 0 0 0 2 2h8a2 2 0 0 0 2 -2l1 -12', 'M9 7v-3a1 1 0 0 1 1 -1h4a1 1 0 0 1 1 1v3'],
  alarm: ['M5 13a7 7 0 1 0 14 0a7 7 0 1 0 -14 0', 'M12 10l0 3l2 0', 'M7 4l-2.75 2', 'M17 4l2.75 2'],
  briefcase: ['M3 9a2 2 0 0 1 2 -2h14a2 2 0 0 1 2 2v9a2 2 0 0 1 -2 2h-14a2 2 0 0 1 -2 -2l0 -9', 'M8 7v-2a2 2 0 0 1 2 -2h4a2 2 0 0 1 2 2v2', 'M12 12l0 .01', 'M3 13a20 20 0 0 0 18 0'],
  rocket: ['M4 13a8 8 0 0 1 7 7a6 6 0 0 0 3 -5a9 9 0 0 0 6 -8a3 3 0 0 0 -3 -3a9 9 0 0 0 -8 6a6 6 0 0 0 -5 3', 'M7 14a6 6 0 0 0 -3 6a6 6 0 0 0 6 -3', 'M14 9a1 1 0 1 0 2 0a1 1 0 1 0 -2 0'],
  coin: ['M3 12a9 9 0 1 0 18 0a9 9 0 1 0 -18 0', 'M14.8 9a2 2 0 0 0 -1.8 -1h-2a2 2 0 1 0 0 4h2a2 2 0 1 1 0 4h-2a2 2 0 0 1 -1.8 -1', 'M12 7v10'],
  user: ['M8 7a4 4 0 1 0 8 0a4 4 0 0 0 -8 0', 'M6 21v-2a4 4 0 0 1 4 -4h4a4 4 0 0 1 4 4v2'],
  'chevron-left': ['M15 6l-6 6l6 6'],
  'chevron-right': ['M9 6l6 6l-6 6'],
  check: ['M5 12l5 5l10 -10'],
  moon: ['M12 3c.132 0 .263 0 .393 0a7.5 7.5 0 0 0 7.92 12.446a9 9 0 1 1 -8.313 -12.454l0 .008'],
  settings: ['M10.325 4.317c.426 -1.756 2.924 -1.756 3.35 0a1.724 1.724 0 0 0 2.573 1.066c1.543 -.94 3.31 .826 2.37 2.37a1.724 1.724 0 0 0 1.065 2.572c1.756 .426 1.756 2.924 0 3.35a1.724 1.724 0 0 0 -1.066 2.573c.94 1.543 -.826 3.31 -2.37 2.37a1.724 1.724 0 0 0 -2.572 1.065c-.426 1.756 -2.924 1.756 -3.35 0a1.724 1.724 0 0 0 -2.573 -1.066c-1.543 .94 -3.31 -.826 -2.37 -2.37a1.724 1.724 0 0 0 -1.065 -2.572c-1.756 -.426 -1.756 -2.924 0 -3.35a1.724 1.724 0 0 0 1.066 -2.573c-.94 -1.543 .826 -3.31 2.37 -2.37c1 .608 2.296 .07 2.572 -1.065', 'M9 12a3 3 0 1 0 6 0a3 3 0 0 0 -6 0'],
  x: ['M18 6l-12 12', 'M6 6l12 12'],
  'wifi-off': ['M12 18l.01 0', 'M9.172 15.172a4 4 0 0 1 5.656 0', 'M6.343 12.343a7.963 7.963 0 0 1 3.864 -2.14m4.163 .155a7.965 7.965 0 0 1 3.287 2', 'M3.515 9.515a12 12 0 0 1 3.544 -2.455m3.101 -.92a12 12 0 0 1 10.325 3.374', 'M3 3l18 18'],
  adjustments: ['M12 6a2 2 0 1 0 4 0a2 2 0 1 0 -4 0', 'M4 6l8 0', 'M16 6l4 0', 'M6 12a2 2 0 1 0 4 0a2 2 0 1 0 -4 0', 'M4 12l2 0', 'M10 12l10 0', 'M15 18a2 2 0 1 0 4 0a2 2 0 1 0 -4 0', 'M4 18l11 0', 'M19 18l1 0'],
  logout: ['M14 8v-2a2 2 0 0 0 -2 -2h-7a2 2 0 0 0 -2 2v12a2 2 0 0 0 2 2h7a2 2 0 0 0 2 -2v-2', 'M9 12h12l-3 -3', 'M18 15l3 -3'],
  mail: ['M3 7a2 2 0 0 1 2 -2h14a2 2 0 0 1 2 2v10a2 2 0 0 1 -2 2h-14a2 2 0 0 1 -2 -2v-10', 'M3 7l9 6l9 -6'],
  sunrise: ['M3 17h1m16 0h1m-15.4 -6.4l.7 .7m12.1 -.7l-.7 .7m-9.7 5.7a4 4 0 0 1 8 0', 'M3 21l18 0', 'M12 9v-6l3 3m-6 0l3 -3'],
};
const FILLED = {
  'star-filled': 'M8.243 7.34l-6.38 .925l-.113 .023a1 1 0 0 0 -.44 1.684l4.622 4.499l-1.09 6.355l-.013 .11a1 1 0 0 0 1.464 .944l5.706 -3l5.693 3l.1 .046a1 1 0 0 0 1.352 -1.1l-1.091 -6.355l4.624 -4.5l.078 -.085a1 1 0 0 0 -.633 -1.62l-6.38 -.926l-2.852 -5.78a1 1 0 0 0 -1.794 0l-2.853 5.78z',
  'circle-check-filled': 'M17 3.34a10 10 0 1 1 -14.995 8.984l-.005 -.324l.005 -.324a10 10 0 0 1 14.995 -8.336zm-1.293 5.953a1 1 0 0 0 -1.32 -.083l-.094 .083l-3.293 3.292l-1.293 -1.292l-.094 -.083a1 1 0 0 0 -1.403 1.403l.083 .094l2 2l.094 .083a1 1 0 0 0 1.226 0l.094 -.083l4 -4l.083 -.094a1 1 0 0 0 -.083 -1.32z',
};

function icon(name, size = 24, cls = '') {
  const attrs = `class="ic ${cls}" width="${size}" height="${size}" viewBox="0 0 24 24" aria-hidden="true"`;
  if (FILLED[name]) return `<svg ${attrs} fill="currentColor"><path d="${FILLED[name]}"/></svg>`;
  return `<svg ${attrs} fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">${ICONS[name].map((d) => `<path d="${d}"/>`).join('')}</svg>`;
}

const esc = (s) => String(s).replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));

/* ---------- Datos de ejemplo ---------- */

function seed() {
  const s = { seq: 1, tasks: [], missions: [], plans: {}, streak: null };
  const T = (title, area, day, o = {}) => {
    const t = { id: s.seq++, title, area, day: day || null, chosen: false, pos: 0, done: false, mission: null, later: false, queued: false, ...o };
    s.tasks.push(t);
    return t;
  };
  const done = { done: true, doneChosen: true };
  const d = (n) => `2026-12-${n}`;

  s.missions.push(
    { id: 'm1', title: 'Entregar el bot', date: d(25), area: 'trabajo', done: false },
    { id: 'm2', title: 'Cumpleaños de Juan', date: d(26), area: 'personal', done: false },
    { id: 'm3', title: 'Cena de Año Nuevo', date: d(31), area: 'personal', done: false },
  );

  // Semana pasada
  T('Preparar la demo interna', 'trabajo', d(14), done);
  T('Pagar el internet', 'finanzas', d(14), done);
  T('Corregir el cálculo de envío', 'tindivo', d(15), done);
  T('Revisar tickets de soporte', 'trabajo', d(15), done);
  T('Llamar al contador', 'finanzas', d(16), done);
  T('Pantalla de registro', 'tindivo', d(16), done);
  T('Desplegar el hotfix', 'trabajo', d(17), done);
  T('Publicar la versión 1.4', 'tindivo', d(18), done);
  T('Ordenar documentos', 'personal', d(18), done);
  T('Cerrar el sprint', 'trabajo', d(18), done);

  // Lunes 21 y martes 22
  T('Revisar PR de Víctor', 'trabajo', d(21), done);
  T('Pagar recibo de luz', 'finanzas', d(21), done);
  T('Responder correos de soporte', 'trabajo', d(21), done);
  T('Diseñar pantalla de pedidos', 'tindivo', d(21), done);
  T('Documentar el endpoint de pagos', 'trabajo', d(21), done);
  T('Ir al gimnasio', 'personal', d(21), done);
  T('Terminar el flujo de pagos', 'trabajo', d(22), { ...done, mission: 'm1' });
  T('Corregir bug de notificaciones', 'trabajo', d(22), done);
  T('Pasar notas de la reunión con Víctor', 'trabajo', d(22), done);
  T('Subir build a TestFlight', 'tindivo', d(22), done);
  T('Responder reseñas de la tienda', 'tindivo', d(22), done);
  T('Llamar a mamá', 'personal', d(22), done);
  T('Renovar el dominio de Tindivo', 'tindivo', d(22));

  // Hoy, miércoles 23
  T('Actualizar dependencias del bot', 'trabajo', TODAY, done);
  T('Publicar fix del mapa', 'tindivo', TODAY, done);
  T('Probar el bot con datos reales', 'trabajo', TODAY, { chosen: true, pos: 1, mission: 'm1' });
  T('Avanzar login de Tindivo', 'tindivo', TODAY, { chosen: true, pos: 2 });
  T('Llamar al banco', 'finanzas', TODAY, { chosen: true, pos: 3 });
  T('Ordenar el escritorio', 'personal', TODAY);
  T('Revisar métricas de la semana', 'trabajo', TODAY);

  // Mañana y después
  T('Preparar la demo', 'trabajo', TOM, { chosen: true, pos: 1, mission: 'm1' });
  T('Comprar regalo de Juan', 'personal', TOM, { chosen: true, pos: 2, mission: 'm2' });
  T('Confirmar que voy al cumpleaños', 'personal', d(25), { mission: 'm2' });
  T('Planificar el sprint con Víctor', 'trabajo', d(28));
  T('Pagar la tarjeta', 'finanzas', d(30));

  // Inbox (lo más nuevo al final de esta lista: sale arriba)
  T('Comprar foco para el baño', 'none');
  T('Responder a Víctor sobre vacaciones', 'trabajo');
  T('Revisar contrato de alquiler', 'personal');
  T('Idea: cupones para negocios nuevos', 'tindivo');
  T('Pedir factura del hosting', 'finanzas');
  T('Cotizar pasajes para enero', 'none');

  s.plans[TODAY] = { at: '9:42 pm' }; // Jesús confirmó hoy anoche
  s.streak = {
    base: 6,
    julio: '8:55 pm', // hora en que Julio confirmó su mañana; null si está pendiente
    history: [
      { d: d(23), j: '9:42 pm', k: '10:15 pm' },
      { d: d(22), j: '8:10 pm', k: '11:50 pm' },
      { d: d(21), j: '9:05 pm', k: '9:30 pm' },
      { d: d(20), j: '7:48 pm', k: '10:02 pm' },
      { d: d(19), j: '10:20 pm', k: '11:10 pm' },
      { d: d(18), j: '9:15 pm', k: '8:40 pm' },
      { d: d(17), reset: true },
    ],
  };
  return s;
}

/* ---------- Estado ---------- */

const DATA_KEY = 'isiteki-proto-data-v1';
const PREFS_KEY = 'isiteki-proto-prefs';
const load = (k) => { try { return JSON.parse(localStorage.getItem(k)); } catch (e) { return null; } };
const store = (k, v) => { try { localStorage.setItem(k, JSON.stringify(v)); } catch (e) { /* sin almacenamiento: sigue en memoria */ } };

let S = load(DATA_KEY) || seed();
const P = Object.assign({ theme: document.documentElement.dataset.theme, online: true, alarm: '21:30', signedIn: true }, load(PREFS_KEY) || {});
const nav = { tab: 'hoy', stack: [], week: monday(TODAY) };
const ui = { sheet: null, shownStreak: null, editing: null, toastTimer: null, undo: null, suppressClick: false };

const save = () => { store(DATA_KEY, S); store(PREFS_KEY, P); };

/* ---------- Consultas ---------- */

const task = (id) => S.tasks.find((t) => t.id === Number(id));
const mission = (id) => S.missions.find((m) => m.id === id);
const dayTasks = (d) => S.tasks.filter((t) => t.day === d);
const chosenOf = (d) => dayTasks(d).filter((t) => t.chosen && !t.done).sort((a, b) => a.pos - b.pos);
const notedOf = (d) => dayTasks(d).filter((t) => !t.chosen && !t.done);
const doneOf = (d) => dayTasks(d).filter((t) => t.done);
const inboxTasks = () => S.tasks.filter((t) => !t.day && !t.later).sort((a, b) => b.id - a.id);
const plannable = (d) => d === TODAY || d === TOM;
const confirmed = (d) => !!S.plans[d];
const missionSteps = (id) => S.tasks.filter((t) => t.mission === id);
const areaCls = (a) => `a-${a || 'none'}`;

const bothTomorrow = () => !!(S.plans[TOM] && S.streak.julio);
const streakCount = () => S.streak.base + (bothTomorrow() ? 1 : 0);
const streakWords = (n) => (n === 1 ? 'día juntos' : 'días juntos');

function nextMission() {
  return S.missions
    .filter((m) => !m.done && m.date > TODAY && diffDays(m.date, TODAY) <= 7)
    .sort((a, b) => a.date.localeCompare(b.date))[0];
}

function weekStats(start) {
  const end = addDays(start, 6);
  const counts = {};
  S.tasks.forEach((t) => {
    if (t.done && t.day >= start && t.day <= end) counts[t.area || 'none'] = (counts[t.area || 'none'] || 0) + 1;
  });
  const rows = AREA_ORDER.filter((a) => counts[a]).map((a) => ({ area: a, n: counts[a] })).sort((a, b) => b.n - a.n);
  return { rows, total: rows.reduce((n, r) => n + r.n, 0) };
}

/* ---------- Piezas ---------- */

function missionSub(t) {
  const m = t.mission && mission(t.mission);
  return m ? `<div class="task-sub">${icon(m.done ? 'star-filled' : 'star', 16)}<span>${esc(m.title)}</span></div>` : '';
}

function taskRow(t) {
  return `<div class="task ${areaCls(t.area)}" data-hold="${t.id}">
    <button class="check" data-act="complete" data-id="${t.id}" aria-label="Marcar hecha: ${esc(t.title)}"><span class="circle">${icon('check', 16)}</span></button>
    <span class="bar"></span>
    <div class="task-main"><div class="task-text">${esc(t.title)}</div>${missionSub(t)}</div>
  </div>`;
}

/* ---------- Pantalla: Hoy ---------- */

function screenHoy() {
  const chosen = chosenOf(TODAY);
  const noted = notedOf(TODAY);
  const n = streakCount();
  const meOk = confirmed(TOM);
  const julioOk = !!S.streak.julio;
  const mark = (ok) => icon(ok ? 'check' : 'circle', 16);

  let h = `<div class="streak-line">
    <button class="streak-open" data-act="tab" data-tab="racha" aria-label="Abrir Racha">
      ${icon('flame', 22)}<span class="t-strong">${n} ${streakWords(n)}</span>
      <span class="dot">·</span><span class="who">Tú ${mark(meOk)}</span>
      <span class="dot">·</span><span class="who">Julio ${mark(julioOk)}</span>
    </button>
    <button class="icon-btn" data-act="open-settings" aria-label="Ajustes">${icon('settings', 22)}</button>
  </div>`;

  h += missionsTop();

  if (chosen.length) {
    const first = chosen[0];
    h += `<section class="card">
      <div class="t-sec">Lo primero</div>
      <div class="first ${areaCls(first.area)}" data-hold="${first.id}">
        <span class="bar"></span>
        <div class="task-main" style="padding:0"><div class="t-first">${esc(first.title)}</div>${missionSub(first)}</div>
      </div>
      <button class="btn" data-act="complete-first" data-id="${first.id}">${icon('circle-check', 22)}Hecha</button>
    </section>`;
    h += `<div class="hoy-rows">${chosen.slice(1).map(taskRow).join('')}</div>`;
  } else if (confirmed(TODAY) && doneOf(TODAY).some((t) => t.doneChosen)) {
    h += `<section class="card done-block">
      ${icon('circle-check', 40)}
      <div class="t-first">Listo por hoy</div>
      <div class="t-sec">Terminaste todo lo que elegiste. Lo demás puede esperar.</div>
    </section>`;
  } else {
    h += `<section class="card">
      <div class="t-sec">${confirmed(TODAY) ? 'No hay nada elegido' : 'Hoy sin planificar'}</div>
      <div class="t-first" style="margin-top:8px">Elige qué va primero</div>
      <button class="btn" data-act="open-day" data-day="${TODAY}">${icon('sun', 22)}Planificar hoy</button>
    </section>`;
  }

  if (noted.length) {
    h += `<button class="row-link more-link" data-act="open-day" data-day="${TODAY}">
      <span class="grow">${noted.length} más ${noted.length === 1 ? 'anotada' : 'anotadas'} para hoy</span>${icon('chevron-right', 20, 'chev')}
    </button>`;
  }

  h += '<div class="divider"></div>';

  const m = nextMission();
  if (m) {
    const steps = missionSteps(m.id);
    const stepsTxt = steps.length ? ` · ${steps.filter((t) => t.done).length} de ${steps.length} pasos` : '';
    h += `<button class="row-link ${areaCls(m.area)}" data-act="open-mission" data-id="${m.id}">
      ${icon('star', 24, 'star')}
      <span class="grow"><span class="t-strong">${esc(m.title)}</span><br><span class="t-sec">${cap(wdl(m.date))} · ${inDays(m.date)}${stepsTxt}</span></span>
      ${icon('chevron-right', 20, 'chev')}
    </button>`;
  }

  h += `<button class="row-link" data-act="open-day" data-day="${TOM}">
    ${icon(meOk ? 'circle-check' : 'sunrise', 24)}
    <span class="grow">${meOk ? 'Mañana listo' : 'Mañana sin planificar'}</span>${icon('chevron-right', 20, 'chev')}
  </button>`;
  return h;
}

// Misiones que van arriba de la tarjeta: la de hoy y las vencidas sin marcar.
function missionsTop() {
  return S.missions.filter((m) => !m.done && m.date <= TODAY).map((m) => {
    const late = m.date < TODAY;
    return `<div class="mission-top ${areaCls(m.area)}">
      <button class="head" data-act="open-mission" data-id="${m.id}">
        ${icon('star', 24, 'star')}
        <span><span class="t-strong">${esc(m.title)}</span><br><span class="t-sec">${late ? `Era el ${dayWord(m.date)} · ¿cumplida?` : 'Es hoy'}</span></span>
      </button>
      <div class="actions">
        ${late
          ? `<button class="btn" data-act="mission-done" data-id="${m.id}">Sí</button><button class="btn secondary" data-act="mission-date" data-id="${m.id}">Cambiar fecha</button>`
          : `<button class="btn secondary" data-act="mission-done" data-id="${m.id}">${icon('star', 20)}Cumplida</button>`}
      </div>
    </div>`;
  }).join('');
}

/* ---------- Pantalla: Semana ---------- */

function screenSemana() {
  const start = nav.week;
  const offset = diffDays(start, monday(TODAY)) / 7;
  const name = offset === 0 ? 'Esta semana' : offset === -1 ? 'Semana pasada' : offset === 1 ? 'Próxima semana' : `Semana del ${dnum(start)} ${MON[toDate(start).getMonth()]}`;
  const st = weekStats(start);

  let h = `<div class="week-nav">
    <button class="icon-btn" data-act="week" data-step="-1" aria-label="Semana anterior">${icon('chevron-left')}</button>
    <h1 class="t-title">${weekLabel(start)}</h1>
    <button class="icon-btn" data-act="week" data-step="1" aria-label="Semana siguiente">${icon('chevron-right')}</button>
  </div>`;

  h += `<div class="week-sum">
    <div><span class="t-strong">${name}</span> · ${st.total} ${st.total === 1 ? 'hecha' : 'hechas'}</div>
    <div class="week-bar ${st.total ? '' : 'empty'}">${st.rows.map((r) => `<span class="${areaCls(r.area)}" style="flex:${r.n}"></span>`).join('')}</div>
    <ul class="legend">${st.rows.map((r) => `<li class="${areaCls(r.area)}">${AREAS[r.area].icon ? icon(AREAS[r.area].icon, 18) : '<span class="sq"></span>'}<span>${AREAS[r.area].name} <b>${r.n}</b></span></li>`).join('')}</ul>
  </div>`;

  for (let i = 0; i < 7; i++) h += weekDay(addDays(start, i));
  return h;
}

function weekDay(d) {
  const isToday = d === TODAY;
  const missions = S.missions.filter((m) => m.date === d);
  const tasks = [...chosenOf(d), ...notedOf(d), ...doneOf(d)];
  const shown = tasks.slice(0, 3);
  const more = tasks.length - shown.length;

  let items = missions.map((m) => `<div class="day-item is-mission ${areaCls(m.area)}">${icon(m.done ? 'star-filled' : 'star', 20, 'star')}<span class="txt">${esc(m.title)}</span></div>`).join('');
  items += shown.map((t) => `<div class="day-item ${areaCls(t.area)} ${t.done ? 'is-done' : ''}"><span class="bar"></span><span class="txt">${esc(t.title)}</span>${t.done ? icon('check', 18) : ''}</div>`).join('');
  if (more > 0) items += `<div class="day-more">+${more}</div>`;
  if (!missions.length && !tasks.length) items = '<div class="day-none">Nada anotado</div>';

  return `<button class="day ${isToday ? 'today' : ''}" data-act="open-day" data-day="${d}" aria-label="Abrir ${dayWord(d)}">
    <div class="day-date"><div class="wd">${wd(d)}</div><div class="num">${dnum(d)}${isToday ? ' · hoy' : ''}</div></div>
    <div class="day-items">${items}</div>
  </button>`;
}

/* ---------- Pantalla: Racha ---------- */

function screenRacha() {
  const n = streakCount();
  const prev = ui.shownStreak;
  const roll = prev !== null && prev !== n;
  ui.shownStreak = n;
  const me = S.plans[TOM];
  const julio = S.streak.julio;

  let h = `<div class="streak-hero">
    ${icon('flame', 40)}
    <div class="streak-num ${roll ? 'roll' : ''}" aria-label="${n} ${streakWords(n)}">
      ${roll ? `<span class="old">${prev}</span><span class="new">${n}</span>` : `<span>${n}</span>`}
    </div>
    <div class="streak-word">${streakWords(n)}</div>
  </div>`;

  h += `<div class="section">Para mañana · ${dayWord(TOM)}</div>`;
  const whoRow = (name, at) => (at
    ? `<div class="who-row">${icon('circle-check-filled', 24)}<span class="grow">${name} confirmó su plan <span class="nowrap">· ${at}</span></span></div>`
    : `<div class="who-row">${icon('circle', 24, 'pending')}<span class="grow">${name} pendiente <span class="nowrap">· hasta las 11:59 pm</span></span></div>`);
  h += whoRow('Jesús', me && me.at) + whoRow('Julio', julio);
  if (!me) h += `<div class="pad"><button class="btn" data-act="open-day" data-day="${TOM}">${icon('sunrise', 22)}Planificar mañana</button></div>`;

  const rows = (bothTomorrow() ? [{ d: TOM, j: me.at, k: julio }] : []).concat(S.streak.history).slice(0, 7);
  h += '<div class="section">Últimos días</div>';
  h += rows.map((r) => `<div class="hist"><span class="d">${dayShort(r.d)}</span>${r.reset ? '<span class="reset">Racha reiniciada</span>' : `<span>Jesús ${r.j} · Julio ${r.k}</span>`}</div>`).join('');
  return h;
}

/* ---------- Navegación y pintado ---------- */

const TABS = [
  { id: 'hoy', label: 'Hoy', icon: 'sun' },
  { id: 'inbox', label: 'Inbox', icon: 'inbox' },
  { id: 'semana', label: 'Semana', icon: 'calendar' },
  { id: 'racha', label: 'Racha', icon: 'flame' },
];

const screens = {
  hoy: screenHoy,
  inbox: () => '<div class="section">Inbox: en construcción</div>',
  semana: screenSemana,
  racha: screenRacha,
};

const $ = (id) => document.getElementById(id);

function current() {
  const top = nav.stack[nav.stack.length - 1];
  return top || { name: nav.tab };
}

function render() {
  const cur = current();
  const scr = $('screen');
  const changed = scr.dataset.key !== JSON.stringify(cur);
  scr.dataset.key = JSON.stringify(cur);
  scr.dataset.screen = cur.name;
  scr.innerHTML = (screens[cur.name] || (() => ''))(cur);
  if (changed) scr.scrollTop = 0;

  // Controles del prototipo
  const dark = P.theme === 'dark';
  document.documentElement.dataset.theme = P.theme;
  $('theme-btn').innerHTML = `${icon(dark ? 'sun' : 'moon', 18)}${dark ? 'Claro' : 'Oscuro'}`;
  $('sim-btn').innerHTML = `${icon('adjustments', 18)}Estados`;

  // Captura y pestañas
  const captureOn = ['hoy', 'inbox', 'semana'].includes(cur.name);
  $('capture').hidden = !captureOn;
  $('capture-icon').innerHTML = icon('plus', 22);
  $('capture-input').placeholder = '¿Qué tienes en la cabeza?';
  $('dock-extra').innerHTML = '';

  const isTab = !nav.stack.length;
  $('tabs').hidden = !isTab;
  $('tabs').innerHTML = TABS.map((t) => `<button class="tab ${nav.tab === t.id ? 'on' : ''}" data-act="tab" data-tab="${t.id}" ${nav.tab === t.id ? 'aria-current="page"' : ''}>${icon(t.icon)}<span>${t.label}</span></button>`).join('');

  save();
}

function toast(msg, undo) {
  const el = $('toast');
  clearTimeout(ui.toastTimer);
  ui.undo = undo || null;
  el.innerHTML = `<span class="msg">${esc(msg)}</span>${undo ? '<button data-act="undo">Deshacer</button>' : ''}`;
  el.hidden = false;
  ui.toastTimer = setTimeout(() => { el.hidden = true; ui.undo = null; }, 5000);
}

// Todo cambio de datos pasa por aquí: revisa la conexión y deja listo "Deshacer".
function mutate(msg, fn, opts = {}) {
  if (!P.online && !opts.offlineOk) {
    toast('Sin conexión. No se guardó el cambio.');
    return false;
  }
  const snap = JSON.stringify(S);
  fn();
  render();
  if (msg) toast(msg, opts.noUndo ? null : () => { S = JSON.parse(snap); render(); });
  return true;
}

/* ---------- Acciones ---------- */

const actions = {
  tab(d) { nav.stack = []; nav.tab = d.tab; render(); },
  'toggle-theme'() { P.theme = P.theme === 'dark' ? 'light' : 'dark'; render(); },
  week(d) { nav.week = addDays(nav.week, 7 * Number(d.step)); render(); },
  undo() { const u = ui.undo; $('toast').hidden = true; ui.undo = null; if (u) u(); },

  complete(d, el) { completeTask(d.id, el.querySelector('.circle')); },
  'complete-first'(d) { completeTask(d.id, null); },
};

function completeTask(id, circle) {
  if (!P.online) { toast('Sin conexión. No se pudo marcar como hecha.'); return; }
  if (circle) circle.classList.add('done');
  if (navigator.vibrate) navigator.vibrate(15);
  setTimeout(() => {
    mutate('Hecha', () => {
      const t = task(id);
      t.doneChosen = t.chosen;
      t.done = true;
    });
  }, circle ? 380 : 120);
}

document.addEventListener('click', (e) => {
  if (ui.suppressClick) { ui.suppressClick = false; e.preventDefault(); e.stopPropagation(); return; }
  const el = e.target.closest('[data-act]');
  if (!el || el.disabled) return;
  const fn = actions[el.dataset.act];
  if (fn) fn(el.dataset, el, e);
}, true);

render();
