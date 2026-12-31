# Spec 06 · Hábitos

**Reemplazada por la [spec 18](18-habitos-minimos.md), mucho más pequeña (31 de diciembre de 2026). Esta no se construye.**

**Rama:** `spec/06-habitos` · **Día 6** · **Cubre:** R14

## Objetivo

Que lo que Jesús quiere repetir aparezca solo en su día, sin volver a
anotarlo, y que marcarlo sea un toque. Sin convertirlo en otra lista que
administrar.

**Un hábito es una tarea programada que se repite** (así lo definió
Jesús). Cada día que toca se comporta como una tarea de ese día: tiene su
hora, ocupa su rato y se puede acomodar. Lo único que no hace es entrar en
el plan de 3.

La cuarta auditoría de Codex avisó que aquí es donde la app más creció.
Por eso esta spec se recortó: sin historial semanal, con el formulario
plegado y con una sola salida cuando un hábito choca con una tarea.

## Qué puede hacer Jesús al terminar

1. En la pestaña Hábitos toca "Nuevo", escribe "Leer 20 minutos", deja
   "Todos los días" y guarda. Son tres toques y un texto.
2. Al día siguiente abre Hoy y ve una fila "Hábitos · 0 de 4 hoy" con un
   círculo por hábito. Toca uno y queda marcado.
3. En Hábitos toca el nombre de uno, elige "Editar el hábito", cambia
   "Todos los días" por "Lun a vie" y guarda. Vale desde hoy.
4. Deja de repetir uno. Desaparece de Hoy y de la lista.
5. Le pregunta a Claude "¿qué me falta hoy?" y Claude menciona también los
   hábitos que no marcó.
6. Hoy tiene una reunión a las 4:00 pm. En Hábitos toca "Caminar 20
   minutos", elige "Cambiar hora solo hoy" y lo pasa a las 6:00 pm.
   Mañana vuelve a aparecer a las 4:00.
7. Otro día está enfermo: toca el hábito y elige "Hoy no". Sale el aviso
   "Caminar se omitió hoy · Deshacer". El contador pasa de "de 4" a "de 3".
8. El jueves que viene tiene una cita a las 4:00 pm. Al anotarla, la app
   avisa en gris: 'A esta hora sueles caminar. Ese día "Caminar 20
   minutos" queda sin hora.' Guarda la cita sin elegir nada más.

## Qué es un hábito

Tiene un título, los días en que se repite y, opcionales, una hora con su
duración, un área y un ícono.

- **Se repite:** "Todos los días", "Lun a vie" o "Elegir días". Los siete
  círculos de los días solo aparecen con "Elegir días".
- **Hora:** opcional. Sirve para ordenar la fila de Hoy y para dibujarlo en
  la vista por horas. **No suena:** no hay alarma de hábito.
- **Duración:** aparece al poner hora, igual que en una tarea: 30 min
  (viene marcada), 1 hora u otra, de media hora en media hora. Un hábito
  de un minuto, como tomar agua, va mejor sin hora.
- **La hora es sugerida, no fija.** Jesús: "son horas sugeridas, por
  ejemplo leer 8 pm, pero se puede modificar". En el formulario se llama
  "Hora sugerida". Los días que toca, el hábito se dibuja en su hora y la
  app no propone ese rato para otra cosa. Pero si Jesús pone una tarea
  ahí, la tarea entra y el hábito queda sin hora ese día. Otro hábito no
  puede ir a la misma hora. Un hábito sin hora no guarda nada. Uno ya
  marcado o saltado hoy deja libre su rato de hoy.
- **Ícono:** opcional, entre seis. Si no se elige, usa el de su área. Si
  no tiene área ni ícono, usa el símbolo de repetir.
- **Máximo 6 activos.** Con seis, "Nuevo" dice "Ya tienes 6. Deja de
  repetir uno para agregar otro." Seis es un límite para obligar a
  elegir.

## Las reglas

- **No entra en el plan de 3.** No ocupa lugar en el plan, no sirve para
  confirmar el día, no cuenta para la racha con Julio, no cambia "Listo
  por hoy" y no entra en las tareas hechas de Semana. El plan es lo que
  Jesús elige cada noche; un hábito no se elige, viene solo.
- **Sí cuenta para las horas.** Su rato está ocupado para todo lo demás, y
  Claude y Semana lo saben.
- **Solo se marca el día de hoy.** No se marca ayer ni mañana.
- **No se acumula.** Si ayer no lo hice, hoy aparece una vez, igual que
  siempre. Sin rojo, sin la palabra "falló" y sin racha propia.
