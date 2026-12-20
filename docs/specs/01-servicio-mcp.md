# Spec 01 · Servicio y conector de Claude

**Rama:** `spec/01-servicio` · **Día 1** · **Cubre:** R1, R3, R4, R10 y parte de R8

## Objetivo

Que Jesús pueda soltar, organizar, anotar en cualquier fecha y planificar
desde un chat de Claude en su teléfono, la misma noche en que se termina
esta spec. Sin app todavía.

## Qué puede hacer Jesús al terminar

1. Le dicta a Claude: "tengo que pagar el recibo, revisar el PR de Víctor,
   comprar pasajes y avanzar el login de Tindivo". Aparecen cuatro tareas en
   su Inbox, cada una con el área que Claude propuso.
2. Dice "lo de los pasajes ponlo el jueves". Queda anotada en el jueves.
   Dice "y la llamada con el banco mañana a las 3". Queda anotada mañana a
   las 3:00 pm, con una hora de duración.
3. Dice "planifica mañana". Claude le muestra primero lo que ya estaba
   anotado para mañana, propone dos o tres, pregunta cuál va primero y
   confirma. **Funciona aunque el Inbox tenga 20 cosas.**
4. Dice "limpiemos mi inbox" cuando tiene ganas. Claude recorre lo que hay
   y deja cada cosa en un día, en Para después o eliminada.
5. A la mañana siguiente pregunta "¿qué me toca?" y ve lo primero arriba.
6. Dice "ya terminé el PR" y queda hecha. Si se equivocó, "no, todavía no".
7. Dice "mañana descanso". Claude confirma un descanso para mañana: cuenta
   como día planificado y sus tareas anotadas no se mueven.

## La IA primero

Jesús lo dijo así: "la AI va más que nada a controlar todo. El MCP tiene
que ser bien hecho" (decisión 32). Esta spec es la base de eso. Las siete
reglas de un conector bien hecho están en `03-arquitectura.md`, "La IA
primero". Las que tocan esta spec:

- Cada herramienta devuelve cómo quedó lo que cambió. Claude no necesita
  una segunda llamada para contarlo.
- Un rechazo dice qué estorba y qué se puede hacer, en palabras que Claude
  pueda repetir.
- La vista `resumen` trae la fecha de hoy, el día de la semana y la zona
  horaria. Claude no calcula "hoy" ni "mañana" por su cuenta.
- Repetir una llamada no duplica nada.
- Cada herramienta explica en su descripción cuándo usarla y cuándo no.

Lo que la app hará y esta spec todavía no cubre (hábitos, áreas, misiones,
racha, contexto) llega con su herramienta en la spec de cada cosa.

## Alcance

### Base de datos

- Tablas `profiles`, `areas`, `tasks`, `day_plans`, `mcp_tokens` con las
  combinaciones válidas de `03-arquitectura.md`. Las tareas ya nacen con
  `start_time`, `duration_min`, `rings`, `created_at` y `deleted_at`.
  `day_plans` guarda la hora exacta de la primera confirmación y si fue
  descanso (`rest`). `missions` llega en la spec 04 (ahí se agrega
  `mission_id`) y los hábitos en la spec 06.
- RLS en todas.
- Las áreas de cada persona se cargan al crear su cuenta. Para Jesús:
  Trabajo, Tindivo, Finanzas, Personal. "Trabajo" nace marcada como el
  área de trabajo (`is_work`).

### Funciones SQL

