// Mide home en PGlite. Solo compara: no son los ms de la nube.
import { db } from "../../tools/local-base.ts";
const T0 = performance.now();
const ANA = "00000000-0000-0000-0000-00000000000a", BETO = "00000000-0000-0000-0000-00000000000b";
const x = (s: string) => db.exec(s);
const gz = async (s: string) => new Uint8Array(await new Response(new Blob([s]).stream().pipeThrough(new CompressionStream("gzip"))).arrayBuffer()).length;
await x(`insert into auth.users (id, aud, role, email, raw_user_meta_data) values
 ('${ANA}','authenticated','authenticated','ana@test.invalid','{"name":"Ana"}'),('${BETO}','authenticated','authenticated','beto@test.invalid','{"name":"Beto"}');
 update public.profiles set created_at='2025-01-01'; select set_config('isiteki.fake_now','2026-12-21 10:00:00',false);`);
async function seed(pend: number, year: boolean) {
  await x(`truncate public.tasks, public.day_plans, public.focus_sessions, public.duos cascade;
  insert into public.tasks(user_id,title,area_id,place,day,start_time,duration_min,rings,priority)
  select '${ANA}', (array['Llamar al banco por la tarjeta','Comprar regalo','Preparar la reunión del jueves','Pagar la luz','Revisar el contrato del local'])[1+i%5]||' '||i,
   (select id from public.areas a where a.user_id='${ANA}' order by position offset i%3 limit 1),
   case when i%2=0 then 'inbox' else 'day' end, case when i%2=1 then date '2026-12-19'+(i/2)%10 end,
   case when i%6=1 then time '08:00'+make_interval(mins=>(i%40)*15) end, case when i%6=1 then 30 end, case when i%6=1 then true end, 1+i%4
  from generate_series(1,${pend}) i;`);
  if (year) await x(`
  insert into public.tasks(user_id,title,place,day,completed_at,priority) select '${ANA}','Hecha '||i,'day',d,(d+time '17:00') at time zone 'America/Lima',4
   from (select i, date '2026-12-21'-(i/3) d from generate_series(0,1094) i) q;
  insert into public.day_plans select u::uuid, d::date, (d::date - interval '3 hours') at time zone 'America/Lima', false
   from unnest(array['${ANA}','${BETO}']) u, generate_series(date '2025-12-23', date '2026-12-22', interval '1 day') d;
  insert into public.duos(user_a,user_b,starts_on) values('${ANA}','${BETO}','2025-12-23');
  insert into public.focus_sessions(id,user_id,started_at,phase,round,phase_min,work_min,rest_min,left_sec,worked_sec,revision,ended_at)
   select gen_random_uuid(),'${ANA}',t,'ready',1,25,25,5,0,1500,3,t+interval '25 min' from (select (date '2026-12-21'-(i/4)+time '08:00'+make_interval(hours=>i%4)) at time zone 'America/Lima' t from generate_series(0,1459) i) q;`);
  await x("analyze;");
}
async function ms(sql: string, n = 7) {
  await db.query(sql); const a: number[] = [];
  for (let i = 0; i < n; i++) { const t = performance.now(); await db.query(sql); a.push(performance.now() - t); }
  return +a.sort((p, q) => p - q)[n >> 1].toFixed(1);
}
const parts: Record<string, string> = {
  home: `select app.run('${ANA}','home','{}')`, summary: `select app.op_summary('${ANA}','{}')`, streak: `select app.op_streak('${ANA}','{}')`,
  tasks: `select coalesce(jsonb_agg(app.task_json(t) order by t.created_at,t.id),'[]') from public.tasks t where t.user_id='${ANA}' and t.deleted_at is null and (t.completed_at is null or (t.place='day' and t.day=app.local_now('${ANA}')::date))`,
  alarms: `select app.op_alarms('${ANA}')`, focus: `select app.focus_seconds('${ANA}','2026-12-21','2026-12-21')`, week: `select app.op_week('${ANA}','{}')`,
};
async function report(name: string, n = 7) {
  const r: Record<string, unknown> = { caso: name };
  for (const [k, s] of Object.entries(parts)) r[k] = await ms(s, n);
  const h = (await db.query(parts.home)).rows[0] as Record<string, any>; const o = Object.values(h)[0] as any; const s = JSON.stringify(o);
  r.KB = +(s.length / 1024).toFixed(1); r.gzKB = +((await gz(s)) / 1024).toFixed(1);
  const kb = (v: unknown) => +(new TextEncoder().encode(JSON.stringify(v)).length / 1024).toFixed(1);
  r.kb_tasks = kb(o.tasks); r.kb_week = kb(o.week); r.kb_alarms = kb(o.alarms); r.kb_summary = kb(o.summary);
  console.log(JSON.stringify(r)); return o;
}
export { x, db, seed, ms, report, parts, ANA, BETO };
if (import.meta.main) {
  for (const [p, y] of [[20, false], [200, false], [1000, false], [20, true], [200, true]] as [number, boolean][]) { await seed(p, y); await report(`${p} pendientes${y ? " + 1 año" : ""}`, p > 500 ? 3 : 5); }
  console.log("capture ms", await ms(`select app.run('${ANA}','capture',jsonb_build_object('request_id',gen_random_uuid()::text,'items','[{"title":"Hola"}]'::jsonb))`, 5));
  console.log("total s", ((performance.now() - T0) / 1000).toFixed(1));
  Deno.exit(0);
}
