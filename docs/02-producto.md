# 2. El producto

## En una frase

Un lugar donde Jesús suelta todo lo que tiene en la cabeza, cada noche lo
limpia y elige lo de mañana, y una racha con su primo Julio lo obliga a
hacerlo.

## Las tres piezas

| Pieza | Para qué sirve | Requisitos |
|---|---|---|
| **Servicio** (base de datos + reglas) | Único lugar donde viven las tareas | todos |
| **Conector de Claude (MCP)** | La parte inteligente: ordenar lo que solté, cuestionarme, priorizar | R3, R4, R7, R8 |
| **App Android** | La parte rápida: capturar en un toque, ver hoy, alarmas | R1, R2, R3, R5, R6, R9 |

La app no tiene inteligencia artificial adentro. Todo lo que sea "pensar"
lo hace Claude por el conector. Todo lo que sea "un toque" lo hace la app.
Más adelante una web usa el mismo servicio.

## Una tarea solo puede estar en tres sitios

1. **Inbox:** lo que solté y todavía no decidí.
2. **Un día:** lo que elegí para hoy o para mañana, en orden. La primera es
   **lo primero** (el foco).
3. **Después:** lo que no es para ahora. Puede tener una fecha en la que
   vuelve a aparecer, pero no es obligatoria.

Y cuando se hace, queda **hecha**. No hay prioridades, etiquetas,
subproyectos ni estados intermedios.

Cada tarea tiene un **área** con color (Trabajo, Tindivo, Finanzas,
Personal). El área se elige con un toque o la propone Claude. Nunca se
escribe.

## Las reglas

1. **Capturar siempre va al Inbox.** No pide fecha, ni área, ni nada. (R3)
2. **Un día tiene entre 2 y 3 tareas.** La primera es lo primero. (R1, R6)
3. **Planificar un día es elegir sus tareas y confirmar.** Se puede hacer la
   noche antes o esa misma mañana. (R1)
4. **Lo que no se terminó hoy aparece primero al planificar mañana.** No se
   pierde ni se arrastra solo: yo decido si sigue, va a Después o se
   elimina. (R4)
5. **Reacomodar es un toque.** Cada tarea de hoy tiene "Hoy no" (vuelve al
   Inbox). Si meto algo nuevo y el día está lleno, la app pregunta cuál
   sale. Como no hay horas, nada más se mueve. (R5)
6. **La racha se cumple si Jesús y Julio confirmaron su día antes de la hora
   límite.** Si uno falla, los dos vuelven a cero. Ninguno ve las tareas del
   otro, solo si ya cumplió. (R2)
7. **Las alarmas son alarmas de verdad:** pantalla completa y sonido hasta
   que respondo. Hay una diaria para planificar, que solo suena si todavía
   no planifiqué. Una tarea puede tener su propia alarma. (R2)
8. **Cuando termino lo de hoy, la app lo dice claro:** "Listo por hoy". Ese
   es el permiso para descansar. (R9)

## El día de Jesús con el producto

- **Durante el día.** Se le ocurre algo: lo escribe en el campo de abajo de
  la app, o le dicta a Claude diez cosas juntas. Todo cae al Inbox.
- **En la noche.** Suena la alarma de planificar. Abre la app (o le dice a
  Claude "planifiquemos mañana"). Ve lo que quedó de hoy y el Inbox. A cada
  cosa le da un toque: Mañana, Después o Eliminar. Elige 2 o 3, confirma. La
  racha avanza cuando Julio también confirma.
- **En la mañana.** Abre la app y ve una sola cosa grande: lo primero.
- **Sale un imprevisto.** Lo captura, lo pasa a Hoy, saca otra. Dos toques.
- **Termina.** "Listo por hoy".

## Recompensas

- Completar una tarea: animación, sonido corto y vibración.
- Completar todo el día: pantalla de "Listo por hoy".
- Confirmar el plan: la racha se anima. Si con eso cumplen los dos:
  "12 días juntos".
- Nada premia solo abrir la app.

## Cómo se ve

Limpio y claro, con Todoist como referencia de sensación: fondo simple,
mucho aire, texto grande. El color solo aparece en el área de cada tarea.
Tema claro y oscuro.

## Fuera por ahora

No se construye en esta versión, aunque parezca fácil:

- Bloques de tiempo y vista de calendario.
- Tareas hijas sueltas (las entregas cubren el caso principal, ver spec 04).
- Metas semanales por horas.
- Deep focus, temporizador o pomodoro.
- Tareas que se repiten.
- Hábitos, personaje, niveles o más gamificación que la racha.
- Notificaciones push, Google Calendar, web, iOS.
- Ver o compartir tareas con Julio.
- IA dentro de la app.

Cada una vuelve a discutirse solo después de una semana de uso diario.

## Orden de construcción

| Spec | Qué entrega | Días |
|---|---|---|
| [01](specs/01-servicio-mcp.md) | Servicio + conector: soltar, limpiar y planificar desde Claude | 1 |
| [02](specs/02-racha.md) | Racha con Julio | 1 |
| [03](specs/03-app-android.md) | App Android: Hoy, Inbox, Mañana y alarmas | 2 |
| [04](specs/04-entregas-contexto.md) | Entregas con fecha y contexto para Claude | 1 |
| — | Uso real y arreglos | 2 |

Total: 5 días de construcción y 2 de uso, dentro del máximo de 7.

## Decisiones que necesita Jesús

1. **¿Máximo 3 tareas por día, o 5?** Con 3 se ve poco y obliga a
   priorizar. Con 5 caben los días en que Víctor da varias cosas. Propuesta:
   3.
2. **¿Hora límite de la racha?** Propuesta: 10:00 am del mismo día, hora de
   Lima. La alarma de planificar suena la noche antes.
3. **¿Hay días de descanso?** Opción A: no, los 7 días cuentan. Opción B:
   se puede marcar "mañana descanso" y cuenta como cumplido. Propuesta: B,
   para que un domingo no rompa la racha.
4. **¿Julio usa su propia cuenta de Claude?** Propuesta: sí, una cuenta
   gratis propia. Compartir cuenta mezcla las tareas de los dos.
