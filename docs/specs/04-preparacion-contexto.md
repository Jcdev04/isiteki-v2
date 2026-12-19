# Spec 04 · Preparación de entregas y contexto para Claude

**Rama:** `spec/04-contexto` · **Día 5** · **Cubre:** R7, R8

## Objetivo

Que un examen o una entrega no vuelva a aparecer recién el día anterior, y
que Claude sepa lo suficiente de la vida de Jesús para cuestionarlo. Sin
tablas nuevas.

## Qué puede hacer Jesús al terminar

1. Dice "el sábado entrego el trabajo del curso". Claude le pregunta qué
   pasos tiene y los reparte en los días que quedan.
2. Cada día, al planificar, el paso que tocaba aparece entre las candidatas.
   Si no lo elige, sigue apareciendo al día siguiente.
3. Le cuenta a Claude sus proyectos y qué es lo más importante este mes.
   Claude lo guarda. En otro chat, otro día, Claude ya lo sabe y pregunta:
   "esto no es de Tindivo ni del trabajo, ¿seguro que va mañana?".
4. Le pone una alarma a una tarea desde la app.

## Preparación de entregas

No existe un objeto "entrega". Claude crea **tareas normales** en Después,
cada una con la fecha en que debe aparecer, y una última tarea explícita
para el día de la entrega:

| Aparece | Tarea |
|---|---|
| Martes | Curso · Elegir tema |
| Miércoles | Curso · Preparar borrador |
| Jueves | Curso · Revisar trabajo |
| Sábado | Curso · Entregar trabajo |

- Se hace con lo que ya existe: `agregar_tareas` y `organizar_tareas`.
- El título lleva el nombre de la entrega adelante para reconocerla.
- Un paso atrasado no se corre solo: sigue saliendo como candidata hasta
  que Jesús lo elija, lo mande a Después o lo elimine.
- Las instrucciones del conector le dicen a Claude cómo hacerlo: preguntar
  los pasos, repartirlos sin amontonar el último día y crear siempre el
  paso final de entregar o rendir.

Lo que se deja fuera: la línea "Entrega en 3 días" en Hoy, ver los pasos
agrupados y el cierre automático. Se evalúa tras la semana de uso.

## Contexto

- Un solo texto por persona, guardado en `profiles`. Lo escribe Claude con
  lo que Jesús le cuenta: proyectos, prioridades del mes, qué quiere dejar
  de lado.
- La vista `resumen` de `listar_tareas` lo devuelve junto con lo demás, así
  Claude lo lee al empezar cualquier conversación sobre tareas.
- Herramienta nueva `guardar_contexto`: reemplaza el texto. Máximo 4 000
  caracteres, para que siga siendo un resumen y no un diario.
- Instrucción para Claude: antes de planificar, mira el contexto y haz una
  pregunta si algo no calza con las prioridades.

## Alarma de tarea en la app

Descrita en la spec 03. Se construye aquí, solo si la alarma de planificar
ya funciona bien en el teléfono de Jesús. Si no, este día se usa para
arreglar esa.

## Fuera de esta spec

Tabla de entregas, metas por horas, calendario, pasos dentro de pasos, que
la app edite el contexto, historial del contexto, alarmas desde Claude.

## Cómo se prueba

- Pruebas SQL: una tarea de Después aparece como candidata desde su fecha y
  los días siguientes; `guardar_contexto` respeta el máximo.
- Prueba final: Jesús reparte una entrega real desde Claude y al día
  siguiente ve el paso al planificar. En un chat nuevo, Claude conoce sus
  prioridades.
