# 3. Arquitectura

Versión 5 (2026-12-19), revisada el 31 de diciembre de 2026 contra
`supabase/migrations/` y `supabase/functions/mcp/index.ts`. Lo que cambió
desde entonces va marcado donde cambia. Incluye las auditorías de Codex (ver
`AUDITORIA.md`), Misiones, tareas anotadas en cualquier fecha y lo que
Jesús pidió al ver el diseño: hora en las tareas, hábitos y áreas que se
pueden cambiar. La cuarta auditoría completó las reglas de las horas, del
plan y de los hábitos, que tenían huecos.

## Piezas

```
Claude (chat) ──► Conector MCP ──┐
                                 ├──► Reglas (funciones SQL) ──► Base de datos
App Android ─────────────────────┤
Web (después) ───────────────────┘
```

Todo vive en **un proyecto de Supabase**: base de datos Postgres, cuentas
de usuario y una función que sirve el conector MCP.

## Decisión central: las reglas viven en un solo lugar

Las reglas de `02-producto.md` se escriben **una sola vez**, como funciones
SQL en la base de datos. La app, el conector y la futura web llaman a esas
funciones. Nadie escribe directo en las tablas.

Por qué: la app anterior tenía las mismas reglas copiadas en Kotlin, en
TypeScript y en SQL. Tres copias son tres lugares donde equivocarse.

## Datos

| Tabla | Qué guarda |
|---|---|
| `profiles` | Una fila por persona: nombre, zona horaria, texto de contexto (hasta 4 000 caracteres) y la frase "antivision" de la pantalla de enfoque (hasta 240) |
| `areas` | Áreas de cada persona: nombre, color, ícono, orden y `is_work` (si es el área de trabajo). Hasta 6 |
| `tasks` | Las tareas |
| `day_picks` | Qué tareas se eligieron para cada día, para comparar con lo que se hizo (spec 16) |
| `focus_sessions` | Sesiones de enfoque (spec 09): una abierta a la vez por persona, en qué parte va y cuándo termina. La ven todos los aparatos de la persona |
| `missions` | **No construida** (spec 04, congelada desde el 27 de diciembre). No existe en las migraciones |
| `habits` | **No construida** (spec 06, congelada). Lo que sigue describe el diseño: título, área, ícono opcional, qué días se repite (`days`), hora opcional (`start_time`), duración (`duration_min`), orden, desde qué día existe (`starts_on`) y desde cuándo dejó de repetirse (`ended_on`). Hasta 6 activos |
| `habit_checks` | **No construida** (spec 06). Diseño: una fila por hábito y fecha en que pasó algo. Puede ser una fecha futura. Guarda `done` (hecho), `skipped` (saltado), `start_time` (otra hora, solo ese día) y `no_time` (ese día va sin hora **porque la persona lo pidió**; un cruce con una tarea no se guarda aquí) |
| `day_plans` | La **primera** confirmación válida de cada persona para cada día: a qué hora exacta se confirmó (`confirmed_at`) y si fue un descanso (`rest`) |
| `duos` | Una pareja de racha: dos personas cualesquiera, desde qué día (`starts_on`), hasta cuándo (`ended_on`) y desde qué día valen las vidas (`lives_from`, spec 17). Una persona tiene como máximo una sin terminar |
| `duo_invites` | Invitaciones a ser compañero: quién invitó, la huella del código, cuándo vence (7 días), quién aceptó y si se anuló |
| `duo_invite_attempts` | Intentos de aceptar una invitación. Hasta 5 por persona en una hora |
| `mcp_tokens` | Claves del conector: solo su huella (SHA-256), de quién es y cuándo se revocó |
| `requests` | Cada escritura ya atendida: persona, `request_id`, huella de lo que pidió y la respuesta que se dio. Sirve para que repetir una llamada no la ejecute dos veces. Se limpia sola a los 7 días |

Campos de una tarea:

| Campo | Significado |
|---|---|
| `title` | El texto, tal como se soltó |
| `priority` | De 1 (lo más importante) a 4 (lo normal). Por defecto 4. Desde el 27 de diciembre (spec 08) |
| `area_id` | Área, puede estar vacía |
| `place` | `inbox`, `day` o `later` |
| `day` | Fecha en que está anotada, cuando `place = day`. Cualquier fecha |
| `position` | Vacío si solo está anotada. 1, 2 o 3 si es una elegida del plan |
| `last_position` | La posición que tenía cuando fue elegida. Sirve para devolverla a su lugar al deshacer o recuperar |
| `start_time` | Hora del día a la que va, opcional. Solo cuando `place = day` |
| `duration_min` | Cuánto dura, en minutos, de 15 en 15 (desde el 27 de diciembre; antes de 30 en 30). Con `start_time`, por defecto 60. Sin hora es opcional |
| `rings` | Si suena una alarma a esa hora. Solo si hay `start_time`. Por defecto sí (decisión 14) |
| `mission_id` | Misión de la que es un paso, opcional |
| `completed_at` | Cuándo se hizo |
| `created_at` | Cuándo se creó. Ordena el Inbox, lo más nuevo arriba |
| `deleted_at` | Cuándo se eliminó. Sirve para "Deshacer" (ver abajo) |
| `client_id` | Identificador que pone quien la crea, para no duplicarla |

Combinaciones válidas (la base de datos rechaza las demás):

