# 2. El producto

Versión 4 (2026-12-19). Incluye lo que Jesús decidió al ver el diseño: hora
en las tareas, hábitos, Hoy por horas, editar áreas y un perfil. Las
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

## Las palabras del producto

| Palabra | Qué es |
|---|---|
| **Tarea** | Una cosa por hacer |
| **Inbox** | Lo que solté y todavía no decidí |
| **Anotada** | Una tarea puesta en un día, cualquiera: hoy, el jueves, el 15 |
| **Elegida** | Una de las hasta 3 tareas anotadas que confirmo como mi plan de ese día. La primera es **lo primero** |
| **Hora** | A qué hora va una tarea anotada, y cuánto dura. Es opcional |
| **Para después** | Lo que no es para ahora y no tiene día. Antes se llamaba "Después" |
| **Misión** | Algo con fecha fija que no se mueve, con las tareas que hay que hacer antes |
| **Hábito** | Una tarea programada que se repite sola los días que toca. No entra en el plan de 3 |
| **Área** | La categoría de vida, con color e ícono: Trabajo, Tindivo, Finanzas, Personal |

No hay prioridades, etiquetas ni subproyectos.

## Misiones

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

Un hábito es **una tarea programada que se repite** (palabras de Jesús):
tomar agua al despertar, caminar 20 minutos, revisar los números de
Tindivo.

- Se define una vez: qué es, qué días se repite (todos los días, de lunes a
  viernes, o los días que elija) y, si quiere, una hora con su duración,
  un área y un ícono para reconocerlo.
- **Aparece solo en Hoy los días que toca.** No hay que volver a anotarlo.
- Se marca con un toque, desde Hoy o desde la pestaña Hábitos.
- **El de hoy se acomoda como una tarea.** Si hoy no puedo caminar a las
  4:00, lo muevo a otra hora **solo por hoy**, o digo "Hoy no". Mañana
  vuelve a su hora de siempre. Para cambiarlo para siempre se edita el
  hábito.
- **Con hora, ocupa su rato** igual que una tarea (una cosa a la vez).
- **No entra en el plan de 3.** No ocupa ninguno de los 3 lugares, no
  cuenta para la racha con Julio, no cambia "Listo por hoy" y no entra en
  las tareas hechas de la semana. Por qué: el plan es lo que elijo cada
  noche, y un hábito no se elige, viene solo. Si contaran, cuatro hábitos
  diarios llenarían los tres lugares todos los días y no quedaría sitio
  para decidir nada.
- **No se acumula.** Si ayer no lo hice, hoy aparece una sola vez. No hay
  deuda, ni rojo, ni racha propia del hábito.
- Máximo 6 hábitos activos. Es lo que cabe en la fila de Hoy.

## Las reglas

1. **Capturar va al Inbox.** No pide fecha, ni hora, ni área, ni nada. La
   única excepción: si estoy dentro de un día, lo que escribo se anota en
   ese día. (R3, R10)
2. **Cualquier día puede tener tareas anotadas, sin límite.** Anotar es
   barato: es decir "esto va el jueves". (R10)
3. **El plan de un día son hasta 3 elegidas, pendientes a la vez.** Al
   terminar una, puede entrar otra. La primera es lo primero. (R1, R6)
4. **Confirmar el plan es elegir mínimo 2 y confirmar.** Se confirma mañana
   o hoy. Si ya había anotado cosas para ese día, salen primero y ya
   marcadas: confirmar es un toque. (R1)
5. **Limpiar el Inbox nunca es condición para confirmar.** (R1, R4)
6. **Las candidatas para un día son:** lo anotado en ese día, lo que quedó
   pendiente de días anteriores, y el Inbox. Nada se arrastra solo. (R4)
7. **Reacomodar es uno o dos toques.** "Al Inbox" saca una tarea de hoy.
   "Otro día" la manda a la fecha que toque. Si meto algo en hoy y ya hay 3,
   la app pregunta "¿Qué tarea reemplazas?"; la que saco sigue anotada
   para hoy. **Nada más se mueve solo**, tampoco cuando hay horas. (R5)
8. **La racha se cumple si Jesús y Julio confirmaron su día de mañana antes
   de las 11:59 pm.** A medianoche se acaba el plazo. Si uno falla, los dos
   vuelven a cero. Ninguno ve las tareas del otro. (R2)
9. **Las alarmas son alarmas de verdad.** Suena hasta 3 minutos; si no
   respondo, vuelve a sonar. Hay una diaria para planificar, que solo suena
   si todavía no planifiqué. Una tarea con hora puede sonar a esa hora si
   lo pido. (R2)
