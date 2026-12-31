# Spec 09 · Enfoque y empuje

**Rama:** `spec/09-enfoque` (sale de la 08) · **Estado:** pedida por Jesús el
28 de diciembre · **Cubre:** empezar y sostener una tarea, y anotar al instante

## Objetivo

Que en un día pesado baste un toque para empezar, y que el teléfono sostenga
el trabajo: cuenta el tiempo, manda a descansar y hace volver.

## Lo que pidió (28 dic)

- Enfoque por tarea, con pomodoro de 25 y 5 por defecto.
- Que se quede pegado como un temporizador del teléfono, con el estilo de Isiteki.
- Que se sincronice (después habrá una versión para la Mac).
- Frases duras, antivisión y "recuerda que vas a morir".
- Que anotar sea lo primero y se sienta instantáneo.

## 1. Enfoque

- Empieza desde **"Lo primero"** en Hoy, desde la hoja de una tarea, dejándola
  presionada, o desde el aviso de su hora. Un toque: sin elegir nada.
- **25 de trabajo → 5 de descanso.** El descanso empieza solo. Cada cuarto
  bloque descansa el triple. En Perfil: 25/5, 50/10 o 15/3.
- **El siguiente bloque no empieza solo:** pide "Otro bloque". Así el tiempo
  contado es tiempo trabajado. Sin respuesta insiste una vez a los 3 minutos
  y a los 30 se cierra.
- **"Solo 5 min":** para cuando no hay ganas. Al terminar ofrece seguir.
- Uno a la vez. Empezar otro cierra el anterior y guarda su tiempo.
- El temporizador nunca marca la tarea como hecha: lo dice la persona.
- Cuenta el reloj, no la app: cerrarla o reiniciar el teléfono no lo detiene.

**Pegado.** Una notificación fija con la cuenta atrás del sistema, los bloques
y "Pausar", "Hecha" y "Terminar". Si se desliza, vuelve. En Android 16 pide
además salir en la barra de estado y en el bloqueo. Con el teléfono bloqueado
no dice qué tarea es.

**Sincronizado.** El servicio guarda el estado de la sesión (en qué parte va y
cuándo termina), no cada segundo. Cada cambio sube un número; gana el mayor.
Sin conexión funciona igual y se envía después. El teléfono se entera de lo
que cambió otro aparato al abrirse la app; en vivo llega con la spec 10.

## 2. Empuje

Sale de la auditoría de experiencia: una frase fija deja de verse en tres
días. Por eso **solo aparecen al dudar**, y siempre con algo que tocar:

| Momento | Qué sale |
|---|---|
| Querer dejar un bloque | Tu antivisión y una frase |
| Terminó el descanso | Una frase |
| Son las 3 pm o más y no hay nada hecho | Tu antivisión, o una frase, en "Lo primero" |
| El aviso de una tarea, desbloqueado | Una frase |

- **Antivisión:** la escribe la persona en Perfil, con sus palabras.
- **Tono:** Duro (por defecto), Suave o Sin frases.
- Duras con el acto, no con la persona: nada de "eres", "nunca" ni "fallaste".
  Una prueba revisa todas las frases.

## 3. Hoy dice por dónde empezar

- La primera tarea sale arriba, en grande, con "Empezar" y "Solo 5 min".
- Junto a la fecha, "2 de 6".
- La tarjeta de mañana sale de Hoy (lo pidió Jesús ese día). "Mañana listo"
  sigue al abrir mañana, desde Semana, Racha o el aviso de la noche.
- Completar se ve: el círculo se llena y la fila se pliega.

## 4. Anotar al instante

- **Atajo del ícono, botón de ajustes rápidos y "Compartir"** abren solo el
  campo, con el teclado arriba, también con el teléfono bloqueado.
- **Los dos botones de volumen, presionados juntos**, abren el mismo campo
  encima de cualquier app (Android 11 o más). Es el atajo de Accesibilidad del
  sistema: se activa una vez, desde Perfil → "Anotar con los botones", e
  Isiteki no lee teclas ni pantalla. Si un video se encoge al anotar, se le
  quita a esa app la ventana flotante y sigue en su sitio.
- Lo que queda a medias al cerrar el campo sigue ahí la próxima vez.
- Lo escrito en Hoy es de hoy; lo escrito en Inbox, del Inbox (decisión de
  Jesús).
- **Completar funciona sin conexión** y se envía solo, como anotar.
- Las recargas automáticas no molestan con avisos.
- El primer toque de la mañana ya no se pierde.
- Dejar presionada una tarea: Enfocarme, Mañana, Hoy o Sin fecha.

## Cambios del 30 de diciembre (pedidos por Jesús)

Donde esto y lo de arriba no coincidan, manda esto. La cuenta regresiva y el
modo mesa están en la [spec 14](14-cuenta-regresiva-y-mesa.md).

- **Nada viene elegido.** Hoy ya no tiene "Lo primero". "Enfocarme" pregunta en
  qué vas a trabajar; tocar una tarea empieza el tiempo.
- **Meta de 3 al día,** con tres círculos. Es solo de la persona: no cambia la racha.
- **"Entendido"** en la alarma abre la app en esa tarea. "En 10 min" no la abre.
- **El temporizador se ve en el bloqueo:** el tiempo sí, la tarea nunca.
- **Con el teléfono bloqueado** solo se anota texto, y va al Inbox.

## Fuera

Bloquear otras aplicaciones, música, estadísticas de enfoque más allá del
total de la semana, y semanas de vida (piden la fecha de nacimiento).

## Está lista cuando

1. De ver Hoy a estar enfocado hay un toque.
2. El temporizador sigue bien con la app cerrada, y avisa el descanso y la vuelta.
3. Desde otra app, una tarea se anota sin pasar por Hoy.
4. Las pruebas del servicio y de la app pasan.
