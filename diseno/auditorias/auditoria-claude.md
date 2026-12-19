# Auditoría de las pantallas de Isiteki v2 · Claude

Fecha: 2026-12-19. Solo lectura: no se cambió nada del repositorio ni de las carpetas del diseño.

**Cómo se hizo.** Tomé las 14 capturas con `shots.sh` y miré cada PNG por separado. Leí `README.md`, `AGENTS.md`, los seis documentos de `docs/` y las cinco specs. Para tamaños y contraste no estimé a ojo: cargué una copia de cada HTML en Chrome y medí cada texto (tamaño, color real, fondo real, razón de contraste) y cada cosa que se toca (ancho × alto).

**Lo que no pude ver.** Son capturas fijas: no vi mantener presionado, deslizar, "2 más anotadas" abierto, "Otra hora", ni ningún estado distinto al dibujado. No hay versión oscura. No leí la carpeta `prototipo/` (no estaba en el encargo). No usé las hojas `fila*.png`.

---

## 1. Veredicto

1. **Hoy en lista y el camino para confirmar mañana están bien**: se sabe qué hacer primero en tres segundos y mañana queda confirmado en dos toques sin tocar el Inbox.
2. **Lo nuevo está dibujado pero a medio pensar**: en la vista por horas no se puede marcar hecha una tarea con hora, los hábitos no se marcan desde Hoy, y faltan las reglas de horas (alarma, orden, duración).
3. **No está listo para aprobar**: faltan estados básicos ("Listo por hoy", día sin planificar, plan lleno, pantalla del código) y hay que corregir 3 hallazgos graves antes de programar.

Dato de base: todo el texto pasa el contraste (el peor es 5,18 a 1), no hay letra menor a 13 px y casi todo lo que se toca mide 44 px o más. Los problemas son de comportamiento y de reglas, no de legibilidad.

---

## 2. Hallazgos (25, del más grave al menos grave)

### Graves

**1 · Grave · Hoy-horas · Las tareas con hora no se pueden marcar hechas ni tocar.**
Qué pasa: los bloques de la línea de tiempo son dibujos, no botones (en el HTML son `div` sin acción y sin casilla). Solo las dos tareas "Sin hora" tienen casilla. Además un bloque de 30 minutos mide 20 px de alto ("Responder correos", "Revisar métricas de la semana", "Caminar 20 minutos"); la escala es 46 px por hora.
Por qué importa: completar es la acción principal de Hoy. En la vista que Jesús pidió, "Probar el bot" (lo primero) no se puede cerrar. Y aunque se volvieran tocables, 20 px no se aciertan con el dedo.
Propongo: cada bloque con su casilla a la izquierda y un alto mínimo de 44 px aunque dure menos (la escala sube a unos 88 px por hora o el bloque corto se dibuja con alto mínimo). Tocar el bloque abre la hoja de hora.

**2 · Grave · Hoy-lista y Hoy-horas · Los hábitos no se pueden marcar hechos desde Hoy.**
Qué pasa: en Hoy-lista los cuatro círculos (36 px) parecen casillas, dos con check y dos vacías, pero toda la fila es un enlace a la pestaña Hábitos. En Hoy-horas es peor: "Caminar 20 minutos" sale como bloque sin casilla, "Revisar números de Tindivo" (sin hora) no aparece en "Sin hora · 2 tareas", y no hay resumen de hábitos.
Por qué importa: la pantalla Hábitos promete "Aparecen solos en Hoy los días que tocan", pero en Hoy solo se miran. Marcar un hábito cuesta cambiar de pestaña cuatro veces al día. Y los círculos engañan: parecen botón y no lo son.
Propongo: cada círculo de la fila es un botón de 44 px que marca y desmarca ahí mismo; el título "Hábitos" lleva a la lista. En la vista por horas, los hábitos con hora llevan casilla y los sin hora entran a la sección "Sin hora".

**3 · Grave · General · Faltan estados sin los que no se puede aprobar el diseño.**
Qué pasa: no existen estas pantallas o estados: "Listo por hoy" (regla 10), Hoy sin plan confirmado con el botón "Planificar hoy", plan lleno al meter un imprevisto ("¿cuál sale?", regla 7), la pantalla para escribir el código de 6 números después de Entrar, y el aviso de "sin conexión".
Por qué importa: tres de ellos son reglas vigentes del producto y uno (el código) es obligatorio para entrar. "Listo por hoy" es además la única recompensa del día y la respuesta a "descansar sin culpa".
Propongo: dibujar esos cinco antes de pedir la aprobación. La lista completa de lo que falta está en la sección 3.

