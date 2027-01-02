# Spec 03 · App Android

**Rama:** `spec/03-app` · **Días 3 y 4** · **Cubre:** R1, R2, R3, R5, R6, R9, R10, R13 y parte de R16

## Objetivo

Lo rápido en un toque: capturar, ver qué toca, anotar en una fecha (con
hora si hace falta), confirmar el día y que una alarma de verdad obligue a
hacerlo.

Al terminar esta spec, Jesús ya puede usar la app todos los días. Lo que
viene después (misiones, semana, hábitos, vista por horas) se suma sin
cambiar este camino.

Todo se diseña para un teléfono y una mano. **Cómo se ve cada pantalla
está en [`04-diseno.md`](../04-diseno.md)** y dibujado en
[`diseno/`](../../diseno/README.md). Los dibujos de esta spec muestran qué
contiene cada pantalla, no su aspecto final.

## Pantallas de esta spec

Barra de abajo con tres pestañas al terminar esta spec: **Hoy · Inbox ·
Racha**. **Semana** entra en la spec 04 y **Hábitos** en la 06; el orden
final es Hoy · Inbox · Semana · Hábitos · Racha. Encima de la barra va
el campo **"¿Qué tienes en la cabeza?"**, siempre visible salvo en Racha
y en las pantallas interiores (Para después, Perfil, una misión).

### Hoy (la que abre)

```
 Hoy                               (6)  (J)
 Mié 23 dic

 ┌──────────────────────────────────────┐
 │ (maletín) Lo primero   9:00–10:30 am │
 │           Trabajo                    │
 │ Probar el bot                        │   ← grande
 │ con datos reales                     │
 │ [            ✓ Hecha               ] │
 └──────────────────────────────────────┘
 ┌──────────────────────────────────────┐
 │ □ Avanzar login de Tindivo  (cohete) │
 │   11:00 am · Tindivo                 │
 │ ──────────────────────────────────── │
 │ □ Llamar al banco           (moneda) │
 │   Sin hora · Finanzas                │
 └──────────────────────────────────────┘
 2 más anotadas para hoy  ⌄

 (amanecer) Planificar mañana          ›
 [ + ¿Qué tienes en la cabeza?          ]
```

- Arriba a la derecha: la racha (abre Racha) y el círculo con la inicial
  (abre Perfil).
- **Lo primero** es la única tarjeta grande. Lleva el ícono y el color de
  su área, su hora si la tiene y un botón "Hecha" del color del área.
- Las otras elegidas van **juntas en una sola tarjeta**, separadas por una
  línea, cada una con su casilla del color del área. Debajo del título, su
  hora o "Sin hora", y el nombre del área. Así solo lo primero se ve
  grande.
- Tocar la casilla o "Hecha" completa la tarea (animación corta y
  vibración). Aparece "Deshacer" unos segundos. La siguiente pendiente pasa
  a ser lo primero.
- **Deshacer con el plan lleno:** si mientras tanto entró otra y ya hay 3
  pendientes, la tarea vuelve como anotada de hoy: "Tarea recuperada. Tu
  plan sigue completo." Si su hora ya la ocupó otra, vuelve sin hora y el
  aviso lo dice: "Tarea recuperada, sin hora: las 11:00 am ya están
  ocupadas."
- **Tocar el título de una tarea abre sus acciones,** en una hoja con su
  nombre: **Cambiar hora** (o **Poner hora**), **Quitar hora**, **Otro
  día**, **Al Inbox**, **Cambiar texto** y **Eliminar** (en rojo). Vale
  en Hoy y dentro de un día. Mantener presionada hace lo mismo: queda
  como atajo, pero nada depende de conocerlo.
- "2 más anotadas para hoy" las despliega ahí mismo.
- **Planificar mañana** abre el día de mañana. De día es una línea
  discreta. Desde la hora de la alarma de planificar, o cuando Julio ya
  confirmó, se vuelve tarjeta amarilla: "Planificar mañana · Julio ya
  confirmó. Tienes hasta las 11:59 pm". Confirmado dice "Mañana listo".
