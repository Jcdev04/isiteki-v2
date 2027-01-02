// The five conversations of spec 16, each held by a new Claude against the
// LOCAL service, with fictitious tasks. It is read by a person: what Claude
// answers is not the same twice. Only reading is allowed, so it also shows
// that Claude proposes before saving. It uses your Claude Code account.
//   node tools/conversations-check.mjs <local connector url> <file with a throwaway key> [model]
import { readFileSync, writeFileSync, mkdtempSync, rmSync } from "node:fs";
import { randomUUID } from "node:crypto";
import { spawn } from "node:child_process";
import { tmpdir } from "node:os";
import { join } from "node:path";
import { Client } from "@modelcontextprotocol/sdk/client/index.js";
import { StreamableHTTPClientTransport } from "@modelcontextprotocol/sdk/client/streamableHttp.js";

const [url, keyFile, model = "haiku"] = process.argv.slice(2);
if (!/^http:\/\/(127\.0\.0\.1|localhost):/.test(url ?? "")) throw new Error("Only a local service: this leaves fictitious tasks in it.");
const headers = { Authorization: `Bearer ${readFileSync(keyFile, "utf8").trim()}` };

const client = new Client({ name: "isiteki-conversations", version: "0" });
await client.connect(new StreamableHTTPClientTransport(new URL(url), { requestInit: { headers } }));
const call = async (name, args) => (await client.callTool({ name, arguments: args })).structuredContent;
const write = (name, args) => call(name, { request_id: randomUUID(), ...args });

const s = await call("listar_tareas", {});
const { areas } = await call("listar_tareas", { view: "areas" });
const area = (n) => areas.find((a) => a.name === n)?.id;
await write("guardar_perfil", { context: "Este mes: 1) entregar el bot del trabajo, 2) que Tindivo funcione sin mí. Trabajo de 9 a 6 de lunes a viernes. Domingo es para mi familia. Quiero dejar de abrir ideas nuevas antes de terminar las que tengo." });
await write("agregar_tareas", { items: [
  { title: "Entregar el bot el viernes" }, { title: "Tindivo Empleos" }, { title: "Cuando espero a la IA termino en redes" },
  { title: "Pagar la luz" }, { title: "pagar luz" }, { title: "Llamar al contador", area_id: area("Finanzas") },
  { title: "Probar el bot con casos reales", area_id: area("Trabajo"), day: s.today, priority: 1, duration_min: 45 },
  { title: "Responder a los restaurantes", area_id: area("Tindivo"), day: s.today, priority: 2, duration_min: 30 },
  { title: "Entrenar", area_id: area("Personal"), day: s.tomorrow, start_time: "07:00" },
] });
// Something chosen, something done.
const today = (await call("listar_tareas", { view: "ahora" })).tasks.filter((t) => /bot|restaurantes/.test(t.title)).map((t) => t.id);
await write("planificar_dia", { day: s.today, expected_today: s.today, task_ids: today });
await write("completar_tarea", { id: today[1] });
await client.close();

const dir = mkdtempSync(join(tmpdir(), "isiteki-"));
const config = join(dir, "mcp.json");
writeFileSync(config, JSON.stringify({ mcpServers: { isiteki: { type: "http", url, headers } } }));
const asks = ["Organiza mi Inbox", "Planifiquemos mi semana", "¿Qué hago ahora? Tengo una hora", "Preparemos mañana", "Revisemos cómo voy"];
const ask = (text) => new Promise((done) => {
  const p = spawn("claude", ["-p", "--model", model, "--strict-mcp-config", "--mcp-config", config, "--allowedTools", "mcp__isiteki__listar_tareas,mcp__isiteki__ver_racha",
    "--output-format", "stream-json", "--verbose"], { cwd: dir });
  let out = "";
  p.stdout.on("data", (d) => out += d); p.stderr.on("data", (d) => out += d);
  p.stdin.end(text);
  p.on("close", () => {
    const lines = out.split("\n").flatMap((l) => { try { return [JSON.parse(l)]; } catch { return []; } });
    const used = lines.filter((l) => l.type === "assistant").flatMap((l) => l.message.content).filter((c) => c.type === "tool_use").map((c) => `${c.name.replace("mcp__isiteki__", "")} ${JSON.stringify(c.input).slice(0, 140)}`);
    done(`\n######## ${text}\n${used.map((u) => "  > " + u).join("\n")}\n\n${lines.find((l) => l.type === "result")?.result ?? out.slice(-800)}`);
  });
});
for (const r of await Promise.all(asks.map(ask))) console.log(r);
rmSync(dir, { recursive: true, force: true });
