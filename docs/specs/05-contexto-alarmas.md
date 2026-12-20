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
- **La app vuelve a programar todas sus alarmas cada vez que se abre.**
  Lee las tareas con alarma y deja en el teléfono solo las que siguen
  pendientes, con su hora de ahora.
- Una tarea con alarma se reconoce por un despertador junto a su hora.
- Se construye solo si la alarma de planificar ya funciona bien en su
  teléfono. Si no, este día se usa para arreglar esa.

## Alarmas y Claude

Claude no prende ni apaga alarmas: la alarma la programa el teléfono. Es
la excepción de "la IA primero" que más se va a notar (decisión 32). Para
que no se sienta como un muro:

- **Cuando Jesús pide una alarma,** Claude guarda la tarea con su día y
  su hora y responde: 'Guardé "Llamar al banco" para mañana a las 3:00
  pm. La alarma todavía está apagada. Ábrela en Isiteki y activa "Sonar
  una alarma".' Nunca dice que la alarma quedó puesta.
- **Un enlace que abre esa tarea, si es viable.** La respuesta de la
  herramienta trae un enlace que abre la app directo en esa tarea. Lleva
  solo el identificador de la tarea, nunca credenciales. El teléfono
  comprueba la sesión y que la tarea sea de quien la abre; Jesús prende
  la alarma con un toque. Que el enlace funcione desde el chat de Claude
  se comprueba al construir; si no, queda la frase sola.
- **Si Claude mueve, elimina, completa o le quita la hora a una tarea
  que tiene alarma,** lo avisa: la alarma vieja queda en el teléfono
  hasta abrir la app. La respuesta de la herramienta trae ese aviso para
  que Claude no tenga que acordarse.
- No se agregan servidores de notificaciones para esto.

## Fuera de esta spec

Alarmas prendidas desde Claude, alarma de un hábito, avisar minutos antes,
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
