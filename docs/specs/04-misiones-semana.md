# Spec 04 · Misiones y Semana

**Rama:** `spec/04-misiones` · **Día 5** · **Cubre:** R7, R11, R12 y completa R10

## Objetivo

Que una fecha importante no vuelva a aparecer recién el día anterior, y que
Jesús pueda ver su semana de un vistazo en el teléfono para revisarla, no
comprometerse de más y saber a qué le está dando su tiempo.

## Qué puede hacer Jesús al terminar

1. Le dice a Claude "el sábado es el cumpleaños de Juan". Claude pregunta
   qué hay que hacer antes y crea la misión con "Comprar regalo" el jueves.
2. Le dice "el viernes entrego el bot, falta el flujo de pagos, probarlo y
   la demo". Claude propone repartir los tres pasos de martes a jueves, le
   muestra el reparto y, cuando Jesús dice que sí, lo guarda.
3. Abre **Semana** en la app y ve los siete días con sus misiones y tareas
   en colores, con su hora si la tienen, y arriba a qué áreas les dedicó
   la semana.
4. Toca el miércoles, ve que está cargado y manda una tarea al jueves.
5. Toca un día y crea ahí mismo una misión sin pasos: "Cita con el
   dentista". Queda a la vista.
6. El sábado, la misión sale arriba en Hoy. La marca cumplida.
7. Le dice a Claude "revisemos mi semana" y Claude le cuenta qué viene, qué
   días están llenos y le pregunta qué soltar.

## Misiones

Una misión tiene título, **fecha fija**, área y un estado: pendiente o
cumplida.

- Sus pasos son tareas normales con `mission_id`, anotadas cada una en su
  día. Se eligen, completan y mueven como cualquier tarea, y pueden tener
  hora.
- Puede no tener pasos. Entonces queda a la vista en Hoy y en Semana,
  pero **no suena por sí sola**: R7 queda cubierto en parte. Si hace
  falta una alarma, se pone un paso con hora y alarma (spec 05).
- No ocupa uno de los 3 lugares del plan del día.
- Se marca cumplida a mano. Completar todos los pasos no la cierra.
- Si pasa su fecha sin marcarla, sigue arriba en Hoy preguntando
  "¿Cumplida?" con dos respuestas: **Sí** y **Cambiar fecha**.
- **"Fecha fija" quiere decir que no se mueve sola.** La fecha de una
  misión solo cambia por una acción expresa: "Cambiar fecha" en la app o
  pedírselo a Claude. Ninguna regla la corre.
- Cambiar la fecha de una misión no mueve sus pasos solos. Claude ofrece
  reacomodarlos; en la app se mueven uno por uno.
- Eliminar una misión deja sus pasos como tareas sueltas.

### Dónde se ve una misión

| Lugar | Cómo |
|---|---|
| Hoy, el día de la misión | Arriba de todo, con estrella y botón "Cumplida" |
| Hoy, los días antes | Una línea propia: "☆ Entregar el bot · viernes · en 2 días". Abre la misión |
| Semana | En su día, con estrella y su color de área |
| Una tarea que es paso | El nombre de su misión sale al abrir sus acciones (tocar el título) y en la tarjeta de lo primero. En las filas chicas no, para no cargarlas |

En Hoy solo se muestra la misión más cercana dentro de los próximos siete
días. Las demás se ven en Semana.

### Pantalla de una misión

Se abre tocando una misión en cualquier lugar.

```
 ‹  Entregar el bot
    Misión · Trabajo

 ┌ Viernes 25 de diciembre     En 2 días ┐
 │ ▇▇▇▇▇▇▇  ░░░░░░░  ░░░░░░░             │
 │ 1 de 3 pasos hechos · podrás marcarla │
 └ cumplida el viernes ──────────────────┘

 Pasos
 ☑ Definir las respuestas del bot
   Lun 21 · Trabajo
 □ Probar el bot con datos reales
   Hoy · 9:00 am · Trabajo
 □ Preparar la demo
   Mañana · 9:00 am · Trabajo

 [ + Agregar un paso                 ]
```

- La barra dice cuántos pasos van hechos. Es información: llenarla no
  cierra la misión.