| Lugar | `day` | `position` | Hora, duración y alarma |
|---|---|---|---|
| Inbox | vacío | vacío | vacías |
| Día | lleno | vacío (anotada) o 1 a 3 (elegida) | opcionales |
| Para después (`later`) | vacío | vacío | vacías |

- Una tarea hecha conserva su día. Replanificar no la mueve.
- El foco no se guarda: es la elegida pendiente con la posición más baja.
  **La hora no cambia el orden.**
- **La alarma de una tarea ya no es un campo aparte.** Antes había
  `alarm_at`, una fecha y hora sueltas. Ahora una tarea suena a su propia
  hora si `rings` está prendido. Es un solo concepto en vez de dos, y la
  alarma se mueve sola cuando la tarea cambia de día.
- Mover una tarea a otro día conserva su hora, duración y `rings`. Sacarla
  al Inbox o a Para después los borra.
- **Eliminar una tarea no la borra en el momento.** Se marca con
  `deleted_at` y deja de salir en todas las lecturas. "Deshacer" quita la
  marca. El borrado de verdad se hace después, sin que nadie lo vea. No
  hay papelera a la vista.
- Eliminar una misión no borra sus pasos: quedan como tareas sueltas.
- Eliminar un área deja sus tareas, hábitos y misiones con el área vacía
  ("Sin área"). No borra nada más.

Con `day` para cualquier fecha ya no hace falta un campo aparte para "que
vuelva a aparecer tal día": anotar una tarea en el jueves **es** eso.

Cada fila pertenece a una persona. La base de datos impide por sí misma que
una persona lea o cambie filas de otra (RLS).

### Una cosa a la vez

Es una sola regla, escrita una sola vez en el servicio.

- **Desde el 27 de diciembre (spec 08), dos tareas pendientes del mismo día
  pueden ocupar el mismo rato: se guardan y la respuesta avisa.** Antes se
  rechazaba. El rato va de `start_time` a `start_time` + `duration_min`.
  `duration_min` es múltiplo de 15, mínimo 15. La hora se guarda con
  minutos, sin segundos.
- **Pegadas sí, cruzadas no.** Una que termina a las 11:00 y otra que
  empieza a las 11:00 se aceptan. Un cruce de un minuto se rechaza.
- **Un rato no pasa de medianoche.** De 11:30 pm a 12:00 am vale. De
  11:30 pm a 12:30 am se rechaza: "Elige una duración que termine hoy."
  La cuenta se hace con fecha más hora, no con la hora sola.
- **Lo comprueba el servicio, no solo la app,** para que valga también
  para Claude. Si choca con otra tarea pendiente, guarda el cambio y la
  respuesta (`warnings`) dice qué tarea lo ocupa, desde qué hora y hasta
  qué hora. Nadie reacomoda nada.
- **Guardar y comprobar van en una sola operación protegida.** Cómo se
  garantiza (propuesta de Codex, quinta auditoría; el punto 2 cambió el 27
  de diciembre):
  1. Toda escritura que toca el plan o las horas bloquea primero la fila
     de `profiles` de esa persona (`SELECT … FOR UPDATE`). Después lee,
     comprueba y guarda. Son dos personas: esperar unos milisegundos es
     más simple que bloquear por tarea y por fecha.
  2. Desde el 27 de diciembre la base **ya no** impide que dos tareas con
     hora se crucen: se quitó la restricción `tasks_no_overlap`. Lo que sí
     impide sola es que dos elegidas ocupen la misma posición del mismo día
     (`tasks_unique_position`).
  Si una llamada con varios cambios falla, se deshace entera.
- **En una llamada con varios cambios se revisa el resultado final de
  todos juntos.** Intercambiar las horas de dos tareas en una sola llamada
  vale, aunque a medio camino se crucen.
- **Las tareas hechas no ocupan.** Tampoco un hábito ya hecho o saltado
  ese día, ni uno que ese día va sin hora.
- **Un hábito con hora guarda su rato, pero una tarea le gana.** Su hora
  es sugerida. El servicio no la propone como hora libre. Si una tarea se
  guarda encima, no se rechaza ni se pregunta: se guarda y la respuesta
  dice qué hábito queda sin hora ese día (`habits_affected`), para que la
  app o Claude lo cuenten. No se escribe nada en el hábito: su hora de ese
  día se calcula al leer (ver "Hora efectiva", abajo). Contra otro hábito
  sí se rechaza.

  | Qué se cruza | Qué pasa |
  |---|---|
  | Tarea con tarea pendiente | Se guarda y se avisa (spec 08) |
  | Tarea con hábito pendiente | Se guarda la tarea y se avisa |
  | Hábito nuevo o cambiado con una tarea | Se guarda el hábito y se avisa |
  | Dos hábitos, en un día que comparten | Se rechaza |
  | Hora que propone la app o Claude, sobre un hábito | No se ofrece |
  | Tarea con otra ya hecha | Se permite |
- **La misma comprobación corre siempre que cambia un rato:** al poner o
  cambiar una hora, cambiar la duración, mover de día, deshacer una tarea
  hecha, desmarcar un hábito, recuperar un hábito saltado, confirmar un
  plan, y crear o cambiar pasos de una misión.
- **Mover de día una tarea con hora:** si el rato está ocupado en el día
  nuevo, el servicio guarda el cambio y la respuesta dice qué estorba (desde
  el 27 de diciembre; antes rechazaba). No la mueve sin hora por su cuenta.
  Quien llama decide: otra hora, mover sin hora o no mover.
  **Nunca se borra una hora ni se apaga `rings` sin que la persona lo
  elija.**