- **Listo por hoy:** con todo lo elegido hecho, la tarjeta grande se
  reemplaza por "Listo por hoy · Terminaste lo que elegiste. Lo demás
  puede esperar." Una sola línea plegada guarda lo demás: "Ver 5 hechas y
  2 anotadas". El número de hechas es el real del día, no solo las
  elegidas. Las anotadas siguen ahí, sin parecer obligación. **Solo
  aparece si hay al menos una elegida hecha y ninguna pendiente.** Si el
  plan quedó vacío porque las tareas se eliminaron o se movieron, se ve
  "Hoy sin plan".
- **Hoy sin plan:** si hoy no está confirmado, una tarjeta que dice "Elige
  por dónde empezar · Tienes 2 tareas anotadas para hoy. Confirma con cuál
  empiezas." con un solo botón, "Planificar hoy". Debajo, lo anotado para
  hoy **sin casillas** (para que no parezca que ahí se elige), los
  hábitos, la próxima misión y "Planificar mañana".
- **Planificar hoy** abre Un día con "Miércoles 23 · Hoy": lo anotado ya
  viene elegido, una sola línea dice "Confirmar hoy no cambia la racha." y
  el botón dice "Confirmar hoy". **Basta una tarea:** el mínimo de dos es
  solo para mañana. Al confirmar vuelve a Hoy, con lo primero a la vista.

El botón "Por horas", la fila de hábitos y la línea de la próxima misión
no existen todavía: llegan con las specs 07, 06 y 04.

### Inbox

- Lo más nuevo arriba. Arriba dice cuántas hay: "4 por decidir".
- Lo que se captura en la app entra **sin área**: la captura no pregunta
  nada. Se cambia tocando el ícono, o lo pone Claude. Decidió Claude: una
  pregunta más al capturar frena lo más usado.
- Cada tarea es una tarjeta con el ícono de su área y tres botones de
  solo texto: **Hoy · Mañana · Otro día**.
- A la derecha del título, un menú de tres puntos. Abre una hoja con el
  nombre de la tarea y cuatro filas: **Cambiar texto**, **Cambiar área**,
  **Para después, sin fecha** y **Eliminar** (en rojo). Eliminar muestra
  "Deshacer" unos segundos; el servicio no la borra de verdad hasta
  después. Desde la 0.6.0 también se elimina deslizando a la izquierda
  (spec 15): lo pidió Jesús el 30 de diciembre, y "Deshacer" ya es seguro.
- **Otro día** abre la hoja **¿Cuándo?** (abajo).
- **Hoy con sitio en el plan:** si hoy ya está confirmado y hay menos de
  3 elegidas pendientes, la tarea entra al final del plan, como elegida.
  Si hoy no tiene plan confirmado, queda anotada para hoy y nada más.
- **Hoy con el plan lleno:** abre la hoja **"¿Qué tarea reemplazas?"**.
  Dice 'Entra "Responder a Víctor".' y muestra las tres elegidas, cada
  una con "Sacar". Debajo: "La que saques seguirá anotada para hoy." y la
  salida "Solo anotar para hoy", un botón de ancho completo. La que entra
  ocupa el lugar de la que sale. Los dos cambios se envían juntos y
  después aparece "Responder a Víctor está en tu plan · Deshacer".
- Tocar el ícono del área la cambia: salen las de la persona, un toque.
- **Al final, la fila "Para después · 3 sin fecha".** Abre la lista de lo
  que no tiene día.
- Con el Inbox vacío: "Nada pendiente de decidir".

### Hoja ¿Cuándo?

Una sola hoja para decidir día y hora. Sirve desde el Inbox, desde "Otro
día", desde "Poner hora" y desde la fecha de un paso de misión.

```
 Al abrir                          Si toco "Poner hora"

 ¿Cuándo?                          ¿Cuándo?
 Revisar contrato de alquiler      Revisar contrato de alquiler

 [Hoy 23][Mañana 24][Vie][Sáb 26]  [ Sábado 26            Cambiar ]
 [Dom 27][Lun 28][Mar 29][Otra     Hora                 Quitar hora
                          fecha]   [9:00 am][3:00 pm][Otra hora]
 [ Poner hora          Opcional ]  Duración
                                   [30 min][1 hora][2 horas][Otra]
 [ Guardar para el sábado 26 ]     Sonar una alarma a esa hora ( o )
 Para después, sin fecha           [ Guardar para el sábado 26, 3:00 pm ]
```

