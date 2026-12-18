# Spec 04 · Entregas con fecha y contexto para Claude

**Rama:** `spec/04-entregas` · **Duración:** 1 día · **Cubre:** R7, R8

## Objetivo

Que un examen o una entrega no vuelva a aparecer recién el día anterior, y
que Claude sepa lo suficiente de la vida de Jesús para cuestionarlo.

## Qué puede hacer Jesús al terminar

1. Dice "el sábado entrego el trabajo del curso". Claude le pregunta qué
   pasos tiene, los reparte en los días que quedan y crea la entrega.
2. Cada día, al planificar, el paso que tocaba aparece entre las candidatas.
3. En Hoy ve una línea: "Entrega: Curso de datos · en 3 días".
4. Le cuenta a Claude sus proyectos y qué es lo más importante este mes.
   Claude lo guarda. En otro chat, otro día, Claude ya lo sabe y pregunta:
   "esto no es de Tindivo ni del trabajo, ¿seguro que va mañana?".

## Entregas

- Una entrega tiene título, fecha y área.
- Sus pasos son **tareas normales** que nacen en Después con una fecha
  (`show_on`) y apuntan a la entrega. Ese día aparecen como candidatas.
- Un paso no entra solo al día: Jesús lo elige al planificar. Si no lo
  elige, sigue apareciendo como pendiente.
- La entrega se cierra sola cuando todos sus pasos están hechos.
- No hay porcentaje, ni diagrama, ni niveles de subtareas.

Esto cubre el caso principal de "tareas hijas" sin construir tareas hijas.

| Herramienta | Qué hace |
|---|---|
| `crear_entrega` | Título, fecha, área y lista de pasos con su día |
| `listar_tareas` vista `entregas` | Entregas abiertas, días que faltan y pasos pendientes |

En la app: solo la línea de la próxima entrega en Hoy. Crear y editar
entregas se hace por Claude.

## Contexto

- Un solo texto por persona, guardado en `profiles`. Lo escribe Claude con
  lo que Jesús le cuenta: proyectos, prioridades del mes, qué quiere dejar
  de lado.
- `listar_tareas` con vista `resumen` lo devuelve junto con lo demás, así
  Claude lo lee al empezar cualquier conversación sobre tareas.
- Herramienta `guardar_contexto`: reemplaza el texto. Máximo 4 000
  caracteres, para que siga siendo un resumen y no un diario.
- La descripción del conector le pide a Claude: antes de planificar, mira el
  contexto y haz una pregunta si algo no calza con las prioridades.

## Fuera de esta spec

Metas por horas, calendario, pasos dentro de pasos, que la app edite el
contexto, historial del contexto.

## Cómo se prueba

- Pruebas SQL: un paso aparece como candidato en su fecha; la entrega se
  cierra con el último paso; eliminar una entrega no borra pasos ya hechos.
- Prueba final: Jesús crea una entrega real desde Claude y al día siguiente
  ve el paso al planificar.

## Preguntas abiertas

1. Si un paso no se hace en su día, ¿se corre solo al siguiente o se queda
   como pendiente? Propuesta: se queda como pendiente; correr solo es
   reordenar a escondidas.
2. ¿La alarma de la entrega suena el día anterior? Propuesta: no hay alarma
   de entrega; los pasos repartidos son el aviso.
