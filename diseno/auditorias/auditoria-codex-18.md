## 1. Veredicto

**No aprobaría todavía el paso a `main`.**  
Se corrigió uno de los dos fallos graves anteriores. Encontré otras fugas de información en Android.  
Las dos migraciones respetan las tareas existentes. No encontré acceso a datos ajenos desde el conector.

## 2. Grave: arreglar ya

### El aviso de cruce todavía pasa de una cuenta a otra

**Revisión 17. ¿Resuelto? No.**

`Store.kt:281-286, 528, 548-549, 608`

`forget()` sigue sin borrar `captureSaid`. Una captura enviada al recuperar internet puede dejar guardado un aviso con dos títulos y sus horas.

La siguiente persona que anote algo puede recibirlo.

**Arreglo simple.** Borrar `captureSaid` al salir. Guardar cada aviso junto con su dueño.

### La captura rápida conserva el borrador de la persona anterior

`Capture.kt:39-55, 61-72`

El borrador está en una variable compartida por toda la aplicación. No tiene dueño.

1. Ana escribe algo privado y cierra el campo sin guardar.
2. Ana cierra sesión. Entra Beto.
3. Beto abre la captura rápida.
4. Aparece el texto de Ana. Incluso puede guardarlo en su cuenta.

La pantalla de captura tampoco comprueba si cambió la cuenta mientras estaba abierta.

**Arreglo simple.** Guardar el borrador por persona. Cerrar el campo cuando cambie la sesión.

### Con el teléfono bloqueado se pueden ver áreas y crear tareas

`AndroidManifest.xml:34-51` · `Capture.kt:46-53, 67-86` · `QuickAdd.kt:134-148, 179, 239`

La captura permite escribir sobre el bloqueo. Oculta el borrador anterior, pero conserva los cinco botones.

Al tocar **Área**, muestra los nombres de las áreas de la persona. También permite guardar tareas con fecha, hora y alarma sin desbloquear.

