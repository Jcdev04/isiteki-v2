## 1. Veredicto

Los dos problemas graves siguen igual.  
No encontré fugas nuevas ni reintentos infinitos.  
Me preocupa la batería. No aprobaría el paso a `main` todavía.

## 2. Grave: arreglar ya

- **Teléfono bloqueado. Sigue igual.** Cualquiera puede leer el título y tocar «Hecha». Pedir desbloqueo para ambas cosas. `TaskAlarm.kt:302-318`.
- **Alarmas sin dueño. Sigue igual.** Una tarea de Jesús puede sonar cuando ya entró otra persona. Guardar y comprobar el dueño antes de guardar o mostrar alarmas. `TaskAlarm.kt:105-113, 152-162`.

## 3. Arreglar pronto

**El reintento pisa la búsqueda normal.** `TaskAlarm.kt:130-143, 254-264`.

Comparten el mismo `PendingIntent`. Si falla la consulta, la de 2 minutos reemplaza a la de 15. Al ejecutarse, vuelve a programar la de 15.

- No hay bucle infinito de reintentos.
- No encontré que este cambio detenga la búsqueda para siempre.
- Otra sincronización puede cancelar el reintento.

En reposo profundo, [Android limita estas alarmas](https://developer.android.com/training/monitoring-device-state/doze-standby). Los 2 minutos no están garantizados.

**Batería.** No dejaría una alarma exacta cada 15 minutos todo el día. Son unas 96 búsquedas diarias, más los reintentos. Incluso sin tareas.

La opción simple es espaciar las búsquedas de noche y quitar el reintento en reposo profundo. Ya se evita consultar sin sesión. Falta medir el consumo en un teléfono real.

## 4. Lo que está bien

- Los nuevos `Log.w` solo escriben un texto fijo o el nombre del tipo de error. **No exponen títulos, datos personales ni claves.** `Api.kt:142-146`.
- `FLAG_UPDATE_CURRENT` no cambia el aviso que el receptor ya recibió. La marca de reintento funciona.
- Si Android rechaza la alarma exacta, queda la alternativa inexacta.

Revisión de código en solo lectura. No edité nada.