### Medios

**4 · Medio · Cuando · Mandar algo a "otro día" pide tres decisiones y muestra 15 botones.**
Qué pasa: la hoja ocupa dos tercios de la pantalla (568 de 844 px) con Día (8 botones), Hora (4) y Dura (3), más "Guardar" y "Dejar sin fecha". Elegir un día no guarda: hay que tocar el día y luego "Guardar". El botón dice "Guardar para el sábado 26" aunque hay una hora elegida (3:00 pm): no confirma la hora.
Por qué importa: Jesús escribió "lo más difícil para mí en una app es ponerle fecha". La hora es opcional y lo dice ("No es obligatoria"), pero igual se ve todo a la vez.
Propongo: la hoja abre solo con Día y tocar un día guarda y cierra (un toque). Debajo, una sola línea "Poner hora" que despliega Hora. "Dura" sale de la hoja (ver regla 3 de la sección 4). Si hay hora, el botón la dice: "Guardar · sábado 26, 3:00 pm".

**5 · Medio · Hoy-horas · Se pierde "lo primero" y la regla de las 3 elegidas deja de verse.**
Qué pasa: lo primero es una etiqueta de 13 px dentro de un bloque; lo que manda en la pantalla es la lista "Sin hora". "Llamar al banco" (elegida) y "Ordenar el escritorio" (solo anotada) se ven idénticas; "Revisar métricas" (anotada) se ve igual que las elegidas. Tampoco está el aviso amarillo "Planifica mañana".
Por qué importa: Perfil deja abrir Hoy directo "Por horas". Quien lo elija pierde la respuesta de tres segundos, el límite de 3 y el empujón de la racha.
Propongo: en la vista por horas, las elegidas llevan su número (1, 2, 3) y lo primero un borde marcado; el aviso "Planifica mañana" se mantiene arriba de la captura en las dos vistas.

**6 · Medio · Hoy-horas · La línea de tiempo va de 8 am a 5 pm y no se desplaza.**
Qué pasa: la tarjeta mide 440 px fijos con el sobrante oculto. "Leer 20 minutos" (9:30 pm) y "Tomar agua al despertar" (7:00 am) no caben. Perfil dice "Mi día empieza 8:00 am" y hay un hábito a las 7:00 am.
Por qué importa: lo que tiene hora fuera de ese rango desaparece de la vista hecha para ver las horas.
Propongo: rango desde "Mi día empieza" hasta las 11 pm con desplazamiento, abre centrado en la hora actual, y se estira solo si hay algo antes.

**7 · Medio · Dia · No hay dónde anotar algo nuevo para ese día.**
Qué pasa: la spec 03 pone abajo el campo "Anotar algo para el jueves 24"; aquí no está. Tampoco el botón "Misión este día" de la spec 04. Entre la lista y "Confirmar mi día" quedan unos 130 px vacíos.
Por qué importa: si lo que Jesús quiere hacer mañana no está en la lista, tiene que salir, capturar, ir al Inbox y volver. Es R10 ("escoger un día y poner ahí una tarea").
Propongo: el campo de captura encima de "Confirmar mi día", con el texto "Anotar algo para el jueves 24".

**8 · Medio · Dia · La lista de candidatas está incompleta y deja fuera lo de trabajo.**
Qué pasa: Inbox dice "5 por decidir" y Dia muestra 2 (factura del hosting, pasajes). Faltan "Responder a Víctor" (Trabajo), "Idea: cupones" y "Revisar contrato". Semana dice que el martes quedó "1 pendiente" y aquí no aparece. No hay "ver más".
Por qué importa: la regla 6 dice que las candidatas son lo anotado, lo pendiente de días anteriores y el Inbox. Y los documentos insisten en que el trabajo se pregunta primero: justo la tarea de Víctor no sale.
Propongo: mostrar todas en ese orden (pendientes, luego Inbox), con las de Trabajo arriba dentro de cada grupo; si son muchas, 5 visibles y "Ver 4 más".

