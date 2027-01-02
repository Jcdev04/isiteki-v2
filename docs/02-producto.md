# 2. El producto

Versión 5 (2026-12-19), con cambios hasta el 31 de diciembre de 2026. Lo
que cambió después va marcado en su sección y en la tabla de decisiones;
no se borró ninguna decisión. Incluye lo que Jesús decidió al ver el diseño: hora
en las tareas, hábitos, Hoy por horas, editar áreas y un perfil. Y lo que
cambió con la cuarta auditoría de Codex: reglas más completas para las
horas, hábitos más simples, descanso, y qué pasa sin conexión. Las
revisiones de Codex y de Claude están en `AUDITORIA.md`.

## En una frase

Un lugar donde Jesús suelta todo lo que tiene en la cabeza, cada noche elige
lo de mañana en un minuto, ve su día y su semana de un vistazo, y una racha
con su primo Julio lo obliga a hacerlo.

## Lo que no puede perderse

Las dos auditorías avisaron lo mismo: con horas y hábitos, la app puede
volverse una agenda que hay que administrar. Eso fue lo que mató a la
versión anterior. Tres frenos:

1. **Nada de lo nuevo es obligatorio.** Una tarea sin hora y un día sin
   hábitos funcionan igual que antes.
2. **El camino central no cambia:** soltar, elegir 2 o 3, confirmar. Tiene
   que seguir tomando menos de un minuto.
3. **Lo nuevo se construye después de ese camino,** no antes. Jesús empieza
   a usar la app a diario antes de que existan hábitos y vista por horas.

## Las tres piezas

| Pieza | Para qué sirve |
|---|---|
| **Servicio** (base de datos + reglas) | Único lugar donde viven las tareas |
| **Conector de Claude (MCP)** | La parte inteligente: ordenar lo que solté, armar una misión, cuestionarme |
| **App Android** | La parte rápida: capturar, ver hoy, ver la semana, hábitos, alarmas |

La app no tiene inteligencia artificial adentro. Todo lo que sea "pensar"
lo hace Claude por el conector. Todo lo que sea "un toque" lo hace la app.
Más adelante una web usa el mismo servicio.

**La IA primero (Jesús, 2026-12-19).** Sus palabras: "la AI va más que
nada a controlar todo. El MCP tiene que ser bien hecho". Claude es la forma
principal de manejar Isiteki. La app es para ver y para el toque rápido.

La regla que sale de ahí: **todo dato tuyo que la app puede ver o cambiar
en el servicio también se puede ver o cambiar hablando con Claude.**
Tareas, plan, misiones, hábitos, áreas, perfil y contexto. Lo que depende
del aparato se queda en el teléfono: entrar a la cuenta, las alarmas, la
cola sin conexión y las preferencias de la pantalla. Por eso el conector
se construye primero y con más cuidado que nada (ver "Conector MCP" en
`03-arquitectura.md`).

## Las palabras del producto

| Palabra | Qué es |
|---|---|
| **Tarea** | Una cosa por hacer |
| **Inbox** | Lo que solté y todavía no decidí |
| **Anotada** | Una tarea puesta en un día, cualquiera: hoy, el jueves, el 15 |
| **Elegida** | Una de las hasta 3 tareas anotadas que confirmo como mi plan de ese día. La primera es **lo primero** |
| **Hora** | A qué hora va una tarea anotada, y cuánto dura. Es opcional |
| **Para después** | Lo que no es para ahora y no tiene día. Antes se llamaba "Después". Desde el 28 de diciembre (spec 08) la app ya no lo ofrece: lo que haya se ve en el Inbox |
| **Misión** | Algo con fecha fija que no se mueve, con las tareas que hay que hacer antes |
| **Hábito** | Una tarea programada que se repite sola los días que toca. No entra en el plan de 3 |
| **Descanso** | Decir "mañana descanso" en vez de elegir tareas. Cuenta para la racha |
| **Área** | La categoría de vida, con color e ícono: Trabajo, Tindivo, Finanzas, Personal |

No hay prioridades, etiquetas ni subproyectos.

## Misiones

> **Congelada desde el 27 de diciembre (spec 04) y no construida.** No hay
> misiones en la base ni en la app. Solo se hizo la pestaña Semana (28 de
> diciembre). Lo de abajo es la idea, no lo que hoy existe.

Una misión es **una fecha que no se mueve** y lo que hay que hacer antes.

```
 ★ Cumpleaños de Juan · sábado 26
     ▌ Comprar regalo                 jueves
     ▌ Confirmar que voy              viernes

 ★ Entregar el bot · viernes 25
     ▌ Terminar el flujo de pagos     martes
     ▌ Probar con datos reales        miércoles · 9:00 am
     ▌ Preparar la demo               jueves · 9:00 am
```

- Los pasos son tareas normales, anotadas cada una en su día. Pueden tener
  hora.
- Una misión puede no tener pasos. Entonces es solo una fecha que queda a
  la vista y avisa.
- La misión no ocupa uno de los 3 lugares del día. Aparece aparte.
- Se marca **cumplida** a mano, el día que pasa. Terminar los pasos no la
  cierra: prepararse para un examen no es haberlo rendido.
- La forma más fácil de crearla es decírselo a Claude: "el sábado es el
  cumpleaños de Juan". Claude pregunta qué hay que hacer antes y reparte los
  pasos sin amontonarlos el último día. También se puede crear en la app.

## Hábitos

