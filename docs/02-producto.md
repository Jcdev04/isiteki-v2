# 2. El producto

Versión 3. Incluye la auditoría de Codex (ver `AUDITORIA.md`) y lo que Jesús
agregó el 2026-12-19: Misiones, planificar cualquier fecha y la vista de
semana.

## En una frase

Un lugar donde Jesús suelta todo lo que tiene en la cabeza, cada noche elige
lo de mañana en un minuto, ve su semana de un vistazo, y una racha con su
primo Julio lo obliga a hacerlo.

## Las tres piezas

| Pieza | Para qué sirve |
|---|---|
| **Servicio** (base de datos + reglas) | Único lugar donde viven las tareas |
| **Conector de Claude (MCP)** | La parte inteligente: ordenar lo que solté, armar una misión, cuestionarme |
| **App Android** | La parte rápida: capturar, ver hoy, ver la semana, alarmas |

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
| **Después** | Lo que no es para ahora y no tiene día |
| **Misión** | Algo con fecha fija que no se mueve, con las tareas que hay que hacer antes |
| **Área** | La categoría de vida, con color: Trabajo, Tindivo, Finanzas, Personal |

No hay prioridades, etiquetas, subproyectos ni horas.

## Misiones

Una misión es **una fecha que no se mueve** y lo que hay que hacer antes.

```
 ★ Cumpleaños de Juan · sábado 26
     ▌ Comprar regalo                 jueves
     ▌ Confirmar que voy              viernes

 ★ Entregar el bot · viernes 25
     ▌ Terminar el flujo de pagos     martes
     ▌ Probar con datos reales        miércoles
     ▌ Preparar la demo               jueves
```

- Los pasos son tareas normales, anotadas cada una en su día.
- Una misión puede no tener pasos. Entonces es solo una fecha que queda a
  la vista y avisa.
- La misión no ocupa uno de los 3 lugares del día. Aparece aparte.
- Se marca **cumplida** a mano, el día que pasa. Terminar los pasos no la
  cierra: prepararse para un examen no es haberlo rendido.
- La forma más fácil de crearla es decírselo a Claude: "el sábado es el
  cumpleaños de Juan". Claude pregunta qué hay que hacer antes y reparte los
  pasos sin amontonarlos el último día. También se puede crear en la app.

## Las reglas

1. **Capturar va al Inbox.** No pide fecha, ni área, ni nada. La única
   excepción: si estoy dentro de un día, lo que escribo se anota en ese
   día. (R3, R10)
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
   la app pregunta cuál sale. Como no hay horas, nada más se mueve. (R5)
8. **La racha se cumple si Jesús y Julio confirmaron su día de mañana antes
   de las 11:59 pm.** A medianoche se acaba el plazo. Si uno falla, los dos
   vuelven a cero. Ninguno ve las tareas del otro. (R2)
9. **Las alarmas son alarmas de verdad.** Suena hasta 3 minutos; si no
   respondo, vuelve a sonar a los 30. Hay una diaria para planificar, que
   solo suena si todavía no planifiqué. Una tarea puede tener su alarma. (R2)
10. **Cuando termino todo lo que elegí, la app lo dice:** "Listo por hoy".
    (R9)

## Las cuatro pestañas

### Hoy

Lo que toca ahora. Arriba la racha. Si hoy hay una misión, va primero.
Después las elegidas, con lo primero en grande. Una línea con la próxima
misión. Abajo, el estado de mañana: "Mañana sin planificar" o "Mañana listo".

### Inbox

Lo que solté. Cada tarea con tres botones: **Hoy · Mañana · Otro día**.
"Otro día" abre los próximos siete días para tocar uno, "Elegir fecha" y
"Sin fecha". Deslizar elimina.

### Semana

Para revisar y para planificar más lejos. (R10, R11, R12)

- **Arriba, a qué le dediqué la semana:** una barra partida por colores de
  área y el número de tareas hechas en cada una.
- **Debajo, los siete días en una lista hacia abajo.** No es una
  cuadrícula: en un teléfono una cuadrícula no se lee. Cada día muestra sus
  misiones y hasta tres tareas con su color, y "+2" si hay más.
- Deslizar a los lados cambia de semana.
- **Tocar un día lo abre.** Ahí se ve todo lo de ese día, se anota algo
  nuevo, se mueve una tarea a otro día y, si es hoy o mañana, se confirma
  el plan.

No hay vista de mes: para ver más lejos se pasa de semana.

### Racha

Donde la racha tiene importancia. El número grande, quién ya confirmó su
plan de mañana y a qué hora, quién falta, y los últimos siete días. Nunca
muestra tareas. En un día perdido dice solo "Racha reiniciada", sin señalar
a nadie.

No hay aviso push cuando el otro cumple: necesita Firebase y queda para
después. Por ahora queda registrado aquí, y la alarma de planificar dice
"Julio ya confirmó" cuando es así.

## Por qué tareas hechas y no horas

