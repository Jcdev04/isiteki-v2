// Checks that a VALID key sent in the URL is refused (401).
// A key in a URL can end up in logs, so this runs apart from the other
// checks and ONLY with a throwaway key of a fictitious account:
//   1. create the account and its key (app.issue_key)
//   2. node tools/key-in-url-check.mjs <url> <file with that key>
//   3. revoke it right after: select app.revoke_keys('<id>')
// Never run it with a real person's key.
import { readFileSync } from "node:fs";

const [url, keyFile] = process.argv.slice(2);
const key = readFileSync(keyFile, "utf8").trim();

const withHeader = await fetch(url, {
  method: "POST",
  headers: { Authorization: `Bearer ${key}`, "Content-Type": "application/json", Accept: "application/json, text/event-stream" },
  body: JSON.stringify({ jsonrpc: "2.0", id: 1, method: "tools/list", params: {} }),
});
const inUrl = await fetch(`${url}?key=${encodeURIComponent(key)}`, { method: "POST", body: "{}" });

const ok = withHeader.status === 200 && inUrl.status === 401;
console.log(`${withHeader.status === 200 ? "ok  " : "FAIL"} the key works in the header (${withHeader.status})`);
console.log(`${inUrl.status === 401 ? "ok  " : "FAIL"} the same key in the URL is refused (${inUrl.status})`);
console.log("Now revoke this key.");
process.exitCode = ok ? 0 : 1;
