# Spec 01 · Servicio y conector de Claude

**Rama:** `spec/01-servicio` · **Duración:** 1 día · **Cubre:** R1, R3, R4, R8

## Objetivo

Que Jesús pueda soltar, limpiar y planificar desde un chat de Claude en su
teléfono, la misma noche en que se termina esta spec. Sin app todavía.

## Qué puede hacer Jesús al terminar

1. Le dicta a Claude: "tengo que pagar el recibo, revisar el PR de Víctor,
   comprar pasajes y avanzar el login de Tindivo". Aparecen cuatro tareas en
   su Inbox, cada una con un área propuesta.
2. Dice "limpiemos mi inbox". Claude le muestra lo que hay, le pregunta lo
   que no está claro y deja cada cosa en Mañana, Después o eliminada.
3. Dice "planifica mañana". Claude le propone 2 o 3 tareas, le pregunta cuál
   va primero y confirma el día.
4. A la mañana siguiente pregunta "¿qué me toca?" y ve lo primero arriba.
5. Dice "ya terminé el PR" y la tarea queda hecha.

## Alcance

### Base de datos

- Tablas `profiles`, `areas`, `tasks`, `day_plans`, `mcp_tokens` (ver
  `03-arquitectura.md`).
- RLS en todas: cada persona solo ve lo suyo.
- Al crear una persona se le crean las cuatro áreas de Jesús por defecto
  (Trabajo, Tindivo, Finanzas, Personal).

### Funciones SQL

| Función | Reglas que aplica |
|---|---|
| `capture(titles[])` | Crea en Inbox. Título de 1 a 200 caracteres. Rechaza la lista si trae más de 30 |
| `organize(changes[])` | Por tarea: título, área, lugar (`inbox`, `day`, `later`), fecha, alarma, o eliminar. Si el día destino ya tiene 3, rechaza ese cambio y dice por qué |
| `complete(id)`, `uncomplete(id)` | Marca y deshace |
| `plan_day(day, task_ids[])` | Solo hoy o mañana. Entre 2 y 3 tareas. Las pone en ese día en el orden dado, devuelve al Inbox las que estaban en ese día y no vinieron, y guarda la confirmación en `day_plans` |
| `summary()` | Lo de hoy, lo de mañana, pendientes de días pasados, cantidad en Inbox |

### Herramientas del conector

| Herramienta | Llama a | Notas |
|---|---|---|
| `agregar_tareas` | `capture` | Recibe una lista. Claude parte lo dictado en tareas |
| `listar_tareas` | lectura | `vista`: `resumen`, `inbox`, `hoy`, `manana`, `despues` |
| `organizar_tareas` | `organize` | Varias tareas en una llamada, para limpiar el Inbox de una vez |
| `completar_tarea` | `complete` | |
| `planificar_dia` | `plan_day` | |

Cinco herramientas. Cada descripción le dice a Claude cuándo usarla y le
pide dos cosas: no inventar fechas y preguntar cuál va primero.

### Acceso

- Cuenta de Jesús creada a mano en Supabase.
- Una clave `isk_…` generada con una función SQL. Se muestra una sola vez
  en la terminal de Jesús, nunca en el chat ni en el repositorio.
- Jesús agrega el conector en Claude con la URL y la clave.

## Fuera de esta spec

Racha, Julio, entregas, contexto, alarmas, app.

## Pasos

1. Crear el proyecto de Supabase (con el sí de Jesús al costo).
2. Migración con tablas y RLS.
3. Funciones SQL y sus pruebas.
4. Conector con las cinco herramientas.
5. Desplegar, crear la cuenta y la clave de Jesús.
6. Jesús agrega el conector y hace los cinco puntos de arriba.

## Cómo se prueba

- Pruebas SQL: límite de 3 por día, mínimo de 2 al planificar, una persona
  no lee tareas de otra, `plan_day` devuelve al Inbox lo que sobró.
- Prueba de punta a punta de cada herramienta contra el proyecto real.
- Prueba final: los cinco puntos, hechos por Jesús desde su teléfono.

## Preguntas abiertas

1. ¿Dónde se crea el proyecto de Supabase? (riesgo 1 de arquitectura)
2. ¿Qué pasa si Jesús planifica mañana y solo tiene una tarea? Propuesta:
   Claude le pregunta por una segunda; el servicio no confirma con una sola.
