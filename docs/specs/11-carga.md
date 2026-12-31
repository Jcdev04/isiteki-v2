# Spec 11 · Tiempos de carga

**Estado:** Jesús dio el sí el 28 de diciembre. Hechos en la app los pasos 2, 3
y 5 (ver `pruebas/REGISTRO.md`). Faltan el 1 y el 4, que se miden en el teléfono
con la versión final. Los tres arreglos de la base están hechos
(`20261231000300_faster_home.sql`) y en la nube desde el 31 de diciembre. El paso 1 se
midió ese día en el celular de Jesús: abre en frío en unos 0,75 s y compilar no lo mejora.

**En corto:** la app ya pinta antes de preguntar a la red. Lo que se siente son dos cosas: **el arranque en frío** y **la primera apertura del día**. El servidor no es el problema hoy.

## 1. Qué se siente hoy y a qué apuntar

| Momento | Hoy | Espera a la red | Meta en el teléfono |
|---|---|---|---|
| Anotar desde fuera, app cerrada | 3,0 s recién instalada · 1,2 s compilada (emulador, versión debug) | No | ≤ 800 ms hasta poder escribir |
| Anotar desde fuera, app en memoria | 0,4 s (emulador, debug) | No | ≤ 300 ms |
| Enter → "Anotada" | Sin medir. Se guarda en el teléfono y se muestra | No | ≤ 100 ms |
| Abrir Isiteki, mismo día | Sin medir. Sale la copia guardada | No | ≤ 800 ms en frío, ≤ 300 ms al volver |
| **Primera apertura del día** | Sin medir. Sale "Última copia", sin "Lo primero", y los cambios esperan a `home` (Store.kt:306, 398; Screens.kt:138, 150) | **Sí** | Igual que cualquier otra apertura |
| Completar, mover, editar | Sin medir. Cambia antes de enviar | No | ≤ 100 ms |
| Cambiar de pestaña | Sin medir | No | ≤ 100 ms |
| Semana pasada, primera vez | Sin medir. Muestra "…" | Sí | ≤ 500 ms |

Los 0,4–3,0 s los midió la sesión principal. Las metas son una propuesta.

**Servidor: `home` en PGlite** (compara; no son ms de la nube)

| Datos | ms | KB → con gzip | Lo que más cuesta |
|---|---|---|---|
| 20 pendientes | 18 | 11 → 1,7 | repartido |
| 200 | 30 | 84 → 9 | tareas 13, semana 9 |
| 1.000 | 104 | 409 → 45 | tareas 49, semana 23 |
| 20 + un año de uso* | 50–72 | 12 → 1,9 | **racha 25–36**, tareas 17–20 |

\* 365 días de racha en pareja, 1.095 tareas hechas y 1.460 enfoques.

## 2. Hacer ya (solo app, sin migración), en este orden

**1. Medir y usar la versión release, compilada al instalar.** Cero código. Los 3,0 s son de la versión debug, que no trae perfil de arranque (comprobado en el APK); las librerías de Compose sí traen el suyo, y la release debería incluirlo.
- *Qué:* tras cada instalación por cable, `adb shell cmd package compile -m speed-profile -f app.isiteki`. Sin cable, Android suele compilar solo, de noche y cargando.
- *Ganancia:* medida en debug con `-m speed`, 3,0 → 1,2 s. En release, sin medir. *Riesgo:* ninguno.
- *Comprobar:* `am start -W` a `.CaptureActivity`, 10 veces en frío, antes y después.

**2. La copia de la mañana ya es de hoy.** `TaskAlarm.kt:419` (y `Store.kt:263-266`).
- *Qué:* el teléfono ya despierta cada 15 min (cada hora de noche) y pide `alarms`. Que pida `home`, use su campo `alarms` y guarde la copia. Si `Store` está vivo, que llame a `refresh()`: guardar en disco no cambia lo que tiene en memoria.
- *Ganancia:* estimada, quita toda la espera de red de la primera apertura si hubo conexión después de medianoche. Son unas 75 consultas al día × 1,9 KB ≈ 0,15 MB (si la nube comprime). Unas 10–15 líneas.
- *Riesgo:* medio, porque toca el camino de las alarmas. Va en su propio commit; si `home` falla, todo queda como hoy.
- *Comprobar:* cerrar la app, pasar la medianoche, abrir en modo avión: debe decir "Hoy". Repetir las pruebas de alarmas.

