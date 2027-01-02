## 1. Veredicto

**Se puede seguir probando en local. Todavía no usaría datos reales.**  
El servicio mantiene la separación entre cuentas. La app puede romperla al cambiar de sesión.  
La cola puede perder capturas. La racha de cuentas nuevas quedó bien.

## 2. Hay que arreglar antes de usarla con datos reales

### 1. Una respuesta tardía puede mostrar datos de otra cuenta

`Store.kt:49-68, 84-95, 101-116, 258` · `Api.kt:50-60`

Cerrar sesión limpia la pantalla, pero deja pedidos en curso.

Jesús puede pedir una clave, cerrar sesión y entrar Julio. Si la respuesta llega tarde, la clave de Jesús puede aparecer en el perfil de Julio. También puede pasar con las tareas. Una renovación de sesión tardía incluso puede recuperar la sesión anterior.

**Arreglo.** Cancelar los pedidos al salir. Comprobar que la sesión sigue siendo la misma antes de guardar cualquier respuesta o renovar sus credenciales.

### 2. Crear dos claves a la vez puede dejar ambas activas

`supabase/migrations/20261220000400_spec03_app.sql:21-29`

Dos pedidos simultáneos pueden anular las claves anteriores y después crear una cada uno. Las dos quedan válidas.

La prueba actual solo crea claves una detrás de otra.

**Arreglo.** Bloquear la fila del perfil con `FOR UPDATE` antes de anular y crear. Es el mismo mecanismo que ya usa `app.run`. Probarlo con dos conexiones.

### 3. Una captura puede perderse antes de entrar en la cola

`MainActivity.kt:118-120` · `Store.kt:153-164` · `Api.kt:90-96`

El campo se vacía al enviar. La captura solo se guarda en el teléfono después de recibir un error `Offline`.

Si Android mata el proceso mientras espera, se pierde. También se pierde ante ciertos errores HTTP o al fallar la lectura de la respuesta.

Si el servicio sí la guardó y Jesús vuelve a escribirla, tendrá otro identificador y puede duplicarse.

**Arreglo.** Guardar primero la captura con su `request_id`. Después intentar enviarla. Quitarla únicamente cuando el servicio confirme que la aceptó.

### 4. La cola borra capturas rechazadas y puede perder otras nuevas

`Store.kt:22-25, 47, 101-102, 168-175`

Hay dos fallos.

- `flush()` elimina la captura sin mirar `ok`. Una tarea de 201 caracteres guardada sin conexión se perderá al volver internet.
- Mientras espera la respuesta, otra captura puede entrar en la cola. Al terminar, `flush()` guarda su copia anterior y puede borrar la nueva.

Además, hay varias llamadas a `load()` que pueden vaciar la misma cola a la vez.

**Arreglo.** Un solo envío en curso. Al recibir `ok: true`, quitar de la cola actual únicamente ese `request_id`. Si hay rechazo, conservar el texto y mostrar el motivo.

### 5. Cerrar sesión borra todas las capturas pendientes

`Store.kt:58-60, 84-94` · `Api.kt:54-59`

`forget()` vacía la cola. También ocurre si falla la renovación de sesión. Incluso un error temporal del servidor puede provocar ese cierre.

La cola es compartida por todas las cuentas del teléfono. Un pedido tardío podría volver a llenarla con datos de la cuenta anterior.

**Arreglo.** Separar la cola local por cuenta. Recuperarla al volver a entrar con esa cuenta. No cerrar sesión por un error temporal. El servicio sigue obteniendo la identidad de la sesión.

### 6. Las cuentas ficticias no están aisladas del todo

`Store.kt:72-74` · `Api.kt:46-48` · `MainActivity.kt:176-184` · `supabase/config.toml:65-70, 218-223` · `supabase/seed.sql:1-26`

La contraseña ficticia está escrita en código de `main`. Solo los botones están protegidos por `BuildConfig.DEBUG`.

El correo está habilitado en la configuración compartida. El registro general está cerrado, pero eso no impide entrar con cuentas existentes.

