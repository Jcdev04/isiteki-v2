# 4. Diseño

Cómo se ve Isiteki v2. Versión 4 (2026-12-19), con la simplificación que
salió de la segunda revisión de Codex y los ajustes de la cuarta (vista
por horas más alta, hábitos más simples, paleta completa).

La versión 2 de esta guía era en blanco y negro. Con ella se hizo un
prototipo y Jesús dijo: "no me gusta para nada". Vio tres estilos nuevos en
un lienzo de Claude Design y eligió el tercero, **"Tarjetas suaves"**, con
la barra de abajo plana del segundo. Esta guía describe ese estilo.

Las pantallas dibujadas, sus capturas y el programa que las genera están
en [`../diseno/`](../diseno/README.md). **Si esta guía y una captura no
coinciden, vale la captura** y se corrige la guía.

**Versión 5 (1 de enero de 2027, app 0.10.0):** colores por pantalla, Teki
y prioridad por color, en la [spec 21](specs/21-pantallas-con-caracter.md).
Las capturas de `diseno/` son anteriores: en esto vale la spec 21.

## Principios

1. **Se lee de un vistazo.** Si hay que acercar el teléfono, está mal.
2. **Suave, no gris.** Fondo claro, tarjetas blancas redondas, y el color
   de cada área para saber de qué parte de la vida es cada cosa.
3. **Una cosa manda en cada pantalla.** En Hoy, lo primero. En Racha, el
   número. En Semana, el día de hoy. Solo esa lleva la tarjeta grande.
4. **Ícono y palabra juntos.** Ningún botón importante es solo un ícono.
5. **Una mano.** Lo que se toca es grande y lo principal queda abajo.
6. **Primero quitar.** Antes de agregar una fila, un texto o un color, se
   pregunta si se puede vivir sin eso. Lo nuevo (hora, hábitos) siempre se
   puede ignorar.
   - **Sin instrucciones.** Si una pantalla necesita explicar cómo se usa
     un botón, primero se cambia el botón.
   - **Por partes.** Lo opcional aparece cuando se pide, no antes.
7. **Decir lo que va a pasar.** Un botón dice "Guardar: sábado 26, 3:00
   pm", no "Aceptar".

## Colores

### Interfaz

| Uso | Color |
|---|---|
| Fondo de la pantalla | `#ECEFF5` |
| Tarjetas, campo de captura, barra de abajo | `#FFFFFF` |
| Texto y botón principal | `#111827` (botón con texto blanco) |
| Texto secundario | `#4B5565` |
| Texto de pista dentro de un campo | `#5B6475` |
| Líneas entre filas | `#DDE2EA` |
| Botón secundario y fichas sin marcar | fondo `#ECEFF5`, texto `#111827` |
| Racha y "Planificar mañana" de noche | fondo `#FFE7A3`, texto `#3D2600` |
| Hecho y confirmado | `#15803D`; fondo suave `#D3F5DE` con texto `#14532D` |
| Peligro (eliminar, cerrar sesión, racha reiniciada, hora actual) | `#B42318` |

- Como fondo o tarjeta, el amarillo es de la racha y de nada más: se trata
  de planificar mañana. El círculo amarillo de una tarea es su prioridad. **La tarjeta amarilla de Hoy aparece solo de noche**
  (desde la hora de la alarma, o cuando Julio ya confirmó); de día,
  "Planificar mañana" es una línea sin color. **Única excepción:** la
  llama con el número de la racha, arriba a la derecha, es amarilla
  también de día. Es chica y es la racha.
- El verde solo confirma algo ya hecho. El rojo solo avisa de algo que se
  pierde. Ninguno decora.
- Todo el texto pasa de 4,5 a 1 de contraste sobre su fondo. Lo midieron
  Codex y Claude en la primera versión.

### Pantallas

| Pantalla | Fondo | Acento |
|---|---|---|
| Hoy | `#ECEFF5` | `#3447C9` |
| Inbox | `#F0ECF8` | `#6B3FC4` |
| Semana | `#E4F1F4` | `#0B6E83` |
| Racha | `#F8F1DE` | `#8A5A00` |

