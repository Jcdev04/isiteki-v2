// A new connector key (isk_...) for a real account, shown ONCE in this terminal.
// Run it yourself, in your own terminal window, never through a chat:
//   node tools/new-key.mjs <email>
// It reads the Supabase access token from %USERPROFILE%\.isiteki\supabase-token.txt
// and the project from supabase/.temp/project-ref (left by `supabase link`).
// The new key replaces the previous ones, like "Crear mi clave" in the app.
import fs from "node:fs";
import os from "node:os";
import path from "node:path";

// Errors set the exit code and return: process.exit() trips a libuv assertion on Windows.
function fail(msg) { console.error(msg); process.exitCode = 1; }

await main();

async function main() {
  const email = process.argv[2];
  if (!email) return fail("Uso: node tools/new-key.mjs <correo>");
  const here = path.dirname(new URL(import.meta.url).pathname.replace(/^\/([A-Za-z]:)/, "$1"));
  const ref = fs.readFileSync(path.join(here, "../supabase/.temp/project-ref"), "utf8").trim();
  const token = fs.readFileSync(path.join(os.homedir(), ".isiteki/supabase-token.txt"), "utf8").trim();

  async function sql(query) {
    const res = await fetch(`https://api.supabase.com/v1/projects/${ref}/database/query`, {
      method: "POST",
      headers: { Authorization: `Bearer ${token}`, "Content-Type": "application/json" },
      body: JSON.stringify({ query }),
    });
    if (!res.ok) { fail(`El servidor respondió ${res.status}. No se cambió nada.`); return null; }
    return res.json();
  }
  const quoted = "'" + email.replaceAll("'", "''") + "'";
  // One single statement: the old key goes only if the new one is made. `materialized` makes the revoking come first.
  const keys = await sql(`with old as materialized (select u.id, app.revoke_keys(u.id) as n from auth.users u where u.email = ${quoted})
    select app.issue_key(id) as k from old`);
  if (!keys) return;
  if (!keys.length) return fail("No hay ninguna cuenta con ese correo.");
  const [row] = keys;

  console.log("\nDirección del conector:");
  console.log(`  https://${ref}.supabase.co/functions/v1/mcp`);
  console.log("\nTu clave (se ve solo esta vez; la anterior, si había, ya no sirve):");
  console.log(`  ${row.k}\n`);
  console.log("En Claude: Configuración > Conectores > Agregar conector personalizado.");
  console.log('Inicio de sesión: "API key". Pega la clave sola. Enviar como: "Authorization: Bearer".\n');
}
