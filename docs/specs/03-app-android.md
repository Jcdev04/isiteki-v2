# Spec 03 · App Android

**Rama:** `spec/03-app` · **Duración:** 2 días · **Cubre:** R1, R2, R3, R5, R6, R9

## Objetivo

Lo rápido en un toque: capturar, ver qué toca, planificar mañana y que una
alarma de verdad obligue a hacerlo.

## Las tres pantallas

Barra de abajo con tres pestañas. Debajo de todo, siempre visible, el campo
**"¿Qué tienes en la cabeza?"**.

### Hoy (la que abre)

```
 6 días juntos · Tú ✓ · Julio …

 ▌ Revisar el PR de Víctor            ← lo primero, grande
 ▌ Pagar el recibo de luz
 ▌ Avanzar login de Tindivo

 Entrega: Curso de datos · en 3 días   ← solo si hay (spec 04)

 [ ¿Qué tienes en la cabeza?        ]
```

- La barra de color a la izquierda es el área.
- Tocar el círculo de una tarea la completa (animación, sonido, vibración).
  Aparece "Deshacer" unos segundos.
- Mantener presionada una tarea: **Hoy no** (vuelve al Inbox).
- Con todo hecho: **"Listo por hoy"**, y nada más en pantalla.
- Si el día no está planificado: un solo botón, **"Planificar hoy"**.

### Inbox

- Primero "Quedó pendiente" (tareas de días pasados), luego lo capturado, lo
  más nuevo arriba.
- Cada tarea tiene tres botones a la vista: **Mañana · Después · Eliminar**.
- Tocar el punto de color cambia el área: salen las cuatro, un toque.
- Tocar el texto lo edita. Ahí mismo se puede poner una alarma.
- Con el Inbox vacío: "Nada pendiente de decidir".

### Mañana

- Arriba, lo ya elegido para mañana, en orden. Se arrastra para ordenar. La
  primera se marca como **lo primero**.
- Abajo, candidatas: lo que quedó pendiente y lo que en Después tenía fecha
  de mañana.
- Botón **Confirmar mi día**, activo con 2 o 3 tareas. Al confirmar, la
  racha de arriba se anima.

## Capturar

- Escribir y enviar. La tarea aparece en el Inbox al instante y el campo
  queda listo para la siguiente. No pregunta nada.
- Sin internet se guarda en el teléfono y se envía sola cuando vuelve.
- Acceso directo en el ícono de la app (mantener presionado → "Capturar")
  que abre con el teclado listo.
- Para dictar se usa el micrófono del teclado. No se construye nada propio.

## Alarmas

- **Alarma de planificar.** Diaria, a la hora que elija Jesús (por defecto
  9:30 pm). Solo suena si mañana no está planificado. Pantalla completa con
  dos botones: **Planificar ahora** y **En 30 minutos**.
- **Alarma de una tarea.** Si la tarea tiene hora, suena como alarma de
  verdad. Botones: **Hecha** y **En 10 minutos**.
- Las alarmas sobreviven a reiniciar el teléfono.
- Se copia el código de alarmas de la app anterior en vez de escribirlo de
  nuevo.

## Entrar y ajustes

- Entrar: correo y un código que llega al correo. Una sola vez.
- Ajustes, una pantalla corta: hora de la alarma de planificar, generar la
  clave para conectar Claude, cerrar sesión.

## Fuera de esta spec

Crear o cambiar áreas, buscar, ver tareas hechas, ver Después como lista
completa, widget, tema a medida, tablets. Todo eso se pide por Claude o
espera.

## Entregas parciales

| Día | Se puede probar en el teléfono |
|---|---|
| A | Entrar, capturar (con y sin internet), ver Hoy, completar, Inbox con sus tres botones |
| B | Mañana y confirmar, racha visible, alarma de planificar, alarma de tarea, "Listo por hoy" |

## Cómo se prueba

- Lista de prueba en el teléfono de Jesús al final de cada día, paso a paso.
- Pruebas automáticas solo para la cola de capturas sin internet y para el
  cálculo de cuándo suena cada alarma.

## Preguntas abiertas

1. ¿Dónde se compila? Esta Mac no tiene Java ni el SDK de Android.
2. ¿"Después" necesita su propia pestaña? Propuesta: no. Se ve desde Claude
   y, si tiene fecha, vuelve sola a las candidatas.
3. ¿El código viejo de alarmas se puede copiar limpio o arrastra
   dependencias de hábitos? Se revisa al empezar; si arrastra mucho, se
   reescribe lo mínimo.
