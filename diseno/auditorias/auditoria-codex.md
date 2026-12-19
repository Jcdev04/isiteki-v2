## 1. Veredicto

**Aprobaría el estilo de Tarjetas suaves. Todavía no aprobaría todas las pantallas para programar.**  
Hoy-lista resuelve muy bien el problema principal. Se entiende enseguida que toca probar el bot y mañana se puede preparar en dos toques con los datos del ejemplo.  
El mayor riesgo es que la vista por horas y los hábitos vuelvan a convertir Isiteki en una agenda que Jesús tenga que administrar.

Revisé los 13 documentos solicitados, las 14 capturas individuales, las tres hojas de conjunto y los HTML correspondientes. Las medidas son del diseño a 390 × 844 px. Los HTML entregados son principalmente estáticos, así que pude evaluar la navegación prevista, pero no cronometrar una prueba real de uso.

## 2. Hallazgos

### Graves

**1. Hoy-horas · Se pierde la prioridad del día.**

En Lista manda «Probar el bot con datos reales». En Horas, lo primero que encuentro es «Llamar al banco» y «Ordenar el escritorio». Además, una es elegida y la otra solamente está anotada, pero se ven iguales.

**Propongo** mantener una línea fija arriba con «Lo primero · Probar el bot», distinguir las elegidas de las anotadas y dejar Lista como vista inicial.

**2. Hoy-horas · Desaparecen compromisos fuera del horario visible.**

La agenda empieza a las 8 am y termina a las 5 pm. Tomar agua a las 7 am y leer a las 9:30 pm quedan fuera. El HTML tiene una cuadrícula fija de 440 px sin desplazamiento interno.

Jesús podría creer que tiene libre la noche.

**Propongo** una agenda desplazable que abra cerca de la hora actual y permita consultar todo el día. «Sin hora» debe seguir accesible.

**3. Día · Falta poder anotar una tarea nueva.**

Si Jesús está preparando el jueves y recuerda algo, tiene que salir de la pantalla. Tampoco aparece «★ Misión este día».

Esto devuelve la fricción de pensar dónde guardar cada cosa.

**Propongo** añadir «+ Anotar para el jueves» y una acción secundaria «★ Crear misión». Mantener Confirmar siempre accesible abajo.

**4. Día · No se entiende cómo elegir lo primero.**

Se ven los números 1 y 2, pero nada indica que puedan cambiarse. «Quitar» tampoco explica si elimina la tarea o simplemente la deja fuera del plan.

**Propongo** permitir tocar una tarea elegida para ponerla primera y mostrar una pista breve. «Quitar» debe dejarla anotada en ese día.

**5. Inbox y Hoy · Falta resolver el imprevisto con el día lleno.**

Hoy ya tiene tres elegidas. Si Jesús toca «Hoy» en «Responder a Víctor», ninguna captura muestra qué sucede.

Es uno de los casos que más importan por el problema original de Jesús.

**Propongo** una hoja «¿Cuál sale de tu plan?» con las tres elegidas. Un toque reemplaza la seleccionada, que permanece anotada para hoy. Las demás conservan su orden y hora.

**6. Día y Racha · La confirmación termina en un estado incorrecto.**

«Confirmar mi día» lleva a Racha, donde Jesús sigue pendiente y aparecen seis días. Con Julio confirmado, deberían aparecer siete.

El recorrido visual es corto, pero falta la recompensa que demuestra que funcionó.

**Propongo** diseñar y conectar el estado «Mañana listo ✓», con la hora de Jesús y los siete días juntos. Conservar también el caso en que todavía falta Julio.

**7. Alarma · Falta la información más urgente.**

La pantalla dice que Julio confirmó y que llevan seis días, pero omite la hora límite de las 11:59 pm.

**Propongo** mostrar «Tienes hasta las 11:59 pm» debajo del título. Desde las 11:30 pm, retirar «Recordarme en 30 minutos». Si la alarma cruza medianoche, debe abrir la fecha original y explicar que ya venció la racha.

**8. Hoy-lista · No se pueden marcar los hábitos directamente.**

Los cuatro círculos parecen botones individuales. En el HTML son imágenes dentro de un único enlace que abre Hábitos.

Eso obliga a cambiar de pantalla para una acción cotidiana muy sencilla.

