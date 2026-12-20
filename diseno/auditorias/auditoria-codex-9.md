## 1. Veredicto

**Todavía no usaría datos reales.** Sí seguiría probando con las cuentas ficticias.  
La alarma puede recuperar una sesión anterior. La cola todavía pierde capturas rechazadas.  
Las claves simultáneas y las migraciones quedaron bien. No encontré secretos reales nuevos.

## 2. Estado de los ocho arreglos

| # | Arreglo | Estado |
|---|---|---|
| 1 | Respuestas de otra sesión | **A medias.** La alarma tiene su propia sesión de control. `Api.kt:37-52`, `Alarm.kt:131-153`. |
| 2 | Dos claves simultáneas | **Hecho bien.** Bloquea el perfil antes de crear la clave. `00400:28-30`. |
| 3 | Guardar antes de enviar | **A medias.** Guarda primero, pero ignora si falla el guardado. `Store.kt:35, 186-192`. |
| 4 | No perder capturas al enviar | **A medias.** Hay un solo envío, pero todavía borra las rechazadas. `Store.kt:208-223`. |
| 5 | Cola por cuenta | **A medias.** Sobrevive al cierre, pero admite cuentas sin identificador. `Store.kt:31-35`, `Api.kt:33, 73-75`. |
| 6 | Aislar cuentas ficticias | **A medias.** Android quedó separado. Supabase sigue dependiendo de instrucciones escritas. `supabase/README.md:75-86`. |
| 7 | Confirmar con mala conexión | **A medias.** Conserva el pedido, pero falla la comprobación al reconectar y al cambiar de día. `Store.kt:284-319`. |
| 8 | Migraciones | **Hecho bien según el diff.** Las dos definiciones nuevas están completas en `00400:36-181`. |

## 3. Hay que arreglar antes de datos reales

### 1. La alarma puede recuperar la cuenta anterior

`Api.kt:27-52, 63-77` · `Alarm.kt:130-153` · `Store.kt:84-86, 112-120`

La alarma crea otro `Api`. Ambos comparten las credenciales guardadas, pero cada uno tiene su propio contador de sesión.

Puede pasar esto:

1. La alarma empieza a renovar la sesión de Jesús.
2. Jesús sale y entra Julio.
3. Llega la renovación de Jesús. La alarma vuelve a guardar sus credenciales.

Julio podría terminar usando la cuenta de Jesús. También podría aparecer una alarma con el nombre del compañero anterior.

Además, cuando la sesión caduca sola, `Store` no cancela los demás pedidos pendientes.

**Arreglo simple.** Compartir el control de sesión entre la app y la alarma. Comprobar la sesión antes de guardar credenciales, aplicar respuestas o mostrar avisos. Usar el mismo cierre para salir a mano y por caducidad.

### 2. La cola todavía puede perder capturas

`Store.kt:31-36, 186-223` · `MainActivity.kt:140, 165-168`

Una captura de 201 caracteres sigue perdiéndose. El servicio la rechaza. La app muestra el texto durante cinco segundos y después ya no queda guardado.

También ignora el resultado de `commit()`. Si falla el almacenamiento, el campo se vacía igual.

Hay otro caso al actualizar la app. La cola antigua se llamaba `items`. Ahora se llama `items_<usuario>`. Las capturas anteriores quedan olvidadas. Una sesión antigua tampoco tiene necesariamente `user_id`.

**Arreglo simple.** Conservar las rechazadas para corregirlas, sin bloquear las siguientes. Vaciar el campo solo si se guardó. No usar una cola sin cuenta identificada. Recuperar la cola antigua únicamente si se conoce su dueño.

**Sobre los duplicados:** el envío único, el `request_id` conservado y la comprobación de `client_id` del servicio están bien. No encontré una duplicación por un reintento normal.

### 3. «Comprobar» puede confirmar algo que Jesús ya cambió

`Store.kt:64-65, 134-150, 284-319` · `Screens.kt:290-300, 326-365`

Quedan cuatro problemas.

- Al volver internet, se ejecuta `refresh()`. No se resuelve expresamente la confirmación pendiente.
- Si «Comprobar» encuentra el día sin confirmar, vuelve a enviar el plan sin pedir otro toque.
- Mientras tanto se pueden cambiar las elegidas. Se termina enviando la selección anterior.
- `expected_today` se toma al pulsar confirmar. El borrador puede venir de antes de medianoche.

Además, una respuesta HTTP fallida o incompleta puede escapar del manejo de `Offline`.

