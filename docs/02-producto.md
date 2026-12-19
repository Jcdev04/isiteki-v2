# 2. El producto

Versión 2, corregida con la auditoría de Codex (ver `AUDITORIA.md`).

## En una frase

Un lugar donde Jesús suelta todo lo que tiene en la cabeza, cada noche elige
lo de mañana en un minuto, y una racha con su primo Julio lo obliga a
hacerlo.

## Las tres piezas

| Pieza | Para qué sirve | Requisitos |
|---|---|---|
| **Servicio** (base de datos + reglas) | Único lugar donde viven las tareas | todos |
| **Conector de Claude (MCP)** | La parte inteligente: ordenar lo que solté, proponer, cuestionarme | R3, R4, R7, R8 |
| **App Android** | La parte rápida: capturar en un toque, ver hoy, alarmas | R1, R2, R3, R5, R6, R9 |

La app no tiene inteligencia artificial adentro. Todo lo que sea "pensar"
lo hace Claude por el conector. Todo lo que sea "un toque" lo hace la app.
Más adelante una web usa el mismo servicio.

## Una tarea solo puede estar en tres sitios

1. **Inbox:** lo que solté y todavía no decidí.
2. **Un día:** lo que elegí para hoy o para mañana, en orden. La primera
   pendiente es **lo primero** (el foco).
3. **Después:** lo que no es para ahora. Puede tener una fecha en la que
   vuelve a aparecer, pero no es obligatoria.

Y cuando se hace, queda **hecha**. No hay prioridades, etiquetas,
subproyectos ni estados intermedios.

Una tarea puede tener un **área** con color (Trabajo, Tindivo, Finanzas,
Personal). Se elige con un toque o la propone Claude. Nunca se escribe y
nunca es obligatoria.

## Las reglas

1. **Capturar siempre va al Inbox.** No pide fecha, ni área, ni nada. (R3)
2. **Un día tiene como máximo 3 tareas pendientes a la vez.** La primera
   pendiente es lo primero. Al terminar una, se puede meter otra. (R1, R6)
3. **Planificar es elegir mínimo 2 tareas y confirmar.** Sirve para mañana
   o para hoy, con la misma pantalla. (R1)
4. **Limpiar el Inbox nunca es condición para confirmar.** El camino corto
   siempre existe: elegir dos, decir cuál va primero, confirmar. Limpiar se
   hace cuando hay ganas, y Claude ayuda. (R1, R4)
5. **Las candidatas para un día son:** lo que quedó pendiente de días
   anteriores, lo de Después cuya fecha ya llegó, y el Inbox. Nada se
   arrastra solo: yo decido. (R4)
6. **Reacomodar es uno o dos toques.** Cada tarea de hoy tiene "Hoy no"
   (vuelve al Inbox). Cada tarea del Inbox tiene "Hoy". Si el día está
   lleno, la app pregunta cuál sale y hace los dos cambios juntos. Como no
   hay horas, nada más se mueve. (R5)
7. **La racha se cumple si Jesús y Julio confirmaron su día de mañana antes
   de las 11:59 pm.** A medianoche se acaba el plazo. Si uno falla, los dos
   vuelven a cero. Ninguno ve las tareas del otro, solo si ya cumplió. (R2)
8. **Las alarmas son alarmas de verdad:** pantalla completa y sonido. Suena
   hasta 3 minutos; si no respondo, vuelve a sonar a los 30. Hay una diaria
   para planificar, que solo suena si todavía no planifiqué. Una tarea puede
   tener su propia alarma, puesta desde la app. (R2)
9. **Cuando termino todo lo que planifiqué, la app lo dice claro:** "Listo
   por hoy". Solo aparece si hubo plan y se cumplió, no porque el día esté
   vacío. (R9)

## El día de Jesús con el producto

- **Durante el día.** Se le ocurre algo: lo escribe en el campo de abajo de
  la app, o le dicta a Claude diez cosas juntas. Todo cae al Inbox.
- **En la noche.** Suena la alarma de planificar. Abre la app, elige dos o
  tres, marca cuál va primero y confirma. O le dice a Claude "planifica
  mañana" y Claude le propone dos. Si tiene ganas, además limpia el Inbox.
- **Llegó tarde y cansado, con 20 cosas en el Inbox.** Hace solo el camino
  corto: dos tareas y confirmar. El resto espera.
- **Se le pasó la medianoche.** La racha de ese día ya se perdió. En la
  mañana toca "Planificar hoy" y ordena su día igual, para no improvisar.
