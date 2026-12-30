# Auditoría de las specs

- **Revisor:** Codex, modelo `gpt-6.3-astra`, esfuerzo alto, solo lectura.
- **Fecha:** 2026-12-18.
- **Qué revisó:** los ocho documentos de `docs/` en su primera versión.
- **Rondas:** una. La respuesta completa de Codex está al final.

## Veredicto de Codex

> Sí se puede empezar a construir, con correcciones en la spec 01 antes de
> aprobarla. El riesgo número uno es que planificar termine siendo otra
> tarea pesada que Jesús empiece a evitar, incluso con alarma y racha. Tal
> como están escritas las specs, estimaría entre 7 y 9 días de construcción.

También dijo: Claude entendió bien el problema de fondo, empezar de cero
está justificado y las exclusiones son sensatas.

## Hallazgos y qué se hizo

| # | Hallazgo de Codex | Gravedad | Decisión | Dónde quedó |
|---|---|---|---|---|
| 1 | Planificar de noche pedía revisar todo el Inbox estando cansado | Alta | **Aceptado.** Limpiar nunca es condición para confirmar; existe un camino corto de dos tareas | `02-producto` regla 4 · spec 03, Planificar |
| 2 | Faltaba el botón "Hoy" en el Inbox; el imprevisto no se podía resolver | Alta | **Aceptado.** Botón Hoy y cambio doble cuando el día está lleno | `02-producto` regla 6 · spec 03, Inbox |
| 3 | Planificar en la mañana no estaba definido; la alarma pospuesta cruzaba la medianoche | Alta | **Aceptado.** Una sola pantalla para cualquier fecha; la alarma recuerda su fecha | spec 03, Planificar y Alarmas |
| 4 | La regla de la racha se contradecía con su propia prueba | Alta | **Aceptado**, con su tabla de casos | spec 02, La regla y Casos |
| 5 | Las alarmas no tenían garantía: el código viejo corta a los 3 minutos, depende de hábitos, y las alarmas desde Claude llegan tarde | Alta | **Aceptado.** Primero la de planificar, con límite de 3 minutos y repetición; las de tareas se ponen desde la app; nada desde Claude | `02-producto` regla 8 · spec 03, Alarmas |
| 6 | Otra organización gratis no da un tercer proyecto de Supabase | Alta | **Aceptado.** Pasa a ser decisión de Jesús y bloquea el día 1 | `02-producto` decisión 5 · `03-arquitectura` riesgo 1 |
| 7 | El conector viejo entra con un rol que salta la protección entre personas | Alta | **Aceptado.** Clave solo por Bearer, identidad desde la clave, cada función comprueba propiedad, pruebas cruzadas | `03-arquitectura`, Conector |
| 8 | Lo pendiente de hoy y lo atrasado de Después podían no aparecer al planificar | Media | **Aceptado.** Una sola regla de candidatas | `02-producto` regla 5 · función `candidates` |
| 9 | Claude interpretó de más el descanso y dejó débil la prioridad del trabajo | Media | **Aceptado.** Se corrigió lo entendido y Claude pregunta primero por el trabajo desde el día 1 | `00-problema` Parte C · spec 01 |
| 10 | El modelo de tareas era ambiguo | Media | **Aceptado.** Combinaciones válidas, el límite cuenta solo pendientes, cambios juntos o ninguno | `03-arquitectura`, Datos y Funciones |
| 11 | La cola sin internet podía duplicar capturas | Media | **Aceptado.** Identificador único por captura; lo demás exige conexión | spec 03, Capturar y Sin internet |
| 12 | Las entregas se resuelven con menos código | Media | **Aceptado, y luego revertido por Jesús** (ver "Cambios de Jesús"): vuelven como Misiones | spec 04 |
| 13 | Promesas que las herramientas no cumplían | Baja | **Aceptado**, con un matiz: `agregar_tareas` sí recibe área opcional, para que dictar y clasificar sea una sola llamada | spec 01 |

## Recortes aceptados

Tabla de entregas, alarmas desde Claude, arrastrar para ordenar, acceso
directo en el ícono, generar claves desde Ajustes, cambiar áreas desde
Claude, tema visual a medida.

## Para que Jesús decida

Único punto donde Claude no siguió del todo a Codex.

**Opción A (Codex): sin recompensas en la primera versión.**
Al completar solo se marca la tarea. La racha es un número.
Ahorra unas horas y se agregan después de la primera semana.

**Opción B (Claude, la que está en las specs): recompensa mínima.**
Animación corta del check, vibración y "Listo por hoy".
Jesús pidió que fuera "dopamínico"; cuesta poco. Sin sonidos propios.

## Lo que Codex dejó señalado y sigue abierto

- **Deep focus** es el dolor importante que queda menos cubierto. Se
  mantiene fuera la primera semana, a sabiendas.
- El máximo de 3 es una hipótesis razonable, no validada con la rutina real
  de Jesús y Julio.
- "Listo por hoy" todavía no demuestra que reduzca la culpa.
- La prueba que define si esto se vuelve hábito: llegar a las 11:30 pm,
  cansado, con cosas acumuladas, y dejar listo mañana sin ordenar todo.

## Cambios de Jesús después de la auditoría

- **2026-12-19 · Hora límite de la racha: 11:59 pm de la noche anterior.**
  Claude y Codex habían propuesto las 10:00 am del mismo día. Jesús decidió
  que a medianoche se acaba. Cambiado en `01-requisitos`, `02-producto`,
  spec 02 y spec 03. En la respuesta de Codex de abajo todavía se lee
  "10:00 am": es el registro de lo que dijo, no la regla vigente.

- **2026-12-19 · Vuelven las entregas, ahora como Misiones.** Codex había
  propuesto quitar la tabla de entregas (hallazgo 12) y Claude lo aceptó.
  Jesús dijo que es lo que más le importa ahora, así que vuelve como objeto
  propio: `missions`, con fecha fija y pasos. Se conserva lo que Codex
  señaló: el paso final no cierra la misión; se marca cumplida a mano.
- **2026-12-19 · Entra la vista de Semana y planificar cualquier fecha.**
  Estaban en "Fuera por ahora". Entran como lista de siete días, sin vista
  de mes ni horas. Las tareas se anotan en cualquier fecha; el campo
  `show_on` desaparece porque `day` ya lo cubre.
- **2026-12-19 · Avance por área, sin horas.** Jesús preguntó por horas
  dedicadas. Claude decidió contar tareas hechas por área: no pide
  registrar nada.
- **Costo:** el plan pasa de 5 días de construcción y 2 de uso a 6 y 1.
- **Estos tres cambios no han sido auditados por Codex.**

## Segunda ronda: diseño

- **Fecha:** 2026-12-19. Mismo revisor y modelo, solo lectura.
- **Qué revisó:** el borrador de `04-diseno.md`, después de que Jesús dijo
  que las pantallas del primer boceto no le gustaban.
- **Veredicto de Codex:** aprueba la dirección, con correcciones. Su aviso:
  "el mayor riesgo es que las pantallas sigan pareciendo listas de tareas
  con mejores colores".

| Tema | Decisión acordada |
|---|---|
| Referencia visual | Mezcla: grises de shadcn, tipografía Geist y organización de Tindivo, blanco y negro del Isiteki anterior |
| Blanco y negro frente a color | Interfaz sin color; el color es solo de las áreas, como barra de 4 dp |
| Legibilidad | Texto tenue claro pasa a `#6B6B6B`; contorno propio para controles; tramos de la barra semanal separados; mínimo 14 sp; todo control toca en 48 × 48 dp |
| Íconos | Tabler como trazos, sin librería. Misión es estrella, no bandera. "Hoy no" pasa a llamarse "Al Inbox" |
| Racha | Pestaña propia. Número grande, dos filas de confirmación y siete fechas. Sin mejor racha ni puntos. En un día perdido no se dice quién falló |
| Pestañas | Cuatro. Sin campo de captura en Racha; la barra se oculta con el teclado |
| Cómo evitar que no guste otra vez | Una sola tarjeta protagonista en Hoy; columna fija de fecha en Semana; número de 64 sp en Racha |
| Entregable | Prototipo en HTML antes de Android |

**Error de Claude que Codex corrigió:** el borrador decía que Tindivo usa
íconos Tabler. Usa íconos de Material. Lo que sí se toma de Tindivo es su
forma de incluir íconos como trazos sin librería. Se mantiene Tabler como
familia.

Todo lo de esta ronda quedó aceptado. Los cambios de Jesús sobre Misiones,
Semana y fechas siguen sin una auditoría propia; Codex los leyó como
contexto de esta ronda y no los objetó.

## Tercera ronda: las pantallas en Claude Design

- **Fecha:** 2026-12-19.
- **Qué pasó antes:** Jesús vio el prototipo en HTML, hecho con la guía en
  blanco y negro de la segunda ronda, y dijo: "no me gusta para nada.
  Hazlo con Claude Design". Se dibujaron tres estilos de Hoy en un lienzo.
- **Qué eligió Jesús:** el tercero, **"Tarjetas suaves"**, con la barra de
  abajo plana del segundo. Esto deja sin efecto las decisiones de la
  segunda ronda sobre color, sombras, tipografía Geist y "el color es solo
  de las áreas".
- **Qué pidió además:** hora en las tareas, hábitos, vista por bloques de
  tiempo, editar áreas, perfil y ajustes (R13 a R16).
- **Qué revierte:** tres cosas que Codex había pedido dejar fuera y Claude
  había aceptado: bloques de tiempo, tareas que se repiten (ahora hábitos)
  y crear o cambiar áreas. Jesús lo decidió sabiendo el costo.
- **Costo:** el plan pasa de 7 días a 9. A cambio, la app se usa a diario
  desde el día 4 y lo nuevo se construye después.

### Quién revisó y qué dijeron

Dos revisores, cada uno con sus propias capturas de las 14 pantallas de la
primera versión: **Codex** (`gpt-6.3-astra`, esfuerzo alto, solo lectura) y
**un Claude aparte**, que leyó todos los documentos. Los informes completos
están en [`diseno/auditorias/`](../diseno/auditorias/).

- **Codex:** aprueba el estilo. Todavía no aprobaba todas las pantallas
  para programar. "Hoy en lista" es la mejor. El riesgo: que horas y
  hábitos conviertan Isiteki en una agenda que hay que administrar.
- **Claude:** "Hoy en lista" y el camino de confirmar mañana están bien.
  Lo nuevo estaba "a medio pensar". No lo daba por aprobado.

### Qué se corrigió en las pantallas

| Hallazgo | Qué se hizo |
|---|---|
| En Hoy por horas se perdía qué va primero | "Lo primero" queda fijo arriba, con su botón "Hecha" |
| La agenda iba de 8 a 5 y escondía lo de las 7 am y las 9:30 pm | Va de 7 am a 11 pm y se desplaza |
| Los hábitos no se podían marcar desde Hoy | Cada círculo de la fila es un botón |
| En Planificar mañana no se podía anotar ni crear una misión | Campo "Anotar para el jueves" y botón "Misión" |
| No estaba claro cómo poner una primera ni qué hace "Quitar" | El número es un botón y un texto lo explica |
| No existía el caso "plan lleno" | Hoja "Tu plan de hoy está lleno" |
| Al confirmar se llegaba a una Racha que no había cambiado | Estado "Mañana listo. Los dos confirmaron." |
| La alarma no decía la hora límite | "Tienes hasta las 11:59 pm" |
| Poner hora parecía poner alarma | Interruptor aparte, apagado |
| El historial de la racha no cuadraba con el número | Seis días completos y el reinicio |
| Faltaban estados | Listo por hoy, Hoy sin plan, sin conexión, código para entrar, Para después |
| Botones chicos para el dedo | Los del Inbox pasan a 48; los demás, 44 como mínimo |

