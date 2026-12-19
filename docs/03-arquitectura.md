# 3. Arquitectura

Versión 4 (2026-12-19). Incluye la auditoría de Codex (ver `AUDITORIA.md`),
Misiones, tareas anotadas en cualquier fecha y lo que Jesús pidió al ver el
diseño: hora en las tareas, hábitos y áreas que se pueden cambiar.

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
| `areas` | Áreas de cada persona: nombre, color, ícono y orden. Hasta 6 |
| `tasks` | Las tareas |
| `missions` | Las misiones: título, fecha fija, área y cuándo se cumplió |
| `habits` | Los hábitos: título, área, ícono opcional, qué días se repite, hora opcional, orden y desde cuándo dejó de repetirse. Hasta 6 activos |
| `habit_checks` | Una fila por hábito y por día en que pasó algo: se marcó hecho, se movió de hora solo ese día (`start_time`) o se saltó (`skipped`) |
| `day_plans` | La **primera** confirmación válida de cada persona para cada día |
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
- **Dos tareas pendientes del mismo día no pueden ocupar el mismo rato.**
  El rato va de `start_time` a `start_time` + `duration_min`. Lo comprueba
  el servicio al guardar, no solo la app, para que valga también para
  Claude. Si choca, rechaza el cambio y devuelve qué tarea ocupa ese rato y
  hasta qué hora. Nadie reacomoda nada. Las tareas hechas no ocupan.
  `duration_min` es múltiplo de 30, mínimo 30.
- **Un hábito con hora ocupa su rato** (su hora de ese día más
  `duration_min`), los días de `habits.days`, salvo que ya esté marcado o
  saltado ese día. La comprobación de
  arriba lo cuenta igual que a una tarea. `save_habit` hace la misma
  comprobación contra otros hábitos y contra las tareas pendientes de hoy
  en adelante, y rechaza diciendo qué lo ocupa.
- Al cambiar de día una tarea con hora, si el rato está ocupado en el día
  nuevo, la tarea se mueve sin hora y la respuesta lo dice.
- Eliminar una misión no borra sus pasos: quedan como tareas sueltas.
- Eliminar un área deja sus tareas, hábitos y misiones con el área vacía
  ("Sin área"). No borra nada más.

Hábitos:

- `habits.days` guarda los días de la semana en que toca (de lunes a
  domingo). "Todos los días" son los siete.
- Un hábito está hecho en un día si su fila de `habit_checks` dice `done`.
- **El hábito de un día es como una tarea de ese día.** Su hora es la de
  `habit_checks.start_time` si existe y, si no, la de `habits.start_time`.
  `habits.duration_min` dice cuánto dura (múltiplo de 30, por defecto 30).
  Si la fila dice `skipped`, ese día no aparece ni ocupa su rato.
  Desmarcar borra la fila.
- No hay filas para los días no hechos ni contador de racha: lo que se ve
  en pantalla se calcula con `days` y las marcas.
- "Dejar de repetir" no borra: guarda la fecha en `archived_at` y conserva
  las marcas anteriores.
- Los hábitos no tocan `tasks`, `day_plans` ni la racha.

Con `day` para cualquier fecha ya no hace falta un campo aparte para "que
vuelva a aparecer tal día": anotar una tarea en el jueves **es** eso.

Cada fila pertenece a una persona. La base de datos impide por sí misma que
una persona lea o cambie filas de otra (RLS).

## Funciones (las reglas)

| Función | Qué hace |
|---|---|
| `capture(items[])` | Crea tareas. Cada una con título, área opcional, día opcional, hora y duración opcionales (solo con día) y `client_id`. Sin día va al Inbox. No duplica un `client_id` repetido |
| `organize(changes[])` | Cambia título, área, lugar, día, hora, duración o si suena; saca del plan; o elimina. Todos los cambios de una llamada se aplican juntos o ninguno |
| `complete(id, done)` | Marca hecha o deshace |
| `plan_day(day, task_ids[], rest)` | Solo hoy o mañana. Fija las elegidas en orden y confirma |
| `candidates(day)` | Anotadas en ese día, pendientes de días anteriores, e Inbox |
| `save_mission(...)` | Crea o cambia una misión y sus pasos; la marca cumplida; la elimina |
| `week(start)` | Los siete días con sus tareas (con hora si la tienen) y misiones, y las hechas por área |
| `summary()` | Hoy, mañana, cantidad en Inbox y en Para después, próxima misión, hábitos de hoy, racha y contexto |
| `streak()` | Días seguidos y si cada uno ya cumplió |
| `save_habit(...)` | Crea o cambia un hábito, o lo deja de repetir. Rechaza el séptimo activo |
| `check_habit(id, done)` | Marca o desmarca un hábito **para hoy**. No se marcan otros días |
| `adjust_habit_today(id, start_time \| skipped)` | Mueve la hora del hábito solo por hoy, o lo salta hoy. Rechaza una hora ocupada diciendo qué la ocupa |
| `habits()` | Los hábitos activos con sus marcas de esta semana |
| `save_area(...)` | Crea o cambia un área (nombre, color, ícono), o la elimina. Rechaza la séptima |

- El límite de 3 cuenta solo **elegidas pendientes** del día. Las anotadas
  no tienen límite.
- El mínimo de 2 se exige solo al confirmar, no en cada reajuste.
- Las tareas de un día se devuelven en el orden del plan (elegidas 1 a 3) y
  después las anotadas, primero las que tienen hora, por hora.
- Los colores y los íconos de las áreas salen de dos listas fijas de seis.
  No se guarda un color libre.
- Toda función comprueba que las tareas y misiones que recibe son de quien
  llama.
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
  verificada, se pasa a cada función, y la función comprueba la propiedad
  de cada tarea. Se prueban lecturas, cambios y eliminaciones cruzadas
  entre las dos cuentas.
- La clave se genera una vez al crear la cuenta, se muestra una vez y en la
  base solo queda su huella. Se puede revocar y generar otra.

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
- **Alarmas:** se programan en el teléfono con `AlarmManager`. Se parte del
  código de alarmas de la app anterior, pero hay que adaptarlo: depende de
  los hábitos, repositorios y estilos de esa app, que no son los de esta.
- Hay dos alarmas: la diaria de planificar y la de cada tarea con `rings`
  prendido. La app las vuelve a programar cada vez que recibe datos nuevos.
  **Límite conocido:** si Claude cambia la hora de una tarea, el teléfono
  se entera recién al abrir la app.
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
   en vez de pantalla completa. Se prueba en el teléfono real el día 4.
4. **Primera prueba técnica del día 1:** conectar un conector mínimo desde
   Claude con la clave, antes de escribir el resto.
