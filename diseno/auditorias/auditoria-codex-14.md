## 1. Veredicto

**Siguen los dos problemas graves de privacidad del teléfono.**  
No encontré acceso nuevo a datos ajenos desde Supabase o Claude. La migración respeta las tareas existentes.  
La alarma mejoró, pero todavía puede fallar sin avisar. No aprobaría el paso a `main` todavía.

## 2. Grave: arreglar ya

### Cualquiera puede leer y completar una tarea con el teléfono bloqueado

**Sigue igual.**

`TaskAlarm.kt:198-201, 278-285, 292-308` · `AndroidManifest.xml:32-33`

La alarma muestra el título y deja tocar «Hecha» sin desbloquear. El cambio se guarda con la cuenta de Jesús. Ahora afecta también a las tareas con hora que anota Claude.

**Arreglo simple.** Mostrar «Tienes una tarea» mientras esté bloqueado. Pedir desbloqueo para ver el título o marcarla como hecha.

### Las alarmas guardadas siguen sin dueño

**Sigue igual. La búsqueda en segundo plano añade otra forma de provocar el problema.**

`TaskAlarm.kt:102-110, 143-152, 216-232, 245-256, 296` · `Store.kt:163-170`

Puede pasar lo siguiente.

1. El teléfono recibe las tareas de Jesús y comprueba su sesión.
2. Jesús sale. La app borra sus alarmas.
3. La consulta termina de guardarlas y vuelve a programar la búsqueda.
4. Entra otra persona. Si falla la conexión, puede sonar una tarea de Jesús.

Además, una pantalla de alarma ya abierta conserva el título anterior.

Sin otra sesión, la siguiente búsqueda detecta que nadie entró y se cancela. No queda consultando indefinidamente.

**Arreglo simple.** Guardar el dueño de las alarmas. Invalidar la sesión antes de borrarlas. Comprobar dueño y sesión dentro del mismo bloqueo que guarda los cambios. Cerrar la pantalla de alarma al salir.

## 3. Arreglar pronto

### Abrir la app puede hacer que se pierda una alarma

`TaskAlarm.kt:66-71, 143-149, 254` · `Store.kt:230`

Claude anota una tarea para las 3. Jesús abre la app a las 3:05. La app guarda la alarma con `at = 0`. La búsqueda posterior conserva ese cero.

Nunca suena, aunque pasaron menos de 30 minutos.

**Arreglo simple.** Aplicar también al abrir la app los 30 minutos de margen para las alarmas que el teléfono acaba de descubrir.

### Una alarma puede sonar dos veces o a la hora anterior

`TaskAlarm.kt:115-124, 149-152, 217-232, 296-314`

Antes de sonar, la consulta vuelve a programar todas las alarmas, incluida la que acaba de vencer. Android puede dispararla inmediatamente. El receptor no comprueba si ese aviso ya fue atendido.

También puede sonar a la hora anterior si Claude la movió y la consulta tarda más de seis segundos.

Además, «En 10 minutos» puede guardar la hora antigua si Claude cambió la tarea mientras la pantalla estaba abierta.

**Arreglo simple.** Comprobar la hora programada antes de sonar. Reservar ese disparo una sola vez. Al posponer, volver a leer la tarea vigente.

