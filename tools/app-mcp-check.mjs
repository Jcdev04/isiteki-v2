// Checks that the app and the connector see the same things.
// It does what the app does (sign in, "Crear mi clave") and then uses that
// key the way Claude would. LOCAL ONLY: it signs in with a fictitious seed
// account and leaves tasks in it. The key is never printed.
//   node tools/app-mcp-check.mjs http://127.0.0.1:55321 <anon key>
import { randomUUID } from "node:crypto";

const [base, anon] = process.argv.slice(2);
let failed = 0;
const check = (ok, what) => { console.log(`${ok ? "ok  " : "FAIL"} ${what}`); if (!ok) failed++; };

const post = async (path, body, bearer) => {
  const r = await fetch(base + path, {
    method: "POST",
    headers: { apikey: anon, Authorization: `Bearer ${bearer ?? anon}`, "Content-Type": "application/json" },
    body: JSON.stringify(body),
  });
  return { status: r.status, body: await r.json().catch(() => null) };
};
// The app's way in.
const app = (token, op, args = {}) => post("/rest/v1/rpc/isiteki", { op, args }, token).then((r) => r.body);
// Claude's way in.
const mcp = async (key, name, args) => {
  const r = await fetch(`${base}/functions/v1/mcp`, {
    method: "POST",
    headers: { Authorization: `Bearer ${key}`, "Content-Type": "application/json", Accept: "application/json, text/event-stream" },
    body: JSON.stringify({ jsonrpc: "2.0", id: 1, method: "tools/call", params: { name, arguments: args } }),
  });
  return { status: r.status, result: (await r.json().catch(() => null))?.result };
};

const session = await post("/auth/v1/token?grant_type=password", { email: "jesus@isiteki.local", password: "isiteki-local" });
const token = session.body?.access_token;
check(session.status === 200 && !!token, "the app signs in");

const key1 = (await post("/rest/v1/rpc/isiteki_new_key", {}, token)).body;
check(/^isk_[0-9a-f]{64}$/.test(key1 ?? ""), "the app creates a key (Crear mi clave)");

// Claude adds a task; the app sees it in the Inbox.
const title = `Desde Claude ${randomUUID().slice(0, 8)}`;
const added = await mcp(key1, "agregar_tareas", { request_id: randomUUID(), items: [{ title }] });
check(added.status === 200 && added.result?.isError === false, "Claude adds a task with that key");
const id = added.result?.structuredContent?.changed?.[0]?.id;
const inbox = await app(token, "inbox", { limit: 50 });
check(inbox.items?.some((t) => t.id === id && t.title === title), "the app sees it in the Inbox");

// The app moves it to tomorrow and completes it; Claude sees both.
const moved = await app(token, "organize", { request_id: randomUUID(), changes: [{ action: "mover", id, place: "day", day: inbox.tomorrow }] });
check(moved.ok === true, "the app notes it for tomorrow");
const seen = await mcp(key1, "listar_tareas", { view: "dia", day: inbox.tomorrow });
check(seen.result?.structuredContent?.tasks?.some((t) => t.id === id), "Claude sees it on that day");
const done = await app(token, "complete", { request_id: randomUUID(), id, done: true });
check(done.ok === true, "the app marks it done");
const found = await mcp(key1, "listar_tareas", { id });
check(JSON.stringify(found.result?.structuredContent ?? {}).includes('"done":true'), "Claude sees it done");

// Both see the same streak.
const s1 = (await app(token, "streak")).streak;
const s2 = (await mcp(key1, "ver_racha", {})).result?.structuredContent?.streak;
check(typeof s1 === "number" && s1 === s2, `same streak on both sides (${s1})`);

// A new key from the app stops the old one. The last key is thrown away here.
await post("/rest/v1/rpc/isiteki_new_key", {}, token);
check((await mcp(key1, "ver_racha", {})).status === 401, "creating another key stops the previous one (401)");

console.log(failed ? `${failed} failed` : "all ok");
process.exitCode = failed ? 1 : 0;