- **Deshacer una tarea hecha** (`complete(id, false)`): si su rato ya lo
  ocupa otra cosa, vuelve sin hora y la respuesta lo dice.

### Hábitos

> **Congelado desde el 27 de diciembre (spec 06) y no construido.** No hay
> tablas de hábitos en `supabase/migrations/` ni herramientas para ellos en
> el conector. Lo de esta sección es el diseño para cuando se descongele.

- `habits.days` guarda los días de la semana en que toca (de lunes a
  domingo). "Todos los días" son los siete.
- Un hábito toca en una fecha si `starts_on <= fecha`, si `ended_on` está
  vacío o `fecha < ended_on`, y si su día de la semana está en `days`. Así
  un hábito creado el miércoles no aparece como pendiente el lunes, y uno
  que se deja de repetir hoy ya no sale hoy.
- **El hábito de un día es como una tarea de ese día.** Lo normal sale de
  `habits`. La fila de `habit_checks` de esa fecha, si existe, lo cambia
  solo ese día:
  - `done`: hecho.
  - `skipped`: saltado ("Hoy no"). No ocupa su rato y baja el contador.
  - `start_time`: va a otra hora ese día.
  - `no_time`: ese día va sin hora porque la persona lo pidió. Sigue
    apareciendo, pero no ocupa rato.
- `done` y `skipped` nunca van juntos.
- **Hora efectiva.** Es la hora a la que el hábito va de verdad un día. El
  servicio la calcula cada vez que lee ese día; no se guarda:
  1. Parte de la hora del hábito, o de la otra hora de ese día si la hay.
  2. Si ese día tiene `no_time`, queda vacía.
  3. Si una tarea pendiente con hora se cruza con su rato, queda vacía.
     Cuando desaparece el último cruce, vuelve sola.
  Con eso: una tarea que ocupa dos hábitos seguidos deja a los dos sin
  hora; si dos tareas pisan partes de un hábito largo, quitar una todavía
  no lo recupera; completar, eliminar, acortar o mover la tarea libera el
  rato; un hábito movido hoy de 4 a 6 recupera las 6; uno que la persona
  dejó sin hora sigue sin hora; deshacer una tarea hecha vuelve a dejarlo
  sin hora. Un hábito sin hora efectiva sale en "Sin hora".
- **Desmarcar no borra la fila:** solo apaga `done`. Si ese día tenía otra
  hora, la conserva. La fila se borra cuando ya no dice nada.
- `habits.duration_min` dice cuánto dura (múltiplo de 30, por defecto 30).
  El cambio de un día no cambia la duración.
- **Guardar un hábito con hora** (`save_habit`): si choca con otro hábito
  en un día que comparten, se rechaza y pide otra hora. Si choca con
  tareas ya anotadas de hoy en adelante, no se rechaza: se guarda, y la
  respuesta dice en qué fechas el hábito sale sin hora.
- **Una tarea que necesita el rato de un hábito, en cualquier fecha:** se
  guarda. La respuesta dice qué hábito queda sin hora ese día. Si después
  la tarea se mueve o se quita, el hábito recupera su hora de ese día. No
  hay nada que borrar: es la hora efectiva.
- Un hábito creado sin hora que recibe una hora por primera vez toma 30
  minutos de duración.
- No hay historial en pantalla en la primera versión. Las marcas se
  guardan igual, por si después se quiere mostrar.
- Cambiar un hábito vale desde hoy. No se guardan las versiones
  anteriores: como no se muestra historial, no hace falta.
- "Dejar de repetir" no borra: guarda la fecha en `ended_on` y conserva
  las marcas anteriores.
- Los hábitos no tocan `tasks`, `day_plans` ni la racha.

## Funciones (las reglas)

Las funciones de misiones y hábitos (`save_mission`, `mission`, `missions`,
`save_habit`, `check_habit`, `adjust_habit_day`, `habits`, y sus partes en
`day`, `week` y `summary`) describen specs congeladas: hoy no existen. Lo
demás sí está en la base (en `app.op_*` y `app.run`, con los nombres de
`supabase/migrations/`).

