## 1. Veredicto

**Todavía no usaría datos reales.** Seguiría con las cuentas ficticias.  
Quedan riesgos al cambiar de cuenta, corregir capturas y confirmar con mala conexión.  
No encontré secretos nuevos ni pedidos que permitan elegir de quién son los datos.

## 2. Estado de los seis puntos

| # | Punto | Estado |
|---|---|---|
| 1 | Una sesión para app y alarma | **A medias.** `Api.kt:68-84, 109-111`, `Alarm.kt:217-238`. |
| 2 | No perder ni duplicar capturas | **A medias.** `Queue.kt:57-66`, `Store.kt:233-247`. |
| 3 | Confirmar con duda | **A medias.** `Store.kt:322-354`, `Screens.kt:318-324, 359-415`. |
| 4 | Alarma para el día correcto | **A medias.** `Alarm.kt:68-70, 117-125, 214-238`. |
| 5 | Avisar si faltan permisos | **Hecho bien.** `AndroidManifest.xml:8`, `Alarm.kt:163-175`. |
| 6 | Separar las cuentas ficticias | **No hecho.** Solo se añadió una lista de pasos. `supabase/README.md:88-100`. |

## 3. Hay que arreglar antes de datos reales

### 1. La sesión todavía tiene caminos inseguros

Compartir `Api` y proteger la renovación está bien. El problema original de una renovación exitosa que vuelve a guardar la cuenta anterior quedó resuelto.

Quedan tres casos.

- **Cerrar sesión sin espacio en el teléfono.** `Api.kt:76, 83` ignora el resultado de `commit()`. Si falla el borrado, al reiniciar podría volver la cuenta anterior. [Android documenta ese resultado](https://developer.android.com/reference/android/content/SharedPreferences.Editor#commit()).
- **Alarma que llega tarde.** `Alarm.kt:233-238` comprueba la sesión y después publica el aviso. Si Jesús sale entre ambos pasos, puede aparecer el nombre de su compañero después del cierre.
- **Dos entradas simultáneas.** `Api.kt:68-93`, `MainActivity.kt:201-206`. Dos entradas pueden compartir el mismo contador. La última respuesta puede sustituir las credenciales mientras quedan datos de la primera en pantalla. Además, `Store.kt:235-238` no comprueba que la cola que envía pertenezca a la sesión actual.

**Arreglo simple.** Permitir una sola entrada en curso. Comprobar el guardado y borrado de credenciales. Hacer indivisible la comprobación de sesión y la publicación de la alarma. Antes de enviar, comprobar localmente el dueño de la cola.

### 2. Una corrección puede acabar duplicada

`Queue.kt:57-66` · `Store.kt:204-208, 246-247`

Hay dos escrituras separadas.

1. Se guarda la captura corregida con un identificador nuevo.
2. Se borra la rechazada anterior.

Si falla la segunda, queda la corregida y sigue apareciendo la original. Jesús puede corregirla otra vez y crear dos tareas.

Al pasar una captura a rechazadas ocurre algo parecido. Si falla la segunda escritura, queda en ambas listas.

**Arreglo simple.** Guardar ambos cambios juntos, con un solo `commit()`. Añadir una prueba que haga fallar precisamente la segunda escritura.

El reintento normal conserva su `request_id`. No encontré duplicación por ese camino. También está bien dejar intacta la cola antigua sin dueño.

### 3. Todavía se puede confirmar una selección distinta

`Store.kt:322-330` · `Screens.kt:318-324, 359-415`

El bloqueo empieza cuando ya falló el pedido. Mientras se espera la respuesta, Jesús todavía puede sacar o elegir tareas.

Además, durante la duda sigue pudiendo tocar el título y abrir las acciones de la tarea. Puede moverla o eliminarla. «Reintentar» conserva los identificadores anteriores.

Otro problema está en `Store.kt:185-193, 324-330`. El servicio puede confirmar correctamente y fallar la recarga posterior. La app trata ambos pasos como si hubiera fallado la confirmación.

**Arreglo simple.** Bloquear los cambios desde el primer toque. Mostrar la selección enviada mientras haya duda. Separar la respuesta de confirmar de la recarga posterior.

«Comprobar» ya consulta la fecha original y no reenvía solo. Eso quedó bien.

### 4. Las recargas pueden recuperar datos viejos

`MainActivity.kt:131` · `Store.kt:144-165, 233`

Cada toque en una pestaña lanza seis consultas, incluso al tocar la pestaña actual.

Solo está protegido el envío de capturas. Dos recargas pueden avanzar juntas. Una respuesta vieja puede reemplazar una nueva y hasta volver a guardar que mañana está pendiente cuando ya se confirmó.

**Arreglo simple.** Una sola recarga en curso. Si alguien pide otra mientras tanto, hacer una más al terminar. Ignorar los toques en la pestaña actual.

### 5. La repetición todavía puede abrir otro día

`Alarm.kt:68-70, 117-125, 214-238`

La alarma guarda la zona del servicio, pero se programa con la zona del teléfono. La repetición guarda la hora y pierde la fecha que debía planificar.

Si llega tarde y cruza medianoche, vuelve a calcular mañana.

**Arreglo simple.** Guardar la fecha objetivo junto a la repetición. Usar la zona del servicio para programarla y conservar esa fecha al dispararla.

### 6. Las cuentas ficticias siguen dependiendo del README

`supabase/README.md:88-100`

Los pasos escritos son razonables. La separación efectiva sigue pendiente.

Puede esperar hasta crear el proyecto en la nube. Antes de meter datos reales hay que comprobar que solo funciona Google y que no existen las cuentas ficticias.

## 4. Pronto, no bloquea

- **Permiso nuevo.** `SCHEDULE_EXACT_ALARM` está bien limitado hasta Android 12L. No da acceso a datos personales. Al concederlo conviene volver a programar la alarma exacta. [Guía oficial de Android](https://developer.android.com/develop/background-work/services/alarms).
- **Volver a Racha.** `Store.kt:76, 339-348`. La comprobación automática al reconectar no recibe la acción que abre Racha.
- **Pruebas de cola.** `CaptureQueueTest.kt:57-61`. La prueba del reintento lee dos veces el mismo elemento. Falta simular una respuesta perdida y un envío nuevo.

De la lista anterior quedaron hechos el cálculo de las 23:00:01, recuperar la repetición tras reiniciar, cancelarla al cambiar la hora, separar consultar y disparar, la compatibilidad con Android 8.0 y las pruebas automáticas.

## 5. Qué no pude comprobar

- `docs/REGLAS.md` sigue sin existir en esta copia. Usé tus reglas y la spec 03.
- No hay Java ni SDK de Android disponibles. No pude repetir las 15 pruebas de alarma ni las 11 de cola que constan como aprobadas en `pruebas/REGISTRO.md`.
- No reproduje los cruces de sesión, los fallos de almacenamiento ni la reconexión pasada medianoche.
- Falta probar la alarma en el teléfono de Jesús y comprobar la configuración real de la nube.

Revisé únicamente los cambios de `CAMBIOS.diff` y su contexto inmediato. No edité nada.