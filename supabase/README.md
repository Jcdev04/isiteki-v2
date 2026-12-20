# Servicio de Isiteki

Aquí vive todo lo del proyecto de Supabase. Lo crea la spec 01.

| Carpeta | Qué va ahí |
|---|---|
| `migrations/` | Las tablas, las reglas (funciones SQL) y RLS, en archivos SQL numerados por fecha |
| `tests/` | Las pruebas SQL de cada regla (pgTAP) |
| `functions/mcp/` | El conector de Claude: una función de Supabase en TypeScript que llama a las funciones SQL. No tiene reglas propias |
| `config.toml` | La configuración del proyecto. No lleva claves |

## Claves

Ninguna clave entra al repositorio: ni la del proyecto, ni la de
servicio, ni las claves `isk_…` del conector. Las del proyecto se guardan
en Supabase (`supabase secrets set`). La clave `isk_…` de cada persona se
muestra una sola vez en su terminal y en la base solo queda su huella.
`.gitignore` bloquea los archivos `.env`.

## Límite de esta Mac

No hay Docker, así que `supabase start` y `supabase test db` no corren
aquí. Las migraciones y las pruebas se corren contra el proyecto real.