- **Aparece por partes.** Poner fecha fue una de las razones por las que
  Jesús dejó Todoist: aquí, elegir un día y guardar son dos toques y no se
  ve nada más.
- Hora, duración y alarma aparecen solo si se toca "Poner hora". "1 hora"
  viene marcada. La duración va de media hora en media hora.
- **Horas sugeridas:** hasta dos, y solo ratos libres donde cabe la
  duración completa. Se buscan desde ahora si el día es hoy, o desde las
  9:00 am si es otro día, y se vuelven a calcular al cambiar la duración.
  Si no hay ninguna, no se muestra ninguna: queda solo "Otra hora".
- **Hora ocupada por otra tarea:** dos tareas pendientes no pueden ir a
  la vez. Si con "Otra hora" o al alargar la duración se pisa otra tarea
  pendiente, bajo las horas sale un aviso rojo suave que dice qué hay
  ahí: '"Avanzar login de Tindivo" ocupa de 11:00 am a 12:00 pm.' Sirve
  igual si el cruce empieza antes o después. Al lado de la hora elegida
  aparece la siguiente libre, para arreglarlo con un toque. El botón de
  guardar se apaga y dice "Elige otra hora". Una tarea ya hecha no
  estorba.
- **El aviso trae una salida,** en una línea debajo: **Ver esa tarea.**
  Abre su hoja de acciones, donde se le puede quitar la hora o
  cambiársela. Es lo que sirve cuando una reunión se alarga: se le quita
  la hora a lo que venía después, sin reordenar el día entero.
- **Si la hora elegida es la de un hábito, no hay freno** (decisión 31).
  La hora de un hábito es sugerida. Sale un aviso gris, no rojo, con el
  ícono de repetir: 'A esta hora sueles caminar. Hoy "Caminar 20 minutos"
  queda sin hora.' El botón de guardar sigue prendido y no hay nada que
  elegir. Vale para cualquier fecha ("Ese día…"). Las horas que la app
  sugiere nunca caen sobre un hábito.
- **Si no queda sitio:** "Hoy ya no quedan 2 horas seguidas." con dos
  botones: **Guardar sin hora** y **Cambiar de día**.
- **Un rato no pasa de medianoche.** Si la duración se pasa del día:
  "Elige una duración que termine hoy."
- **Si justo otro guardó esa hora** (Claude, por ejemplo), el servicio
  rechaza y sale el mismo aviso. Nunca quedan dos cosas a la vez.
- Si se llega desde "Poner hora" de una tarea que ya tiene día, la hoja
  abre directo en la segunda parte.
- "Otra hora" abre el reloj del sistema. "Otra fecha" abre el calendario
  del sistema.
- **Mover de día una tarea que ya tiene hora:** conserva su hora. Si allá
  ese rato lo ocupa otra tarea pendiente, la app pregunta antes de mover:
  'El jueves a las 3:00 pm ya tienes "Reunión".' con tres botones:
  **Cambiar hora**, **Mover sin hora** y **Cancelar**. Nunca le quita la
  hora ni le apaga la alarma sin que Jesús lo elija. Si allá lo que hay
  es un hábito, se mueve sin preguntar y sale el aviso gris.
- El botón dice lo que va a pasar: "Guardar para el sábado 26, 3:00 pm".
- El interruptor de la alarma aparece recién con la spec 05.
- "Para después, sin fecha" manda la tarea a Para después.

### Para después

Se llega desde la fila al final del Inbox. La lista de lo que no tiene
día, cada cosa con dos botones: **Al Inbox** y **Poner fecha**
(abre ¿Cuándo?). No tiene campo de captura. Vacía: "Nada guardado para
después".

### Un día

Una sola pantalla que sirve para cualquier fecha. Se llega desde Hoy, desde
la alarma y, en la spec 04, tocando un día en Semana.

```
 ‹  Jueves 24
    Mañana

 Tu plan · 2 elegidas
 ┌──────────────────────────────────────┐
 │ (1) Lo primero                 Sacar │
 │     Preparar la demo                 │
 │     Trabajo                          │
 │     [ 9:00 am ]                      │
 │ ──────────────────────────────────── │
 │ (2) Comprar regalo de Juan     Sacar │
 │     Personal                         │
 │     [ Poner hora ][ Poner primera ]  │
 └──────────────────────────────────────┘

 Otras tareas
 Responder a Víctor · Inbox          [Elegir]
 Renovar el dominio · Pendiente del martes [Elegir]
 Ordenar el escritorio · Pendiente de hoy [Elegir]
 Ver 7 más ⌄

 [ + Anotar para el jueves ] [ ☆ Misión ]
 [ ✓ Confirmar mañana ]
```

