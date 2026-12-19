# Spec 05 · Contexto para Claude y alarma de una tarea

**Rama:** `spec/05-contexto` · **Día 8** · **Cubre:** R8 y completa R2

## Objetivo

Que Claude sepa lo suficiente de la vida de Jesús para cuestionarlo, y que
una tarea con hora pueda sonar como alarma de verdad.

Es la primera spec que se corre si algo anterior se atrasa.

## Qué puede hacer Jesús al terminar

1. Le cuenta a Claude sus proyectos y qué es lo más importante este mes.
   Claude lo guarda. En otro chat, otro día, Claude ya lo sabe y pregunta:
   "esto no es de Tindivo ni del trabajo, ¿seguro que va mañana?".
2. En la hoja ¿Cuándo? prende "Sonar una alarma a esa hora" y la tarea
   suena a su hora.

## Contexto

- Un solo texto por persona, guardado en `profiles`. Lo escribe Claude con
  lo que Jesús le cuenta: proyectos, prioridades del mes, qué quiere dejar
  de lado.
- La vista `resumen` de `listar_tareas` lo devuelve junto con lo demás, así
  Claude lo lee al empezar cualquier conversación sobre tareas.
- Herramienta nueva `guardar_contexto`: reemplaza el texto. Máximo 4 000
  caracteres, para que siga siendo un resumen y no un diario. Llama a
  `save_profile` (ver `03-arquitectura.md`). Cada persona solo lee y
  cambia su propio contexto.
- Instrucción para Claude: antes de planificar o de revisar la semana, mira
  el contexto y haz una pregunta si algo no calza con las prioridades.

## Hora y alarma no son lo mismo

| | Qué es | Qué hace |
|---|---|---|
| **Hora** | A qué hora pienso hacer la tarea | Se ve en la tarea y la dibuja en la vista por horas. No suena |
| **Alarma** | Un interruptor de la tarea con hora | Suena a esa hora, a pantalla completa |

La hora ordena. La alarma empuja. Por eso el interruptor viene apagado: si
cada tarea con hora sonara, Jesús dejaría de poner horas.

## Alarma de una tarea

- Se prende en la hoja ¿Cuándo?, con el interruptor "Sonar una alarma a
  esa hora". Solo aparece activo cuando la tarea tiene día y hora.
- **No hay una hora de alarma distinta de la hora de la tarea.** Para un
  recordatorio simple ("llamar al banco a las 3"), se anota la tarea a las
  3 y se prende el interruptor.
- Suena como la de planificar: pantalla completa, hasta 3 minutos, y vuelve
  a los 10 si no se responde.
- Botones: **Hecha** y **En 10 minutos**.
- Si la tarea cambia de día o de hora, la alarma se mueve con ella. Si
  vuelve al Inbox, va a Para después, se completa o se elimina, la alarma
  se quita.
- **Una alarma nunca se apaga sin que Jesús lo elija.** Si al mover de
  día la tarea su hora está ocupada allá, la app pregunta "Cambiar hora",
  "Mover sin hora" o "Cancelar" (spec 03). Solo "Mover sin hora" quita la
  alarma, y lo dice. Si se quita la hora, el interruptor se apaga con
  ella.
- **Si la hora la cambia Claude,** el teléfono no se entera hasta abrir
  la app. Claude lo dice: "Abre Isiteki para actualizar la alarma del
  teléfono." Además, antes de sonar y si hay conexión, la alarma
  comprueba que la tarea siga pendiente y a esa hora; si no, no suena.
  Eso evita que suene una alarma vieja. No resuelve una tarea que Claude
  adelantó: esa puede no sonar. Se acepta en la primera versión.
- Una tarea con alarma se reconoce por un despertador junto a su hora.
- Se construye solo si la alarma de planificar ya funciona bien en su
  teléfono. Si no, este día se usa para arreglar esa.

## Fuera de esta spec

Alarmas prendidas desde Claude, alarma de un hábito, avisar minutos antes,
que la app edite el contexto, historial del contexto, metas por horas.

## Cómo se prueba

- Pruebas SQL: `guardar_contexto` respeta el máximo; `rings` sin hora se
  rechaza; sacar la tarea del día apaga `rings`.
- Prueba automática en la app: qué alarmas quedan programadas después de
  mover, completar y eliminar una tarea. Una alarma de una tarea que ya
  no está a esa hora no suena.
- Prueba final: en un chat nuevo, Claude conoce las prioridades de Jesús.
  Una tarea con alarma suena a su hora con el teléfono bloqueado.