**Propongo** que cada círculo permita marcar o deshacer y que tocar el título abra Hábitos. Para evitar errores, mostrar el nombre del hábito al completar.

### Medios

**9. Cuando · No se puede crear el horario de la tarea principal del ejemplo.**

Probar el bot dura 90 minutos. El selector ofrece 30 minutos, una hora y dos horas. Caminar 20 minutos tampoco encaja en esas duraciones.

**Propongo** añadir «Otra duración» y ofrecer 30 minutos por defecto. Ocultar la duración mientras esté seleccionada «Sin hora».

**10. Cuando · Se mezclan tres decisiones y falta distinguir la alarma.**

Para cambiar una fecha aparecen día, hora y duración. Tampoco queda claro si poner una hora hará sonar el teléfono.

Esta diferencia importa especialmente para Jesús, porque las alarmas son uno de sus motivos para usar la app.

**Propongo** conservar la fecha como decisión principal, dejar «Sin hora» por defecto y ofrecer «Activar alarma» como opción independiente al editar la tarea.

**11. Hoy-horas · Los bloques tienen menos posibilidades que las tareas sin hora.**

Una tarea sin hora tiene un control para completarla y otro para programarla. Un bloque con hora no tiene una acción visible equivalente. También desaparece «Planifica mañana».

**Propongo** que tocar cualquier bloque abra una hoja pequeña con «Hecha», «Cambiar hora» y «Otro día». Mantener un acceso compacto a la planificación de mañana.

**12. Día · El tercer espacio parece una invitación a llenarlo.**

Con dos tareas el plan ya es válido. El rectángulo punteado «Puedes elegir una más» hace que parezca incompleto y que se pueda tocar.

**Propongo** eliminar ese rectángulo y cambiar el encabezado por «2 de 3 · Ya puedes confirmar». Basta con conservar las candidatas debajo.

**13. Día · Faltan candidatas sin explicación.**

El Inbox tiene cinco tareas, pero solo dos aparecen al planificar mañana. No aparece «Responder a Víctor». Tampoco se ve la pendiente del martes que indica Semana.

**Propongo** mostrar primero algunas candidatas y una fila «Ver todas». El plan y el botón de confirmar deben quedar independientes de esa lista.

**14. Hoy y Misión · La próxima entrega depende demasiado de la tarea principal.**

Hoy se sabe que el bot se entrega el viernes porque la primera tarea pertenece a esa misión. Cuando Jesús la complete, podría perder de vista la entrega.

**Propongo** conservar una línea independiente «☆ Entregar el bot · viernes · en 2 días», incluso cuando ninguno de sus pasos sea lo primero.

**15. Racha · El historial no permite comprobar los seis días.**

Solo aparecen cuatro fechas. Faltan el miércoles 23, sábado 19 y viernes 18 si se toma como referencia el día planificado. Además, no se indica para qué fecha está confirmando Julio.

El texto superior dice «antes de las 11:59 pm», mientras que la regla permite confirmar hasta las 11:59:59 pm.

**Propongo** mostrar «Para mañana · jueves 24», las siete fechas consecutivas y usar siempre «hasta las 11:59 pm». Conservar el reinicio sin señalar culpables.

**16. Hábitos · Los pendientes también llevan un check.**

Caminar y Leer tienen un check dentro de un círculo vacío. Los hábitos hechos tienen un check dentro de un círculo lleno. Hay que interpretar el fondo para entender la diferencia.

**Propongo** círculo vacío para pendiente y círculo lleno con check para hecho. Usar el mismo lenguaje visual que en las tareas.

**17. Hábito nuevo · Se pide elegir dos veces la frecuencia.**

Aparecen seleccionados «Todos los días» y los siete días individuales. También se muestran dos letras M consecutivas.

**Propongo** desplegar los días individuales únicamente al tocar «Elegir días» y usar Lu, Ma, Mi, Ju, Vi, Sá y Do. Nombre y frecuencia deberían bastar para guardar.

**18. Semana · Una tarea está cortada y algunos días no se pueden abrir.**

«Probar el bot con datos real…» queda truncada. En el HTML únicamente miércoles, jueves y viernes tienen enlaces, y el viernes abre directamente la misión.

Jesús necesita poder abrir cualquier fecha, incluso el domingo vacío.