Jesús preguntó si convenía ver cuántas horas dedica a cada cosa. Para
contar horas hay que registrarlas, y registrar es justo el tipo de trabajo
extra por el que dejó Todoist. Contar tareas hechas por área sale gratis:
ya se marcan al completarlas. Responde la misma pregunta ("¿a qué le estoy
dando mi semana?") sin pedir nada.

Las horas tienen sentido el día que exista deep focus con temporizador,
porque ahí se miden solas. Hasta entonces, fuera.

## El día de Jesús con el producto

- **Durante el día.** Se le ocurre algo: lo escribe abajo, o le dicta a
  Claude diez cosas juntas. Todo cae al Inbox.
- **Le avisan de algo con fecha.** Le dice a Claude "el viernes entrego el
  bot" y arma la misión con sus pasos. O abre Semana, toca el viernes y lo
  anota.
- **En la noche.** Suena la alarma. Abre mañana: ya salen marcadas las que
  había anotado para ese día. Ajusta, marca lo primero, confirma.
- **Llegó tarde, con 20 cosas en el Inbox.** Dos tareas y confirmar.
- **En la mañana.** Abre la app y ve una sola cosa grande: lo primero.
- **Sale un imprevisto.** Lo captura, toca "Hoy" y elige cuál sale.
- **Termina.** "Listo por hoy".
- **El domingo.** Abre Semana: ve qué misiones vienen, qué días están
  cargados y a qué le dedicó la semana que pasó. Mueve lo que no cabe.

## Recompensas

- Completar una tarea: animación corta del check y vibración.
- Completar todo lo elegido: "Listo por hoy".
- Confirmar el plan: el número de la racha se actualiza. Si con eso cumplen
  los dos: "12 días juntos".
- Cumplir una misión: se marca con su estrella llena.
- Nada premia solo abrir la app.

## Cómo se ve

Blanco y negro, en modo claro y en modo oscuro. **El color es de las áreas
y de nada más.** Letra grande, íconos con su palabra, una cosa que manda en
cada pantalla. Todo pensado para una mano y pantalla de teléfono.

El detalle completo (colores, letra, íconos y cómo se arma cada pantalla)
está en [`04-diseno.md`](04-diseno.md).

## Fuera por ahora

- Bloques de tiempo y horas del día.
- Vista de mes.
- Contar horas por área.
- Tareas hijas fuera de una misión.
- Metas semanales por horas.
- Deep focus, temporizador o pomodoro. **Es el dolor que queda menos
  cubierto**; es lo primero a discutir tras la semana de uso.
- Tareas que se repiten.
- Alarmas creadas desde Claude. Se ponen desde la app.
- Crear o cambiar áreas. Las iniciales se ponen al crear cada cuenta.
- Hábitos, personaje, niveles o más gamificación que la racha.
- Integración con Google Calendar, notificaciones push, web, iOS.
- Ver o compartir tareas con Julio.
- IA dentro de la app.

Cada una vuelve a discutirse solo después de una semana de uso diario.

## Orden de construcción

| Día | Spec | Qué se puede probar al final |
|---|---|---|
| 1 | [01](specs/01-servicio-mcp.md) | Jesús suelta, anota en cualquier fecha y confirma mañana desde Claude |
| 2 | [02](specs/02-racha.md) | Julio conecta su cuenta. Los dos confirman y ven la racha |
| 3 | [03](specs/03-app-android.md) parte A | App: entrar, capturar, Hoy, completar, Inbox con "Otro día" |
| 4 | [03](specs/03-app-android.md) parte B | App: abrir un día y confirmar, alarma de planificar, pestaña Racha |
| 5 | [04](specs/04-misiones-semana.md) | Misiones desde Claude y en la app. Pestaña Semana |
| 6 | [05](specs/05-contexto-alarmas.md) | Contexto para Claude y alarma de tarea |
| 7 | — | Uso real y arreglos. Ninguna función nueva |

**Esto ocupa los 7 días del máximo**, con un solo día de uso real en vez de
dos. Misiones y Semana costaron el día que se había ahorrado. Si algo se
atrasa, lo que se corre es la spec 05, no la 04.

**Antes de todo esto va el prototipo de diseño** (`04-diseno.md`): Jesús
aprueba cómo se ve antes de programar la app.

El día 1 no puede empezar hasta que Julio entregue la cuenta de Supabase
(decisión 5). Mientras tanto se avanza el diseño (`04-diseno.md`). Antes de
programar la app hay que tener listo el entorno de Android en la Mac.

## Decisiones que necesita Jesús

| # | Decisión | Propuesta |
|---|---|---|
| 1 | ¿Máximo 3 elegidas por día, o 5? | 3 pendientes a la vez. Al terminar una entra otra |
| 2 | ¿Hora límite de la racha? | **Decidido (2026-12-19): 11:59 pm de la noche anterior** |
| 3 | ¿Hay días de descanso? | Sí: "mañana descanso" cuenta como cumplido |
| 4 | ¿Julio usa su propia cuenta de Claude? | Sí, una gratis y separada |
| 5 | ¿Dónde vive el servicio? | **Decidido (2026-12-19): Supabase, en una cuenta que dará Julio.** Hasta que llegue, el servicio y el conector quedan en espera |
| 6 | ¿Cuánta recompensa en la primera versión? | Ver `AUDITORIA.md`, "Para que Jesús decida" |
| 7 | ¿Nombre del objeto con fecha fija? | **Decidido (2026-12-19): Misión** |

## Tres preguntas antes de construir

1. Ayer, contando lo que te pidió Víctor, ¿cuántas tareas concretas hiciste?
   ¿Cuáles habrían sido las tres importantes?
2. Si llegas a las 11:30 pm con veinte cosas en el Inbox, ¿te basta con que
   Claude te proponga dos para mañana, confirmarlas y dejar el resto?
3. ¿Julio está dispuesto a probar siete días la regla de dos tareas antes de
   las 11:59 pm?
