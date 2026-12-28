# Spec 08 · Lista simple, al estilo de Todoist

**Rama:** `spec/08-lista-simple` · **Estado:** aprobada el 27 de diciembre
· **Cubre:** R3, R5, R6, R10, R13 y R2 (alarmas)

## Objetivo

Que escribir y corregir una tarea sea tan rápido como en Todoist, que la
lista diga de un vistazo qué va primero, y que los avisos sean propios de
Isiteki y no la alarma del teléfono.

## Lo que pidió (27 dic)

- Escribir fácil, tomando Todoist como modelo.
- Prioridades 1, 2, 3 y 4 para saber qué hacer en el día.
- Fecha, hora y duración, y que se vean en la lista junto con el área.
- Quitar "Para después" y la diferencia entre anotada y elegida.
- Avisos fuertes con sonido propio, como una llamada de WhatsApp.
- Nada de hábitos ni misiones por ahora.

## Cómo está hoy (leído en el código)

| Acción | Hoy | Meta |
|---|---|---|
| Escribir una tarea con día y hora | 8 toques | 2, escribiéndolo; 4 con botones |
| Cambiar texto, área, día y hora | 10 toques y 3 guardados | 1 hoja y 1 guardado |
| Cambiar el área de una tarea con día | Hay que devolverla al Inbox | 2 toques |
| Pegar una lista | Queda como una sola tarea | Una tarea por línea |
| Ver un cambio en pantalla | 1 envío y al menos 7 lecturas seguidas | Al instante |
| Ver lo del jueves | No sale en ninguna pantalla hasta la víspera | Pestaña Semana |

## 1. Escribir

La barra de abajo, "¿Qué tienes en la cabeza?", igual en Hoy, Inbox y
Semana. Al tocarla se abre el teclado y salen los botones:

```
 Comprar regalo mañana 3pm 30min p1 #personal
 ─────────────────────────────────────────────
 [Mañana 3:00 pm] [30 min] [P1] [Personal]   (↑)
```

- **Se puede escribir todo en la frase.** Lo reconocido se resalta y pasa a
  los botones; al guardar se quita del título. La **×** del botón lo
  devuelve a texto normal.
- **O con los botones:** Fecha · Hora · Duración · Prioridad · Área.
- **Enter guarda y el teclado sigue abierto,** para la siguiente. Se cierra con atrás.
- **Pegar varias líneas** crea una tarea por línea, hasta 30. Antes de
  guardar dice "Son 8 tareas".
- Abierta desde Hoy, la fecha viene en "Hoy"; desde Inbox, sin fecha.
- Sin conexión funciona igual que ahora: queda en el teléfono y se envía.

### Qué reconoce

| Qué | Ejemplos |
|---|---|
| Fecha | hoy, mañana, pasado mañana, viernes, 15/1, 15 de enero |
| Hora | 3pm, 3:30 pm, 15:00, a las 3 pm |
| Duración | 30min, 1h, 1h30, por 2 horas |
| Prioridad | p1, p2, p3, p4 |
| Área | #trabajo, #personal (solo las que existen) |

- Hora sin fecha: hoy, o mañana si esa hora ya pasó.
- "a las 3" o "10:30" sin am ni pm no se adivinan: quedan como texto.
- La duración se cuenta de 15 en 15: "10 min" queda en 15.
- "por la mañana" y "de la mañana" no son la fecha "mañana".
- Es una función pura en Kotlin, sin IA, con pruebas para cada fila.

## 2. Prioridades

- **P1** roja, **P2** naranja, **P3** azul, **P4** sin marca. P4 es lo
  normal: no poner prioridad nunca es obligatorio.
- Se ve en el borde de la casilla y con el texto "P1", no solo con color.
  El área se queda con su ícono y su nombre.
- **Orden en cada día:** prioridad, después hora, después la más antigua.
  La primera de la lista es "lo primero".

## 3. La lista

Cada fila, igual en todas las pantallas:

```
 (○) Comprar regalo                         P1
     Mañana · 3:00 pm · 30 min · ♥ Personal
```

- La casilla completa desde cualquier pantalla, con "Deshacer".
- En Hoy no se repite la fecha en cada fila: va arriba, "Hoy · domingo 27
  de diciembre".
- Tocar la fila abre **una sola hoja**, la misma de escribir, con todo
  editable y "Eliminar". Un solo guardado.

### Pestañas: Hoy · Inbox · Semana · Racha

- **Hoy:** arriba "De días anteriores", si hay, con "Pasar todo a hoy".
  Debajo, lo de hoy por prioridad.
- **Inbox:** lo que no tiene fecha.
- **Semana:** el diseño ya dibujado (captura del 27 dic): los siete días en
  lista, hoy resaltado, flechas para cambiar de semana y tareas hechas por
  área. Sin estrellas de misión ni pestaña Hábitos. Tocar un día lo abre.
- **Racha:** como está.

## 4. Planificar mañana

- Desaparecen "elegida" y "anotada": solo hay tareas de ese día.
- Con 2 o más tareas para mañana aparece **"Mañana listo"**: un toque
  confirma. "Mañana descanso" se queda.
- **La regla de la racha no cambia.** Por dentro, la app envía las tres
  primeras de la lista como el plan que el servicio ya pide.

## 5. Avisos propios

Hoy la app usa el tono de alarma del teléfono y su volumen de alarma. Por
eso suena igual que el despertador.

