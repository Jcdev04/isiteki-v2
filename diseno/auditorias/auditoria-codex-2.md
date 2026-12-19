# Auditoría de diseño de Isiteki v2

Revisé las 21 capturas, los documentos del producto y las dos auditorías anteriores. Tomé como referencia la versión 4 de `02-producto.md` y las decisiones que Jesús ya tomó.

## 1. Veredicto

**La app se siente fácil al empezar, pero todavía algo cargada al organizar.**  
Hoy en lista es la mejor pantalla. Abres la app y sabes por dónde empezar.  
La mayor fricción está en poner fecha, elegir tareas y cambiar el plan.  
Hay demasiadas explicaciones, botones repetidos y elementos que compiten por tu atención.  
**Aprobaría el estilo. Haría una última ronda de simplificación antes de programar.**

Mi impresión general es que Claude ha resuelto casi todos los problemas anteriores añadiendo cosas. Ahora toca revisar cuáles podemos quitar.

---

## 2. Las 10 mejoras que más ayudarían

Ordenadas por el impacto que creo que tendrían en el uso diario de Jesús.

### 1. Poner fecha debería sentirse mucho más fácil

**Pantalla 4 · ¿Cuándo?**

Es la pantalla que más me preocupa. Precisamente porque poner fecha fue una de las razones por las que Jesús abandonó Todoist.

Veo ocho opciones de fecha, cuatro de hora, cuatro de duración, una alarma, dos acciones finales y varias explicaciones.

Para alguien que solo quiere decir «esto va el sábado», es demasiado.

**Cambiaría la pantalla para que aparezca por partes.**

| Al abrir | Al elegir una hora |
|---|---|
| ¿Cuándo? | ¿Cuándo? |
| Los siete días y Otra fecha | Día elegido |
| Poner hora (opcional) | Hora |
| Guardar para el sábado 26 | Duración, con 1 hora marcada |
| Para después, sin fecha | Alarma |
| | Guardar para el sábado 26, 3:00 pm |

La duración y la alarma aparecen únicamente cuando tienen sentido.

Además, si entro desde «Poner hora» de una tarea que ya tiene fecha, abriría directamente la hora. El día ya está decidido.

**Una decisión fácil no debería parecer un formulario.**

### 2. Planificar mañana debería pedir menos lectura

**Pantalla 5 · Jueves 24**

La pantalla tiene buenas soluciones, pero explica demasiado cómo usarlas.

Actualmente aparecen:

- Tu plan · 2 de 3.
- Ya puedes confirmar.
- Dos números que funcionan como botones.
- Dos «Quitar».
- Una explicación de cómo funcionan.
- Un aviso sobre cuatro hábitos.
- Pendientes e Inbox.
- Ver 5 más.
- Anotar, Misión y Confirmar.

A las 11:40 pm, Jesús probablemente solo quiere terminar.

**Haría estos cambios.**

- «Tu plan · 2 de 3» → **«Tu plan · 2 elegidas»**.
- «Confirmar mi día» → **«Confirmar mañana»**.
- «Quitar» → **«Sacar del plan»**.
- Identificar la primera con «Lo primero».
- En las demás, ofrecer «Poner primera».
- Quitar el párrafo de instrucciones.
- Quitar la fila de hábitos de esta pantalla.

Las dos tareas ya elegidas y el botón de confirmar deben bastar para terminar.

### 3. El Inbox necesita menos botones y una forma evidente de eliminar

**Pantalla 3 · Inbox**

Cuatro tareas generan doce botones grandes. Con veinte tareas serían sesenta.

También ocurre algo importante. Jesús pidió poder limpiar el Inbox, pero mirando la pantalla solo parece posible asignar fechas.

**Conservaría Hoy, Mañana y Otro día**, porque son acciones frecuentes. Las haría visualmente más ligeras.

- Quitar los tres íconos repetidos dentro de cada tarjeta.
- Mantener botones de texto con suficiente espacio para tocarlos.
- Reducir la altura de cada tarjeta de unos 122 a 100–108 px.
- Añadir un menú discreto `⋯` junto al título para editar, cambiar área, mandar a Para después o eliminar.
- Al eliminar, ofrecer «Deshacer».

