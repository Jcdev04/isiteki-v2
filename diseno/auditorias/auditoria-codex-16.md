## 1. Veredicto

**No aprobaría todavía el paso a `main`.**  
El título y «Hecha» ya están protegidos. Encontré un posible cruce de cuentas en Android.  
Las dos migraciones respetan los datos existentes. No encontré acceso a tareas ajenas desde el conector.

## 2. Grave: arreglar ya

### Dos pantallas abiertas pueden mezclar datos de dos cuentas

`AndroidManifest.xml:20-23` · `MainActivity.kt:92-107` · `Store.kt:40, 71, 168-180, 208-237` · `Api.kt:35-37, 68-84`

Android permite varias instancias de una pantalla con `singleTop`. Cada una tiene su propio `Store`. Todas comparten la misma sesión. [Documentación de Android](https://developer.android.com/guide/components/activities/tasks-and-back-stack).

Puede pasar lo siguiente.

1. Hay dos pantallas abiertas con la cuenta de Jesús.
2. Jesús sale desde una. Entra otra persona.
3. La otra pantalla conserva los datos y el dueño anterior.
4. Al volver a ella, puede descargar las tareas de la nueva persona y guardarlas en la copia de Jesús.

La comprobación de `Store.kt:233` compara el dueño con el de la propia cola. Falta compararlo con `api.userId`.

También afecta a las alarmas si dos pantallas permiten iniciar sesión sin pasar por el cierre. El número de sesión solo cambia al salir. Una respuesta anterior podría guardarse con el dueño nuevo. `Api.kt:68-84` · `TaskAlarm.kt:142, 185-200`.

**Arreglo simple.** Invalidar las pantallas anteriores al cambiar de cuenta. Comprobar el dueño y la sesión originales antes de mostrar o guardar cualquier respuesta.

Es un fallo encontrado al leer el código. Falta reproducirlo en Android.

## 3. Arreglar pronto

### Todavía se pueden cambiar alarmas sin desbloquear

- **Tareas.** «En 10 minutos» sigue disponible. Cambia la próxima hora y reinicia el contador. Está permitido por la spec 05. `TaskAlarm.kt:233-236, 470-475`.
- **Planificar.** «Planificar ahora» cancela la repetición antes de desbloquear. Cualquiera puede impedir el siguiente aviso sin confirmar el día. `Alarm.kt:362-367`.
- «Desbloquear para verla» silencia la alarma antes de saber si se desbloqueó. `TaskAlarm.kt:422-426`.

**Arreglo simple.** Cancelar la repetición de planificar solo después de desbloquear.

### El cierre de sesión todavía tiene dos huecos

- Una consulta de planificación puede guardar la confirmación anterior después del borrado. La comprobación y el guardado están separados. `Alarm.kt:105-106, 259-260`.
- Si la renovación de sesión falla después de los seis segundos de espera, el hilo sigue trabajando. Puede cerrar la sesión sin ejecutar la limpieza de alarmas y copia. `Api.kt:108-115, 137-149`.

**Arreglo simple.** Centralizar la limpieza al invalidar la sesión. Guardar la confirmación bajo el mismo bloqueo que la borra.

### Alarmas y batería

- **Hora antigua.** Si Claude mueve una tarea y la consulta tarda más de seis segundos, todavía puede sonar a la hora anterior. `TaskAlarm.kt:321-328`.
- **De noche puede no sonar.** Una tarea creada a las 11:05 pm para las 11:20 puede descubrirse a medianoche. Ya quedó fuera del margen de 30 minutos. `TaskAlarm.kt:73, 86-91`.
- **«Sonará» mejoró.** Comprueba que haya una hora guardada. Todavía puede decirlo con los avisos apagados o si la hora guardada es otra. `Store.kt:504-508`.
- **Batería.** Bajó de unas 96 a unas 75 consultas diarias, más reintentos. Sigue descargando todas las alarmas futuras. El reintento comparte el mismo `PendingIntent` con la búsqueda normal. `TaskAlarm.kt:161-174, 343-352`.

Mediría el consumo real. También comprobaría la hora exacta guardada antes de prometer que sonará.

### Claves y herramientas de prueba

**`tools/new-key.mjs:20-43`**

Sí toca la nube y cuentas reales. Sí imprime la clave completa en la terminal. Ahora la creación y la anulación van en una sola operación. Falta el bloqueo por persona que usa la app para evitar dos claves activas si coinciden dos ejecuciones.

Usaría la creación de claves desde la app y retiraría esa herramienta cuando deje de hacer falta.

**`tools/demo-data.mjs:8-24, 34-46`**

Rechaza direcciones externas directas y cuentas distintas de las dos ficticias. No imprime claves. Ya comprueba los borrados por lotes.

Todavía acepta redirecciones y puede continuar si falla una lectura. Comprobé esto último con respuestas simuladas. Rechazaría las redirecciones y pararía ante cualquier lectura fallida.

### Otros pendientes

- Una captura anterior al 22 de diciembre puede duplicarse después de siete días si cambió su título. `20261223000100_alarm_warnings.sql:416-424`.
- Si falla la recarga tras guardar, todavía se borra la copia local. Es una decisión documentada por la revisión 11. `Store.kt:398-403`.

## 4. Resuelto

| Revisión 14 y 15 | Resultado |
|---|---|
| Título y «Hecha» con PIN | ✅ Ocultos. También comprueba el bloqueo al pulsar. `TaskAlarm.kt:296, 430, 464-469`. |
| Dueño de las alarmas | ✅ Se guarda y comprueba al leer, mostrar y sonar. `TaskAlarm.kt:133-144, 211-229, 405-410`. Queda el caso grave de dos pantallas. |
| Salida normal con consulta en curso | ✅ Invalida la sesión antes de borrar. Descarta respuestas antiguas. `Store.kt:168-176` · `TaskAlarm.kt:185-190, 276`. |
| Abrir la app poco después de la hora | ✅ Aplica el margen de 30 minutos. `TaskAlarm.kt:190`. |
| Disparo duplicado | ✅ Reserva el disparo y vuelve a comprobarlo. `TaskAlarm.kt:211-229`. |
| Guardar sin poder recargar | ✅ Programa con la propia respuesta. `Store.kt:383, 498-500`. |
| Planificar, elegir, reemplazar y apagar sin aviso | ✅ Corregido en las dos migraciones nuevas. |
| «Para hoy» pasada la medianoche | ✅ Conserva el texto y avisa. `Screens.kt:540-543`. |
| Identificador del proyecto y tarea real | ✅ Retirados de `supabase/README.md:104` y `pruebas/REGISTRO.md:54, 86`. |

**Privacidad de la base y del conector**

- No hay nuevos `SECURITY DEFINER` ni `GRANT`. Las funciones fijan `search_path`. Ambas migraciones revocan el acceso directo a las funciones privadas. RLS sigue activo.
- El conector obtiene la persona de la clave verificada. `index.ts:68, 242-253` · `20261220000200_spec01_rules.sql:1137-1149`.
- **Recuperar eliminadas no permite traer tareas ajenas.** La lista filtra por dueño. La recuperación comprueba la propiedad antes de modificar. `20261222000100_review_fixes.sql:378` · `20261223000200_clear_words.sql:102, 274-290` · `20261220000200_spec01_rules.sql:143-146`.

**Datos reales y secretos**

Las dos migraciones nuevas solo definen funciones y revocan permisos al instalarse. No modifican ni borran filas existentes. No aparece ninguna migración antigua editada en `CAMBIOS.diff`.

No encontré credenciales reales expuestas en los cambios. El identificador y la tarea retirados siguen visibles en las líneas eliminadas del propio archivo de revisión. No subiría ese archivo al repositorio.

## 5. Qué no pude comprobar

- El cambio de cuenta con dos pantallas, el bloqueo y los disparos en un teléfono real.
- El consumo de batería y red.
- Los permisos efectivos, las copias de seguridad y las diez migraciones instaladas en la nube.
- Las pruebas SQL y Android. Aquí faltan Java operativo, PostgreSQL y Docker. Tampoco hay historial Git.

El registro declara **257 pruebas SQL y 62 de la app aprobadas**. Comprobé la sintaxis de las herramientas, el conector y el manifiesto. También comprobé que los 21 archivos del cambio coinciden con sus versiones finales en el diff.

**No edité nada. No toqué la nube.**