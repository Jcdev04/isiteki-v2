# 3. Arquitectura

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

Las reglas de `02-producto.md` (máximo de tareas por día, qué cuenta para
la racha, a dónde vuelve una tarea) se escriben **una sola vez**, como
funciones SQL en la base de datos. La app, el conector y la futura web
llaman a esas funciones. Nadie escribe directo en las tablas.

Por qué: la app anterior tenía las mismas reglas copiadas en Kotlin, en
TypeScript y en SQL. Tres copias son tres lugares donde equivocarse. Con una
sola copia, la web futura sale casi gratis.

## Datos

| Tabla | Qué guarda |
|---|---|
| `profiles` | Una fila por persona: nombre, zona horaria, texto de contexto |
| `areas` | Áreas de cada persona: nombre y color |
| `tasks` | Las tareas |
| `day_plans` | Un registro por persona y día cuando confirma su plan |
| `duos` | La pareja de la racha (Jesús y Julio) |
| `deliveries` | Entregas con fecha (spec 04) |
| `mcp_tokens` | Claves del conector, guardadas solo como huella (hash) |

Campos de una tarea:

| Campo | Significado |
|---|---|
| `title` | El texto, tal como se soltó |
| `area_id` | Área, puede estar vacía |
| `place` | `inbox`, `day` o `later` |
| `day` | Fecha, cuando `place = day` |
| `position` | Orden dentro del día. 1 es lo primero |
| `show_on` | Fecha opcional en que una tarea de Después vuelve a aparecer |
| `alarm_at` | Fecha y hora de la alarma, opcional |
| `delivery_id` | Entrega a la que pertenece, opcional |
| `completed_at` | Cuándo se hizo |

Cada fila pertenece a una persona. La base de datos impide por sí misma que
una persona lea o cambie filas de otra (RLS).

## Funciones (las reglas)

| Función | Qué hace |
|---|---|
| `capture(titles[])` | Crea tareas en el Inbox |
| `organize(changes[])` | Cambia título, área, lugar, fecha o alarma; o elimina. Varias tareas a la vez |
| `complete(id)` / `uncomplete(id)` | Marca hecha / deshace |
| `plan_day(day, task_ids[])` | Fija las 2 o 3 tareas del día en orden y confirma |
| `summary()` | Lo de hoy, lo de mañana, cuántas hay en Inbox, entregas cercanas, racha |
| `streak()` | Días seguidos y si cada uno ya cumplió |

El "día de hoy" siempre lo calcula el servidor con la zona horaria de la
persona (America/Lima). El teléfono no decide qué día es.

## Conector MCP

- Una función de Supabase (Edge Function, TypeScript) que habla MCP por
  HTTP sin estado.
- Cada herramienta llama a una de las funciones SQL de arriba. No tiene
  reglas propias.
- **Quién es quién:** cada persona tiene su propia cuenta en el servicio y
  su propia clave larga (`isk_…`). La clave se pega una vez al agregar el
  conector en Claude y viaja como `Authorization: Bearer`. Con la clave el
  servicio sabe si es Jesús o Julio.
- La clave se genera una vez, se muestra una vez y en la base solo queda su
  huella. Se puede revocar y generar otra.

## App Android

- Kotlin y Jetpack Compose, un solo módulo, sin framework de inyección.
- Habla con Supabase por HTTP. Inicia sesión con un código que llega al
  correo.
- **Guarda en el teléfono solo dos cosas:** la última copia de lo que se ve
  (para abrir al instante) y una cola de capturas pendientes (para que
  capturar funcione sin internet). No hay sincronización completa en dos
  sentidos: es la parte que más código y más errores tenía en la app
  anterior.
- **Alarmas:** se programan en el teléfono con `AlarmManager` (alarma
  exacta, pantalla completa). Se copia y adapta el código de alarmas de la
  app anterior (`AlarmReminderScheduler`, `AlarmActivity`, `BootAlarmStore`,
  `AlarmRules`), que ya funciona.
- La app se actualiza al abrirla y cada cierto tiempo en segundo plano, para
  enterarse de alarmas creadas desde Claude.

## Qué se reutiliza de la app anterior

| De `~/Developer/isiteki-android` (rama `feat/cierre-publicacion`) | Uso |
|---|---|
| `supabase/functions/mcp/index.ts` | Estructura del conector y manejo de la clave |
| `supabase/migrations/*mcp_tokens.sql` | Tabla y funciones de claves |
| Código de alarmas | Se copia a la app nueva |
| Cliente HTTP y login por código | Se copia a la app nueva |

Nada más. No se migra ninguna tarea: Jesús no tiene datos que conservar.

## Pruebas

- **Reglas:** pruebas en SQL para cada función (límites del día, racha,
  que una persona no vea lo de otra). Es donde está el riesgo.
- **Conector:** una prueba de punta a punta por herramienta.
- **App:** pruebas solo de la lógica que no sea pantalla. Lo demás se prueba
  en el teléfono de Jesús al final de cada spec.

## Riesgos y cosas por resolver

1. **Tercer proyecto de Supabase.** Jesús ya tiene dos (`tindivo-dev`,
   `tindivo-prod`) y el plan gratis suele permitir dos activos. Opciones:
   pagar el plan, pausar `tindivo-dev`, o usar otra organización gratis. Se
   decide antes de la spec 01; Claude le muestra el costo a Jesús antes de
   crear nada.
2. **Esta Mac no tiene Java ni el SDK de Android.** Hay que instalarlos
   antes de la spec 03, o compilar en la máquina con Windows.
3. **Alarmas creadas desde Claude.** El teléfono se entera al abrir la app o
   en la actualización de fondo (cada 15 a 30 minutos). Una alarma puesta
   desde el chat para dentro de 10 minutos puede no sonar. Se acepta en esta
   versión.
4. **Cuenta de Claude de Julio.** Ver decisión 4 en `02-producto.md`.