Esto también resuelve otro problema. Ahora hay que entrar a «Otro día» para decir que precisamente no quieres elegir un día.

### 4. Hoy debe tener una sola protagonista

**Pantalla 1 · Hoy en lista**

La tarjeta de «Lo primero» funciona muy bien.

Abajo, en cambio, encuentro las demás tareas, las anotadas, los hábitos, una misión, una tarjeta amarilla, el campo de captura y cinco pestañas.

Todo entra. Pero casi todo intenta llamar mi atención.

**Mantendría grande la primera tarea y bajaría el volumen del resto.**

- Las otras dos tareas dentro de una sola tarjeta blanca, separadas por una línea.
- Hábitos en una fila más discreta.
- Misión como la línea que ya existe.
- «Planifica mañana» en una fila sencilla durante el día.
- Recuperar la tarjeta amarilla cuando se acerque la hora de planificar o Julio ya haya confirmado.

A las 9 de la mañana quiero empezar el bot. A las 9:30 de la noche quiero preparar mañana.

La pantalla puede acompañar esos dos momentos.

### 5. La vista por horas debería enseñar más horas

**Pantalla 2 · Hoy por horas**

La agenda empieza aproximadamente en el píxel 308. Quedan unos 395 px para mirar el horario antes del campo de captura.

Casi media pantalla se consume antes de llegar al calendario.

Además, «Poner hora» ocupa casi tanto espacio como el nombre de cada tarea sin hora.

**Cambiaría lo siguiente.**

- Conservar «Lo primero» fijo arriba.
- Juntar las dos tareas sin hora en una sola tarjeta.
- Cambiar los botones grandes «Poner hora» por un reloj con un pequeño `+`.
- Permitir plegar «Sin hora · 2» con una flecha.
- Abrir la agenda cerca de la hora actual.
- Mantener una entrada compacta a «Planificar mañana».

Los bloques de media hora miden alrededor de 25 px de alto en el diseño. Probaría una escala algo mayor para poder tocarlos cómodamente.

Quiero que esta pantalla se sienta como mirar mi día.

### 6. Reemplazar una tarea debería ser más directo

**Pantalla 17 · Plan lleno**

La solución existe y es buena. La simplificaría.

En lugar de:

> Tu plan de hoy está lleno  
> Para meter Responder a Víctor, elige cuál sale. La que salga queda anotada para hoy.

Pondría:

**¿Qué tarea reemplazas?**

Entra «Responder a Víctor».

Después, las tres tareas actuales, cada una con una acción **«Sacar»**.

Al pie:

> La tarea que saques seguirá anotada para hoy.

Y una acción secundaria:

**Solo anotar para hoy**

Quitaría «Mejor no». Suena a cancelar, aunque en realidad guarda la tarea.

Después del cambio mostraría brevemente «Responder a Víctor está en tu plan · Deshacer».

### 7. Los hábitos deben reconocerse incluso después de marcarlos

**Pantallas 1, 9, 10 y 18**

En Hoy, antes de marcar un hábito, veo una persona caminando o un libro.

Después de marcarlo, el ícono desaparece y queda un check de color.

Si Jesús tiene tres hábitos personales, los tres podrían terminar siendo círculos morados idénticos. ¿Cuál marcó por error?

**Conservaría el ícono del hábito y añadiría un check pequeño al completarlo.**

También resolvería de dónde salen esos íconos. Nuevo hábito permite elegir un área, pero no permite elegir la gota, el libro o la persona caminando.

Mi propuesta más sencilla es ofrecer un ícono opcional al crear el hábito, dentro de una opción secundaria. Si Jesús no lo toca, se utiliza el del área.

Y probaría la fila con seis hábitos reales. Con el espacio actual, el título y seis botones de 44 px quedarían demasiado apretados.

### 8. Semana debería ayudar a entender lo que viene

**Pantalla 7 · Semana**

Es una de las pantallas más completas, aunque tiene información repetida.

El lunes muestra seis puntos y dice «6 hechas». El martes vuelve a mostrar seis puntos y dice «6 hechas · 1 pendiente».

La barra superior ya explica el reparto por áreas.

**Quitaría los puntos individuales de los días pasados.**