[Comportamiento de AlarmManager en Android](https://developer.android.com/reference/android/app/AlarmManager)

### La app todavía puede prometer una alarma que nunca programó

`Store.kt:209-230, 365-380, 475-490`

Si la escritura funciona y falla la recarga, sigue diciendo «Sonará». La búsqueda posterior puede llegar demasiado tarde.

Hay otro riesgo durante la actualización. La app nueva confía en que la base prenda la alarma. Con la migración anterior instalada, puede quedar apagada.

**Arreglo simple.** Enviar siempre la elección del interruptor al poner la primera hora. Programar con la respuesta de la escritura. Si falla, avisar.

### Algunos cambios desde Claude siguen sin aviso

`20261222000400_hour_rings.sql:199-203, 258-301, 363` · `20261220000200_spec01_rules.sql:707-726`

«Elegir» y «reemplazar» mejoraron. Ahora avisan si la nueva hora queda dentro de los próximos 60 minutos.

«Planificar» todavía puede adelantar una alarma sin avisar. Apagarla con `editar` tampoco advierte que el teléfono podría seguir teniendo la anterior.

**Arreglo simple.** Reutilizar los avisos existentes en esas operaciones. Hacerlo en una migración nueva.

### Batería y red

`TaskAlarm.kt:127-146, 241-254` · `20261222000300_task_alarms.sql:3-9`

No encontré un bucle rápido ni búsquedas que se multipliquen.

Sí hay hasta unas **96 consultas periódicas al día**, mientras haya sesión, incluso sin tareas. Cada consulta descarga todas las alarmas futuras y vuelve a programarlas. No hay límite de fechas ni de cantidad.

**Arreglo simple.** Consultar solo hoy y mañana. Espaciar los intentos cuando falle la conexión. El consumo real necesita medirse.

### Otros pendientes de la revisión anterior

| Pendiente | Estado |
|---|---|
| Captura antigua duplicada al reintentar después de siete días | Sigue. `20261222000400_hour_rings.sql:54-60`. |
| Capturar para ayer cuando todavía dice «Para hoy» | Sigue. `Screens.kt:404, 531`. |
| Comprobar dueño antes de mostrar la copia | Sigue parcial. `Store.kt:223-226`. |
| Borrar la copia al caducar la sesión | Sigue parcial. El nuevo receptor tampoco la borra. `TaskAlarm.kt:255-256`. |
| Conservar la copia si falla la recarga | Sigue pendiente. `Store.kt:380`. |
| Crear claves en dos pasos e imprimirlas en la terminal | Sigue. `tools/new-key.mjs:29-46`. |
| Límites y comprobación de borrados de prueba | Sigue. `tools/demo-data.mjs:7-21, 31-39`. |
| Referencia del proyecto y tarea de la cuenta real | Siguen en `supabase/README.md:104` y `pruebas/REGISTRO.md:54, 86`. Retirarlas por la regla 5. |

## 4. Lo que está bien

- **La migración no enciende alarmas antiguas.** Es un archivo nuevo. Al instalarse reemplaza funciones. No modifica ni borra filas existentes.
- Una tarea que ya tenía hora conserva su elección al cambiarla. Una tarea sin hora recibe alarma al ponerle una. `rings: false` funciona.
- No hay nuevos `SECURITY DEFINER` ni `GRANT`. Las funciones fijan `search_path`. Se revoca el acceso directo a las funciones privadas. RLS sigue activo.
- La consulta de alarmas y los avisos filtran por dueño. Las modificaciones comprueban la propiedad mediante `app.own_task`. La identidad viene de la sesión o de la clave verificada.
- El receptor nuevo es privado. El cierre normal de sesión cancela la búsqueda.
- Claude ya puede poner una alarma y apagarla. Los avisos de tareas próximas funcionan al capturar y organizar.
- No encontré claves reales nuevas ni contraseñas expuestas.
- Los puntos que ya estaban resueltos en la revisión anterior siguen resueltos.

## 5. Qué no pude comprobar

- Los permisos efectivos de la nube, las migraciones instaladas y la copia de seguridad previa.
- El consumo real de batería y red.
- Las pruebas de cambio de cuenta, pantalla bloqueada y disparos duplicados en un teléfono.
- Las pruebas SQL y Android. Esta copia no tiene Java operativo, PostgreSQL ni Docker disponibles.

El registro indica 233 pruebas SQL y 51 de la app aprobadas. La prueba con la app cerrada y el teléfono bloqueado figuraba en curso. El teléfono real seguía sin probarse.

Comprobé la sintaxis del conector y del manifiesto. Comparé las funciones nuevas con sus versiones anteriores.

**No edité nada. No toqué la nube.**