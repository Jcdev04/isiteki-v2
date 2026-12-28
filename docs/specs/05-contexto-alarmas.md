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
2. Le pone hora a una tarea, en la app o con Claude, y suena a su hora.

## Contexto

- Un solo texto por persona, guardado en `profiles`. Lo escribe Claude con
  lo que Jesús le cuenta: proyectos, prioridades del mes, qué quiere dejar
  de lado.
- La vista `resumen` de `listar_tareas` lo devuelve junto con lo demás, así
  Claude lo lee al empezar cualquier conversación sobre tareas.
- Herramienta nueva `guardar_perfil` (antes se llamaba
  `guardar_contexto`). Cambia dos cosas por separado: el **nombre** y el
  **contexto**. Un campo que no viene se conserva: guardar el contexto no
  toca el nombre, y al revés. Llama a `save_profile` (ver
  `03-arquitectura.md`).
  - El contexto se reemplaza entero. Máximo 4 000 caracteres, para que
    siga siendo un resumen y no un diario.
  - El correo y el compañero de racha no se cambian desde aquí.
  - Cada persona solo lee y cambia su propio perfil.
- La vista `perfil` de `listar_tareas` existe desde la spec 01 (nombre y
  zona horaria). Aquí gana el contexto, y ya trae correo y compañero de
  racha. Es la pantalla Perfil, para Claude.
- Instrucción para Claude: antes de planificar o de revisar la semana, mira
  el contexto y haz una pregunta si algo no calza con las prioridades.

## Hora y alarma no son lo mismo

| | Qué es | Qué hace |
|---|---|---|
| **Hora** | A qué hora pienso hacer la tarea | Se ve en la tarea y la dibuja en la vista por horas |
| **Alarma** | Un interruptor de la tarea con hora, prendido de entrada | Suena a esa hora, a pantalla completa |

La hora ordena. La alarma empuja. **El interruptor viene prendido**
(decidido por Jesús, 2026-12-22, decisión 14): sin aviso, la app no le
decía qué hacer. Una tarea que ya tenía hora conserva lo que él eligió.

## Alarma de una tarea

- Se apaga y se prende en la hoja ¿Cuándo?, con el interruptor "Sonar una alarma a
  esa hora", o tocando la tarea. Solo aparece activo cuando la tarea tiene día y hora.
- **No hay una hora de alarma distinta de la hora de la tarea.** Para un
  recordatorio simple ("llamar al banco a las 3"), se anota la tarea a las
  3.
- Suena como la de planificar: pantalla completa, hasta 3 minutos, y vuelve
  a los 10 si no se responde.
- Botones: **Hecha** y **En 10 minutos**.
- **Con el teléfono bloqueado no dice qué tarea es** (Codex 13, 23 dic):
  muestra la hora y "Tienes una tarea", y deja posponer. Para ver el
  título o marcarla hecha pide desbloquear. Sin PIN, patrón ni huella no
  hay nada que pedir, y se ve completa.
- Si la tarea cambia de día o de hora, la alarma se mueve con ella. Si
  vuelve al Inbox, va a Para después, se completa o se elimina, la alarma
  se quita.
- **Una alarma nunca se apaga sin que Jesús lo elija.** Si al mover de
  día la tarea su hora está ocupada allá, la app pregunta "Cambiar hora",
  "Mover sin hora" o "Cancelar" (spec 03). Solo "Mover sin hora" quita la
  alarma, y lo dice. Si se quita la hora, el interruptor se apaga con
  ella.
- **Si la hora la pone o la cambia Claude,** el teléfono se entera solo:
  busca cambios cada 15 minutos o más, con la app cerrada (cada hora entre
  las 11 pm y las 6 am, para cuidar la batería). Lo que suena
  dentro de la próxima hora trae un aviso para abrir la app. Además, antes de sonar y si hay conexión, la alarma
  comprueba que la tarea siga pendiente y a esa hora; si no, no suena.
  Eso evita que suene una alarma vieja. Si el teléfono se entera tarde,
  suena igual cuando la hora pasó hace menos de 30 minutos.
- Sin respuesta suena 3 veces, cada 10 minutos, 45 segundos cada una (spec 08).
- **La app vuelve a programar todas sus alarmas cada vez que se abre.**
  Lee las tareas con alarma y deja en el teléfono solo las que siguen
  pendientes, con su hora de ahora.
- Una tarea con alarma se reconoce por un despertador junto a su hora.
- Se construye solo si la alarma de planificar ya funciona bien en su
  teléfono. Si no, este día se usa para arreglar esa.

## Alarmas y Claude

Lo que Claude anota con hora suena, y `rings: false` lo apaga. La alarma
la programa el teléfono, así que puede tardar en enterarse:

- **Cuando Jesús pide una alarma,** Claude guarda la tarea con su día y
  su hora. La respuesta dice que sonará. No promete el minuto exacto de
  algo para dentro de poco.
- **Un enlace que abre esa tarea, si es viable.** La respuesta de la
  herramienta trae un enlace que abre la app directo en esa tarea. Lleva
  solo el identificador de la tarea, nunca credenciales. El teléfono
  comprueba la sesión y que la tarea sea de quien la abre. Que el enlace funcione desde el chat de Claude
  se comprueba al construir; si no, queda la frase sola.
- **Si Claude mueve, elimina, completa o le quita la hora a una tarea
  que tiene alarma,** lo avisa: el teléfono tarda 15 minutos o más en
  enterarse. La respuesta de la herramienta trae ese aviso para
  que Claude no tenga que acordarse.
- No se agregan servidores de notificaciones para esto.

## Fuera de esta spec

Alarma de un hábito, avisar minutos antes,
que la app edite el contexto, historial del contexto, metas por horas.

## Cómo se prueba

- Pruebas SQL: `save_profile` respeta el máximo del contexto; guardar el
  contexto no cambia el nombre y guardar el nombre no cambia el contexto;
  `rings` sin hora se rechaza; sacar la tarea del día apaga `rings`.
- Desde Claude: una prueba de punta a punta de `guardar_perfil` y de la
  vista `perfil`. Cambiar la hora de una tarea con alarma devuelve el
  aviso de abrir la app.
- Prueba automática en la app: qué alarmas quedan programadas después de
  mover, completar y eliminar una tarea. Una alarma de una tarea que ya
  no está a esa hora no suena. Al abrir la app después de cambios hechos
  desde Claude, las alarmas quedan iguales a las del servicio.
- Prueba final: en un chat nuevo, Claude conoce las prioridades de Jesús.
  Una tarea con alarma suena a su hora con el teléfono bloqueado.