> **Congelado desde el 27 de diciembre (spec 06) y no construido.** No hay
> hábitos en la base ni en la app, ni pestaña Hábitos. Lo de abajo es la
> idea, no lo que hoy existe.

Un hábito es **una tarea programada que se repite** (palabras de Jesús):
tomar agua al despertar, caminar 20 minutos, revisar los números de
Tindivo.

- Se define una vez: qué es, qué días se repite (todos los días, de lunes a
  viernes, o los días que elija) y, si quiere, una hora con su duración,
  un área y un ícono para reconocerlo.
- **Aparece solo en Hoy los días que toca.** No hay que volver a anotarlo.
- Se marca con un toque en su círculo, desde Hoy o desde la pestaña
  Hábitos.
- **El de hoy se acomoda como una tarea.** Tocar su nombre abre una hoja
  con cuatro acciones: "Hecho", "Cambiar hora solo hoy", "Hoy no" y "Editar
  el hábito". Si hoy no puedo caminar a las 4:00, lo muevo a otra hora
  **solo por hoy**, o digo "Hoy no". Mañana vuelve a su hora de siempre.
  Para cambiarlo para siempre se edita el hábito, y eso vale desde hoy en
  adelante.
- **"Hoy no" no es fallar** y se puede deshacer. El hábito sigue a la
  vista en la pestaña Hábitos, en gris, y tocarlo lo recupera.
