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

## Alcance

### Base de datos

- Tablas `profiles`, `areas`, `tasks`, `day_plans`, `mcp_tokens` con las
  combinaciones válidas de `03-arquitectura.md`. Las tareas ya nacen con
  `start_time`, `duration_min` y `rings`. `missions` llega en la spec 04
  (ahí se agrega `mission_id`) y los hábitos en la spec 06.
- RLS en todas.
- Las áreas de cada persona se cargan al crear su cuenta. Para Jesús:
  Trabajo, Tindivo, Finanzas, Personal.

### Funciones SQL

| Función | Reglas que aplica |
|---|---|
| `capture(items[])` | Título de 1 a 200 caracteres, área opcional, día opcional, hora opcional (solo con día) y duración (por defecto 60 minutos). Sin día va al Inbox. Máximo 30 por llamada. No duplica un `client_id` repetido |
| `organize(changes[])` | Por tarea: título, área, lugar, día, hora, duración, si suena, sacar del plan, o eliminar. Todo junto o nada. Anotar en un día no tiene límite. Cambiar de día conserva la hora; salir al Inbox o a Para después la borra |
| `complete(id, done)` | Marca o deshace |
| `plan_day(day, task_ids[], rest)` | Solo hoy o mañana. Mínimo 2 tareas distintas y pendientes, máximo 3. Las anota en ese día con posición 1 a 3. Las que eran elegidas y no vinieron quedan anotadas, sin posición; las hechas no se tocan. Guarda la primera confirmación en `day_plans` |
| `candidates(day)` | Anotadas en ese día, pendientes de días anteriores, Inbox. En ese orden |
| `summary()` | Hoy, mañana, cantidad en Inbox y en Para después |

### Herramientas del conector

| Herramienta | Llama a | Notas |
|---|---|---|
| `agregar_tareas` | `capture` | Recibe una lista. Claude parte lo dictado en tareas, propone área y pone día y hora solo si Jesús los dijo |
| `listar_tareas` | lectura | `vista`: `resumen`, `inbox`, `dia` (con fecha), `despues`, `candidatas` (con fecha) |
| `organizar_tareas` | `organize` | Varias tareas en una llamada |
| `completar_tarea` | `complete` | Sirve también para deshacer |
| `planificar_dia` | `plan_day` | |

Cinco herramientas. Las instrucciones del conector le piden a Claude:

- No inventar fechas ni horas. Solo anotar en un día cuando Jesús dice el
  día, y solo poner hora cuando Jesús dice la hora.
- Las tareas se muestran en el orden del plan. La hora no cambia cuál es lo
  primero.
- Claude no prende la alarma de una tarea. Eso se hace en la app.
- Al planificar, proponer dos o tres y preguntar cuál va primero. No exigir
  limpiar el Inbox antes.
- **En día laboral, si hay pendientes de Trabajo, preguntar si alguno va
  primero antes de elegir otra cosa.** (el caso real de Jesús: tenía
  trabajo pendiente y eligió otra cosa)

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
   primera hora.
3. Migración con tablas, restricciones y RLS.
4. Funciones SQL y sus pruebas.
5. Las cinco herramientas.
6. Jesús hace los seis puntos de arriba desde su teléfono.
7. Jesús pone una alarma en el reloj del teléfono, 9:30 pm, "Planifica
   mañana". Es temporal, hasta la spec 03.

## Una cosa a la vez

Si Jesús le pide a Claude una hora que ya está ocupada, el servicio
rechaza ese cambio y devuelve la tarea que está ahí y hasta qué hora.
Claude se lo dice y pregunta por otra hora; no mueve la otra tarea ni
elige una hora por su cuenta.

## Cómo se prueba

- Pruebas SQL: una hora sin día se rechaza, cambiar de día conserva la
  hora, volver al Inbox la borra, dos tareas en el mismo rato se rechazan
  diciendo cuál lo ocupa (una que termina a las 11:00 y otra que empieza a
  las 11:00 sí se aceptan), una tarea sobre la media hora de un hábito con
  hora se rechaza el día que toca y se acepta el día que no toca, una
  duración de 45 minutos se rechaza,
  máximo de 3 elegidas pendientes, anotadas sin límite, mínimo
  de 2 al confirmar, tareas repetidas o ya hechas rechazadas al confirmar,
  `plan_day` no mueve las hechas, `organize` aplica todo o nada, captura
  repetida no duplica, combinaciones inválidas de campos rechazadas, orden
  de las candidatas.
- Prueba de punta a punta de cada herramienta contra el proyecto real.
- Prueba final: los seis puntos, hechos por Jesús.

## Preguntas abiertas

1. ¿Cuándo entrega Julio la cuenta de Supabase? Sin ella esta spec no
   empieza.