### Donde no coincidieron, y qué decidió Jesús

| Tema | Codex | Claude | Decisión |
|---|---|---|---|
| ¿Hábitos es pestaña? | Dejarla y ver si se usa | Cuatro pestañas; entrar desde Hoy | **Jesús: se queda, por ahora** |
| ¿Se pregunta la duración? | Sí, 30 minutos por defecto | No; una hora y se cambia después | **Jesús: sí se pregunta.** Viene marcada 1 hora |
| "Sin fecha", ¿a dónde va? | No lo definió | Fila "Para después" en el Inbox | **Jesús: sí, Para después** |
| ¿Cabe en 7 días? | No. Revisar el compromiso | No. Rehacer la tabla | **Jesús: adaptar el plan** |
| Modo oscuro | Falta | Falta | **Jesús: por ahora no** |

### Lo que los dos recomendaron igual y quedó como propuesta

Está dibujado así y escrito como regla en `02-producto.md`. Falta que Jesús
lo confirme (decisiones 14 a 20):

- La hora no suena sola; suena solo con el interruptor.
- Lo primero es la que Jesús eligió, no la de hora más temprana.
- Una tarea con hora conserva la hora al cambiar de día.
- Dos tareas pueden coincidir; nada se mueve solo.
- Los hábitos no cuentan en el plan, la racha, "Listo por hoy" ni Semana.
- Hasta 6 hábitos y 6 áreas.
- Claude pone hora solo si Jesús la dice. Los hábitos se crean en la app.

### Una decisión de Claude al escribir los documentos

La alarma de una tarea dejó de ser un dato aparte (`alarm_at`). Ahora una
tarea suena **a su propia hora** si se prende el interruptor. Es un solo
concepto en vez de dos y coincide con lo dibujado. Lo que se pierde: poner
una alarma a una tarea que está en el Inbox, sin día. **No lo ha revisado
Codex.**

### Lo que sigue abierto

- No se probó con letra del sistema agrandada ni con 20 cosas en el Inbox.
- En la vista por horas, un bloque de 30 minutos queda bajo para el dedo.
  La spec 07 pide un alto mínimo.
- Faltan dibujar: Racha con Julio pendiente y vencida, misión el día que
  toca y misión vencida, código equivocado, Hábitos e Inbox vacíos.
- Los documentos nuevos (specs 06 y 07 y los cambios de esta ronda) no han
  pasado por una auditoría de specs de Codex.

## Cuarta ronda: Codex mira las pantallas para simplificarlas

- **Fecha:** 2026-12-19. Codex, `gpt-6.3-astra`, esfuerzo alto, solo
  lectura. Recibió las 21 capturas ya corregidas y todo el contexto.
- **Por qué:** Jesús pidió otro punto de vista, "y sobre todo mejoras.
  Priorizar simplicidad, minimalismo también y que sea fácil".
- **Informe completo:**
  [`diseno/auditorias/auditoria-codex-2.md`](../diseno/auditorias/auditoria-codex-2.md).

**Veredicto de Codex:** "La app se siente fácil al empezar, pero todavía
algo cargada al organizar." Aprueba el estilo y pidió una última ronda de
simplificación. Su frase más útil: "Claude ha resuelto casi todos los
problemas anteriores añadiendo cosas. Ahora toca revisar cuáles podemos
quitar."

### Qué se aplicó

| Pantalla | Cambio |
|---|---|
| ¿Cuándo? | Aparece por partes: primero solo el día; hora, duración y alarma salen al tocar "Poner hora" |
| Planificar mañana | Sin párrafo de instrucciones ni fila de hábitos. "Lo primero" marcado, "Poner primera" en las demás, "Sacar", "Confirmar mañana". Las candidatas de Trabajo salen primero |
| Inbox | Botones de solo texto, tarjetas más bajas y un menú de tres puntos para cambiar texto, Para después y eliminar |
| Hoy | Las otras dos elegidas en una sola tarjeta. "Planificar mañana" es una línea de día y tarjeta amarilla de noche |
| Hoy por horas | Las tareas sin hora, juntas y plegables, con un reloj chico. Bloques más altos. Los hábitos, como línea y no como bloque |
| Plan lleno | "¿Qué tarea reemplazas?", "Sacar", "Solo anotar para hoy" |
| Hábitos | El ícono se queda al marcar, con un check chico. Ícono opcional al crear. Una sola frase de ayuda |
| Semana | Sin puntos en los días pasados. Los siete días en una tarjeta. "Libre" |
| Racha lista | La tarjeta amarilla celebra ("Mañana listo") en vez de repetir la regla |
| Sin conexión | "Sin conexión. Puedes seguir anotando." y la regla: sin conexión no cuenta para la racha |
| Misión | Sin estrella decorativa ni relojes de más. "Marcar cumplida" aparece el día que toca |
| Perfil | Sin "Tema" ni flechas en lo que no se edita |
| Áreas | Editar pasó a una hoja. Sin conteos ni aviso permanente |
| Listo por hoy, Hoy sin plan, Alarma, Código | Menos texto y menos adornos |
| Todas | Mismas palabras para lo mismo, tres formas de botón, menos letra gruesa |

### Donde Codex y Claude no coinciden

| Tema | Codex | Qué quedó |
|---|---|---|
| Color del botón "Hecha" | Siempre oscuro, igual en toda la app | **Jesús decidió (2026-12-19): del color del área** |
| Casilla en cada bloque de la vista por horas | No: tocar el bloque abre la tarea | Se hizo como dice Codex |
| Guardar al tocar un día | No: se pierde la opción de poner hora | Se hizo como dice Codex: un solo botón de guardar |
| Ícono de cada hábito | Propio, no solo el del área | Se hizo como dice Codex, opcional |
| Amarillo permanente en Hoy | Solo cuando sirve | Se hizo como dice Codex |
| Cuántas candidatas mostrar | Tres, con Trabajo primero | Se hizo como dice Codex |

### Lo que Codex pidió y no se hizo todavía

- Dibujar "Planificar hoy" (solo está la variante de mañana).
- Probar la fila de hábitos con seis y dos tareas a la misma hora.
- Sus cinco pruebas de uso real (anotar en 5 segundos, saber qué hacer en
  3, confirmar a las 11:45 pm en un minuto, reemplazar con el plan lleno,
  cerrar tranquilo) solo se pueden medir con la app en el teléfono.
- Volver a probar a 360 de ancho la versión simplificada.

## Quinta ronda: auditoría completa, pantalla por pantalla

- **Fecha:** 2026-12-19. Codex, `gpt-6.3-astra`, esfuerzo alto, solo
  lectura. Recibió las 23 capturas de la versión simplificada y todos los
  documentos.
- **Por qué:** Jesús pidió "una auditoría completa por cada pantalla".
- **Informe completo** (11 apartados iguales por pantalla, casi 3000
  líneas):
  [`diseno/auditorias/auditoria-codex-3.md`](../diseno/auditorias/auditoria-codex-3.md).

**Veredicto de Codex:** "El estilo ya está conseguido. No abriría otra
ronda de búsqueda de estilos." Y: "Isiteki ya tiene suficientes funciones
para demostrar si le sirve."

### Notas

| Pantalla | Nota | Estado según Codex |
|---|---:|---|
| Entrar | 9,7 | Lista |
| Áreas | 9,6 | Lista |
| Racha · mañana listo | 9,6 | Lista |
| ¿Cuándo? · solo el día | 9,5 | Lista |
| Para después | 9,5 | Lista |
| Alarma para planificar | 9,5 | Lista |
| Hoy en lista | 9,2 | Lista con retoques |
| ¿Qué tarea reemplazas? | 9,0 | Lista con retoques |
| Entrar con código | 9,0 | Lista con retoques |
| Perfil | 8,9 | Lista con retoques |
| Racha · falta Jesús | 8,8 | Lista con retoques |
| Editar área | 8,8 | Lista con retoques |
| Hoy · listo por hoy | 8,8 | Lista con retoques |
| Planificar mañana | 8,7 | Lista con retoques |
| Inbox | 8,5 | Lista con retoques |
| ¿Cuándo? · con hora | 8,4 | Lista con retoques |
| Hábitos | 8,3 | Lista con retoques |
| Semana | 8,0 | Lista con retoques |
| Misión | 8,0 | Lista con retoques |
| Nuevo hábito | 7,8 | Lista con retoques |
| Hoy sin plan | 7,5 | Hay que rehacer algo |
| Hoy sin conexión | 7,5 | Hay que rehacer algo |
| Hoy por horas | 7,0 | Hay que rehacer algo |

Las notas son de antes de corregir. Nadie volvió a calificar después.

### Qué se corrigió

| Pantalla | Cambio |
|---|---|
| Hoy sin plan | Se dibujó **"Planificar hoy"** (pantalla nueva): lo anotado ya viene elegido y el botón dice "Confirmar hoy". Las anotadas ya no llevan casilla. El texto dice cuántas hay. Vuelven la misión y "Planificar mañana" |
| Hoy sin conexión | "Hecha", las casillas y los hábitos se ven apagados. Se dibujó **confirmar sin conexión** (pantalla nueva): aviso rojo suave y "Reintentar" |
| Inbox | Se dibujó **el menú de tres puntos** (pantalla nueva), con "Cambiar área". Botones de fecha con menos peso |
| Hoy por horas | Los bloques dicen de cuándo a cuándo ("9:00 – 10:30 am") |
| Planificar mañana | Botones de 44 de alto. "Otras tareas". "Pendiente de hoy". "Ver 7 más", que es el número real |
| ¿Qué tarea reemplazas? | Comillas en el nombre que entra. "Solo anotar para hoy" es un botón de ancho completo |
| Semana | Los títulos pueden ocupar dos líneas. La hora va en una columna fija |
| Racha | "Sube cuando los dos confirman el plan de mañana." Sobre el historial: "Confirmado la noche antes" |
| Nuevo hábito | Sin subtítulo. "Área · Opcional" y la opción "Sin área" |
| Misión | "En 2 días" ya no es amarillo. Los pasos van en una tarjeta. La nota de cuándo se marca cumplida subió a la tarjeta del avance |
| Perfil | Un lápiz al lado del nombre en vez de "Editar". "Por horas desde". "Vista inicial de Hoy" |
| ¿Cuándo? con hora | El interruptor apagado se ve más |
| Listo por hoy | "Terminaste lo que elegiste." Una sola línea: "Ver 5 hechas y 2 anotadas" |
| Entrar con código | "Podrás pedir otro código en 0:42" |
| Hoy | La zona de toque de cada hábito pasó a 48 |

Además se probaron las 26 pantallas a 360 de ancho y se corrigieron cuatro
fallos: el botón de Racha se aplastaba, el campo de Planificar se cortaba,
el correo chocaba con "Editar" y la lista de Semana empujaba la barra.

### Lo que pidió y no se hizo

- Mostrar a qué misión pertenece cada tarea fuera de la pantalla de la
  misión. Es agregar texto a cada fila; se deja para ver si hace falta.
- Tocar el título de una tarea para abrir sus acciones (hoy es mantener
  presionada).
- Estados sin dibujar: Hoy con seis hábitos, un hábito el día que no toca,
  Racha cuando falta Julio, misión el día que toca y vencida, código
  equivocado, confirmar eliminar un área, Planificar con cero, una o tres
  elegidas.
- Probar con la letra del sistema agrandada y con 20 cosas en el Inbox.

### Después: la vista por horas con el día cargado

Era lo más flojo según Codex (un bloque de 15 minutos medía 15 de alto).
Jesús pidió dibujarlo.

El primer dibujo ponía dos tareas lado a lado y un "+1" para la tercera.
**Jesús lo corrigió:** "una de las reglas es no hacer multitasking,
considero que no debería de haber cosas a la vez". Se rehízo así:

- Dos tareas no pueden ocupar el mismo rato. Lo comprueba el servicio.
- Si se elige una hora ocupada, la hoja ¿Cuándo? dice qué tarea está ahí,
  ofrece la siguiente hora libre y no deja guardar (pantalla nueva).
- La duración va de media hora en media hora, mínimo 30 minutos. Con eso
  ningún bloque queda más chico que una línea de texto.
- La agenda tiene siempre una sola columna. Se borró la pantalla de
  "tareas que coinciden".

En el día cargado, "Sin hora" sale plegada para dejar ver más agenda.

Después Jesús decidió que **un hábito con hora también bloquea su rato.**
Como los hábitos no tienen duración, se fijó en media hora. Los dibujos no
cambiaron: en los ejemplos ningún hábito se cruza con una tarea.

**Sin revisar por nadie más:** que el hábito ocupe media hora fija, que al
guardar un hábito se compare con las tareas de hoy en adelante, que las
tareas hechas no ocupen, y que una tarea que se muda a un día donde
su hora está ocupada llegue sin hora. Tampoco se puede probar el toque de
un bloque de media hora (33 de alto) sin la app en el teléfono.

### Después: el hábito es una tarea que se repite

Jesús lo definió así: "el hábito sería como una tarea pero programada que
se repite, lo podemos modificar el mismo día, acomodar". Cambios:

- El hábito tiene duración, como una tarea. En la vista por horas es un
  bloque igual, con el ícono de repetir (antes era una línea delgada).
- El de hoy se acomoda: cambiar la hora solo por hoy, o "Hoy no". Hoja
  nueva, "Hábito de hoy".
- Sigue sin entrar en el plan de 3, la racha ni Semana.

También pidió: "ayúdame a pensar, no me dejes todo a mí". Desde aquí las
reglas que estaban como "propuesta" quedaron decididas por Claude, cada
una con su motivo, en la tabla de `02-producto.md`. **Ninguna de estas
decisiones la revisó Codex.**

Quedó fuera a propósito: que un hábito suene con alarma. La alarma de
planificar ya suena cada noche; se ve después de una semana de uso.

### Una regla que cambió

"Confirmar hoy" ahora vuelve a Hoy. Antes, todo confirmar llevaba a Racha.
"Confirmar mañana" sigue llevando a Racha. Lo propuso Codex; nadie más lo
revisó.

## Sexta ronda: Codex audita todo

Jesús pidió: "pásale todo a Codex para que lo audite". Codex (gpt-6.3,
esfuerzo alto, solo lectura) revisó las 29 pantallas, todos los documentos
y el programa que dibuja. Informe completo:
`diseno/auditorias/auditoria-codex-4.md`.

### Veredicto

**No aprobó empezar a construir tal como estaba.** El estilo sí: "no
buscaría otro". Lo que falla son las reglas de horas y hábitos cuando pasa
algo imprevisto. Su mayor miedo: que Isiteki vuelva a ser algo que hay que
administrar.

Notas: 7 pantallas "listas", 18 "con retoques" y 4 "hay que rehacer algo"
(Hoy por horas, día cargado, Confirmar sin conexión y Nuevo hábito). Son
notas de antes de corregir; nadie volvió a puntuar.

### Qué se corrigió

Reglas (en `02-producto.md`, `03-arquitectura.md` y las specs):

- **Mover de día una tarea con hora** ya no le quita la hora sola. La app
  pregunta: "Cambiar hora", "Mover sin hora" o "Cancelar". (Era una
  decisión de Claude; Codex tenía razón: se podía perder una llamada.)
- **La reunión que se alarga:** el aviso de cruce trae "Ver esa tarea",
  para quitarle la hora a la que estorba sin reordenar el día.
- **Tarea contra hábito:** el aviso ofrece "Dejar el hábito sin hora ese
  día", también para fechas futuras. Un hábito nuevo que choca con una
  cita ya no se rechaza entero.
- **Comprobar y guardar es una sola operación,** para que la app y Claude
  no ocupen la misma hora a la vez. Un rato no pasa de medianoche.
- **Las horas sugeridas** son solo ratos donde cabe la tarea completa.
- **El plan:** se puede meter, sacar y reemplazar sin volver a confirmar;
  deshacer una hecha no deja cuatro elegidas; "Listo por hoy" exige haber
  hecho al menos una; hoy se puede organizar con una sola tarea.
- **Descanso:** estaba "decidido" en la tabla y "si Jesús aprueba" en la
  spec. Ahora está escrito de verdad: "Mañana descanso" en Planificar.
- **Confirmar sin conexión:** distingue "no se envió" de "no sabemos si
  llegó", y no confirma el día equivocado si pasa la medianoche.
- **Hábitos:** desmarcar no borra el cambio de hora de hoy; "Hoy no" se
  puede deshacer; la hoja se abre también desde la pestaña Hábitos.
- **Tocar el título de una tarea abre sus acciones.** Codex lo pidió tres
  veces. Mantener presionado queda como atajo.
- **Privacidad:** el servicio comprueba el dueño en todo, no solo en
  tareas.
- **Plazo:** 9 días pasa de promesa a objetivo. Codex calcula 12 a 17
  jornadas con todo el alcance.

Se quitó, para que sea más fácil:

- **El historial semanal de cada hábito** (los siete circulitos).
- **Eliminar deslizando.** Queda el menú, con "Deshacer".
- **Veinte opciones a la vista en Nuevo hábito.** Ahora abre plegado.

Pantallas redibujadas (el lienzo pasó de 29 a 31):

- **Hoy por horas y día cargado:** cada media hora mide 48 de alto (antes
  33), el bloque corto dice su hora ("10:30 · Llamar a Víctor"), las
  elegidas llevan su número, y la hora actual es un punto junto a la
  escala, sin cruzar el texto.
- **Hábitos:** lista simple. **Nuevo hábito:** plegado. **Editar hábito**
  (nueva): "Desde hoy en adelante" y "Dejar de repetir".
- **Hábito de hoy:** textos de Codex. **Cambiar hora solo hoy** (nueva):
  solo la hora, y "Mañana vuelve a las 4:00 pm."
- **Hora ocupada:** texto nuevo y "Ver esa tarea".
- **Confirmar sin conexión:** un solo aviso, botón apagado "Esperando
  conexión" y las acciones que guardan, apagadas.
- **Planificar hoy:** "Confirmar hoy no cambia la racha."
- **Hoy sin conexión:** los hábitos ya hechos se siguen distinguiendo.
- En los ejemplos, "Leer" pasó a las 10:00 pm: a las 9:30 coincidía con
  la alarma de planificar.

### Lo que pidió y no se hizo

- **Llamar "Tiempo reservado" a la duración del hábito.** Se dejó
  "Duración": misma palabra que en las tareas.
- **Duraciones de 5 minutos.** Se mantienen las medias horas (Codex
  también lo recomienda). Se mide en la primera semana.
- **Dibujar los estados nuevos:** descanso, plan con 0, 1 y 3 elegidas,
  Racha cuando falta Julio, respuesta perdida, sin espacio libre, mover
  de día con hora ocupada, hábito saltado, seis hábitos, acciones al
  tocar un título. Están escritos en las specs; la lista está en
  `04-diseno.md`.
- **El recorrido de ejemplo tras "Confirmar hoy"** lleva a un Hoy con
  otros datos. Es un límite del lienzo, no una regla.
- **Pruebas reales:** veinte tareas, letra grande, teclado abierto,
  títulos de 200 letras. Solo se pueden hacer con la app.

### Tres cosas que Codex comprobó fuera y afectan al calendario

Según la documentación que revisó Codex (Claude no la verificó):

- El correo por defecto de Supabase no sirve para enviar el código a los
  dos: hay que configurar un servicio de correo antes del día 3.
- La alarma hay que probarla pronto en el teléfono real.
- La cuenta gratis de Claude admite un conector propio, así que Julio
  puede tener la suya.

### Lo que queda para Jesús

Codex dejó tres preguntas que nadie más puede responder:

1. En tu último día real de trabajo, ¿cuáles fueron las tres cosas más
   importantes que hiciste?
2. ¿Qué hábitos tuyos necesitan una hora fija de verdad?
3. ¿Julio está dispuesto a probar la racha contigo siete días?

**Nadie revisó estas correcciones.** Las pantallas nuevas se miraron en
capturas a 390 y a 360 de ancho.

### Después: la hora de un hábito es sugerida

A la pregunta de Codex "¿qué hábitos necesitan una hora fija de verdad?",
Jesús respondió: "son horas sugeridas. por ejemplo leer 8pm o cosas así
pero se puede modificar". Ninguna es fija. Cambios:

- El hábito se dibuja en su hora y la app no propone ese rato para otra
  cosa. Pero **una tarea manda:** si Jesús pone una tarea ahí, entra sin
  freno y el hábito queda sin hora ese día.
- El aviso pasa de rojo con botón a gris sin elegir nada: 'A esta hora
  sueles caminar. Hoy "Caminar 20 minutos" queda sin hora.' Un paso
  menos que lo que se había hecho con Codex.
- Guardar un hábito sobre tareas ya anotadas tampoco pregunta: se guarda
  y avisa qué día queda sin hora.
- En el formulario, "Hora" se llama "Hora sugerida". En los ejemplos,
  "Leer" va a las 8:00 pm, como dijo Jesús.
- Pantalla nueva: "¿Cuándo? a la hora de un hábito". Son 32.

Esto afina el "sí bloquea" que Jesús había dicho antes: el hábito guarda
su rato frente a lo que la app sugiere, no frente a lo que él elige a
propósito. Es interpretación de Claude; **nadie la revisó.** Dos hábitos
a la misma hora siguen sin permitirse.


## Después: la IA primero

Jesús, al ver el diseño terminado (2026-12-19): "esto va a ser AI first.
La AI va más que nada a controlar todo. El MCP tiene que ser bien hecho".

Qué cambió, decidido por Claude a partir de esas palabras:

- **Regla de paridad** (decisión 32): todo lo que hace la app también se
  hace desde Claude. Excepciones: entrar a la cuenta y prender una alarma.
- **Tres herramientas nuevas:** `guardar_habito` y `ajustar_habito` (spec
  06) y `guardar_area` (spec 07). Antes los hábitos y las áreas solo se
  manejaban en la app. Las funciones SQL ya existían; el costo es poco.
  El conector queda en once herramientas.
- **Siete reglas de un conector bien hecho** en `03-arquitectura.md`: la
  respuesta trae cómo quedó todo, un rechazo dice qué estorba, Claude no
  calcula fechas, repetir no duplica, entre otras.
- La spec 01 no gana herramientas; gana esas reglas y sus pruebas.

No lo revisó nadie. La alarma desde Claude sigue fuera: es la excepción
que más se va a notar.

## Séptima ronda: Codex revisa lo pendiente antes de programar

Jesús (2026-12-19): "ahorita que lo haga Codex, la auditoría de todo lo
que queda pendiente". Codex (`gpt-6.3-astra`, esfuerzo alto, solo lectura)
revisó lo que nadie había revisado: la spec 01, "la IA primero", la hora
sugerida de los hábitos y las correcciones de su cuarta auditoría. No miró
pantallas. Informe completo: `diseno/auditorias/auditoria-codex-5.md`.

### Veredicto

"Sí, se puede empezar hoy con estas correcciones." La base del producto
está bien; el conector todavía tenía reglas que obligaban a Claude a
adivinar.

### Los nueve bloqueantes y qué se hizo

