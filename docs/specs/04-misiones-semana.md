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
   la demo". Claude reparte los tres pasos de martes a jueves.
3. Abre **Semana** en la app y ve los siete días con sus misiones y tareas
   en colores, y arriba a qué áreas les dedicó la semana.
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
  día. Se eligen, completan y mueven como cualquier tarea.
- Puede no tener pasos.
- No ocupa uno de los 3 lugares del plan del día.
- Se marca cumplida a mano. Completar todos los pasos no la cierra.
- Si pasa su fecha sin marcarla, sigue arriba en Hoy preguntando
  "¿Cumplida?" con dos respuestas: **Sí** y **Cambiar fecha**.
- Cambiar la fecha de una misión no mueve sus pasos solos. Claude ofrece
  reacomodarlos; en la app se mueven uno por uno.
- Eliminar una misión deja sus pasos como tareas sueltas.

### Dónde se ve una misión

| Lugar | Cómo |
|---|---|
| Hoy, el día de la misión | Arriba de todo, con estrella y botón "Cumplida" |
| Hoy, los días antes | Una línea: "★ Cumpleaños de Juan · sábado · en 3 días · 1 de 2 pasos" |
| Semana | En su día, con estrella y su color de área |
| Una tarea que es paso | Lleva debajo, en pequeño, el nombre de su misión |

En Hoy solo se muestra la misión más cercana dentro de los próximos siete
días. Las demás se ven en Semana.

### Pantalla de una misión

Se abre tocando una misión en cualquier lugar.

```
 ‹  ★ Entregar el bot
    Viernes 25 · en 4 días · Trabajo

 Pasos
 ○ Terminar el flujo de pagos      Mar 22
 ○ Probar con datos reales         Mié 23
 ○ Preparar la demo                Jue 24

 [ Agregar un paso                  ]

 [ Marcar cumplida ]
```

- Tocar la fecha de un paso abre la misma hoja de "Otro día".
- Un paso nuevo escrito aquí se anota en el día anterior a la misión; se
  cambia con un toque.

### Crear una misión

- **Desde Claude (lo recomendado):** herramienta `guardar_mision`. Claude
  pregunta los pasos, los reparte sin amontonar el último día y no inventa
  pasos que Jesús no dijo.
- **Desde la app:** en la pantalla de un día, botón "★ Misión este día".
  Pide solo el título; el área se toca después. Los pasos se agregan en la
  pantalla de la misión.

## Semana

Pestaña entre Inbox y Racha. Su aspecto está en
[`04-diseno.md`](../04-diseno.md).

```
 ‹  21 – 27 dic  ›

 Esta semana · 14 hechas
 ████████▒▒▒▒▒░░░░▓▓
 Trabajo 7 · Tindivo 4 · Personal 2 · Finanzas 1

 LUN 21   ▌ Revisar PR de Víctor  ✓
          ▌ Pagar recibo  ✓
 MAR 22   ▌ Terminar flujo de pagos
          ▌ Renovar dominio
 MIÉ 23   ▌ Probar con datos reales
 hoy      ▌ Llamar al banco
          +2
 JUE 24   ▌ Preparar la demo
          ▌ Comprar regalo de Juan
 VIE 25   ★ Entregar el bot
 SÁB 26   ★ Cumpleaños de Juan
 DOM 27   —
```

- **Lista hacia abajo, un día por fila.** No es una cuadrícula.
- Cada día muestra sus misiones y hasta tres tareas; si hay más, "+2".
- Las tareas hechas salen tachadas. Hoy va resaltado.
- **La barra de arriba** cuenta las tareas hechas esa semana por área, con
  los mismos colores. Sin área cuentan como "Sin área", en gris.
- Las flechas o deslizar a los lados cambian de semana. La semana va de
  lunes a domingo.
- **Tocar un día** abre la pantalla "Un día" de la spec 03. Ahí se anota,
  se mueve y, si es hoy o mañana, se confirma.
- No hay vista de mes ni horas del día.

## Conector

| Herramienta | Qué hace |
|---|---|
| `guardar_mision` | Crea o cambia una misión con su fecha, área y pasos (cada paso con su día). Sirve también para marcarla cumplida o eliminarla |
| `listar_tareas` vista `semana` | Los siete días con sus tareas y misiones, y las hechas por área. Acepta la fecha de inicio |
| `listar_tareas` vista `misiones` | Misiones pendientes, días que faltan y pasos por hacer |

La vista `resumen` pasa a incluir la próxima misión.

Instrucciones nuevas para Claude:

- Si Jesús menciona algo con fecha fija, proponer una misión y preguntar
  qué hay que hacer antes. Si es una tarea suelta con día, solo anotarla.
- En "revisemos mi semana": mostrar las misiones que vienen, señalar los
  días con más de tres cosas y preguntar qué se suelta o se mueve.

Esta vista `semana` es también lo que leerá el asistente que Jesús use para
pasar su día a Google Calendar. No se construye nada más para eso.

## Fuera de esta spec

Vista de mes, horas del día, contar horas por área, pasos dentro de pasos,
alarma propia de la misión (se pone en un paso), misiones que se repiten,
porcentaje de avance, mover todos los pasos al cambiar la fecha.

## Cómo se prueba

- Pruebas SQL: los pasos aparecen como candidatas en su día; una misión no
  cuenta en el límite de 3; completar los pasos no la cierra; eliminarla no
  borra pasos; la semana va de lunes a domingo en hora de Lima; el conteo
  por área incluye "Sin área".
- Privacidad: Julio no ve misiones de Jesús.
- Prueba final en el teléfono: los siete puntos de arriba, con una misión
  real de esta semana.

## Preguntas abiertas

1. Si este día se queda corto, ¿qué va primero? Propuesta: misiones desde
   Claude y la pestaña Semana. Crear misiones desde la app puede esperar.