| Función | Reglas que aplica |
|---|---|
| `capture(items[])` | Título de 1 a 200 caracteres, área opcional, día opcional, hora opcional (solo con día) y duración (por defecto 60 minutos). Sin día va al Inbox. Máximo 30 por llamada. No duplica un `client_id` repetido |
| `organize(changes[])` | Por tarea: título, área, lugar, día, hora, duración, si suena, o eliminar. **Mete, saca o reemplaza elegidas** (con su posición) sin volver a confirmar. Todo junto o nada, y la regla de "una cosa a la vez" se revisa sobre el resultado final. Anotar en un día no tiene límite. Cambiar de día conserva la hora; si allá el rato está ocupado, rechaza y dice qué estorba. Salir al Inbox o a Para después borra la hora. Eliminar marca la tarea y se puede recuperar |
| `complete(id, done)` | Marca o deshace. Al deshacer: si el plan ya tiene 3 pendientes, vuelve como anotada; si su rato ya está ocupado, vuelve sin hora. La respuesta lo dice |
| `plan_day(day, task_ids[], rest)` | Solo hoy o mañana. **Mañana:** mínimo 2 tareas distintas y pendientes, o `rest` (descanso, sin tareas). **Hoy:** basta 1. Máximo 3. Las anota en ese día con posición 1 a 3. Las que eran elegidas y no vinieron quedan anotadas, sin posición; las hechas no se tocan. Guarda la primera confirmación en `day_plans` y no la repite |
| `candidates(day)` | 1) Anotadas en ese día. 2) Pendientes del área de trabajo, si el día es laboral. 3) Otras pendientes de días anteriores. 4) El resto del Inbox. El mismo orden para Claude y para la app |
| `day(date)`, `inbox()`, `later()` | Lecturas: un día, el Inbox (lo más nuevo arriba) y Para después |
| `summary()` | La fecha de hoy, el día de la semana y la zona horaria; hoy, mañana, cantidad en Inbox y en Para después |

### Herramientas del conector

| Herramienta | Llama a | Notas |
|---|---|---|
| `agregar_tareas` | `capture` | Recibe una lista. Claude parte lo dictado en tareas, propone área y pone día y hora solo si Jesús los dijo |
| `listar_tareas` | lectura | `vista`: `resumen`, `inbox`, `dia` (con fecha), `despues`, `candidatas` (con fecha) |
| `organizar_tareas` | `organize` | Varias tareas en una llamada |
| `completar_tarea` | `complete` | Sirve también para deshacer |
| `planificar_dia` | `plan_day` | Con `descanso` confirma un descanso para mañana |

Cinco herramientas. Las instrucciones del conector le piden a Claude:

- No inventar fechas ni horas. Solo anotar en un día cuando Jesús dice el
  día, y solo poner hora cuando Jesús dice la hora. Única excepción, en
  la spec 04: para los pasos de una misión Claude puede **proponer**
  fechas, pero muestra el reparto y espera el sí antes de guardar.
- Si una hora está ocupada, decir qué la ocupa y preguntar. Si ofrece
  otra hora, que sea un rato libre de verdad (lo ve en la vista `dia`).
- Confirmar un descanso solo si Jesús dice que mañana descansa. Nunca
  tomar un día vacío como descanso.
- Las tareas se muestran en el orden del plan. La hora no cambia cuál es lo
  primero.
- Claude no prende la alarma de una tarea. Eso se hace en la app. Si
  cambia la hora de una tarea que ya tiene alarma, lo dice: "Abre Isiteki
  para actualizar la alarma del teléfono." (El teléfono no se entera
  hasta abrir la app; se acepta en la primera versión.)
- Al planificar, proponer dos o tres y preguntar cuál va primero. No exigir
  limpiar el Inbox antes.
- **En día laboral, si hay pendientes del área de trabajo, preguntar si
  alguno va primero antes de elegir otra cosa.** (el caso real de Jesús:
  tenía trabajo pendiente y eligió otra cosa). El área de trabajo es la
  que tiene la marca `is_work`, se llame como se llame. Si Jesús la
  elimina, esta regla deja de aplicarse.

### Acceso

- Cuenta de Jesús creada a mano. Su clave `isk_…` se genera al crearla y se
  muestra una sola vez en su terminal, nunca en el chat ni en el
  repositorio.
- El conector acepta la clave solo como `Authorization: Bearer`.
- Jesús agrega el conector en Claude con la URL y la clave.

## Fuera de esta spec

Racha, Julio, misiones, vista de semana, hábitos, crear o cambiar áreas,
contexto, alarmas, app.

## Pasos

1. Recibir de Jesús la cuenta de Supabase que dará Julio (decisión 5) y
   crear ahí el proyecto.
