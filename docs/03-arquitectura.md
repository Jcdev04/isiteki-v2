# 3. Arquitectura

Versión 5 (2026-12-19). Incluye las auditorías de Codex (ver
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
| `profiles` | Una fila por persona: nombre, zona horaria, texto de contexto |
| `areas` | Áreas de cada persona: nombre, color, ícono, orden y `is_work` (si es el área de trabajo). Hasta 6 |
| `tasks` | Las tareas |
| `missions` | Las misiones: título, fecha fija, área y cuándo se cumplió |
| `habits` | Los hábitos: título, área, ícono opcional, qué días se repite (`days`), hora opcional (`start_time`), duración (`duration_min`), orden, desde qué día existe (`starts_on`) y desde cuándo dejó de repetirse (`ended_on`). Hasta 6 activos |
| `habit_checks` | Una fila por hábito y fecha en que pasó algo. Puede ser una fecha futura. Guarda `done` (hecho), `skipped` (saltado), `start_time` (otra hora, solo ese día) y `no_time` (ese día va sin hora) |
| `day_plans` | La **primera** confirmación válida de cada persona para cada día: a qué hora exacta se confirmó (`confirmed_at`) y si fue un descanso (`rest`) |
| `duos` | La pareja de la racha (Jesús y Julio) y desde qué día existe |
| `mcp_tokens` | Claves del conector, guardadas solo como huella (hash) |

Campos de una tarea:

| Campo | Significado |
|---|---|
| `title` | El texto, tal como se soltó |
| `area_id` | Área, puede estar vacía |
| `place` | `inbox`, `day` o `later` |
| `day` | Fecha en que está anotada, cuando `place = day`. Cualquier fecha |
| `position` | Vacío si solo está anotada. 1, 2 o 3 si es una elegida del plan |
| `start_time` | Hora del día a la que va, opcional. Solo cuando `place = day` |
| `duration_min` | Cuánto dura, en minutos. Solo si hay `start_time`. Por defecto 60 |
| `rings` | Si suena una alarma a esa hora. Solo si hay `start_time`. Por defecto no |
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

- **Dos cosas pendientes del mismo día no pueden ocupar el mismo rato.**
  El rato va de `start_time` a `start_time` + `duration_min`.
  `duration_min` es múltiplo de 30, mínimo 30.
- **Pegadas sí, cruzadas no.** Una que termina a las 11:00 y otra que
  empieza a las 11:00 se aceptan. Un cruce de un minuto se rechaza.
- **Un rato no pasa de medianoche.** Si `start_time` + `duration_min` se
  pasa del día, se rechaza: "Elige una duración que termine hoy."
- **Lo comprueba el servicio, no solo la app,** para que valga también
  para Claude. Si choca, rechaza el cambio y devuelve qué lo ocupa (tarea o
  hábito), desde qué hora y hasta qué hora. Nadie reacomoda nada.
- **Comprobar y guardar es una sola operación protegida.** Si la app y
  Claude piden la misma hora al mismo tiempo, una gana y la otra recibe el
  aviso. Nunca quedan las dos guardadas.
- **En una llamada con varios cambios se revisa el resultado final de
  todos juntos.** Intercambiar las horas de dos tareas en una sola llamada
  vale, aunque a medio camino se crucen.
- **Las tareas hechas no ocupan.** Tampoco un hábito ya hecho o saltado
  ese día, ni uno que ese día va sin hora.
- **Un hábito con hora guarda su rato, pero una tarea le gana.** Su hora
  es sugerida. El servicio no la propone como hora libre. Si una tarea se
  guarda encima, no se rechaza: en la misma operación el hábito queda
  `no_time` esa fecha y la respuesta lo dice (`habit_moved`), para que la
  app o Claude lo cuenten. Contra otro hábito sí se rechaza.
- **La misma comprobación corre siempre que cambia un rato:** al poner o
  cambiar una hora, cambiar la duración, mover de día, deshacer una tarea
  hecha, desmarcar un hábito, recuperar un hábito saltado, confirmar un
  plan, y crear o cambiar pasos de una misión.
- **Mover de día una tarea con hora:** si el rato está ocupado en el día
  nuevo, el servicio rechaza y dice qué estorba. No la mueve sin hora por
  su cuenta. Quien llama decide: otra hora, mover sin hora o no mover.
  **Nunca se borra una hora ni se apaga `rings` sin que la persona lo
  elija.**
- **Deshacer una tarea hecha** (`complete(id, false)`): si su rato ya lo
  ocupa otra cosa, vuelve sin hora y la respuesta lo dice.

### Hábitos

- `habits.days` guarda los días de la semana en que toca (de lunes a
  domingo). "Todos los días" son los siete.
- Un hábito toca en una fecha si esa fecha está entre `starts_on` y
  `ended_on` y su día de la semana está en `days`. Así un hábito creado el
  miércoles no aparece como pendiente el lunes.
- **El hábito de un día es como una tarea de ese día.** Lo normal sale de
  `habits`. La fila de `habit_checks` de esa fecha, si existe, lo cambia
  solo ese día:
  - `done`: hecho.
  - `skipped`: saltado ("Hoy no"). No ocupa su rato y baja el contador.
  - `start_time`: va a otra hora ese día.
  - `no_time`: ese día va sin hora. Sigue apareciendo, pero no ocupa rato.
- `done` y `skipped` nunca van juntos.
- **Desmarcar no borra la fila:** solo apaga `done`. Si ese día tenía otra
  hora, la conserva. La fila se borra cuando ya no dice nada.
- `habits.duration_min` dice cuánto dura (múltiplo de 30, por defecto 30).
  El cambio de un día no cambia la duración.
- **Guardar un hábito con hora** (`save_habit`): si choca con otro hábito
  en un día que comparten, se rechaza y pide otra hora. Si choca con
  tareas ya anotadas de hoy en adelante, no se rechaza: se guarda, esas
  fechas quedan con `no_time` y la respuesta dice cuáles.
- **Una tarea que necesita el rato de un hábito, en cualquier fecha:** se
  guarda. El hábito queda `no_time` esa fecha, en la misma operación, y la
  respuesta dice qué hábito fue. Si después la tarea se mueve o se quita,
  el hábito recupera su hora de ese día.
- No hay historial en pantalla en la primera versión. Las marcas se
  guardan igual, por si después se quiere mostrar.
- Cambiar un hábito vale desde hoy. No se guardan las versiones
  anteriores: como no se muestra historial, no hace falta.
- "Dejar de repetir" no borra: guarda la fecha en `ended_on` y conserva
  las marcas anteriores.
- Los hábitos no tocan `tasks`, `day_plans` ni la racha.

## Funciones (las reglas)

| Función | Qué hace |
|---|---|
| `capture(items[])` | Crea tareas. Cada una con título, área opcional, día opcional, hora y duración opcionales (solo con día) y `client_id`. Sin día va al Inbox. No duplica un `client_id` repetido. Igual que `organize`, puede dejar un hábito sin hora en esa fecha para hacerle sitio |
| `organize(changes[])` | Cambia título, área, lugar, día, hora, duración o si suena. **Mete, saca o reemplaza elegidas** (con su posición) sin volver a confirmar. Elimina y recupera lo eliminado. Puede dejar un hábito sin hora en una fecha, para hacerle sitio a una tarea. Todos los cambios de una llamada se aplican juntos o ninguno |
| `complete(id, done)` | Marca hecha o deshace. Al deshacer respeta el límite de 3 y el rato ocupado (ver abajo) |
| `plan_day(day, task_ids[], rest)` | Solo hoy o mañana. Fija las elegidas en orden y confirma. Con `rest` confirma un descanso para mañana, sin tareas |
| `candidates(day)` | Las candidatas para ese día, en el orden de abajo |
| `day(date)` | Todo lo de una fecha: tareas en orden, misiones, y los ratos que ocupan los hábitos ese día |
| `inbox()` y `later()` | El Inbox, lo más nuevo arriba, y Para después |
| `save_mission(...)` | Crea o cambia una misión y sus pasos; la marca cumplida; la elimina |
| `mission(id)` y `missions()` | Una misión con todos sus pasos, también los hechos. Y las misiones pendientes |
| `week(start)` | Los siete días con sus tareas (con hora si la tienen), misiones y los ratos de los hábitos con hora, y las hechas por área |
| `summary()` | Hoy, mañana, cantidad en Inbox y en Para después, próxima misión, hábitos de hoy, racha y contexto |
| `streak()` | Días seguidos, si cada uno ya cumplió hoy y mañana con su hora de confirmación, y las últimas siete fechas con la hora de cada uno o "reiniciada" |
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
| Guardar el contexto (`guardar_contexto`) | `save_profile` |
| Leer el perfil y cambiar el nombre | `profile()` y `save_profile` |
| Las áreas y cuánto se afecta al eliminar una | `areas()` |
| Recuperar una tarea eliminada y deshacer un reemplazo | `organize` |
| Saber si un día fue descanso y a qué hora se confirmó | `day_plans.rest` y `confirmed_at`, que devuelve `streak()` |
| Ordenar el Inbox con lo más nuevo arriba | `tasks.created_at` |
| Qué horas están libres un día | `day(date)` y `week(start)`, que traen los ratos de los hábitos |

Reglas del plan:

- El límite de 3 cuenta solo **elegidas pendientes** del día. Las anotadas
  no tienen límite.
- **Para confirmar mañana hacen falta 2 tareas, o un descanso.** Para
  confirmar hoy basta 1. El mínimo se exige solo al confirmar, no en cada
  reajuste.
- **`day_plans` guarda solo la primera confirmación.** Meter, sacar o
  reemplazar elegidas después (con `organize`) no la toca ni la repite.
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
  Dentro de cada grupo, por fecha y después por creación.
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

## Conector MCP

- Una función de Supabase (Edge Function, TypeScript) que habla MCP por
  HTTP sin estado. Cada herramienta llama a una función SQL. No tiene
  reglas propias.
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
- **Un aviso honesto:** quien administra el proyecto de Supabase puede ver
  los datos desde su panel. La cuenta la da Julio, así que Julio podría ver
  las tareas de Jesús ahí, aunque la app y el conector no se lo muestren.
  Si eso importa, la salida es que el proyecto esté a nombre de Jesús.
  No está decidido: la cuenta la da Julio (decisión 5).
- La clave se genera una vez al crear la cuenta, se muestra una vez y en la
  base solo queda su huella. Se puede revocar y generar otra.

### La IA primero: qué quiere decir "bien hecho"

Jesús pidió que Claude sea la forma principal de manejar Isiteki
(decisión 32). El conector es entonces la pieza que más cuidado pide.
Siete reglas:

1. **Paridad.** Todo lo que hace la app tiene su herramienta. Cuando una
   spec agrega una acción a la app, agrega también cómo se hace desde
   Claude. Excepciones: entrar a la cuenta y prender una alarma, que
   viven en el teléfono.
2. **Pocas herramientas, una por intención.** No una por tabla. Hoy son
   once (tabla de abajo). Si pasan de doce, se revisa antes de agregar.
3. **Cada respuesta trae cómo quedó todo.** Después de un cambio, la
   herramienta devuelve las tareas tocadas con su lugar, día, hora y
   posición. Claude no necesita una segunda llamada para contarlo.
4. **Un rechazo dice qué estorba y qué se puede hacer.** En palabras que
   Claude pueda repetir: '"Avanzar login de Tindivo" ocupa de 11:00 am a
   12:00 pm'. Nunca un código solo.
5. **Claude no calcula fechas.** La vista `resumen` trae la fecha de hoy,
   el día de la semana y la zona horaria de la persona. "Hoy" y "mañana"
   salen de ahí.
6. **Repetir una llamada no duplica.** Si Claude reintenta, el resultado
   es el mismo. Lo que crea algo (una tarea, un hábito, una misión) lleva
   un `client_id` y repetirlo no crea otro. Un área con nombre repetido ya
   se rechaza. Los demás cambios dan igual si se repiten.
7. **Cada herramienta explica cuándo usarla y cuándo no,** en español, en
   su descripción. Las instrucciones generales del conector llevan las
   reglas de trato: no inventar fechas, preguntar antes de borrar, no
   tomar un día vacío como descanso.

| Spec | Herramientas | Total |
|---|---|---|
| 01 | `agregar_tareas`, `listar_tareas`, `organizar_tareas`, `completar_tarea`, `planificar_dia` | 5 |
| 02 | `ver_racha` | 6 |
| 04 | `guardar_mision` | 7 |
| 05 | `guardar_contexto` | 8 |
| 06 | `guardar_habito`, `ajustar_habito` | 10 |
| 07 | `guardar_area` | 11 |

**Lo que Claude todavía no puede:** prender la alarma de una tarea. La
alarma la programa el teléfono, y el teléfono no se entera de un cambio
hasta que se abre la app. Es la excepción que más se va a notar; se
revisa después de la primera semana de uso.

## App Android

- Kotlin y Jetpack Compose con componentes estándar, un solo módulo.
- Habla con Supabase por HTTP. Inicia sesión con un código que llega al
  correo.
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
  **Límite conocido y aceptado en la primera versión:** si Claude cambia
  la hora de una tarea, el teléfono se entera recién al abrir la app. Por
  eso Claude lo dice: "Abre Isiteki para actualizar la alarma del
  teléfono." Y antes de sonar, si hay conexión, la alarma comprueba que la
  tarea siga pendiente y a esa hora; si no, no suena. Eso evita alarmas
  viejas, pero no hace sonar una que se adelantó.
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
  En especial: dos pedidos a la vez por la misma hora (gana uno solo),
  varios cambios juntos, deshacer con el plan lleno y el cruce de
  medianoche.
- **Conector:** una prueba de punta a punta por herramienta, y las pruebas
  cruzadas de privacidad.
- **App:** pruebas solo de la cola de capturas, de cuándo suena una
  alarma y de dónde cae cada bloque en la vista por horas. Lo demás se
  prueba en el teléfono de Jesús.

## Riesgos y cosas por resolver

1. **Dónde vive el servicio.** Decidido por Jesús (2026-12-19): Supabase,
   en una cuenta que le dará Julio. No se usa la organización donde están
   `tindivo-dev` y `tindivo-prod`. **El día 1 espera a esa cuenta.** El
   conector MCP se conecta después, sobre ella.
2. **Esta Mac no tiene Java ni el SDK de Android.** Hay que instalarlos
   antes del día 3.
3. **Pantalla completa de la alarma.** Android puede pedir permisos para
   alarmas exactas y, con el teléfono desbloqueado, mostrar un aviso grande
   en vez de pantalla completa. Según Codex también puede quitar el
   permiso y cancelar alarmas ya programadas. **Se prueba en el teléfono
   real antes del día 3,** no el día 4: bloqueado, desbloqueado, permiso
   rechazado, reinicio, sin internet, confirmación previa desde Claude y
   cerca de medianoche.
4. **Primera prueba técnica del día 1:** conectar un conector mínimo desde
   Claude con la clave, antes de escribir el resto. Incluye comprobar que
   la función de Supabase acepta la clave propia de Isiteki y la valida
   antes de tocar cualquier dato (según Codex, esas funciones comprueban
   por defecto otro tipo de credencial).
5. **El correo con el código.** Según la documentación de Supabase que
   revisó Codex (Claude no lo comprobó): el correo que viene por defecto
   solo envía a miembros del proyecto, tiene un límite bajo de envíos por
   hora y manda un enlace, no un código. Hay que configurar un servicio de
   correo propio y el formato de código de seis números, y limitar el
   registro a las dos cuentas. Se prueba con los dos correos reales antes
   del día 3.