El mosaico no pide desbloquear. Android permite que aparezca sobre el bloqueo, según el dispositivo y su configuración. [Documentación de Android](https://developer.android.com/develop/ui/views/quicksettings-tiles).

Sé que la spec 09 pide anotar con el teléfono bloqueado. Eso implica aceptar que otra persona pueda añadir tareas.

**Arreglo simple.** Mostrar solo un campo vacío sobre el bloqueo. Pedir desbloquear antes de consultar áreas o guardar en la cuenta.

### «Entendido» deja un aviso con el título después de cerrar sesión

`TaskAlarm.kt:282-295, 316-319, 339, 353` · `Focusing.kt:223-231`

Al tocar «Entendido» aparece «¿Empiezas ahora?», con el título de la tarea. Puede quedarse 20 minutos.

El cierre de sesión cancela los avisos normales y los de tareas pendientes. Olvida cancelar este otro, identificado como `OFFER`.

La siguiente persona puede leer el título. También puede iniciar un enfoque con él.

**Arreglo simple.** Cancelar `OFFER` al retirar cada alarma y al salir. Comprobar el dueño antes de iniciar el enfoque.

### El enfoque puede mostrar títulos sobre el bloqueo

`Focusing.kt:163-169, 183-191, 206-209, 223-239`

Con los avisos configurados en «Mostrar todo», puede verse el título. El propio registro lo reconoce en `pruebas/REGISTRO.md:749-750`.

Además, «Hecha» depende de una protección que funciona desde Android 12. El receptor no vuelve a comprobar el bloqueo. La app admite Android 8. [Documentación de Android](https://developer.android.com/reference/androidx/core/app/NotificationCompat.Action.Builder).

**Arreglo simple.** Usar un título genérico en el aviso fijo. Comprobar el bloqueo también al recibir «Hecha».

### Otra app puede terminar un enfoque

`AndroidManifest.xml:22-31` · `MainActivity.kt:65, 78-87` · `FocusScreen.kt:68, 122-132`

La pantalla principal acepta instrucciones externas para abrir y terminar un enfoque. Durante el descanso o entre bloques, lo termina sin pedir confirmación.

**Arreglo simple.** Desde fuera, permitir únicamente abrir la pantalla. Pedir un toque dentro de Isiteki para terminar.

## 3. Arreglar pronto

### Alarmas

| Riesgo | Qué encontré | Arreglo simple |
|---|---|---|
| Suena dos veces | Si el servicio guarda una captura y se pierde la respuesta, pueden coexistir la alarma provisional y la definitiva. `TaskAlarm.kt:57-61, 203-224, 410-419`. | Reconocer la misma captura por su identificador de envío. |
| Suena una hecha | Una respuesta parcial puede volver a programar otra tarea marcada hecha sin conexión. `changed()` no consulta las hechas locales. `TaskAlarm.kt:231-237` · `Store.kt:569-582`. | Aplicar el mismo filtro que usa `sync()`. |
| No suena durante el descanso | `workingOn()` considera trabajo también el descanso. La alarma queda contestada para siempre. `FocusRules.kt:35` · `TaskAlarm.kt:405`. | Exigir `Phase.Work`. |
| Se pierde de noche | Una tarea de las 23:20 descubierta a medianoche ya queda fuera de la consulta, aunque el margen sea de 65 minutos. `20261222000300_task_alarms.sql:9` · `TaskAlarm.kt:64, 250-251`. | Hacer una última consulta antes de medianoche. |
| Suena a la hora antigua | Si Claude la mueve y el servicio tarda más de seis segundos, suena según la copia anterior. `TaskAlarm.kt:410-419`. | Mantener el reintento y explicar este límite. |

### El cierre automático de sesión sigue incompleto

`Api.kt:108-116, 138-149` · `Alarm.kt:175-181, 265-266` · `Focusing.kt:134-143`

Si la renovación falla después de los seis segundos, el hilo sigue trabajando. Puede cerrar la sesión sin limpiar la pantalla, la copia y los avisos.

El envío del enfoque también puede recibir ese fallo y limitarse a escribirlo en el registro.

**Arreglo simple.** Centralizar la limpieza al invalidar la sesión. Hacerlo también cuando falle una operación en segundo plano.

### Batería y primera apertura del día

`TaskAlarm.kt:95-100, 179-193, 450-478` · `Store.kt:67-84`

- **Con sesión cerrada**, la consulta periódica comprueba la sesión antes de continuar. El cierre normal cancela la siguiente.
- **Con sesión abierta**, hace unas 75 consultas diarias, más reintentos. Ahora descarga todo `home`, incluidas tareas, áreas, semana y enfoque.
- No encontré un ciclo inmediato sin límite. El reintento todavía comparte el mismo `PendingIntent` con la consulta normal.

Mediría el consumo en el Honor. Si pesa demasiado, descargaría `home` al cambiar el día y solo las alarmas durante el resto.

### Dos dispositivos pueden perder una pausa

`20261228000200_focus.sql:91-97` · `Focusing.kt:98-105, 134-143`

Dos aparatos pueden enviar cambios con el mismo número de revisión. El servicio conserva el primero. El segundo aparato puede seguir mostrando su propia versión.

**Arreglo simple.** Adoptar el estado que devuelve el servicio cuando rechaza un cambio antiguo o empatado.

### Pendientes de las revisiones 16 y 17

| Pendiente | Estado actual |
|---|---|
| Cambiar avisos sin desbloquear | Sigue «En 10 min». «Planificar ahora» cancela la repetición antes de desbloquear. `Alarm.kt:368-373` · `TaskAlarm.kt:536-540, 571-575`. |
| Prometer «Sonará» | Hay mejores avisos de permisos y silencio. Todavía basta con encontrar una hora mayor que cero. `Store.kt:668-673`. |
| Lectura de texto | Siguen `3/8` como fecha, la × que puede cambiar la hora y el corte a 6.500 caracteres. Falta recalcular al guardar. `QuickParse.kt:66-74, 114-119` · `QuickAdd.kt:133-161`. |
| Duración y corrección | Puede acortar una tarea sin avisar. Una rechazada solo permite corregir el título. `QuickAdd.kt:75-77` · `Screens.kt:274`. |
| Cruces | Sigue guardando únicamente el último aviso. SQL encuentra un solo cruce por tarea. `Store.kt:608` · `20261220000200_spec01_rules.sql:191-201`. |
| Herramientas | `new-key.mjs:20-43` sigue operando en la nube e imprime la clave. `demo-data.mjs:14-20, 34-46` sigue aceptando redirecciones y lecturas fallidas. |
| Datos reales | `supabase/README.md:82-83` todavía recomienda pruebas contra la base del proyecto. Debe indicar una base separada. |
| Otros casos raros | Sigue el posible duplicado anterior al 22 de diciembre y el borrado de la copia tras fallar la recarga. `20261227000100_quick_write.sql:117-125` · `Store.kt:491-496`. |

## 4. Resuelto

### Dos pantallas con dos `Store`

**Revisión 16. ¿Resuelto? Sí, para el fallo original.**

`Store.kt:45-48, 244-258, 570, 589` · `MainActivity.kt:66` · `Capture.kt:61`

Ahora las pantallas comparten un único `Store`. También comparten el bloqueo de inicio de sesión. Los envíos comprueban el dueño contra `api.userId`.

Mantendría una comprobación adicional del dueño al recibir respuestas en `Store.kt:68-74, 316`. El borrador y los avisos descritos arriba siguen necesitando su propia limpieza.

### Privacidad del servicio y del conector

| Comprobación | Resultado |
|---|---|
| `SECURITY DEFINER` | Ninguno nuevo. Las funciones nuevas fijan `search_path`. |
| RLS y permisos | `focus_sessions` activa RLS y revoca el acceso directo. Ambas migraciones cierran las funciones privadas. `week_home.sql:309` · `focus.sql:29-30, 324`. |
| Identidad | La app usa `auth.uid()`. El conector obtiene el dueño de la clave verificada. `20261220000200_spec01_rules.sql:1125-1162` · `mcp/index.ts:71-72, 246-265`. |
| Enfoque | Solo los dispositivos de la misma cuenta comparten la sesión. Comprueba también el dueño de la tarea. `focus.sql:44-57, 72-74, 91-107`. |
| Compañero | No recibe la antivisión, los títulos ni el tiempo de enfoque. `20261220000300_spec02_streak.sql:195-213, 234-246`. |

**Un detalle importante.** Claude sí puede leer la antivisión de la propia persona mediante la vista `perfil`. La vista `semana` también devuelve su tiempo de enfoque. `mcp/index.ts:137-139` · `focus.sql:113-116, 165`.

### Captura desde otras aplicaciones

Otra aplicación puede abrir el campo y rellenarlo con texto compartido. No encontré una ruta que permita guardar por sí sola ni recibir las tareas existentes. Hace falta pulsar Guardar o Enter.

El mosaico exige el permiso del sistema. El atajo de volumen utiliza la función de Android. Isiteki no necesita leer la pantalla ni las teclas.

`AndroidManifest.xml:34-51` · `Capture.kt:46-55, 71-72` · `QuickAdd.kt:143-149, 159-171`.

### Datos existentes

Las dos migraciones son archivos nuevos. No encontré migraciones anteriores editadas.

- `20261228000100_week_home.sql` cambia las lecturas. Conserva las tareas y sus posiciones.
- `20261228000200_focus.sql:4-30` añade la antivisión vacía y una tabla nueva. Al instalarse no borra tareas, planes ni perfiles.
- El borrado de solicitudes de más de siete días ocurre al escribir y está limitado al dueño. Ya existía.

**El orden visible sí cambia.** Hoy y Semana usan prioridad, hora y antigüedad. «Para después» aparece en Inbox sin mover las filas. No encontré pérdida de tareas.

Queda una diferencia. Inbox en Android ordena primero por prioridad. El conector sigue poniendo primero las más recientes. `Lists.kt:9-17` · `week_home.sql:154-159`.

### Otros arreglos comprobados en el código

- La captura programa la alarma antes de tener conexión.
- Al recibir la respuesta, conserva el estado de la alarma provisional.
- La sincronización completa excluye lo marcado hecho sin conexión.
- Una fecha escrita vuelve a tener valor después de quitar la fecha inicial.
- El aviso de alarma ya no reemplaza al de cruce durante una edición.
- No encontré claves reales ni credenciales expuestas en las líneas añadidas.

## 5. Qué no pude comprobar

- El cambio de cuenta, el bloqueo y las alarmas en un teléfono real.
- El gasto de batería, una medianoche real y dos dispositivos simultáneos.
- Los permisos efectivos de la nube, las migraciones instaladas y la copia de seguridad previa.
- Las pruebas SQL y Kotlin. Faltan Deno, Docker y el entorno Android operativo.
- El historial de los 14 commits. Esta copia no incluye `.git`.

El registro declara **340 pruebas SQL y 100 de la app aprobadas**. No las ejecuté personalmente.

Comprobé los 43 archivos del diff, incluida una eliminación. Coinciden con la copia recibida. También comprobé la sintaxis de los XML y del código del conector.

**No edité nada. No toqué la nube. Mantengo el PR sin aprobar.**