- **Sonido propio de Isiteki,** incluido en la app: corto, alegre, en
  bucle. Se proponen tres y se elige uno escuchándolo en el teléfono. Se
  crean para la app, sin copiar el de WhatsApp.
- **Como una llamada:** teléfono en uso, una tarjeta arriba con el nombre
  de la tarea y tres botones: **"Entendido"**, **"En 10 min"** y **"Hecha"**.
  Bloqueado, la pantalla completa que ya existe, con los mismos tres.
- **"Entendido" es el principal:** el aviso dice que es hora de empezar, no
  que ya se terminó. Apaga el sonido, no repite, y la tarea sigue pendiente.
- Suena y vibra hasta 45 segundos. Si no hay respuesta, vuelve a los 10
  minutos, 3 veces como máximo.
- **Usa el volumen de llamada,** no el de alarma. En silencio o vibración
  solo vibra, como una llamada. No molestar puede callarlo.
- Con el teléfono bloqueado sigue sin decir qué tarea es.
- La alarma de planificar usa el mismo estilo, con otro de los tonos.
- Se mantiene la forma exacta de programarlas en Android, para que no
  lleguen tarde. Puede seguir viéndose el relojito en la barra de estado.
- No se usa el estilo oficial de llamada de Android: sus botones son
  "Contestar" y "Rechazar", y aquí no hay ninguna llamada.
- Android no deja cambiar el sonido de un canal ya creado: se crean
  canales nuevos y se borran los viejos.

## 6. Rapidez

- Completar, editar, mover y eliminar cambian la pantalla **al instante**.
  Si el servicio lo rechaza, vuelve como estaba y dice por qué.
- Las lecturas de después van por detrás y juntas, no una tras otra.
- Cambiar de pestaña no recarga todo.
- Editar sin conexión queda fuera de esta spec: avisa, como hoy.

## 7. Cambios en el servicio

En una migración nueva, sin tocar las aplicadas:

1. `tasks.priority`, de 1 a 4, con 4 por defecto. Lo que ya existe queda
   en P4.
2. `capture` y `organize` aceptan `priority`; todas las lecturas la traen.
3. Lectura nueva `week`: los siete días y las hechas por área. Y las
   pendientes de días anteriores, para Hoy.
4. **Dos tareas a la misma hora se guardan y la app avisa.** Hoy se
   rechazan. Cambia la decisión de no permitir dos cosas a la vez: aquí
   rechazar obliga a corregir en medio de la escritura.
5. La duración puede ir sola, sin hora, y en pasos de 15 minutos.
6. "Para después" deja de ofrecerse. Lo que haya ahí se ve en el Inbox;
   no se borra nada.
7. El conector de Claude gana prioridad y la vista de la semana.

Antes de subirla a la nube: copia de los datos, pruebas SQL completas y
revisión de Codex. Falta en esta PC la conexión a la Supabase de V2.

## Fuera

Hábitos, misiones y día por horas (specs 04, 06 y 07, congeladas; de la 04 solo
entra Semana),
tareas que se repiten, subtareas, etiquetas, filtros, comentarios y
arrastrar para ordenar.

## Orden de construcción

Cada entrega se prueba en el teléfono antes de la siguiente.

| # | Entrega | Qué se prueba |
|---|---|---|
| A | Escribir (1), prioridades (2) y su parte del servicio | Anotar 10 tareas seguidas |
| B | La lista, la hoja única y Semana (3), con rapidez (6) | Corregir todo de una tarea en una hoja |
| C | Avisos propios (5) | Elegir el tono; bloqueado, en uso y en silencio |
| D | Planificar (4) y quitar lo que sobra | Dejar mañana listo en un toque |

**28 de diciembre.** B se construyó junto con D: sin "elegida" ni "anotada"
en la lista, la pantalla vieja de planificar la contradecía. A, B y D están
probadas solo en el emulador; siguen pendientes el teléfono y la nube.

C quedó hecha ese mismo día. El tono se elige en Perfil, tocando cada uno
para oírlo: Impulso, Faro o Firme. Los genera `tools/make-tones.py`.

**Cambios de ese día, ya en la spec 09.** Jesús pidió quitar de Hoy la tarjeta
de mañana; quizá vuelva en otro lugar. "Mañana listo" sigue al abrir mañana,
desde Semana, Racha o el aviso de la noche. Y completar ya funciona sin
conexión; editar todavía no.

## Está lista cuando

1. Diez tareas, tres de ellas con fecha y hora, se anotan en menos de un
   minuto sin cerrar el teclado.
2. Todo cambio se ve antes de que responda el servicio.
3. Ninguna tarea con fecha queda sin una pantalla donde verla.
4. El aviso suena con el tono de Isiteki y no con el del despertador.
5. Las pruebas del servicio, del conector y de la app pasan.

## Referencias

- [Todoist: agregar tareas rápido](https://www.todoist.com/help/todoist/features/use-task-quick-add-in-todoist-va4Lhpzz)
- [Android: avisos con estilo de llamada](https://developer.android.com/develop/ui/compose/notifications/call-style)

## Alarmas confiables (28 dic)

- Lo anotado con hora suena aunque no haya red: la alarma se pone al anotar.
- Lo marcado hecho en el teléfono no vuelve a sonar, aunque falte enviarlo.
- Cada mirada del teléfono envía primero lo que espera, con la app cerrada.
- Un enfoque calla la alarma de su tarea solo si se está trabajando en ella.
- Tras la tercera vez sin respuesta queda un aviso sin sonido.
- Hoy avisa si el teléfono está en silencio o en No molestar y hay alarmas.