Quedaría algo así:

| Día | Resumen |
|---|---|
| Lun 21 | 6 hechas |
| Mar 22 | 6 hechas · 1 pendiente |
| Hoy 23 | Las tres elegidas y sus horas |
| Jue 24 | Las tareas previstas |
| Vie 25 | ☆ Entregar el bot |
| Sáb 26 | ☆ Cumpleaños de Juan |
| Dom 27 | Libre |

Mantendría la barra superior por áreas.

Ganamos espacio para lo que Jesús necesita al revisar la semana. Saber qué compromisos vienen y dónde todavía cabe algo.

### 9. Racha debe cambiar de mensaje cuando ya se cumplió

**Pantallas 8 y 16 · Racha**

La racha de seis a siete está bien resuelta. El historial también.

Pero cuando ambos ya confirmaron, la tarjeta amarilla sigue diciendo:

> Sube cuando los dos confirman su mañana. Tienen hasta las 11:59 pm.

Ya lo hicieron. Sobra seguir recordándoles la obligación.

En ese momento pondría:

**🔥 7 días juntos**  
**Mañana listo**  
Jueves 24 de diciembre

Debajo, Jesús y Julio con sus horas de confirmación.

Eliminaría la tarjeta verde adicional. La celebración puede vivir dentro de la tarjeta principal.

La pantalla debería transmitir «ya está».

### 10. El estado sin conexión tiene que ser más preciso

**Pantalla 20 · Sin conexión**

El aviso actual dice:

> Sin conexión. Puedes ver y anotar; lo demás se guarda cuando vuelva.

Esto deja una duda peligrosa. Si Jesús confirma mañana a las 11:55 pm sin internet, ¿ya cuenta para la racha?

Propondría separar los mensajes.

Al perder conexión:

> **Sin conexión. Puedes seguir anotando.**

Si intenta confirmar y necesita conexión:

> **Tu plan está guardado en el teléfono. Falta confirmar con conexión.**

Si el producto permite enviar la confirmación después, debe quedar claro cuándo cuenta para la racha.

Nunca mostraría «Mañana listo» mientras eso siga sin confirmarse.

---

## 3. Qué quitaría

Aquí voy a ser más agresivo. Son elementos que quitaría o dejaría ocultos hasta que hagan falta.

| # | Pantalla | Qué quitaría |
|---|---|---|
| 1 | Hoy en lista | Las tarjetas separadas de las dos tareas secundarias. El protagonismo permanente del amarillo. El reloj repetido si la hora ya se entiende. |
| 2 | Hoy por horas | Los dos botones enormes de «Poner hora». La repetición de «Lo primero» dentro del bloque si ya está fijo arriba. |
| 3 | Inbox | Los doce íconos de los botones de fecha. Parte del espacio interior de las tarjetas. |
| 4 | ¿Cuándo? | «No es obligatoria», «Para verla en la vista por horas» y los controles de duración y alarma antes de elegir hora. |
| 5 | Planificar | El párrafo de instrucciones, la fila de hábitos y el contador que hace parecer incompleto un plan válido de dos tareas. |
| 6 | Para después | «Aquí no estorban ni piden nada. Vuelven cuando tú quieras». |
| 7 | Semana | Los puntos individuales de los días pasados. Las sombras de cada día si se agrupan en una tarjeta. |
| 8 | Racha | La segunda aparición de las 11:59 pm y los avatares si se necesita espacio. |
| 9 | Hábitos | El párrafo completo de cuatro líneas al final. Dejaría una sola frase. |
| 10 | Nuevo hábito | «Algo que quieres repetir», «No es obligatoria» y la explicación permanente sobre las tres tareas. |
| 11 | Misión | La estrella grande de arriba a la derecha, los maletines repetidos si todos los pasos son de Trabajo y el reloj junto a fechas sin hora. |
| 12 | Perfil | «Tu cuenta y ajustes», «Tema · Claro», el título «App» si solo queda cerrar sesión y las flechas de datos que no se editan. |
| 13 | Áreas | Los conteos semanales de esta pantalla de edición y la advertencia permanente de eliminación. |
| 14 | Alarma | El recuadro blanco del despertador y la forma de botón de «Llevan 6 días juntos». |
| 15 | Entrar | Nada importante. |
| 16 | Racha lista | La explicación de cómo se gana la racha, el plazo vencido como recordatorio y la tarjeta verde separada. |
| 17 | Plan lleno | El título largo, «Para meter», «Mejor no» y la tarjeta repetida detrás de la hoja. |
| 18 | Listo por hoy | Las tres tarjetas completas de tareas tachadas. Las dejaría plegadas. |
| 19 | Hoy sin plan | «Toma menos de un minuto», el sol grande decorativo y el párrafo largo sobre la racha perdida. |
| 20 | Sin conexión | «Lo demás se guarda cuando vuelva». Es demasiado ambiguo. |
| 21 | Entrar con código | «Paso 2 de 2». Es información prescindible en un recorrido tan corto. |