**Propongo** permitir dos líneas de título cuando haga falta. Tocar la fecha abre el día y tocar una misión abre su detalle.

**19. Perfil y Áreas · Faltan las consecuencias de algunas acciones.**

«Alarma para planificar» abre la pantalla de alarma sonando. «Nueva» abre de nuevo Áreas con Tindivo en edición. Al eliminar un área se explica qué pasa con las tareas, pero faltan hábitos y misiones.

**Propongo** utilizar el selector de hora para el ajuste, reutilizar el formulario vacío para crear áreas y explicar el efecto de eliminarlas sobre todos los elementos relacionados.

**20. Varias pantallas · Hay zonas táctiles pequeñas.**

Medí los controles en los HTML.

| Elemento | Tamaño |
|---|---:|
| Colores de Áreas | 40 × 40 px |
| Enlaces de hora en Día | 20 px de alto |
| Círculos de hábitos en Hoy | 36 × 36 px, actualmente informativos |
| Bloques cortos de Hoy-horas | 20 px de alto |
| Botones rápidos del Inbox | 44 px de alto |
| Botones principales | 52–58 px de alto |

**Propongo** reservar 48 × 48 dp táctiles en Android, aunque el dibujo sea menor. En la agenda, ampliar la escala o abrir el detalle desde toda la fila correspondiente.

**21. Todas · Falta comprobar el diseño cuando el contenido crece.**

Los HTML tienen un marco fijo de 390 × 844 y ocultan el desbordamiento. Las cinco tarjetas del Inbox ya ocupan prácticamente todo el espacio disponible. Con veinte tareas, letra ampliada o teclado abierto hay riesgo de perder controles.

**Propongo** probar 360 px de ancho, títulos largos, letra ampliada, veinte capturas y teclado abierto. El contenido debe desplazarse sin esconder la acción principal.

### Menores

**22. Hábitos · Los días futuros se parecen demasiado a los días incumplidos.**

El gris de los contornos tiene un contraste de apenas 1,30 a 1 sobre blanco. Los días pasados sin completar y los futuros exigen mirar con atención.

**Propongo** diferenciar claramente hecho, omitido, hoy y futuro. Evitar que un día que todavía no llega parezca un incumplimiento.

**23. Hoy-lista y Hoy-horas · Los ejemplos mezclan momentos distintos.**

El HTML de Horas identifica la hora actual como 10:15 am. Al cambiar a Lista, Julio ya confirmó un plan que Racha sitúa a las 8:55 pm. Semana indica dos tareas hechas y en Horas solo se identifica una.

**Propongo** preparar un ejemplo de mañana y otro de noche, con datos compartidos dentro de cada escenario.

**24. Navegación · Hábitos tiene tres accesos.**

Se llega desde Hoy, desde su pestaña propia y desde Perfil. Cinco pestañas caben en esta captura, aunque Hábitos empieza a tener tanto protagonismo como planificar.

**Propongo** conservar por ahora la pestaña para probarla y quitar el acceso duplicado de Perfil. Si Jesús termina marcando todo desde Hoy, reevaluaría la quinta pestaña después de una semana.

### Comprobación visual

La nueva paleta funciona bien. Calculé estos contrastes a partir de los colores de los HTML.

| Combinación | Contraste |
|---|---:|
| Texto principal sobre blanco | 17,74 a 1 |
| Texto secundario sobre blanco | 7,54 a 1 |
| Texto secundario sobre gris de fondo | 6,54 a 1 |
| Texto de la alarma sobre amarillo | 11,66 a 1 |
| Blanco sobre el botón azul | 6,70 a 1 |
| Azul sobre el bloque azul claro | 5,39 a 1 |

No encontré texto por debajo de 13 px ni palabras encimadas en las catorce capturas. Hay bastante texto de 13 px, especialmente en Horas, Semana y Hábitos. Subiría a 14 px las etiquetas que contienen información necesaria para decidir.

### Comprobación de los datos

