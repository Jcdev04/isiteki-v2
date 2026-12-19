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
final es Hoy · Inbox · Semana · Hábitos · Racha. Encima de la barra,
siempre visible, el campo **"¿Qué tienes en la cabeza?"**.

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
- Mantener presionada una tarea: **Al Inbox**, **Otro día** o **Poner
  hora**.
- "2 más anotadas para hoy" las despliega ahí mismo.
- **Planificar mañana** abre el día de mañana. De día es una línea
  discreta. Desde la hora de la alarma de planificar, o cuando Julio ya
  confirmó, se vuelve tarjeta amarilla: "Planificar mañana · Julio ya
  confirmó. Tienes hasta las 11:59 pm". Confirmado dice "Mañana listo".
- **Listo por hoy:** con todo lo elegido hecho, la tarjeta grande se
  reemplaza por "Listo por hoy · Terminaste lo que elegiste. Lo demás
  puede esperar." Una sola línea plegada guarda lo demás: "Ver 5 hechas y
  2 anotadas". El número de hechas es el real del día, no solo las
  elegidas. Las anotadas siguen ahí, sin parecer obligación.
- **Hoy sin plan:** si hoy no está confirmado, una tarjeta que dice "Elige
  por dónde empezar · Tienes 2 tareas anotadas para hoy. Confirma con cuál
  empiezas." con un solo botón, "Planificar hoy". Debajo, lo anotado para
  hoy **sin casillas** (para que no parezca que ahí se elige), los
  hábitos, la próxima misión y "Planificar mañana".
- **Planificar hoy** abre Un día con "Miércoles 23 · Hoy": lo anotado ya
  viene elegido, una sola línea recuerda "La racha se gana planificando
  mañana." y el botón dice "Confirmar hoy". Al confirmar vuelve a Hoy, con
  lo primero a la vista.

El botón "Por horas", la fila de hábitos y la línea de la próxima misión
no existen todavía: llegan con las specs 07, 06 y 04.

### Inbox

- Lo más nuevo arriba. Arriba dice cuántas hay: "4 por decidir".
- Cada tarea es una tarjeta con el ícono de su área y tres botones de
  solo texto: **Hoy · Mañana · Otro día**.
- A la derecha del título, un menú de tres puntos. Abre una hoja con el
  nombre de la tarea y cuatro filas: **Cambiar texto**, **Cambiar área**,
  **Para después, sin fecha** y **Eliminar** (en rojo). Eliminar muestra
  "Deshacer" unos segundos. Deslizar la tarjeta también elimina.
- **Otro día** abre la hoja **¿Cuándo?** (abajo).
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
- **Hora ocupada:** dos tareas no pueden ir a la vez. Las dos horas
  sugeridas siempre están libres. Si con "Otra hora" o al alargar la
  duración se pisa otra tarea o un hábito con hora (spec 06), bajo las
  horas sale un aviso rojo suave: 'A
  las 11:00 am ya tienes "Avanzar login de Tindivo", hasta las 12:00 pm.'
  Al lado de la hora elegida aparece la siguiente libre, para arreglarlo
  con un toque. El botón de guardar se apaga y dice "Elige otra hora".
- Si se llega desde "Poner hora" de una tarea que ya tiene día, la hoja
  abre directo en la segunda parte.
- Las dos horas sugeridas son las 9:00 am y la siguiente hora en punto
  que todavía no pasó. "Otra hora" abre el reloj del sistema. "Otra fecha"
  abre el calendario del sistema.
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
- **Las candidatas** van bajo "Otras tareas" y dicen de dónde vienen:
  "Inbox", "Pendiente del martes", "Pendiente de hoy". Se muestran tres y
  "Ver 7 más", con el número real. En día laboral salen
  primero las de Trabajo: es el caso real de Jesús, que tenía trabajo
  pendiente y eligió otra cosa. Con tres elegidas, el título dice "Tu plan
  está completo" y no se ofrecen más.
- El botón dice qué día confirma: **Confirmar mañana** o **Confirmar
  hoy**. Aparece solo para esos dos días, activo con 2 o 3 elegidas. Con
  menos dice "Elige 2 para confirmar". **Confirmar mañana** lleva a Racha,
  que ya muestra el resultado. **Confirmar hoy** vuelve a Hoy.
- "Poner hora", "Poner primera" y "Elegir" miden 44 de alto.
- Los hábitos no aparecen aquí: no se eligen.
- En cualquier otra fecha no hay plan ni confirmar: es solo la lista de lo
  anotado, para ver y ajustar.
- El campo de abajo aquí anota directo en ese día, no en el Inbox.
- Cada tarea tiene **Otro día** al mantenerla presionada.

### Racha

- La tarjeta amarilla con el número grande y "días juntos". Debajo: "Sube
  cuando los dos confirman el plan de mañana." La hora límite se dice una
  sola vez, en la fila de quien falta. Sobre el historial, a la derecha:
  "Confirmado la noche antes"
- Para mañana, una fila por persona: "Tú · Pendiente · tienes hasta las
  11:59 pm", "Julio · Confirmó a las 8:55 pm".