| | Qué faltaba | Qué quedó escrito |
|---|---|---|
| B1 | Cómo se ordenan las posiciones 1 a 3 | Regla completa de posiciones, sin huecos ni repetidas, y una sola función que las ordena |
| B2 | Plan de ahora y confirmación mezclados | `day_plans` es el hecho histórico; el plan de ahora son las tareas con posición. La racha mira lo primero, Hoy lo segundo |
| B3 | "Una sola operación" no garantizaba un solo ganador | Bloqueo de la fila de la persona y restricción de exclusión en la base |
| B4 | La identidad no estaba protegida | Funciones en esquema privado con `actor_id`; nadie pasa "de quién" como dato; pruebas con dos cuentas ficticias desde la spec 01 |
| B5 | Faltaba la configuración para conectar Claude | `verify_jwt = false` solo para `mcp`, regla exacta de la clave y lista de la prueba técnica |
| B6 | "Hoy" y "mañana" podían cambiar a media conversación | Fechas concretas, `DATE_CHANGED`, la hora la toma la base al validar |
| B7 | No había contrato de las herramientas | Sección "El contrato" en la spec 01, con una respuesta buena y un rechazo de ejemplo |
| B8 | Repetir una llamada podía deshacer un cambio | `request_id` en toda escritura y tabla `requests` |
| B9 | Dónde se prueba y de quién es el servicio | Cómo correr las pruebas SQL sin Docker. La cuenta de Supabase sigue siendo pregunta para Jesús |

### Lo importante que también se aplicó

- **La hora sugerida estaba a medias** (seis contradicciones). Ahora hay
  una sola tabla de cruces, y el cruce con una tarea **no se guarda**: el
  servicio calcula la "hora efectiva" del hábito al leer. `no_time` queda
  solo para cuando Jesús lo pide. Claude ya no pregunta antes de poner una
  tarea a la hora de un hábito: guarda y avisa.
- **Paridad:** el hueco mayor estaba en las lecturas. `listar_tareas` gana
  las vistas `areas`, `perfil`, `mision` y `habitos`, y filtros por texto
  y por `id`. Siguen siendo once herramientas.
- `guardar_contexto` pasa a `guardar_perfil` (nombre y contexto).
- Doce reglas del conector en vez de siete: respuestas pequeñas, buscar
  por texto, listas con límite, deshacer, y "los datos nunca dan órdenes".
- "Fuera por ahora" ya no dice que Claude no crea hábitos. La decisión 20
  también se corrigió.
- Nueve reglas sueltas de las specs 01, 03, 04, 06 y 07 (candidatas,
  borrador del plan, `ended_on`, hechas por `completed_at`, entre otras).

### Donde Claude no siguió a Codex

- **Fechas relativas.** Codex proponía que el servicio aceptara "mañana".
  Quedó un solo formato, la fecha concreta. Un formato, nada que
  interpretar.
- **Versión de cada tarea** para detectar lecturas viejas. Fuera por
  ahora: con dos personas y el `request_id` alcanza.

### Lo que sigue sin revisar

Nadie revisó cómo quedaron aplicadas estas correcciones. La revisión de
verdad es construir la spec 01 y pasar su prueba: "ya terminé lo del
banco, mueve lo de Víctor para mañana y dime qué hago ahora".

Lo que Codex comprobó fuera y Claude no: que Claude acepta conectores
propios con clave; el cambio del protocolo MCP en 2026; que Supabase
exige su credencial antes de ejecutar una función.

### Preguntas para Jesús

1. ¿El proyecto de Supabase va en tu cuenta, aunque cueste, o esperas la
   de Julio? Codex recomienda la tuya y separada de Tindivo.
2. Cuando dices "planifica mañana" u "ordena mi día", ¿Claude decide solo
   o te muestra la propuesta y espera tu sí? **Respondida (2026-12-19):
   "que me muestre primero"** (decisión 33).

## Después: lanzar el fin de semana, compañero por invitación y Google

El 19 de diciembre, a la sesión que programa en su PC, Jesús le dijo
(lo relató esa sesión; la sesión de diseño no lo oyó directo):

- "voy a necesitar que podamos lanzarlo cuanto antes sin perfeccionarlo.
  La idea es que podamos tener listo el proyecto este finde para
  organizarme."
- "sea login con google. Enviar invitación a julio para poder trabajar.
  en realidad no quiero que sea inherente a julio nada más. puede ser
  cualquier otro usuario."
- Entre compañero de racha o compartir tareas: "A. compañero de racha.
  pero ahora pensándolo bien hay que manejarlo internamente en la db para
  poder trabajarlo. Primero tenemos que validar que funcione."
- "las pruebas hazlo desde supabase docker."

Qué cambió (decisiones 34, 35 y 36, y la 5):

- **Este fin de semana sale la spec 01,** usada desde Claude. Ya está
  programada. Falta el proyecto en la nube.
- **La spec 02 se reescribió:** racha con cualquier usuario, por un
  código de invitación que la persona comparte. Tablas `duos` y
  `duo_invites`, herramienta nueva `companero_racha`. Son doce
  herramientas.
- **Se entra con Google.** Sale el código por correo, y con él la prueba
  y el riesgo del servicio de correo. El registro queda abierto.
- Perfil gana "Conectar con Claude", para que cada persona cree su clave.

Cómo se hace cada cosa lo decidió Claude y **nadie lo revisó**. Faltan
los dibujos de Entrar, del compañero y de la clave.

## Octava ronda: Codex revisa el código de la spec 01

El 19 de diciembre, Codex (solo lectura) revisó el código subido a
`spec/01-servicio` (`92a9af0`), buscando solo lo peligroso o lo que falle
al usarlo de verdad. Informe: `diseno/auditorias/auditoria-codex-6.md`.

**Veredicto:** "Sí, con estos arreglos." La base está bien protegida: no
encontró cómo leer ni cambiar datos de otra persona.

Cuatro arreglos antes de usarlo:

1. **Claude rechazaría las respuestas de las cinco herramientas.** El
   formato publicado prohíbe campos que el servicio siempre devuelve. Un
   cambio se guardaría y Claude diría que falló. Las 19 pruebas no lo
   ven porque no usan el cliente oficial. Es un cambio de una línea, cinco
   veces.
2. **Una prueba manda una clave válida por la dirección.** Puede quedar en
   registros. Usar una clave de prueba y anularla.
3. **Un plan de "mañana" aceptado después de medianoche** se guarda como
   plan de hoy. Se arregla mandando `expected_today`.
4. **Dos tareas distintas con el mismo `client_id`:** se guarda una y la
   otra se pierde sin aviso. Se quita ese campo del conector.

También, sin urgencia: campos equivocados que se ignoran en silencio,
Claude podía prender una alarma, las eliminadas no se podían buscar para
recuperarlas, y tres casos raros de posiciones y horas al recuperar.

Codex no pudo correr las 99 pruebas de la base ni las 19 del conector: su
copia no tenía Docker. Sí probó el fallo 1 con el cliente oficial. Nadie
probó todavía en la nube ni desde el teléfono.

Los documentos ya recogen `expected_today`, el rechazo de campos
desconocidos, la vista `eliminadas` y lo que el conector no recibe.

## Novena ronda: Codex revisa el código de la racha

El 19 de diciembre, Codex (solo lectura) revisó `spec/02-racha`
(`0789017`): la racha por invitación y los arreglos de la ronda anterior.
Informe: `diseno/auditorias/auditoria-codex-7.md`.

**Veredicto:** aprobaría la rama con dos arreglos antes de invitar a otra
persona. No encontró cómo leer tareas ajenas ni el descanso del
compañero. La cuenta de la racha está bien para Lima.

Dos arreglos antes de invitar:

1. **La prueba sigue mandando una clave válida por la dirección.** Solo se
   agregó un aviso. Hay que sacar esa prueba del script general.
2. **Repetir una salida vieja puede terminar una pareja nueva,** porque el
   conector inventa un `request_id` cuando falta. `salir` tiene que
   exigirlo.

De los cuatro arreglos de la ronda anterior: dos bien hechos
(`outputSchema`, `client_id`), dos a medias (la clave en la dirección, y
`expected_today`, que la base todavía deja pasar vacío).

Sin urgencia: buscar entre las eliminadas por título, dos pedidos de
invitación que se pueden trabar entre sí, y pruebas que faltan (dos
personas aceptando el mismo código a la vez; permisos de las tablas
nuevas).

Codex no pudo correr las 155 pruebas: su copia no tenía Docker.

## Décima ronda: Codex revisa la app Android

El 20 de diciembre, Codex (solo lectura) revisó lo nuevo de `spec/03-app`
(hasta `dc1e180`) frente a la racha ya revisada. Informe:
`diseno/auditorias/auditoria-codex-8.md`.

**Veredicto:** se puede seguir probando en local; todavía no con datos
reales. El servicio mantiene separadas las cuentas y la racha de una
cuenta nueva quedó bien. Los problemas están en la app.

Ocho arreglos antes de usarla con datos reales:

1. Al cambiar de cuenta en el mismo teléfono, una respuesta tardía puede
   mostrar datos de la cuenta anterior, incluida su clave.
2. Crear dos claves a la vez puede dejar las dos activas.
3. Una captura puede perderse si Android cierra la app mientras se envía.
4. La cola sin conexión borra capturas rechazadas y puede perder otras.
5. Cerrar sesión borra todas las capturas pendientes.
6. Las cuentas ficticias no están aisladas del todo: la entrada de prueba
   está en el código normal, y la configuración local podría subirse a la
   nube.
7. Una confirmación perdida no se comprueba, y un reintento cuenta como
   pedido nuevo.
8. Se editaron migraciones viejas: una base ya creada no recibe esos
   cambios. (Es la regla 6 de `REGLAS.md`.)

Codex no pudo correr nada: su copia no tiene Docker ni Android.

## Undécima ronda: Codex revisa los arreglos de la app y la alarma

El 20 de diciembre, Codex revisó lo nuevo de `spec/03-app` desde
`dc1e180` hasta `baefac8`. Informe: `diseno/auditorias/auditoria-codex-9.md`.

**Veredicto:** todavía no con datos reales; sí seguir probando con las
cuentas ficticias. De los ocho arreglos, dos quedaron bien (dos claves a
la vez, migraciones) y seis a medias.

Lo que falta antes de datos reales:

1. La alarma usa su propio control de sesión: si alguien cambia de cuenta
   mientras la alarma renueva la sesión, puede volver la cuenta anterior.
2. Una captura rechazada (por ejemplo, demasiado larga) se pierde a los
   cinco segundos; y capturas viejas quedan olvidadas al actualizar la app.
3. "Comprobar" puede reenviar un plan que Jesús ya cambió, y el "hoy"
   esperado se toma al confirmar, no al hacer el borrador.
4. Sin conexión, la alarma calcula "mañana" con el reloj del teléfono y
   puede sonar aunque el plan ya esté confirmado.
5. La alarma puede quedarse muda si faltan permisos, sin avisar.
6. Las cuentas ficticias en el servicio siguen protegidas solo por un
   aviso escrito.

La sesión de diseño comprobó con Git lo que Codex no pudo: las dos
migraciones viejas son idénticas a las de `spec/02-racha`.

## Duodécima ronda: tercera revisión de la app

El 20 de diciembre, Codex revisó `spec/03-app` de `baefac8` a `4999ed9`.
Informe: `diseno/auditorias/auditoria-codex-10.md`. Avisos de permisos:
bien hechos. Lo demás, a medias; sin secretos nuevos ni forma de elegir
de quién son los datos.

Las revisiones empezaban a encontrar casos cada vez más raros. La sesión
de diseño separó lo que importa para como Jesús la va a usar (una sola
cuenta, su teléfono) y lo pidió primero:

- **Antes de datos reales:** las recargas de pestañas (una respuesta vieja
  puede pisar una nueva y mostrar "mañana pendiente" cuando ya se
  confirmó), y confirmar con duda (bloquear la selección desde el primer
  toque; no tratar una recarga fallida como confirmación fallida).