| Dato | Resultado |
|---|---|
| Miércoles 23 y semana del 21 al 27 de diciembre de 2026 | Correcto |
| Viernes 25, entrega del bot en dos días | Correcto |
| Tres elegidas y dos anotadas adicionales en Hoy | Correcto |
| Dos elegidas para mañana | Correcto |
| Cuatro hábitos, dos completados | Correcto |
| Semana y Áreas | Correcto. 7 + 4 + 2 + 1 = 14 |
| Tareas hechas por día | Correcto. 6 + 6 + 2 = 14 |
| Misión del bot | Correcto. Uno de tres pasos completados |
| Alarma de planificación y Perfil | Correcto. 9:30 pm |
| Historial de Racha | Incompleto |
| Hora actual entre las dos vistas de Hoy | Inconsistente |

### Estados que faltan

**Imprescindibles antes de aprobar el recorrido principal**

- Hoy sin planificar, mañana confirmado y «Listo por hoy».
- Plan con cero, una y tres elegidas. Reemplazo con el plan lleno.
- Completar, deshacer y cambiar lo primero.
- Inbox vacío, con veinte tareas y captura con teclado abierto.
- Sin conexión, captura pendiente de envío y error al confirmar. Nunca mostrar una confirmación falsa.
- Racha con ambos confirmados, Julio pendiente y plazo vencido.
- Alarma después de las 11:30 pm, después de medianoche y permisos denegados.
- Misión de hoy, vencida y sin pasos.
- Introducir el código de acceso, código incorrecto y reenviar.
- Hábitos vacíos, editar un hábito existente y dejar de repetirlo.
- Modo oscuro, al menos en Hoy, Día, Racha y Alarma antes de cerrar la paleta.

**Puede esperar para una segunda revisión**

- Variantes oscuras del resto de pantallas.
- Personalización adicional del perfil.
- Más colores e íconos de áreas.
- Animaciones de recompensa y transiciones.
- Resúmenes adicionales del historial de hábitos.

## 3. Reglas por definir

Estas son las decisiones que le pediría a Jesús antes de programar lo nuevo.

| Pregunta | Mi recomendación |
|---|---|
| ¿Manda la hora o lo que elegí primero? | Manda la primera elegida. La hora organiza la agenda y avisa si hay otro compromiso próximo. |
| ¿Poner hora activa una alarma? | Solo cuando Jesús la active expresamente. |
| ¿Qué duración tiene una tarea con hora? | 30 minutos por defecto, modificables. Sin hora, sin duración obligatoria. |
| ¿Qué pasa si dos tareas coinciden? | Mostrar el cruce y permitir guardarlo. Nunca reordenar automáticamente otras tareas. |
| ¿Qué pasa al cambiar de fecha? | Conservar la hora y duración si siguen siendo válidas. Cancelar cualquier alarma que haya quedado desactualizada. |
| ¿Los hábitos cuentan para el plan, la racha o Semana? | Separarlos de las tres elegidas, la racha, «Listo por hoy» y el conteo semanal de tareas. |
| ¿Qué ocurre si ayer no hice un hábito? | Registrar que quedó pendiente ese día. Hoy aparece una sola vez, sin acumular deuda. |
| ¿Qué ocurre al editar o dejar un hábito? | Aplicar el cambio desde hoy o mañana y conservar los días anteriores. |
| ¿Qué significa «Mi día empieza»? | Solo determina dónde abre la agenda. La racha y el cambio de fecha siguen funcionando a medianoche de Lima. |
| ¿Qué pasa al eliminar un área? | Pasar tareas, hábitos y misiones a «Sin área», previa confirmación. |
| ¿Qué se puede editar en Perfil? | Nombre, hora de planificación, vista inicial y tema. Mantener correo y compañero como información de cuenta por ahora. |

Hay una regla adicional que dejaría escrita desde el principio. **Una tarea con hora sigue siendo una tarea normal.** Ponerle hora no la convierte automáticamente en elegida ni consume un lugar del plan.

## 4. Qué cambiar en los documentos

Los pedidos de Jesús del 19 de diciembre pasan a ser decisiones vigentes. Actualizaría los documentos antes de implementar.