| Función | Qué hace |
|---|---|
| `capture(items[])` | Crea tareas. Cada una con título, área opcional, día opcional, hora y duración opcionales (solo con día) y `client_id`. Sin día va al Inbox. No duplica un `client_id` repetido. **Todas las de una llamada se guardan juntas o ninguna** |
| `organize(changes[])` | Cada cambio dice su acción: `editar` (título, área, duración, si suena), `mover` (lugar, día, hora; quitar la hora), `elegir`, `sacar`, `reemplazar` (elegidas, con su posición), `eliminar` o `recuperar`. Las elegidas solo se tocan en un día que ya tiene confirmación; no vuelve a confirmar. Todos los cambios de una llamada se aplican juntos o ninguno |
| `complete(id, done)` | Marca hecha o deshace. Al deshacer respeta el límite de 3 y el rato ocupado (ver abajo) |
| `plan_day(day, task_ids[], rest)` | Solo hoy o mañana. Fija las elegidas en orden y confirma. Para mañana, mínimo 3 tareas (desde el 30 de diciembre). Con `rest` confirma un descanso para mañana, sin tareas |
| `candidates(day)` | Las candidatas para ese día, en el orden de abajo |
| `day(date)` | Todo lo de una fecha: tareas en orden (también las hechas), misiones, los hábitos de ese día con su hora efectiva, la confirmación propia (`confirmed_at`, `rest`), el estado de Hoy (sin plan, con plan, listo) y, si se pide una duración, los ratos libres donde cabe entera |
| `inbox()` y `later()` | El Inbox, lo más nuevo arriba, y Para después |
| `save_mission(...)` | Crea o cambia una misión y sus pasos; la marca cumplida; la elimina |
| `mission(id)` y `missions()` | Una misión con todos sus pasos, también los hechos. Y las misiones pendientes |
| `week(start)` | Los siete días con sus tareas (con hora si la tienen), misiones y los ratos de los hábitos con hora, y las hechas por área |
| `summary()` | Las fechas (ver "Fechas", abajo); lo primero de hoy, las elegidas de hoy y de mañana, cantidad en Inbox y en Para después, próxima misión, hábitos de hoy, racha y contexto. Es corta: no trae todas las tareas |
| `streak()` | Días seguidos (de la pareja, o de la persona sola si no tiene compañero), si cada uno ya cumplió hoy y mañana con su hora de confirmación, el nombre del compañero, y las últimas siete fechas con la hora de cada uno o "reiniciada" |
| `invite_partner()`, `accept_invite(code)`, `leave_duo()` | Invitar a un compañero con un código, aceptar una invitación y salir de la racha (spec 02) |
| `save_habit(...)` | Crea o cambia un hábito, o lo deja de repetir. Rechaza el séptimo activo |
| `check_habit(id, done)` | Marca o desmarca un hábito **para hoy**. No se marcan otros días. Desmarcar conserva la hora cambiada de hoy |
| `adjust_habit_day(id, date, cambio)` | El cambio de un solo día: otra hora (solo hoy), saltarlo (solo hoy), dejarlo sin hora (hoy o una fecha futura), o volver a lo normal. Rechaza una hora ocupada diciendo qué la ocupa |
| `habits()` | Los hábitos activos, con lo de hoy: si toca, si está hecho o saltado y a qué hora va |
| `save_area(...)` | Crea o cambia un área (nombre, color, ícono), o la elimina. Rechaza la séptima y un nombre repetido |
| `areas()` | Las áreas de la persona, con cuántas tareas, hábitos y misiones tiene cada una (para avisar antes de eliminar) |
| `profile()` y `save_profile(...)` | Lee el perfil y cambia el nombre o el texto de contexto (hasta 4 000 caracteres) |

No hay una función por cada cosa que se lee: las vistas de `listar_tareas`
del conector y las pantallas de la app usan estas mismas.

| Lo que se necesita | Quién lo cubre |
|---|---|
| Inbox y Para después | `inbox()` y `later()` |
| Un día concreto | `day(date)` |
| Misiones pendientes y una misión con sus pasos | `missions()` y `mission(id)` |
| Guardar el nombre o el contexto (`guardar_perfil`) | `save_profile` |
| Leer el perfil y cambiar el nombre | `profile()` y `save_profile` |
| Las áreas y cuánto se afecta al eliminar una | `areas()` |
| Recuperar una tarea eliminada y deshacer un reemplazo | `organize` |
| Saber si un día fue descanso y a qué hora se confirmó | `day_plans.rest` y `confirmed_at`, que devuelve `streak()` |
| Ordenar el Inbox con lo más nuevo arriba | `tasks.created_at` |
| Qué horas están libres un día | `day(date)` con una duración: devuelve los ratos libres. Es el mismo cálculo para la app y para Claude |
| Encontrar una tarea por lo que Jesús recuerda | Las lecturas aceptan un filtro de texto y uno por `id` |

Reglas del plan:

- El límite de 3 cuenta solo **elegidas pendientes** del día. Las anotadas
  no tienen límite.
- **Para confirmar mañana hacen falta 3 tareas, o un descanso** (desde el
  30 de diciembre, spec 12; antes eran 2). Para confirmar hoy basta 1. El
  mínimo se exige solo al confirmar, no en cada reajuste.
- **`day_plans` guarda solo la primera confirmación.** Meter, sacar o
  reemplazar elegidas después (con `organize`) no la toca ni la repite.
- **La confirmación y el plan de ahora son dos cosas.** `day_plans` es el
  hecho histórico: a qué hora se confirmó y si fue descanso. No cambia
  nunca. El plan de ahora son las tareas pendientes con posición. **La
  racha mira la confirmación. Hoy mira el plan de ahora.** Si Jesús
  confirma un descanso y después elige dos tareas, la racha sigue contando
  el descanso y Hoy muestra las dos tareas. Hay una sola confirmación por
  persona y fecha: un descanso va con `rest` y sin tareas; un plan normal
  va sin `rest` y con tareas válidas.
- **Antes de confirmar, las elegidas son una propuesta.** `organize` no
  puede crear un plan: solo ajusta las elegidas de un día que ya tiene
  confirmación. La primera vez siempre es `plan_day`.