**3. Un `home` al abrir, no dos.** `Store.kt:138`.
- *Qué:* llamar a `refresh()` en `init` solo si no hay copia guardada. `MainActivity.kt:112` ya lo pide al mostrarse, y `onAvailable` (Store.kt:143) envía lo pendiente.
- *Ganancia:* una consulta menos por arranque. Anotar en frío deja de competir con la red mientras dibuja el campo; cuánto, sin medir. *Riesgo:* bajo.
- *Comprobar:* contar los `home` al abrir en frío (1), y que una anotación pendiente salga al abrir solo el campo.

**4. Probar R8.** `build.gradle.kts:47`: `isMinifyEnabled`, `isShrinkResources` y las reglas por defecto.
- *Ganancia:* sin medir. El código debug pesa 34 MB sin comprimir; con R8 baja mucho. **Se queda solo si quita ≥ 100 ms en frío.**
- *Riesgo:* medio: puede romper "Continuar con Google". *Comprobar:* entrar, anotar, alarma, enfoque y "Compartir" con la release.

**5. Reloj del enfoque: un cambio por segundo, no cuatro.** `FocusScreen.kt:48` y `:51`: redondear lo que falta al segundo, igual que `FocusRules.face`. Ahorra batería; no se notará. Riesgo casi nulo. *Comprobar:* la cuenta atrás se ve igual.

## 3. Con la próxima subida a la nube (una migración nueva, sin prisa)

Hoy la racha tiene pocos días y casi no se gana nada: es para que dentro de un año siga igual. Lo probé en memoria: **`home` con un año baja de 50–72 a 11 ms**, la respuesta salió idéntica en 9 casos (huecos, tarde, sin pareja, otra zona…) y la suite siguió en 340 de 340.

1. `app.streak_count` (spec02_streak.sql:115): una consulta en vez de caminar día a día. Racha 25 → 4–7 ms.
2. `app.op_home` (focus.sql:180) y `app.op_alarms` (task_alarms.sql:9): `(select app.local_now(p_actor)::date)`, para leer la hora una vez y no por fila.
3. `app.focus_seconds` (focus.sql:44): filtrar `started_at` por rango, para usar el índice que ya existe. 2,5 → 0,6 ms.

*Riesgo:* la racha es una regla central; añadir a la suite los 9 casos. Copia de la base antes, como pide REGLAS.md. El SQL probado está en `pruebas/carga/variant.ts`; los casos, en `same.ts`.

## 4. No hacer

- **Devolver racha y semana en cada escritura.** La pantalla ya cambió antes.
- **Quitar las tareas repetidas de `week`.** Con 20 tareas ahorra 0,1 KB comprimido.
- **LazyColumn y guardar listas calculadas.** Con decenas de tareas no debería notarse. Revisar si el Inbox pasa de 100.
- **Límite o páginas en `tasks`.** Escondería tareas; con 200 son 9 KB.
- **Cambiar `HttpURLConnection` o quitar `disconnect()`.** En Android no obliga a cerrar la conexión (ver abajo).
- **Quitar la doble validación del conector.** Es cierta, pero no se nota junto a lo que tarda el modelo.
- **No repetir `week` en semanas pasadas; juntar los `home` de anotaciones seguidas; achicar los WAV.** No se ven.
- **Perfil de arranque propio.** Pide otro módulo. Solo si, tras 1 y 4, el frío sigue sobre 800 ms.
- **Quitar los guardados inmediatos (`commit`) al anotar o completar.** Son la garantía de no perder nada.

**Hechos corregidos.** *Falso:* que `disconnect()` pierda siempre la conexión; la documentación de Android dice que puede volver al grupo reutilizable. *A medias:* "sin perfil" (falta el propio, no el de las librerías); "cada escritura pide `home`" (al completar varias seguidas se juntan; al anotar, no); "`focus_seconds` no usa el índice" (lo usa por persona, no por fecha); "4 veces por segundo" (solo con el tiempo corriendo). *Cierto pero invisible:* los dos `home` al abrir.

## 5. Falta medir en el teléfono real (release)

1. Frío y en memoria de `CaptureActivity` y `MainActivity`, 10 veces cada uno. Además, un video desde los botones de volumen hasta poder escribir: `am start` no cuenta el teclado.
2. `home` desde Lima a us-east-1: primera conexión y siguientes, con wifi y con datos. Y si la nube responde con gzip.
3. Primera apertura del día: hasta que aparece "Lo primero".
4. Tirones al completar justo cuando llega `home`: `TaskAlarm.sync` y la lectura de la respuesta corren en el hilo de la pantalla (Store.kt:256-266). Si se ven, moverlos fuera.
5. Cambio a Inbox con las tareas reales.
