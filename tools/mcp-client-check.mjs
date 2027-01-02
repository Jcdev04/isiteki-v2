// Checks the connector with the OFFICIAL MCP client, which validates every
// answer against the tool's output schema (a plain fetch does not).
// It discovers the tools and runs each one once.
// Usage: node tools/mcp-client-check.mjs <url> <file with a throwaway key>
import { readFileSync } from "node:fs";
import { randomUUID } from "node:crypto";
import { Client } from "@modelcontextprotocol/sdk/client/index.js";
import { StreamableHTTPClientTransport } from "@modelcontextprotocol/sdk/client/streamableHttp.js";

const [url, keyFile] = process.argv.slice(2);
const key = readFileSync(keyFile, "utf8").trim();
let failures = 0;
const check = (ok, what) => { console.log(`${ok ? "ok  " : "FAIL"} ${what}`); if (!ok) failures++; };

const client = new Client({ name: "isiteki-check", version: "0" });
await client.connect(new StreamableHTTPClientTransport(new URL(url), {
  requestInit: { headers: { Authorization: `Bearer ${key}` } },
}));


const { tools } = await client.listTools();
check(tools.length === 12, `discovers 12 tools (${tools.map((t) => t.name).join(", ")})`);

// Each call throws if the answer does not match the declared output schema.
async function run(name, args) {
  try {
    const r = await client.callTool({ name, arguments: args });
    check(r.structuredContent?.ok !== undefined, `${name}: ${r.structuredContent?.code ?? "read"} accepted by the client`);
    return r.structuredContent;
  } catch (e) {
    check(false, `${name}: client rejected the answer (${e.message})`);
    return {};
  }
}

const summary = await run("listar_tareas", { view: "resumen" });
const added = await run("agregar_tareas", { request_id: randomUUID(), items: [{ title: "Prueba A" }, { title: "Prueba B" }, { title: "Prueba C" }] });
const [a, b, c] = added.changed ?? [];
await run("listar_tareas", { view: "candidatas", day: summary.tomorrow });
await run("planificar_dia", { request_id: randomUUID(), day: summary.tomorrow, expected_today: summary.today, task_ids: [a?.id, b?.id, c?.id] });
await run("organizar_tareas", { request_id: randomUUID(), changes: [{ action: "mover", id: a?.id, start_time: "09:00" }] });
await run("completar_tarea", { request_id: randomUUID(), id: b?.id });
await run("ver_racha", {});

// Spec 16: the five conversations.
const { prompts } = await client.listPrompts();
check(prompts.length === 5, `offers 5 conversations (${prompts.map((p) => p.title).join(", ")})`);
for (const p of prompts) {
  const { messages } = await client.getPrompt({ name: p.name });
  check(messages.length === 1 && messages[0].content.text.length > 80, `${p.name}: has its words`);
}
const good = (r, code) => check(r.ok === true && (!code || r.code === code), `  and it did it (${r.code ?? "read"})`);
good(await run("guardar_perfil", { request_id: randomUUID(), context: "Primero Tindivo." }), "PROFILE_SAVED");
check((await run("listar_tareas", {})).context === "Primero Tindivo.", "a new chat begins with the context");
const started = await run("enfoque", { request_id: randomUUID(), action: "empezar", task_id: a?.id, minutes: 40 });
good(started, "FOCUS_STARTED");
const now = await run("listar_tareas", { view: "ahora" });
check(/^\d\d:\d\d$/.test(now.now) && now.focus_session?.title === "Prueba A", "\"ahora\" says the hour and the open focus");
good(await run("enfoque", { request_id: randomUUID(), action: "terminar" }), "FOCUS_ENDED");
const review = await run("listar_tareas", { view: "revision" });
check(Array.isArray(review.days) && Array.isArray(review.finished) && Array.isArray(review.stuck), "\"revision\" brings the days, what was finished and what is stuck");
check(Array.isArray((await run("listar_tareas", { view: "dia", day: summary.today, finished: true })).finished), "a day brings what was finished");
const made = await run("guardar_area", { request_id: randomUUID(), name: "Área de prueba", color: "teal", icon: "book" });
good(made, "AREA_SAVED");
const area = made.areas?.find((x) => x.name === "Área de prueba");
good(await run("guardar_area", { request_id: randomUUID(), id: area?.id, name: "Otra de prueba" }), "AREA_SAVED");
good(await run("guardar_area", { request_id: randomUUID(), id: area?.id, delete: true }), "AREA_SAVED");
const habit = await run("guardar_habito", { request_id: randomUUID(), name: "De prueba", goal: "Un minuto", icon: "🎸" });
good(habit, "HABIT_SAVED");
good(await run("marcar_habito", { request_id: randomUUID(), id: habit?.id, mark: "parte" }), "HABIT_MARKED");
good(await run("guardar_habito", { request_id: randomUUID(), id: habit?.id, archived: true }), "HABIT_SAVED");
await run("companero_racha", { action: "invitar" });
// A business rejection must also pass the schema (isError: true).
await run("completar_tarea", { request_id: randomUUID(), id: randomUUID() });
// Unknown fields are refused instead of ignored.
try {
  const r = await client.callTool({ name: "agregar_tareas", arguments: { request_id: randomUUID(), items: [{ title: "X", fecha: "2026-12-24" }] } });
  check(r.isError === true, "an unknown field (fecha) is refused, not ignored");
} catch (e) { check(/fecha/.test(e.message), "an unknown field (fecha) is refused, not ignored"); }   // any other failure is a failure

await client.close();
console.log(failures ? `${failures} failed` : "all ok");
process.exit(failures ? 1 : 0);