- **No lleva instrucciones.** A las 11:40 pm Jesús solo quiere terminar:
  dos tareas ya elegidas y el botón de confirmar tienen que bastar.
- La primera dice "Lo primero". Las demás tienen **Poner primera**.
- **Sacar** la quita del plan y la deja anotada para ese día. No la manda
  al Inbox ni la borra.
- Tocar la hora (o "Poner hora") abre ¿Cuándo? en la parte de la hora.
- Lo que ya estaba anotado para ese día sale primero y ya elegido, hasta
  tres. Si no hay nada que cambiar, confirmar es un toque.
- **Lo que viene elegido es un borrador hasta confirmar.** No se guarda
  como plan hasta tocar el botón. Si el día ya estaba confirmado, la
  pantalla carga el plan real, con su orden, y no una propuesta nueva.
- **Las candidatas** van bajo "Otras tareas" y dicen de dónde vienen:
  "Inbox", "Pendiente del martes", "Pendiente de hoy". Se muestran tres y
  "Ver 7 más", con el número real. **El orden es el del servicio,** el
  mismo que usa Claude: primero lo anotado para ese día; después, en día
  laboral, lo pendiente del área de trabajo (el caso real de Jesús, que
  tenía trabajo pendiente y eligió otra cosa); después lo demás pendiente
  de días anteriores; y al final el resto del Inbox.
- **Con tres elegidas,** el título dice "Tu plan está completo" y las
  candidatas se pliegan en una línea, "Ver otras tareas". Siguen a un
  toque: para cambiar una hay que poder ver qué más hay.
- El botón dice qué día confirma: **Confirmar mañana** o **Confirmar
  hoy**. Aparece solo para esos dos días.
  - **Mañana:** activo con 2 o 3 elegidas. Con menos dice "Elige 2 para
    confirmar".
  - **Hoy:** activo con 1 a 3. Sin ninguna dice "Elige una para
    confirmar".
- **Confirmar mañana** lleva a Racha, que ya muestra el resultado. Solo
  la primera vez: si después Jesús ajusta el plan, se queda donde estaba.
  **Confirmar hoy** vuelve a Hoy.
- **Mañana descanso.** En Planificar mañana, debajo de las candidatas,
  hay una acción discreta de solo texto: "Mañana descanso". Al tocarla
  pregunta: "¿Mañana descansas? Cuenta para la racha. Tus tareas anotadas
  se quedan donde están." con dos botones, **Volver** y **Confirmar
  descanso**. Hay que declararlo hasta las 11:59 pm. Un día vacío nunca
  se toma como descanso. No aparece en Planificar hoy.
- "Poner hora", "Poner primera" y "Elegir" miden 44 de alto.
- Los hábitos no aparecen aquí: no se eligen.
- En cualquier otra fecha no hay plan ni confirmar: es solo la lista de lo
  anotado, para ver y ajustar.
- El campo de abajo aquí anota directo en ese día, no en el Inbox.
- Tocar el título de una tarea abre sus acciones, igual que en Hoy. Ahí
  está **Otro día**.

### Racha

- La tarjeta amarilla con el número grande y "días juntos". Debajo: "Sube
  cuando los dos confirman el plan de mañana." La hora límite se dice una
  sola vez, en la fila de quien falta. Sobre el historial, a la derecha:
  "Confirmado la noche antes"
- Para mañana, una fila por persona: "Tú · Pendiente · tienes hasta las
  11:59 pm", "Julio · Confirmó a las 8:55 pm".
- Si a Jesús le falta: el botón "Planificar mañana".
- Si Jesús ya confirmó y Julio no: "Tu plan está listo. Falta Julio." Sin
  botón: ya no hay nada que hacer. Es a donde se llega al confirmar
  primero.
- Si Jesús declaró descanso, su fila dice "Mañana descanso". Julio solo
  ve que confirmó.
