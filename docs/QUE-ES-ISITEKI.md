# Qué es Isiteki

Este documento es para personas y agentes de otro proyecto que no conocen
la app. Explica la idea, para quién sirve y qué metas no se deben romper.
No explica botones. Las funciones están en la sección 4, y un resumen en
la 4.1.

Fuentes: el dueño de la app, `docs/02-producto.md` y las specs. Donde un
documento y el código no coinciden, aquí manda el código (versión 0.12.0).

## 1. Qué es

Isiteki es una app de Android para una persona que tiene muchas cosas en la
cabeza y no sabe por cuál empezar. Sirve para soltar todo lo que se le
ocurre, elegir pocas cosas para el día y hacerlas sin perderse.

Lo que la hace distinta: la inteligencia la pone Claude, no la app. La app
es rápida para capturar y ver el día. Claude, por medio de un conector, es
la forma principal de ordenar y planear.

## 2. Qué problema resuelve y para quién

**El problema.** Hay muchas tareas en la cabeza y no se anotan. No se sabe
por cuál empezar, cuesta ponerles fecha, y reordenar todo cada vez que algo
cambia da pereza. Un aviso normal se ignora; una alarma y un compromiso con
otra persona sí mueven.

**Para quién sirve:**
- Personas con muchas tareas y proyectos a la vez.
- Personas que se trancan al elegir por dónde empezar.
- Personas que prefieren una lista corta de "lo de hoy" y no una agenda
  llena.
- Personas que se motivan con un compromiso con otra persona.
- Personas que quieren hablar con una IA para ordenar su día.

**Para quién no sirve (hoy):**
- Quien necesita tareas que se repiten solas (no existen).
- Quien quiere compartir tareas con otros o trabajar en equipo.
- Quien usa iPhone, computador o web (solo hay app de Android; la web y la
  Mac están en specs sin construir).
- Quien quiere que la app se conecte con Google Calendar (fuera por ahora).

## 3. Cómo funciona: el ciclo del día

1. **Anotar rápido.** Algo se ocurre y se escribe. La misma frase puede
   decir el día, la hora o la prioridad ("comprar pan mañana 3pm"). Lo que
   no tiene día espera en el Inbox. Nada de eso es obligatorio.
2. **Ordenar.** Cada noche o cuando haga falta, se decide qué va a un día.
   Cualquier día puede tener tareas anotadas.
3. **Empezar y hacer.** Una alarma en la mañana, si la persona la quiere,
   la lleva a la primera tarea que eligió anoche. Hoy muestra primero lo
   elegido. La meta es terminar eso; sin plan, son 3. Al cumplirla, la app
   felicita y no pide más.
4. **Planear mañana en la noche.** Se confirma el plan de mañana, con al
   menos 3 tareas. Si el dueño y su compañero confirman antes de las 11:59 pm,
   cuenta para la racha. "Mañana descanso" también cuenta.

El camino central debe tomar menos de un minuto: soltar, elegir, confirmar.

## 4. Las piezas

- **Tareas.** Una cosa por hacer. Se marcan como hechas con un toque.
  *Por qué:* es la unidad simple de todo lo demás.
- **Inbox.** Lo que se soltó y aún no tiene día. Desde ahí se manda a hoy,
  mañana u otro día.
  *Por qué:* capturar no debe obligar a decidir.
- **Áreas.** Categorías de la vida, con color e ícono. Se crean, editan y
  eliminan; entre 5 y 7 es lo más cómodo, sin límite. *Por qué:* el dueño se confundía de qué tarea era de cada parte
  de su vida.
- **Prioridad.** Urgente, alta, media o normal. En la app es solo el color
  del círculo: rojo, naranja, amarillo o sin color. *Por qué:* ayuda a elegir lo primero.
- **Hora y alarma.** Una tarea puede tener hora y duración, y sonar a esa
  hora. La hora es opcional. Si dos tareas se cruzan, la app avisa y deja
  decidir.
  *Por qué:* las alarmas le funcionan al dueño mejor que los avisos.
- **Vistas de Hoy.** Hoy se puede ver por prioridad, por hora o como
  calendario. En el calendario, lo que no tiene hora va arriba. *Por qué:* el
  dueño le gusta lo visual, pero sin abrumarse.
- **Meta del día.** Un círculo por cada tarea elegida anoche; sin plan,
  tres. Al llenarlos: "Cumpliste lo que te propusiste".
  *Por qué:* una meta chica y clara en vez de una lista infinita, y que
  terminar se sienta bien.
- **Enfoque.** Se elige una tarea y se trabaja con bloques de 25 minutos y
  descanso de 5 (se puede cambiar), o con una cuenta regresiva. Se queda
  visible en el teléfono. *Por qué:* el dueño pidió ayuda para concentrarse
  y para no sentirse culpable de descansar.
- **Racha entre dos personas.** Cada uno confirma su plan de mañana. La
  racha sube si los dos cumplen. Si falta un plan se usa una de las 5 vidas
  del mes; sin vidas, vuelve a cero. Hay logros a los 3, 7, 14, 30 días y
  más. Ninguno ve las tareas del otro.
  *Por qué:* el compromiso social empuja, sin mirar la vida del otro.