10. **Cuando termino todo lo que elegí, la app lo dice:** "Listo por hoy".
    (R9)
11. **La hora es opcional y no manda.** (R13)
    - Solo tiene hora una tarea anotada en un día. Si vuelve al Inbox o va
      a Para después, la pierde.
    - Al poner hora se elige cuánto dura: 30 minutos, 1 hora (lo que viene
      marcado), 2 horas u otra, siempre de media hora en media hora. La
      duración dibuja el bloque en la vista por horas y dice qué rato
      queda ocupado.
    - **Lo primero es la que yo elegí primera,** no la que tiene la hora
      más temprana. La hora no reordena el plan.
    - Poner hora no vuelve elegida a una tarea ni le quita lugar a otra.
    - Si muevo la tarea a otro día, conserva su hora y su duración. Si
      ese rato ya está ocupado allá, llega sin hora y la app lo dice.
    - **Una cosa a la vez: dos tareas no pueden ocupar el mismo rato.** Lo
      pidió Jesús ("una de las reglas es no hacer multitasking"). Si elijo
      una hora ocupada, la app dice qué tarea está ahí y no deja guardar
      hasta elegir otra hora. No mueve nada por su cuenta. Las tareas
      hechas no ocupan.
    - **Un hábito con hora también ocupa su rato** los días que toca (lo
      decidió Jesús). Tiene duración como una tarea; viene marcada media
      hora. El de hoy se puede mover solo por hoy para hacerle sitio a
      otra cosa.
    - Si pasa la hora y no la hice, no pasa nada: sigue en su sitio, sin
      rojo y sin la palabra "atrasada".
    - **La hora no suena sola.** Solo suena si prendo "Sonar una alarma a
      esa hora".
12. **Los hábitos van aparte.** Aparecen solos, se marcan con un toque y no
    cuentan en ninguna otra regla. (R14)
13. **Las áreas son de cada persona.** Se crean, se cambian y se eliminan
    desde el perfil, hasta 6. Si elimino una, sus tareas, hábitos y
    misiones pasan a "Sin área"; antes la app dice cuántas cosas son y pide
    confirmar. (R16)

## Las cinco pestañas

**Hoy · Inbox · Semana · Hábitos · Racha**, con ícono y palabra. Hábitos se
queda como pestaña "por ahora" (decisión de Jesús, 2026-12-19); se revisa
después de la primera semana de uso. El perfil no es pestaña: se abre desde
el círculo con la inicial, arriba a la derecha en Hoy.

### Hoy

Lo que toca ahora. Tiene dos vistas y un botón para cambiar entre ellas.

**En lista** (la que abre): lo primero en una tarjeta grande, con su hora si
la tiene y el botón "Hecha". Debajo, las otras elegidas. Luego "2 más
anotadas para hoy", una fila con los hábitos de hoy para marcar, una línea
con la próxima misión y una línea "Planificar mañana".

**Planificar mañana cambia con la hora.** De día es una línea discreta: en
la mañana lo que importa es empezar. Desde la hora de la alarma, o cuando
Julio ya confirmó, se vuelve la tarjeta amarilla: "Planificar mañana ·
Julio ya confirmó. Tienes hasta las 11:59 pm". Confirmado, dice "Mañana
listo".

**Por horas** (R15): lo primero sigue fijo arriba, con su botón "Hecha".
Debajo, las tareas **sin hora** en una lista corta que se puede plegar,
cada una con un reloj para ponerle hora. Y después el día dibujado de 7 am
a 11 pm, abierto cerca de la hora actual, con cada tarea como un
bloque del color de su área y una línea roja en la hora actual. Los hábitos
con hora salen como un bloque más, con el ícono de repetir. No se arrastra nada: tocar un bloque
abre la tarea.

Estados de Hoy: "Listo por hoy" cuando termino lo elegido; "Hoy no tiene
plan" con un solo botón, "Planificar hoy"; y un aviso oscuro arriba cuando
no hay conexión.

### Inbox

Lo que solté. Cada tarea con tres botones: **Hoy · Mañana · Otro día**, y
un menú de tres puntos para lo demás: cambiar el texto, mandarla a Para
después o eliminarla.

"Otro día" abre la hoja **¿Cuándo?**, que **aparece por partes** para no
parecer un formulario:

- Al abrir: solo los próximos siete días, "Otra fecha", una fila "Poner
  hora · Opcional" y el botón "Guardar para el sábado 26". Elegir un día y
  guardar son dos toques.
- Solo si toco "Poner hora": la hora (dos sugeridas u otra), la duración
  con "1 hora" marcada, y el interruptor "Sonar una alarma a esa hora",
  apagado. El botón pasa a decir "Guardar para el sábado 26, 3:00 pm".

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
  tareas; uno vacío dice "Libre".
