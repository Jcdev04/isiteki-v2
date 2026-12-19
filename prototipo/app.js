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

  if (confirmed(TODAY) && chosen.length) {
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
  } else if (confirmed(TODAY) && !chosen.length && doneOf(TODAY).some((t) => t.doneChosen)) {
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

  if (noted.length && confirmed(TODAY)) {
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
    <div class="day-date"><div class="wd">${wd(d)}</div><div class="dnum">${dnum(d)}${isToday ? ' · hoy' : ''}</div></div>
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

/* ---------- Pantalla: Inbox ---------- */

function screenInbox() {
  const items = inboxTasks();
  let h = `<div class="screen-head"><h1 class="t-title">Inbox</h1>${items.length ? `<span class="t-sec">${items.length} por decidir</span>` : ''}</div>`;
  if (!items.length) {
    return `${h}<div class="empty">${icon('inbox', 40)}<div class="t-title">Nada pendiente de decidir</div><div class="t-sec">Lo que sueltes abajo cae aquí.</div></div>`;
  }
  h += `<ul class="inbox">${items.map(inboxItem).join('')}</ul>`;
  h += '<p class="t-hint pad">Desliza una tarea a la izquierda para eliminarla. Toca su barra de color para cambiar el área.</p>';
  return h;
}

function inboxItem(t) {
  const title = ui.editing === t.id
    ? `<input class="edit" id="edit-input" value="${esc(t.title)}" data-id="${t.id}" aria-label="Editar tarea">`
    : `<button class="inbox-title" data-act="edit" data-id="${t.id}">${esc(t.title)}</button>`;
  return `<li class="inbox-item ${areaCls(t.area)}" data-swipe="${t.id}">
    <div class="swipe-bg">${icon('trash', 22)}Eliminar</div>
    <div class="inbox-body">
      <button class="area-hit" data-act="pick-area" data-id="${t.id}" aria-label="Cambiar área. Ahora: ${AREAS[t.area].name}"><span class="bar"></span></button>
      <div class="inbox-main">
        ${title}
        ${t.queued ? `<div class="task-sub">${icon('wifi-off', 16)}<span>Se enviará cuando vuelva la conexión</span></div>` : ''}
        <div class="triple">
          <button class="chip" data-act="to-today" data-id="${t.id}">${icon('sun', 20)}Hoy</button>
          <button class="chip" data-act="to-tomorrow" data-id="${t.id}">${icon('sunrise', 20)}Mañana</button>
          <button class="chip" data-act="other-day" data-id="${t.id}">${icon('calendar-plus', 20)}Otro día</button>
        </div>
      </div>
    </div>
  </li>`;
}

/* ---------- Pantalla: un día ---------- */

const backBtn = () => `<button class="icon-btn" data-act="back" aria-label="Volver">${icon('chevron-left')}</button>`;

function screenDia({ day }) {
  const plan = plannable(day);
  const rel = day === TODAY ? 'Hoy' : day === TOM ? 'Mañana' : cap(inDays(day));
  let h = `<header class="top">${backBtn()}<div><h1 class="t-title">${cap(dayWord(day))}</h1><div class="t-sec">${rel}</div></div></header>`;

  h += S.missions.filter((m) => m.date === day).map((m) => `<button class="row-link ${areaCls(m.area)}" data-act="open-mission" data-id="${m.id}">
    ${icon(m.done ? 'star-filled' : 'star', 24, 'star')}<span class="grow"><span class="t-strong">${esc(m.title)}</span><br><span class="t-sec">Misión${m.done ? ' cumplida' : ''}</span></span>${icon('chevron-right', 20, 'chev')}
  </button>`).join('');

  const candRow = (t) => {
    const from = t.day && t.day < day ? (t.day === TODAY ? 'Quedó de hoy' : `Quedó del ${dayWord(t.day)}`) : '';
    return `<div class="task ${areaCls(t.area)}" data-hold="${t.id}">
      <span class="bar"></span>
      <div class="task-main"><div class="task-text">${esc(t.title)}</div>${from ? `<div class="task-sub"><span>${from}</span></div>` : missionSub(t)}</div>
      ${plan ? `<button class="chip sm" data-act="choose" data-id="${t.id}" data-day="${day}">Elegir</button>` : ''}
    </div>`;
  };

  if (plan) {
    const ch = chosenOf(day);
    h += `<section class="card plan">
      <div class="plan-head"><span class="t-sec">Tu plan</span><span class="t-sec">${ch.length} de 3</span></div>
      ${ch.map((t, i) => `<div class="chosen ${areaCls(t.area)} ${i === 0 ? 'is-first' : ''}" data-hold="${t.id}">
        <button class="chosen-main" data-act="make-first" data-id="${t.id}" aria-label="${i === 0 ? 'Lo primero' : 'Poner primero'}: ${esc(t.title)}">
          <span class="num">${i + 1}</span><span class="bar"></span>
          <span class="task-main"><span class="task-text">${esc(t.title)}</span>${i === 0 ? '<span class="task-sub"><span>Lo primero</span></span>' : ''}</span>
        </button>
        <button class="text-btn" data-act="unchoose" data-id="${t.id}">Quitar</button>
      </div>`).join('')}
      ${ch.length < 2 ? `<p class="t-sec plan-hint">${ch.length ? 'Elige una más de la lista de abajo.' : 'Elige 2 o 3 de la lista de abajo.'}</p>` : ''}
      ${ch.length > 1 ? '<p class="t-hint plan-hint">Toca una tarea para ponerla primero.</p>' : ''}
    </section>`;

    const noted = notedOf(day);
    if (noted.length) h += `<div class="section">Anotadas para ${day === TODAY ? 'hoy' : 'mañana'}</div>${noted.map(candRow).join('')}`;
    const pend = S.tasks.filter((t) => t.day && t.day < day && !t.done).sort((a, b) => b.day.localeCompare(a.day) || (a.pos || 9) - (b.pos || 9));
    const cands = pend.concat(inboxTasks());
    if (cands.length) h += `<div class="section">Pendientes e Inbox</div>${cands.map(candRow).join('')}`;
  } else {
    const pending = dayTasks(day).filter((t) => !t.done);
    h += '<div class="section">Anotadas</div>';
    h += pending.length ? pending.map(candRow).join('') : '<p class="pad t-sec">Nada anotado todavía.</p>';
  }

  const done = doneOf(day);
  if (done.length) {
    h += `<div class="section">Hechas</div>${done.map((t) => `<div class="task is-done ${areaCls(t.area)}">
      <button class="check" data-act="complete" data-id="${t.id}" aria-label="Deshacer hecha: ${esc(t.title)}"><span class="circle done">${icon('check', 16)}</span></button>
      <span class="bar"></span><div class="task-main"><div class="task-text">${esc(t.title)}</div></div>
    </div>`).join('')}`;
  }

  if (day >= TODAY) h += `<div class="pad" style="margin-top:16px"><button class="btn secondary" data-act="new-mission" data-day="${day}">${icon('star', 22)}Misión este día</button></div>`;
  return h;
}

function dockDia({ day }) {
  if (!plannable(day)) return '';
  if (confirmed(day)) return `<div class="confirmed-line">${icon('circle-check-filled', 22)}<span>Día confirmado · ${S.plans[day].at}</span></div>`;
  const n = chosenOf(day).length;
  return `${n < 2 ? '<div class="t-hint center">Elige al menos 2 tareas</div>' : ''}<button class="btn" data-act="confirm-day" data-day="${day}" ${n < 2 ? 'disabled' : ''}>Confirmar mi día</button>`;
}

/* ---------- Pantalla: una misión ---------- */

function screenMision({ id }) {
  const m = mission(id);
  if (!m) return `<header class="top">${backBtn()}<h1 class="t-title">Misión eliminada</h1></header>`;
  const steps = missionSteps(id).sort((a, b) => (a.day || '9').localeCompare(b.day || '9'));
  const a = AREAS[m.area || 'none'];

  let h = `<header class="top">${backBtn()}<span class="t-sec">Misión</span></header>
  <div class="mission-head ${areaCls(m.area)}">
    ${icon(m.done ? 'star-filled' : 'star', 32, 'star')}
    <h1 class="t-first">${esc(m.title)}</h1>
    <div>${cap(dayWord(m.date))} · ${m.done ? 'cumplida' : inDays(m.date)}</div>
    <div class="chips">
      <button class="chip" data-act="pick-area" data-mission="${m.id}">${a.icon ? icon(a.icon, 20, 'star') : ''}${a.name}</button>
      <button class="chip" data-act="mission-date" data-id="${m.id}">${icon('calendar-plus', 20)}Cambiar fecha</button>
    </div>
  </div>`;

  h += `<div class="section">Pasos${steps.length ? ` · ${steps.filter((t) => t.done).length} de ${steps.length}` : ''}</div>`;
  h += steps.length ? steps.map((t) => `<div class="task ${t.done ? 'is-done' : ''} ${areaCls(t.area)}" data-hold="${t.id}">
      <button class="check" data-act="complete" data-id="${t.id}" aria-label="${t.done ? 'Deshacer hecha' : 'Marcar hecha'}: ${esc(t.title)}"><span class="circle ${t.done ? 'done' : ''}">${icon('check', 16)}</span></button>
      <span class="bar"></span><div class="task-main"><div class="task-text">${esc(t.title)}</div></div>
      <button class="chip sm" data-act="other-day" data-id="${t.id}" aria-label="Cambiar día del paso">${t.day ? dayShort(t.day) : 'Sin día'}</button>
    </div>`).join('')
    : '<p class="pad t-sec">Sin pasos. Es una fecha que queda a la vista.</p>';
  return h;
}

function dockMision({ id }) {
  const m = mission(id);
  if (!m) return '';
  return m.done
    ? `<div class="confirmed-line">${icon('star-filled', 22)}<span>Misión cumplida</span></div>`
    : `<button class="btn" data-act="mission-done" data-id="${m.id}">${icon('star', 22)}Marcar cumplida</button>`;
}

/* ---------- Pantallas: alarma, entrar y ajustes ---------- */

const fmtAlarm = (v) => { const [h, m] = v.split(':').map(Number); return fmtClock(h, m); };

function screenAlarma({ late }) {
  return `<div class="alarm">
    <div class="alarm-top">
      ${icon('alarm', 40)}
      <div class="alarm-time">${late ? '11:40 pm' : fmtAlarm(P.alarm)}</div>
      <h1 class="t-first">Planifica tu mañana</h1>
      <div>${cap(dayWord(TOM))}</div>
    </div>
    <ul class="alarm-facts">
      <li>${icon('flame', 24)}<span>La racha vence a las 11:59 pm</span></li>
      ${S.streak.julio && P.online ? `<li>${icon('circle-check', 24)}<span>Julio ya confirmó</span></li>` : ''}
    </ul>
    <div class="alarm-actions">
      <button class="btn" data-act="alarm-plan">${icon('sunrise', 22)}Planificar ahora</button>
      ${late ? '<p class="t-hint center">Faltan menos de 30 minutos: ya no se puede posponer.</p>' : '<button class="btn secondary" data-act="alarm-snooze">En 30 minutos</button>'}
    </div>
  </div>`;
}

function screenEntrar() {
  const l = ui.login;
  const mailStep = l.step === 'mail';
  return `<div class="login">
    <div class="brand">${icon('flame', 28)}<span>Isiteki</span></div>
    <form data-form="${mailStep ? 'login-mail' : 'login-code'}" autocomplete="off">
      <h1 class="t-first">${mailStep ? 'Entra con tu correo' : 'Escribe el código'}</h1>
      <p class="t-sec">${mailStep ? 'Te llega un código al correo. Se hace una sola vez.' : `Lo enviamos a ${esc(l.mail)}.`}</p>
      ${mailStep
        ? '<input class="field" id="login-input" type="email" inputmode="email" placeholder="tu@correo.com" aria-label="Correo" required>'
        : '<input class="field code" id="login-input" type="text" inputmode="numeric" maxlength="6" placeholder="000000" aria-label="Código de 6 dígitos" required>'}
      <button class="btn" type="submit">${mailStep ? `${icon('mail', 22)}Enviar código` : 'Entrar'}</button>
      ${mailStep ? '' : '<button class="btn secondary" type="button" data-act="login-back">Usar otro correo</button>'}
    </form>
  </div>`;
}

function screenAjustes() {
  return `<header class="top">${backBtn()}<h1 class="t-title">Ajustes</h1></header>
  <label class="set-row">
    ${icon('alarm', 24)}
    <span class="grow"><span>Alarma de planificar</span><br><span class="t-sec">Suena solo si mañana no está confirmado</span></span>
    <input class="field time" id="alarm-input" type="time" value="${P.alarm}" aria-label="Hora de la alarma de planificar">
  </label>
  <div class="pad" style="margin-top:24px"><button class="btn secondary" data-act="sign-out">${icon('logout', 22)}Cerrar sesión</button></div>`;
}

/* ---------- Hojas inferiores ---------- */

const sheets = {
  otherday({ taskId, missionId }) {
    const t = taskId && task(taskId);
    const m = missionId && mission(missionId);
    const cur = t ? t.day : m.date;
    const days = Array.from({ length: 7 }, (_, i) => addDays(TOM, i));
    return `<h2 class="t-title">${m ? '¿A qué día pasa?' : '¿Qué día?'}</h2>
    <p class="t-sec one-line">${esc(t ? t.title : m.title)}</p>
    <div class="days-grid">
      ${days.map((d) => `<button class="daybtn ${d === cur ? 'on' : ''}" data-act="pick-day" data-day="${d}"><span class="wd">${d === TOM ? 'Mañana' : wd(d)}</span><span class="n">${dnum(d)}</span></button>`).join('')}
      <label class="daybtn date-cell">${icon('calendar', 22)}<span class="wd">Elegir fecha</span><input type="date" id="date-input" min="${TODAY}" aria-label="Elegir fecha"></label>
    </div>
    ${t ? '<button class="btn secondary" data-act="no-date">Sin fecha</button><p class="t-hint center">Sin fecha va a Después. Se revisa con Claude.</p>' : ''}`;
  },

  area({ taskId, missionId }) {
    const cur = (taskId ? task(taskId).area : mission(missionId).area) || 'none';
    return `<h2 class="t-title">Área</h2>
    ${['trabajo', 'tindivo', 'finanzas', 'personal', 'none'].map((a) => `<button class="sheet-row ${areaCls(a)}" data-act="set-area" data-area="${a}">
      ${AREAS[a].icon ? icon(AREAS[a].icon, 24, 'star') : '<span class="no-area"></span>'}<span class="grow">${AREAS[a].name}</span>${a === cur ? icon('check', 22) : ''}
    </button>`).join('')}`;
  },

  swap({ taskId, day }) {
    const t = task(taskId);
    const where = day === TODAY ? 'hoy' : 'mañana';
    return `<h2 class="t-title">${cap(where)} ya tiene 3. ¿Cuál sale?</h2>
    <p class="t-sec">Entra: ${esc(t.title)}. La que sale queda anotada para ${where}.</p>
    ${chosenOf(day).map((c, i) => `<button class="sheet-row ${areaCls(c.area)}" data-act="swap-out" data-id="${c.id}">
      <span class="num">${i + 1}</span><span class="bar"></span><span class="grow task-text">${esc(c.title)}</span>
    </button>`).join('')}
    <button class="btn secondary" data-act="close-sheet" style="margin-top:12px">Cancelar</button>`;
  },

  actions({ taskId }) {
    const t = task(taskId);
    return `<h2 class="t-title task-text">${esc(t.title)}</h2>
    <button class="sheet-row" data-act="to-inbox" data-id="${t.id}">${icon('inbox', 24)}<span class="grow">Al Inbox</span></button>
    <button class="sheet-row" data-act="other-day" data-id="${t.id}">${icon('calendar-plus', 24)}<span class="grow">Otro día</span></button>`;
  },

  newmission({ day }) {
    return `<form data-form="new-mission" autocomplete="off">
      <h2 class="t-title">Misión para el ${dayWord(day)}</h2>
      <p class="t-sec">Una fecha que no se mueve. Los pasos se agregan después.</p>
      <input class="field" id="mission-input" type="text" placeholder="Ej. Cita con el dentista" aria-label="Título de la misión" required>
      <button class="btn" type="submit">${icon('star', 22)}Crear misión</button>
    </form>`;
  },

  sim() {
    const chip = (s, label, on) => `<button class="chip ${on ? 'on' : ''}" data-act="sim" data-s="${s}">${label}</button>`;
    const group = (title, chips) => `<div class="section">${title}</div><div class="chips">${chips.join('')}</div>`;
    return `<h2 class="t-title">Estados de prueba</h2>
    <p class="t-sec">Solo existe en el prototipo. Sirve para revisar cada caso sin armarlo a mano.</p>
    ${group('Racha', [chip('julio-ok', 'Julio confirmó', !!S.streak.julio), chip('julio-wait', 'Julio pendiente', !S.streak.julio), chip('streak-reset', 'Racha reiniciada')])}
    ${group('Inbox', [chip('inbox-empty', 'Vacío'), chip('inbox-20', 'Veinte pendientes')])}
    ${group('Hoy', [chip('day-full', 'Día lleno'), chip('all-done', 'Listo por hoy'), chip('today-unplanned', 'Sin planificar'), chip('long-title', 'Título muy largo')])}
    ${group('Misiones', [chip('mission-late', 'Misión vencida'), chip('mission-today', 'Misión hoy')])}
    ${group('Conexión', [chip('online', 'Con conexión', P.online), chip('offline', 'Sin conexión', !P.online)])}
    ${group('Pantallas', [chip('alarm', 'Alarma 9:30 pm'), chip('alarm-late', 'Alarma 11:40 pm'), chip('login', 'Entrar'), chip('settings', 'Ajustes')])}
    <button class="btn secondary" data-act="sim" data-s="reset" style="margin-top:24px">Volver a los datos de ejemplo</button>`;
  },
};

/* ---------- Navegación y pintado ---------- */

const TABS = [
  { id: 'hoy', label: 'Hoy', icon: 'sun' },
  { id: 'inbox', label: 'Inbox', icon: 'inbox' },
  { id: 'semana', label: 'Semana', icon: 'calendar' },
  { id: 'racha', label: 'Racha', icon: 'flame' },
];

const screens = {
  hoy: screenHoy, inbox: screenInbox, semana: screenSemana, racha: screenRacha,
  dia: screenDia, mision: screenMision, alarma: screenAlarma, entrar: screenEntrar, ajustes: screenAjustes,
};
const docks = { dia: dockDia, mision: dockMision };

const $ = (id) => document.getElementById(id);

function current() {
  if (!P.signedIn) return { name: 'entrar' };
  return nav.stack[nav.stack.length - 1] || { name: nav.tab };
}

function capturePlaceholder(cur) {
  if (cur.name === 'dia') return cur.day >= TODAY ? `Anotar algo para ${cur.day === TODAY ? 'hoy' : `el ${dayWord(cur.day)}`}` : null;
  if (cur.name === 'mision') { const m = mission(cur.id); return m && !m.done ? 'Agregar un paso' : null; }
  return ['hoy', 'inbox', 'semana'].includes(cur.name) ? '¿Qué tienes en la cabeza?' : null;
}

function render() {
  const cur = current();
  const scr = $('screen');
  const key = JSON.stringify(cur);
  const changed = scr.dataset.key !== key;
  scr.dataset.key = key;
  scr.dataset.screen = cur.name;
  scr.innerHTML = screens[cur.name](cur);
  if (changed) { scr.scrollTop = 0; clearTimeout(ui.toastTimer); $('toast').hidden = true; ui.undo = null; }

  // Controles del prototipo y aviso de conexión
  const dark = P.theme === 'dark';
  document.documentElement.dataset.theme = P.theme;
  $('theme-btn').innerHTML = `${icon(dark ? 'sun' : 'moon', 18)}${dark ? 'Claro' : 'Oscuro'}`;
  $('sim-btn').innerHTML = `${icon('adjustments', 18)}Estados`;
  $('banner').hidden = P.online;
  $('banner').innerHTML = `${icon('wifi-off', 18)}<span>Sin conexión · ves la última copia</span>`;

  // Botón de la pantalla, captura y pestañas
  $('dock-extra').innerHTML = docks[cur.name] ? docks[cur.name](cur) : '';
  const ph = capturePlaceholder(cur);
  $('capture').hidden = !ph;
  $('capture-icon').innerHTML = icon('plus', 22);
  if (ph) $('capture-input').placeholder = ph;
  const isTab = P.signedIn && !nav.stack.length;
  $('tabs').hidden = !isTab;
  $('tabs').innerHTML = TABS.map((t) => `<button class="tab ${nav.tab === t.id ? 'on' : ''}" data-act="tab" data-tab="${t.id}" ${nav.tab === t.id ? 'aria-current="page"' : ''}>${icon(t.icon)}<span>${t.label}</span></button>`).join('');

  // Hoja inferior
  const sh = $('sheet');
  sh.hidden = !ui.sheet;
  sh.innerHTML = ui.sheet ? `<div class="scrim" data-act="close-sheet"></div><div class="panel" role="dialog" aria-modal="true"><div class="grab"></div>${sheets[ui.sheet.type](ui.sheet)}</div>` : '';

  if (changed && cur.name === 'semana') { const t = scr.querySelector('.day.today'); if (t) t.scrollIntoView({ block: 'nearest' }); }
  const focusId = ui.focus; ui.focus = null;
  if (focusId && $(focusId)) { $(focusId).focus(); if ($(focusId).select && focusId === 'edit-input') $(focusId).select(); }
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
    ui.sheet = null;
    render();
    toast('Sin conexión. No se guardó el cambio.');
    return false;
  }
  const snap = JSON.stringify(S);
  fn();
  ui.sheet = null;
  render();
  if (msg) toast(msg, opts.noUndo ? null : () => { S = JSON.parse(snap); render(); });
  return true;
}

function changeWeek(step) { nav.week = addDays(nav.week, 7 * step); render(); $('screen').scrollTop = 0; }
const push = (screen) => { nav.stack.push(screen); ui.sheet = null; render(); };
const openSheet = (sheet) => { ui.sheet = sheet; render(); };

/* ---------- Reglas del producto ---------- */

function newTask(title, o = {}) {
  const t = { id: S.seq++, title, area: 'none', day: null, chosen: false, pos: 0, done: false, mission: null, later: false, queued: !P.online, ...o };
  S.tasks.push(t);
  return t;
}

function renumber(day) { chosenOf(day).forEach((t, i) => { t.pos = i + 1; }); }

function choose(t, day) {
  const last = chosenOf(day).reduce((n, c) => Math.max(n, c.pos), 0);
  Object.assign(t, { day, later: false, chosen: true, pos: last + 1 });
}

// Anotar es barato: solo dice "esto va ese día". Si el día se puede planificar,
// todavía no está confirmado y hay lugar, sale ya elegida (regla 4).
function annotate(t, day) {
  const from = t.day;
  Object.assign(t, { day, later: false, chosen: false, pos: 0 });
  if (from) renumber(from);
  if (plannable(day) && !confirmed(day) && chosenOf(day).length < 3) choose(t, day);
}

function prechoose(day) {
  if (!plannable(day) || confirmed(day)) return;
  notedOf(day).forEach((t) => { if (chosenOf(day).length < 3) choose(t, day); });
}

// Vibración corta. Solo si el navegador la tiene y la persona ya tocó la pantalla.
function buzz(ms) {
  const active = navigator.userActivation ? navigator.userActivation.hasBeenActive : true;
  if (navigator.vibrate && active) navigator.vibrate(ms);
}

function completeTask(id, circle) {
  if (!P.online) { toast('Sin conexión. No se pudo marcar como hecha.'); return; }
  const t = task(id);
  if (t.done) { mutate(null, () => { t.done = false; if (t.doneChosen && chosenOf(t.day).length < 3) choose(t, t.day); }); return; }
  if (circle) circle.classList.add('done');
  buzz(15);
  setTimeout(() => {
    mutate('Hecha', () => {
      const x = task(id);
      x.doneChosen = x.chosen;
      x.done = true;
      renumber(x.day);
    });
  }, circle ? 380 : 120);
}

/* ---------- Estados de prueba ---------- */

const LONG = 'Revisar con Víctor el informe trimestral de incidencias del bot de pagos y dejar por escrito los acuerdos antes de la reunión del viernes';
const TWENTY = [
  ['Renovar el seguro del auto', 'finanzas'], ['Idea: modo oscuro en Tindivo negocios', 'tindivo'], ['Pedir cita con el oculista', 'personal'],
  ['Responder a Víctor sobre el deploy', 'trabajo'], ['Comprar cable HDMI', 'none'], ['Revisar gastos de diciembre', 'finanzas'],
  ['Escribir a Julio por el viaje', 'personal'], ['Probar pagos con Yape', 'tindivo'], ['Leer el contrato del cliente nuevo', 'trabajo'],
  ['Cambiar la contraseña del banco', 'finanzas'], ['Arreglar la silla del escritorio', 'none'], ['Ver curso de Compose, clase 4', 'personal'],
  ['Actualizar capturas de la tienda', 'tindivo'], ['Agendar revisión con Víctor', 'trabajo'], ['Devolver el libro a Juan', 'personal'],
  ['Cotizar hosting más barato', 'tindivo'], ['Sacar copia de las llaves', 'none'], ['Preparar preguntas para el contador', 'finanzas'],
  ['Limpiar el correo del trabajo', 'trabajo'], ['Pensar el regalo de mamá', 'personal'],
];

const SIM = {
  'julio-ok': ['Julio confirmó', 'racha', () => { S.streak.julio = '8:55 pm'; }],
  'julio-wait': ['Julio pendiente', 'racha', () => { S.streak.julio = null; }],
  'streak-reset': ['Racha reiniciada', 'racha', () => {
    S.streak.base = 0;
    S.streak.julio = null;
    S.streak.history = [{ d: TODAY, reset: true }, ...S.streak.history.filter((r) => r.d !== TODAY)].slice(0, 7);
    delete S.plans[TOM];
  }],
  'inbox-empty': ['Inbox vacío', 'inbox', () => { S.tasks = S.tasks.filter((t) => t.day || t.later); }],
  'inbox-20': ['Inbox con veinte pendientes', 'inbox', () => {
    S.tasks = S.tasks.filter((t) => t.day || t.later);
    TWENTY.slice().reverse().forEach(([title, area]) => newTask(title, { area, queued: false }));
  }],
  'day-full': ['Día lleno', 'hoy', () => {
    const fresh = seed();
    S.tasks = S.tasks.filter((t) => t.day !== TODAY).concat(fresh.tasks.filter((t) => t.day === TODAY).map((t) => ({ ...t, id: S.seq++ })));
    [['Enviar el reporte semanal', 'trabajo'], ['Revisar la cola de soporte de Tindivo', 'tindivo'], ['Pagar el gimnasio', 'finanzas']].forEach(([title, area]) => newTask(title, { area, day: TODAY, queued: false }));
    S.plans[TODAY] = S.plans[TODAY] || { at: '9:42 pm' };
  }],
  'all-done': ['Listo por hoy', 'hoy', () => {
    S.plans[TODAY] = S.plans[TODAY] || { at: '9:42 pm' };
    prechoose(TODAY);
    chosenOf(TODAY).forEach((t) => { t.done = true; t.doneChosen = true; });
  }],
  'today-unplanned': ['Hoy sin planificar', 'hoy', () => { delete S.plans[TODAY]; }],
  'long-title': ['Título muy largo', 'hoy', () => {
    S.plans[TODAY] = S.plans[TODAY] || { at: '9:42 pm' };
    const first = chosenOf(TODAY)[0];
    if (first) first.title = LONG; else choose(newTask(LONG, { area: 'trabajo', queued: false }), TODAY);
    newTask('Preguntarle a Julio si el fin de semana puede revisar conmigo las pantallas nuevas de la app antes de mandarlas a la tienda', { area: 'tindivo', queued: false });
  }],
  'mission-late': ['Misión vencida', 'hoy', () => {
    if (!mission('late')) S.missions.push({ id: 'late', title: 'Entregar el trabajo del curso', date: addDays(TODAY, -2), area: 'personal', done: false });
    else Object.assign(mission('late'), { done: false, date: addDays(TODAY, -2) });
  }],
  'mission-today': ['Misión hoy', 'hoy', () => {
    if (!mission('now')) S.missions.push({ id: 'now', title: 'Cita con el dentista', date: TODAY, area: 'personal', done: false });
    else Object.assign(mission('now'), { done: false, date: TODAY });
  }],
};

function simulate(s) {
  ui.sheet = null;
  if (s === 'reset') { S = seed(); nav.stack = []; nav.tab = 'hoy'; nav.week = monday(TODAY); ui.shownStreak = null; P.online = true; render(); toast('Datos de ejemplo restaurados'); return; }
  if (s === 'online' || s === 'offline') {
    P.online = s === 'online';
    const sent = P.online && S.tasks.some((t) => t.queued);
    if (P.online) S.tasks.forEach((t) => { t.queued = false; });
    render();
    toast(P.online ? (sent ? 'Volvió la conexión. Se enviaron tus capturas.' : 'Con conexión') : 'Sin conexión: puedes ver y capturar');
    return;
  }
  if (s === 'alarm' || s === 'alarm-late') { nav.stack = [{ name: 'alarma', late: s === 'alarm-late' }]; render(); return; }
  if (s === 'login') { ui.login = { step: 'mail', mail: '' }; P.signedIn = false; nav.stack = []; render(); return; }
  if (s === 'settings') { nav.stack = [{ name: 'ajustes' }]; render(); return; }
  const [label, tab, fn] = SIM[s];
  fn();
  nav.stack = [];
  nav.tab = tab;
  if (tab === 'semana') nav.week = monday(TODAY);
  render();
  toast(`Estado: ${label}`);
}

/* ---------- Acciones ---------- */

const sheetTarget = () => (ui.sheet.taskId ? task(ui.sheet.taskId) : mission(ui.sheet.missionId));

function moveTo(day) {
  const sh = ui.sheet;
  if (sh.missionId) { mutate(`Misión movida al ${dayWord(day)}`, () => { mission(sh.missionId).date = day; }); return; }
  const where = day === TODAY ? 'hoy' : day === TOM ? 'mañana' : `el ${dayWord(day)}`;
  mutate(`Anotada para ${where}`, () => annotate(task(sh.taskId), day));
}

const actions = {
  tab(d) {
    if (d.tab === 'semana' && nav.tab !== 'semana') nav.week = monday(TODAY); // Semana siempre abre en la semana de hoy
    nav.stack = []; nav.tab = d.tab; ui.sheet = null; render();
  },
  back() { nav.stack.pop(); render(); },
  'toggle-theme'() { P.theme = P.theme === 'dark' ? 'light' : 'dark'; render(); },
  week(d) { changeWeek(Number(d.step)); },
  undo() { const u = ui.undo; $('toast').hidden = true; ui.undo = null; if (u) u(); },
  'close-sheet'() { ui.sheet = null; render(); },
  'open-sim'() { openSheet({ type: 'sim' }); },
  sim(d) { simulate(d.s); },

  'open-day'(d) { prechoose(d.day); push({ name: 'dia', day: d.day }); },
  'open-mission'(d) { push({ name: 'mision', id: d.id }); },
  'open-settings'() { push({ name: 'ajustes' }); },

  complete(d, el) { completeTask(d.id, el.querySelector('.circle')); },
  'complete-first'(d) { completeTask(d.id, null); },

  // Inbox
  edit(d) { ui.editing = Number(d.id); ui.focus = 'edit-input'; render(); },
  'to-today'(d) {
    const t = task(d.id);
    if (!confirmed(TODAY)) mutate('Anotada para hoy', () => annotate(t, TODAY));
    else if (chosenOf(TODAY).length >= 3) { if (P.online) openSheet({ type: 'swap', taskId: t.id, day: TODAY }); else toast('Sin conexión. No se guardó el cambio.'); }
    else mutate('Entró a hoy', () => choose(t, TODAY));
  },
  'to-tomorrow'(d) { mutate('Anotada para mañana', () => annotate(task(d.id), TOM)); },
  'other-day'(d) { openSheet({ type: 'otherday', taskId: Number(d.id) }); },
  'pick-day'(d) { moveTo(d.day); },
  'no-date'() { const t = sheetTarget(); mutate('Guardada en Después', () => { const from = t.day; Object.assign(t, { day: null, later: true, chosen: false, pos: 0 }); if (from) renumber(from); }); },
  'pick-area'(d) { openSheet(d.mission ? { type: 'area', missionId: d.mission } : { type: 'area', taskId: Number(d.id) }); },
  'set-area'(d) { const x = sheetTarget(); mutate(null, () => { x.area = d.area; }); },
  'swap-out'(d) {
    const { taskId, day } = ui.sheet;
    mutate(`Entró a ${day === TODAY ? 'hoy' : 'mañana'}`, () => {
      Object.assign(task(d.id), { chosen: false, pos: 0 });
      choose(task(taskId), day);
      renumber(day);
    });
  },
  'to-inbox'(d) { mutate('Al Inbox', () => { const t = task(d.id); const from = t.day; Object.assign(t, { day: null, chosen: false, pos: 0, id: S.seq++ }); renumber(from); }); },

  // Un día
  choose(d) {
    const t = task(d.id);
    if (chosenOf(d.day).length >= 3) { if (P.online) openSheet({ type: 'swap', taskId: t.id, day: d.day }); else toast('Sin conexión. No se guardó el cambio.'); return; }
    mutate(null, () => { const from = t.day; choose(t, d.day); if (from && from !== d.day) renumber(from); });
  },
  unchoose(d) { mutate(null, () => { const t = task(d.id); t.chosen = false; t.pos = 0; renumber(t.day); }); },
  'make-first'(d) { mutate(null, () => { const t = task(d.id); t.pos = 0; renumber(t.day); }); },
  'confirm-day'(d) {
    const before = streakCount();
    if (!mutate(null, () => { S.plans[d.day] = { at: nowLabel() }; })) return;
    if (d.day !== TOM) { nav.stack.pop(); render(); toast('Día confirmado'); return; }
    ui.shownStreak = before;
    nav.stack = [];
    nav.tab = 'racha';
    render();
    const n = streakCount();
    toast(bothTomorrow() ? `Mañana listo · ${n} ${streakWords(n)}` : 'Mañana listo. Falta que confirme Julio.');
  },

  // Misiones
  'new-mission'(d) { ui.focus = 'mission-input'; openSheet({ type: 'newmission', day: d.day }); },
  'mission-done'(d) { mutate('Misión cumplida', () => { mission(d.id).done = true; }); },
  'mission-date'(d) { openSheet({ type: 'otherday', missionId: d.id }); },

  // Alarma, entrar y ajustes
  'alarm-plan'() { prechoose(TOM); nav.stack = [{ name: 'dia', day: TOM }]; render(); },
  'alarm-snooze'() { nav.stack = []; render(); toast('Vuelve a sonar en 30 minutos'); },
  'sign-out'() { ui.login = { step: 'mail', mail: '' }; P.signedIn = false; nav.stack = []; nav.tab = 'hoy'; render(); },
  'login-back'() { ui.login = { step: 'mail', mail: '' }; ui.focus = 'login-input'; render(); },
};

document.addEventListener('click', (e) => {
  if (ui.suppressClick) { ui.suppressClick = false; e.preventDefault(); e.stopPropagation(); return; }
  const el = e.target.closest('[data-act]');
  if (!el || el.disabled) return;
  const fn = actions[el.dataset.act];
  if (fn) fn(el.dataset, el, e);
}, true);

/* ---------- Formularios ---------- */

$('capture').addEventListener('submit', (e) => {
  e.preventDefault();
  const input = $('capture-input');
  const text = input.value.trim();
  if (!text) return;
  const cur = current();
  input.value = '';
  if (cur.name === 'dia') {
    mutate(`Anotada para ${cur.day === TODAY ? 'hoy' : `el ${dayWord(cur.day)}`}`, () => annotate(newTask(text), cur.day), { offlineOk: true });
  } else if (cur.name === 'mision') {
    const m = mission(cur.id);
    const day = addDays(m.date, -1) < TODAY ? TODAY : addDays(m.date, -1);
    mutate(`Paso anotado para ${day === TODAY ? 'hoy' : `el ${dayWord(day)}`}`, () => annotate(newTask(text, { area: m.area, mission: m.id }), day), { offlineOk: true });
  } else {
    mutate(P.online ? 'Guardada en el Inbox' : 'Guardada en el teléfono. Se envía sola al volver.', () => newTask(text), { offlineOk: true });
  }
});

document.addEventListener('submit', (e) => {
  const kind = e.target.dataset.form;
  if (!kind) return;
  e.preventDefault();
  if (kind === 'new-mission') {
    const title = $('mission-input').value.trim();
    const day = ui.sheet.day;
    if (!title) return;
    const id = `m${S.seq++}`;
    if (mutate(null, () => { S.missions.push({ id, title, date: day, area: 'none', done: false }); })) push({ name: 'mision', id });
  } else if (kind === 'login-mail') {
    ui.login = { step: 'code', mail: $('login-input').value.trim() };
    ui.focus = 'login-input';
    render();
  } else if (kind === 'login-code') {
    P.signedIn = true;
    nav.stack = [];
    nav.tab = 'hoy';
    render();
  }
});

// Editar el texto de una tarea del Inbox: se guarda al salir del campo o con Enter.
function commitEdit(input) {
  if (ui.editing === null) return;
  const t = task(input.dataset.id);
  const text = input.value.trim();
  ui.editing = null;
  if (t && text && text !== t.title) mutate(null, () => { t.title = text; });
  else render();
}
document.addEventListener('focusout', (e) => { if (e.target.id === 'edit-input') commitEdit(e.target); });
document.addEventListener('keydown', (e) => {
  if (e.target.id === 'edit-input' && (e.key === 'Enter' || e.key === 'Escape')) { e.preventDefault(); e.target.blur(); }
  else if (e.key === 'Escape' && ui.sheet) { ui.sheet = null; render(); }
});

document.addEventListener('change', (e) => {
  if (e.target.id === 'date-input' && e.target.value) moveTo(e.target.value);
  if (e.target.id === 'alarm-input' && e.target.value) { P.alarm = e.target.value; save(); toast(`La alarma suena a las ${fmtAlarm(P.alarm)}`); }
});
document.addEventListener('click', (e) => {
  if (e.target.id === 'date-input' && e.target.showPicker) { try { e.target.showPicker(); } catch (err) { /* el navegador abre su propio selector */ } }
});

/* ---------- Gestos: mantener presionado, deslizar ---------- */

let hold = null;
let drag = null;
const clearHold = () => { if (hold) { clearTimeout(hold.timer); hold = null; } };
let heldOpen = false; // la hoja se abrió manteniendo presionado: el clic al soltar no cuenta
const suppressNextClick = () => { ui.suppressClick = true; setTimeout(() => { ui.suppressClick = false; }, 80); };

document.addEventListener('pointerdown', (e) => {
  const held = e.target.closest('[data-hold]');
  if (held) {
    clearHold();
    hold = { x: e.clientX, y: e.clientY, timer: setTimeout(() => {
      hold = null;
      heldOpen = true;
      buzz(10);
      openSheet({ type: 'actions', taskId: Number(held.dataset.hold) });
    }, 480) };
  }
  const li = e.target.closest('[data-swipe]');
  const scr = e.target.closest('#screen[data-screen="semana"]');
  if (li && e.target.tagName !== 'INPUT') drag = { kind: 'delete', li, body: li.querySelector('.inbox-body'), x: e.clientX, y: e.clientY, dx: 0, on: false };
  else if (scr) drag = { kind: 'week', x: e.clientX, y: e.clientY, dx: 0, on: false };
});

document.addEventListener('pointermove', (e) => {
  if (hold && Math.hypot(e.clientX - hold.x, e.clientY - hold.y) > 10) clearHold();
  if (!drag) return;
  const dx = e.clientX - drag.x;
  const dy = e.clientY - drag.y;
  if (!drag.on) {
    if (Math.abs(dx) > 12 && Math.abs(dx) > Math.abs(dy) * 1.5) drag.on = true;
    else if (Math.abs(dy) > 12) { drag = null; return; }
    else return;
  }
  drag.dx = dx;
  if (drag.kind === 'delete') drag.body.style.transform = `translateX(${Math.min(0, dx)}px)`;
});

function endDrag(cancelled) {
  clearHold();
  if (heldOpen) { heldOpen = false; suppressNextClick(); }
  const d = drag;
  drag = null;
  if (!d || !d.on) return;
  suppressNextClick();
  if (d.kind === 'delete') {
    if (!cancelled && d.dx < -110) {
      const id = Number(d.li.dataset.swipe);
      if (!mutate('Eliminada', () => { S.tasks = S.tasks.filter((t) => t.id !== id); })) d.body.style.transform = '';
    } else {
      d.body.style.transform = '';
    }
  } else if (!cancelled && Math.abs(d.dx) > 60) {
    changeWeek(d.dx < 0 ? 1 : -1);
  }
}
document.addEventListener('pointerup', () => endDrag(false));
document.addEventListener('pointercancel', () => endDrag(true));

document.addEventListener('contextmenu', (e) => {
  const held = e.target.closest('[data-hold]');
  if (!held) return;
  e.preventDefault();
  clearHold();
  openSheet({ type: 'actions', taskId: Number(held.dataset.hold) });
});

/* ---------- Teclado del teléfono ---------- */

// Con el teclado abierto la barra de pestañas se oculta (solo en pantallas táctiles).
const touch = matchMedia('(pointer: coarse)').matches;
document.addEventListener('focusin', (e) => { if (touch && e.target.matches('input')) $('phone').classList.add('typing'); });
document.addEventListener('focusout', () => $('phone').classList.remove('typing'));
if (window.visualViewport) {
  visualViewport.addEventListener('resize', () => { $('phone').style.height = innerWidth < 520 ? `${visualViewport.height}px` : ''; });
}

ui.login = { step: 'mail', mail: '' };
render();
