// End-to-end smoke test of the connector, against a LOCAL or test base.
// Usage: node supabase/functions/mcp/smoke.mjs <url> <file with key 1> <file with key 2>
// Keys are read from files so they never appear on the command line.
// It creates and changes tasks of the two accounts: only fictitious ones.
// (That a key in the URL is refused is checked apart: tools/key-in-url-check.mjs.)
import { readFileSync } from "node:fs";
import { randomUUID } from "node:crypto";

const [url, k1file, k2file] = process.argv.slice(2);
const key1 = readFileSync(k1file, "utf8").trim();
const key2 = readFileSync(k2file, "utf8").trim();
let failures = 0;
const check = (ok, what) => { console.log(`${ok ? "ok  " : "FAIL"} ${what}`); if (!ok) failures++; };

async function rpc(key, method, params, id = 1) {
  const headers = { "Content-Type": "application/json", Accept: "application/json, text/event-stream" };
  if (key) headers.Authorization = `Bearer ${key}`;
  const res = await fetch(url, { method: "POST", headers, body: JSON.stringify({ jsonrpc: "2.0", id, method, params }) });
  const text = await res.text();
  let body = null;
  try { body = JSON.parse(text); } catch { body = text; }
  return { status: res.status, body };
}
const tool = async (key, name, args) => (await rpc(key, "tools/call", { name, arguments: args })).body.result;

// Keys
check((await rpc(null, "tools/list", {})).status === 401, "no key: 401");
check((await rpc("isk_" + "0".repeat(64), "tools/list", {})).status === 401, "wrong key: 401");

// Protocol
const init = await rpc(key1, "initialize", {
  protocolVersion: "2025-06-18", capabilities: {}, clientInfo: { name: "smoke", version: "0" },
});
check(init.status === 200 && init.body.result?.serverInfo?.name === "isiteki", "initialize");
check(typeof init.body.result?.instructions === "string", "server sends instructions");
const list = await rpc(key1, "tools/list", {});
const names = (list.body.result?.tools ?? []).map((t) => t.name).sort();
check(JSON.stringify(names) === JSON.stringify(
  ["agregar_tareas", "companero_racha", "completar_tarea", "listar_tareas", "organizar_tareas", "planificar_dia", "ver_racha"]), "seven tools");

// Read
const summary = await tool(key1, "listar_tareas", { view: "resumen" });
check(summary.isError === false && /^\d{4}-\d{2}-\d{2}$/.test(summary.structuredContent.today), "resumen has today");
const today = summary.structuredContent.today;
const tomorrow = summary.structuredContent.tomorrow;

// Capture, with retry
const rid = randomUUID();
const add = { request_id: rid, items: [{ title: "Pagar el recibo" }, { title: "Revisar el PR de Víctor" }, { title: "Llamar al banco", day: tomorrow, start_time: "15:00" }] };
const a1 = await tool(key1, "agregar_tareas", add);
check(a1.isError === false && a1.structuredContent.changed.length === 3, "agregar_tareas saves three");
const a2 = await tool(key1, "agregar_tareas", add);
check(a2.structuredContent.replayed === true, "retry with the same request_id is replayed");
const byTitle = (t) => a1.structuredContent.changed.find((x) => x.title === t);
const [recibo, pr, banco] = ["Pagar el recibo", "Revisar el PR de Víctor", "Llamar al banco"].map(byTitle);

// Two tasks at the same hour: kept, and said
const clash = await tool(key1, "agregar_tareas", { request_id: randomUUID(), items: [{ title: "Reunión", day: tomorrow, start_time: "15:30" }] });
check(clash.isError === false && clash.structuredContent.changed.length === 1, "a taken hour is kept");
check(clash.structuredContent.warnings.some((w) => w.includes("se cruza con \"Llamar al banco\"")), "and the warning names the other one");

// The week
const week = await tool(key1, "listar_tareas", { view: "semana", day: tomorrow });
check(week.isError === false && week.structuredContent.days.length === 7 && week.structuredContent.days.some((d) => d.tasks.some((t) => t.title === "Llamar al banco")), "semana brings the seven days with their tasks");

// Search, plan, complete
const found = await tool(key1, "listar_tareas", { text: "victor" });
check(found.structuredContent.total === 1 && found.structuredContent.items[0].id === pr.id, "search finds by text without accents");
const plan = await tool(key1, "planificar_dia", { request_id: randomUUID(), day: tomorrow, expected_today: today, task_ids: [pr.id, recibo.id] });
check(plan.isError === false && plan.structuredContent.code === "DAY_PLANNED", "planificar_dia confirms tomorrow");
const swap = await tool(key1, "organizar_tareas", { request_id: randomUUID(), changes: [{ action: "reemplazar", id: recibo.id, new_id: banco.id }] });
check(swap.structuredContent.changed.some((t) => t.id === banco.id && t.position === 2), "reemplazar keeps the position");
const done = await tool(key1, "completar_tarea", { request_id: randomUUID(), id: pr.id });
check(done.structuredContent.changed.some((t) => t.id === banco.id && t.position === 1), "completing moves the next one up");
const old = await tool(key1, "planificar_dia", { request_id: randomUUID(), day: "2000-01-01", expected_today: today, task_ids: [banco.id] });
check(old.structuredContent.code === "DATE_CHANGED", "a past date gives DATE_CHANGED");

// Two accounts, alternating
const other = await tool(key2, "listar_tareas", { text: "banco" });
check(other.structuredContent.total === 0, "the second account sees none of the first one's tasks");
const steal = await tool(key2, "completar_tarea", { request_id: randomUUID(), id: banco.id });
check(steal.structuredContent.code === "NOT_FOUND", "the second account cannot touch them");
const mine = await tool(key1, "listar_tareas", { text: "banco" });
check(mine.structuredContent.total === 1, "and the first account still sees its own");

const racha = await tool(key1, "ver_racha", {});
check(racha.isError === false && typeof racha.structuredContent.streak === "number", "ver_racha answers");

// Partner by invitation
const inv = await tool(key1, "companero_racha", { action: "invitar" });
check(inv.isError === false && /^[A-Z2-9]{4}-[A-Z2-9]{4}$/.test(inv.structuredContent.invite_code), "invitar gives a code");
const own = await tool(key1, "companero_racha", { action: "aceptar", code: inv.structuredContent.invite_code });
check(own.structuredContent.code === "OWN_CODE", "nobody accepts their own code");
const bad = await tool(key2, "companero_racha", { action: "aceptar", code: "AAAA-AAAA" });
check(bad.isError === true && bad.structuredContent.code === "INVALID_CODE", "a wrong code is refused");
const join = await tool(key2, "companero_racha", { action: "aceptar", code: inv.structuredContent.invite_code.toLowerCase() });
check(join.structuredContent.code === "PARTNER_JOINED", "aceptar makes the pair");
const both = await tool(key1, "ver_racha", {});
check(both.structuredContent.has_partner === true && !JSON.stringify(both.structuredContent).includes("Llamar al banco"),
  "ver_racha shows the partner and no tasks");
const leave = await tool(key2, "companero_racha", { action: "salir", request_id: randomUUID() });
check(leave.structuredContent.code === "PARTNER_LEFT", "salir ends it");
const noRid = await tool(key2, "companero_racha", { action: "salir" });
check(noRid.structuredContent.code === "INVALID_INPUT", "salir without request_id is refused");

console.log(failures ? `${failures} failed` : "all ok");
process.exit(failures ? 1 : 0);