- Cuando los dos cumplieron: el número sube y la tarjeta amarilla dice
  "7 días juntos · Mañana listo · jueves 24". Ya no explica la regla ni
  repite la hora límite: tiene que sentirse "ya está".
- **Días planificados:** siete fechas con la hora de cada uno, o "Se
  reinició: faltó un plan".
- Se actualiza al abrir la app y al entrar a la pestaña. Sin conexión
  dice de cuándo es lo que muestra: "Última actualización, 9:42 pm".
- No tiene campo de captura. No muestra tareas.

## Capturar

- Escribir y enviar. La tarea aparece al instante y el campo queda listo
  para la siguiente. No pregunta nada.
- Sin internet se guarda en el teléfono y se envía sola cuando vuelve. Cada
  captura lleva un identificador único para que un reintento no la duplique.
- **Como quedó construido:** toda captura entra primero a la cola del
  teléfono y sale solo cuando el servicio responde que la guardó. El campo
  se vacía solo si quedó guardada. La cola es de cada persona y no se
  borra al cerrar sesión.
- Si el servicio rechaza una captura (por ejemplo, más de 200 letras), no
  se pierde: queda en Inbox con **Corregir** y **Descartar**, sin frenar
  las demás.
- Para dictar se usa el micrófono del teclado.

## Sin internet

Arriba aparece un aviso oscuro y corto: "Sin conexión. Puedes seguir
anotando." Se puede ver la última copia y capturar. Completar, mover y
confirmar necesitan conexión: si no hay, la app lo dice y no finge que
funcionó.

- **Lo que necesita conexión se ve apagado:** el botón "Hecha" en gris,
  las casillas y los círculos de hábitos atenuados. Al tocarlos sale una
  línea: "Necesitas conexión para marcarla como hecha."
- **Lo ya hecho se sigue distinguiendo.** Un hábito marcado conserva su
  check a la vista; lo que se apaga es el aspecto de botón, no la marca.
- **La copia lleva su fecha.** Si la última copia no es de hoy, la app no
  la presenta como hoy. El aviso dice "Sin conexión. Última copia del
  miércoles 23." y el encabezado muestra esa fecha.
- La racha que se ve arriba puede estar vieja. En la pestaña Racha dice
  "Última actualización, 9:42 pm".
- Al anotar sin conexión: "Guardada en este teléfono. Se enviará al volver
  la conexión." Con varias: "3 anotaciones pendientes de enviar".
- Al volver la conexión, el aviso se va y todo se actualiza.
- **Datos de otro día, aunque haya conexión.** Si la app quedó abierta
  desde ayer, o abre con una copia vieja, se compara el día en que se
  cargaron los datos con el de ahora. Si cambió: se puede leer y capturar,
  pero mover, completar o planificar espera a tener los datos de hoy. Si
  se toca antes, la app primero se actualiza y no envía nada; después
  dice: "Estabas viendo una copia de otro día. Ya está al día: repite lo
  que querías hacer." Sin conexión sale el aviso normal. Con datos de
  otro día no se muestra "Mañana listo".
- La copia es de cada persona, se borra al cerrar sesión y no sale del
  teléfono: ni copias en la nube ni traspaso a otro teléfono.

### Confirmar sin conexión

**Confirmar sin conexión no cuenta para la racha.** Nunca se muestra
"Mañana listo" si el servicio no respondió. Tampoco se dice que el plan
quedó guardado en el teléfono: solo las anotaciones se guardan ahí.

Hay dos casos y no son lo mismo:

| Qué pasó | Aviso rojo suave, sobre el botón | Botón |
|---|---|---|
| No había conexión: no se llegó a enviar | "Sin conexión. Tu plan todavía no se confirmó." | Apagado: "Esperando conexión" |
| Se envió y se perdió la respuesta | "No pudimos comprobar la confirmación." | "Comprobar" |

- **Al volver la conexión, la app primero pregunta al servicio** si ese
  día ya quedó confirmado. Si sí, va a Racha como siempre. Solo si no,
  ofrece "Reintentar". Así no dice "no se confirmó" de algo que sí se
  confirmó a las 11:59:52 pm.
