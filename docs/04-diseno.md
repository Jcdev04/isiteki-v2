# 4. Diseño

Cómo se ve Isiteki v2. Versión 2, acordada con Codex el 2026-12-19 (ver
`AUDITORIA.md`, "Segunda ronda: diseño").

Jesús pidió: blanco y negro, modo claro y modo oscuro, íconos con
importancia, todo fácil de leer, y que la racha tenga su propio apartado.

## Principios

1. **Se lee de un vistazo.** Si hay que acercar el teléfono, está mal.
2. **Blanco y negro.** La interfaz no tiene color. El único color es el de
   las áreas.
3. **Una cosa grande por pantalla.** En Hoy, lo primero. En Racha, el
   número. En Semana, el día de hoy.
4. **Ícono y palabra juntos.** Ningún botón importante es solo un ícono.
5. **Una mano.** Todo lo que se toca mide por lo menos 48 × 48 dp.
6. **Claro y oscuro valen lo mismo.** Cada pantalla se diseña en los dos.
7. **No es una lista con mejores colores.** Cada pantalla tiene una
   jerarquía propia: algo manda y lo demás acompaña.

## De dónde sale

| Referencia | Qué se toma | Qué no |
|---|---|---|
| **shadcn/ui** (tema neutral) | La paleta de grises, la sobriedad, bordes finos en vez de sombras | Es para web: no se usa su código |
| **Tindivo Android** (`core/designsystem`) | La tipografía Geist (archivo variable, licencia libre), la forma de meter íconos como trazos sin librería, el manejo de carga y doble toque de sus botones, y organizar el diseño en pocos archivos | Su paleta naranja, que solo tiene modo claro, sus tarjetas con sombra y sus íconos, que son de Material |
| **Isiteki anterior** | La identidad en blanco y negro | El aire de ciencia ficción, los brillos y que solo era oscuro |

## Colores

### Interfaz

| Uso | Claro | Oscuro |
|---|---|---|
| Fondo | `#FFFFFF` | `#0A0A0A` |
| Superficie (tarjetas, campo de captura) | `#F5F5F5` | `#171717` |
| Borde decorativo | `#E5E5E5` | `#262626` |
| Contorno de controles (círculo de tarea, campos) | `#737373` | `#8C8C8C` |
| Texto | `#0A0A0A` | `#FAFAFA` |
| Texto secundario | `#525252` | `#A3A3A3` |
| Texto tenue (pistas) | `#6B6B6B` | `#8C8C8C` |
| Botón principal | fondo `#0A0A0A`, texto `#FFFFFF` | fondo `#FAFAFA`, texto `#0A0A0A` |

Codex calculó los contrastes: todo el texto pasa de 4,5 a 1 sobre fondo y
sobre superficie, en los dos modos. El borde decorativo no se usa nunca
para algo que haya que reconocer por su contorno; para eso está el
contorno de controles.

No hay verde de éxito ni rojo de error. Un check y una palabra bastan.

### Áreas

El único color del producto.

| Área | Ícono | Claro | Oscuro |
|---|---|---|---|
| Trabajo | maletín | `#2563EB` | `#60A5FA` |
| Tindivo | cohete | `#EA580C` | `#FB923C` |
| Finanzas | moneda | `#16A34A` | `#4ADE80` |
| Personal | persona | `#7C3AED` | `#A78BFA` |
| Sin área | — | `#6B6B6B` | `#8C8C8C` |

- En una tarea, el área es **una barra de 4 dp** a la izquierda. Nada más:
  no se juntan círculo, barra, ícono y estrella en la misma fila.
- El ícono del área aparece donde se elige el área y en la leyenda de
  Semana.
- El nombre del área siempre va en texto neutro, nunca de color.
- En la barra de avance de Semana, los tramos van separados por 2 dp de
  fondo para que se distingan.

## Tipografía

Una sola familia: **Geist**.

| Uso | Tamaño / alto de línea | Peso |
|---|---|---|
| Número de la racha | 64 sp | 600 |
| Lo primero | 24 / 32 sp | 600 |
| Título de pantalla | 20 sp | 600 |
| "días juntos" | 18 sp | 400 |
| Tarea | 16 / 24 sp | 400 |
| Secundario (fechas, contadores) | 14 / 20 sp | 400 |
| Etiqueta de pestaña | 14 sp | 500 |

Nada por debajo de 14 sp. Respeta el tamaño de letra del sistema.

## Íconos

Familia **Tabler**, de línea: trazo de 2, extremos redondos, sin relleno,
24 dp. Se incluyen solo los que se usan, como trazos dentro del código, sin
agregar una librería.

| Qué | Ícono |
|---|---|
| Hoy | sol |
| Inbox | bandeja |
| Semana | calendario |
| Racha | llama |
| Misión | estrella, vacía si está pendiente y llena si se cumplió |
| Capturar | más |
| Hecha | check en círculo |
| Otro día | calendario con más |
| Al Inbox | bandeja |
| Eliminar | papelera |
| Alarma | despertador |

La acción de sacar algo de hoy se llama **"Al Inbox"**, no "Hoy no": dice a
dónde va.

## Piezas

- **Fila de tarea:** círculo para completar, barra de área de 4 dp, texto.
  Alto mínimo 56 dp. El círculo se dibuja de 24 dp pero se toca en 48.
- **Botón principal:** uno por pantalla como máximo. Alto 52 dp, ancho
  completo.
- **Botón secundario:** contorno fino, sin relleno.
- **Chip:** ícono y texto, para áreas y días.
- **Hoja inferior:** para "Otro día" y elegir área.
- **Barra de pestañas:** cuatro, de 64 dp de alto, con ícono y palabra. La
  activa lleva el texto en seminegrita, el color de texto principal y una
  raya de 3 dp encima. Las demás, en texto secundario.