**La mayor oportunidad de simplificación está en quitar explicaciones.**

Cuando una pantalla necesita explicar cómo funciona un botón, primero intentaría cambiar el botón.

---

## 4. Pantalla por pantalla

### 01 · Hoy en lista — Muy buena

Manda «Probar el bot con datos reales». Eso es exactamente lo que Jesús necesita al despertar.

Juntaría las otras dos tareas y haría más discreta la parte inferior. La tarjeta principal no la tocaría.

### 02 · Hoy por horas — Necesita ajustes

Manda correctamente «Lo primero», pero las tareas sin hora ocupan demasiado espacio.

Compactaría esa sección y distinguiría mejor un hábito de una tarea dentro del horario.

### 03 · Inbox — Demasiadas decisiones visibles

Mandan los botones de fecha casi tanto como las tareas.

Quitaría íconos repetidos, reduciría la altura de las tarjetas y haría evidente cómo eliminar algo.

### 04 · ¿Cuándo? — La que más simplificaría

Manda la cantidad de opciones. Cuesta saber cuánto tengo que completar para salir.

Mostraría primero la fecha y dejaría que la hora, duración y alarma aparezcan progresivamente.

### 05 · Planificar mañana — Buena base

Mandan las dos tareas elegidas y el botón de confirmar. Bien.

Sobran instrucciones y decisiones secundarias. Haría especialmente evidente cuál será la primera tarea de mañana.

### 06 · Para después — Casi lista

Mandan las cosas que Jesús decidió dejar para otro momento.

Cambiaría «Volver al Inbox» por «Al Inbox», mantendría «Poner fecha» y quitaría el párrafo final.

### 07 · Semana — Buena, algo ocupada

Manda el avance semanal y se reconoce claramente el día actual.

Quitaría los puntos repetidos de los días anteriores y aprovecharía el espacio para las próximas tareas y misiones.

### 08 · Racha — Buena

Mandan los seis días juntos. Se entiende quién falta y qué hacer.

Mostraría las 11:59 pm una sola vez. El historial de siete días está bien.

### 09 · Hábitos — Demasiada explicación

Mandan los cuatro hábitos y sus círculos. La semana se entiende razonablemente bien.

Reduciría el texto inferior a «Se repiten solos y no cuentan para tu plan ni tu racha».

### 10 · Nuevo hábito — Sencilla

Mandan el nombre y la frecuencia. Está bien organizada.

Quitaría textos redundantes y permitiría guardar sin tener que escoger un área, usando «Sin área» cuando corresponda.

### 11 · Misión — Buena

Mandan la fecha y los pasos. La diferencia entre prepararse y cumplir la misión se entiende.

Quitaría la estrella decorativa superior. Mostraría «Marcar misión cumplida» cuando llegue el día de la misión, tal como establece el producto.

### 12 · Perfil — Tiene ajustes de más

Mandan los ajustes, aunque algunas filas parecen ofrecer opciones que todavía no existen.

Quitaría «Tema · Claro». Julio puede aparecer como información, sin una flecha que parezca permitir cambiarlo.

### 13 · Áreas — Dos pantallas metidas en una

Mandan a la vez la lista de áreas y el formulario de edición.

Abriría «Editar Tindivo» en una hoja inferior. La advertencia sobre eliminar aparecería al tocar «Eliminar área», con las cantidades reales afectadas.