**9 · Medio · Dia · "9:00 am" y "Poner hora" miden 20 px de alto.**
Qué pasa: medidos en el HTML: 71 × 20 y 86 × 20. Son los únicos enlaces de texto de la app, subrayados, junto al nombre del área.
Por qué importa: es la única forma de poner hora al planificar y no se acierta con el dedo.
Propongo: convertirlos en un botón tipo píldora de 44 px como "Poner hora" de Hoy-horas, o que tocar toda la fila abra la hoja.

**10 · Medio · Cuando · "Dejar sin fecha" no dice a dónde va y ese lugar no existe en la app.**
Qué pasa: según los documentos va a "Después". Pero una tarea del Inbox ya está sin fecha, así que el texto se lee como "no hacer nada". Y ninguna de las 14 pantallas muestra "Después".
Por qué importa: una tarea mandada ahí desaparece de la app para siempre (solo se ve desde Claude). Codex ya avisó que puede volverse un cementerio.
Propongo: llamarlo "Para después" y agregar al final del Inbox una fila "Después · 12" que abra esa lista.

**11 · Medio · Barra de abajo · Son 5 pestañas y Hábitos está en tres lugares.**
Qué pasa: Hoy · Inbox · Semana · Hábitos · Racha. Hábitos también está en la fila de Hoy y en Perfil › Organizar.
Por qué importa: si los hábitos se marcan desde Hoy (hallazgo 2), la pestaña queda como pantalla de configuración que se visita poco, y ocupa un lugar fijo en la barra.
Propongo: decidirlo con Jesús (pregunta 6 de la sección 4). Mi recomendación: 4 pestañas; a Hábitos se entra desde la fila de Hoy y desde Perfil.

**12 · Medio · Semana y Hábitos · No tienen el campo de captura.**
Qué pasa: "¿Qué tienes en la cabeza?" está en Hoy, Hoy-horas e Inbox. En Semana y Hábitos no. Los documentos lo quitan solo en Racha.
Por qué importa: capturar sin pensar (R3) depende de que el campo esté siempre en el mismo sitio.
Propongo: ponerlo en Semana. En Hábitos, igual que en Racha, puede no estar, pero hay que decidirlo y escribirlo.

**13 · Medio · Racha · "Últimos días" se salta días y no suma 6 a la vista.**
Qué pasa: la lista es Mar 22, Lun 21, Dom 20 y luego Jue 17 "Se reinició". Faltan Sáb 19 y Vie 18, y falta Mié 23 (el plan de hoy, confirmado anoche). Tampoco queda claro si "Mar 22 · Tú 9:42 pm" es el día planificado o la noche en que se confirmó. Si es la noche, del 18 al 22 son 5 días, no 6.
Por qué importa: es la pantalla del compromiso con Julio; el número grande tiene que poder contarse en la lista.
Propongo: siete filas seguidas sin saltos, y un título que diga qué es la fecha: "Plan del mié 23 · Tú 9:42 pm · Julio 9:10 pm".

**14 · Medio · Hábitos · Un hábito creado no se puede editar, pausar ni borrar.**
Qué pasa: las tarjetas no son tocables y no hay lápiz ni menú. Solo existe "Nuevo".
Por qué importa: Jesús pidió "poder definirlos". Un hábito mal escrito o que ya no quiere se queda para siempre en Hoy.
Propongo: tocar la tarjeta abre el mismo formulario de "Nuevo hábito" con "Eliminar hábito" abajo, igual que en Áreas.

**15 · Medio · Hoy-lista · La próxima misión no tiene línea propia ni se puede abrir.**
Qué pasa: "Entregar el bot · viernes" solo aparece porque lo primero es un paso de esa misión, y ese texto no es enlace. A la pantalla Misión solo se llega desde Semana.
Por qué importa: R7 pide que la fecha fija "aparezca antes". El día en que lo primero no sea un paso, la misión no se ve en Hoy.
Propongo: una línea fija y tocable debajo de las tareas: "☆ Entregar el bot · viernes · en 2 días · 1 de 3".

**16 · Medio · Hoy-lista y Hoy-horas · El azul de "Lo primero" y del botón "Hecha" es el mismo azul de Trabajo.**
Qué pasa: los tres usan `#1D4ED8`. No se sabe si el botón es azul porque es el color de la app o porque la tarea es de Trabajo.
Por qué importa: si mañana lo primero es de Tindivo, ¿el botón es naranja o azul? Si queda azul, parecerá de Trabajo.
Propongo: lo primero toma el color de su área (botón naranja si es Tindivo). Así el color sigue siendo solo de las áreas.