- **Cómo pregunta:** "Comprobar" y la vuelta de la conexión llaman a
  `day(date)` con la fecha que se estaba planificando. La respuesta trae
  la confirmación propia de esa fecha: `confirmed_at` (vacío si no hay) y
  `rest` (si fue descanso).
- **Se conserva la fecha que se estaba planificando.** Si la conexión
  vuelve después de la medianoche, no se confirma el día siguiente por
  error. La app dice: "Ya pasó el plazo de la racha. Puedes organizar
  hoy." y el botón pasa a "Confirmar hoy".
- **En esa pantalla, lo que guarda cambios se ve apagado:** "Poner hora",
  "Sacar", "Elegir" y "Misión". Lo elegido se queda como está mientras la
  pantalla siga abierta.
- **Un solo aviso:** el de abajo, junto al botón. El aviso oscuro de
  arriba no se repite en esta pantalla.

## Alarma de planificar

- Diaria, a la hora que elija Jesús (por defecto 9:30 pm). Antes de sonar
  pregunta al servicio si mañana ya está confirmado; si lo está, no suena.
- Pantalla completa amarilla: la hora, "Hora de planificar mañana", y
  "Tienes hasta las 11:59 pm".
- Botones: **Planificar ahora** y **Recordarme en 30 minutos**.
- Si el otro ya confirmó, la pantalla lo dice: "Julio ya confirmó su día.
  Faltas tú." Viene en la misma consulta; sin conexión no se muestra.
- Desde las 11:30 pm ya no ofrece posponer.
- La alarma recuerda **qué fecha** tocaba planificar. Si se ignora y cruza
  la medianoche, sigue abriendo esa fecha, que ahora es hoy: la racha ya se
  perdió, pero el día todavía se puede ordenar.
- Suena 45 segundos, una sola vez. Vuelve a los 30 minutos **solo si se toca
  "Recordarme en 30 minutos"**. Antes volvía sola hasta las 11:30 pm; a
  Jesús le llegó "de la nada" y se cambió el 31 de diciembre de 2026.
- Sobrevive a reiniciar el teléfono.
- Sin conexión, usa lo último que dijo el servicio: la fecha, la zona y si
  ya estaba confirmado. Con la sesión cerrada no suena.
- Si falta un permiso (avisos, alarma exacta o pantalla completa), una
  franja lo dice en toda la app y en Perfil, y al tocarla abre el ajuste.
- Al abrir, la app pide solo el permiso de avisos, con el diálogo del
  sistema. Alarma exacta y pantalla completa vienen dados al instalar; si
  alguno falta, lo dice la franja. Decidió Claude: un texto propio antes
  del diálogo sería una pantalla más, y la franja ya explica qué falta.
- **Se prueba en el teléfono real antes del día 3,** no al final: es lo
  más incierto de toda la app (ver "Antes de empezar").

Que una tarea suene a su hora llega en la spec 05.

## Entrar

