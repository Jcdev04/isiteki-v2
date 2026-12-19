# Spec 03 · App Android

**Rama:** `spec/03-app` · **Días 3 y 4** · **Cubre:** R1, R2, R3, R5, R6, R9

## Objetivo

Lo rápido en un toque: capturar, ver qué toca, planificar y que una alarma
de verdad obligue a hacerlo.

## Las tres pantallas

Barra de abajo con tres pestañas: **Hoy · Inbox · Planificar**. Debajo de
todo, siempre visible, el campo **"¿Qué tienes en la cabeza?"**.

### Hoy (la que abre)

```
 6 días juntos · Tú ✓ · Julio …

 ▌ Revisar el PR de Víctor            ← lo primero, grande
 ▌ Pagar el recibo de luz
 ▌ Avanzar login de Tindivo

 [ ¿Qué tienes en la cabeza?        ]
```

- La barra de color a la izquierda es el área.
- Tocar el círculo completa la tarea (animación corta y vibración). Aparece
  "Deshacer" unos segundos. La siguiente pendiente pasa a ser lo primero.
- Mantener presionada una tarea: **Hoy no** (vuelve al Inbox).
- Con todo lo planificado hecho: **"Listo por hoy"**.
- Si hoy no está planificado: un solo botón, **"Planificar hoy"**, que abre
  la pantalla Planificar con la fecha de hoy.

### Inbox

- Lo más nuevo arriba.
- Cada tarea tiene tres botones a la vista: **Hoy · Mañana · Después**.
  Deslizar la elimina, con "Deshacer".
- **Hoy con el día lleno:** sale la lista de las tres de hoy y se toca la
  que sale. Los dos cambios se envían juntos.
- Tocar el punto de color cambia el área: salen las de la persona, un toque.
- Tocar el texto lo edita.
- Con el Inbox vacío: "Nada pendiente de decidir".

### Planificar

Una sola pantalla que sirve para cualquier fecha. Abre con mañana; desde
"Planificar hoy" abre con hoy.

- Arriba, lo elegido para ese día.
- Abajo, las candidatas en este orden: lo que quedó pendiente, lo de
  Después cuya fecha ya llegó, y el Inbox.
- Tocar una candidata la sube. Tocar una elegida la marca como **lo
  primero**. No hay que arrastrar.
- Botón **Confirmar mi día**, activo con 2 o 3 tareas. Al confirmar se
  actualiza la racha.
- No pide limpiar nada antes. Con dos toques y confirmar alcanza.

## Capturar

- Escribir y enviar. La tarea aparece en el Inbox al instante y el campo
  queda listo para la siguiente. No pregunta nada.
- Sin internet se guarda en el teléfono y se envía sola cuando vuelve. Cada
  captura lleva un identificador único para que un reintento no la duplique.
- Para dictar se usa el micrófono del teclado.

## Sin internet

Se puede ver la última copia y capturar. Completar, mover y confirmar
necesitan conexión: si no hay, la app lo dice y no finge que funcionó.

## Alarmas

Se construye primero la de planificar y se prueba en el teléfono real. La
de tareas entra el día 5, solo si la primera ya funciona bien.

- **Alarma de planificar.** Diaria, a la hora que elija Jesús (por defecto
  9:30 pm). Antes de sonar pregunta al servicio si mañana ya está
  confirmado; si lo está, no suena. Botones: **Planificar ahora** y **En 30
  minutos**.
- La pantalla de la alarma dice **"La racha vence a las 11:59 pm"**. Desde
  las 11:30 pm ya no ofrece posponer.
- La alarma recuerda **qué fecha** tocaba planificar. Si se ignora y cruza
  la medianoche, sigue abriendo esa fecha, que ahora es hoy: la racha ya se
  perdió, pero el día todavía se puede ordenar.
- Suena hasta 3 minutos. Sin respuesta, vuelve a sonar a los 30.
- **Alarma de una tarea** (día 5). Se pone al editar la tarea, esté donde
  esté. Sirve también para un recordatorio simple: una tarea en Después con
  alarma. Botones: **Hecha** y **En 10 minutos**.
- Las alarmas sobreviven a reiniciar el teléfono.
- Al instalar, la app pide los permisos de alarma exacta y de pantalla
  completa y explica para qué.

## Entrar y ajustes

- Entrar: correo y un código que llega al correo. Una sola vez.
- Ajustes: hora de la alarma de planificar y cerrar sesión. Nada más.

## Fuera de esta spec

Crear o cambiar áreas, buscar, ver tareas hechas, lista completa de
Después, arrastrar para ordenar, acceso directo en el ícono, widget,
generar claves, sonidos propios, tema a medida, tablets.

## Entregas parciales

| Día | Se puede probar en el teléfono |
|---|---|
| 3 (parte A) | Entrar, capturar con y sin internet, ver Hoy, completar y deshacer, Inbox con sus botones, meter un imprevisto en Hoy con el día lleno |
| 4 (parte B) | Planificar mañana y hoy, racha visible, alarma de planificar (incluido posponer pasada la medianoche), "Listo por hoy" |

## Cómo se prueba

- Lista de prueba en el teléfono de Jesús al final de cada día, paso a paso.
- **La prueba que más importa:** a las 11:30 pm, con muchas cosas en el
  Inbox, dejar listo mañana en menos de un minuto.
- Pruebas automáticas solo para la cola de capturas y para el cálculo de
  cuándo suena cada alarma.

## Preguntas abiertas

1. ¿Dónde se compila? Esta Mac no tiene Java ni el SDK de Android. Debe
   estar resuelto antes del día 3.
2. ¿Cuánto del código viejo de alarmas se puede aprovechar? Codex revisó
   que depende de hábitos, repositorios y estilos de la app anterior. Se
   decide al empezar el día 4: adaptar o reescribir lo mínimo.