**17 · Medio · Alarma · No dice hasta cuándo hay tiempo.**
Qué pasa: falta la frase "La racha vence a las 11:59 pm" (spec 03). Tampoco están el estado de las 11:30 pm en adelante (sin posponer) ni el de "Julio todavía no confirma".
Por qué importa: la hora límite es lo que le da peso a la alarma.
Propongo: cambiar la píldora "Llevan 6 días juntos" por "6 días juntos · vence a las 11:59 pm", y dibujar el estado sin "Recordarme en 30 minutos".

### Menores

**18 · Menor · Varias · Cosas que parecen botón y no lo son.**
El cuadrito con el ícono del área es botón en Inbox ("Área: … Cambiar") y adorno en Hoy-lista, Dia y Misión. También son adorno: la estrella de arriba a la derecha en Misión (44 × 44, parece "favorito"), la píldora "Llevan 6 días juntos" en Alarma, el reloj amarillo de "Tú" en Racha y el recuadro punteado "Puedes elegir una más" en Dia.
Propongo: una sola regla (el cuadrito de área siempre cambia el área, o nunca) y quitar forma de botón a lo que no se toca.

**19 · Menor · Hábitos · El estado de cada día se lee mal.**
La casilla pendiente también lleva un check (morado sobre blanco), así que "hecho" y "pendiente" muestran el mismo signo. Martes y miércoles son "M" y "M". Un día fallado (relleno `#DDE2EA`) y un día futuro (blanco con borde `#DDE2EA`) se diferencian por 1,30 a 1.
Propongo: pendiente sin check (aro vacío o el ícono del hábito, como en Hoy), "X" para miércoles, y el día fallado con un guion o un aro gris más oscuro.

**20 · Menor · Hábitos y Hábito nuevo · Los íconos de hábito no salen de ningún lado.**
Cada hábito tiene ícono propio (gota, caminar, libro, moneda) pero el formulario no deja elegirlo. "Revisar números de Tindivo" usa la moneda, que en Áreas es el ícono de Finanzas, pintada de naranja Tindivo. El formulario tampoco ofrece "Sin área".
Propongo: el hábito usa el ícono y color de su área, sin ícono propio. Menos cosas que elegir.

**21 · Menor · Áreas · Muestras de color de 40 × 40 y pantalla al límite.**
Los seis colores miden 40 px (lo demás está en 44). Con cuatro áreas el texto final llega al px 804 de 844: con una quinta, el editor ya no cabe. Solo hay seis colores y cuatro están usados.
Propongo: muestras de 44 px, el editor como hoja inferior y un máximo de 6 áreas.

**22 · Menor · Semana · Tres detalles.**
El título de hoy se corta: "Probar el bot con datos real…". Tocar el viernes abre la misión y no el día, así que no se ve cómo anotar algo en un día que tiene misión; lunes, martes, sábado y domingo no llevan a nada en el prototipo. Azul (Trabajo) y morado (Personal) casi no se distinguen por claridad (1,06 a 1) en puntos de 10 px.
Propongo: dos líneas para el título de hoy; tocar la fila abre el día y tocar la estrella abre la misión; puntos de 12 px o un morado más claro.

**23 · Menor · Datos de ejemplo · Cuatro cosas que no cuadran.**
- Semana dice hoy "2 hechas"; Hoy-horas muestra una sola tachada ("Responder correos").
- Hoy está dibujado a las 10:15 am (línea roja "Ahora") y ya dice "Julio ya confirmó"; Racha dice que Julio confirmó a las 8:55 pm.
- Lo primero muestra rango ("9:00 – 10:30 am"); la segunda tarea solo inicio ("11:00 am"); Semana solo inicio.
- En Dia, "Comprar regalo de Juan" y "Preparar la demo" no dicen de qué misión son; en Hoy sí ("Paso de Entregar el bot").

Lo demás sí cuadra: fecha y días de la semana, racha 6 en tres pantallas, hábitos "2 de 4", 4 áreas, 14 hechas (6 + 6 + 2 y 7 + 4 + 2 + 1), Inbox 5, alarma 9:30 pm, pasos de la misión.