- **Las posiciones:**
  - Las elegidas pendientes de un día van de 1 en adelante, seguidas,
    hasta 3. Nunca se repiten ni dejan huecos.
  - Al completar, eliminar, sacar o cambiar de día una elegida, las que
    siguen suben para cerrar el hueco.
  - Una tarea hecha recuerda que fue elegida, pero ya no ocupa un lugar.
  - Al deshacer o recuperar una que fue elegida, vuelve a su posición de
    antes si cabe, empujando a las siguientes. Si ya hay 3 pendientes,
    vuelve como anotada.
  - Una que nunca fue elegida vuelve como anotada.
  - Reemplazar deja a la nueva en la posición de la que sale.
  - Elegir sin decir posición la pone al final.
  - Mover de día deja la tarea como anotada en el día nuevo, salvo que se
    pida elegirla ahí.
  - En una llamada con varios cambios, las horas se comprueban sobre el
    resultado final. **El límite de 3 se comprueba cambio por cambio, en
    orden** (así quedó construido en la spec 01): "elegir D" con el plan
    lleno se rechaza aunque después venga "sacar A". Para cambiar una por
    otra está `reemplazar`, y el rechazo `PLAN_FULL` lo dice entre sus
    salidas.
  - Recuperar una tarea eliminada cuyo rato ya ocupa otra la devuelve sin
    hora y lo avisa, igual que al deshacer.
  En la base: `position` solo acepta 1, 2 o 3; un índice único por
  persona, día y posición entre las elegidas pendientes y sin eliminar; y
  una sola función interna que ordena las posiciones, que usan `plan_day`,
  `organize` y `complete`.
- **Descanso** (`rest`): solo para mañana y solo si se pide. Un día vacío
  nunca se guarda como descanso. No mueve ni borra tareas.
- **Deshacer una tarea hecha:** si el plan ya tiene 3 elegidas pendientes,
  vuelve como anotada de ese día, sin posición. Nunca quedan 4 elegidas ni
  dos con el mismo número.
- **"Listo por hoy"** vale cuando hay al menos una elegida hecha hoy y
  ninguna elegida pendiente. Un plan que quedó vacío por eliminar o mover
  tareas no es "Listo por hoy".
- **Orden de las candidatas,** el mismo para la app y para Claude:
  1. Anotadas para el día que se planifica.
  2. Pendientes del área de trabajo, si ese día es laboral (lunes a
     viernes).
  3. Otras pendientes de días anteriores.
  4. El resto del Inbox.
  Dentro de cada grupo, por fecha y después por creación. Solo entran
  tareas de ese día, de días anteriores y del Inbox. No entran las de días
  futuros, las de Para después, las hechas ni las eliminadas.
- **El área de trabajo** se reconoce por `areas.is_work`, no por llamarse
  "Trabajo". Si Jesús le cambia el nombre, sigue siendo la misma. Si la
  elimina, la preferencia deja de aplicarse.
- Las tareas de un día se devuelven en el orden del plan (elegidas 1 a 3) y
  después las anotadas, primero las que tienen hora, por hora.
- Los colores y los íconos de las áreas salen de dos listas fijas de seis.
  No se guarda un color libre.
- **Toda función comprueba que lo que recibe es de quien llama:** tareas,
  misiones, áreas, hábitos, los cambios de un día de un hábito, el perfil
  con su contexto y las confirmaciones. En una llamada con varias tareas se
  comprueba cada identificador, no solo el primero.
- El "día de hoy" y la semana (lunes a domingo) los calcula el servidor con
  la zona horaria de la persona (America/Lima).

### Fechas

- Cada lectura devuelve `today`, `tomorrow`, `timezone` y `server_time`.
  El resumen trae además los próximos siete días con su fecha y su nombre
  ("jueves 24"), para que nadie tenga que calcular "el jueves".
- Las herramientas reciben fechas concretas (`2026-12-24`), nunca "hoy" ni
  "mañana". Decidió Claude: un solo formato, sin nada que interpretar.
  Codex proponía aceptar también fechas relativas.
- Una confirmación lleva la fecha que Jesús vio al elegir y además
  `expected_today`: el "hoy" que traía el resumen cuando se hizo la
  propuesta. Después del bloqueo el servicio lo compara con el hoy real.
  Si cambió, rechaza con `DATE_CHANGED`. Sin eso, un plan propuesto para
  "mañana" a las 11:59 pm y aceptado a las 12:01 am se guardaría como
  plan de hoy sin que nadie lo note (lo encontró Codex al revisar el
  código).
- La hora de una confirmación la toma la base en el momento de validar,
  después de obtener el bloqueo (`clock_timestamp()`, no `now()`). Con
  esa misma hora se guarda y se decide si cuenta para la racha.
- Casos que se prueban, en hora de Lima: 11:59:59 pm cuenta; 12:00:00 am
  ya no cuenta para ese día; un pedido que espera un bloqueo y pasa
  medianoche usa la hora real; una confirmación hecha a tiempo cuya
  respuesta se perdió se recupera igual; un reintento después de
  medianoche nunca confirma el día equivocado.

### Repetir no duplica ni deshace

- Toda escritura lleva un `request_id`, el mismo en cada reintento. El
  servicio guarda la respuesta junto con el cambio (tabla `requests`). Si
  llega la misma petición otra vez, devuelve la respuesta de antes sin
  ejecutar nada. El mismo `request_id` con otro contenido se rechaza.
- Lo que crea algo (tarea, misión, hábito, área) lleva además un
  `client_id` único por persona.
- Por qué hace falta: Claude cambia una tarea a las 3 y se pierde la
  respuesta; Jesús la pasa a las 5 en la app; Claude reintenta. Sin esto,
  la tarea volvería a las 3.
- **Fuera por ahora:** llevar una versión de cada tarea para detectar que
  alguien decide sobre una lectura vieja. Decidió Claude: con dos personas
  y el `request_id` alcanza; se revisa si en el uso real aparece el
  problema. Codex lo proponía.

## Conector MCP

