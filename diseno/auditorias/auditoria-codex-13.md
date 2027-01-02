## 1. Veredicto

**No encontré una vía nueva para leer o cambiar datos de otra cuenta desde Supabase o Claude.**  
Sí encontré un problema grave de privacidad en la alarma del teléfono.  
Jesús puede seguir usando sus tareas reales. Corregiría la alarma antes de confiar en ella.

## 2. Grave: arreglar ya

### Cualquiera puede leer y completar una tarea con el teléfono bloqueado

`TaskAlarm.kt:230, 240-256` · `AndroidManifest.xml:32-33`

La alarma enciende la pantalla, muestra el título completo y permite tocar «Hecha» sin desbloquear el teléfono. La acción se guarda con la cuenta de Jesús.

**Arreglo simple.** Con el teléfono bloqueado, mostrar «Tienes una tarea» y permitir posponer. Pedir desbloqueo para ver el título o marcarla como hecha.

### Una alarma puede sobrevivir al cierre de sesión

`TaskAlarm.kt:94-104, 197-206, 230-244` · `Store.kt:163-170`

Las alarmas guardadas no llevan dueño. Una consulta que termina justo al cerrar sesión puede volver a guardarlas después del borrado. Además, una pantalla de alarma ya abierta conserva el título anterior.

Si otra persona entra y falla la actualización, podría ver una tarea de Jesús.

Es un caso raro. Requiere compartir el teléfono.

**Arreglo simple.** Guardar el dueño junto a las alarmas. Comprobarlo antes de guardar, mostrar y sonar. Cerrar también la pantalla de alarma al salir.

## 3. Arreglar pronto

### La app puede prometer una alarma que nunca programó

`Store.kt:209-229, 364-380, 475-488`

La tarea se guarda en la nube. Después falla la recarga. La alarma nunca llega al teléfono, pero la app dice «Sonará».

También ocurre si la nube todavía no tiene instalada la tercera migración.

**Arreglo simple.** Programar la alarma con la tarea que devuelve la escritura. Si no se pudo, decir «Tarea guardada. Falta actualizar la alarma».

### Algunos cambios desde Claude mueven alarmas sin avisar

`20261222000100_review_fixes.sql:235-236, 268-269` · `20261220000200_spec01_rules.sql:707-726`

«Elegir», «reemplazar» y «planificar» pueden cambiar el día de una tarea con alarma. No devuelven el aviso de abrir Isiteki. Si la adelantan, puede no sonar.

**Arreglo simple.** Reutilizar `app.alarm_warning` cuando cambie el día. Hacerlo en una migración nueva.

### Una captura anterior puede duplicarse

`20261222000200_capture_fields.sql:28-36`

Cambió la forma de calcular `client_id`. Si una captura anterior a la migración quedó pendiente de respuesta y se reintenta después de siete días, puede crearse otra vez.

Es raro. Las pruebas nuevas no cubren el cambio entre versiones.

**Arreglo simple.** Reconocer también el identificador antiguo cuando coincida la captura original.

### Herramientas y secretos

| Archivo | Hallazgo y arreglo |
|---|---|
| `tools/new-key.mjs:20-46` | Escribe directamente en el proyecto vinculado. Anula la clave anterior antes de crear la nueva. Si falla, Claude queda desconectado. Hacer ambas operaciones juntas, como hace la app. |
| `tools/new-key.mjs:29, 43-46` | Imprime la clave completa y los errores del servidor. La clave queda en la salida de la terminal y puede acabar en registros. Preferir «Crear mi clave» de la app. |
| `tools/demo-data.mjs:7-21, 31-39` | Rechaza direcciones externas, pero acepta cualquier nombre de cuenta local. Solo lee las primeras 50 tareas de cada lista y anuncia borrados aunque fallen. Limitarlo a las dos cuentas ficticias y comprobar cada respuesta. |
| `supabase/README.md:104` · `pruebas/REGISTRO.md:54, 86` | Aparece el identificador real del proyecto y una tarea registrada en la cuenta real. Retirarlos. El identificador permite reconstruir la dirección, pero no da acceso por sí solo. |

`demo-data` también recibe la clave pública local como argumento. Puede quedar en el historial de comandos. `new-key` recibe el correo como argumento, no la clave generada.

### La revisión anterior

| Pendiente | Estado |
|---|---|
| «Mañana» al volver al día siguiente | **Resuelto** para mover y planificar. |
| Capturar desde un día abierto desde ayer | **Pendiente.** Todavía puede decir «Para hoy» y guardar en ayer. `Screens.kt:404, 531`. |
| Una sola entrada simultánea | **Resuelto** en `Store`. |
| Racha tras confirmar sin recargar | **Mejoró.** Ahora avisa que falta actualizarla. |
| Selección pendiente al girar | **Resuelto.** |
| Comprobar dueño antes de mostrar la copia | **Parcial.** `Store.kt:222-225` todavía muestra antes de comprobar. |
| Borrar la copia al caducar | **Parcial.** La alarma de planificar lo hace. La nueva alarma de tareas no. |
| Conservar la copia si falla la recarga | **Pendiente.** `Store.kt:379` todavía la borra. |
| Fecha de la alarma repetida | **Resuelto.** La programación diaria sigue usando la zona del teléfono. |

## 4. Lo que está bien

- Las tres migraciones son archivos nuevos. Ninguna borra tareas, perfiles ni planes. Solo se eliminan respuestas antiguas de pedidos rechazados.
- La consulta de alarmas filtra por dueño. Excluye tareas hechas, eliminadas y de días anteriores.
- No encontré permisos nuevos que abran las tablas o las funciones privadas. Se mantienen RLS, las restricciones de ejecución y la identidad obtenida de la sesión o de la clave verificada.
- El conector no registra claves ni permite que Claude active directamente una alarma.
- No encontré claves reales, contraseñas reales, correo personal ni llave de firma en los archivos revisados.
- `PASSWORD_SIGN_IN` viene apagado. La app solo inicia sesión. No crea cuentas. Si queda `release.passwordSignIn=true`, seguirá apareciendo incluso cuando Google esté listo. Hay que quitar esa opción y apagar el proveedor de correo en la nube.
- La alarma de tareas usa la zona del servicio, conserva los diez minutos al actualizar y comprueba la tarea antes de sonar si hay conexión.

## 5. Qué no pude comprobar

- Los permisos efectivos de la nube, el registro cerrado actualmente, las migraciones instaladas y la copia previa de seguridad.
- El historial de Git y los registros reales de terminal.
- Las pruebas SQL y Android. Esta copia no tiene Java operativo, PostgreSQL ni Docker disponibles.
- El comportamiento en el teléfono de Jesús. El registro indica que la alarma nueva se probó en emulador.

Sí comprobé la sintaxis de los tres scripts modificados y probé `new-key` y `demo-data` con respuestas simuladas, sin tocar la nube.

**No edité nada.**