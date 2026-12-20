## 1. Veredicto

**Todavía no usaría tareas reales, incluso con una sola cuenta.**  
La copia de ayer puede hacer que Jesús guarde una tarea en el día equivocado.  
También puede ver una confirmación pendiente cuando el servicio ya la aceptó.

## 2. Estado

- **1. Recargas — Bien entre recargas.** Ahora esperan su turno. Queda un fallo al arrancar.
- **2. Confirmar con duda — A medias.** El bloqueo empieza al tocar. La recarga ya está separada, pero quedan casos con datos equivocados.
- **4. Corregir capturas — Bien en la cola.** Una sola escritura. La pantalla todavía pierde la corrección si falla el guardado.

## 3. Hay que arreglar antes de que Jesús la use

### 1. La copia de ayer puede guardar tareas en una fecha equivocada

`Store.kt:55-78, 195-220, 341-348` · `Screens.kt:181-194, 242-247`

La app abre con la copia guardada. Empieza suponiendo que hay conexión. Solo comprueba la fecha cuando ya detectó que está sin conexión.

Ejemplo concreto:

1. Jesús abre el jueves con la copia del miércoles.
2. Internet está lento. La pantalla todavía dice «Hoy».
3. En Inbox toca «Mañana».
4. La app envía el jueves, aunque Jesús quería el viernes.

El servicio acepta esa fecha. Además, incluso después de detectar la desconexión, puede seguir diciendo «Mañana listo» con la información de ayer.

La copia no se envía entera al servicio. **El peligro está en las acciones que usan sus fechas y sus tareas.**

**Arreglo simple.** Identificar la copia desde que se abre. Comparar siempre su fecha con la fecha actual en la zona del servicio. Permitir leer y capturar, pero esperar datos actuales antes de mover, completar o planificar.

### 2. Una confirmación correcta puede aparecer como pendiente

`Store.kt:176-191, 404-421, 429-441` · `Screens.kt:439-455`

La separación del envío y la recarga está bien hecha para los fallos de conexión.

Pero si el servicio confirma y después falla la recarga, la app abre Racha con los datos anteriores. Puede decir «Pendiente». La alarma también puede conservar el dato anterior.

Hay otro caso. Una recarga iniciada antes de confirmar puede terminar después de la confirmación y guardar de nuevo el estado anterior. Si falla la siguiente recarga, ese estado queda en el teléfono.

**Arreglo simple.** Al recibir la confirmación, invalidar el estado anterior de esa fecha. No permitir que una lectura iniciada antes lo reponga. Si falta actualizar Racha, mostrar que el plan se confirmó y que falta actualizar los demás datos.

### 3. La selección enviada puede diferir de la que se ve

`Store.kt:391-410, 452-466` · `Screens.kt:305-325`

El bloqueo de los botones y los títulos mejoró.

Pero la selección visible sigue viviendo en la pantalla. El pedido enviado se guarda aparte.

Si Jesús elige dos tareas del Inbox, confirma, pierde la respuesta y gira el teléfono, la pantalla puede reconstruir otra selección. «Reintentar» conserva las dos tareas originales.

**Arreglo simple.** Mientras haya una confirmación pendiente, mostrar las tareas del pedido guardado, en el mismo orden.

## 4. Antes de que otra persona use otra cuenta en el mismo teléfono

### La copia está separada en el uso normal, pero todavía hay caminos de fuga

`Store.kt:50, 77, 133-151, 176-189` · `Api.kt:47-54, 68-94, 105-112`

- La copia se guarda en `SharedPreferences` privadas, en `shared_prefs/last_copy.xml`, con la clave `copy_<id de usuario>`.
- Al salir manualmente, se pide borrar esa copia y se limpia la pantalla. La cola de capturas se conserva separada por persona. Eso está bien.
- **Dos entradas simultáneas siguen siendo peligrosas.** Una cuenta puede iniciar la recarga y otra terminar de entrar. La copia se guarda con el identificador que exista al final. Puede quedar información de la primera bajo la clave de la segunda.
- **Al vencer la sesión**, `Api` puede borrar primero las credenciales. Cuando `Store` intenta borrar la copia, ya perdió el identificador del dueño. La copia anterior queda guardada.
- Si falla el borrado de credenciales, repetirlo con `apply()` tampoco garantiza que se haya borrado del disco. [Documentación de Android](https://developer.android.com/reference/android/content/SharedPreferences.Editor#apply()).

**Arreglo simple.** Permitir una sola entrada en curso. Conservar el dueño y la sesión desde el comienzo de cada recarga. Comprobar ambos antes de mostrar y guardar. Nunca leer ni guardar una copia con identificador vacío. Conservar el identificador hasta terminar el cierre.

También sigue pendiente el cruce entre cerrar sesión y publicar la alarma con el nombre del compañero. `Alarm.kt:217-238`.

### Respaldo de Android

`AndroidManifest.xml:12-16` · `app/build.gradle.kts`

**El respaldo en la nube está desactivado.** Tiene `allowBackup="false"`.

No encontré `dataExtractionRules` ni `fullBackupContent`. Desde Android 12, algunos fabricantes permiten transferir datos directamente a otro teléfono aunque `allowBackup` esté desactivado. [Guía oficial de Android](https://developer.android.com/identity/data/autobackup).

**Arreglo simple.** Guardar la copia en `noBackupFilesDir` o excluir expresamente las preferencias privadas de las transferencias entre teléfonos.

## 5. Pronto, no bloquea

- **Primera recarga al abrir.** `Store.kt:75-78, 158-176`. Se llama a `refresh()` antes de crear `loadTurn`. Puede fallar la primera carga. Al volver la pantalla, se pide otra y eso puede ocultar el fallo. Mover la creación del bloqueo antes de `init`. [Orden de inicialización de Kotlin](https://kotlinlang.org/docs/classes.html) y [ejecución de ViewModel](https://developer.android.com/reference/kotlin/androidx/lifecycle/ViewModel).
- **Corrección sin espacio.** `Queue.kt:69-77` · `Screens.kt:265`. La escritura única quedó bien. Si falla, se conserva la rechazada original, pero la pantalla descarta el texto corregido. Cerrar la hoja solo cuando `fixRejected()` devuelva `true`.
- **Repetición de la alarma.** Sigue pendiente conservar la fecha objetivo y usar la zona del servicio. No cambió en esta revisión.

## 6. Qué no pude comprobar

- No hay Java operativo ni SDK de Android en esta copia. No repetí las pruebas.
- El registro informa 14 pruebas de cola y 15 de alarma aprobadas. Las seis pruebas manuales nuevas no cubren la copia de ayer.
- No reproduje los cruces de cuentas, la rotación durante una confirmación, el fallo de disco ni la transferencia entre teléfonos.
- No encontré secretos nuevos en `CAMBIOS.diff`.

Revisé únicamente los cambios y el contexto necesario para comprobarlos. No edité nada.