El acento dice dónde estás (pestaña, semana, vista elegida) y nada más. La
nota recién escrita se ilumina en `#E9EDFF`.

### Prioridad

El círculo de la tarea: borde fuerte y relleno claro.

| Prioridad | Borde | Relleno |
|---|---|---|
| Urgente | `#DC2626` | `#FCA5A5` |
| Alta | `#EA580C` | `#FDBA74` |
| Media | `#CA8A04` | `#FDE047` |
| Normal | `#4B5565` | blanco |

### Áreas

Cada área tiene tres tonos: **fuerte** (casilla, botón "Hecha", barra de
Semana), **texto** (su nombre) y **suave** (fondo de su ícono y de su
bloque en la vista por horas).

| Área | Ícono | Fuerte | Texto | Suave |
|---|---|---|---|---|
| Trabajo | maletín | `#1D4ED8` | `#1D4ED8` | `#DBE7FF` |
| Tindivo | cohete | `#C2410C` | `#9A3412` | `#FFE4CC` |
| Finanzas | moneda | `#15803D` | `#166534` | `#D3F5DE` |
| Personal | corazón | `#6D28D9` | `#5B21B6` | `#E9DDFF` |
| Sin área | etiqueta | `#4B5565` | `#4B5565` | `#E2E6EE` |

Al crear un área se elige entre seis colores: azul, naranja, verde, morado
(los cuatro de arriba), rosa y turquesa:

| Color | Fuerte | Texto | Suave |
|---|---|---|---|
| Rosa | `#BE185D` | `#9D174D` | `#FCE7F3` |
| Turquesa | `#0F766E` | `#115E59` | `#CCFBF1` |

Los tonos de rosa y turquesa los propuso Codex; calculó más de 6,7 a 1 de
contraste del texto sobre el fondo suave. Los íconos para elegir son
seis: cohete, maletín, moneda, corazón, casa y libro.

- El área se reconoce por **su ícono dentro de un cuadrito** de color
  suave, y por su nombre escrito en su color.
- La casilla de una tarea lleva el color de su prioridad, no el de su área.
- "Lo primero" y su botón "Hecha" toman el color del área de esa tarea. No
  hay un azul propio de la app. Es la única excepción a "el botón principal
  es oscuro"; Jesús la confirmó el 2026-12-19.

## Tipografía

Una sola familia: **Plus Jakarta Sans**, en pesos 500, 600, 700 y 800.

| Uso | Tamaño / alto de línea | Peso |
|---|---|---|
| Número de la racha | 68 | 800 |
| Hora en la alarma | 68 | 800 |
| Título de pantalla ("Hoy", "Inbox") | 30 / 34 | 800 |
| Título de una pantalla interior ("Jueves 24") | 26 / 30 | 800 |
| Lo primero | 25 / 30 | 800 |
| Botón principal | 17 | 700 |
| Tarea y fila | 16 / 22 | 700 |
| Dentro de una tarjeta apretada | 15 / 20 | 700 |
| Secundario (fecha, contador, texto de ayuda) | 14 / 20 | 500 a 700 |
| Dato pequeño (hora y área bajo una tarea, pestañas) | 13 / 18 | 600 |

Nada por debajo de 13. Respeta el tamaño de letra del sistema.

**Poca letra gruesa.** En negrita van el título, el nombre de la tarea y
los botones. La hora, el área y los textos de apoyo van en peso 500:
cuando todo destaca, no se encuentra lo importante.

## Íconos

Familia **Tabler**, de línea: trazo de 2, extremos redondos, sin relleno.
Se incluyen solo los que se usan, como trazos dentro del código, sin
agregar una librería. Nunca emojis.

| Qué | Ícono |
|---|---|
| Hoy | sol |
| Inbox | bandeja |
| Semana | calendario |
| Hábitos | flechas que se repiten |
| Racha | llama |
| Misión | estrella, vacía si está pendiente y llena si se cumplió |
| Capturar | más, dentro de un círculo oscuro |
| Hecha | check |
| Hora | reloj; "Poner hora" es reloj con más |
| Otro día | calendario con más |
| Mañana | amanecer |
| Para después | calendario con reloj |
| Alarma | despertador |
| Eliminar | papelera |