### 14 · Alarma — Muy buena

Mandan la hora y «Planificar ahora». El mensaje sobre Julio es un empujón real.

Reduciría los adornos. A partir de las 11:30 pm quitaría «Recordarme en 30 minutos» para evitar que Jesús pierda el plazo.

### 15 · Entrar — Excelente

Una identidad, una frase, un campo y una acción.

**No la tocaría.** Es un buen ejemplo de la sencillez que buscaría en las demás pantallas.

### 16 · Racha con mañana listo — Buena recompensa

Mandan los siete días y los dos checks verdes.

Cambiaría el contenido de la tarjeta amarilla para celebrar el resultado. Ya no hace falta explicar la regla ni recordar la hora límite.

### 17 · Plan lleno — Correcta, demasiado hablada

Mandan las tres opciones de reemplazo.

Cambiaría el título por «¿Qué tarea reemplazas?» y la última acción por «Solo anotar para hoy». Mantendría visibles las horas.

### 18 · Listo por hoy — Buena idea, demasiado contenido

Manda el mensaje verde, pero inmediatamente después volvemos a ver una lista completa de trabajo.

Dejaría el mensaje, «Ver 3 tareas hechas», los hábitos y la posibilidad de preparar mañana. Recuperaría la línea de la próxima misión.

### 19 · Hoy sin plan — Mejorable en el tono

Manda «Hoy no tiene plan», seguido de un recordatorio de que se perdió la racha.

Cambiaría el título a **«Elige por dónde empezar»**. Mantendría «Planificar hoy» y una frase discreta sobre la posibilidad de comenzar otra racha esta noche.

### 20 · Sin conexión — Necesita precisión

El aviso oscuro compite con la primera tarea y promete algo que no queda suficientemente claro.

Reduciría su tamaño, explicaría qué se guardó y mantendría la próxima misión visible si sus datos ya están disponibles.

### 21 · Entrar con código — Bien resuelta

Mandan los seis espacios del código.

El botón «Entrar» parece activo con solo tres números escritos. Lo mostraría desactivado hasta completar los seis y permitiría pegar el código completo de una vez.

---

## 5. Coherencia entre pantallas

### A. Las palabras cambian demasiado

Usaría siempre las mismas palabras para la misma acción.

| Ahora | Usaría |
|---|---|
| Planifica mañana / Planificar mañana | Planificar mañana |
| Confirmar mi día | Confirmar mañana / Confirmar hoy |
| Quitar / Sale | Sacar del plan |
| Dejar para después, sin fecha | Para después, sin fecha |
| Otra / Otro día | Otra fecha |
| Dura | Duración |
| No es obligatoria | Opcional |
| Volver al Inbox / Al Inbox | Al Inbox |
| Sin confirmar todavía | Sin confirmar |
| 3 cosas sin fecha | 3 sin fecha |
| La que salga queda anotada para hoy | Seguirá anotada para hoy |

También evitaría «meter», «sale» y «Mejor no». Son expresiones naturales al conversar, pero poco precisas para botones que cambian datos.

### B. Hay demasiadas formas de botón

Veo botones negros, azules, grises, blancos con sombra, blancos con borde, textos subrayados y textos sin borde.

Reduciría el sistema a tres formas principales.

| Tipo | Aspecto | Ejemplo |
|---|---|---|
| Acción principal | Fondo oscuro, texto blanco | Confirmar mañana |
| Acción secundaria | Fondo gris claro, texto oscuro | Poner hora |
| Acción discreta | Solo texto | Ver 5 más |

El rojo queda reservado para eliminar o avisar de un problema.

Conservaría las casillas de colores para tareas y los círculos para hábitos. Esa diferencia sí ayuda.

### C. Hay demasiada letra gruesa

En varias pantallas están en negrita el título, la tarea, la hora, el área, los botones y las explicaciones.

Cuando todo destaca, cuesta encontrar lo importante.

Probaría esta escala en el diseño de 390 px.

| Elemento | Tamaño propuesto |
|---|---:|
| Título de pantalla | 28–30 px |
| Tarea principal de Hoy | 25–26 px |
| Nombre de tarea | 16 px |
| Botón principal | 17 px |
| Botón secundario | 14–15 px |
| Hora, área y texto de apoyo | 14 px |

