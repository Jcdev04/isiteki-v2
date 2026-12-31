# Servicio de Isiteki

Aquí vive todo lo del proyecto de Supabase. Lo crea la spec 01.

| Carpeta | Qué va ahí |
|---|---|
| `migrations/` | Las tablas, las reglas (funciones SQL) y RLS, en archivos SQL numerados por fecha |
| `tests/` | Las pruebas SQL de cada regla (pgTAP) |
| `functions/mcp/` | El conector de Claude: una función de Supabase en TypeScript que llama a las funciones SQL. No tiene reglas propias |
| `config.toml` | La configuración del proyecto. No lleva claves |

## Cómo está armado

- Las tablas están en `public`. Nadie escribe directo en ellas: la app y
  el conector solo pueden leer sus propias filas (RLS).
- Las reglas viven en el esquema privado `app` y reciben un `actor_id`.
  Nadie de fuera las puede ejecutar.
- Hay dos entradas:
  - `public.isiteki(op, args)`: la app. La persona sale de la sesión.
  - `public.isiteki_mcp(key, op, args)`: el conector. La persona sale solo
    de la clave `isk_…` verificada. Solo el servicio la puede ejecutar.
    Devuelve `null` si la clave falta, no vale o está revocada.
- Todo pasa por `app.run`, que bloquea la fila de la persona, repite la
  respuesta guardada si llega el mismo `request_id`, y deshace todo si
  algo se rechaza.

## Claves

Ninguna clave entra al repositorio: ni la del proyecto, ni la de
servicio, ni las claves `isk_…` del conector. Las del proyecto se guardan
en Supabase (`supabase secrets set`). La clave `isk_…` de cada persona se
crea con `select app.issue_key('<id de la persona>')`, se muestra una sola
vez en la terminal y en la base solo queda su huella (SHA-256).
`.gitignore` bloquea los archivos `.env`.

## Cuentas

El registro está cerrado: las cuentas se crean a mano. Una cuenta nace con
las áreas Trabajo (la de trabajo) y Personal. Para cargar otras al
crearla (Jesús: Trabajo, Tindivo, Finanzas y Personal), se pasan en
`raw_app_meta_data.areas`.

## Pruebas

**Regla:** las pruebas usan personas ficticias y terminan con `ROLLBACK`.
Nunca se reinicia ni se borra en general una base con datos de uso diario.

En una PC con Docker, contra la base local (puertos 553xx, para no chocar
con otros proyectos):

```bash
supabase start
supabase test db          # pgTAP: archivos de tests/*.sql
```

La prueba de dos pedidos a la vez necesita dos conexiones de verdad. Usa
su propia persona ficticia y la borra al final. Solo en la base local:

```bash
docker exec -i supabase_db_isiteki-v2 psql -U supabase_admin -d postgres \
  -v ON_ERROR_STOP=1 < supabase/tests/concurrency/two_writers.psql
```

Otra prueba con conexión real: que ni la app ni el conector puedan usar el
reloj de prueba (`isiteki.fake_now`):

```bash
docker exec -i supabase_db_isiteki-v2 psql -U supabase_admin -d postgres \
  -v ON_ERROR_STOP=1 < supabase/tests/concurrency/fake_now_locked.psql
```

Sin Docker, en segundos (Deno, una base en memoria; no toca ninguna real):

```
deno run -A --node-modules-dir=none --no-lock tools/sql-tests.ts       # todos los tests/*.sql
deno run -A --node-modules-dir=none --no-lock tools/local-service.ts   # servicio para probar la app en el emulador
```

No reemplaza a `supabase test db`: roles y acceso son los mínimos, y las
pruebas con varias conexiones (`tests/concurrency`) siguen pidiendo Docker.

Otra forma sin Docker: `pg_prove` contra una base **solo de pruebas**, nunca la que
tiene datos reales, con los datos de conexión fuera del repositorio. Cada archivo ya termina con `ROLLBACK`.

## Lo que es solo local y nunca va a la nube

- `seed.sql` crea dos cuentas ficticias con una contraseña conocida. Solo
  corre con `supabase db reset --local`. **Nunca** se usa `--include-seed`
  ni `db reset --linked` contra un proyecto real.
- `config.toml` deja prendido el proveedor de correo para esas cuentas.
  **Nunca** se corre `supabase config push` con este archivo tal cual.
  En la nube no se usa un bloque `[remotes.<nombre>]`: la configuración se
  hizo con la API de Supabase (ver "El proyecto en la nube" abajo).
- La app real no trae la entrada con cuentas de prueba: ese código vive en
  `android/app/src/debug/` y no se compila en la versión de publicación.

### Paso obligatorio antes de subir a la nube

Estos cuatro pasos ya se hicieron con el proyecto de la nube (ver abajo).
Para cualquier proyecto nuevo, antes de subir nada:

1. Poner la configuración de la nube aparte (`[remotes.<nombre>]`), con el
   correo y contraseña apagados. Solo Google.
2. Subir las migraciones sin `seed.sql`.
3. Comprobar en la nube, antes de usarla: que no existen las cuentas
   `@isiteki.local` y que entrar con correo y contraseña da error.
4. Anotar esa comprobación en `pruebas/REGISTRO.md`.

Sin estos cuatro pasos no se ponen datos reales.

## El proyecto en la nube (desde el 21 dic)

Un proyecto en us-east-1, plan gratis (cuál: `supabase/.temp/project-ref`,
que deja `supabase link` y no se sube), en una cuenta
de Supabase aparte de la de Tindivo. Los cuatro pasos de arriba se
hicieron así:

1. La entrada se configuró con la API de administración de Supabase, no
   con `config push`: nuevas cuentas apagadas, correo y contraseña
   apagados, anónimas y teléfono apagados. Por eso no hay bloque
   `[remotes]` en `config.toml`, y **`supabase config push` sigue
   prohibido**.
2. `supabase db push` subió las migraciones, sin `seed.sql`. Al 31 de
   diciembre de 2026 están en la nube las 19 que hay en `migrations/`
   (`pruebas/REGISTRO.md`, "En la nube").
3. y 4. Comprobado y anotado en `pruebas/REGISTRO.md` ("En la nube").

El token de acceso de Supabase vive fuera del repositorio, en
`%USERPROFILE%\.isiteki\supabase-token.txt`, y se pasa a cada orden como
`SUPABASE_ACCESS_TOKEN`. No se usa `supabase login`: cambiaría la cuenta
de Supabase de toda la PC, también para Tindivo.

```powershell
$env:SUPABASE_ACCESS_TOKEN = (Get-Content $HOME\.isiteki\supabase-token.txt -Raw).Trim()
supabase db push                                   # migraciones nuevas, nunca --include-seed
supabase functions deploy mcp --no-verify-jwt      # el conector
```

**Mientras no esté Google (decisión de Jesús, 21 dic):** la entrada con
correo y contraseña está prendida en la nube, con las cuentas nuevas
apagadas: solo entra una cuenta creada a mano. La cuenta de Jesús tiene
contraseña, guardada en `%USERPROFILE%\.isiteki\isiteki-password.txt`. La
app de publicación muestra el formulario solo si `local.properties` dice
`release.passwordSignIn=true`. Cuando Google funcione: apagar el correo
en la nube (`external_email_enabled = false`), quitar esa línea y volver
a armar la app.

La cuenta de Jesús se creó a mano, con sus cuatro áreas.
Su clave del conector la genera él, en su propia terminal:
`node tools/new-key.mjs <su correo>`. Se ve una sola vez y anula la
anterior.