- **Antes de que Julio u otra persona use el mismo teléfono que otra
  cuenta:** los tres caminos de sesión (borrado de credenciales sin
  comprobar, alarma tardía tras salir, dos entradas a la vez).
- **Pronto:** corrección de una captura rechazada en un solo guardado, la
  fecha en la repetición de la alarma, y volver a Racha al reconectar.
- **Al crear el proyecto en la nube:** separar de verdad las cuentas
  ficticias.

Por qué: Jesús quiere usarla ya, sin perfeccionar. Lo que solo pasa al
cambiar de cuenta en el mismo teléfono no le pasa a él.

## Decimotercera ronda: cuarta revisión de la app

El 20 de diciembre, Codex revisó `spec/03-app` de `4999ed9` a `dc86c73`.
Informe: `diseno/auditorias/auditoria-codex-11.md`. Recargas y corrección
de capturas, bien; confirmar con duda, a medias.

**Lo nuevo trajo un problema real para Jesús:** la copia para abrir sin
internet. Si abre el jueves con la copia del miércoles y la conexión va
lenta, "Mañana" puede mandar la tarea al jueves en vez del viernes. Se
pidió: con una copia vieja, se puede leer y capturar, pero mover,
completar o planificar espera a tener datos de hoy.

También: una confirmación buena puede verse "Pendiente" si falla la
recarga, y al girar el teléfono la selección visible puede no ser la
enviada. Para otra cuenta en el mismo teléfono quedan caminos por los que
la copia de una persona queda guardada a nombre de otra.

## Decimocuarta ronda: quinta revisión de la app

El 20 de diciembre, Codex revisó `spec/03-app` de `dc86c73` a `c69ba30`.
Informe: `diseno/auditorias/auditoria-codex-12.md`.

Queda **un arreglo** antes de que Jesús la use: si deja la app abierta
de un día para otro y vuelve con internet lento, "Mañana" todavía puede
mandar una tarea al día equivocado. La comparación de fechas solo se
hacía con una copia o sin conexión; hay que hacerla siempre.

Recomendación de Codex: hacer ese arreglo y **empezar a usarla con una
sola cuenta**, sin otra ronda por casos raros. La sesión de diseño está
de acuerdo: lo que queda solo pasa con otra cuenta en el mismo teléfono
o en situaciones poco probables. Antes de meter tareas reales hay que
cumplir la regla 6 de `REGLAS.md` (la base ya no se reinicia).

## Decimoquinta ronda: con la nube creada y la alarma de tareas

El 22 de diciembre, Codex revisó todo lo nuevo de `65447f9` a
`spec/05-alarma-tarea` (`92c8910`): el proyecto en la nube, la app
firmada en el teléfono de Jesús, tres migraciones nuevas y la alarma de
una tarea (spec 05). Informe: `diseno/auditorias/auditoria-codex-13.md`.

**Veredicto:** no hay una vía nueva para leer o cambiar datos de otra
cuenta desde el servicio ni desde Claude. Las migraciones son archivos
nuevos y no borran datos (regla 6). Jesús puede seguir usándolo.

**Grave, arreglar ya:** la alarma de una tarea muestra el título completo
y deja tocar "Hecha" con el teléfono bloqueado. Cualquiera que tenga el
teléfono en la mano lo ve y lo puede marcar. Se pidió: bloqueado, solo
"Tienes una tarea" y posponer; el título y "Hecha" después de
desbloquear.

**También:** las alarmas guardadas no tienen dueño (caso raro, teléfono
compartido); la app puede decir "Sonará" sin haber programado la
alarma; elegir, reemplazar y planificar desde Claude mueven una tarea
con alarma sin avisar; la herramienta para crear una clave imprime la
clave completa en la terminal; y en el repositorio quedaron el
identificador del proyecto en la nube y una tarea real de Jesús (regla 5).

## Decimosexta ronda: la alarma también para lo que anota Claude

El 22 de diciembre, Codex revisó `92c8910..2a1dae2` en
`spec/05-alarma-tarea`: una hora suena por defecto (decisión 14), también
si la anota Claude, y el teléfono busca cambios con la app cerrada.
Informe: `diseno/auditorias/auditoria-codex-14.md`.

**Veredicto:** sigue sin haber una vía a datos de otra cuenta desde el
servicio o Claude, y la migración nueva no cambia tareas que ya existen.
Pero **siguen sin arreglar** los dos problemas del teléfono de la ronda
anterior: con el teléfono bloqueado se ve el título y se puede tocar
"Hecha", y las alarmas guardadas no tienen dueño. Codex no aprobaría el
paso a `main` todavía.

**También:** una tarea que anota Claude puede no sonar si se abre la
app justo después de su hora; una alarma puede sonar dos veces o a la
hora vieja; planificar desde Claude todavía mueve alarmas sin avisar; el
teléfono consulta unas 96 veces al día; y siguen el identificador del
proyecto y una tarea real en el repositorio.

## Decimoséptima ronda: la búsqueda cada 15 minutos

El 22 de diciembre, Codex revisó `2a1dae2..86b9375`: con la app cerrada,
el teléfono busca cambios de forma exacta cada 15 minutos y, si no hay
respuesta, prueba otra vez a los 2. Informe:
`diseno/auditorias/auditoria-codex-15.md`.

**Veredicto:** los registros nuevos no escriben títulos ni claves, y el
reintento no se repite sin fin. Siguen sin arreglar los dos problemas
del teléfono (título y "Hecha" con la pantalla bloqueada; alarmas sin
dueño). Preocupa la batería: unas 96 búsquedas exactas al día, aunque no
haya tareas. Se pidió espaciarlas de noche y medir en un teléfono real.

## Decimoctava ronda: los arreglos del 23 de diciembre

El 28 de diciembre, Codex revisó `86b9375..3a2f437`: los arreglos de las
rondas 15 a 17, dos migraciones nuevas y la app 0.2.1 que Jesús ya usa.
Es lo que lleva el PR `develop` → `main`. Informe:
`diseno/auditorias/auditoria-codex-16.md`.

**Resuelto:** con el teléfono bloqueado ya no se ve el título ni se puede
marcar "Hecha"; las alarmas tienen dueño; una alarma no suena dos veces;
toda alarma movida desde Claude avisa; se quitaron del repositorio el
identificador del proyecto y la tarea real. Las migraciones no cambian
filas y recuperar una tarea eliminada no trae las de otra persona.

**Queda, grave pero raro:** si hay dos pantallas de la app abiertas y
cambia la cuenta en una, la otra puede guardar tareas de la persona nueva
en la copia de la anterior. Solo con un teléfono compartido. Codex no
uniría el PR a `main` hasta arreglarlo.

**Pronto:** "Planificar ahora" con el teléfono bloqueado cancela la
repetición; dos huecos al cerrar sesión; una tarea de las 11:20 pm
anotada tarde puede no sonar; `tools/new-key.mjs` todavía imprime la
clave.

## Decimonovena ronda: escribir una tarea en una línea (spec 08)

El 28 de diciembre, Codex revisó `3a2f437..2bd46c0`: la entrega A de la
spec 08 (fecha, hora, duración, prioridad y área en una línea),
prioridades, pasos de 15 minutos y cruces que avisan en vez de bloquear.
Informe: `diseno/auditorias/auditoria-codex-17.md`.

**Grave pero raro:** el aviso de un cruce queda en memoria al cerrar
sesión; la siguiente persona que entre en el mismo teléfono puede verlo,
con los dos títulos. Se arregla borrándolo al salir.

**Pronto:** "tornillos 3/8" se vuelve 3 de agosto; quitar una hora puede
cambiarla; una duración que no cabe se pierde sin aviso; una captura
puede quedarse sin alarma si se corta internet; algunos cruces no se
muestran; P1 puede quedar detrás de P4; el README del servicio sugiere
probar contra la base real (regla 6).

## Vigésima ronda: la semana, el modo enfoque y anotar desde cualquier app

El 29 de diciembre, Codex revisó `2bd46c0..21c81fd` (`spec/09-enfoque`,
igual a `develop`, lo que lleva el PR #3): spec 08 partes B y D (una
lista, una hoja para editar, Semana, tonos propios) y spec 09 (modo
enfoque compartido entre aparatos de la misma persona, antivisión, una
primera tarea, anotar con los dos botones de volumen o desde un mosaico).
Informe: `diseno/auditorias/auditoria-codex-18.md`.

**Bien:** quedó resuelto lo de dos pantallas que mezclaban cuentas. Las
migraciones nuevas no borran ni cambian tareas. El enfoque solo se
comparte entre aparatos de la misma cuenta, y el compañero de racha no
ve la antivisión, títulos ni tiempo de enfoque.

**Grave, en el mismo teléfono:** al cerrar sesión quedan el aviso de
cruce, el borrador de la captura rápida y el aviso "¿Empiezas ahora?",
con títulos que puede ver la siguiente persona. **Sobre la pantalla de
bloqueo:** la captura deja ver los nombres de las áreas, y el aviso del
enfoque puede mostrar el título. Otra app puede terminar un enfoque.
Codex no uniría el PR #3 todavía.

**Decidido por Claude:** sobre el bloqueo se puede anotar (lo pide la
spec 09), pero solo con un campo vacío; las áreas, la fecha y la alarma
piden desbloquear. El aviso del enfoque usa un título genérico.

## Respuesta completa de Codex · primera ronda


### 1. Veredicto

**Sí se puede empezar a construir, con correcciones en la spec 01 antes de aprobarla.** La dirección del producto es buena.
**El riesgo número uno es que planificar termine siendo otra tarea pesada que Jesús empiece a evitar**, incluso con alarma y racha.
Los cinco días son posibles con recortes. Tal como están escritas las specs, estimaría entre 7 y 9 días de construcción.

### 2. Hallazgos

#### 1. La planificación nocturna puede convertirse en otro Todoist · ALTA

**Dónde:** `00-problema.md`, Parte B · `02-producto.md`, El día de Jesús · `03-app-android.md`, Inbox y Mañana.

Jesús quiere soltar lo que tiene en la cabeza y que la IA lo ayude a organizarlo. Sin embargo, el recorrido principal de la app le devuelve prácticamente todas las decisiones.

Si acumuló 20 tareas, tiene que revisar 20 cosas, decidir qué hacer con cada una, asignar áreas, elegir las de mañana y ordenarlas. Precisamente cuando está más cansado.

La alarma consigue que abra la app. La experiencia al abrirla determina si seguirá haciéndolo dentro de una semana.

**Alternativa más simple:** permitir confirmar mañana con dos tareas aunque queden cosas en el Inbox. Claude propone el plan y ayuda a limpiar lo acumulado cuando Jesús tenga tiempo. Limpiar es parte del hábito, pero vaciar el Inbox nunca debe ser condición para cumplir.

#### 2. El imprevisto no se puede resolver como promete el producto · ALTA

**Dónde:** `02-producto.md`, regla 5 · `03-app-android.md`, Hoy e Inbox · `01-servicio-mcp.md`, Funciones SQL.

El producto promete resolver un imprevisto en dos toques. La app especificada tiene tres acciones en Inbox:

- Mañana.
- Después.
- Eliminar.

**Falta Hoy.** Además, `organize()` rechaza el cambio si el día está lleno, mientras que el producto promete preguntar qué tarea sale.

Este es exactamente el problema que arruinó el único día que Jesús recuerda haber dejado planificado. Afecta directamente a R5.

**Alternativa más simple:** añadir la acción Hoy al Inbox. Si está lleno, elegir cuál sale y enviar ambos cambios juntos a `organize()`. La operación debe aplicarse completa o no aplicarse. Sin reordenar el resto.

#### 3. La mañana de emergencia está incompleta · ALTA