- **Su hora es sugerida, no fija** (palabras de Jesús: "son horas
  sugeridas, por ejemplo leer 8 pm, pero se puede modificar"). El hábito
  se dibuja en su hora y la app no propone esa hora para otra cosa. Pero
  **una tarea manda:** si pongo una tarea justo ahí, se guarda. La hoja
  avisa antes, sin rojo —'A esta hora sueles caminar. Hoy "Caminar 20
  minutos" queda sin hora.'— y ese día el hábito sigue apareciendo, sin
  hora. Nunca se ven dos cosas a la vez.
- **No entra en el plan de 3.** No ocupa ninguno de los 3 lugares, no
  cuenta para la racha con Julio, no cambia "Listo por hoy" y no entra en
  las tareas hechas de la semana. Por qué: el plan es lo que elijo cada
  noche, y un hábito no se elige, viene solo. Si contaran, cuatro hábitos
  diarios llenarían los tres lugares todos los días y no quedaría sitio
  para decidir nada.
- **No se acumula.** Si ayer no lo hice, hoy aparece una sola vez. No hay
  deuda, ni rojo, ni racha propia del hábito.
- Máximo 6 hábitos activos. Es un límite para obligar a elegir.
- **Sin historial por ahora.** La pestaña Hábitos no muestra los siete
  días de cada hábito. Se quitó de la primera versión (decisión 24).

## Las reglas

1. **Capturar va al Inbox.** No pide fecha, ni hora, ni área, ni nada. La
   única excepción: si estoy dentro de un día, lo que escribo se anota en
   ese día. (R3, R10)
2. **Cualquier día puede tener tareas anotadas, sin límite.** Anotar es
   barato: es decir "esto va el jueves". (R10)
3. **El plan de un día son hasta 3 elegidas, pendientes a la vez.** Al
   terminar una, puede entrar otra. La primera es lo primero. Si deshago
   una tarea hecha y el plan ya tiene 3 pendientes, vuelve como anotada de
   hoy: "Tarea recuperada. Tu plan sigue completo." (R1, R6)
4. **Confirmar el plan es elegir y confirmar.** Para **mañana** hacen
   falta mínimo 3, o un descanso (desde el 30 de diciembre, spec 12): es lo
   que cuenta para la racha. Para **hoy** basta 1:
   confirmar hoy solo ordena el día y no cambia la racha. Si ya había
   anotado cosas para ese día, salen primero y ya marcadas: confirmar es
   un toque. Después de confirmar puedo meter, sacar o reemplazar elegidas
   sin confirmar otra vez. (R1)
5. **Limpiar el Inbox nunca es condición para confirmar.** (R1, R4)
6. **Las candidatas para un día son,** en este orden: lo anotado en ese
   día, lo pendiente del área de trabajo si es día laboral, lo demás que
   quedó pendiente de días anteriores, y el resto del Inbox. La app y
   Claude muestran el mismo orden. Nada se arrastra solo. (R4)
7. **Reacomodar no obliga a rearmar el día.** Tocar el título de una tarea
   abre sus acciones: cambiar hora, quitar hora, otro día, al Inbox,
   cambiar texto y eliminar. Mandarla al Inbox son dos toques. Mandarla a
   otro día son cuatro: abrir, "Otro día", elegir la fecha y guardar. Si
   meto algo en hoy y ya hay 3, la app pregunta "¿Qué tarea reemplazas?";
   la que saco sigue anotada para hoy. **Nada más se mueve solo**, tampoco
   cuando hay horas. (R5)
8. **La racha se cumple si Jesús y Julio confirmaron su día de mañana
   hasta las 11:59 pm, inclusive.** A las 12:00 am se acaba el plazo. Si
   falta un plan se usa una de las 5 vidas del mes; a la quinta falta los
   dos vuelven a cero (spec 17). Ninguno ve las tareas del otro. (R2)
   - **Descanso.** En vez de elegir tareas puedo confirmar "Mañana
     descanso". Cuenta para la racha si lo declaro antes del límite. Mis
     tareas anotadas se quedan donde están. Un día vacío nunca se toma
     como descanso: hay que decirlo. Sin cuotas ni permisos. (R9)
9. **Las alarmas son alarmas de verdad.** La de una tarea vuelve si no
   respondo. Hay una diaria para planificar, que solo suena si todavía no
   planifiqué, y una sola vez: vuelve si lo pido. Una tarea con hora puede sonar a esa hora si
   lo pido. (R2)
10. **Cuando termino todo lo que elegí, la app lo dice:** "Listo por hoy".
    Hace falta al menos una elegida hecha y ninguna elegida pendiente. Si
    el plan quedó vacío porque eliminé o moví las tareas, se ve "Hoy no
    tiene plan", no "Listo por hoy". (R9)
11. **La hora es opcional y no manda.** (R13)
    - Solo tiene hora una tarea anotada en un día. Si vuelve al Inbox o va
      a Para después, la pierde.
    - Al poner hora se elige cuánto dura: 30 minutos, 1 hora (lo que viene
      marcado), 2 horas u otra. Desde el 27 de diciembre (spec 08), de 15 en
      15 minutos. La
      duración dibuja el bloque en la vista por horas y dice qué rato
      queda ocupado. Un rato no puede pasar de medianoche: "Elige una
      duración que termine hoy."
    - Una tarea de 5 minutos va sin hora, o reserva media hora. En la
      primera semana se mide cuántas veces estorba.
    - **Lo primero es la que yo elegí primera,** no la que tiene la hora
      más temprana. La hora no reordena el plan.
    - Poner hora no vuelve elegida a una tarea ni le quita lugar a otra.
    - Si muevo la tarea a otro día, conserva su hora, su duración y su
      alarma. Si ese rato ya está ocupado allá, la app pregunta antes de
      mover: 'El jueves a las 3:00 pm ya tienes "Reunión".' y da tres
      salidas: "Cambiar hora", "Mover sin hora" y "Cancelar". **Nunca se
      quita una hora ni se apaga una alarma sin que yo lo elija.**
    - **Una cosa a la vez, con aviso (cambiado el 27 de diciembre, spec 08).**
      Antes, dos tareas no podían ocupar el mismo rato (lo pidió Jesús: "una
      de las reglas es no hacer multitasking"). Ahora se guardan y la app
      avisa. Si elijo una hora ocupada, la app dice qué hay ahí —'"Avanzar
      login de Tindivo" ocupa de 11:00 am a 12:00 pm.'— y guarda. No mueve
      nada por su cuenta. Dos tareas pegadas valen: una termina a las 11:00
      y la otra empieza a las 11:00. Las tareas hechas no ocupan.
    - **El aviso trae la salida.** Si estorba una tarea, "Ver esa tarea"
      abre su hoja y ahí se le puede quitar la hora. Así una reunión que
      se alarga no obliga a reordenar el día entero.
    - **Las horas sugeridas son de verdad.** Hasta dos, y solo ratos
      libres donde cabe la tarea completa. Si no hay, no se sugiere
      ninguna. Si no queda sitio: "Hoy ya no quedan 2 horas seguidas." con
      "Guardar sin hora" y "Cambiar de día".
    - **Un hábito con hora guarda su rato, pero sin cerrarlo.** Su hora
      es sugerida (lo aclaró Jesús): la app no la propone para otra cosa,
      pero si pongo una tarea ahí, la tarea entra y el hábito queda sin
      hora ese día. La hoja lo avisa antes de guardar, sin rojo. Dos
      hábitos a la misma hora no: ahí sí pide otra. Tiene duración como
      una tarea; viene marcada media hora.
    - Si pasa la hora y no la hice, no pasa nada: sigue en su sitio, sin
      rojo y sin la palabra "atrasada".
    - **Una tarea con hora suena.** Al ponerle hora, "Sonar una alarma a
      esa hora" viene prendido, también si la anota Claude. Se apaga con un
      toque. Una que ya tenía hora conserva lo que elegí.
12. **Los hábitos van aparte del plan.** Aparecen solos y se marcan con un
    toque. No cuentan para el plan de 3, la racha, "Listo por hoy" ni las
    tareas hechas de Semana. **Sí cuentan para saber qué horas están
    ocupadas.** (R14)
13. **Las áreas son de cada persona.** Se crean, se cambian y se eliminan
    desde el perfil, sin límite (spec 22). Si elimino una, sus tareas, hábitos y
    misiones pasan a "Sin área"; antes la app dice cuántas cosas son y pide
    confirmar. (R16)

## Las cinco pestañas

**Hoy · Inbox · Semana · Hábitos · Racha**, con ícono y palabra. Hábitos se
queda como pestaña "por ahora" (decisión de Jesús, 2026-12-19); se revisa
después de la primera semana de uso. **Estado al 31 de diciembre:** la app
tiene cuatro pestañas: Hoy, Inbox, Semana y Racha. Hábitos no existe (spec
06 congelada). El perfil no es pestaña: se abre desde
el círculo con la inicial, arriba a la derecha en Hoy.

### Hoy

Lo que toca ahora. Tiene dos vistas y un botón para cambiar entre ellas.

**En lista** (la que abre): lo primero en una tarjeta grande, con su hora si
la tiene y el botón "Hecha". Debajo, las otras elegidas. Luego "2 más
anotadas para hoy", una fila con los hábitos de hoy para marcar, una línea
con la próxima misión y una línea "Planificar mañana". Tocar el título de
una tarea abre sus acciones.

**Planificar mañana cambia con la hora.** De día es una línea discreta: en
la mañana lo que importa es empezar. Desde la hora de la alarma, o cuando
Julio ya confirmó, se vuelve la tarjeta amarilla: "Planificar mañana ·
Julio ya confirmó. Tienes hasta las 11:59 pm". Confirmado, dice "Mañana
listo".

**Por horas** (R15): lo primero sigue fijo arriba, con su botón "Hecha".
Debajo, las tareas **sin hora** en una lista corta que se puede plegar,
cada una con un reloj para ponerle hora. Y después el día dibujado de 7 am
a 11 pm, abierto donde se ve completa la tarea en curso, con cada tarea
como un bloque del color de su área. Las elegidas llevan su número (1, 2 o
3). La hora actual es un punto rojo con una raya corta junto a la escala;
no cruza el texto. Los hábitos con hora salen como un bloque más, con el
ícono de repetir; los que no tienen hora van en "Sin hora". Si hay algo
antes de las 7 am o después de las 11 pm, la vista se alarga para
incluirlo. No se arrastra nada: tocar un bloque abre la tarea.

Estados de Hoy: "Listo por hoy" cuando termino lo elegido; "Hoy no tiene
plan" con un solo botón, "Planificar hoy"; y un aviso oscuro arriba cuando
no hay conexión, que dice de qué día es la copia si no es de hoy ("Última
copia del miércoles 23").

### Inbox

Lo que solté. Cada tarea con tres botones: **Hoy · Mañana · Otro día**, y
un menú de tres puntos para lo demás: cambiar el texto, cambiar el área,
mandarla a Para después o eliminarla. Eliminar muestra "Deshacer" unos
segundos. Deslizar a la izquierda también elimina (spec 15).

"Otro día" abre la hoja **¿Cuándo?**, que **aparece por partes** para no
parecer un formulario:

- Al abrir: solo los próximos siete días, "Otra fecha", una fila "Poner
  hora · Opcional" y el botón "Guardar para el sábado 26". Elegir un día y
  guardar son dos toques.
- Solo si toco "Poner hora": la hora (hasta dos sugeridas, siempre
  libres, u otra), la duración con "1 hora" marcada, y el interruptor
  "Sonar una alarma a esa hora", prendido. El botón pasa a decir "Guardar
  para el sábado 26, 3:00 pm".

Abajo, "Para después, sin fecha".

Al final del Inbox hay una fila, **Para después**, con la cantidad de cosas
sin fecha. Al abrirla, cada una tiene "Al Inbox" y "Poner fecha".

### Semana

Para revisar y para planificar más lejos. (R10, R11, R12)

- **Arriba, a qué le dediqué la semana:** una barra partida por colores de
  área y el número de tareas hechas en cada una.
- **Debajo, los siete días en una lista hacia abajo.** No es una
  cuadrícula: en un teléfono una cuadrícula no se lee. Los días que ya
  pasaron salen en una línea ("6 hechas · 1 pendiente"). Hoy va resaltado
  con sus tareas y horas. Los días que vienen muestran sus misiones y
  tareas; uno vacío dice "Libre". Si no tiene tareas pero sí hábitos con
  hora, dice "3 hábitos con hora": ese día no está libre del todo.
- Las flechas cambian de semana.
- **Tocar un día lo abre.** Ahí se ve todo lo de ese día, se anota algo
  nuevo, se pone hora, se mueve una tarea a otro día y, si es hoy o mañana,
  se confirma el plan.

No hay vista de mes: para ver más lejos se pasa de semana.

### Hábitos

> **Congelada (spec 06), no construida.** Lo de abajo es la idea.

La lista de mis hábitos. Cada uno con su nombre, cuándo se repite ("Todos
los días · 4:00 pm") y su círculo para marcarlo hoy. Nada más. Arriba,
"Nuevo". Tocar el nombre de uno que hoy toca abre la hoja del hábito de
hoy; desde ahí se edita o se deja de repetir.

### Racha

Donde la racha tiene importancia. El número grande, quién ya confirmó su
plan de mañana y a qué hora, quién falta, y los últimos siete días. Nunca
muestra tareas. Si yo ya confirmé y Julio no: "Tu plan está listo. Falta
Julio." También las vidas que quedan este mes y los logros (spec 17). Tras una
falta dice solo "Anoche faltó un plan y se usó una vida", sin señalar a
nadie.

No hay aviso push cuando el otro cumple: necesita Firebase y queda para
después. Por ahora queda registrado aquí, y la alarma de planificar dice
"Julio ya confirmó" cuando es así.

### Perfil

Lo básico (R16): mi nombre, mis áreas, con quién llevo la racha (solo se
lee), la hora de la alarma para planificar, desde qué hora empieza la vista
por horas, en qué vista se abre Hoy, y cerrar sesión. Nada más.

## Por qué tareas hechas y no horas

Jesús preguntó si convenía ver cuántas horas dedica a cada cosa. Para
contar horas hay que registrarlas, y registrar es justo el tipo de trabajo
extra por el que dejó Todoist. Contar tareas hechas por área sale gratis:
ya se marcan al completarlas. Responde la misma pregunta ("¿a qué le estoy
dando mi semana?") sin pedir nada.

**Ponerle hora a una tarea no cambia esto.** La hora dice cuándo pienso
hacerla, no cuánto trabajé. Las horas trabajadas tienen sentido el día que
exista deep focus con temporizador, porque ahí se miden solas. Hasta
entonces, fuera.

## El día de Jesús con el producto

- **Durante el día.** Se le ocurre algo: lo escribe abajo, o le dicta a
  Claude diez cosas juntas. Todo cae al Inbox.
- **Le avisan de algo con fecha.** Le dice a Claude "el viernes entrego el
  bot" y arma la misión con sus pasos. O abre Semana, toca el viernes y lo
  anota.
- **Queda en una hora con alguien.** En el Inbox toca "Otro día", elige el
  día y la hora. Suena sola a esa hora; si no quiere, apaga el interruptor.
- **En la noche.** Suena la alarma. Abre mañana: ya salen marcadas las que
  había anotado para ese día. Ajusta, marca lo primero, confirma.
- **Llegó tarde, con 20 cosas en el Inbox.** Dos tareas y confirmar.
- **En la mañana.** Abre la app y ve una sola cosa grande: lo primero.
  Marca "Tomar agua" con un toque.
- **Quiere ver cómo le queda el día.** Cambia a "Por horas".
- **Sale un imprevisto.** Lo captura, toca "Hoy" y elige cuál sale.
- **Una reunión se alarga.** Le sube la duración. La app dice qué estorba
  y, desde el mismo aviso, le quita la hora a lo que venía después. No
  rearma el día.
- **Mañana no trabaja.** En Planificar mañana toca "Mañana descanso" y
  confirma. La racha sigue.
- **Termina.** "Listo por hoy".
- **El domingo.** Abre Semana: ve qué misiones vienen, qué días están
  cargados y a qué le dedicó la semana que pasó. Mueve lo que no cabe.

## Recompensas

- Completar una tarea: animación corta del check y vibración.
- Completar todo lo elegido: "Listo por hoy".
- Confirmar el plan: el número de la racha se actualiza. Si con eso cumplen
  los dos: "7 días juntos · Mañana listo".
- Cumplir una misión: se marca con su estrella llena.
- Marcar un hábito: su círculo se llena. Nada más.
- Nada premia solo abrir la app.

## Cómo se ve

El estilo que Jesús eligió se llama **"Tarjetas suaves"**: fondo gris claro,
tarjetas blancas de esquinas redondas con sombra suave, cada tarea con el
color y el ícono de su área, y una barra de abajo plana con ícono y
palabra. Letra grande, una cosa que manda en cada pantalla, todo pensado
para una mano.

Por ahora **solo en modo claro**. El modo oscuro se dejó para después.

El detalle completo está en [`04-diseno.md`](04-diseno.md) y las pantallas
dibujadas en [`../diseno/`](../diseno/README.md).

## Fuera por ahora

- Vista de mes.
- Contar horas trabajadas por área y metas semanales por horas.
- Arrastrar bloques en la vista por horas.
- Vista por horas en otros días que no sean hoy.
- Tareas que se repiten. Lo que se repite es un hábito.
- Racha propia de cada hábito y alarma de un hábito.
- El historial semanal de cada hábito (qué días lo hice).
- Tareas hijas fuera de una misión.
- Deep focus, temporizador o pomodoro. **Es el dolor que queda menos
  cubierto**; es lo primero a discutir tras la primera semana de uso.
  (Nota del 31 de diciembre: la spec 09 "enfoque" se pidió el 28 de
  diciembre y ya tiene parte construida: ver "Orden de construcción".)
- Personaje, niveles o más gamificación que la racha, sus vidas y sus
  logros (spec 17).
- Modo oscuro.
- Más de un compañero de racha a la vez, o grupos de tres o más.
- Que el servicio mande la invitación por correo. El código lo comparte
  la persona.
- Integración con Google Calendar, notificaciones push, web, iOS.
- Ver o compartir tareas con Julio.
- IA dentro de la app.

Cada una vuelve a discutirse solo después de una semana de uso diario.

## Orden de construcción

**Desde el 27 de diciembre (aprobada):** sigue la
[spec 08](specs/08-lista-simple.md), una lista simple al estilo de Todoist.
Las specs 04, 06 y 07 quedan congeladas. Donde esta página y la 08 no
coincidan, vale la 08.

Lo nuevo ya no cabe en 7 días. Jesús aceptó adaptar el plan (2026-12-19).
Queda en **9 días como objetivo de trabajo, no como promesa.** Codex
calcula de 12 a 17 jornadas con todo lo que hay escrito. Lo que no esté
listo se aplaza. Lo que importa es otra cosa: **desde el día 4 la app ya
sirve para el camino central** y Jesús la usa a diario mientras se
construye lo demás.

| Día | Spec | Qué se puede probar al final | Estado al 31 de diciembre |
|---|---|---|---|
| 1 | [01](specs/01-servicio-mcp.md) | Jesús suelta, anota en cualquier fecha (con hora si la dice) y confirma mañana desde Claude | **Hecha.** En la nube desde el 21 de diciembre; Claude se conectó esa misma madrugada |
| 2 | [02](specs/02-racha.md) | Jesús invita a un compañero con un código. Los dos confirman y ven la racha | **Hecha** (racha de dos, por invitación). Prueba diaria: pendiente |
| 3 | [03](specs/03-app-android.md) parte A | App: entrar, capturar, Hoy en lista, completar, Inbox con la hoja ¿Cuándo? y Para después | **Hecha en la app.** Falta probar en un teléfono real |
| 4 | [03](specs/03-app-android.md) parte B | App: planificar un día, descanso, plan lleno, pestaña Racha, alarma de planificar, perfil básico | **Hecha en la app.** Falta probar en un teléfono real |
| | | **Desde aquí Jesús la usa todos los días** | |
| 5 | [04](specs/04-misiones-semana.md) | Misiones desde Claude y en la app. Pestaña Semana | **Parcial.** Solo la pestaña Semana (28 de diciembre). Misiones: congeladas, no construidas |
| 6 | [06](specs/06-habitos.md) | Hábitos: definirlos, verlos en Hoy, marcarlos | **Congelada** desde el 27 de diciembre. No construida |
| 7 | [07](specs/07-horas-areas.md) | Hoy por horas. Crear, cambiar y eliminar áreas | **Parcial.** Solo las áreas (spec 15, 31 de diciembre). Hoy por horas: congelado |
| 8 | [05](specs/05-contexto-alarmas.md) | Contexto para Claude y que una tarea suene a su hora | **Hecha:** la alarma de cada tarea. El contexto para Claude llegó con la spec 16. Falta probar en un teléfono real |
| 9 | — | Arreglos con lo que salió del uso real. Ninguna función nueva | **En curso.** Las specs 08 a 15 están abajo |

Si algo se atrasa, se corren la spec 05 y después la 07, en ese orden. Las
specs 01 a 04 no se recortan. Eso incluye crear una misión sencilla desde
la app. (Esta regla es del 19 de diciembre; las specs 04, 06 y 07 se
congelaron el 27.)

**Specs 08 a 17, estado al 31 de diciembre de 2026** (según cada spec y
`pruebas/REGISTRO.md`):

- **08 lista simple:** aprobada el 27 de diciembre. Hecha en la base y en la
  app (prioridad, una sola lista, semana).
- **09 enfoque:** pedida por Jesús el 28 de diciembre. Hecha en la base
  (sesiones de enfoque) y en la app (pantalla de enfoque y modo mesa).
- **10 web Mac:** propuesta. No se construye hasta el sí de Jesús.
- **11 carga:** sí de Jesús el 28 de diciembre. Hechos los pasos 1, 2, 3 y
  5, y los tres arreglos de la base. Falta el 4.
- **12 avisos de la racha y mínimo de 3:** en la nube y en la app 0.4.0
  (30 de diciembre). Falta probarla a diario.
- **13 racha en grupo:** para después. Por ahora es solo entre dos.
- **14 cuenta regresiva y mesa:** hecha en la app 0.5.0 (30 de diciembre).
  Falta usarla a diario en la tablet.
- **15 vistas, áreas y gestos:** en la nube y en la app 0.6.0 (31 de
  diciembre). Falta usarla a diario.
- **16 conector, las cinco conversaciones:** pedida por Jesús el 31 de
  diciembre, como lo primero. En la nube el mismo día. Falta usarla en chats reales.
- **17 racha de dos, con vidas y logros:** decidida por Jesús el 31 de
  diciembre. En la nube el mismo día y en la app desde la 0.7.0.
- **18 hábitos, la versión pequeña:** propuesta del 31 de diciembre. Reemplaza
  la 06. En pausa hasta que Jesús traiga su plan.

El diseño ya está aprobado en su estilo (`04-diseno.md`). Las reglas
están decididas (tabla de abajo): las que dicen "Decidió Claude" ya están
escritas en las specs, con su motivo, y Jesús las cambia cuando quiera.

**Lanzar este fin de semana (decisión 34).** Jesús, el 19 de diciembre:
"voy a necesitar que podamos lanzarlo cuanto antes sin perfeccionarlo. La
idea es que podamos tener listo el proyecto este finde para organizarme".
Lo que sale este fin de semana es lo que ya está programado: la spec 01,
usada desde Claude en el teléfono. La app viene después. Lo único que
falta para eso era crear el proyecto de Supabase en la nube (decisión 5),
y ya está hecho desde el 21 de diciembre.

Antes de programar la app hay que tener listo el entorno de Android.

### Tres pruebas antes del día 3

Las pidió Codex en su cuarta auditoría. Lo de Supabase y Android lo dice
Codex según la documentación que revisó; Claude no lo comprobó.

1. **Entrar con Google, con dos cuentas reales** (decisión 36). Reemplaza
   a la prueba del código por correo: ya no hace falta un servicio de
   correo.
2. **La clave del conector.** Que el conector acepte la clave `isk_…` y la
   compruebe antes de tocar cualquier dato. **Hecha el 21 de diciembre:**
   sin clave o con clave falsa responde 401, y desde Claude responde
   (`pruebas/REGISTRO.md`).
3. **La alarma en el teléfono real:** bloqueado, desbloqueado, con el
   permiso rechazado, después de reiniciar, sin internet, habiendo
   confirmado antes desde Claude y cerca de medianoche.

## Decisiones

Jesús pidió no cargar él solo con cada decisión ("ayúdame a pensar, no me
dejes todo a mí"). Por eso ya no quedan "propuestas" esperando: lo que no
decidió él lo decidió Claude, y aquí dice por qué.

| # | Decisión | Estado |
|---|---|---|
| 1 | ¿Máximo 3 elegidas por día, o 5? | Decidió Claude: 3 pendientes a la vez. Al terminar una entra otra. Por qué: el dolor de Jesús es no saber por cuál empezar; con 5 vuelve a ser una lista |
| 2 | ¿Hora límite de la racha? | **Decidido: 11:59 pm de la noche anterior** |
| 3 | ¿Hay días de descanso? | Decidió Claude: sí, "mañana descanso" cuenta como cumplido. Por qué: Jesús quiere poder descansar sin culpa y sin perder la racha. Tras la auditoría de Codex quedó escrito cómo: se declara en Planificar mañana, hasta las 11:59 pm; un día vacío nunca cuenta como descanso; sin cuotas |
| 4 | ¿El compañero usa su propia cuenta de Claude? | Decidió Claude: sí, una gratis y separada. Por qué: cada uno ve solo lo suyo. Vale para Julio y para cualquier compañero |
| 5 | ¿Dónde vive el servicio? | **Supabase.** Ya no se espera la cuenta de Julio. **Decidido por Jesús (2026-12-19): por ahora solo en Docker, en su PC** ("solo seguir con docker por ahora. luego crearé otro proyecto de supabase"). El proyecto en la nube lo crea él después. **Creado el 21 de diciembre** (us-east-1, cuenta aparte de Tindivo). Lo de arriba sobre Docker es del 19 de diciembre |
| 6 | ¿Cuánta recompensa en la primera versión? | Decidió Claude: la mínima (animación corta del check, vibración y "Listo por hoy"). Por qué: Jesús la pidió "dopamínica" y cuesta poco. Sin sonidos propios |
| 7 | ¿Nombre del objeto con fecha fija? | **Decidido: Misión** |
| 8 | ¿Cómo se ve? | **Decidido: "Tarjetas suaves" con barra de abajo plana** |
| 9 | ¿Hábitos es pestaña? | **Decidido: sí, por ahora.** Se revisa tras la primera semana |
| 10 | ¿Se pregunta cuánto dura una tarea con hora? | **Decidido: sí.** Viene marcada 1 hora |
| 11 | ¿A dónde va "sin fecha"? | **Decidido: a "Para después", una fila al final del Inbox** |
| 12 | ¿Modo oscuro? | **Decidido: por ahora no** |
| 13 | ¿Cabe en 7 días? | **Decidido: se adapta el plan.** Decidió Claude tras la auditoría de Codex: 9 días es el objetivo de trabajo, no una promesa; lo que no esté listo se aplaza. Lo que importa es usarla desde el día 4. Por qué: Codex calcula de 12 a 17 jornadas con todo el alcance |
| 14 | ¿Poner hora hace sonar una alarma? | **Decidido por Jesús (2026-12-22): sí.** Viene prendida al poner la hora, en la app y desde Claude, y se apaga con un toque. Por qué: sin aviso, la app no le decía qué hacer. Antes Claude había decidido que no, para que no sonara demasiado; si pasa, se revisa |
| 15 | ¿Lo primero es lo que elegí o lo de la hora más temprana? | Decidió Claude: lo que elegí. Por qué: una reunión a las 8 am no es lo más importante del día solo por ser temprano |
| 16 | Si muevo de día una tarea con hora | Decidió Claude tras la auditoría de Codex: conserva la hora. Si allá está ocupada, la app pregunta: "Cambiar hora", "Mover sin hora" o "Cancelar". Por qué: antes llegaba sin hora con un aviso; si no lo leías, perdías una llamada con alarma |
| 17 | Si dos tareas coinciden | **Decidido por Jesús (2026-12-19): no se permite. Cambiado el 27 de diciembre (spec 08): se guardan y la app avisa.** Una cosa a la vez. La app avisa y pide otra hora. **Los hábitos con hora también ocupan su rato** (decidido por Jesús). Decidió Claude: el hábito tiene duración como una tarea, media hora por defecto. Decidió Claude tras la auditoría de Codex: el aviso trae la salida ("Ver esa tarea"), dos tareas pegadas valen, un rato no pasa de medianoche y las horas sugeridas son siempre ratos libres. Por qué: una reunión que se alarga no debe obligar a rearmar el día |
| 18 | ¿Los hábitos cuentan para el plan, la racha o la semana? | Decidió Claude: no. Son como tareas en el tiempo (hora, duración, se acomodan hoy), pero no entran en el plan de 3. Por qué: no se eligen cada noche; llenarían los tres lugares. Tras la auditoría de Codex: sí cuentan para saber qué horas están ocupadas, y Semana lo dice ("3 hábitos con hora") |
| 19 | ¿Cuántos hábitos y áreas? | Decidió Claude: 6 y 6. Por qué: obliga a elegir. (Antes decía que seis hábitos cabían en una fila de Hoy. Codex lo midió y no caben con el título: con 5 o 6, el título va arriba y los círculos debajo) |
| 20 | ¿Claude pone horas y crea hábitos? | Decidió Claude: pone hora solo si Jesús la dice. Por qué: una hora inventada es una promesa que Jesús no hizo. **Los hábitos sí los crea y los marca desde Claude** (cambió con la decisión 32; antes solo los leía). Para los pasos de una misión puede proponer fechas, pero muestra el reparto y espera el sí |
| 21 | ¿El botón "Hecha" es del color del área o siempre oscuro? | **Decidido: del color del área.** Codex lo prefería oscuro |
| 22 | ¿Cada hábito elige su ícono? | Decidió Claude: sí, opcional. Si no, usa el de su área |
| 23 | ¿Un hábito es otra cosa o es una tarea? | **Decidido por Jesús (2026-12-19): es una tarea programada que se repite.** El de hoy se puede mover de hora o saltar, solo por hoy |
| 24 | ¿La pestaña Hábitos muestra los siete días de cada hábito? | Decidió Claude tras la auditoría de Codex: no, en la primera versión. Por qué: son hasta 42 marcas con varios significados de color, y obliga a rehacer el pasado cada vez que se edita un hábito |
| 25 | ¿Cuántas tareas hacen falta para confirmar hoy? | Decidió Claude tras la auditoría de Codex: una. El mínimo de tres (30 de diciembre, spec 12) es solo para mañana. Por qué: confirmar hoy no cambia la racha, y exigir dos deja bloqueado a quien solo quiere empezar |
| 26 | ¿Cómo se llega a las acciones de una tarea? | Decidió Claude tras la auditoría de Codex: tocando su título. Mantener presionado queda como atajo. Por qué: lo que está escondido detrás de un gesto no se encuentra |
| 27 | ¿Se elimina deslizando? | **Cambiado por Jesús el 30 de diciembre de 2026: sí, a la izquierda (spec 15).** Antes, decidió Claude tras la auditoría de Codex: no. Solo desde el menú, con "Deshacer". Por qué: dos formas de borrar y ninguna con vuelta atrás segura |
| 28 | Si una tarea choca con un hábito, o un hábito nuevo con tareas ya anotadas | Decidió Claude tras la auditoría de Codex: el hábito queda sin hora ese día y sigue apareciendo. Un hábito ya no se rechaza entero por una cita suelta. Por qué: una cita de un día no puede volverse un problema de todos los días. Desde la decisión 31 ya ni siquiera hay que elegirlo: pasa solo, con aviso |
| 29 | Si deshago una tarea hecha y el plan ya está lleno | Decidió Claude tras la auditoría de Codex: vuelve como anotada de hoy. Por qué: el plan nunca pasa de 3 pendientes |
| 30 | Si confirmo sin conexión | Decidió Claude tras la auditoría de Codex: la app distingue "no se envió" de "se envió y no llegó la respuesta", y conserva la fecha que se estaba planificando. Por qué: no decir "no se confirmó" cuando sí se confirmó |
| 31 | ¿La hora de un hábito es fija? | **Decidido por Jesús (2026-12-19): no, es sugerida** ("por ejemplo leer 8 pm, pero se puede modificar"). Decidió Claude cómo: el hábito se dibuja en su hora y la app no propone ese rato; pero una tarea puesta ahí entra sin freno y el hábito queda sin hora ese día, con un aviso suave antes de guardar. Esto afina el "sí bloquea" de la decisión 17: el hábito guarda su rato frente a las sugerencias, no frente a lo que Jesús elige a propósito |
| 32 | ¿Quién maneja Isiteki: la app o Claude? | **Decidido por Jesús (2026-12-19): la IA primero** ("la AI va más que nada a controlar todo. El MCP tiene que ser bien hecho"). Decidió Claude cómo, y Codex lo revisó en su quinta auditoría: todo dato de la persona que la app puede ver o cambiar en el servicio también se puede ver o cambiar desde Claude. Por eso los hábitos y las áreas, que antes eran solo de la app, ganan herramientas (specs 06 y 07), y Claude puede leer áreas, hábitos, una misión y el perfil. Lo que depende del aparato se queda en el teléfono: entrar a la cuenta, hacer sonar las alarmas, la cola sin conexión y las preferencias de la pantalla. Por qué: si Claude no puede hacer algo, Jesús tiene que abrir la app y la IA deja de ser lo principal |
| 33 | ¿Cuánto decide Claude solo? | **Decidido por Jesús (2026-12-19): "que me muestre primero".** Claude ordena y propone; para confirmar un plan, comprometer una hora, eliminar algo o cambiar una cita que ya existe, muestra la propuesta y espera el sí. El detalle de qué cosas esperan el sí lo escribió Claude con la recomendación de Codex. Por qué: la IA maneja todo, pero el plan sigue siendo de Jesús |
| 34 | ¿Cuándo se lanza? | **Decidido por Jesús (2026-12-19): este fin de semana, sin perfeccionar** ("la idea es que podamos tener listo el proyecto este finde para organizarme"). Decidió Claude qué entra: la spec 01 usada desde Claude, que ya está programada. La app no entra: no se construye en dos días. Por qué: es lo que ya existe y es lo que más le interesa (el conector) |
| 35 | ¿Con quién es la racha? | **Decidido por Jesús (2026-12-19): con cualquier usuario, por invitación** ("no quiero que sea inherente a Julio nada más"). Es compañero de racha, no de tareas. Primero se valida en la base y desde Claude. Decidió Claude cómo: un compañero a la vez; la invitación es un código que la persona comparte (el servicio no manda correos); cuenta desde el día siguiente; cualquiera puede salir; sin compañero se ve la racha sola. Nadie lo revisó |
| 36 | ¿Cómo se entra a la app? | **Decidido por Jesús (2026-12-19): con Google** ("sea login con google"). Decidió Claude: solo Google, sin código por correo. Por qué: una sola forma de entrar y ningún servicio de correo que configurar. Cambia el dibujo de Entrar. El registro queda abierto a cualquiera |

Las reglas están escritas en las specs. No todas están dibujadas: la lista
de estados que faltan en el lienzo está en `04-diseno.md`, "Lo que falta".

## Tres preguntas antes de construir

Son las únicas que nadie más puede responder (las dejó Codex en su cuarta
auditoría):

1. En tu último día real de trabajo, ¿cuáles fueron las tres cosas más
   importantes que hiciste?
2. ¿Qué hábitos tuyos necesitan una hora fija de verdad? **Respondida
   (2026-12-19): ninguno. Son horas sugeridas** (decisión 31).
3. ¿Julio está dispuesto a probar la racha contigo siete días? (Ahora
   entra por invitación, como cualquiera: decisión 35.)