| Archivo | Qué cambiar |
|---|---|
| `README.md` | Actualizar la descripción del diseño, el alcance y la referencia al nuevo prototipo aprobado. |
| `docs/00-problema.md` | Añadir una parte con los pedidos nuevos de Jesús, conservando intactas sus palabras originales. |
| `docs/01-requisitos.md` | Ampliar R6 con horas opcionales y bloques. Añadir requisitos de hábitos configurables, administración de áreas y ajustes básicos. Aclarar que las horas programadas no equivalen a horas trabajadas. |
| `docs/02-producto.md` | Actualizar vocabulario, reglas 3 y 7, navegación, descripción de Hoy y estilo visual. Retirar de «Fuera por ahora» las horas, los bloques, los hábitos y la edición de áreas. Revisar el calendario de construcción. |
| `docs/03-arquitectura.md` | Añadir hora y duración opcionales, independientes de la alarma. Definir hábitos y registros diarios, ajustes de perfil, íconos de áreas, eliminación de áreas y reglas de privacidad. |
| `docs/04-diseno.md` | Reescribir la guía visual con fondo `#ECEFF5`, tarjetas blancas, esquinas redondeadas, sombras suaves, Plus Jakarta Sans, barra plana y nueva paleta. Documentar las dos vistas de Hoy, componentes, tamaños táctiles y modo oscuro. |
| `docs/specs/01-servicio-mcp.md` | Ampliar captura, organización y lectura de tareas para aceptar y devolver horas y duración. Mantenerlas opcionales. Permitir que el asistente externo lea la agenda. |
| `docs/specs/02-racha.md` | Aclarar que hábitos y horas no cuentan. Precisar la fecha que representa cada fila del historial y conservar el límite de medianoche de Lima. |
| `docs/specs/03-app-android.md` | Actualizar Hoy, Día, Inbox, Cuando, navegación, Perfil, Áreas y ajustes. Incorporar los estados de confirmación, reemplazo y pérdida de conexión. |
| `docs/specs/04-misiones-semana.md` | Permitir horas en los pasos y en el resumen semanal. Definir el resumen compacto de días pasados y mantener el avance por tareas hechas. |
| `docs/specs/05-contexto-alarmas.md` | Diferenciar hora programada y alarma real. Definir edición, cancelación y reprogramación. Aclarar si los hábitos tendrán alarma propia. |
| `docs/AUDITORIA.md` | Registrar el rechazo del primer prototipo, la elección de Tarjetas suaves y las nuevas decisiones. Conservar las auditorías anteriores como historial. |
| `prototipo/README.md` | Actualizar las instrucciones y los casos de prueba cuando el prototipo navegable refleje este diseño. |

`AGENTS.md` puede quedarse como está.

**Separaría los hábitos en una spec propia.** Tienen frecuencia, edición, historial y cumplimiento diario. Meterlos dentro de la spec de Android escondería una cantidad importante de trabajo.

También revisaría el compromiso de siete días. El alcance aumentó y conservaría como prioridad la primera prueba real de captura, planificación y racha.

## 5. Lo que está bien y no debería tocarse

- **La tarjeta principal de Hoy.** El título grande, el área, el horario y el botón Hecha forman una jerarquía clara. Es la mejor pantalla del conjunto.
- **El estilo de Tarjetas suaves.** Tiene personalidad, buena legibilidad y separación visual suficiente.
- **La barra inferior plana con ícono y palabra.** Es reconocible y ocupa un espacio razonable.
- **El bloque amarillo de planificación.** «Julio ya confirmó · faltas tú» da una razón concreta para actuar.
- **El plan de mañana con dos tareas preseleccionadas.** Permite confirmar sin limpiar el Inbox. Es fundamental conservarlo.
- **Hoy · Mañana · Otro día en Inbox.** Las tres decisiones frecuentes están a la vista.
- **La sección Sin hora.** Evita obligar a Jesús a programar absolutamente todo.
- **Semana con siete días en vertical.** Se entiende la carga de trabajo y el reparto por áreas sin introducir una vista de mes.
- **Las misiones con estrella y cierre manual.** Se distingue preparar una entrega de haberla cumplido.
- **La privacidad de Racha.** Se ven las confirmaciones de Julio sin exponer sus tareas. Tampoco se introducen avisos push.
- **La explicación al pie de Hábitos.** Deja muy claro que los hábitos quedan fuera de las tres tareas y de la racha.

**Mi recomendación final es aprobar la identidad visual y pedir una última ronda del prototipo navegable.** Concentraría esa ronda en confirmar mañana, resolver un imprevisto con tres elegidas, marcar un hábito desde Hoy y consultar la agenda completa. Esas cuatro pruebas dirán si las funciones nuevas realmente le hacen la vida más fácil a Jesús.

No modifiqué ningún archivo.