**24 · Menor · Perfil · Tres filas sobran o prometen algo que no hay.**
"Compañero de racha · Julio" lleva a Racha y no hay nada que cambiar (la pareja se crea a mano). "Hoy se abre en · Lista" repite el botón Lista / Por horas de Hoy. "Tema · Claro" ofrece un modo oscuro que no está diseñado. Además el acceso a Perfil (la "J") solo existe en Hoy.
Propongo: quitar las tres por ahora; Hoy recuerda la última vista usada. Quedan Áreas, Hábitos, Alarma para planificar, Mi día empieza y Cerrar sesión.

**25 · Menor · Inbox y Misión · Detalles.**
Cinco tarjetas del Inbox llenan la pantalla (unos 118 px cada una, más la separación): con 20 cosas son cuatro pantallas. Borrar (deslizar) y editar (tocar el texto) no tienen ninguna señal visible. En Misión, el ícono de reloj acompaña a una fecha ("Lun 21"), no a una hora.
Propongo: tarjeta más baja (título y botones en menos alto), una pista la primera vez ("Desliza para eliminar") y calendario en vez de reloj cuando es fecha.

---

## 3. Qué falta

**Imprescindible antes de aprobar**
- "Listo por hoy" (todo lo elegido hecho).
- Hoy sin plan confirmado: el botón único "Planificar hoy".
- Plan lleno al tocar "Hoy" en el Inbox: "¿cuál sale?".
- Pantalla para escribir el código de 6 números.
- Sin conexión: aviso, y captura guardada "se envía al volver".
- Inbox vacío ("Nada pendiente de decidir") y Hoy de una cuenta nueva, sin nada.
- Un día que no es hoy ni mañana (sin "Tu plan" ni "Confirmar").
- Mañana ya confirmado: qué muestra Hoy en vez del aviso amarillo, y qué muestra Dia.
- Hoy el día de una misión (arriba, con "Cumplida") y misión vencida ("¿Cumplida?" Sí / Cambiar fecha).
- Hoja para cambiar el área de una tarea y selector de "Otra hora".
- "Deshacer" después de completar o eliminar.
- Hábitos vacío (primera vez).
- Permisos de alarma al instalar, y un aviso en Perfil si están apagados: sin ellos la alarma no suena y nadie se entera.

**Puede esperar**
- Modo oscuro (mientras tanto, quitar "Tema").
- Alarma de una tarea ("Hecha" / "En 10 minutos", spec 05).
- Racha recién reiniciada (en 0) y el momento en que sube.
- "Nueva área", editar perfil.
- Crear misión desde la app, cambiar su fecha, eliminarla.
- Textos largos, letra grande del sistema, teléfonos más chicos (la hoja Cuando mide 568 px de alto).
- Día de descanso ("mañana descanso"), si Jesús aprueba la decisión 3.
- Lista de "Después".

---

## 4. Reglas por definir de lo nuevo

| # | Pregunta para Jesús | Recomendación |
|---|---|---|
| 1 | Una tarea con hora, ¿suena como alarma? | No por sí sola. En la hoja, al elegir hora, un interruptor "Que suene a esa hora". La hora ordena; la alarma empuja. |
| 2 | ¿"Lo primero" lo decide el orden que eliges o la hora? | El orden que eliges. Las horas solo se ven en la vista por horas y no reordenan nada. |
| 3 | ¿Hay que decir cuánto dura cada tarea? | No. Una hora por defecto; se cambia tocando el bloque. "Dura" sale de la hoja Cuando. |
| 4 | Si muevo a otro día una tarea con hora, ¿conserva la hora? ¿Y si chocan dos? | Conserva la hora. Dos a la misma hora se dibujan lado a lado. Nada se mueve solo. |
| 5 | Pasó la hora y no la hice. ¿Qué pasa? | Nada: se queda en su sitio, sin rojo ni "atrasada". Al planificar sale como "Quedó de hoy". |
| 6 | ¿Los hábitos se marcan desde Hoy? ¿Hábitos es pestaña? | Sí, un toque en el círculo. Y 4 pestañas: a Hábitos se entra desde Hoy y desde Perfil. |
| 7 | Hábito que no hice hoy. | Queda en gris y ya. No se arrastra, no tiene racha propia, no afecta "Listo por hoy" ni la racha con Julio. |
| 8 | ¿Los hábitos cuentan en "tareas hechas" por área de Semana? | No. Si cuentan, cuatro hábitos diarios inflan Personal y la barra deja de decir a qué le das la semana. |
| 9 | Un hábito con hora, ¿suena? | Después de la primera semana, como interruptor opcional. Por ahora solo aparece en Hoy. |
| 10 | ¿Cuántos hábitos y cuántas áreas como máximo? | 6 y 6. Es lo que cabe en la fila de Hoy y en los seis colores. |
| 11 | Al borrar un área, ¿qué pasa con sus hábitos, misiones y tareas ya hechas? | Todo pasa a "Sin área", con una confirmación que diga cuántas cosas son. |
| 12 | ¿Qué horas muestra la vista por horas? ¿Solo Hoy la tiene? | Desde "Mi día empieza" hasta las 11 pm. Primero solo en Hoy; en "Un día" después. |
| 13 | ¿Claude puede poner hora y crear hábitos? | Hora sí, solo si Jesús la dice (igual que con las fechas). Hábitos: Claude los lee; se crean en la app. |
| 14 | "Dejar sin fecha": ¿a dónde va y dónde se ve? | A "Para después", visible como una fila al final del Inbox. |