- **Campo de captura:** 52 dp, encima de la barra de pestañas. No aparece
  en Racha. Con el teclado abierto, la barra de pestañas se oculta. Dentro
  de un día, el campo dice a qué fecha va.

Esquinas de 12 dp en piezas y 16 dp en tarjetas. Sin sombras. Espacios de
4, 8, 12, 16 y 24 dp.

## Movimiento

- Completar una tarea: el círculo se llena y aparece el check, 200 ms, con
  vibración corta.
- La racha sube: el número cambia rodando hacia arriba.
- Nada más se mueve.

## Hoy

Manda **lo primero**. Es la única tarjeta de la pantalla.

```
 (llama) 6 días juntos · Tú ✓ · Julio ○        ← una línea, abre Racha

 ┌──────────────────────────────────────┐
 │ Lo primero                           │      ← etiqueta 14 sp
 │ ▌ Probar el bot con                  │      ← 24 sp, seminegrita
 │   datos reales                       │
 │   ☆ Entregar el bot                  │      ← su misión, 14 sp
 └──────────────────────────────────────┘      ← 20 dp de aire adentro

 ○ ▌ Avanzar login de Tindivo                  ← filas normales, sin tarjeta
 ○ ▌ Llamar al banco

 2 más anotadas para hoy  ›

 ☆ Entregar el bot · viernes · en 2 días
 Mañana sin planificar  ›

 [ ¿Qué tienes en la cabeza?           ]
 Hoy      Inbox      Semana      Racha
```

- Si hoy hay una misión, va arriba de la tarjeta, con su estrella.
- Las otras dos tareas son filas simples. No hay tarjetas repetidas.
- Con todo hecho, la tarjeta se reemplaza por "Listo por hoy".

## Semana

Manda **el día de hoy**, resaltado con la superficie.

```
 ‹   21 – 27 dic   ›

 Esta semana · 14 hechas
 ▇▇▇▇▇▇▇ ▇▇▇▇ ▇▇ ▇                             ← barra de 12 dp
 Trabajo 7   Tindivo 4   Personal 2   Finanzas 1

 Lun        ▌ Revisar PR de Víctor   ✓
 21         ▌ Pagar recibo   ✓
                                               ← 16 dp entre días
 Mar        ▌ Terminar flujo de pagos
 22
 ░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░
 Mié        ▌ Probar el bot
 23 · hoy   ▌ Login de Tindivo
            ▌ Llamar al banco
            +2
 ░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░
 Jue        ▌ Preparar la demo
 24         ▌ Comprar regalo de Juan

 Vie        ☆ Entregar el bot
 25
```

- La fecha ocupa una columna fija de 64 dp. Las tareas, a su derecha.
- Máximo tres tareas por día y "+2".
- La leyenda de la barra lleva el ícono de cada área y su cantidad.

## Racha

Cuarta pestaña. Manda **el número**. No tiene campo de captura.

```
                 (llama)
                    6
               días juntos
                                               ← 24 dp
 Para mañana · jueves 24
 ✓  Jesús confirmó su plan · 9:42 pm           ← filas de 56 dp
 ○  Julio pendiente · hasta las 11:59 pm

 Últimos días
 Mié 23   Jesús 9:42 pm · Julio 10:15 pm
 Mar 22   Jesús 8:10 pm · Julio 11:50 pm
 Lun 21   Jesús 9:05 pm · Julio 9:30 pm
 Dom 20   Jesús 7:48 pm · Julio 10:02 pm
 Sáb 19   Jesús 10:20 pm · Julio 11:10 pm
 Vie 18   Jesús 9:15 pm · Julio 8:40 pm
 Jue 17   Racha reiniciada
```

- **Las dos filas de arriba** son lo que Jesús pidió: que quede marcado
  "Jesús confirmó", con su hora, y quién falta.
- **Últimos días:** siete fechas con la hora de cada uno.
- En un día perdido dice solo **"Racha reiniciada"**. No dice quién falló:
  el compromiso funciona sin acumular reproches entre primos.
- Nunca muestra tareas.
- No hay "mejor racha" ni puntos de calendario: serían lo mismo dicho dos
  veces.

### Avisar al otro

Jesús quiere que llegue un aviso cuando el otro cumple. Eso necesita
notificaciones push, que en Android pasan por Firebase: es un trámite
aparte. **Por ahora no se construye.** En su lugar:

- Queda registrado en Racha, que se actualiza al abrir la app.
- La pantalla de la alarma de planificar dice "Julio ya confirmó" cuando es
  así. Viene en la misma consulta que la alarma ya hace; si no hay
  conexión, no se muestra.

Límite conocido: si Jesús ya confirmó, su alarma no suena y no se entera de
que Julio cumplió hasta abrir la app. El push se evalúa después de la
semana de uso, sin promesa.

## Lo que no se hace

Degradados, sombras, brillos, ilustraciones, más de un color de acento,
texto por debajo de 14 sp, íconos sin palabra en acciones importantes,
emojis en lugar de íconos, animaciones decorativas.

## Entregable de diseño antes de programar Android

Un prototipo navegable en HTML, para abrir en el teléfono, con datos de
ejemplo y un interruptor de claro y oscuro. Es una referencia visual
desechable: sirve para que Jesús apruebe cómo se ve antes de invertir en
Android. Las alarmas, el teclado y el comportamiento nativo se validan
después, en la app real.

**Prueba de aprobación:** Jesús identifica qué hacer primero en tres
segundos y deja mañana confirmado en menos de un minuto, sin limpiar todo
el Inbox.