- Si a Jesús le falta: el botón "Planificar mañana".
- Cuando los dos cumplieron: el número sube y la tarjeta amarilla dice
  "7 días juntos · Mañana listo · jueves 24". Ya no explica la regla ni
  repite la hora límite: tiene que sentirse "ya está".
- **Días planificados:** siete fechas con la hora de cada uno, o "Se
  reinició: faltó un plan".
- Se actualiza al abrir la app y al entrar a la pestaña.
- No tiene campo de captura. No muestra tareas.

## Capturar

- Escribir y enviar. La tarea aparece al instante y el campo queda listo
  para la siguiente. No pregunta nada.
- Sin internet se guarda en el teléfono y se envía sola cuando vuelve. Cada
  captura lleva un identificador único para que un reintento no la duplique.
- Para dictar se usa el micrófono del teclado.

## Sin internet

Arriba aparece un aviso oscuro y corto: "Sin conexión. Puedes seguir
anotando." Se puede ver la última copia y capturar. Completar, mover y
confirmar necesitan conexión: si no hay, la app lo dice y no finge que
funcionó.

- **Lo que necesita conexión se ve apagado:** el botón "Hecha" en gris,
  las casillas y los círculos de hábitos atenuados. Al tocarlos sale una
  línea: "Necesitas conexión para marcarla como hecha."
- Al anotar sin conexión: "Guardada en este teléfono. Se enviará al volver
  la conexión." Con varias: "3 anotaciones pendientes de enviar".
- Al volver la conexión, el aviso se va y todo se actualiza.

**Confirmar sin conexión no cuenta para la racha.** Si Jesús confirma a las
11:55 pm sin internet, sobre el botón aparece un aviso rojo suave: "No se
confirmó. Para la racha, conéctate antes de las 11:59 pm." y el botón pasa
a decir "Reintentar". Nunca muestra "Mañana listo" si el servicio no
respondió. Tampoco dice que el plan quedó guardado en el teléfono: solo
las anotaciones se guardan ahí.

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
- Suena hasta 3 minutos. Sin respuesta, vuelve a sonar a los 30.
- Sobrevive a reiniciar el teléfono.
- Al instalar, la app pide los permisos de alarma exacta y de pantalla
  completa y explica para qué.

Que una tarea suene a su hora llega en la spec 05.

## Entrar

Dos pasos, una sola vez:

1. El correo y el botón "Enviarme un código". "Te llega un código de 6
   números. No hay contraseña."
2. "Revisa tu correo": seis casillas y "Entrar", que se activa al
   completar las seis. Se puede pegar el código entero. Debajo, "¿No
   llegó? Podrás pedir otro código en 0:42" y "Usar otro correo". Con un código
   equivocado: "Ese código no es. Revísalo o pide otro."

## Perfil

Se abre desde el círculo con la inicial, en Hoy. En esta spec tiene:

- Nombre y correo. Un lápiz al lado cambia el nombre; el correo no se
  cambia. Un correo largo baja a dos líneas.
- **Racha con:** dice "Julio". Solo informa; no lleva flecha.
- **Alarma para planificar:** la hora.
- **Cerrar sesión.**

"Áreas", "Por horas desde" y "Vista inicial de Hoy" entran con la spec 07.

## Fuera de esta spec

Semana y misiones (spec 04), hábitos (06), vista por horas y áreas (07),
alarma de una tarea (05), buscar, ver tareas hechas de otros días,
arrastrar para ordenar, modo oscuro, acceso directo en el ícono, widget,
sonidos propios, tablets.

## Entregas parciales

| Día | Se puede probar en el teléfono |
|---|---|
| 3 (parte A) | Entrar con código, capturar con y sin internet, ver Hoy, completar y deshacer, Inbox con Hoy, Mañana y Otro día, la hoja ¿Cuándo? con día y hora, Para después, meter un imprevisto con el plan lleno |
| 4 (parte B) | Abrir un día, elegir, quitar y confirmar hoy o mañana, anotar algo en una fecha, pestaña Racha, alarma de planificar, "Listo por hoy", "Hoy no tiene plan", Perfil |

## Cómo se prueba

- Lista de prueba en el teléfono de Jesús al final de cada día, paso a paso.
- **La prueba que más importa:** a las 11:30 pm, con muchas cosas en el
  Inbox, dejar listo mañana en menos de un minuto.
- **La segunda:** mandar una tarea del Inbox al sábado, sin hora, en dos
  toques después de "Otro día".
- En un teléfono angosto (360 de ancho) y con títulos largos: nada se
  corta ni se monta. Las pantallas largas se desplazan; la barra de abajo
  y el campo de captura quedan fijos.
- Pruebas automáticas solo para la cola de capturas y para el cálculo de
  cuándo suena la alarma.

## Preguntas abiertas

1. ¿Dónde se compila? Esta Mac no tiene Java ni el SDK de Android. Debe
   estar resuelto antes del día 3.
2. ¿Cuánto del código viejo de alarmas se puede aprovechar? Codex revisó
   que depende de hábitos, repositorios y estilos de la app anterior. Se
   decide al empezar el día 4: adaptar o reescribir lo mínimo.