- **Recordatorios.** Avisos suaves a las 6 y 8 pm si falta planear, y a las 9 pm si
  solo falta el compañero. Aparte, una alarma diaria para planear mañana que suena solo si aún no se planeó,
  y otra para empezar el día, que dice si anoche los dos cumplieron.
  *Por qué:* el plan de mañana es lo que sostiene la racha.
- **Hábitos.** Algo pequeño que se repite los días que uno elige. Se marca completo o una parte, y se ve la
  constancia de 7 o 30 días. Van aparte: no cuentan para la meta ni para la racha. Sin puntos.
  *Por qué:* el dueño quiere repetir cosas sin volver a anotarlas ni llenar su lista.
- **Historial.** Lo que se terminó en los últimos 7 días, con su hora, para verlo o corregirlo. *Por
  qué:* ver lo avanzado da ganas de seguir.
- **Claude como asistente.** Por el conector, Claude puede ver y cambiar
  las tareas, organizar, planear el día y ver la racha. Propone y espera el
  sí antes de confirmar un plan o borrar algo. *Por qué:* el dueño quiere
  soltar todo y que alguien lo ordene.

## 4.1 Lo que se puede hacer hoy, en corto

| Dónde | Qué se puede hacer |
|---|---|
| **Anotar** | Escribir una frase con día, hora o prioridad. También sin abrir la app: con los botones de volumen, los ajustes rápidos, el ícono de la app o "Compartir" desde otra |
| **Hoy** | Ver primero lo elegido, marcar hechas, moverlas a otro día, pasar a hoy lo atrasado y cambiar la vista |
| **Inbox** | Guardar lo que no tiene día y darle uno después |
| **Semana** | Ver los días que vienen y cuánto se hizo |
| **Hábitos** | Marcarlos desde Hoy o su pestaña, ver cómo va hoy y los días anteriores, crear, cambiar, archivar y recuperar, con aviso suave o alarma |
| **Racha** | Ver los días juntos, las vidas que quedan y los logros, e invitar a un compañero |
| **Enfoque** | Trabajar en una sola tarea, con pausas o con cuenta regresiva |
| **Alarmas** | Una para empezar el día, una para planear mañana y una por cada tarea con hora. Se pueden probar en 10 segundos |
| **Perfil** | Historial, eliminadas (se recuperan), áreas, sonidos, permisos, compañero, conexión con Claude y la antivisión: cómo sería la vida en 5 años si todo sigue igual, escrita por la persona |
| **Sin internet** | Anotar, marcar hechas y marcar hábitos; se envía solo al volver la conexión |
| **Claude** | Agregar, ver, organizar y completar tareas; planear el día; empezar o terminar un Enfoque; cambiar el perfil y las áreas; crear y marcar hábitos; ver la racha e invitar al compañero |

## 5. Lo que NO tiene hoy

- **No hay tareas que se repiten.** Está fuera por ahora
  (`docs/02-producto.md`, lista "Fuera por ahora"). En el código no hay
  nada que cree tareas repetidas.
- **No hay misiones** (fechas fijas con pasos previos). Están en
  `docs/specs/04-misiones-semana.md`, sin construir.
- **No hay vista de mes.**
- **No hay racha en grupo**, ni compartir tareas, ni notificaciones push
  del compañero.
- **No hay modo oscuro, ni música**, ni IA dentro de la app (la IA está en
  Claude).

## 6. Metas que se mantienen firmes

Ninguna mejora debe romper estas reglas. Vienen de `AGENTS.md` y de
`docs/02-producto.md`:

1. **Fácil de usar le gana a cantidad de funciones.**
2. **Nada es obligatorio.** Una tarea sin hora o un día sin nada deben
   funcionar igual.
3. **El camino central sigue siendo corto:** soltar, elegir, confirmar, en
   menos de un minuto.
4. **Lo que la app puede cambiar también se debe poder cambiar hablando con
   Claude.** Lo que depende del teléfono (alarmas, sesión, sin conexión)
   se queda en el teléfono.
5. **Claude propone; el dueño confirma.** Nada se confirma, se mueve o se
   borra sin su sí.
6. **Una cosa a la vez.** El enfoque es siempre sobre una sola tarea, que
   escoge la persona.
7. **La racha premia planear, no castiga.** No se dice quién falló.
8. **Nada entra si no responde a un dolor real** del dueño.

## 7. Pendiente o en ideas (no construido)

- **Misiones** (spec 04): fechas fijas con pasos antes. No construidas.
- **Racha en grupo** (spec 13): backlog, sin aprobar. Hoy solo es entre dos.
- **Música y otras cosas de concentración** (spec 09): quedaron fuera.
- **Web y Mac** (spec 10), **iPhone**, **Google Calendar**, **modo oscuro**:
  fuera por ahora.

## 8. Preguntas abiertas para quien quiera aportar

1. ¿Dónde se traba una persona nueva al anotar su primera tarea?
2. ¿La prioridad de 1 a 4 ayuda a elegir o solo agrega una cosa más que
   mirar?
3. ¿Qué vista de Hoy (prioridad, hora o calendario) sirve más en la
   práctica, y qué le falta a cada una?
4. ¿Marcar un hábito en dos toques es suficientemente rápido? ¿Cuántos
   hábitos a la vez ayudan, y desde cuántos pesan?
5. ¿La racha da ganas de planear, o se siente como presión? ¿Qué cambiaría?
6. Eliminar deslizando con "Deshacer": ¿alguien lo hace sin querer?
   ¿Hace falta otra forma de borrar?