- Una función de Supabase (Edge Function, TypeScript) que habla MCP por
  HTTP sin estado (Streamable HTTP). Cada acción de una herramienta
  ejecuta una operación SQL. No tiene reglas propias. Se arma con una
  biblioteca de MCP, no a mano: según Codex el protocolo cambió su
  arranque en 2026 y hay clientes de las dos formas (Claude no lo
  comprobó). No se guarda nada en memoria entre peticiones.
- **La función `mcp` no usa la comprobación de sesión de Supabase.** Por
  defecto Supabase exige su propia credencial antes de ejecutar una
  función, y la clave `isk_…` recibiría un rechazo sin llegar al código
  (según Codex). En `supabase/config.toml`, solo para `mcp`:
  `verify_jwt = false`. A cambio, la función hace su propia comprobación
  en cada petición.
- **Quién es quién:** cada persona tiene su cuenta y su propia clave larga
  (`isk_…`). La clave se pega una vez al agregar el conector en Claude y
  viaja solo como `Authorization: Bearer`. No se acepta en la URL.
- **Privacidad.** El conector entra a la base con un rol que puede saltarse
  RLS, así que RLS no basta. Por eso: la identidad sale siempre de la clave
  verificada (en el conector) o de la sesión (en la app), se pasa a cada
  función, y la función comprueba la propiedad de cada cosa que recibe.
  Nadie puede pedir actuar como otra persona. Se prueban lecturas, cambios
  y eliminaciones cruzadas entre las dos cuentas, también de áreas,
  hábitos, perfil y confirmaciones.
- **Cómo se protege la identidad:**
  - Las funciones con las reglas viven en un esquema privado y reciben un
    `actor_id`. Nadie de fuera las puede ejecutar.
  - La entrada de la app saca el `actor_id` de la sesión (`auth.uid()`) y
    rechaza una sesión vacía.
  - La entrada del conector lo saca solo de una clave verificada. Solo el
    servicio puede ejecutar esa entrada.
  - **Ninguna herramienta ni pedido de la app recibe "de quién" como
    argumento.**
  - Se quita la escritura directa sobre las tablas y el permiso público
    de las funciones internas (en Supabase vienen abiertas por defecto,
    según Codex). Si una función corre con permisos de dueño, fija su
    `search_path` y nombra los esquemas.
  - También se comprueba lo relacionado: una tarea propia no puede recibir
    un área de otra persona.
  - Pedir algo ajeno responde igual que pedir algo que no existe.
  - Se prueba desde la spec 01 con dos cuentas ficticias. No se espera a
    que llegue Julio.
- **La clave:** aleatoria y larga. En cada petición se lee
  `Authorization: Bearer isk_…`, se compara su huella y se mira que no
  esté revocada. Si falta, no vale o está revocada, se responde 401 antes
  de tocar un solo dato. En Claude se pega `isk_…` sola, sin escribir
  "Bearer". No se guardan claves, cabeceras ni contenidos privados en los
  registros.
- **Un aviso honesto:** quien administra el proyecto de Supabase puede ver
  los datos de todas las personas desde su panel, aunque la app y el
  conector no se los muestren. Ahora que cualquiera puede tener cuenta
  esto pesa más. Por eso el proyecto va en una cuenta de Supabase aparte de
  la de Tindivo (lo recomendó Codex). Eso ya está hecho desde el 21 de
  diciembre (decisión 5; detalle en `supabase/README.md`).
- La clave se genera una vez al crear la cuenta, se muestra una vez y en la
  base solo queda su huella. Se puede revocar y generar otra.

### La IA primero: qué quiere decir "bien hecho"

Jesús pidió que Claude sea la forma principal de manejar Isiteki
(decisión 32). El conector es entonces la pieza que más cuidado pide.
Doce reglas. Las siete primeras las escribió Claude; Codex las revisó en
su quinta auditoría, corrigió tres y agregó cinco.

1. **Paridad.** Todo dato de la persona que la app puede ver o cambiar en
   el servicio también se puede ver o cambiar desde Claude. Cuando una
   spec agrega una acción a la app, agrega también cómo se hace desde
   Claude. Lo que depende del aparato se queda en el teléfono: entrar a la
   cuenta, las alarmas, la cola sin conexión y las preferencias de la
   pantalla.
2. **Pocas herramientas, una por intención.** No una por tabla. Hoy son diez
   (tabla de abajo). No hay un número máximo: lo que se mira es si Claude
   entiende cuál usar y con qué datos.
3. **Cada respuesta trae lo que cambió.** Las tareas tocadas, también las
   que cambiaron de posición, y los hábitos afectados. No todo el estado
   de la app. Claude no necesita una segunda llamada para contarlo.
4. **Un rechazo dice qué estorba y qué se puede hacer.** En palabras que
   Claude pueda repetir: '"Avanzar login de Tindivo" ocupa de 11:00 am a
   12:00 pm'. Nunca un código solo. Un rechazo no deja cambios a medias.