**Arreglo simple.** Guardar el `today` original al crear el borrador. Bloquear sus cambios mientras haya duda. Al reconectar, consultar `day` de esa fecha. Si falta confirmar, ofrecer «Reintentar». Si cambió el día, ofrecer «Confirmar hoy».

### 4. La alarma puede sonar para el día equivocado

`Alarm.kt:79-90, 136-153`

Cuando hay conexión, usa el `tomorrow` del servicio. Eso está bien.

Cuando falla la consulta, calcula mañana con `LocalDate.now().plusDays(1)`. También usa la zona horaria del teléfono para programarse.

Si el teléfono tiene otra fecha, puede abrir el día equivocado. Si Jesús ya confirmó y pierde internet, puede sonar igualmente. Incluso una sesión inválida entra en ese mismo caso.

**Arreglo simple.** Guardar la fecha objetivo que entregó el servicio, su zona horaria y la última confirmación conocida. Conservar esa fecha en las repeticiones. Distinguir falta de conexión y sesión cerrada.

### 5. La alarma puede quedarse muda

`AndroidManifest.xml:4-9` · `MainActivity.kt:54-58` · `Alarm.kt:83-84, 122`

Los cinco permisos nuevos tienen una finalidad razonable. No dan acceso a las tareas de otra persona.

Pero faltan estas comprobaciones:

- Si Jesús rechaza las notificaciones, la app no avisa que la alarma queda inutilizada.
- En Android 12 falta `SCHEDULE_EXACT_ALARM`. `USE_EXACT_ALARM` existe desde Android 13. La alternativa usada puede llegar tarde.
- Desde Android 14 hay que comprobar el acceso a pantalla completa.

**Arreglo simple.** Comprobar esos permisos y avisar cuando falte alguno. Probarlo en el teléfono de Jesús antes de confiar en la alarma.

Documentación oficial de [alarmas exactas](https://developer.android.com/develop/background-work/services/alarms), [notificaciones](https://developer.android.com/develop/ui/compose/notifications/notification-permission) y [pantalla completa](https://developer.android.com/about/versions/14/behavior-changes-14).

### 6. Las cuentas ficticias siguen dependiendo de un aviso

`supabase/README.md:75-86`

La contraseña ficticia ya está en `src/debug`. La versión real no muestra esa entrada. Bien.

Pero la configuración compartida y el archivo de cuentas ficticias siguen iguales. El README advierte del peligro, pero no lo impide.

**Arreglo simple.** Separar la configuración local antes de subir el servicio. Comprobar que la nube solo permite Google y no contiene las cuentas ficticias.

## 4. Pronto, no bloquea

- **Última repetición.** `Alarm.kt:50-56`. A las 23:00:01 ya no permite repetir a las 23:30. Las pruebas usan segundos en cero. Ajustar el cálculo.
- **Reinicio.** `Alarm.kt:163-166`. Recupera la alarma diaria, pero pierde una repetición pendiente.
- **Cambiar la hora.** `Alarm.kt:71-74`. La repetición anterior sigue programada. Cancelarla al cambiar la hora.
- **Consultar la próxima alarma.** `Alarm.kt:83`. Usa el mismo pedido para ver la alarma y para dispararla. Separarlos. [Android distingue ambas acciones](https://developer.android.com/reference/android/app/AlarmManager.AlarmClockInfo).
- **Android 8.0.** `Alarm.kt:173-174`. Usa métodos disponibles desde la [versión 27 de la API](https://developer.android.com/reference/android/app/Activity#setShowWhenLocked(boolean)). La app admite la 26.
- **Cola.** Faltan las pruebas automáticas que pide la spec. Solo encontré las diez del cálculo de alarma.

La letra y la columna de 600 no presentan problemas nuevos en el código revisado. También quedaron bien el portapapeles sensible, la retirada de los cuerpos HTTP de los registros y el permiso de ejecución de `gradlew`.

## 5. Qué no pude comprobar

- `docs/REGLAS.md` no existe en esta copia. Usé las reglas de tu mensaje y la spec 03.
- No hay historial Git para comparar las migraciones antiguas con la rama original. Reconstruí en memoria las versiones anteriores al diff. Las funciones trasladadas a 00400 coinciden exactamente, con sus 124 y 19 líneas.
- No pude ejecutar Android, PostgreSQL ni Docker. Leí los resultados de `pruebas/REGISTRO.md`, pero no los reproduje.
- Quedan especialmente pendientes el cambio de cuenta durante una renovación, la respuesta perdida al confirmar y la alarma con el teléfono bloqueado.

**No encontré secretos reales ni llamadas nuevas que permitan indicar de quién son los datos.** Las contraseñas visibles corresponden a pruebas locales.

No edité nada.