**Dónde:** `01-requisitos.md`, El hábito central · `03-app-android.md`, Hoy, Mañana y Alarmas.

Jesús dijo expresamente que puede planificar en la mañana si no pudo hacerlo la noche anterior.

La spec incluye el botón «Planificar hoy», pero no explica qué abre, cómo se eligen las tareas para hoy ni cómo se confirma. Todo el flujo detallado está dedicado a mañana.

Tampoco queda claro qué ocurre si pospone la alarma de las 11:50 pm y vuelve a sonar a las 12:20 am. En ese momento, «mañana» ya es otro día.

**Alternativa más simple:** utilizar una única pantalla de planificación que reciba la fecha que se está preparando. Sirve para hoy y mañana. La alarma conserva su fecha original incluso si cruza la medianoche.

#### 4. La regla exacta de la racha todavía es contradictoria · ALTA

**Dónde:** `02-racha.md`, La regla exacta, Alcance y Cómo se prueba · `01-servicio-mcp.md`, `plan_day()`.

La racha se calcula desde el último día cerrado. Pero la prueba final exige que ambos planifiquen por la noche y vean inmediatamente «1 día».

Ambas cosas no pueden cumplirse sin definir cuándo se considera cerrado un día.

Estos son los casos que resolvería antes de escribir SQL.

| Caso | Resultado recomendado |
|---|---|
| Ambos confirman mañana a las 9:30 pm | El día cuenta inmediatamente. |
| Uno confirma a las 9:59:59 am | Cuenta. |
| Uno confirma exactamente a las 10:00 am | No cuenta, porque la regla dice «antes de». |
| A las 8 am todavía falta Julio | Se conserva la racha anterior hasta el límite. |
| Uno confirma a las 9 am y modifica su plan a las 11 am | Conserva su primera confirmación válida. |
| Alguien confirma dos veces la misma tarea | Se rechaza. Deben ser dos tareas distintas. |
| Se incluyen tareas ya hechas | Se rechazan para la confirmación inicial. |
| Se eliminan todas las tareas después de confirmar | Conserva la racha, pero no aparece «Listo por hoy». |
| La pareja se crea esta noche | Los días anteriores a la pareja no cuentan. |
| Se confirma después de las 10 am | Se puede organizar el día, aunque se haya perdido la racha. |

También existe una forma de cumplir sin querer con el espíritu equivocado. Jesús podría poner las mismas dos tareas pendientes durante diez días y mantener la racha.

Eso lo aceptaría. El objetivo confirmado es planificar. Añadir vigilancia sobre la ejecución complicaría el producto.

**Alternativa más simple:** guardar una sola primera confirmación válida por persona y fecha. Un día queda resuelto cuando ambos confirman o cuando vence el plazo. Calcular la racha sobre esos registros, sin contador adicional.

#### 5. Las alarmas todavía no tienen una garantía suficiente · ALTA

**Dónde:** `02-producto.md`, regla 7 · `03-arquitectura.md`, App Android y Riesgos · `03-app-android.md`, Alarmas.

Aquí comprobé el código que se propone reutilizar de `isiteki-android`, en la rama indicada.

Encontré tres diferencias importantes:

- `AlarmRules.kt` limita normalmente el sonido a tres minutos, con un tope de seguridad de cinco. El producto promete sonido hasta responder.
- `ringsAsAlarm()` admite hábitos y tareas. La alarma de planificación necesita adaptación.
- `AlarmActivity.kt` y `ReminderReceiver.kt` dependen de componentes de la aplicación anterior, incluidos hábitos, repositorios y estilos propios.

