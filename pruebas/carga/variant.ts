// Prueba, solo en memoria, los cambios de servidor propuestos: ms, misma respuesta y suite SQL.
import { x, db, seed, report, ANA, BETO } from "./bench.ts";
import { list, read } from "../../tools/local-base.ts";
const def = async (f: string) => ((await db.query(`select pg_get_functiondef('app.${f}'::regproc) d`)).rows[0] as any).d as string;
const swap = async (f: string, a: string, b: string) => { const d = await def(f); if (!d.includes(a)) throw new Error("no está en " + f); await x(d.replaceAll(a, b)); };
const home = async () => JSON.stringify(((await db.query(`select app.run('${ANA}','home','{}') - 'server_time' h`)).rows[0] as any).h);
const count = async () => ((await db.query(`select app.streak_count('${ANA}') a, app.streak_count('${BETO}') b`)).rows[0]);
const oldDefs: string[] = [];
for (const f of ["streak_count", "op_home", "op_alarms", "focus_seconds"]) oldDefs.push(await def(f));
await seed(20, true);
const cases = [["sin huecos", ""], ["hueco hace 40 días", `delete from public.day_plans where user_id='${BETO}' and day='2026-11-11'`], ["tarde hace 10 días", `update public.day_plans set confirmed_at=confirmed_at+interval '5 hours' where user_id='${ANA}' and day='2026-12-11'`],
  ["mañana sin confirmar", `delete from public.day_plans where day='2026-12-22'`], ["hoy tampoco", `delete from public.day_plans where day='2026-12-21'`], ["sin compañero", `delete from public.duos`]];
const before: string[] = [], bh: string[] = [];
for (const [, s] of cases) { if (s) await x(s); before.push(JSON.stringify(await count())); bh.push(await home()); }
await seed(20, true); await report("antes 20 + 1 año", 5);
async function patch() {
  await x(`create or replace function app.streak_count(p_actor uuid) returns int language plpgsql stable set search_path = pg_catalog, public, app as $$
declare v_users uuid[]; v_first date; v_d date := app.local_now(p_actor)::date + 1;
begin
  select users, first_day into v_users, v_first from app.streak_scope(p_actor);
  if not app.all_fulfilled(v_users, v_d) then v_d := v_d - 1; end if;
  return (select count(*) from (
    select dp.day, row_number() over (order by dp.day desc) as n
      from public.day_plans dp join public.profiles p on p.id = dp.user_id
     where dp.user_id = any(v_users) and dp.day between v_first and v_d and dp.confirmed_at < (dp.day::timestamp at time zone p.timezone)
     group by dp.day having count(*) = cardinality(v_users)) x where x.day = v_d + 1 - x.n::int);
end $$;`);
  await swap("op_home", "t.day = app.local_now(p_actor)::date", "t.day = (select app.local_now(p_actor)::date)");
  await swap("op_alarms", "t.day >= app.local_now(p_actor)::date", "t.day >= (select app.local_now(p_actor)::date)");
}
await patch(); await report("streak + (select hoy)", 5);
await x(`create or replace function app.focus_seconds(p_actor uuid, p_from date, p_to date) returns int language sql stable set search_path = pg_catalog, public, app as $$
  select coalesce(sum(app.focus_worked(f, (select app.now_of(p_actor)))), 0)::int from public.focus_sessions f, public.profiles p
   where p.id = p_actor and f.user_id = p_actor and f.started_at >= p_from::timestamp at time zone p.timezone and f.started_at < (p_to + 1)::timestamp at time zone p.timezone $$;`);
const o = await report("+ enfoque por rango", 5);
let i = 0; for (const [n, s] of cases) { if (s) await x(s); console.log(n, before[i], JSON.stringify(await count()) === before[i]); i++; }
await seed(200, true); const h200 = await report("200 + 1 año, todo", 5);
const gz = async (s: string) => new Uint8Array(await new Response(new Blob([s]).stream().pipeThrough(new CompressionStream("gzip"))).arrayBuffer()).length;
for (const [n, h] of [["20", o], ["200", h200]] as any) { const c = structuredClone(h); c.week.days.forEach((d: any) => delete d.tasks); console.log(n, "sin tareas en week: KB", (JSON.stringify(c).length / 1024).toFixed(1), "gz", ((await gz(JSON.stringify(c))) / 1024).toFixed(1)); }
// La suite, con los cambios puestos.
await x(`delete from auth.users; select set_config('isiteki.fake_now','',false);`);
let ok = 0, bad = 0;
for (const f of list("tests")) {
  try { for (const r of await db.exec(read(`tests/${f}`).replace(/^\\ir (\S+)$/gm, (_, p) => read(`tests/${p}`)))) for (const row of r.rows) for (const v of Object.values(row as object)) { if (typeof v !== "string") continue; if (/^ok \d+/.test(v)) ok++; else if (/^not ok/.test(v)) { bad++; console.log(f, v.slice(0, 200)); } } } catch (e) { bad++; console.log(f, (e as Error).message); }
  await db.exec("rollback; reset role; set search_path = public, extensions;").catch(() => {});
}
console.log("suite con cambios:", ok, "ok,", bad, "mal"); Deno.exit(0);