- Las flechas cambian de semana.
- **Tocar un día lo abre.** Ahí se ve todo lo de ese día, se anota algo
  nuevo, se pone hora, se mueve una tarea a otro día y, si es hoy o mañana,
  se confirma el plan.

No hay vista de mes: para ver más lejos se pasa de semana.

### Hábitos

La lista de mis hábitos. Cada uno con su círculo para marcarlo hoy, cuándo
se repite, y los siete días de esta semana (hecho, no hecho, no tocaba).
Arriba, "Nuevo". Tocar un hábito abre el mismo formulario para cambiarlo o
dejar de repetirlo.

### Racha

Donde la racha tiene importancia. El número grande, quién ya confirmó su
plan de mañana y a qué hora, quién falta, y los últimos siete días. Nunca
muestra tareas. En un día perdido dice solo "Se reinició: faltó un plan",
sin señalar a nadie.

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
  día y la hora. Si quiere que suene, prende el interruptor.
- **En la noche.** Suena la alarma. Abre mañana: ya salen marcadas las que
  había anotado para ese día. Ajusta, marca lo primero, confirma.
- **Llegó tarde, con 20 cosas en el Inbox.** Dos tareas y confirmar.
- **En la mañana.** Abre la app y ve una sola cosa grande: lo primero.
  Marca "Tomar agua" con un toque.
- **Quiere ver cómo le queda el día.** Cambia a "Por horas".
- **Sale un imprevisto.** Lo captura, toca "Hoy" y elige cuál sale.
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
- Racha propia de cada hábito, alarma de un hábito, crear hábitos desde
  Claude.
- Tareas hijas fuera de una misión.
- Deep focus, temporizador o pomodoro. **Es el dolor que queda menos
  cubierto**; es lo primero a discutir tras la primera semana de uso.
- Personaje, niveles o más gamificación que la racha.
- Modo oscuro.
- Cambiar de compañero de racha desde la app. Se carga a mano.
- Integración con Google Calendar, notificaciones push, web, iOS.
- Ver o compartir tareas con Julio.
- IA dentro de la app.

Cada una vuelve a discutirse solo después de una semana de uso diario.

## Orden de construcción

Lo nuevo ya no cabe en 7 días. Jesús aceptó adaptar el plan (2026-12-19).
Queda en **9 días**, con una diferencia que importa: **desde el día 4 la
app ya sirve para el camino central** y Jesús la usa a diario mientras se
construye lo demás.

| Día | Spec | Qué se puede probar al final |
|---|---|---|
| 1 | [01](specs/01-servicio-mcp.md) | Jesús suelta, anota en cualquier fecha (con hora si la dice) y confirma mañana desde Claude |
| 2 | [02](specs/02-racha.md) | Julio conecta su cuenta. Los dos confirman y ven la racha |
| 3 | [03](specs/03-app-android.md) parte A | App: entrar, capturar, Hoy en lista, completar, Inbox con la hoja ¿Cuándo? y Para después |
| 4 | [03](specs/03-app-android.md) parte B | App: planificar un día, plan lleno, pestaña Racha, alarma de planificar, perfil básico |
| | | **Desde aquí Jesús la usa todos los días** |
| 5 | [04](specs/04-misiones-semana.md) | Misiones desde Claude y en la app. Pestaña Semana |
| 6 | [06](specs/06-habitos.md) | Hábitos: definirlos, verlos en Hoy, marcarlos |
| 7 | [07](specs/07-horas-areas.md) | Hoy por horas. Crear, cambiar y eliminar áreas |
| 8 | [05](specs/05-contexto-alarmas.md) | Contexto para Claude y que una tarea suene a su hora |
| 9 | — | Arreglos con lo que salió del uso real. Ninguna función nueva |

Si algo se atrasa, se corren la spec 05 y después la 07, en ese orden. Las
specs 01 a 04 no se recortan.

El diseño ya está aprobado en su estilo (`04-diseno.md`). Las reglas
están decididas (tabla de abajo): las que dicen "Decidió Claude" ya están
aplicadas, con su motivo, y Jesús las cambia cuando quiera.

El día 1 no puede empezar hasta que Julio entregue la cuenta de Supabase
(decisión 5). Antes de programar la app hay que tener listo el entorno de
Android en la Mac.

## Decisiones