Mantendría Plus Jakarta Sans. Usaría menos peso en los textos secundarios, sin reducir demasiado su tamaño.

### D. Los datos de ejemplo necesitan algunos ajustes

| Comprobación | Resultado |
|---|---|
| Miércoles 23 de diciembre de 2026 | Correcto |
| Jueves 24 como mañana | Correcto |
| Entregar el bot el viernes 25, en dos días | Correcto |
| Semana por áreas | Correcto. 7 + 4 + 2 + 1 = 14 |
| Semana por días | Correcto. 6 + 6 + 2 = 14 |
| Cuatro hábitos, dos hechos | Correcto |
| Racha de seis y después siete | Correcto |
| Hora de la alarma y Perfil | Correcto |
| Misión del bot con un paso de tres | Correcto |

Todavía veo estos detalles:

- **Hoy por horas.** Hay tres elementos tachados, pero uno es el hábito de tomar agua. El total de dos tareas hechas cuadra. Visualmente cuesta distinguirlo.
- **Hoy listo.** Desaparece «Entregar el bot», aunque completar las tres tareas no significa haber entregado la misión.
- **Sin conexión.** También desaparece la misión. Perder internet no debería cambiar lo que Jesús recuerda que tiene pendiente.
- **Misión.** El botón de cumplimiento aparece disponible dos días antes de la entrega.
- **Hábitos.** «Revisar números de Tindivo» utiliza una moneda naranja. Esa misma moneda representa Finanzas en otras pantallas.
- **Nuevo hábito.** Se muestran íconos de hábitos que no se pueden escoger en el formulario.
- **Perfil.** «Tema · Claro» parece ofrecer un modo oscuro que está fuera del producto actual.
- **Planificar hoy.** Conviene dibujar también esta variante. El ejemplo disponible de planificación corresponde a mañana. Debe quedar evidente que planificar hoy ya no recupera la racha de ayer.

No considero contradictorio que Racha muestre una confirmación nocturna y Horas muestre las 10:15 am. Pueden representar momentos distintos del mismo día.

### E. Las zonas que se tocan

Hay varios elementos cuyo dibujo es pequeño. Eso no significa necesariamente que toda su zona táctil lo sea.

Mantendría una superficie de toque de al menos **48 × 48 dp** en Android, aunque el ícono visible sea menor.

Probaría especialmente:

- Los hábitos de Hoy cuando haya seis.
- Las tareas de media hora en la agenda.
- Dos tareas que coincidan a la misma hora.
- Los números para elegir la primera tarea.
- Los botones de hora y de sacar del plan.
- Las opciones de color e ícono en Áreas.

---

## 6. Dónde no estoy de acuerdo con Claude

Hay decisiones de la auditoría anterior de Claude y del diseño actual que yo resolvería de otra manera.

### 1. Poner una casilla dentro de cada bloque horario

Claude propuso una casilla en cada bloque y aumentar considerablemente su altura.

No lo haría. Una tarea de media hora podría acabar ocupando visualmente el espacio de una hora. Además, aparecerían demasiadas casillas.

**Mi alternativa:** tocar el bloque abre la tarea con «Hecha», «Cambiar hora» y «Otro día». La primera tarea conserva su botón directo arriba.

### 2. Que el botón principal cambie de color según el área

Claude propuso que «Hecha» sea naranja para Tindivo, morado para Personal y así sucesivamente.

Prefiero que el botón principal sea siempre oscuro. El área ya tiene su ícono, nombre y color.

Así Jesús aprende que el botón oscuro es la acción principal en toda la app. El verde de Finanzas tampoco se confunde con el verde de éxito.

### 3. Guardar inmediatamente al tocar una fecha

Claude propuso que tocar un día guarde y cierre la hoja.

Es rápido, pero Jesús también quiere poder poner hora y duración. Si al tocar sábado la hoja desaparece, puede quedarse pensando cómo añadir la hora.

**Mi alternativa:** elegir el día, ofrecer «Poner hora» y conservar un único botón de guardar con el resultado escrito.

### 4. Utilizar únicamente el ícono del área para los hábitos

