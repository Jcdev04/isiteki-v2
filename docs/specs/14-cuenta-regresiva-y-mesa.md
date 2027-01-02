# Spec 14 · Cuenta regresiva y modo mesa

**Estado:** hecha en la app 0.5.0, el 30 de diciembre de 2026. Falta usarla a diario en la tablet.

Lo pidió Jesús el 30 de diciembre de 2026: "el enfoque es una tarea seleccionada", ver desde la
tablet "qué tarea estoy haciendo, cuánto tiempo voy, qué bloque voy", y "tengo 60 minutos para
hacer esto; ya terminé, suena una alarma".

## 1. Siempre es de una tarea que la persona elige

La app no propone ninguna. "Enfocarme" abre la lista, con tres formas: 25 min (los bloques),
Solo 5 min y **Elegir tiempo**.

## 2. Cuenta regresiva

- Un tiempo de corrido, sin descansos: de 5 minutos a 3 horas, de 5 en 5.
- Viene con la duración de la tarea. Si no tiene, con el último tiempo que se le dio a esa
  actividad (por su nombre: el "Entrenar" de mañana es otra tarea). Si tampoco, con el último usado.
  Los nombres se guardan solo en el aparato y se borran al cerrar sesión.
- También se empieza manteniendo pulsada una tarea, o desde su alarma.
- Al llegar a cero suena hasta 45 segundos o hasta que alguien toque la pantalla. Pregunta
  "¿Quedó hecha?": Hecha, 10 min más o Terminar. Si nadie tocó nada, vuelve a sonar una vez a los
  3 minutos. A los 30 se cierra solo, con el tiempo que sí se trabajó.
- **Sin cambios en la base.** Va con `rest_min = 1`, que ningún pomodoro usa. Un aparato con la
  0.4.0 lo muestra como un bloque con un minuto de descanso, y la 0.5.0 lo entiende igual.

## 3. Modo mesa

- El enfoque en grande, vertical u horizontal: tarea, tiempo que queda, tiempo que llevas y bloque.
- La pantalla queda encendida mientras corre el tiempo; baja la luz al minuto sin tocarla.
- Si se apaga y se enciende, el enfoque sigue ahí sin desbloquear, **con el nombre de la tarea**.
  Por eso se activa en cada aparato, sabiéndolo. Se apaga ahí mismo o en Perfil → Enfoque, y al
  cerrar sesión.
- Es una pantalla aparte: desde ella no se llega al resto de la app, y "Hecha" pide desbloquear.
- Con la pantalla apagada del todo no se ve nada: Android no lo permite a una app.

## 4. Lo demás de la 0.5.0

- Hoy: el título cuenta solo tareas; los minutos de enfoque van debajo. Con la meta cumplida,
  "Preparar mañana", si falta.
- Racha: "Planificaron 5 de los últimos 7 días" y solo los días logrados. Sin lista roja.
- Alarma de una tarea: "Ver y empezar" (antes "Entendido"). "Atrás" la calla sin responderla.