2. **Prueba técnica primero:** un conector mínimo, con una sola herramienta,
   conectado desde Claude con la clave. Si esto falla, se sabe en la
   primera hora. Incluye comprobar que la función acepta la clave `isk_…`
   y la valida antes de tocar datos.
3. Migración con tablas, restricciones y RLS.
4. Funciones SQL y sus pruebas.
5. Las cinco herramientas.
6. Jesús hace los siete puntos de arriba desde su teléfono.
7. Jesús pone una alarma en el reloj del teléfono, 9:30 pm, "Planifica
   mañana". Es temporal, hasta la spec 03.

## Una cosa a la vez

La regla completa está en `03-arquitectura.md`. Aquí, lo que se ve desde
Claude:

- Si Jesús pide una hora que ya está ocupada, el servicio rechaza ese
  cambio y devuelve qué está ahí, desde qué hora y hasta qué hora. Claude
  se lo dice —'"Avanzar login de Tindivo" ocupa de 11:00 am a 12:00 pm'—
  y pregunta. No mueve la otra tarea ni elige una hora por su cuenta.
- **Comprobar y guardar es una sola operación.** Si la app y Claude piden
  la misma hora a la vez, gana una y la otra recibe el aviso.
- Dos tareas pegadas se aceptan (una termina a las 11:00, otra empieza a
  las 11:00). Un cruce de un minuto se rechaza.
- Un rato no pasa de medianoche: "Elige una duración que termine hoy."
- **Mover de día una tarea con hora:** si allá el rato está ocupado, el
  servicio rechaza y dice qué estorba. Claude pregunta: otra hora, mover
  sin hora o dejarla donde está. Nunca le quita la hora ni la alarma por
  su cuenta.
- La comprobación corre también al deshacer una tarea hecha, al cambiar
  la duración y al confirmar un plan.
- Una tarea de 5 minutos va sin hora, o reserva media hora. No hay ratos
  más cortos por ahora.

## Cómo se prueba

- Pruebas SQL de las horas: una hora sin día se rechaza, cambiar de día
  conserva la hora, cambiar a un día con el rato ocupado se rechaza
  diciendo qué estorba, volver al Inbox la borra, dos tareas en el mismo
  rato se rechazan diciendo cuál lo ocupa (una que termina a las 11:00 y
  otra que empieza a las 11:00 sí se aceptan; un cruce de un minuto no),
  una duración de 45 minutos se rechaza, un rato que pasa de medianoche se
  rechaza, dos pedidos a la vez por la misma hora dejan guardado uno solo,
  intercambiar dos horas en una sola llamada se acepta.
- Pruebas SQL del plan: máximo de 3 elegidas pendientes, anotadas sin
  límite, mínimo de 2 al confirmar mañana y de 1 al confirmar hoy, un
  descanso solo vale para mañana y un día vacío no es descanso, tareas
  repetidas o ya hechas rechazadas al confirmar, `plan_day` no mueve las
  hechas, `organize` mete, saca y reemplaza elegidas sin tocar la primera
  confirmación, deshacer con el plan lleno deja la tarea como anotada,
  deshacer con el rato ocupado la deja sin hora.
- Otras: `organize` aplica todo o nada, captura repetida no duplica,
  combinaciones inválidas de campos rechazadas, orden de las candidatas,
  eliminar y recuperar una tarea, una operación con varias tareas rechaza
  si una sola no es de quien llama.
- Los cruces con hábitos se prueban en la spec 06, que es donde nacen sus
  tablas.
- Prueba de punta a punta de cada herramienta contra el proyecto real.
  En cada una se revisa: que la respuesta trae cómo quedó lo cambiado, que
  un rechazo dice qué estorba, y que repetir la misma llamada no duplica.
- `resumen` devuelve la fecha de hoy en la zona de Jesús (America/Lima),
  también cerca de medianoche.
- Prueba final: los siete puntos, hechos por Jesús.

## Preguntas abiertas

1. ¿Cuándo entrega Julio la cuenta de Supabase? Sin ella esta spec no
   empieza.
