# Spec 05 · Contexto para Claude y alarma de tarea

**Rama:** `spec/05-contexto` · **Día 6** · **Cubre:** R8 y completa R2

## Objetivo

Que Claude sepa lo suficiente de la vida de Jesús para cuestionarlo, y que
una tarea pueda sonar como alarma de verdad.

Es la spec que se corre si algo anterior se atrasa.

## Qué puede hacer Jesús al terminar

1. Le cuenta a Claude sus proyectos y qué es lo más importante este mes.
   Claude lo guarda. En otro chat, otro día, Claude ya lo sabe y pregunta:
   "esto no es de Tindivo ni del trabajo, ¿seguro que va mañana?".
2. Le pone una alarma a una tarea desde la app y suena a su hora.

## Contexto

- Un solo texto por persona, guardado en `profiles`. Lo escribe Claude con
  lo que Jesús le cuenta: proyectos, prioridades del mes, qué quiere dejar
  de lado.
- La vista `resumen` de `listar_tareas` lo devuelve junto con lo demás, así
  Claude lo lee al empezar cualquier conversación sobre tareas.
- Herramienta nueva `guardar_contexto`: reemplaza el texto. Máximo 4 000
  caracteres, para que siga siendo un resumen y no un diario.
- Instrucción para Claude: antes de planificar o de revisar la semana, mira
  el contexto y haz una pregunta si algo no calza con las prioridades.

## Alarma de una tarea

- Se pone al editar la tarea, esté donde esté: en un día, en el Inbox o en
  Después.
- Suena como la de planificar: pantalla completa, hasta 3 minutos, y vuelve
  a los 10 si no se responde.
- Botones: **Hecha** y **En 10 minutos**.
- Sirve para el recordatorio simple que Jesús pidió: una tarea con alarma
  que avisa y queda.
- Se construye solo si la alarma de planificar ya funciona bien en su
  teléfono. Si no, este día se usa para arreglar esa.

## Fuera de esta spec

Alarmas creadas desde Claude, que la app edite el contexto, historial del
contexto, metas por horas.

## Cómo se prueba

- Pruebas SQL: `guardar_contexto` respeta el máximo.
- Prueba final: en un chat nuevo, Claude conoce las prioridades de Jesús.
  Una tarea con alarma suena a su hora con el teléfono bloqueado.
