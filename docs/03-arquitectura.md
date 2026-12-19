# 3. Arquitectura

Versión 3. Incluye la auditoría de Codex (ver `AUDITORIA.md`) y, desde el
2026-12-19, Misiones y tareas anotadas en cualquier fecha.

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
| `areas` | Áreas de cada persona: nombre y color |
| `tasks` | Las tareas |
| `missions` | Las misiones: título, fecha fija, área y cuándo se cumplió |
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
| `mission_id` | Misión de la que es un paso, opcional |
| `alarm_at` | Fecha y hora de la alarma, opcional |
| `completed_at` | Cuándo se hizo |
| `client_id` | Identificador que pone quien la crea, para no duplicarla |

Combinaciones válidas (la base de datos rechaza las demás):

| Lugar | `day` | `position` |
|---|---|---|
| Inbox | vacío | vacío |
| Día | lleno | vacío (anotada) o 1 a 3 (elegida) |
| Después | vacío | vacío |

- Una tarea hecha conserva su día. Replanificar no la mueve.
- El foco no se guarda: es la elegida pendiente con la posición más baja.
- Al mover o eliminar una tarea se borra su alarma si ya no corresponde.
- Eliminar una misión no borra sus pasos: quedan como tareas sueltas.

Con `day` para cualquier fecha ya no hace falta un campo aparte para "que
vuelva a aparecer tal día": anotar una tarea en el jueves **es** eso.

Cada fila pertenece a una persona. La base de datos impide por sí misma que
una persona lea o cambie filas de otra (RLS).

## Funciones (las reglas)

| Función | Qué hace |
|---|---|
| `capture(items[])` | Crea tareas. Cada una con título, área opcional, día opcional y `client_id`. Sin día va al Inbox. No duplica un `client_id` repetido |
| `organize(changes[])` | Cambia título, área, lugar, día o alarma; saca del plan; o elimina. Todos los cambios de una llamada se aplican juntos o ninguno |
| `complete(id, done)` | Marca hecha o deshace |
| `plan_day(day, task_ids[], rest)` | Solo hoy o mañana. Fija las elegidas en orden y confirma |
| `candidates(day)` | Anotadas en ese día, pendientes de días anteriores, e Inbox |
| `save_mission(...)` | Crea o cambia una misión y sus pasos; la marca cumplida; la elimina |
| `week(start)` | Los siete días con sus tareas y misiones, y las hechas por área |
| `summary()` | Hoy, mañana, cantidad en Inbox, próxima misión, racha y contexto |
| `streak()` | Días seguidos y si cada uno ya cumplió |

- El límite de 3 cuenta solo **elegidas pendientes** del día. Las anotadas
  no tienen límite.
- El mínimo de 2 se exige solo al confirmar, no en cada reajuste.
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
- **Guarda en el teléfono solo dos cosas:** la última copia de lo que se ve
  (para abrir al instante) y una cola de capturas pendientes.
- **Sin internet se puede leer y capturar.** Las demás acciones necesitan
  conexión y no muestran éxito hasta que el servicio responde. No hay cola
  para otras operaciones ni sincronización en dos sentidos.
- **Alarmas:** se programan en el teléfono con `AlarmManager`. Se parte del
  código de alarmas de la app anterior, pero hay que adaptarlo: depende de
  hábitos, repositorios y estilos de esa app.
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
- **App:** pruebas solo de la cola de capturas y de cuándo suena una
  alarma. Lo demás se prueba en el teléfono de Jesús.

## Riesgos y cosas por resolver

1. **Dónde vive el servicio.** Jesús ya tiene dos proyectos en Supabase y
   el plan gratis permite dos activos, contando todas sus organizaciones.
   Crear otra organización gratis no lo resuelve. Opciones reales: pagar, o
   pausar `tindivo-dev`. No se mezclan los datos de Isiteki con Tindivo.
   **Bloquea el día 1.** Claude no pudo comprobar el plan actual: la
   consulta a Supabase no respondió.
2. **Esta Mac no tiene Java ni el SDK de Android.** Hay que instalarlos
   antes del día 3.
3. **Pantalla completa de la alarma.** Android puede pedir permisos para
   alarmas exactas y, con el teléfono desbloqueado, mostrar un aviso grande
   en vez de pantalla completa. Se prueba en el teléfono real el día 4.
4. **Primera prueba técnica del día 1:** conectar un conector mínimo desde
   Claude con la clave, antes de escribir el resto.