- **"Marcar misión cumplida" aparece el día de la misión,** no antes.
  Hasta entonces lo dice la misma línea del avance. La regla vive en el
  servicio: marcarla cumplida antes de su fecha se rechaza también desde
  Claude, no solo se esconde el botón.
- "En 2 días" va con el color suave del área, no en amarillo: el amarillo
  es solo de la racha.
- Los pasos van juntos en una sola tarjeta, con la misma fila de tarea del
  resto de la app.
- Tocar la fecha de un paso abre la hoja ¿Cuándo? de la spec 03.
- Un paso nuevo escrito aquí se anota en el día anterior a la misión; se
  cambia con un toque. Si la misión es hoy o ya pasó, se anota hoy: nunca
  en una fecha que ya pasó.

### Crear una misión

- **Desde Claude (lo recomendado):** herramienta `guardar_mision`. Claude
  pregunta los pasos y no inventa pasos que Jesús no dijo. **Propone** en
  qué día va cada uno, sin amontonar el último día, **muestra el reparto
  y espera el sí** antes de guardar. Es la única vez que Claude propone
  fechas; la regla de "no inventar fechas" de la spec 01 sigue valiendo
  para todo lo demás. Si un paso lleva hora, vale la regla de una cosa a
  la vez: sobre otra tarea pendiente se rechaza; sobre un hábito se
  guarda y se avisa (decisión 31).
- **Desde la app:** en la pantalla de un día, el botón "Misión", al lado
  del campo para anotar. Pide solo el título; el área se toca después. Los
  pasos se agregan en la pantalla de la misión. Esto no se recorta: una
  misión sencilla se tiene que poder crear sin Claude.

## Semana

Pestaña entre Inbox y Racha. Su aspecto está en
[`04-diseno.md`](../04-diseno.md).

```
 Semana                            ‹   ›
 21 – 27 de diciembre

 ┌ 14 tareas hechas ─────────────────────┐
 │ ▇▇▇▇▇▇▇▇▇ ▇▇▇▇▇ ▇▇▇ ▇                 │
 └ Trabajo 7 · Tindivo 4 · Personal 2 · Finanzas 1 ┘

 Lun 21   6 hechas
 Mar 22   6 hechas · 1 pendiente
 ┏ Hoy 23 ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┓
 ┃ ● Probar el bot con datos    9:00 am  ┃
 ┃ ● Avanzar login de Tindivo  11:00 am  ┃
 ┃ ● Llamar al banco            Sin hora ┃
 ┃ 2 hechas · 2 más anotadas             ┃
 ┗━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┛
 Jue 24   ● Preparar la demo     9:00 am
          ● Comprar regalo de Juan
          Sin confirmar
 Vie 25   ☆ Entregar el bot
 Sáb 26   ☆ Cumpleaños de Juan
 Dom 27   Libre
```

- **Lista hacia abajo, un día por fila.** No es una cuadrícula.
- **Los días que ya pasaron salen en una línea:** "6 hechas · 1
  pendiente". No se listan ni llevan puntos: el reparto por área ya está
  en la barra de arriba.
- Los siete días van en una sola tarjeta, separados por una línea.
- **Hoy va resaltado** con borde, sus elegidas con su hora, y "2 hechas ·
  2 más anotadas".
- **Los días que vienen** muestran sus misiones y hasta tres tareas con su
  hora; si hay más, "+2". Mañana dice "Sin confirmar" o "Confirmado".
- Un día vacío dice "Libre": ahí todavía cabe algo. **Si no tiene tareas
  pero sí hábitos con hora, dice "3 hábitos con hora"** (el número real),
  no "Libre": ese día ya tiene ratos ocupados y aceptar una reunión a
  esa hora chocaría.
- **La barra de arriba** cuenta las tareas hechas esa semana por área, con
  los mismos colores. Sin área cuentan como "Sin área", en gris. **Una
  tarea cuenta en la semana y el día en que se terminó** (`completed_at`,
  en hora de Lima), no en su fecha prevista. Lo mismo vale para "6
  hechas" de cada día.
- Las flechas cambian de semana. La semana va de lunes a domingo.
- Los hábitos no se listan en Semana ni cuentan en la barra. Solo se
  avisa cuántos tienen hora en un día sin tareas, como dice arriba.
