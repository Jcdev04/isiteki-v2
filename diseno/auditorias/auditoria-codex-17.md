## 1. Veredicto

**No aprobaría todavía la entrega A.**  
Hay una fuga de información entre cuentas en el mismo teléfono.  
La migración respeta los datos existentes, pero la app puede perder avisos y guardar datos equivocados.

## 2. Grave: arreglar ya

**Una persona puede ver títulos de tareas de otra.**

`Store.kt:192-196, 446-462, 502`

1. Ana anota sin conexión una tarea que se cruza con otra.
2. Vuelve internet. La app envía la tarea y guarda el aviso en `captureSaid`.
3. Ana cierra sesión. El aviso queda en memoria.
4. Entra Beto en el mismo teléfono y anota algo.
5. Beto puede recibir el aviso de Ana, con los dos títulos y el horario.

**Solución simple:** borrar `captureSaid` en `forget()` y asociar cada aviso a la cuenta que lo recibió. Añadir una prueba con cambio de cuenta.

## 3. Arreglar pronto

### Lectura de la línea

| Problema | Ejemplo | Solución simple |
|---|---|---|
| Inventa fechas y quita números del título. | `Comprar tornillos 3/8` termina con fecha 3 de agosto. | Conservar las fracciones dudosas como texto. |
| La × puede cambiar la hora en vez de quitarla. | `Cita 08:30 pm` puede pasar de las 20:30 a las 08:30 al quitar la hora. | Desactivar todo el fragmento reconocido. |
| Puede ignorar una fecha escrita. | En Hoy, quitar la fecha inicial y después escribir `Banco mañana`. Puede quedar sin fecha. | Dar valor a la fecha escrita después de quitar la inicial. |
| Puede usar un día anterior. | Escribir antes de medianoche y guardar después. | Volver a calcular el día y la hora al guardar. |

Referencias: `QuickParse.kt:43-47, 66-74, 114-119` y `QuickAdd.kt:64-76, 100-125`.

Además, `QuickAdd.kt:141` corta el texto a 6.500 caracteres sin avisar. Comprobé que una lista válida de 30 títulos de 200 caracteres con sus campos puede quedar en 29 tareas, con la última incompleta. Conviene rechazar el exceso antes de recortar.

### Duración y alarma

- **Se pierde duración sin avisar.** `Leer 10pm 3h` termina con una hora. `Leer 11:50pm` se rechaza porque ni siquiera caben 15 minutos. La corrección del Inbox solo permite cambiar el título. Conviene avisar antes de enviar y conservar la frase. `QuickAdd.kt:73-76`, `Store.kt:509-510`.
- **Una tarea guardada puede quedarse sin alarma.** La captura espera otra consulta para programarla. Si se corta internet justo después de guardar, puede perderse la hora. Usar `TaskAlarm.changed()` al recibir la respuesta, como ya hacen las ediciones. `Store.kt:213-226, 394, 493-503`.
- **Una hora pasada puede sonar ahora.** Si son las 15:10 y escribo `Banco hoy 3pm`, la sincronización admite hasta 30 minutos de retraso. Conviene aplicar a las capturas locales la misma regla que a las ediciones. `TaskAlarm.kt:68-74, 185-200`.

### Cruces que pueden quedar en silencio

- Al recuperar conexión, `refresh()` envía las tareas, pero no muestra el aviso pendiente.
- Al pegar varias tareas, cada aviso nuevo reemplaza al anterior.
- Al cambiar una hora con alarma, `sayRings()` puede reemplazar el aviso de cruce.
- El servicio solo encuentra el primer cruce de cada tarea. Si una tarea larga se cruza con otras dos, puede mencionar solo una.

**Solución simple:** reunir los avisos de cada envío, mostrarlos también al reconectar y conservarlos junto al mensaje de alarma. En SQL, devolver todos los cruces distintos.

`Store.kt:200-216, 459-462, 502, 530-539`; `20261227000100_quick_write.sql:72-81`; `20261220000200_spec01_rules.sql:191-203`.

### Prioridades

**P1 todavía puede quedar detrás de P4.** Se muestra la prioridad, pero Hoy sigue usando el orden del plan anterior. El conector también mantiene ese orden.

La entrega A incluye prioridades. Falta ordenar por prioridad, hora y antigüedad.

`Screens.kt:107-110, 432`; `20261220000200_spec01_rules.sql:735-744`; `mcp/index.ts:33`.

### Datos reales

`supabase/README.md:82-83` todavía recomienda ejecutar `pg_prove` contra la base del proyecto. Eso contradice la regla 6 si contiene datos reales. Indicar expresamente que debe ser otra base de pruebas.

## 4. Lo que está bien

- **Privacidad del servicio.** La migración no añade funciones `SECURITY DEFINER`. Fija el `search_path`, conserva RLS y revoca el acceso a las funciones internas.
- **Dueño de las tareas.** El conector obtiene la identidad de la clave verificada. `own_task` y `own_area` comprueban el dueño. La clave foránea también impide asignar un área ajena. La prioridad solo admite valores del 1 al 4.
- **Datos existentes.** Solo hay una migración nueva en el diff. Las tareas anteriores quedan en P4. No se borran filas ni se redondean horas o duraciones.
- **Herramientas locales.** Usan PGlite en memoria. El servicio escucha únicamente en `127.0.0.1`. No encontré claves reales ni una conexión a la nube en esas herramientas.
- **Horas ambiguas.** `a las 8` y `10:30` quedan como texto. Se usa la zona horaria del perfil cuando está disponible.
- **Cruces.** El servicio permite guardar ambas tareas. Recuperar y deshacer conserva la hora y la alarma. Android distingue las alarmas por el identificador de cada tarea.

## 5. Qué no pude comprobar

- No ejecuté las pruebas SQL ni Kotlin. Esta copia no tiene Deno ni el entorno Android necesario.
- No probé el teléfono, dos conexiones simultáneas, el conector desplegado ni los permisos efectivos de la nube.
- No comprobé que exista una copia de seguridad previa a la migración.
- Revisé los 28 archivos del diff y confirmé que coinciden con la copia recibida. Comprobé también algunas expresiones de lectura en memoria.

Tomé como alcance la **entrega A**. Semana, la hoja única, los sonidos propios y el cambio de planificación corresponden a las siguientes entregas.

**No edité ningún archivo.**