Entiendo la ventaja de escribir menos código.

Pero tomar agua, caminar y leer pertenecen a Personal. Si los tres muestran un corazón morado en Hoy, dejan de reconocerse.

Mantendría una identidad visual sencilla para cada hábito, especialmente en la fila de Hoy.

### 5. Mantener siempre el aviso amarillo de planificación

Claude le da importancia permanente en las dos vistas de Hoy.

Yo le daría importancia según el momento. Por la mañana lo dejaría discreto. Por la noche recuperaría el amarillo y el mensaje sobre Julio.

Se conserva el empujón cuando más sirve.

### 6. Mostrar hasta cinco candidatas al planificar

Claude proponía enseñar cinco antes de «Ver más».

Prefiero las tres actuales, pero cambiaría cuáles aparecen primero en un día laboral.

En el ejemplo se ven renovar un dominio, ordenar el escritorio y pedir una factura. **Responder a Víctor queda escondida**, precisamente cuando Jesús explicó que suele distraerse del trabajo.

Mostraría primero las tareas ya anotadas para el día. Entre las demás candidatas, daría visibilidad a Trabajo antes que a las personales.

Sin añadir filtros ni nuevas prioridades.

### 7. Conservar todas las explicaciones de Hábitos

Claude valoró positivamente el párrafo que explica las reglas.

Estoy de acuerdo con el contenido. No con leerlo todos los días.

Lo explicaría al crear el primer hábito. Después dejaría una frase corta o ninguna.

---

## 7. Lo que no tocaría

Estas son las decisiones que considero especialmente acertadas.

- **La tarjeta «Lo primero».** Es el corazón de la app.
- **La captura «¿Qué tienes en la cabeza?»**. Suena natural y da permiso para escribir cualquier cosa.
- **La ubicación fija de la captura.** Jesús no tiene que buscar dónde anotar.
- **La posibilidad de confirmar mañana con dos tareas ya elegidas.** Es fundamental para las noches con poco tiempo.
- **El límite de tres elegidas.** Protege a Jesús de querer hacerlo todo.
- **Las tareas anotadas que quedan plegadas.** Permiten guardar cosas sin convertirlas en obligaciones.
- **La separación entre tareas y hábitos.**
- **La posibilidad de poner hora sin activar una alarma.**
- **La alarma a pantalla completa.** Es uno de los motivos reales para volver a abrir la app.
- **La racha privada con Julio.** No enseña tareas ni culpa a quien falló.
- **La barra semanal por áreas.** Responde una pregunta importante sin pedir registro de horas.
- **Las misiones con fecha y pasos.**
- **El mensaje «Listo por hoy».** Es una de las ideas más valiosas del producto.
- **Las cinco pestañas y la barra plana.**
- **El estilo Tarjetas suaves, la tipografía y la paleta clara.**

---

## Mi recomendación final para Jesús

Hay una pregunta que utilizaría para decidir si el diseño ya está listo.

**¿Podrías usar Isiteki un día entero teniendo mucho trabajo, poco tiempo y ninguna gana de organizarte?**

Haría estas cinco pruebas en el teléfono antes de aprobar el diseño definitivo.

| Situación | Objetivo |
|---|---|
| Se me ocurre algo mientras trabajo | Anotarlo en menos de 5 segundos, sin elegir nada más. |
| Abro la app al despertar | Saber qué hacer en 3 segundos. |
| Son las 11:45 pm y tengo 20 cosas en el Inbox | Confirmar mañana en menos de un minuto. |
| Víctor me pide algo urgente con el plan lleno | Reemplazar una tarea sin reorganizar las demás. |
| Termino lo que elegí | Poder cerrar la app tranquilo, aunque queden cosas anotadas. |

Son objetivos de prueba. Las capturas permiten evaluar el diseño, pero no comprobar esos tiempos ni el comportamiento real de los botones.

**Mi mayor preocupación sigue siendo que Isiteki termine convirtiéndose en otra cosa que Jesús tenga que administrar.**

El diseño ya tiene suficiente personalidad. También tiene suficientes funciones. Dedicaría la siguiente ronda exclusivamente a quitar trabajo de las manos de Jesús.

No modifiqué ningún archivo.