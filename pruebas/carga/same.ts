// ¿La respuesta de home es idéntica con los cambios? Mismos datos, cada caso en una transacción que se deshace.
import { x, db, seed, ANA, BETO } from "./bench.ts";
const src = Deno.readTextFileSync(new URL("./variant.ts", import.meta.url));
const streak = src.match(/create or replace function app\.streak_count[\s\S]*?end \$\$;/)![0], focus = src.match(/create or replace function app\.focus_seconds[\s\S]*? \$\$;/)![0];
const def = async (f: string) => ((await db.query(`select pg_get_functiondef('app.${f}'::regproc) d`)).rows[0] as any).d as string;
const now = "app.local_now(p_actor)::date", one = `(select ${now})`;
const homeSql = (await def("op_home")).replace(`t.day = ${now}`, `t.day = ${one}`), alarmSql = (await def("op_alarms")).replace(`t.day >= ${now}`, `t.day >= ${one}`);
if (!homeSql.includes(one) || !alarmSql.includes(one)) throw new Error("no se aplicó");
const home = async (u: string) => ((await db.query(`select (app.run('${u}','home','{}') - 'server_time')::text h`)).rows[0] as any).h as string;
await seed(20, true);
const del = (u: string, d: string) => `delete from public.day_plans where user_id='${u}' and day='${d}';`;
for (const [n, s] of [["sin huecos", ""], ["hueco 40 días", del(BETO, "2026-11-11")], ["confirmado tarde", `update public.day_plans set confirmed_at=confirmed_at+interval '5 hours' where user_id='${ANA}' and day='2026-12-11';`],
  ["mañana pendiente", del(ANA, "2026-12-22")], ["mañana y hoy no", del(ANA, "2026-12-22") + del(ANA, "2026-12-21")], ["sola", "delete from public.duos;"], ["sola con hueco", "delete from public.duos;" + del(ANA, "2026-12-01")],
  ["otra zona", `update public.profiles set timezone='Europe/Madrid' where id='${BETO}';`], ["enfoque cerca de medianoche", `update public.focus_sessions set started_at=started_at+interval '15 hours';`]]) {
  await x("begin;" + s); const a = [await home(ANA), await home(BETO)];
  await x(streak + focus + homeSql + ";" + alarmSql + ";"); const b = [await home(ANA), await home(BETO)];
  console.log(n, "racha", JSON.parse(a[0]).summary.streak.streak, a[0] === b[0] && a[1] === b[1] ? "IDÉNTICO" : "DISTINTO"); await x("rollback;");
}
Deno.exit(0);