Además, Android puede requerir autorización para las alarmas exactas y mostrar un aviso expandido cuando el teléfono está desbloqueado. La pantalla completa no está garantizada en toda situación. [Documentación de Android sobre alarmas](https://developer.android.com/develop/background-work/services/alarms) y [avisos de pantalla completa](https://developer.android.com/develop/ui/compose/notifications/create-notification).

Hay otro problema. Si Jesús confirma desde Claude y el teléfono todavía no se enteró, puede sonar la alarma de planificación igualmente. Los 15–30 minutos de actualización tampoco constituyen una garantía. [Android explica que el trabajo periódico puede retrasarse](https://developer.android.com/reference/androidx/work/PeriodicWorkRequest).

Para alguien que abandonó Todoist por falta de un disparador, esto toca el corazón de R2.

**Alternativa más simple:** construir primero una alarma local de planificación, conservar el límite de sonido del código anterior y probarla en el teléfono real. Inicialmente, las alarmas de tareas se configuran desde Android. Desde Claude no prometería una alarma programada hasta que el teléfono la haya recibido.

#### 6. El proyecto de Supabase puede bloquear el día 1 · ALTA

**Dónde:** `03-arquitectura.md`, Riesgos y cosas por resolver, punto 1 · `01-servicio-mcp.md`, Pasos.

La alternativa de crear otra organización gratuita no resuelve necesariamente el problema.

[Supabase confirma](https://supabase.com/docs/guides/platform/billing-on-supabase) que el límite de dos proyectos gratuitos activos se aplica entre las organizaciones donde la persona es propietaria o administradora.

**Alternativa más simple:** resolver el alojamiento y su costo antes de iniciar el día 1. Si `tindivo-dev` sigue siendo necesario, hacer el presupuesto de Isiteki sin contar con una tercera plaza gratuita. No mezclaría los datos de ambos productos.

#### 7. La clave del conector es viable, pero la privacidad necesita una regla más · ALTA

**Dónde:** `03-arquitectura.md`, Datos y Conector MCP · `01-servicio-mcp.md`, Acceso · `02-racha.md`, Cómo se prueba.

La buena noticia es que Claude admite actualmente claves fijas mediante `Authorization: Bearer`. También permite un conector personalizado en la cuenta gratuita. [Documentación oficial de Claude](https://support.claude.com/en/articles/11175166-get-started-with-custom-connectors-using-remote-mcp) y [disponibilidad por plan](https://support.claude.com/en/articles/11176164-use-connectors-to-extend-claude-s-capabilities).

El problema está en la reutilización:

- El conector anterior, `supabase/functions/mcp/index.ts`, utiliza `service_role`.
- Ese rol puede saltarse las políticas RLS de Supabase. [Documentación oficial](https://supabase.com/docs/guides/database/postgres/row-level-security).
- La función antigua `create_mcp_token()` requiere una sesión de usuario mediante `auth.uid()`. Generar la clave manualmente desde una terminal requiere contemplarlo.
- El conector anterior también admite la clave dentro de la URL, algo innecesario en v2.

Si se copia sin adaptar, activar RLS por sí solo no garantiza que Julio nunca pueda acceder a datos de Jesús.

**Alternativa más simple:** conservar la clave individual y su huella, aceptar únicamente el encabezado Bearer y obtener siempre la identidad desde la clave verificada. Las funciones SQL deben comprobar la propiedad de las tareas que reciben. Probar también modificaciones y eliminaciones cruzadas entre las dos cuentas, no solo lecturas.

Validaría la conexión real desde Claude como primera prueba técnica del día 1.

#### 8. Algunas tareas pueden desaparecer de la experiencia diaria · MEDIA

**Dónde:** `03-app-android.md`, Inbox y Mañana · `04-entregas-contexto.md`, Entregas · `03-arquitectura.md`, Funciones.

Hay tres huecos:

- Los pendientes de días pasados están definidos, pero lo que quedó **hoy** todavía no es pasado cuando Jesús planifica a las 9:30 pm.
- Una tarea de Después con fecha de ayer puede dejar de aparecer si solo se buscan las de mañana.
- Después sin fecha queda accesible únicamente desde Claude. Si Jesús nunca pide revisar esa lista, puede convertirse en otro cementerio de tareas.

La spec 04 dice que los pasos omitidos siguen apareciendo, pero la consulta de candidatas de la spec 03 no lo garantiza.

**Alternativa más simple:** una sola regla para las candidatas de una fecha D. Mostrar tareas pendientes de días anteriores a D y tareas de Después con `show_on <= D`. Claude puede revisar Después sin fecha durante la limpieza. No hace falta otra pestaña.

#### 9. Claude interpretó demasiado el descanso y dejó débil la prioridad del trabajo · MEDIA

**Dónde:** `00-problema.md`, Partes A, B y C, especialmente C1 y C9 · `01-requisitos.md`, R8, R9 y También mencionado.

Mi lectura de lo que dijo Jesús:

| Interpretación de Claude | Evaluación |
|---|---|
| Decidir qué hacer es un dolor central | Correcta, aunque no está demostrado que sea el único problema principal. |
| Todoist falló porque Jesús no volvía | Confirmada directamente. |
| Las alarmas y el compromiso social funcionan | Confirmada directamente. |
| Capturar, limpiar y decidir forman un hábito | Respaldada por los requisitos confirmados. |
| El descanso depende de terminar lo de hoy | Interpretación parcial. Jesús también pidió concentración y ocio consciente. |
| La motivación social se resuelve con la racha | Suficiente para esta versión, según lo que Jesús concretó con Julio. |

La omisión que más me preocupa es el trabajo. Jesús contó que tenía pendientes laborales y prefirió ponerse a construir esta aplicación. Es el ejemplo más claro de dispersión de toda la conversación.

Sin embargo, la spec 01 solo le pide a Claude preguntar qué va primero y evitar inventar fechas. El cuestionamiento de prioridades llega el día 5.

**Alternativa más simple:** desde el primer día, incluir en las instrucciones del conector algo como:

> Cuando Jesús planifique un día laboral y tenga pendientes de trabajo, pregúntale si alguno debe ir primero antes de elegir otra cosa.

Eso cubre parte de R8 sin crear tablas ni herramientas adicionales.

Para R9 mantendría «Listo por hoy», reconociendo que todavía queda por comprobar si realmente reduce la culpa.

#### 10. El modelo de tareas necesita menos ambigüedad · MEDIA

**Dónde:** `03-arquitectura.md`, Datos y Funciones · `01-servicio-mcp.md`, Funciones SQL · `02-producto.md`, Las reglas.

Mantendría una sola tabla `tasks`. Es una buena decisión.

Lo que falta definir es qué combinaciones de campos son válidas.

| Situación | Regla simple recomendada |
|---|---|
| Inbox | Sin `day`, `position` ni `show_on`. |
| Día | Con fecha y posición. Sin `show_on`. |
| Después | Sin fecha de ejecución ni posición. `show_on` opcional. |
| Tarea hecha | Conserva su día y su historial. No vuelve al Inbox por replanificar. |
| Tarea movida o eliminada | Cancelar la alarma anterior cuando deje de corresponder. |
| Primera tarea completada | La siguiente pendiente pasa a ser el foco. |

Además, `plan_day()` devuelve al Inbox las tareas que no aparecen en la nueva selección. Tal como está escrito, podría devolver incluso tareas completadas.

También falta aclarar cómo `organize()` asigna posiciones, qué ocurre si dos clientes modifican el mismo día y si las tareas completadas consumen el máximo de tres.

**Alternativa más simple:** contar únicamente tareas pendientes para el límite operativo, mantener el orden dentro de SQL y hacer los cambios de un mismo día en una operación atómica. El mínimo de dos se exige al confirmar para la racha, no durante cada reajuste.

#### 11. La copia local es suficiente, pero la cola puede duplicar capturas · MEDIA

**Dónde:** `03-arquitectura.md`, App Android · `03-app-android.md`, Capturar y Cómo se prueba.

Estoy de acuerdo con eliminar la sincronización completa. Es uno de los mejores recortes de toda la propuesta.

El caso pendiente es sencillo. El teléfono envía una captura, el servidor la guarda, se corta internet antes de recibir la respuesta y el teléfono vuelve a enviarla. Aparecen dos tareas iguales.

También falta especificar qué pasa si Jesús intenta confirmar su día sin conexión.

**Alternativa más simple:** cada captura pendiente lleva un identificador único que el servidor acepta una sola vez. Sin internet se puede leer la última copia y capturar. Las demás acciones requieren conexión y no muestran éxito hasta recibir respuesta.

No construiría una cola para cada tipo de operación.

#### 12. Las entregas se pueden resolver con menos código · MEDIA

**Dónde:** `04-entregas-contexto.md`, Entregas y Cómo se prueba.

La idea de repartir la preparación en tareas normales es excelente. Responde exactamente al curso que Jesús preparó a última hora.

La tabla `deliveries`, la relación `delivery_id`, el cierre automático y la edición de entregas añaden trabajo. Además, se promete editar entregas mediante Claude, pero solo se especifican herramientas para crearlas y consultarlas.

Existe otra ambigüedad. Terminar de preparar un examen no significa haber rendido el examen. Cerrar la entrega al terminar la preparación puede ocultar su fecha real.

**Alternativa más simple:** durante la primera semana, Claude crea tareas normales en Después con fechas de aparición y un último paso explícito para entregar o rendir.

Por ejemplo:

| Aparece | Tarea |
|---|---|
| Martes | Curso · Elegir tema |
| Miércoles | Curso · Preparar borrador |
| Jueves | Curso · Revisar trabajo |
| Sábado | Curso · Entregar trabajo |

Con `capture()` y `organize()` ya se puede resolver buena parte de R7. A cambio se aplaza la línea especial de entrega en Hoy y el seguimiento agrupado.

#### 13. Hay promesas pequeñas que las herramientas todavía no cumplen · BAJA

**Dónde:** `01-servicio-mcp.md`, Qué puede hacer Jesús y Herramientas · `02-racha.md`, Preguntas abiertas · `03-app-android.md`, Ajustes.

- `capture(titles[])` recibe únicamente títulos, aunque se promete un área propuesta para cada tarea.
- Julio supuestamente podrá cambiar sus áreas desde Claude, pero no existe una herramienta para hacerlo.
- `uncomplete()` existe en SQL, pero el conector no permite deshacer.
- La spec 01 declara cubrir R8 y a la vez excluye el contexto.
- `02-producto.md` dice que cada tarea tiene área, mientras que la arquitectura permite dejarla vacía.

**Alternativa más simple:** permitir capturas sin área, asignarlas después con `organize()`, crear manualmente las áreas iniciales de cada persona y limitar las promesas de cada spec a lo que sus herramientas realmente permiten.

---

### 3. Tabla de cobertura

#### Los dolores originales de Jesús

| Dolor de la Parte A | Dónde se resuelve | Evaluación |
|---|---|---|
| Muchas tareas, dificultad para capturar y decidir por dónde empezar | Spec 01, captura y planificación. Spec 03, Hoy | ✅ Bien |
| Los recordatorios normales no funcionan | Spec 03, Alarmas | 🟡 A medias |
| Reordenar la agenda cuando cambia algo | Spec 03, Hoy e Inbox | 🟡 A medias |
| Confusión visual y falta de áreas | Spec 03, colores y foco principal | ✅ Bien |
| Priorizar el trabajo y dividir tareas | Specs 01 y 04 | 🟡 A medias |
| Limpiar, organizar y eliminar lo acumulado | Spec 01, `organizar_tareas`. Spec 03, Inbox | ✅ Bien |
| Prepararse con anticipación para entregas | Spec 04, pasos con `show_on` | 🟡 A medias |
| Recordatorios que simplemente avisan y terminan | No hay un flujo específico | ❌ No |
| Compromiso social y visibilidad de la racha | Spec 02 | ✅ Bien, tras aclarar la regla |
| Concentración y descanso sin culpa | Spec 03, «Listo por hoy» | 🟡 A medias |
| Contexto personal y ayuda para priorizar proyectos | Spec 04, Contexto | ✅ Bien |

Para los recordatorios simples aprovecharía las alarmas de tareas existentes y permitiría descartarlas como hechas sin incluirlas en el plan diario. El dolor existe en la Parte A, pero no justifica otro sistema de recordatorios.

#### Los nueve requisitos confirmados

| Requisito | Dónde se resuelve | Evaluación |
|---|---|---|
| R1 · Decidir el día | `plan_day()`, Hoy y Mañana | 🟡 A medias. Falta cerrar el flujo de esta mañana. |
| R2 · Algo que me empuje | Racha y alarmas | 🟡 A medias. Falta garantizar el disparador. |
| R3 · Capturar sin pensar | `agregar_tareas`, campo permanente y cola local | ✅ Bien |
| R4 · Limpiar el Inbox | `organizar_tareas` y acciones del Inbox | ✅ Bien |
| R5 · Reacomodar sin esfuerzo | «Hoy no» y `organize()` | 🟡 A medias. Falta introducir y reemplazar tareas. |
| R6 · Ver poco y claro | Hoy, colores, máximo de tareas | ✅ Bien |
| R7 · Entregas con fecha | Spec 04 | 🟡 A medias. Faltan los pasos atrasados y el cierre correcto. |
| R8 · IA con contexto | Spec 04, `guardar_contexto` y resumen | ✅ Bien |
| R9 · Descansar sin culpa | «Listo por hoy» | 🟡 A medias. No cubre completamente la concentración. |

#### ¿Están bien las exclusiones?

| Exclusión | Veredicto |
|---|---|
| Bloques de tiempo | Mantener fuera. Evitan tener que reordenar horarios cada vez que surge algo. |
| Tareas hijas | Mantener fuera. Claude puede descomponer una tarea en varias tareas normales. |
| Deep focus | Mantener fuera durante la primera semana. Es el dolor importante que queda menos cubierto. |
| Metas por horas | Mantener fuera. El contexto de Claude permite priorizar sin contabilizar horas. |
| Tareas recurrentes | Mantener fuera. Para levantarse a las 8 am ya existe el reloj del teléfono. |
| Más gamificación | Mantener fuera. La racha ya tiene un motivo personal comprobado. |

No reincorporaría ninguna exclusión antes de probar el producto durante una semana.

---

### 4. Recortes sugeridos

#### Primero, un día real de Jesús

Este recorrido permite ver qué vale la pena construir.

| Hora | Qué hace Jesús | Fricción |
|---|---|---|
| 8:00 am | Se levanta con la alarma del reloj. Abre Isiteki. Ve «Revisar PR de Víctor». | Bien. Ya sabe qué hacer. |
| 9:15 am | Toca el círculo del PR. La siguiente tarea pasa al frente. | Bien, si se define el cambio de foco. |
| 10:20 am | Se acuerda de pagar un recibo. Toca el campo, escribe y envía. | Bien. Ninguna fecha obligatoria. |
| 11:00 am | Víctor pide resolver un problema urgente. Jesús lo captura, entra en Inbox y busca cómo hacerlo hoy. | **Se atasca.** Falta la acción Hoy. |
| 1:00 pm | Recuerda varias cosas y se las dicta juntas a Claude. | Bien. La IA evita redactar y clasificar. |
| 5:30 pm | Termina las tareas elegidas. Aparece «Listo por hoy». | Bien, siempre que el mensaje no aparezca simplemente por vaciar el día. |
| 9:30 pm | Está fuera de casa. Suena la alarma. Toca «En 30 minutos». | Razonable. |
| 10:00 pm | Sigue fuera. Vuelve a posponer. | Empieza la molestia. |
| 11:30 pm | Llega cansado. Abre la app y encuentra 17 capturas, dos pendientes y un paso del curso. | **Momento de mayor riesgo de abandono.** |
| 11:32 pm | Debería poder pedirle a Claude dos propuestas, elegir cuál va primero y confirmar. | Este debe ser el camino corto. |
| 8:00 am del día siguiente | Si se quedó dormido, toca «Planificar hoy», elige dos y confirma. | El recorrido todavía no está definido completamente. |

La prueba más importante de Isiteki es la de las 11:30 pm. Si Jesús puede dejar listo mañana estando cansado, con cosas acumuladas y sin ordenar toda su vida, el producto tiene posibilidades reales de convertirse en hábito.

#### Qué quitaría para llegar a tiempo

| Recorte | Qué se conserva |
|---|---|
| Tabla y gestión completa de entregas | Tareas de preparación con fechas de aparición. |
| Alarmas creadas remotamente desde Claude | Alarmas locales de Android. |
| Animaciones de racha y celebración | Número de días y estado de ambos. |
| Sonido y vibración personalizados al completar | Marcar y deshacer. |
| Arrastrar para ordenar | Elegir qué tarea va primero. |
| Acceso directo desde el ícono | Campo permanente de captura. |
| Generar claves desde Ajustes | Generarlas una vez al configurar las dos cuentas. |
| Personalización de áreas desde Claude | Áreas iniciales definidas manualmente. |
| Tema visual elaborado | Componentes estándar de Compose y colores por área. |

#### Qué conservaría de la arquitectura

- **Reglas en SQL.** Buena decisión. Evita duplicar la lógica entre Android y Claude.
- **Una sola tabla de tareas.** Suficiente para esta versión.
- **Copia local y cola exclusiva de capturas.** Buen equilibrio entre facilidad y esfuerzo técnico.
- **Racha calculada desde las confirmaciones.** Evita procesos nocturnos y contadores inconsistentes.
- **Contexto como un único texto.** Es probablemente la solución más sencilla de toda la spec 04.
- **Sin IA dentro de Android.** Correcto.

No veo una arquitectura sustancialmente más sencilla que conserve las dos interfaces, la privacidad y la racha compartida. El ahorro está en reducir los casos que se implementan.

#### Estimación del plazo

**Dónde:** `02-producto.md`, Orden de construcción · `03-arquitectura.md`, Riesgos · `03-app-android.md`, Entregas parciales.

| Spec | Claude estima | Mi estimación con el alcance actual |
|---|---:|---:|
| 01 · Servicio y MCP | 1 día | 1–2 días |
| 02 · Racha | 1 día | 1 día |
| 03 · Android | 2 días | 3–4 días |
| 04 · Entregas y contexto | 1 día | 1–2 días |
| **Total** | **5 días** | **6–9 días** |

El mayor optimismo está en Android. Hay que preparar el entorno de compilación, adaptar dependencias de la aplicación anterior, resolver permisos, login, funcionamiento sin conexión y probar las alarmas reales.

#### Cómo llegaría a cinco días

Respetaría el orden de las specs.

| Día | Entrega comprobable |
|---|---|
| **1** | Jesús captura, consulta, organiza y confirma mañana desde Claude. Pone una alarma temporal en el reloj del teléfono. |
| **2** | Julio conecta su cuenta. Ambos confirman y comprueban la racha y la privacidad. |
| **3** | Android permite entrar, capturar, ver Hoy, completar y resolver un imprevisto. |
| **4** | Planificar hoy o mañana desde Android. Alarma local de planificación y racha visible. |
| **5** | Contexto de Claude, preparación mediante tareas normales y alarmas locales de tareas si ya funciona bien la de planificación. |
| **6 y 7** | Uso real, correcciones y ninguna función adicional. |

Antes del día 1 resolvería el alojamiento. Antes del día 3 dejaría disponible el entorno Android.

**La primera noche Jesús ya debe usar Isiteki para decidir su día siguiente.** No esperaría a tener la app para comprobar si el hábito funciona.

---

### 5. Recomendación en las cuatro decisiones

| Decisión | Mi recomendación | Razón |
|---|---|---|
| ¿3 o 5 tareas? | **3 pendientes a la vez.** | Obliga a elegir sin impedir que Jesús incorpore otra cuando termine una. |
| ¿Hora límite? | **10:00 am de Lima.** | Da margen desde las 8 am y mantiene la mañana como excepción. Probar una semana. |
| ¿Días de descanso? | **B. Descanso explícito.** | Evita inventar tareas para conservar la racha y respeta R9. Debe confirmarse dentro del mismo plazo. |
| ¿Cuenta propia de Claude para Julio? | **Sí, gratuita y separada.** | Mantiene conversaciones y credenciales independientes. Un conector personalizado es suficiente. |

El máximo de tres y las 10 am son hipótesis razonables. Ninguno está validado todavía por la rutina real de ambos.

Sobre el descanso, aceptaría que ambos puedan marcarlo libremente. No construiría cuotas, permisos ni reglas para detectar si están haciendo trampa. El compromiso es entre ellos.

---

### 6. Preguntas que Claude debería hacerle a Jesús antes de construir

1. **Ayer, contando también lo que te pidió Víctor, ¿cuántas tareas concretas hiciste y cuáles habrías elegido como las tres importantes?**  
   Permite validar el límite con un día verdadero.

2. **Si llegas a las 11:30 pm con veinte cosas en el Inbox, ¿te basta con que Claude te proponga dos para mañana, confirmarlas y dejar el resto para después?**  
   Esta respuesta define el hábito central y cuánto trabajo debe pedir la app.

3. **¿Julio está dispuesto a probar durante siete días la regla de dos tareas antes de las 10 am, con la posibilidad de confirmar un día de descanso?**  
   La racha depende de un compromiso real de dos personas.

---

**Mi conclusión:** Claude entendió bien el problema de fondo. La decisión de empezar de cero está justificada y las exclusiones son sensatas. Mi principal objeción es que todavía se le está pidiendo a Jesús demasiado trabajo al final del día.

La primera versión habrá cumplido su propósito si, después de una semana, Jesús sigue capturando cosas, sabe por dónde empezar cada mañana y continúa planificando incluso las noches en que llega cansado.

No edité ningún archivo.

## Respuesta completa de Codex · diseño

### 1. Veredicto

**Apruebo la dirección visual del borrador, con correcciones antes de encargar el prototipo.** La combinación de blanco y negro, Geist y áreas de color encaja con lo que pide Jesús.  
El mayor riesgo es que las pantallas sigan pareciendo listas de tareas con mejores colores. Hace falta diseñar la jerarquía de cada pantalla.

### 2. Decisiones A–H

#### A. Referencia visual

**Elijo la mezcla propuesta.** shadcn neutral para la apariencia, Tindivo para la tipografía y la organización del código. De Isiteki anterior conservaría únicamente la identidad monocromática.

Comprobé los seis archivos de Tindivo y el tema de Isiteki anterior.

| Pieza de Tindivo | Qué reutilizar |
|---|---|
| `TindivoType.kt` | Geist variable, pesos 400–700. El archivo existe, pesa 71.888 bytes y tiene licencia OFL. |
| `TindivoIcons.kt` | El mecanismo `ImageVector` y `addPathNodes`. **Los íconos son Material, no Tabler.** |
| `TindivoTheme.kt` | Espaciados y organización del tema. Hay que añadir el modo oscuro. |
| `TindivoButtons.kt` | El manejo de carga y la prevención de doble toque. Cambiar colores y forma. |
| `TindivoCard.kt` | Poco. Tiene dos sombras y esquinas de 20 dp. Es más sencillo usar una tarjeta estándar. |
| `TindivoColors.kt` | La organización de los colores. Descartar la paleta de marca. |

No copiaría el módulo completo. Isiteki anterior tiene tema oscuro fijo, brillos y dos familias tipográficas.

#### B. Blanco y negro frente a color de áreas

**Sí, es la lectura correcta.** Cumple R6 y el pedido posterior. La llama, los botones y los estados permanecen monocromáticos.

Mantendría una barra de área de **4 dp** en las tareas. El ícono del área aparece al elegirla y en la leyenda semanal. Evitaría poner círculo, barra, ícono de área y estrella juntos en cada fila.

#### C. Legibilidad

Calculé los contrastes con la fórmula de luminancia de [WCAG para texto](https://www.w3.org/WAI/WCAG22/Understanding/contrast-minimum.html) y [elementos gráficos](https://www.w3.org/WAI/WCAG22/Understanding/non-text-contrast.html). Cada celda indica **fondo general / superficie de tarjeta**, en ratios de contraste.

| Elemento | Claro | Oscuro |
|---|---:|---:|
| Texto principal | 19,80 / 18,16 | 18,97 / 17,18 |
| Texto secundario | 7,81 / 7,17 | 7,85 / 7,11 |
| Texto tenue | 4,74 / **4,35** | 5,89 / 5,33 |
| Borde | **1,26 / 1,16** | **1,31 / 1,18** |
| Trabajo | 5,17 / 4,74 | 7,79 / 7,05 |
| Tindivo | 3,56 / 3,26 | 8,75 / 7,92 |
| Finanzas | 3,30 / 3,02 | 11,36 / 10,29 |
| Personal | 5,70 / 5,23 | 7,27 / 6,59 |
| Sin área | 4,74 / 4,35 | 5,89 / 5,33 |

El botón principal pasa en ambos modos, con 19,80 y 18,97 respectivamente.

- **Texto tenue claro:** cambiar `#737373` por `#6B6B6B`. Queda en 5,33 / 4,89.
- **Bordes:** conservar los actuales para decoración. Para círculos pendientes, campos y controles cuyo contorno permita reconocerlos, usar `#737373` en claro y `#8C8C8C` en oscuro.
- **Áreas:** todas pasan como marcas gráficas. Mantener los nombres en texto neutro. Si se colorean, Tindivo necesita `#C2410C`, Finanzas `#15803D` y Sin área `#6B6B6B` en claro.
- **Barra semanal:** los colores contiguos apenas alcanzan entre 1,07 y 1,93 entre sí. Separarlos con 2 dp del color de fondo.
- **Pestaña activa:** el negro literal sobre fondo oscuro da 1,06. Usar el color de texto principal de cada tema.

La escala tipográfica es buena. Subiría las pestañas de 13 a **14 sp**. Tareas 16/24 sp, secundario 14/20, foco 24/32. Mantener 64 sp para la racha.

Filas de 56 dp y botón principal de 52 dp están bien como mínimos. Todo control individual necesita **48 × 48 dp**, incluido el círculo de completar, aunque el dibujo mida 24 dp.

#### D. Íconos

**Tabler es viable sin dependencia adicional.** Incorporar únicamente las rutas SVG necesarias, con trazo de 2, extremos redondos y sin relleno. [Tabler](https://github.com/tabler/tabler-icons) y [Compose](https://developer.android.com/reference/kotlin/androidx/compose/ui/graphics/vector/ImageVector.Builder) permiten hacerlo.

Cambiaría tres cosas.
- Misión → **estrella**, vacía o llena. La bandera contradice la spec 04.
- Hoy no → bandeja con la etiqueta **«Al Inbox»**. La flecha parece deshacer.
- Pestaña activa → texto seminegrita e indicador de 3 dp. Así evitamos preparar cuatro versiones rellenas adicionales.

#### E. Apartado Racha

**Sí a la pestaña propia.** Es uno de los dos motivos que hacen volver a Jesús. Le daría un protagonismo que el boceto anterior no tenía.

La primera versión mostraría el número grande, la fecha que se está planificando y dos filas.

> ✓ Jesús confirmó su plan · 9:42 pm  
> ○ Julio pendiente · hasta las 11:59 pm

Quitaría la mejor racha, los 14 puntos y el historial extenso. Dejaría **las últimas siete fechas** con las horas de confirmación. En un día perdido diría «Racha reiniciada», evitando señalar al culpable. El compromiso ya existe sin acumular reproches.

Hay una diferencia de alcance importante. `day_plans` ya guarda la primera confirmación, pero `streak()` solo promete estados y cantidad. La spec 02 excluye expresamente el historial. Hay que ampliarla para devolver fecha y hora de esas siete jornadas, siempre sin tareas.

«Julio ya confirmó» en la alarma me parece una buena idea si viene en la misma consulta. Si falla la conexión, omitirlo. No sustituye al push cuando Jesús ya confirmó y su alarma no suena. Basta con actualizar Racha al abrir la app.

#### F. Cuatro pestañas

**Mantendría las cuatro.** En 360 dp de ancho hay 90 dp por pestaña. Caben bien.

El problema es vertical. Usaría navegación de 64 dp y captura de 52 dp. Ocultaría la captura en Racha y la navegación mientras esté abierto el teclado. En un día concreto, la captura debe indicar la fecha de destino.

#### G. Tres cambios que harán que las pantallas se sientan distintas

| Pantalla | Decisión visual |
|---|---|
| **Hoy** | Resumen compacto de racha arriba. Misión de hoy si corresponde. Una única tarjeta protagonista con «Lo primero» a 24 sp, 20 dp interiores y dos tareas normales debajo. Sin tarjetas repetidas. |
| **Semana** | Barra de 12 dp con leyenda y cantidades. Fecha en una columna de 64 dp, tareas alineadas a la derecha, 16 dp entre días. Resaltar hoy con superficie neutra. Máximo tres tareas y «+2». |
| **Racha** | Número de 64 sp centrado, «días juntos» a 18 sp, 24 dp de separación y dos filas de confirmación de 56 dp. Registro debajo. Eliminar adornos y estadísticas duplicadas. |

#### H. Entregable

**HTML navegable primero.** Es la decisión más económica mientras faltan Java, SDK y la cuenta de Supabase de Julio. Permite corregir la apariencia con Jesús desde su teléfono antes de invertir en Compose.

El HTML será una referencia visual desechable. Las alarmas, el teclado y el comportamiento nativo requerirán validación posterior en Android.

### 3. Correcciones concretas a `docs/04-diseno.md`

- Corregir la atribución de Tabler a Tindivo y aplicar los ajustes de contraste de C.
- Unificar estrella de misión, pestaña activa y acción «Al Inbox».
- Añadir espacios de 4, 8 y 12 dp a los actuales de 16 y 24.
- Especificar la composición de Hoy y Semana con el mismo detalle que Racha.
- Sustituir «quién falló» por un registro neutral. Reducirlo a siete fechas.
- Corregir el ejemplo de Racha. Muestra seis días consecutivos pese a un reinicio hace dos días.
- Eliminar la promesa de que push será lo primero en construirse después de la semana.
- Alinear `02-producto.md` y las specs 02, 03 y 04 con las cuatro pestañas y el registro antes de implementar.

### 4. Encargo para la sesión del prototipo

1. Crear un HTML navegable, adaptable a 360–430 px de ancho, que Jesús pueda probar desde su teléfono. Sin servicio real.
2. Usar Geist, Tabler, los colores corregidos y un interruptor claro/oscuro. Sin emojis como sustitutos de íconos.
3. Diseñar primero **Hoy, Semana y Racha** con la jerarquía indicada en G. Validar esas tres antes de completar las demás.
4. Incluir Inbox, detalle de día, elegir fecha, crear y abrir misión, alarma, entrada y ajustes.
5. Usar datos coherentes de Jesús y Julio. Simular confirmación individual, conjunta, vencimiento a medianoche de Lima y reinicio.
6. Permitir capturar, completar, deshacer, cambiar de día, reemplazar una elegida y confirmar mañana con dos tareas.
7. Probar contenido largo, letra ampliada, Inbox vacío, veinte pendientes, día lleno, misión vencida y ausencia de conexión.
8. **Prueba de aprobación:** Jesús debe identificar qué hacer primero en tres segundos y dejar mañana confirmado en menos de un minuto, sin limpiar todo el Inbox.

**Mi recomendación final:** invertir el esfuerzo visual en Hoy y Racha. Son las dos pantallas que tienen que darle ganas de volver mañana.

No edité ningún archivo.