- **Tocar un día** abre la pantalla "Un día" de la spec 03. Ahí se anota,
  se mueve y, si es hoy o mañana, se confirma.
- No hay vista de mes ni vista por horas de la semana. La hora se lee al
  lado de cada tarea.

- En Semana, el título de una tarea puede ocupar dos líneas; la hora va en
  una columna fija a la derecha. Tocar una misión abre la misión; tocar el
  resto de la fila abre el día.

## Conector

| Herramienta | Qué hace |
|---|---|
| `guardar_mision` | Cuatro acciones, cada una con su nombre: **crear** (título, fecha, área y pasos, cada paso con su día), **editar** (título, fecha o área, y agregar pasos), **cumplir** y **eliminar** |
| `listar_tareas` vista `semana` | Los siete días con sus tareas, misiones y los ratos que ocupan los hábitos con hora, y las hechas por área. Acepta la fecha de inicio |
| `listar_tareas` vista `misiones` | Misiones pendientes, días que faltan y pasos por hacer |
| `listar_tareas` vista `mision` | Una misión, por su `id`: sus datos y **todos** sus pasos, también los hechos. Es la pantalla de una misión, para Claude |

La vista `resumen` pasa a incluir la próxima misión.

Reglas de `guardar_mision`:

- **Crear lleva `client_id`:** repetir la llamada no crea otra misión.
- **Agregar pasos no reemplaza los que ya hay.** Editar una misión nunca
  borra ni cambia sus pasos. Mover, completar o ponerle hora a un paso se
  hace con las herramientas de tareas, porque un paso es una tarea.
- **Cumplir antes de la fecha se rechaza** en el servicio, con un mensaje
  que Claude pueda repetir: "Podrás marcarla cumplida el viernes."
- **Eliminar** deja los pasos como tareas sueltas, y la respuesta lo dice.
- Un campo que no viene se conserva.

Instrucciones nuevas para Claude:

- Si Jesús menciona algo con fecha fija, proponer una misión y preguntar
  qué hay que hacer antes. Si es una tarea suelta con día, solo anotarla.
- En "revisemos mi semana": mostrar las misiones que vienen, señalar los
  días con más de tres cosas y preguntar qué se suelta o se mueve.
- Antes de proponer una hora para cualquier día, mirar qué ratos están
  ocupados ese día, contando los hábitos con hora.

Esta vista `semana` es también lo que leerá el asistente que Jesús use para
pasar su día a Google Calendar. Como las tareas ya traen hora y duración,
y la vista trae también los ratos de los hábitos (desde la spec 06),
puede poner cada cosa en su bloque. No se construye nada más para eso.

## Fuera de esta spec

Vista de mes, vista por horas de la semana, contar horas por área, pasos
dentro de pasos,
alarma propia de la misión (se pone en un paso), misiones que se repiten,
porcentaje de avance, mover todos los pasos al cambiar la fecha.

## Cómo se prueba

- Pruebas SQL: los pasos aparecen como candidatas en su día; una misión no
  cuenta en el límite de 3; completar los pasos no la cierra; eliminarla no
  borra pasos; la semana va de lunes a domingo en hora de Lima; el conteo
  por área incluye "Sin área"; un paso con hora sobre otra tarea
  pendiente se rechaza; un paso con hora sobre un hábito se guarda y la
  respuesta avisa qué hábito queda sin hora; un paso nuevo nunca cae en
  una fecha pasada; una tarea anotada el martes y terminada el miércoles
  cuenta el miércoles; marcar cumplida una misión antes de su fecha se
  rechaza; agregar un paso no toca los demás; crear dos veces con el
  mismo `client_id` deja una sola misión.
- Desde Claude: una prueba de punta a punta de `guardar_mision` (las
  cuatro acciones) y de la vista `mision`.
- Privacidad: Julio no ve misiones de Jesús.
- Prueba final en el teléfono: los siete puntos de arriba, con una misión
  real de esta semana.

## Si el día se queda corto

Primero van las misiones desde Claude y la pestaña Semana. Después, crear
una misión sencilla desde la app (solo título, en un día). Las tres cosas
se entregan: lo que se corre al día siguiente es el resto de la pantalla
de una misión, no la posibilidad de crearla.