---

## 5. Qué cambiar en los documentos

No son errores del diseño: son los documentos que quedaron atrás tras lo que Jesús decidió hoy.

**`docs/01-requisitos.md`**
- Agregar un bloque "Agregados por Jesús el 2026-12-19 (tarde)" con cuatro requisitos nuevos, en sus palabras: hora opcional en las tareas; hábitos que se repiten y poder definirlos; vista por bloques de tiempo que considere lo que no tiene hora; editar áreas, perfil y ajustes.

**`docs/02-producto.md`**
- "Las palabras del producto": agregar Hábito y Hora; quitar "ni horas" de "No hay prioridades, etiquetas, subproyectos ni horas".
- Regla 7: quitar "Como no hay horas, nada más se mueve" y escribir la regla 4 de arriba.
- Reglas nuevas: hábitos (no cuentan en las 3 ni en la racha), hora opcional, vista por horas.
- "Las cuatro pestañas": pasan a ser las que Jesús decida (4 o 5), más Perfil. Describir Hoy con sus dos vistas.
- "Por qué tareas hechas y no horas": aclarar que poner hora a una tarea no es contar horas por área; eso sigue fuera.
- "Cómo se ve": ya no es "Blanco y negro… el color es de las áreas y de nada más".
- "Fuera por ahora": sacar "Bloques de tiempo y horas del día", "Crear o cambiar áreas" y "Hábitos"; decidir qué queda de "Tareas que se repiten".
- "Orden de construcción": hábitos, horas, áreas y perfil no caben en los 7 días actuales. Hay que rehacer la tabla.
- "Decisiones que necesita Jesús": agregar las 14 preguntas de la sección 4.

**`docs/03-arquitectura.md`**
- `tasks`: campos nuevos para hora de inicio y duración, y su relación con `alarm_at`. Tabla de combinaciones válidas (hora solo si está en un día).
- Tablas nuevas para hábitos y para sus marcas por día.
- `areas`: guardar el ícono; funciones para crear, cambiar y eliminar un área.
- `profiles`: "Mi día empieza".
- Funciones: `capture`, `organize`, `week` y `summary` con hora; funciones nuevas para guardar y marcar un hábito.
- "App Android": qué pasa sin conexión al marcar un hábito. El párrafo de alarmas dice que el código viejo "depende de hábitos": ahora los hábitos existen, hay que revisar qué se reutiliza.

**`docs/04-diseno.md`** (casi todo)
- Encabezado: el estilo aprobado es "Tarjetas suaves" con la barra plana de ícono y palabra.
- Principios 2, 3 y 6 (blanco y negro, una cosa grande, claro y oscuro valen lo mismo).
- "Colores": paleta real (`#ECEFF5` fondo, `#FFFFFF` tarjetas, `#111827` texto y botón, `#4B5565` secundario, amarillo de racha `#FFE7A3`, rojo `#B42318`, seis colores de área con su fondo claro). Quitar "No hay verde de éxito ni rojo de error" y "el nombre del área siempre en texto neutro".
- "Tipografía": Plus Jakarta Sans en vez de Geist; tamaños reales (30, 26, 25, 17, 16, 15, 14, 13). Decidir si el mínimo es 13 o 14: hoy hay 126 usos de 13 px en las 14 pantallas.
- "Piezas": tarjetas con sombra y esquinas de 18 a 28, casilla cuadrada del color del área, cuadrito de ícono, barra de pestañas de 68 px, tamaño mínimo de toque (el diseño usa 44; la guía decía 48).
- "Lo que no se hace": quitar sombras y "más de un color de acento".
- Dibujos de Hoy, Semana y Racha: rehacer. Agregar Hoy por horas, Cuando, Hábitos, Hábito nuevo, Perfil y Áreas.

