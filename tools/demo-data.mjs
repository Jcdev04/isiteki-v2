// Puts the tasks of the design's pictures (diseno/capturas) into a
// fictitious seed account, to look at the app screen by screen.
// LOCAL ONLY: it deletes every task of that account first.
//   node tools/demo-data.mjs http://127.0.0.1:55321 <anon key> [jesus|julio] [--confirm-today]
import { randomUUID } from "node:crypto";

const [base, anon, who = "jesus", ...flags] = process.argv.slice(2);
if (!URL.canParse(base ?? "") || !["127.0.0.1", "localhost"].includes(new URL(base).hostname)) {
  console.error("Solo en local: la dirección tiene que ser http://127.0.0.1:...");
  process.exit(1);
}
if (!["jesus", "julio"].includes(who)) { console.error("Solo las cuentas ficticias: jesus o julio."); process.exit(1); }

const post = async (path, body, bearer) => {
  const r = await fetch(base + path, {
    method: "POST",
    headers: { apikey: anon, Authorization: `Bearer ${bearer ?? anon}`, "Content-Type": "application/json" },
    body: JSON.stringify(body),
    redirect: "error",   // checked to be local: it must not end somewhere else
  });
  if (!r.ok) throw new Error(`${path} respondió ${r.status}`);   // a reading that failed is not an empty list
  return r.json();
};
const session = await post("/auth/v1/token?grant_type=password", { email: `${who}@isiteki.local`, password: "isiteki-local" });
const token = session?.access_token;
if (!token) { console.error("No pude entrar con la cuenta ficticia."); process.exit(1); }
const op = (name, args = {}) => post("/rest/v1/rpc/isiteki", { op: name, args }, token);
const write = (name, args) => op(name, { ...args, request_id: randomUUID() });

const summary = await op("summary");
const today = summary.today;
const shift = (n) => { const d = new Date(today + "T12:00:00Z"); d.setUTCDate(d.getUTCDate() + n); return d.toISOString().slice(0, 10); };

// 1. Everything of this account goes away.
const ids = new Set();
for (const kind of ["inbox", "later"]) {
  let cursor;
  do {
    const page = await op(kind, { limit: 50, ...(cursor && { cursor }) });
    page.items?.forEach((t) => ids.add(t.id));
    cursor = page.next_cursor;
  } while (cursor);
}
for (let i = -10; i <= 10; i++) (await op("day", { day: shift(i) })).tasks?.forEach((t) => !t.done && ids.add(t.id));
const all = [...ids];
for (let i = 0; i < all.length; i += 20) {
  const r = await write("organize", { changes: all.slice(i, i + 20).map((id) => ({ action: "eliminar", id })) });
  if (!r?.ok) { console.error("No se pudieron borrar:", r?.message); process.exit(1); }
}
console.log(`borradas: ${all.length}`);

// 2. The tasks of the pictures.
const areas = Object.fromEntries((await op("areas")).areas.map((a) => [a.name, a.id]));
const add = async (items) => {
  const r = await write("capture", { items: items.map(([title, area, day, start_time, duration_min]) =>
    ({ title, area_id: areas[area] ?? null, day, start_time, duration_min })) });
  if (!r?.ok) console.log("capture:", r?.message);
  return r?.changed?.map((t) => t.id) ?? [];
};
const tomorrow = shift(1);
const chosen = await add([
  ["Probar el bot con datos reales", "Trabajo", today, "15:00", 90],
  ["Avanzar login de Tindivo", "Tindivo", today, "17:00", 60],
  ["Llamar al banco", "Finanzas", today],
]);
await add([
  ["Ordenar el escritorio", "Personal", today],
  ["Revisar métricas de la semana", "Trabajo", today],
  ["Preparar la demo", "Trabajo", tomorrow, "09:00", 60],
  ["Comprar regalo de Juan", "Personal", tomorrow],
  ["Renovar el dominio de Tindivo", "Tindivo", shift(-2)],
]);
for (const t of [["Responder a Víctor", "Trabajo"], ["Revisar contrato de alquiler", "Personal"],
                 ["Pedir factura del hosting", "Finanzas"], ["Cotizar pasajes para enero", null]]) await add([t]);
const later = await add([["Cambiar de banco", "Finanzas"], ["Aprender a tocar guitarra", "Personal"], ["Idea: cupones para negocios", "Tindivo"]]);
await write("organize", { changes: later.map((id) => ({ action: "mover", id, place: "later" })) });

if (flags.includes("--confirm-today")) {
  const r = await write("plan_day", { day: today, expected_today: today, task_ids: chosen, rest: false });
  console.log("confirmar hoy:", r?.message);
}
console.log("listo:", JSON.stringify({ today, chosen: chosen.length }));