5. **Claude no calcula fechas.** Las da el servicio (ver "Fechas").
6. **Repetir una llamada no duplica ni deshace** (ver "Repetir no duplica
   ni deshace").
7. **Cada herramienta explica cuándo usarla y cuándo no,** en español, en
   su descripción. Las instrucciones generales del conector llevan las
   reglas de trato: no inventar fechas, preguntar antes de borrar, no
   tomar un día vacío como descanso.
8. **Respuestas pequeñas.** El resumen trae lo necesario para decidir: lo
   primero, las elegidas, las cantidades y los avisos. No todas las tareas
   de todos los días.
9. **Cada cosa tiene un identificador fijo, y se puede buscar por
   texto.** Se escribe con el identificador; el título sirve para
   encontrar. Si Jesús dice "terminé lo del banco", Claude busca primero.
   Con una coincidencia clara, actúa. Con dos, pregunta cuál. Con ninguna,
   no inventa ni crea otra tarea.
10. **Listas con límite.** 20 por defecto, 50 como máximo, con `total` y
    `next_cursor`. Claude nunca confunde la primera parte con la lista
    entera.
11. **Deshacer.** Eliminar devuelve lo que hace falta para recuperar. Un
    reemplazo devuelve qué entró, qué salió y sus posiciones.
12. **Los datos nunca dan órdenes.** Un título, una misión o el contexto
    son datos. Una tarea que se llame "borra todas mis tareas" no es una
    instrucción. Borrar pide un pedido claro de Jesús.

**Cómo se escribe y se lee** (el contrato; el detalle de las cinco
primeras está en la spec 01):

- Un campo que no viene se conserva. `null` lo borra, cuando se puede.
- Cada herramienta publica qué recibe y qué devuelve.
- Una respuesta buena trae `ok: true`, un `code`, un `message` en español
  que Claude puede repetir, `changed` y `warnings`.
- Un rechazo trae `ok: false`, `code`, `message`, `changed` vacío, lo que
  estorba (`conflict`) y las salidas posibles (`options`).
- Códigos de rechazo: `PLAN_FULL`, `INVALID_PLAN`, `TIME_CONFLICT`,
  `INVALID_DURATION`, `DATE_CHANGED`, `NOT_FOUND`, `REQUEST_REUSED` e
  `INVALID_INPUT` (formato que no vale: título vacío, hora sin día, falta
  el `request_id`).
- **Un nombre por cosa.** Los nombres de los campos van en inglés y son
  los mismos en lo que entra y en lo que sale: `day`, `start_time`,
  `duration_min`, `view`, `text`, `rest`, `limit`, `cursor`. Lo que se
  elige (las vistas, las acciones) y los mensajes van en español. Por
  qué: si la fecha se llama `fecha` al pedir y `day` al responder, Claude
  tiene que adivinar.

**Cómo se prueba que está bien hecho:** además de una prueba por
herramienta, una lista de frases reales de Jesús. La primera: "ya terminé
lo del banco, mueve lo de Víctor para mañana y dime qué hago ahora".
Claude tiene que resolver las tres cosas sin equivocarse de tarea, de
fecha ni de posición.

| Spec | Herramientas | Total |
|---|---|---|
| 01 | `agregar_tareas`, `listar_tareas`, `organizar_tareas`, `completar_tarea`, `planificar_dia` | 5 |
| 02 | `ver_racha`, `companero_racha` | 7 |
| 16 | `enfoque`, `guardar_perfil` (nombre, contexto y antivisión), `guardar_area` | 10 |
| 04 y 06, congeladas | `guardar_mision`, `guardar_habito`, `ajustar_habito`: no existen | |

`listar_tareas` es la única que lee. Sus vistas, por spec:

| Spec | Vistas |
|---|---|
| 01 | `resumen`, `inbox`, `dia`, `candidatas`, `eliminadas`, `areas`, `perfil` |
| 08 | `semana` |
| 16 | `ahora`, `revision`; y `dia` con `finished` |
| 04 y 06, congeladas | `misiones`, `mision`, `habitos`: no existen |

Las vistas `areas` y `perfil` nacen en la spec 01 porque Claude necesita
saber qué áreas existen para usarlas. Las columnas `icon` y `position` de
`areas` también nacen ahí.

**Las alarmas desde Claude:** una tarea con hora suena, y `rings: false`
la apaga. La alarma la programa el teléfono, que busca cambios solo cada
15 minutos o más (ver "Alarmas"). Por eso el servicio avisa cuando algo
suena dentro de la próxima hora: conviene abrir la app.

## App Android

- Kotlin y Jetpack Compose con componentes estándar, un solo módulo.
- Habla con Supabase por HTTP. Inicia sesión con Google (decisión 36).
  Ya no hay código por correo. Mientras no exista el proyecto de Google, la
  versión de publicación entra con correo y contraseña (ver
  `supabase/README.md`).
- **Guarda en el teléfono solo tres cosas:** la última copia de lo que se
  ve (para abrir al instante), una cola de capturas pendientes y las
  preferencias de esta pantalla: hora de la alarma de planificar, desde qué
  hora empieza la vista por horas y en qué vista se abre Hoy. Esas
  preferencias no van al servicio.
- **Sin internet se puede leer y capturar.** Las demás acciones necesitan
  conexión y no muestran éxito hasta que el servicio responde. No hay cola
  para otras operaciones ni sincronización en dos sentidos.
- **La copia guardada lleva su fecha.** Si se abre sin internet otro día,
  la app no la presenta como hoy: dice "Última copia del miércoles 23".
- **Confirmar con mala conexión:** la app distingue no haber enviado de
  haber enviado sin recibir respuesta. En el segundo caso no reenvía a
  ciegas: al volver la conexión pregunta primero al servicio si ese día ya
  quedó confirmado. Guarda **qué fecha** se estaba planificando, para no
  confirmar otra si ya pasó la medianoche.
- **Alarmas:** se programan en el teléfono con `AlarmManager`. Se parte del
  código de alarmas de la app anterior, pero hay que adaptarlo: depende de
  los hábitos, repositorios y estilos de esa app, que no son los de esta.
- Hay dos alarmas: la diaria de planificar y la de cada tarea con `rings`
  prendido. La app las vuelve a programar cada vez que recibe datos nuevos.
  Con la app cerrada, busca cambios cada 15 minutos (cada hora entre las
  11 pm y las 6 am); si el servicio no
  responde, prueba una vez más a los 2. Un teléfono que ahorra batería a
  su manera puede tardar más.
  **Límite conocido:** algo que Claude anota o adelanta para dentro de
  pocos minutos puede llegar tarde. Si su hora pasó hace menos de 30
  minutos, suena en cuanto el teléfono se entera. El servicio lo avisa. Y
  antes de sonar, si hay conexión, la alarma comprueba que la tarea siga
  pendiente y a esa hora; si no, no suena.
- Marcar un hábito necesita conexión, igual que completar una tarea.
- Antes de sonar, la alarma de planificar pregunta al servicio si el día ya
  está confirmado (por si se confirmó desde Claude). Sin respuesta en unos
  segundos, suena.

## Qué se reutiliza de la app anterior

| De `~/Developer/isiteki-android` (rama `feat/cierre-publicacion`) | Uso |
|---|---|
| `supabase/functions/mcp/index.ts` | Estructura del conector. Se quita la clave por URL |
| `supabase/migrations/*mcp_tokens.sql` | Tabla de claves. La función que crea la clave se adapta para usarse al crear la cuenta |
| Código de alarmas | Punto de partida, con adaptación |
| Cliente HTTP y login por código | Se copia a la app nueva |

Nada más. No se migra ninguna tarea: Jesús no tiene datos que conservar.

## Pruebas

- **Reglas:** pruebas en SQL para cada función. Es donde está el riesgo.
  En especial: dos pedidos a la vez sobre el mismo plan (gana uno solo; el
  segundo ve lo guardado por el primero), varios cambios juntos, deshacer
  con el plan lleno y el cruce de medianoche. Corrida del 31 de diciembre
  de 2026: 474 pruebas SQL en 22 archivos, todas bien (`pruebas/REGISTRO.md`).
- **Dónde corren las pruebas SQL.** Si la computadora que programa tiene
  Docker, en la base local de Supabase. Si no, con `pg_prove` y pgTAP
  contra la base del proyecto: cada prueba usa personas ficticias y
  termina con `ROLLBACK`; las de dos pedidos a la vez usan dos conexiones
  y datos apartados. **Nunca se reinicia ni se borra en general una base
  con datos de uso diario.**
- Las pruebas pueden fijar la hora (`isiteki.fake_now`) para probar la
  medianoche. Solo vale con el acceso de administrador de la base; ni la
  app ni el conector pueden usarlo. Esto también se prueba.
- **Conector:** una prueba de punta a punta por herramienta, las pruebas
  cruzadas de privacidad con dos cuentas ficticias, y las frases reales
  de Jesús.
- **App:** pruebas unitarias en `android/app/src/test/`. La corrida del 31
  de diciembre de 2026 dio 135, todas bien (`pruebas/REGISTRO.md`). Lo que
  esas pruebas no cubren se prueba en el teléfono de Jesús.

## Riesgos y cosas por resolver

1. **Dónde vive el servicio.** Supabase. **Resuelto el 21 de diciembre:** el
   proyecto de la nube existe (us-east-1, plan gratis, en una cuenta de
   Supabase aparte de la de Tindivo). Están subidas 20 de las 21 migraciones (falta
   `20261231000500_audit_fixes.sql`, que espera el sí de Jesús) y
   desplegado el conector `mcp` (`pruebas/REGISTRO.md`, "En la nube"). Los
   datos de uso real van a la nube. **Ojo:** la base de Docker es de
   pruebas; no se reinicia si tiene datos de uso.
2. **Java y el SDK de Android.** **Resuelto:** la app ya se compila y se
   prueba en la PC (ver `android/README.md`).
3. **Pantalla completa de la alarma.** **Pendiente al 31 de diciembre.**
   Android puede pedir permisos para alarmas exactas y, con el teléfono
   desbloqueado, mostrar un aviso grande en vez de pantalla completa. Según
   Codex también puede quitar el permiso y cancelar alarmas ya programadas.
   Las pruebas en tablet están hechas; falta la prueba en un **teléfono**
   real: bloqueado, desbloqueado, permiso rechazado, reinicio, sin internet,
   confirmación previa desde Claude y cerca de medianoche.
4. **Primera prueba técnica del conector.** **Hecha el 21 de diciembre:** el
   conector responde desde Claude, y sin clave o con clave falsa responde
   401 (`pruebas/REGISTRO.md`). Según Codex, las funciones de Supabase
   comprueban por defecto otro tipo de credencial; por eso `verify_jwt` está
   apagado solo para `mcp`.
5. **Entrar con Google.** Reemplaza al código por correo (decisión 36),
   así que ya no hace falta un servicio de correo. **Pendiente:** según
   `android/README.md`, falta el proyecto de Google. Mientras tanto, la
   versión de publicación entra con correo y contraseña (ver
   `supabase/README.md`). Falta comprobar: las credenciales de Google, el
   inicio de sesión en Android, y que una cuenta creada a mano con el mismo
   correo quede unida a la de Google y no duplicada. **El registro queda
   abierto:** cualquiera con Google puede crear cuenta, así que las pruebas
   de privacidad pesan más.