**`docs/specs/01-servicio-mcp.md`**
- `capture`, `organize` y las herramientas aceptan hora. Instrucción para Claude: no inventar horas, igual que con las fechas.

**`docs/specs/02-racha.md`**
- Una línea: los hábitos no cuentan para confirmar ni para la racha. "Fuera de esta spec: que Julio cambie sus áreas" ya no aplica.

**`docs/specs/03-app-android.md`**
- "Barra de abajo con tres pestañas": actualizar. Hoy (dos vistas, fila de hábitos), Inbox (la hoja con hora), Un día ("Poner hora", línea de hábitos, y decidir si se queda el campo "Anotar algo para…").
- "Ajustes: hora de la alarma y cerrar sesión. Nada más": pasa a ser Perfil.
- "Fuera de esta spec": quitar "crear o cambiar áreas".
- Entregas parciales: rehacer los días.

**`docs/specs/04-misiones-semana.md`**
- Semana muestra la hora de cada tarea. Quitar "ni horas del día" de "No hay vista de mes ni horas del día" y de "Fuera de esta spec". La vista `semana` que leerá el asistente para Google Calendar ahora puede llevar horas.

**`docs/specs/05-contexto-alarmas.md`**
- Explicar la diferencia entre la hora de una tarea y su alarma (pregunta 1) y si un hábito puede sonar (pregunta 9).

**Specs nuevas**
- Una para Hábitos, una para Horas y vista por horas, una para Áreas y Perfil; o repartirlas en las existentes.

**`docs/AUDITORIA.md`**
- Bloque nuevo en "Cambios de Jesús": rechazó el prototipo en blanco y negro, eligió "Tarjetas suaves" y pidió horas, hábitos, vista por horas, áreas y perfil. Anotar que esto revierte tres exclusiones que Codex pidió mantener (bloques de tiempo, tareas que se repiten, hábitos) y su costo en días.
- Sección "Tercera ronda: pantallas" con esta auditoría y la de Codex.

**`README.md`**
- Fila 4 de la tabla ("Cómo se ve: colores, letra, íconos y el apartado Racha") y el párrafo "Estado".

**`AGENTS.md`**
- Sin cambios de texto. La regla 4 sigue valiendo; lo que cambia es la lista "Fuera por ahora" a la que apunta.

---

## 6. Lo que está bien y no debería tocarse

- **Hoy-lista, la tarjeta "Lo primero".** Una sola cosa grande, con su área, su hora, su misión y un botón "Hecha". Responde en tres segundos.
- **El camino para confirmar mañana.** Aviso amarillo "Planifica mañana" → Dia con lo anotado ya elegido ("2 de 3") → "Confirmar mi día". Dos toques, sin tocar el Inbox ni poner horas.
- **Inbox con Hoy · Mañana · Otro día.** Ícono y palabra, 107 × 44 cada uno, un toque para lo más común.
- **La hora siempre opcional.** "No es obligatoria", "Sin hora" como primera opción y las tareas sin hora arriba de la línea de tiempo, como pidió Jesús.
- **El texto de Hábitos.** "No cuentan en tus 3 tareas del día ni en la racha con Julio": se entiende a la primera.
- **Racha.** Número grande, quién falta, hasta qué hora, y el botón para planificar ahí mismo. No muestra tareas ni dice quién falló.
- **Semana.** Barra por área con sus cantidades, siete días en lista, hoy resaltado, días pasados resumidos en puntos. Sin vista de mes.
- **Alarma.** Pantalla completa, hora enorme, "Julio ya confirmó" y dos acciones.
- **Áreas.** Nombre, color e ícono en un solo lugar, con el aviso de qué pasa al eliminar.
- **Legibilidad.** Todo el texto por encima de 5 a 1, nada menor a 13 px, barra de abajo con ícono y palabra.