## Piezas

- **Tarjeta:** blanca, esquinas de 22, sombra muy suave
  (`0 1px 2px` al 8 %). La tarjeta que manda en la pantalla tiene esquinas
  de 28 y sombra más amplia (`0 8px 24px` al 8 %). Una sola por pantalla.
- **Las filas parecidas van juntas en una tarjeta,** separadas por una
  línea, no cada una en la suya. Así pasa con las otras elegidas de Hoy,
  las tareas sin hora, las candidatas, los días de Semana y las áreas.
- **Fila de tarea:** 60 de alto como mínimo. A la izquierda la casilla
  (un círculo del color de su prioridad). Al centro el
  título y, debajo, su hora o "Sin hora" y el nombre del área. A la
  derecha el cuadrito con el ícono del área.
- **Cuadrito de área:** 36 a 44 de lado, esquinas de 12 a 14, fondo suave,
  ícono en el color de texto del área.
- **Solo tres formas de botón:**
  - **Principal:** uno por pantalla. Alto 54 a 56, ancho completo,
    esquinas de 18, fondo `#111827`, texto blanco. Desactivado: fondo
    `#DDE2EA` y texto gris.
  - **Secundario:** fondo gris claro, sin borde, alto 44 a 48, esquinas de
    14. Solo texto; lleva ícono solo si sin él no se entiende.
  - **Discreto:** solo texto ("Ver 7 más", "Sacar", "Para después, sin
    fecha"). En rojo si elimina.
- **Menú de tres puntos:** para lo que se usa poco en una fila del Inbox
  (cambiar texto, cambiar área, Para después, eliminar).
- **Hoja de acciones de una tarea:** se abre tocando su título. Mantener
  presionado y los tres puntos abren lo mismo. Deslizar a la izquierda
  elimina, con "Deshacer"; a la derecha, enfoca (spec 15).
- **Ficha:** para elegir día, hora, duración o área. Alto 44 a 56. Marcada:
  fondo `#111827` y texto blanco.
- **Hoja inferior:** sube desde abajo sobre la pantalla oscurecida.
  Esquinas de arriba de 28. Se usa para ¿Cuándo?, "¿Qué tarea reemplazas?"
  y editar un área.
- **Círculo de hábito:** 38 de diámetro en una zona de 48. Pendiente:
  borde del color del área y su ícono. Hecho: fondo suave, el mismo ícono
  y un check pequeño en la esquina. Sin conexión se apaga el aspecto de
  botón, pero el check de los hechos se sigue viendo.
- **Fila de hábitos en Hoy:** hasta 4, el título y los círculos en una
  línea. Con 5 o 6, el título y el contador arriba y los círculos debajo:
  seis zonas de 48 no dejan sitio para el título.
- **Vista por horas:** 102 de alto por cada hora. Media hora es un bloque
  de 48. Una sola columna. La hora actual es un punto rojo con una raya
  corta junto a la escala; no cruza los bloques. Las elegidas llevan su
  número. Un bloque corto dice su hora en la misma línea.
- **Interruptor:** gris apagado, oscuro prendido.
- **Campo de captura:** blanco, alto 52, esquinas de 26, con el círculo
  oscuro del "más" a la izquierda. Va encima de la barra de abajo. No
  aparece en Racha ni en las pantallas interiores. Dentro de un día dice a
  qué fecha va. Con el teclado abierto, la barra de abajo se oculta.
- **Barra de abajo:** blanca y plana, 68 de alto, cuatro pestañas con ícono
  y palabra. La activa va en el acento de su pantalla y negrita; las demás en gris. Sin
  raya, sin píldora y sin sombra.
- **Encabezado:** el título grande y debajo una línea corta de contexto
  ("Mié 23 dic", "4 por decidir"). Las pantallas interiores llevan la
  flecha de volver a la izquierda.

**Tamaño para el dedo:** la meta es 48 × 48. En el lienzo algunos controles
secundarios miden 44. Al programar, todos tienen 48 de zona de toque aunque
se dibujen más chicos. Dos cosas que se tocan nunca quedan tan pegadas que
sus zonas de 48 se pisen; por eso la vista por horas pasó de 72 a 102 por
hora.

Espacios de 4, 8, 12, 16 y 24. Margen lateral de 16.

## Movimiento

- Completar una tarea: la casilla se llena y aparece el check, 200 ms, con
  vibración corta.
- Marcar un hábito: su círculo se llena.
- La racha sube: el número cambia rodando hacia arriba.
- Semana se desliza hacia el lado al que se va.
- El fondo pasa de un color a otro al cambiar de pestaña.
- Nada más se mueve. Teki está quieto.

## Las pantallas

Son 32. Cada una tiene su captura en `diseno/capturas/`. Qué contiene cada
una está en las specs; aquí va solo qué manda.

| Pantalla | Qué manda | Spec |
|---|---|---|
| Hoy, en lista | La tarjeta de lo primero | 03 |
| Hoy, por horas | Lo primero, fijo arriba; debajo, el día | 07 |
| Hoy, por horas: día cargado | Lo mismo; una tarea tras otra | 07 |
| Hoy: listo por hoy / sin plan / sin conexión | El mensaje | 03 |
| Inbox | La primera tarjeta por decidir | 03 |
| Inbox: menú de una tarea | Las cuatro acciones | 03 |
| Hoja ¿Cuándo?, solo el día | Los días | 03 |
| Hoja ¿Cuándo?, con hora | La hora | 03 |
| Hoja ¿Cuándo?, hora ocupada | El aviso, su salida y la hora libre de al lado | 03 |
| Hoja ¿Cuándo?, a la hora de un hábito | El aviso gris y el botón de guardar, prendido | 03 y 06 |
| Plan lleno: ¿qué tarea reemplazas? | Las tres elegidas | 03 |
| Para después | La lista | 03 |
| Planificar mañana | "Tu plan" y el botón de confirmar | 03 |
| Planificar hoy | Lo mismo, con "Confirmar hoy" | 03 |
| Confirmar sin conexión | El aviso y el botón apagado, "Esperando conexión" | 03 |
| Semana | El día de hoy | 04 |
| Misión | La fecha y cuánto falta | 04 |
| Hábitos | Los círculos para marcar hoy | 06 |
| Nuevo hábito | Qué quiero repetir; lo demás, plegado | 06 |
| Editar hábito | "Desde hoy en adelante" y sus datos | 06 |
| Hábito de hoy (hoja) | Las cuatro acciones | 06 |
| Hábito: cambiar hora solo hoy (hoja) | La hora de hoy y "Mañana vuelve a las 4:00 pm." | 06 |
| Racha (pendiente y confirmada) | El número | 03 |
| Racha sin compañero | "Invitar a alguien" | 02 |
| Racha: invitar (hoja) | El código | 02 |
| Racha: tengo un código (hoja) | El campo y "Aceptar" | 02 |
| Alarma para planificar | La hora y "Planificar ahora" | 03 |
| Perfil | — | 03 y 07 |
| Perfil: compañero de racha (hoja) | Con quién es la racha | 02 |
| Conectar con Claude | La clave, que se ve una sola vez | 03 |
| Áreas | La lista | 07 |
| Áreas: editar una | El nombre | 07 |
| Entrar | "Continuar con Google" | 03 |

### Las mismas palabras para lo mismo

| Se dice | No se dice |
|---|---|
| Planificar mañana | Planifica mañana |
| Confirmar mañana / Confirmar hoy | Confirmar mi día |
| Sacar (del plan) | Quitar, Sale |
| Para después, sin fecha | Dejar sin fecha |
| Otra fecha | Otra |
| Duración | Dura |
| Opcional | No es obligatoria |
| Al Inbox | Volver al Inbox |
| Sin confirmar | Sin confirmar todavía |
| Libre | Nada anotado |
| Pendiente de hoy / del martes | Quedó de hoy |
| Otras tareas | Puedes sumar una más |
| Por horas desde | Vista por horas desde |
| Vista inicial de Hoy | Hoy se abre en |
| 9:00 – 10:30 am (en un bloque) | Hasta las 10:30 am |
| "Avanzar login" ocupa de 11:00 am a 12:00 pm | A las 11:00 am ya tienes… |
| Cambiar hora solo hoy | Cambiar la hora, solo hoy |
| Editar el hábito | Cambiar el hábito |
| Hoy no | Saltar, Omitir hoy |
| Mañana descanso | Día libre, Pausa |
| Hasta las 11:59 pm | Antes de las 11:59 pm |
| Confirmar hoy no cambia la racha | La racha se gana planificando mañana |
| Esperando conexión / Comprobar | Reintentar (sin saber si hace falta) |

### Avisar al otro

Jesús quiere que llegue un aviso cuando el otro cumple. Eso necesita
notificaciones push, que en Android pasan por Firebase: es un trámite
aparte. **Por ahora no se construye.** En su lugar:

- Queda registrado en Racha, que se actualiza al abrir la app.
- La pantalla de la alarma de planificar dice "Julio ya confirmó su día.
  Faltas tú." cuando es así. Sin conexión no se muestra.

Límite conocido: si Jesús ya confirmó, su alarma no suena y no se entera de
que Julio cumplió hasta abrir la app.

## Lo que no se hace

Degradados, brillos, dibujos que no sean Teki, dos Tekis en una pantalla o
uno dentro de una fila, sombras fuertes, bordes de color en las
tarjetas, más de una tarjeta grande por pantalla, texto por debajo de 13,
íconos sin palabra en acciones importantes, emojis en lugar de íconos,
animaciones decorativas, rojo para lo atrasado.

## Lo que falta

- **Modo oscuro.** Jesús lo dejó para después (2026-12-19). La app sale
  solo en claro.
- Probar de verdad, no en dibujo: con la letra del sistema agrandada, con
  el teclado abierto, con títulos de 200 caracteres, con 20 cosas en el
  Inbox y con seis hábitos y seis áreas.
- **Estados que faltan dibujar.** Las reglas ya están en las specs; lo que
  falta es el dibujo:
  - La pregunta antes de salir de la racha, y lo que ve el otro: "Julio
    salió de la racha."
  - Racha con compañero recién aceptado (empieza a contar mañana).
  - "Mañana descanso" y su pregunta de confirmar.
  - Planificar con 0, 1 y 3 elegidas (con "Ver otras tareas" plegado).
  - Racha cuando Jesús ya confirmó y falta Julio: "Tu plan está listo.
    Falta Julio."
  - Hoy después de "Confirmar hoy", con las mismas tareas que se
    eligieron.
  - Confirmar cuando se perdió la respuesta: "No pudimos comprobar la
    confirmación." y "Comprobar". Y volver pasada la medianoche.
  - ¿Cuándo? sin sitio libre: "Hoy ya no quedan 2 horas seguidas."
  - Mover de día una tarea con hora cuando allá está ocupado: "Cambiar
    hora", "Mover sin hora", "Cancelar".
  - Un hábito saltado ("Hoy no") en la pestaña Hábitos, y el aviso con
    "Deshacer".
  - Hoy con seis hábitos (título arriba, círculos debajo).
  - La hoja de acciones al tocar el título de una tarea.
  - Un hábito el día que no toca, misión el día que toca y vencida,
    código equivocado, confirmar eliminar un área, Hábitos e Inbox
    vacíos.
- **Zonas de toque.** Los dibujos muestran el tamaño que se ve. Al
  programar, todo lo que se toca acepta el dedo en 48 × 48 como mínimo,
  aunque el dibujo mida 28 (casillas) o 38 (hábitos).

A 360 de ancho (teléfono angosto) se revisan las capturas de las pantallas
en cada ronda; qué se revisó en la última está en `AUDITORIA.md`. En
pantallas más bajas, Semana y Racha son más largas que la pantalla y se
desplazan. **Es una prueba del dibujo, no de la app:** Codex recordó que
el lienzo tiene un marco fijo y esconde lo que se sale. La prueba que
vale es la de arriba, en el teléfono.

## Prueba de aprobación

Jesús identifica qué hacer primero en tres segundos y deja mañana
confirmado en menos de un minuto, sin limpiar todo el Inbox. Con hábitos y
vista por horas en pantalla, las dos cosas tienen que seguir siendo
ciertas.
