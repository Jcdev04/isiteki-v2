// The SQL tests without Docker: every file of supabase/tests on a throwaway base.
//   deno run -A --node-modules-dir=none --no-lock tools/sql-tests.ts [part of a file name]
import { db, list, read } from "./local-base.ts";

let good = 0, bad = 0;
for (const f of list("tests").filter((n) => n.includes(Deno.args[0] ?? ""))) {
  const sql = read(`tests/${f}`).replace(/^\\ir (\S+)$/gm, (_, p) => read(`tests/${p}`));
  let ok = 0;
  const fails: string[] = [];
  try {
    for (const r of await db.exec(sql)) for (const row of r.rows) for (const v of Object.values(row as object)) {
      if (typeof v !== "string") continue;
      if (/^ok \d+/.test(v)) ok++;
      else if (/^not ok \d+/.test(v) || /^# Looks like/.test(v)) fails.push(v);
    }
  } catch (e) { fails.push(`STOPPED: ${(e as Error).message}`); }
  await db.exec("rollback; reset role; set search_path = public, extensions;").catch(() => {});
  good += ok; bad += fails.length;
  console.log(`${fails.length ? "FAIL" : "ok  "} ${f} ${ok}`);
  fails.forEach((x) => console.log("     " + x.replaceAll("\n", "\n     ")));
}
console.log(`${good} ok, ${bad} failing`);
Deno.exit(bad ? 1 : 0);
