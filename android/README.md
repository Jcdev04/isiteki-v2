# App Android de Isiteki

La app no tiene reglas propias. Cada acción es una llamada a
`isiteki(op, args)` del servicio, las mismas reglas que usa Claude.

## Qué necesita

- Java 17 o más nuevo y el SDK de Android (plataforma 37).
- El servicio local andando: `supabase start` en la raíz del repositorio.

## Configuración que no se sube

`android/local.properties` no entra al repositorio. Lleva:

```
sdk.dir=<carpeta del SDK de Android>
supabase.url=http://127.0.0.1:55321
supabase.anonKey=<la clave anon que muestra `supabase status`>
google.webClientId=
```

`google.webClientId` vacío esconde el botón de Google. Se llena cuando
exista el proyecto de Google.

La versión de publicación (release) lee las mismas claves con prefijo
`release.`: `release.supabase.url` y `release.supabase.anonKey` (la nube),
y para firmar `release.storeFile`, `release.storePassword` y
`release.keyAlias` (si falta, usa `isiteki`). Mientras no esté Google,
`release.passwordSignIn=true` muestra el formulario de correo y
contraseña. Ver la sección "Mientras no esté Google" en
[`supabase/README.md`](../supabase/README.md). No se escriben aquí los
valores.

## Compilar y probar en local

```
cd android
./gradlew :app:assembleDebug
adb reverse tcp:55321 tcp:55321     # el dispositivo llega a la PC por el cable
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

`adb reverse` sirve igual en el emulador y en un teléfono o tablet por
cable. Hay que repetirlo cada vez que se reconecta el dispositivo. Con dos
dispositivos conectados, cada comando lleva `-s <id>`.

La versión de pruebas (debug) trae un inicio de sesión con las cuentas
ficticias de `supabase/seed.sql`. Ese código vive en `app/src/debug/`. La
versión de publicación tiene su propio `DevSignIn.kt` en `app/src/release/`,
que solo muestra el formulario de correo y contraseña cuando
`release.passwordSignIn=true`; si no, solo queda Google.

Las pruebas unitarias están en `app/src/test/`.

## Archivos

Los archivos están en `app/src/main/java/app/isiteki/`.

| Archivo | Qué tiene |
|---|---|
| `Api.kt` | Sesión y llamadas al servicio |
| `Lists.kt` | Lo que cada pantalla toma de la única lista de tareas, y lo que envía una edición |
| `Store.kt` | La lista de tareas y los cambios al instante |
| `Queue.kt` | La cola de capturas sin conexión, y los errores del servicio |
| `Kit.kt` | Colores, letra, íconos y piezas del diseño (`docs/04-diseno.md`) |
| `MainActivity.kt` | Pestañas (Hoy, Inbox, Semana, Racha), campo de captura, avisos y la pantalla de entrar |
| `Goal.kt` | Cómo va el día y los tres lugares donde la persona elige |
| `Calendar.kt` | Hoy en sus tres vistas, detrás de un solo ícono |
| `FocusRules.kt`, `Focusing.kt`, `FocusScreen.kt` | El enfoque: sus reglas, su aviso fijo y envío, y su pantalla |
| `Desk.kt` | El enfoque visible de lejos, en el modo mesa |
| `Alarm.kt` | La alarma diaria de planificar: sus reglas |
| `Morning.kt` | La alarma para empezar el día (spec 20): cuándo suena, cuándo calla y qué dice |
| `Lit.kt` | Prende la pantalla si el teléfono no dejó abrir la alarma, y lo recuerda |
| `TaskAlarm.kt` | La alarma de cada tarea con hora: sus reglas |
| `Nudge.kt` | Los avisos suaves de la racha |
| `Setup.kt` | Los permisos que las alarmas necesitan, pedidos en una sola hoja (también los propios de Xiaomi) |
| `Areas.kt` | Las áreas: el límite de seis y los nombres que no se pueden usar |
| `Phrases.kt` | Las frases y cuándo salen |
| `Capture.kt` | Anotar desde fuera: atajo, ajustes rápidos y "Compartir" |
| `Tones.kt` | Los sonidos y sus canales |
| `QuickAdd.kt`, `QuickParse.kt` | Escribir una tarea en una línea, y sus botones |
| `Screens.kt` | Las pantallas de Hoy, Inbox, Semana, Un día, Racha y Perfil |
| `Sheets.kt` | La hoja de una tarea, eliminadas, códigos y confirmaciones |
| `Google.kt` | "Continuar con Google" (sin probar: falta el proyecto de Google) |
| `DevSignIn.kt` | Entrar con cuentas de prueba (debug) o con correo y contraseña (release) |

La letra es Plus Jakarta Sans, con licencia SIL Open Font
(`licenses/PlusJakartaSans-OFL.txt`).
