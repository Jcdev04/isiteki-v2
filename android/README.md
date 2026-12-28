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

La versión de pruebas (debug) trae dos botones para entrar con las cuentas
ficticias de `supabase/seed.sql`. Ese código vive en `app/src/debug/` y no
se compila en la versión real, donde solo se entra con Google.

## Archivos

| Archivo | Qué tiene |
|---|---|
| `Api.kt` | Sesión y llamadas al servicio |
| `Lists.kt` | Lo que cada pantalla toma de la única lista de tareas, y lo que envía una edición |
| `Store.kt` | La lista de tareas, los cambios al instante, la cola de capturas y la confirmación pendiente |
| `Kit.kt` | Colores, letra, íconos y piezas del diseño (`docs/04-diseno.md`) |
| `MainActivity.kt` | Pestañas, campo de captura, avisos y la pantalla de entrar |
| `FocusRules.kt`, `Focusing.kt`, `FocusScreen.kt` | El enfoque: sus reglas, su aviso fijo y envío, y su pantalla |
| `Phrases.kt` | Las frases y cuándo salen |
| `Capture.kt` | Anotar desde fuera: atajo, ajustes rápidos y "Compartir" |
| `Tones.kt` | Los sonidos y sus canales |
| `QuickAdd.kt`, `QuickParse.kt` | Escribir una tarea en una línea, y sus cinco botones |
| `Screens.kt` | Hoy, Inbox, Semana, Un día, Racha y Perfil |
| `Sheets.kt` | La hoja de una tarea, eliminadas, códigos y confirmaciones |
| `Google.kt` | "Continuar con Google" (sin probar: falta el proyecto de Google) |

La letra es Plus Jakarta Sans, con licencia SIL Open Font
(`licenses/PlusJakartaSans-OFL.txt`).