Jesús pidió no cargar él solo con cada decisión ("ayúdame a pensar, no me
dejes todo a mí"). Por eso ya no quedan "propuestas" esperando: lo que no
decidió él lo decidió Claude, y aquí dice por qué.

| # | Decisión | Estado |
|---|---|---|
| 1 | ¿Máximo 3 elegidas por día, o 5? | Decidió Claude: 3 pendientes a la vez. Al terminar una entra otra. Por qué: el dolor de Jesús es no saber por cuál empezar; con 5 vuelve a ser una lista |
| 2 | ¿Hora límite de la racha? | **Decidido: 11:59 pm de la noche anterior** |
| 3 | ¿Hay días de descanso? | Decidió Claude: sí, "mañana descanso" cuenta como cumplido. Por qué: Jesús quiere poder descansar sin culpa y sin perder la racha |
| 4 | ¿Julio usa su propia cuenta de Claude? | Decidió Claude: sí, una gratis y separada. Por qué: cada uno ve solo lo suyo. Falta decírselo a Julio |
| 5 | ¿Dónde vive el servicio? | **Decidido: Supabase, en una cuenta que dará Julio.** Hasta que llegue, el servicio y el conector quedan en espera |
| 6 | ¿Cuánta recompensa en la primera versión? | Decidió Claude: la mínima (animación corta del check, vibración y "Listo por hoy"). Por qué: Jesús la pidió "dopamínica" y cuesta poco. Sin sonidos propios |
| 7 | ¿Nombre del objeto con fecha fija? | **Decidido: Misión** |
| 8 | ¿Cómo se ve? | **Decidido: "Tarjetas suaves" con barra de abajo plana** |
| 9 | ¿Hábitos es pestaña? | **Decidido: sí, por ahora.** Se revisa tras la primera semana |
| 10 | ¿Se pregunta cuánto dura una tarea con hora? | **Decidido: sí.** Viene marcada 1 hora |
| 11 | ¿A dónde va "sin fecha"? | **Decidido: a "Para después", una fila al final del Inbox** |
| 12 | ¿Modo oscuro? | **Decidido: por ahora no** |
| 13 | ¿Cabe en 7 días? | **Decidido: se adapta el plan.** Decidió Claude: 9 días, usando la app desde el día 4 |
| 14 | ¿Poner hora hace sonar una alarma? | Decidió Claude: no. Solo si se prende el interruptor. Por qué: una alarma por cada hora puesta termina ignorada |
| 15 | ¿Lo primero es lo que elegí o lo de la hora más temprana? | Decidió Claude: lo que elegí. Por qué: una reunión a las 8 am no es lo más importante del día solo por ser temprano |
| 16 | Si muevo de día una tarea con hora | Decidió Claude: conserva la hora. Si allá está ocupada, llega sin hora y avisa. Por qué: no obliga a ponerla de nuevo y nunca deja dos cosas a la vez |
| 17 | Si dos tareas coinciden | **Decidido por Jesús (2026-12-19): no se permite.** Una cosa a la vez. La app avisa y pide otra hora. **Los hábitos con hora también ocupan su rato** (decidido por Jesús). Decidió Claude: el hábito tiene duración como una tarea, media hora por defecto |
| 18 | ¿Los hábitos cuentan para el plan, la racha o la semana? | Decidió Claude: no. Son como tareas en el tiempo (hora, duración, se acomodan hoy), pero no entran en el plan de 3. Por qué: no se eligen cada noche; llenarían los tres lugares |
| 19 | ¿Cuántos hábitos y áreas? | Decidió Claude: 6 y 6. Por qué: es lo que cabe en una fila sin desplazar, y obliga a elegir |
| 20 | ¿Claude pone horas y crea hábitos? | Decidió Claude: pone hora solo si Jesús la dice. Los hábitos los lee; se crean en la app. Por qué: una hora inventada es una promesa que Jesús no hizo |

| 21 | ¿El botón "Hecha" es del color del área o siempre oscuro? | **Decidido: del color del área.** Codex lo prefería oscuro |
| 22 | ¿Cada hábito elige su ícono? | Decidió Claude: sí, opcional. Si no, usa el de su área |
| 23 | ¿Un hábito es otra cosa o es una tarea? | **Decidido por Jesús (2026-12-19): es una tarea programada que se repite.** El de hoy se puede mover de hora o saltar, solo por hoy |

Todas están dibujadas así en el lienzo.

## Tres preguntas antes de construir

1. Ayer, contando lo que te pidió Víctor, ¿cuántas tareas concretas hiciste?
   ¿Cuáles habrían sido las tres importantes?
2. Si llegas a las 11:30 pm con veinte cosas en el Inbox, ¿te basta con que
   Claude te proponga dos para mañana, confirmarlas y dejar el resto?
3. ¿Julio está dispuesto a probar siete días la regla de dos tareas antes de
   las 11:59 pm?