- Se puede desmarcar tocando el círculo otra vez. **Desmarcar no deshace
  el cambio de hora de hoy:** si hoy lo pasé a las 6:00 pm, sigue a las
  6:00 pm.
- **Editar un hábito vale desde hoy en adelante.** Los días anteriores no
  se tocan.
- "Dejar de repetir" lo saca de Hoy y de la lista, y conserva sus marcas.
  No hay papelera ni lista de archivados por ahora. **Vale desde hoy:**
  si lo dejo de repetir hoy, hoy ya no aparece.

## El hábito de hoy

**Tocar el nombre de un hábito** abre una hoja, si hoy toca. Se abre igual
desde la pestaña Hábitos y desde su bloque en Hoy por horas. El círculo no
abre nada: sigue marcando en un toque.

La hoja dice el nombre, "Hábito · hoy de 4:00 a 4:30 pm" (o "Hábito · hoy,
sin hora") y cuatro filas:

- **Hecho.** Lo marca.
- **Cambiar hora solo hoy.** Abre solo la parte de la hora: las horas
  libres sugeridas (hasta dos), "Otra hora" y "Hoy sin hora". No tiene día,
  ni alarma, ni duración: la duración es la del hábito. **Si el hábito no
  tenía hora,** al ponerle una por primera vez dura 30 minutos. Debajo
  recuerda "Mañana vuelve a las 4:00 pm." y el botón dice "Guardar". Si
  mañana no toca ese hábito, la frase es "La próxima vez vuelve a las
  4:00 pm." (el dibujo usa un hábito diario). Si la hora elegida la ocupa
  una tarea pendiente u otro hábito, avisa y pide otra: ponerlo ahí lo
  dejaría sin hora al instante.
- **Hoy no.** Lo salta hoy. Sale el aviso "Caminar se omitió hoy ·
  Deshacer". No es fallar.
- **Editar el hábito.** Abre el formulario; eso sí vale desde hoy en
  adelante.

Si hoy **no** toca ese hábito, tocar su nombre abre directo el formulario.

**Después de "Hoy no":**

- Desaparece de la fila de Hoy y de la vista por horas, y su rato queda
  libre.
- El contador baja: de "2 de 4 hoy" pasa a "2 de 3 hoy".
- En la pestaña Hábitos sigue a la vista, en gris, con "Hoy no" donde iba
  el círculo. Tocarlo lo recupera. Si su hora ya la ocupó otra cosa,
  vuelve sin hora por hoy y lo dice.

Lo que se acomoda hoy no toca mañana. Un hábito no se pasa a otro día:
mañana tiene el suyo.

## Cuando choca con una tarea

Una cita de un día no puede volverse un problema de todos los días.

- **Anoto una tarea donde hay un hábito,** en cualquier fecha: la tarea
  se guarda. Antes de guardar, la hoja avisa en gris, sin rojo: 'A esta
  hora sueles caminar. Hoy "Caminar 20 minutos" queda sin hora.' No hay
  que elegir nada. Ese día el hábito sigue apareciendo, en "Sin hora". Si
  luego la tarea se mueve o se quita, el hábito vuelve a su hora.
- **Guardo o edito un hábito cuya hora cae sobre tareas ya anotadas:** se
  guarda. La app dice la primera fecha —'El jueves 24 a las 9:00 am ya
  tienes "Preparar la demo". Ese día queda sin hora.'— y nada más.
- **Choca con otro hábito** en algún día que comparten: ahí sí pide otra
  hora. Dos hábitos a la misma hora chocarían todos los días.
- La app no mueve nada sola.

La regla, en una tabla (es la misma en todas las specs):

| Qué se cruza | Qué pasa |
|---|---|
| Tarea con otra tarea pendiente | Se rechaza |
| Tarea con un hábito pendiente | Se guarda la tarea y se avisa |
| Hábito nuevo o editado con una tarea | Se guarda el hábito y se avisa |
| Dos hábitos en un día que comparten | Se rechaza |
| Hora que la app o Claude sugieren | Nunca sobre un hábito |
| Tarea con algo ya hecho | Se permite |

### La hora efectiva

**El cruce con una tarea no se guarda en ningún lado: se calcula.** Cada
vez que se lee un día, el servicio mira la hora que el hábito tiene ese
día (la suya, o la que Jesús le cambió solo hoy) y revisa si alguna tarea
pendiente se cruza con su rato.

- Si ninguna se cruza, el hábito va a su hora.
- Si alguna se cruza, su **hora efectiva** queda vacía: sale en "Sin
  hora". No se escribe nada.
- Cuando desaparece el último cruce, vuelve solo a la hora que tenía ese
  día.

Así no hay que escribir ni borrar excepciones cada vez que una tarea se
mueve. Los casos, uno por uno:

- **Una tarea larga ocupa dos hábitos seguidos:** los dos quedan sin
  hora. Al quitarla, los dos vuelven.
- **Dos tareas ocupan partes de un hábito largo:** quitar una todavía no
  lo recupera. Vuelve cuando se va la última.
- **Completar, eliminar, acortar o mover la tarea** libera el rato y el
  hábito vuelve a su hora.
- **Un hábito que hoy pasé de las 4:00 a las 6:00 pm** y quedó tapado
  por una tarea, al liberarse vuelve a las 6:00, no a las 4:00.
- **Un hábito que Jesús dejó "Hoy sin hora"** sigue sin hora aunque el
  rato quede libre. Eso sí es una decisión suya y sí se guarda.
- **Deshacer una tarea hecha** la vuelve pendiente: si su rato es el de
  un hábito, la tarea conserva su hora y el hábito vuelve a quedar sin
  hora.
- Un hábito ya marcado o saltado no se desplaza: ya no ocupa su rato.

Cada vez que una herramienta de tareas cambia algo, su respuesta trae la
**lista de hábitos afectados**: los que quedaron sin hora y también los
que la recuperaron. Con eso la app y Claude muestran el aviso gris sin
calcular nada.

## Dónde se ve

| Lugar | Cómo |
|---|---|
| Hoy, en lista | Una sola fila: "Hábitos · 2 de 4 hoy" y un círculo por hábito con su ícono. Hecho: **el ícono se queda** y aparece un check pequeño en la esquina, para saber cuál se marcó. Cada círculo es un botón. **Con 5 o 6 hábitos,** el título y el contador van arriba y los círculos en una línea debajo: seis no caben al lado del título |
| Hoy, por horas | Los que tienen hora, como un bloque igual al de una tarea, con el ícono de repetir delante del nombre. Hecho: tachado y gris, como una tarea hecha. **Los pendientes sin hora van en la sección "Sin hora",** con el ícono de repetir. Esta vista llega en la spec 07 |
| Semana | No se listan. Un día sin tareas pero con hábitos con hora dice "3 hábitos con hora" en vez de "Libre" (spec 04) |
| Pestaña Hábitos | La lista completa |

En la pantalla de planificar un día no aparecen.

Si hoy no toca ningún hábito, la fila de Hoy no aparece.

## Pestaña Hábitos

```
 Hábitos                       [ + Nuevo ]
 Hoy: 2 de 4

 ┌──────────────────────────────────────┐
 │ (gota) Tomar agua al despertar   (✓) │
 │        Todos los días · 7:00 am      │
 └──────────────────────────────────────┘
 ┌──────────────────────────────────────┐
 │ (pasos) Caminar 20 minutos       ( ) │
 │        Todos los días · 4:00 pm      │
 └──────────────────────────────────────┘
 ┌──────────────────────────────────────┐
 │ (libro) Leer 20 minutos          ( ) │
 │        Todos los días · 8:00 pm      │
 └──────────────────────────────────────┘
```

- Cada hábito va en su tarjeta: su ícono, su nombre, cuándo se repite y a
  qué hora, y su círculo. **Nada más.**
- El círculo de la derecha marca el hábito hoy.
- Tocar el nombre abre la hoja del hábito de hoy, o el formulario si hoy
  no toca.
- Uno que hoy no toca sale sin círculo y dice cuándo toca: "Lun a vie".
- Uno saltado hoy sale en gris con "Hoy no".
- Abajo, una sola frase: "Se repiten solos. No cuentan para tu plan ni tu
  racha."
- Sin hábitos: "Todavía no tienes hábitos" y el botón "Nuevo".

**No hay historial semanal.** Antes cada hábito mostraba sus siete días.
Se quitó de la primera versión: con seis hábitos eran 42 marcas con varios
significados de color, y cada vez que se editaba un hábito había que
rehacer el pasado. Si después de usarlo Jesús lo echa de menos, se vuelve
a discutir. Las marcas se guardan igual.

## Formulario (nuevo y editar)

Un solo formulario para las dos cosas. **Abre plegado,** para que crear un
hábito sencillo no obligue a mirar veinte opciones:

```
 ‹  Nuevo hábito

 ¿Qué quieres repetir?
 [ Leer 20 minutos                      ]

 Se repite
 [Todos los días] [Lun a vie] [Elegir días]

 Hora sugerida                Sin hora  ›
 Área                         Sin área  ›
 Ícono                     El del área  ›

 [          Guardar hábito             ]
```

- Solo el texto es obligatorio. Al abrir viene con "Todos los días", "Sin
  hora", "Sin área" y "El del área".
- **Tocar "Hora sugerida"** despliega ahí mismo las horas ("Sin hora", hasta dos
  libres sugeridas y "Otra hora") y, debajo, la **Duración**. Se llama
  igual que en las tareas.
- **Tocar "Área"** despliega las áreas de la persona y "Sin área".
- **Tocar "Ícono"** despliega los seis íconos y "Usar el del área", para
  poder volver al automático.
- Botón "Guardar hábito".
- **Al editar** uno existente, el título es "Editar hábito" y debajo dice
  "Desde hoy en adelante". Abajo aparece "Dejar de repetir".

## Servicio y conector

- Tablas `habits` y `habit_checks` y funciones `save_habit`, `check_habit`,
  `adjust_habit_day` y `habits`, como en `03-arquitectura.md`.
  - `habits` guarda `starts_on` (desde qué día existe), `duration_min` y
    `ended_on` (cuándo dejó de repetirse).
  - **Qué días existe un hábito:** una fecha cuenta si `starts_on <=
    fecha` y `ended_on` está vacío o `fecha < ended_on`. Dejar de repetir
    hoy pone `ended_on` en hoy, así que hoy ya no sale.
  - Un hábito sin hora que recibe hora por primera vez toma 30 minutos.
  - `habit_checks` tiene una fila por hábito y fecha, también fechas
    futuras, con `done`, `skipped`, `start_time` (otra hora solo ese día) y
    `no_time`. `done` y `skipped` nunca van juntos.
  - **`no_time` guarda solo una decisión de Jesús** ("hoy sin hora", o
    sin hora en una fecha futura). Que una tarea tape al hábito no
    escribe ninguna fila: es la hora efectiva, que se calcula al leer
    (ver "La hora efectiva").
- `organize` y `capture` no reciben nada sobre hábitos. Guardan la tarea;
  la hora efectiva hace el resto. Su respuesta trae los hábitos
  afectados.
- `summary()` y la vista `resumen` de `listar_tareas` incluyen los hábitos
  de hoy y si están marcados. La vista `dia` trae **todos** los hábitos
  de ese día con su hora efectiva, también los que quedaron sin hora. La
  vista `semana` trae los ratos que ocupan. Así Claude sabe qué está
  libre.
- **Vista nueva `habitos` de `listar_tareas`** (llama a `habits`): todos
  los hábitos activos, también los que hoy no tocan, con su definición
  completa (nombre, días, hora sugerida, duración, área, ícono, desde
  cuándo) y la lista de íconos válidos. Es lo que Claude lee antes de
  editar uno.
- **Dos herramientas nuevas** (decisión 32, "la IA primero": lo que hace
  la app también se hace desde Claude). Antes los hábitos solo se creaban
  y se marcaban en la app.

  | Herramienta | Llama a | Qué hace |
  |---|---|---|
  | `guardar_habito` | `save_habit` | Crea un hábito, lo cambia "desde hoy en adelante" o lo deja de repetir. Mismos campos que el formulario: nombre, días, hora sugerida, duración, área, ícono. Un campo que no viene se conserva. Lleva `client_id` al crear: repetir la llamada no crea otro |
  | `ajustar_habito` | `check_habit` y `adjust_habit_day` | Lo de un solo día. Cada llamada dice qué acción es (tabla de abajo) |

  Las acciones de `ajustar_habito`, cada una con su nombre para que
  Claude no tenga que adivinar:

  | Acción | Qué hace | Cuándo |
  |---|---|---|
  | `hecho` | Lo marca | Solo hoy |
  | `deshacer_hecho` | Lo desmarca. Conserva la hora cambiada de hoy | Solo hoy |
  | `hoy_no` | Lo salta | Solo hoy |
  | `recuperar` | Deshace "hoy no". Si su rato ya está tapado, vuelve sin hora y lo dice | Solo hoy |
  | `cambiar_hora` | Otra hora solo ese día. Rechaza una hora ocupada | Solo hoy |
  | `sin_hora` | Ese día va sin hora | Hoy o una fecha futura |
  | `restablecer_hora` | Vuelve a la hora normal del hábito | Hoy o una fecha futura |

  Las dos herramientas devuelven cómo quedó el hábito y su día. Aplican
  las mismas reglas que la app: el séptimo activo se rechaza, solo se
  marca hoy, dos hábitos a la misma hora se rechazan.
- Instrucciones para Claude:
  - No proponer hábitos como tareas del plan ni contarlos como tareas
    hechas.
  - **Si Jesús pide una hora donde hay un hábito, no preguntar.** Guardar
    la tarea y avisar con la frase de la app: 'A esta hora sueles
    caminar. Hoy "Caminar 20 minutos" queda sin hora.' La hora de un
    hábito es sugerida (decisión 31).
  - **Al proponer una hora por su cuenta, nunca el rato de un hábito.**
  - Crear un hábito solo cuando Jesús pide algo que se repite; si no está
    claro, preguntar "¿es de todos los días o solo de hoy?".
  - Marcarlo hecho solo cuando Jesús dice que lo hizo.
  - Antes de dejar de repetir uno, preguntar.
- Cada persona solo ve y cambia sus hábitos y sus cambios de un día.

## Fuera de esta spec

El historial semanal de cada hábito, alarma de un hábito, racha de cada
hábito, estadísticas, marcar días pasados, metas ("3 veces por semana"),
cantidades ("8 vasos"), pausar por vacaciones, saltar o cambiar de hora un
día futuro (solo se puede dejar sin hora), lista de hábitos dejados.

## Cómo se prueba

- Pruebas SQL: un hábito solo aparece los días que toca y nunca antes de
  `starts_on`; el séptimo activo se rechaza; marcar dos veces no duplica;
  no se marca otro día que hoy; dejar de repetir conserva las marcas;
  mover la hora hoy no cambia la de mañana; **desmarcar conserva la hora
  cambiada de hoy**; saltarlo hoy libera su rato, baja el contador y no lo
  deja como no hecho; recuperarlo con su rato ocupado lo deja sin hora;
  hecho y saltado a la vez se rechaza; `plan_day`, `streak` y el conteo
  de `week` no cambian con hábitos; Julio no ve los hábitos de Jesús ni
  sus cambios de un día; dejar de repetir hoy lo quita desde hoy
  (`fecha < ended_on`); un hábito sin hora que recibe hora toma 30
  minutos.
- **Desde Claude:** una prueba de punta a punta de `guardar_habito`, otra
  de `ajustar_habito` (las siete acciones) y otra de la vista `habitos`.
  Y la prueba de Jesús: dice "crea el hábito leer a las 8 de la noche",
  "ya caminé" y "hoy la caminata a las 6", y ve los tres cambios en la
  app sin tocarla.
- **Pruebas SQL de los cruces** (pasaron aquí desde la spec 01, porque
  aquí nacen las tablas). Todas comprueban la hora efectiva, y que **no
  se escribe ninguna fila en `habit_checks` por el cruce:**
  - una tarea sobre el rato de un hábito se guarda, y ese día la hora
    efectiva del hábito queda vacía;
  - al quitar, mover, acortar, completar o eliminar la tarea, el hábito
    recupera su hora;
  - una tarea que tapa dos hábitos seguidos deja a los dos sin hora;
  - con dos tareas sobre un hábito largo, quitar una no lo recupera y
    quitar la segunda sí;
  - un hábito pasado hoy de 4:00 a 6:00 pm y tapado, al liberarse vuelve
    a las 6:00;
  - un hábito con "Hoy sin hora" sigue sin hora con el rato libre;
  - deshacer una tarea hecha vuelve a dejar al hábito sin hora;
  - la respuesta de `organize`, `capture` y `complete` trae los hábitos
    afectados, también los que recuperan su hora;
  - un hábito cuya hora cae sobre tareas ya anotadas se puede guardar y
    esas fechas salen sin hora;
  - dos hábitos a la misma hora en un día compartido se rechazan;
  - `week` y `day` devuelven los hábitos con su hora efectiva.
- Prueba en el teléfono: los ocho puntos de arriba. **La hoja del hábito
  de hoy se prueba desde la pestaña Hábitos,** porque la vista por horas
  todavía no existe; los bloques se prueban en la spec 07. Y comprobar
  que la racha y "Listo por hoy" no cambian al marcar hábitos.

## Preguntas abiertas

1. Tras la primera semana: ¿Hábitos sigue como pestaña o se entra desde
   Hoy? (Codex y Claude no coincidieron; Jesús la dejó "por ahora".)
2. ¿Hace falta que un hábito con hora suene? Se decide después de usarlos.
3. ¿Jesús echa de menos ver qué días hizo cada hábito? Si sí, vuelve el
   historial.
