// The service on this computer without Docker, to try the app in the emulator:
// sign in with the fictitious accounts and call the real rules. Everything is
// in memory and is gone when it stops. Never for real data.
//   deno run -A --node-modules-dir=none --no-lock tools/local-service.ts
// It also answers the connector (supabase/functions/mcp), run apart with
// SUPABASE_URL=http://127.0.0.1:55399 and SUPABASE_SERVICE_ROLE_KEY=local-service.
// and in android/local.properties: supabase.url=http://10.0.2.2:55399
import { db } from "./local-base.ts";

const people = { "jesus@isiteki.local": "11111111-1111-4111-8111-111111111111", "julio@isiteki.local": "22222222-2222-4222-8222-222222222222" };
const areas = { areas: [
  { name: "Trabajo", color: "blue", icon: "briefcase", is_work: true }, { name: "Tindivo", color: "orange", icon: "rocket" },
  { name: "Finanzas", color: "green", icon: "coin" }, { name: "Personal", color: "purple", icon: "heart" }] };
for (const [email, id] of Object.entries(people)) {
  await db.query("insert into auth.users (id, email, raw_app_meta_data, raw_user_meta_data) values ($1, $2, $3, $4)",
    [id, email, email.startsWith("jesus") ? areas : {}, { name: email.startsWith("jesus") ? "Jesús" : "Julio" }]);
}
const json = (body: unknown, status = 200) => new Response(JSON.stringify(body), { status, headers: { "Content-Type": "application/json" } });
const session = (id: string, email: string) => json({ access_token: id, refresh_token: id, expires_in: 3600, user: { id, email } });

Deno.serve({ hostname: "127.0.0.1", port: 55399 }, async (req) => {
  const url = new URL(req.url);
  const body = await req.json().catch(() => ({}));
  if (url.pathname === "/auth/v1/token") {
    const known = Object.entries(people).find(([email, id]) => body.refresh_token === id || (body.email === email && body.password === "isiteki-local"));
    return known ? session(known[1], known[0]) : json({ error: "invalid_credentials" }, 400);
  }
  const who = req.headers.get("Authorization")?.replace("Bearer ", "") ?? "";
  if (who === "local-service" && url.pathname === "/rest/v1/rpc/isiteki_mcp") {
    try {
      const r = await db.transaction(async (tx) => {
        await tx.exec("set local role service_role");
        return (await tx.query<{ r: unknown }>("select public.isiteki_mcp($1, $2, $3) as r", [body.key, body.op, body.args ?? {}])).rows[0].r;
      });
      return json(r);
    } catch (e) { console.log("mcp", body.op, (e as Error).message); return json({ message: (e as Error).message }, 400); }
  }
  if (!Object.values(people).includes(who)) return json({}, 401);
  if (url.pathname === "/rest/v1/rpc/isiteki_new_key") {
    return json(await db.transaction(async (tx) => {
      await tx.query("select set_config('request.jwt.claim.sub', $1, true)", [who]);
      await tx.exec("set local role authenticated");
      return (await tx.query<{ r: unknown }>("select public.isiteki_new_key() as r")).rows[0].r;
    }));
  }
  if (url.pathname !== "/rest/v1/rpc/isiteki") return json({}, 404);
  try {
    const answer = await db.transaction(async (tx) => {
      await tx.query("select set_config('request.jwt.claim.sub', $1, true)", [who]);
      await tx.exec("set local role authenticated");
      return (await tx.query<{ r: unknown }>("select public.isiteki($1, $2) as r", [body.op, body.args ?? {}])).rows[0].r;
    });
    if (["capture", "organize", "complete", "plan_day", "focus"].includes(body.op)) console.log(body.op, JSON.stringify(body.args), "->", JSON.stringify(answer).slice(0, 400));
    else console.log("read", body.op);
    return json(answer);
  } catch (e) { console.log(body.op, (e as Error).message); return json({ message: (e as Error).message }, 400); }
});
