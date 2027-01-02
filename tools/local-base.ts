// A throwaway Postgres in memory (PGlite) with all the migrations. No Docker,
// no real base. Used by sql-tests.ts and local-service.ts. Roles and auth are
// the bare minimum, so it does not replace `supabase test db`.
import { PGlite } from "npm:@electric-sql/pglite@0.6.4";
import { btree_gist } from "npm:@electric-sql/pglite@0.6.4/contrib/btree_gist";
import { pgcrypto } from "npm:@electric-sql/pglite@0.6.4/contrib/pgcrypto";
import { unaccent } from "npm:@electric-sql/pglite@0.6.4/contrib/unaccent";
import { pgtap } from "npm:@electric-sql/pglite-pgtap@0.1.4";

const root = new URL("../supabase/", import.meta.url);
export const list = (dir: string) => [...Deno.readDirSync(new URL(dir, root))].map((f) => f.name).filter((n) => n.endsWith(".sql")).sort();
export const read = (path: string) => Deno.readTextFileSync(new URL(path, root)).replaceAll("\r\n", "\n");

export const db = await PGlite.create({ extensions: { btree_gist, pgcrypto, unaccent, pgtap } });
await db.exec(`
  create role anon; create role authenticated; create role service_role bypassrls;
  create schema extensions; create schema auth;
  grant usage on schema extensions, auth, public to anon, authenticated, service_role;
  create table auth.users (id uuid primary key, instance_id uuid, aud text, role text, email text,
    raw_user_meta_data jsonb, raw_app_meta_data jsonb, created_at timestamptz default now());
  create function auth.uid() returns uuid language sql stable as $$
    select coalesce(nullif(current_setting('request.jwt.claim.sub', true), ''),
                    nullif(current_setting('request.jwt.claims', true), '')::jsonb ->> 'sub')::uuid $$;
  grant execute on function auth.uid() to anon, authenticated, service_role;
  create extension pgtap with schema extensions;
  set search_path = public, extensions;`);
for (const m of list("migrations")) {
  try { await db.exec(read(`migrations/${m}`)); } catch (e) { console.log(`MIGRATION ${m}: ${(e as Error).message}`); Deno.exit(1); }
}