El comentario «LOCAL ONLY» tampoco protege la base. Supabase permite subir las [cuentas de prueba con `--include-seed`](https://supabase.com/docs/reference/cli/supabase-db-push) y [aplicar la configuración local al proyecto remoto](https://supabase.com/docs/reference/cli/supabase-config-push).

**Arreglo.** Mover toda la entrada ficticia a `src/debug`. Separar la configuración local. Antes de publicar, comprobar que la nube solo admite Google y que no tiene las cuentas de prueba.

### 7. Una confirmación puede quedar en duda o cambiar de día

`Store.kt:137-145, 232-235` · `Screens.kt:279-295, 353-374`

Se manda `expected_today`, pero se toma del estado actual. Si se actualiza el resumen después de medianoche, el borrador anterior puede conservarse con un «hoy» diferente.

Además, si se pierde la respuesta, la app no comprueba si el plan quedó confirmado. Un nuevo intento genera otro `request_id`.

**Arreglo.** Guardar junto al borrador la fecha elegida y el `today` original. Si se pierde la respuesta, consultar `day` para esa fecha antes de ofrecer otro intento. Conservar el mismo identificador al reintentar el mismo pedido.

### 8. Una base existente puede quedarse sin los cambios del servicio

`20261220000200_spec01_rules.sql:956, 1038` · `20261220000300_spec02_streak.sql:108-113`

Se modificaron dos migraciones antiguas. Una base que ya las ejecutó las saltará al actualizarse. Así funciona el [historial de migraciones de Supabase](https://supabase.com/docs/reference/cli/supabase-db-push).

En esa base, cambiar el nombre fallará y la racha seguirá mostrando días anteriores a la cuenta.

**Arreglo.** Incluir las nuevas definiciones de `app.run` y `app.streak_scope` en la migración 00400. Probar una actualización sin reiniciar la base.

## 3. Arreglar pronto, no bloquea

| Archivo y línea | Problema y arreglo |
|---|---|
| `Screens.kt:462-468, 513-520` | La clave pasa al portapapeles como texto normal. Marcarla como [contenido sensible](https://developer.android.com/develop/ui/views/touch-and-input/copy-paste). Ocultarla al pasar a segundo plano. |
| `Api.kt:76, 96` · `Store.kt:62` | Se registra parte del cuerpo de los errores HTTP. Puede contener información privada. Registrar solo el estado y la operación. |
| `Store.kt:54, 159-164` | Capturar sin internet pone `offline = true`, pero `run()` vuelve a ponerlo en `false`. El aviso desaparece aunque siga sin conexión. |
| `MainActivity.kt:68-70` · `Store.kt:99-102` | Volver a tener internet con la app abierta no dispara por sí solo el envío. Ejecutar `refresh()` al recuperar conexión. |
| `Store.kt:110-127` | Inbox, Para después y candidatas solo cargan 50 tareas. Se ignora `next_cursor`. Mostrar el total real y permitir cargar las restantes. |
| `Store.kt:198-205` · `Screens.kt:226, 291-298, 355-358` | La app decide cuándo elegir, cuándo mover y los límites del plan. El servicio debería devolver esas opciones. El borrador local sí está previsto en la spec. |
| `Screens.kt:290-298` | Si se elimina una tarea elegida del borrador, su identificador puede seguir ocupando un sitio. Se ven dos elegidas y la app impide elegir la tercera. Limpiar los identificadores que ya no existen. |
| `Screens.kt:188` · `Sheets.kt:142-144` | Se usa el reloj del teléfono para destacar la noche y limitar el calendario. Usar la hora y fecha del servicio, junto con la preferencia de alarma. |
| `MainActivity.kt:65, 76, 97-99` · `Screens.kt:277-278` | Si falla la apertura de un día, queda una pantalla vacía. Capturar ahí manda la tarea al Inbox. Conservar la fecha solicitada y ofrecer reintentar. |
| `Store.kt:137-145, 216-228` · `MainActivity.kt:143-158` | Un aviso nuevo puede conservar el «Deshacer» de una acción anterior. El reemplazo tampoco tiene deshacer. Guardar mensaje y acción juntos. |
| `Screens.kt:490-505` · `Store.kt:243-254` | Después de formar pareja y salir, puede volver a aparecer el código ya usado. Limpiarlo al cambiar de pareja. |
| `CAMBIOS.diff:1761` | `gradlew` viene sin permiso de ejecución. Guardarlo con modo `100755`. |

**Faltan dos partes de la spec 03.** La copia local con fecha y la alarma diaria de planificación. Al abrir sin internet después de cerrar el proceso, no habrá tareas para leer. La alarma diaria tampoco sonará.

No pediría todavía la alarma individual de las tareas. Corresponde a la spec 05.

## 4. Lo que está bien

- **Privacidad del SQL.** `save_profile` actualiza únicamente el perfil del actor. No encontré una forma nueva de indicar otra cuenta.
- **Permisos.** `isiteki_new_key` comprueba `auth.uid()`, fija `search_path`, usa esquemas explícitos y limita la ejecución a `authenticated`. Las funciones internas quedan cerradas.
- **Clave del conector.** La base guarda su huella. Android no la escribe en preferencias. Al salir normalmente de Perfil se limpia.
- **Secretos.** No encontré claves reales, contraseñas reales ni una dirección fija del servicio en la app. La configuración viene de `local.properties`, excluido del repositorio.
- **Reintentos de capturas.** El `request_id` se genera una vez y se conserva dentro de la cola. El servicio evita duplicar ese mismo pedido.
- **Fechas.** `Store.kt:103-106` obtiene `today`, `tomorrow` y `next_days` del servicio. No suma días por su cuenta.
- **Racha nueva.** `20261220000300_spec02_streak.sql:108-113` usa la fecha de creación en la zona horaria de la persona. Empieza al día siguiente, que es el primer día que pudo planificar la noche anterior. Conserva la regla de salida de pareja.
- **Pruebas de racha.** `05_streak.sql:165-170` comprueba precisamente que una cuenta nueva ve solo mañana y figura pendiente.

## 5. Qué no pude comprobar

No hay Docker, Android SDK ni emulador aquí. Tampoco pude ejecutar PostgreSQL.

La revisión fue estática. Comprobé que los archivos corresponden al diff y que el script nuevo de Node tiene sintaxis válida. No reproduje las pruebas de `pruebas/REGISTRO.md`.

Quedan por probar especialmente el cambio de cuenta con pedidos pendientes, dos claves simultáneas, el cierre forzado durante una captura y la confirmación con mala conexión cerca de medianoche.

**No edité nada.**