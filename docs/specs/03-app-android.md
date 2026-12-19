# Spec 03 · App Android

**Rama:** `spec/03-app` · **Días 3 y 4** · **Cubre:** R1, R2, R3, R5, R6, R9, R10

## Objetivo

Lo rápido en un toque: capturar, ver qué toca, anotar en una fecha,
confirmar el día y que una alarma de verdad obligue a hacerlo.

Todo se diseña para un teléfono y una mano. **Cómo se ve cada pantalla está
en [`04-diseno.md`](../04-diseno.md)** y en el prototipo aprobado por
Jesús. Los dibujos de esta spec muestran qué contiene cada pantalla, no su
aspecto final.

## Pantallas de esta spec

Barra de abajo con tres pestañas: **Hoy · Inbox · Racha**. **Semana** entra
entre Inbox y Racha en la spec 04. Debajo de todo, siempre visible, el campo
**"¿Qué tienes en la cabeza?"**.

### Hoy (la que abre)

```
 6 días juntos · Tú ✓ · Julio …

 ▌ Revisar el PR de Víctor            ← lo primero, grande
 ▌ Pagar el recibo de luz
 ▌ Avanzar login de Tindivo

 2 más anotadas para hoy ›

 Mañana sin planificar ›

 [ ¿Qué tienes en la cabeza?        ]
```

- La barra de color a la izquierda es el área.
- Tocar el círculo completa la tarea (animación corta y vibración). Aparece
  "Deshacer" unos segundos. La siguiente pendiente pasa a ser lo primero.
- Mantener presionada una tarea: **Al Inbox** u **Otro día**.
- "2 más anotadas para hoy" abre el día de hoy.
- "Mañana sin planificar" abre el día de mañana. Cuando está confirmado
  dice "Mañana listo ✓".
- Con todo lo elegido hecho: **"Listo por hoy"**.
- Si hoy no está confirmado: un solo botón, **"Planificar hoy"**.

### Inbox

- Lo más nuevo arriba.
- Cada tarea tiene tres botones a la vista: **Hoy · Mañana · Otro día**.
  Deslizar la elimina, con "Deshacer".
- **Otro día** abre una hoja desde abajo con los próximos siete días como
  botones grandes (`Lun 21`, `Mar 22`…), "Elegir fecha" (el calendario del
  sistema) y "Sin fecha" (va a Después).
- **Hoy con el plan lleno:** sale la lista de las tres elegidas y se toca
  la que sale. Los dos cambios se envían juntos.
- Tocar el punto de color cambia el área: salen las de la persona, un toque.
- Tocar el texto lo edita.
- Con el Inbox vacío: "Nada pendiente de decidir".

### Un día

Una sola pantalla que sirve para cualquier fecha. Se llega desde Hoy, desde
la alarma y, en la spec 04, tocando un día en Semana.

```
 ‹  Jueves 24

 Elegidas
 ▌ 1  Probar el bot con datos reales
 ▌ 2  Comprar regalo de Juan

 Anotadas
 ▌ Llamar al banco                     [Elegir]

 Pendientes e Inbox
 ▌ Renovar el dominio                  [Elegir]
 ▌ Cotizar pasajes                     [Elegir]

 [ Confirmar mi día ]

 [ Anotar algo para el jueves 24     ]
```

- Tocar **Elegir** sube la tarea a las elegidas. Tocar una elegida la marca
  como la número 1. No hay que arrastrar.
- Lo que ya estaba anotado para ese día sale primero y ya elegido, hasta
  tres. Si no hay nada que cambiar, confirmar es un toque.
- **Confirmar mi día** aparece solo para hoy y mañana, activo con 2 o 3
  elegidas. Al confirmar se actualiza la racha.
- En cualquier otra fecha no hay elegidas ni confirmar: es solo la lista de
  lo anotado, para ver y ajustar.
- El campo de abajo aquí anota directo en ese día, no en el Inbox.
- Cada tarea tiene **Otro día** al mantenerla presionada.

### Racha

- El número grande y "días juntos".
- Para mañana: una fila por persona. "Jesús confirmó su plan · 9:42 pm",
  "Julio pendiente · hasta las 11:59 pm".
- Últimos siete días, con la hora de cada uno o "Racha reiniciada".
- Se actualiza al abrir la app y al entrar a la pestaña.
- No tiene campo de captura. No muestra tareas.

## Capturar

- Escribir y enviar. La tarea aparece al instante y el campo queda listo
  para la siguiente. No pregunta nada.
- Sin internet se guarda en el teléfono y se envía sola cuando vuelve. Cada
  captura lleva un identificador único para que un reintento no la duplique.
- Para dictar se usa el micrófono del teclado.

## Sin internet

Se puede ver la última copia y capturar. Completar, mover y confirmar
necesitan conexión: si no hay, la app lo dice y no finge que funcionó.

## Alarma de planificar

- Diaria, a la hora que elija Jesús (por defecto 9:30 pm). Antes de sonar
  pregunta al servicio si mañana ya está confirmado; si lo está, no suena.
- Botones: **Planificar ahora** y **En 30 minutos**.
- Si el otro ya confirmó, la pantalla lo dice: "Julio ya confirmó". Viene
  en la misma consulta; sin conexión no se muestra.
- La pantalla dice **"La racha vence a las 11:59 pm"**. Desde las 11:30 pm
  ya no ofrece posponer.
- La alarma recuerda **qué fecha** tocaba planificar. Si se ignora y cruza
  la medianoche, sigue abriendo esa fecha, que ahora es hoy: la racha ya se
  perdió, pero el día todavía se puede ordenar.
- Suena hasta 3 minutos. Sin respuesta, vuelve a sonar a los 30.
- Sobrevive a reiniciar el teléfono.
- Al instalar, la app pide los permisos de alarma exacta y de pantalla
  completa y explica para qué.

La alarma de una tarea llega en la spec 05.

## Entrar y ajustes

- Entrar: correo y un código que llega al correo. Una sola vez.
- Ajustes: hora de la alarma de planificar y cerrar sesión. Nada más.

## Fuera de esta spec

Semana y misiones (spec 04), alarma de tarea (spec 05), crear o cambiar
áreas, buscar, ver tareas hechas, lista completa de Después, arrastrar para
ordenar, acceso directo en el ícono, widget, sonidos propios, tablets.

## Entregas parciales

| Día | Se puede probar en el teléfono |
|---|---|
| 3 (parte A) | Entrar, capturar con y sin internet, ver Hoy, completar y deshacer, Inbox con Hoy, Mañana y Otro día, meter un imprevisto con el plan lleno |
| 4 (parte B) | Abrir un día, elegir y confirmar hoy o mañana, anotar algo en una fecha, pestaña Racha, alarma de planificar, "Listo por hoy" |

## Cómo se prueba

- Lista de prueba en el teléfono de Jesús al final de cada día, paso a paso.
- **La prueba que más importa:** a las 11:30 pm, con muchas cosas en el
  Inbox, dejar listo mañana en menos de un minuto.
- Pruebas automáticas solo para la cola de capturas y para el cálculo de
  cuándo suena la alarma.

## Preguntas abiertas

1. ¿Dónde se compila? Esta Mac no tiene Java ni el SDK de Android. Debe
   estar resuelto antes del día 3.
2. ¿Cuánto del código viejo de alarmas se puede aprovechar? Codex revisó
   que depende de hábitos, repositorios y estilos de la app anterior. Se
   decide al empezar el día 4: adaptar o reescribir lo mínimo.