**Con Google** (decisión 36, Jesús el 2026-12-19: "sea login con
google"). Un solo paso, una sola vez:

- Un botón: "Continuar con Google". Debajo: "No hay contraseña. Usamos tu
  cuenta de Google solo para saber quién eres."
- Si es la primera vez, se crea la cuenta con las áreas Trabajo y
  Personal, y entra directo a Hoy.
- Si algo falla: "No pudimos entrar con Google. Prueba otra vez."
- **Ya no hay código por correo.** La pantalla está redibujada
  (`diseno/capturas/Entrar.png`).
- En local, y solo en la versión de prueba, hay dos botones para entrar
  con cuentas ficticias. La versión real no los tiene.
- Cualquiera con una cuenta de Google puede entrar. Ya no son solo dos
  cuentas.

## Perfil

Se abre desde el círculo con la inicial, en Hoy. En esta spec tiene:

- Nombre y correo. Un lápiz al lado cambia el nombre; el correo no se
  cambia. Un correo largo baja a dos líneas. El nombre también se puede
  cambiar desde Claude (`guardar_perfil`, spec 05).
- **Racha con:** el nombre del compañero, por ejemplo "Julio". Al tocar:
  "Salir de la racha", que pregunta antes ("Se pierde la racha de 5
  días"). Sin compañero dice "Sin compañero" y al tocar ofrece "Invitar"
  (muestra el código y un botón para compartirlo) y "Tengo un código"
  (spec 02).
- **Conectar con Claude** (dibujada: `Conectar-claude.png`): muestra la
  dirección del conector y un botón "Crear mi clave". La clave se ve una sola vez, con "Copiar". "Crear
  otra" anula la anterior, y lo avisa antes.
- **Alarma para planificar:** la hora.
- **Cerrar sesión.**

"Áreas", "Por horas desde" y "Vista inicial de Hoy" entran con la spec 07.

## Fuera de esta spec

Semana y misiones (spec 04), hábitos (06), vista por horas y áreas (07),
alarma de una tarea (05), buscar, ver tareas hechas de otros días,
arrastrar para ordenar, modo oscuro, acceso directo en el ícono, widget,
sonidos propios. En pantallas anchas (tablet) la app usa una columna de
600 de ancho, como un teléfono grande; no hay diseño propio de tablet.

## Entregas parciales

| Día | Se puede probar en el teléfono |
|---|---|
| 3 (parte A) | Entrar, capturar con y sin internet, ver Hoy, completar y deshacer, Inbox con Hoy, Mañana y Otro día, la hoja ¿Cuándo? con día y hora, Para después, meter un imprevisto con el plan lleno |
| 4 (parte B) | Abrir un día, elegir, quitar y confirmar hoy o mañana, declarar descanso, anotar algo en una fecha, pestaña Racha, alarma de planificar, "Listo por hoy", "Hoy no tiene plan", confirmar con mala conexión, Perfil |

## Antes de empezar (antes del día 3)

Tres pruebas que pidió Codex. Lo que dice de Supabase y de Android sale de
la documentación que revisó Codex; Claude no lo comprobó.

1. **Entrar con Google, con dos cuentas reales.** Reemplaza a la prueba
   del código por correo. Probar: la primera entrada crea la cuenta; una
   cuenta creada antes a mano con ese mismo correo queda unida y no
   duplicada; cerrar sesión y volver a entrar.
2. **La clave del conector:** que se valide antes de tocar datos.
3. **La alarma de planificar en el teléfono real:** bloqueado,
   desbloqueado, con el permiso rechazado, después de reiniciar, sin
   internet, habiendo confirmado antes desde Claude y cerca de
   medianoche. **Antes de esta prueba se decide** si el código de
   alarmas de la app anterior se adapta o se reescribe lo mínimo: sin
   esa decisión no hay alarma que probar.

## Cómo se prueba

- Lista de prueba en el teléfono de Jesús al final de cada día, paso a paso.
- **La prueba que más importa:** a las 11:30 pm, con muchas cosas en el
  Inbox, dejar listo mañana en menos de un minuto.
- **La segunda:** mandar una tarea del Inbox al sábado, sin hora, en dos
  toques después de "Otro día".
- **La tercera:** Víctor pide algo urgente con el plan lleno. Reemplazar
  una elegida en dos toques desde el Inbox, y poder resolver su hora.
- **La cuarta:** una reunión se alarga media hora. Quitarle la hora a lo
  que venía después desde el aviso, sin rearmar el día.
- Deshacer una tarea con el plan lleno: vuelve como anotada.
- Confirmar con mala conexión: los dos avisos, comprobar al volver, y el
  caso de volver pasada la medianoche.
- En un teléfono angosto (360 de ancho) y con títulos largos: nada se
  corta ni se monta. Las pantallas largas se desplazan; la barra de abajo
  y el campo de captura quedan fijos.
- Pruebas automáticas solo para la cola de capturas y para el cálculo de
  cuándo suena la alarma.

## Preguntas abiertas

1. ~~¿Dónde se compila?~~ Resuelto: en la PC de Jesús, que tiene Android
   Studio y Docker.
2. ~~¿Cuánto del código viejo de alarmas se aprovecha?~~ Resuelto: se
   escribió de nuevo, corta (`android/.../Alarm.kt`).
3. **Falta probar en el teléfono de Jesús:** la alarma (bloqueado,
   reiniciado, sin internet, cerca de medianoche) y entrar con Google. En
   el emulador y en su tablet ya se probó lo demás. **Nadie probó
   todavía:** que la alarma vuelva tras reiniciar el teléfono, y que la
   repetición suene de verdad a los 30 minutos (solo se comprobó que
   queda programada).