- **En la mañana.** Abre la app y ve una sola cosa grande: lo primero.
- **Sale un imprevisto.** Lo captura, toca "Hoy" y elige cuál sale.
- **Termina.** "Listo por hoy".

## Recompensas

- Completar una tarea: una animación corta del check y vibración.
- Completar todo lo planificado: "Listo por hoy".
- Confirmar el plan: el número de la racha se actualiza. Si con eso cumplen
  los dos: "12 días juntos".
- Nada premia solo abrir la app.

Sonidos propios y animaciones elaboradas quedan para después de la primera
semana (decisión 6).

## Cómo se ve

Limpio y claro: fondo simple, mucho aire, texto grande, con los componentes
estándar de Android. El color solo aparece en el área de cada tarea. Tema
claro y oscuro del sistema.

## Fuera por ahora

No se construye en esta versión, aunque parezca fácil:

- Bloques de tiempo y vista de calendario.
- Tareas hijas. Claude parte una cosa grande en varias tareas normales.
- Entregas como objeto propio (porcentaje, "faltan 3 días"). La preparación
  se reparte con tareas normales, ver spec 04.
- Metas semanales por horas.
- Deep focus, temporizador o pomodoro. **Es el dolor que queda menos
  cubierto**; es lo primero a discutir tras la semana de uso.
- Tareas que se repiten.
- Alarmas creadas desde Claude. Se ponen desde la app.
- Crear o cambiar áreas. Las iniciales se ponen al crear cada cuenta.
- Hábitos, personaje, niveles o más gamificación que la racha.
- Notificaciones push, Google Calendar, web, iOS.
- Ver o compartir tareas con Julio.
- IA dentro de la app.

Cada una vuelve a discutirse solo después de una semana de uso diario.

## Orden de construcción

| Día | Spec | Qué se puede probar al final |
|---|---|---|
| 1 | [01](specs/01-servicio-mcp.md) | Jesús suelta, organiza y confirma mañana desde Claude. Esa noche ya lo usa |
| 2 | [02](specs/02-racha.md) | Julio conecta su cuenta. Los dos confirman y ven la racha |
| 3 | [03](specs/03-app-android.md) parte A | App: entrar, capturar, ver Hoy, completar y resolver un imprevisto |
| 4 | [03](specs/03-app-android.md) parte B | App: planificar hoy o mañana, alarma de planificar, racha visible |
| 5 | [04](specs/04-preparacion-contexto.md) | Contexto para Claude, preparación de entregas y alarmas de tareas |
| 6–7 | — | Uso real y arreglos. Ninguna función nueva |

Codex estimó entre 6 y 9 días para la versión anterior de estas specs. Con
los recortes aplicados, 5 días es alcanzable; el riesgo está en Android.

Antes del día 1 hay que resolver dónde vive el servicio (decisión 5). Antes
del día 3, tener listo el entorno de Android en la Mac.

## Decisiones que necesita Jesús

| # | Decisión | Propuesta (Claude y Codex coinciden) |
|---|---|---|
| 1 | ¿Máximo 3 tareas por día, o 5? | 3 pendientes a la vez. Al terminar una entra otra |
| 2 | ¿Hora límite de la racha? | **Decidido por Jesús (2026-12-19): 11:59 pm de la noche anterior, hora de Lima** |
| 3 | ¿Hay días de descanso? | Sí: "mañana descanso" cuenta como cumplido, sin cuotas ni permisos |
| 4 | ¿Julio usa su propia cuenta de Claude? | Sí, una gratis y separada |
| 5 | ¿Dónde vive el servicio? | Supabase, pero el plan gratis solo permite 2 proyectos activos y ya hay 2. Opciones: pagar, o pausar `tindivo-dev`. Claude muestra el costo antes de crear nada |
| 6 | ¿Cuánta recompensa en la primera versión? | Ver `AUDITORIA.md`, "Para que Jesús decida" |

## Tres preguntas antes de construir

1. Ayer, contando lo que te pidió Víctor, ¿cuántas tareas concretas hiciste?
   ¿Cuáles habrían sido las tres importantes?
2. Si llegas a las 11:30 pm con veinte cosas en el Inbox, ¿te basta con que
   Claude te proponga dos para mañana, confirmarlas y dejar el resto?
3. ¿Julio está dispuesto a probar siete días la regla de dos tareas antes de
   las 11:59 pm?
