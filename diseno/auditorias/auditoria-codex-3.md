| # | Pantalla | Nota | Estado |
|---|---|---:|---|
| 1 | Hoy en lista | 9,2 | Lista con retoques |
| 2 | Hoy por horas | 7,0 | Hay que rehacer algo |
| 3 | Inbox | 8,5 | Lista con retoques |
| 4 | ¿Cuándo? · Solo el día | 9,5 | Lista |
| 5 | ¿Cuándo? · Con hora | 8,4 | Lista con retoques |
| 6 | Planificar mañana | 8,7 | Lista con retoques |
| 7 | Para después | 9,5 | Lista |
| 8 | ¿Qué tarea reemplazas? | 9,0 | Lista con retoques |
| 9 | Semana | 8,0 | Lista con retoques |
| 10 | Racha · Falta Jesús | 8,8 | Lista con retoques |
| 11 | Racha · Mañana listo | 9,6 | Lista |
| 12 | Hábitos | 8,3 | Lista con retoques |
| 13 | Nuevo hábito | 7,8 | Lista con retoques |
| 14 | Misión | 8,0 | Lista con retoques |
| 15 | Perfil | 8,9 | Lista con retoques |
| 16 | Áreas | 9,6 | Lista |
| 17 | Editar área | 8,8 | Lista con retoques |
| 18 | Alarma para planificar | 9,5 | Lista |
| 19 | Entrar | 9,7 | Lista |
| 20 | Entrar con código | 9,0 | Lista con retoques |
| 21 | Hoy · Listo por hoy | 8,8 | Lista con retoques |
| 22 | Hoy sin plan | 7,5 | Hay que rehacer algo |
| 23 | Hoy sin conexión | 7,5 | Hay que rehacer algo |

**Cómo leer las notas**

- **Lista.** Aprobaría el diseño actual. Quedan las pruebas normales de programación.
- **Lista con retoques.** Conservaría la pantalla y corregiría detalles concretos.
- **Hay que rehacer algo.** Una parte importante del funcionamiento o del diseño todavía necesita resolverse. No implica descartar toda la pantalla.

Revisé las 23 capturas, todos los documentos solicitados, las revisiones anteriores y el programa que genera los dibujos. Las imágenes adjuntas coinciden con las del repositorio.

Los tamaños que menciono corresponden al diseño de 390 × 844. Los recorridos son los previstos por las especificaciones. Una captura no permite comprobar que un botón funcione, que una alarma suene o que se cumplan los tiempos de uso.

Cuento los toques desde la pantalla que estoy revisando. Escribir un texto se indica aparte.

Para facilitar la lectura, usaré estas referencias a los archivos.

| Referencia | Archivo |
|---|---|
| Producto | [02-producto.md](docs/02-producto.md) |
| Arquitectura | [03-arquitectura.md](docs/03-arquitectura.md) |
| Diseño | [04-diseno.md](docs/04-diseno.md) |
| Spec 01 | [Servicio y conector](docs/specs/01-servicio-mcp.md) |
| Spec 02 | [Racha con Julio](docs/specs/02-racha.md) |
| Spec 03 | [App Android](docs/specs/03-app-android.md) |
| Spec 04 | [Misiones y Semana](docs/specs/04-misiones-semana.md) |
| Spec 05 | [Contexto y alarmas](docs/specs/05-contexto-alarmas.md) |
| Spec 06 | [Hábitos](docs/specs/06-habitos.md) |
| Spec 07 | [Hoy por horas y áreas](docs/specs/07-horas-areas.md) |

He respetado las decisiones que Jesús ya tomó. También he distinguido las reglas que todavía aparecen como propuestas en Producto.

---

# 1. Hoy en lista

**9,2/10 · Lista con retoques**

### 1. Para qué sirve

Abrir la app y saber inmediatamente por dónde empezar. Spec 03, con elementos de las specs 04, 06 y 07.

### 2. Qué manda

«Probar el bot con datos reales».

Exactamente lo que debería mandar. Es lo primero que leo después del título de la pantalla.

La tarjeta tiene suficiente espacio. El botón azul ayuda a reconocer Trabajo. Las demás tareas quedan claramente en segundo plano.

Es la pantalla que mejor responde al problema original de Jesús.

### 3. Recorrido

- Terminar la primera tarea → «Hecha». **1 toque.**
- Terminar otra elegida → su casilla. **1 toque.**
- Ver las demás anotadas → «2 más anotadas para hoy». **1 toque.**
- Marcar un hábito → su círculo. **1 toque.**
- Anotar una idea → campo, escribir, enviar. **2 toques y texto.**
- Preparar mañana → «Planificar mañana», «Confirmar mañana». **2 toques** si las tareas ya están elegidas.
- Cambiar de vista → «Por horas». **1 toque.**

Son buenos recorridos. Hay una excepción. Para descubrir cómo mover una tarea hay que saber que se mantiene presionada.

### 4. Lo que está bien

- La primera tarea tiene un tamaño excelente.
- El horario aparece sin quitar espacio al título.
- Las otras dos elegidas comparten tarjeta.
- Las anotadas adicionales permanecen plegadas.
- Los hábitos conservan su ícono después de marcarlos.
- La próxima misión aparece con suficiente anticipación.
- «Planificar mañana» es discreto durante la mañana.
- La captura permanece al alcance del pulgar.

La cantidad de información es considerable, pero la lectura está bien organizada.

### 5. Problemas

- **Medio.** La primera tarea pertenece a «Entregar el bot». Eso se sabe al abrir Misión, pero aquí no aparece esa relación. Jesús podría olvidar para qué está haciendo esa tarea.
- **Medio.** No hay ninguna pista visible de que las tareas se pueden mover, devolver al Inbox o cambiar de hora. Es especialmente importante cuando aparece un imprevisto.
- **Medio.** La fila de hábitos funciona con cuatro. Con seis, el título, el contador y los círculos competirán por el ancho.
- **Menor.** «Lo primero» y «Trabajo» tienen casi la misma presencia. El área podría ser ligeramente más discreta.
- **Menor.** La llama amarilla con el 6 atrae bastante atención incluso de día. La conservaría, aunque evitaría que creciera más.

### 6. Textos

| Texto | Evaluación |
|---|---|
| Hoy · Mié 23 dic | Claro y corto. |
| Por horas | Indica la vista a la que se va. Correcto. |
| 6 · J | Funcionan como accesos conocidos. Necesitan nombres accesibles en Android. |
| Lo primero | Excelente. Es una de las mejores palabras del producto. |
| Trabajo · 9:00 – 10:30 am | Se entiende. Usaría «9:00–10:30 am» para ahorrar espacio. |
| Probar el bot con datos reales | Concreto y fácil de empezar. |
| Hecha | Mantener. |
| Avanzar login de Tindivo | Es una tarea personal. No obligaría a Jesús a redactarla mejor. |
| Llamar al banco · Sin hora · Finanzas | Claro. |
| 2 más anotadas para hoy | Correcto. |
| Hábitos · 2 de 4 hoy | Correcto. |
| Entregar el bot · viernes · en 2 días | Muy útil. |
| Planificar mañana | Coincide con Diseño. |
| ¿Qué tienes en la cabeza? | Mantener exactamente así. |
| Hoy · Inbox · Semana · Hábitos · Racha | Nombres y orden correctos. |

### 7. Qué quitar

No quitaría ninguna sección.

Evitaría añadir más información permanente a la tarjeta principal. El nombre de la misión podría ir en una línea pequeña, solo cuando corresponda.

### 8. Para el dedo y para el ojo

La primera tarjeta ocupa aproximadamente 218 de alto. Es generosa y está justificada.

El título mide 25 y el botón «Hecha» mide 52 de alto. El contraste del blanco sobre el azul es de aproximadamente **6,7 a 1**. Se lee bien.

Las casillas visibles miden 28, dentro de botones de 44. En Android deben llegar a 48 de zona de toque.

Los hábitos tienen círculos de 38 dentro de botones de 44. Con cuatro hay espacio. Con seis habrá que comprobarlo.

No veo textos montados ni cortados en esta captura.

### 9. Contra los documentos

Cumple bien la spec 03 y las reglas 1, 3, 10, 11 y 12 de Producto.

Hay una omisión en la spec 04, apartado «Dónde se ve una misión». Pide que las tareas que son pasos lleven debajo el nombre de su misión.

La tarea principal es un ejemplo claro de ese caso.

El botón «Hecha» respeta la decisión 21 de Producto. Su color está bien.

### 10. Estados que faltan

- Primera tarea sin área.
- Primera tarea sin hora.
- Primera tarea de Finanzas, con botón verde.
- Título de cuatro o cinco líneas.
- Seis hábitos.
- Ningún hábito.
- Una sola elegida pendiente después de completar las demás.
- Misión que vence hoy.
- Mañana ya confirmado.
- «Deshacer» después de completar.
- Veinte tareas adicionales plegadas.

### 11. Cambios exactos

1. Añadir «Entregar el bot» en pequeño cuando la tarea pertenezca a esa misión.
2. Hacer que tocar el título de una tarea también permita abrir sus acciones. Mantener la pulsación larga como acceso rápido.
3. Garantizar 48 de zona de toque en casillas y hábitos.
4. Con seis hábitos, colocar «Hábitos · 2 de 6» encima de los círculos si no caben cómodamente.
5. Mantener intactos el tamaño y el color de la primera tarea.

---

# 2. Hoy por horas

**7,0/10 · Hay que rehacer algo**

### 1. Para qué sirve

Entender cómo queda repartido el día y ajustar las tareas que tienen hora. Spec 07.

### 2. Qué manda

Primero veo la tarea fija «Probar el bot con datos reales». Después veo dos tareas sin hora. Finalmente llego a la agenda.

La primera tarea manda correctamente. El problema está en cuánto espacio queda para consultar el horario.

La agenda es la razón para entrar en esta vista. Actualmente ocupa menos de la mitad de la pantalla.

### 3. Recorrido

- Completar lo primero → «Hecha». **1 toque.**
- Plegar las tareas sin hora → «Sin hora · 2». **1 toque.**
- Poner hora a «Llamar al banco» → reloj, elegir hora, guardar. **3 toques.**
- Abrir una tarea del horario → bloque. **1 toque.**
- Completar una tarea del horario → bloque, «Hecha». **2 toques.**
- Volver a la lista → «Lista». **1 toque.**
- Planificar mañana → «Lista», «Planificar mañana». **2 toques.**

El último recorrido pierde un acceso importante. Si Jesús configura Por horas como su vista habitual, tendrá que salir de ella para encontrar fácilmente la planificación nocturna.

### 4. Lo que está bien

- La primera tarea permanece arriba.
- El botón «Hecha» mantiene el color del área.
- «Elegida» y «Anotada» aclaran la diferencia entre las tareas sin hora.
- El reloj con el pequeño signo de sumar se entiende.
- Los bloques azul y naranja se distinguen bien.
- La línea roja corresponde a las 10:15 am.
- El espacio vacío entre las 10:30 y las 11:00 se reconoce.
- La tarea terminada permanece tachada.

### 5. Problemas

- **Grave.** La agenda utiliza 72 de alto por hora. Un bloque de 30 minutos dispone de 36 y el dibujo le resta 3. Quedan **33 de alto**. Una tarea de 15 minutos tendría apenas 15. Es insuficiente para tocar con comodidad.
- **Grave.** La sección «Sin hora» puede crecer indefinidamente. Con cinco o seis tareas sin hora podría ocupar casi toda la pantalla y dejar la agenda sin espacio.
- **Medio.** No se ve una entrada directa a «Planificar mañana». Importa especialmente si esta es la vista predeterminada.
- **Medio.** La línea roja atraviesa los bloques. En esta captura no tapa letras, pero al avanzar el tiempo puede cruzar el título.
- **Medio.** En el bloque azul se lee cuándo termina, pero la hora de inicio se deduce mirando la escala de la izquierda.
- **Menor.** En la parte superior de la agenda se alcanza a ver un fragmento de otra tarea. Abajo también queda cortada la siguiente marca horaria.

### 6. Textos

- «Hoy», «Mié 23 dic», «Lista», «6» y «J» son coherentes con la pantalla anterior.
- «Lo primero · 9:00 am» funciona.
- «Probar el bot con datos reales» se distribuye en dos líneas. Correcto.
- «Hecha» se mantiene.
- «Sin hora · 2» deja claro cuántas hay.
- «Llamar al banco · Elegida · Finanzas» y «Ordenar el escritorio · Anotada · Personal» se entienden.
- «Pagar el internet» tachada es reconocible.
- «Hasta las 10:30 am» y «Hasta las 12:00 pm» se entienden. Probaría sustituirlos por **«9:00–10:30 am»** y **«11:00 am–12:00 pm»**.
- Las horas de la izquierda son legibles.
- La captura y las cinco pestañas mantienen los textos correctos.

### 7. Qué quitar

No añadiría casillas a los bloques horarios.

Tampoco añadiría botones dentro de cada bloque.

Reduciría la altura de la sección sin hora cuando tenga muchas tareas. Puede mostrar las dos primeras y permitir desplegar las demás.

### 8. Para el dedo y para el ojo

El dibujo deja unos 396 de alto para la agenda.

La tarjeta superior mide aproximadamente 72. Las dos tareas sin hora, juntas, ocupan unos 105.

El problema medible está en los bloques cortos. Lo comprobé en [gen3.py](diseno/fuente/gen3.py), donde se define la escala y se calcula la altura.

También aparece una diferencia respecto a Diseño. Las filas sin hora tienen un mínimo de 52, mientras que la guía pide 60 para una fila de tarea.

El contraste de los textos es bueno. El azul sobre su fondo suave está alrededor de 5,4 a 1. El naranja oscuro sobre naranja suave ronda 6 a 1.

### 9. Contra los documentos

La spec 07 exige que incluso una tarea de 15 minutos tenga una superficie cómoda para tocar. El dibujo actual no lo consigue.

También exige bloques simultáneos, hábitos con hora y una agenda que se pueda desplazar hasta las 11 pm. La captura no permite confirmar estos casos.

En Producto, la planificación nocturna es parte central de Hoy. Conviene resolver cómo aparece cuando Jesús utiliza Por horas como vista inicial.

### 10. Estados que faltan

- Dos tareas a la misma hora.
- Tres tareas coincidentes.
- Tareas de 15 y 30 minutos.
- Varias tareas cortas consecutivas.
- Diez tareas sin hora.
- Ninguna tarea sin hora.
- Hábito que coincide con una tarea.
- Un día sin tareas con hora.
- Una tarea anterior a la hora de inicio elegida.
- Una tarea después de las 11 pm.
- La noche con Julio esperando.
- Todo lo elegido terminado.
- Sin plan.

### 11. Cambios exactos

1. Resolver los bloques cortos con una zona de toque mínima de 48. Cuando dos zonas se pisen, abrir una lista breve de las tareas de ese intervalo.
2. Mostrar como máximo dos tareas sin hora antes de «Ver más».
3. Mantener «Sin hora» plegable.
4. Conservar un acceso compacto a «Planificar mañana», especialmente por la noche.
5. Colocar la línea roja detrás del texto de los bloques.
6. Probar los horarios completos dentro de los bloques grandes.
7. Dibujar una segunda captura con tareas coincidentes, una tarea corta y un hábito.

**Esta es la pantalla a la que dedicaría más trabajo de diseño.**

---

# 3. Inbox

**8,5/10 · Lista con retoques**

### 1. Para qué sirve

Vaciar la cabeza y decidir después dónde va cada cosa. Spec 03.

### 2. Qué manda

La primera tarea, «Cotizar pasajes para enero», junto a sus tres opciones de fecha.

La jerarquía es razonable. Sin embargo, al mirar toda la pantalla todavía veo una sucesión de doce botones casi idénticos.

Con cuatro tareas funciona. Con veinte puede sentirse como trabajo pendiente de administración.

### 3. Recorrido

- Mandar una tarea a mañana → «Mañana». **1 toque.**
- Mandarla a hoy con espacio disponible → «Hoy». **1 toque.**
- Mandarla a hoy con el plan lleno → «Hoy», «Sacar». **2 toques.**
- Mandarla al sábado → «Otro día», sábado, guardar. **3 toques.**
- Mandarla a Para después → tres puntos, «Para después». **2 toques.**
- Eliminarla → tres puntos, «Eliminar». **2 toques.**
- Cambiar el área → ícono, área. **2 toques.**
- Anotar otra → campo, escribir, enviar. **2 toques y texto.**

Los recorridos son cortos. La dificultad está en descubrir algunas acciones.

### 4. Lo que está bien

- El contador «4 por decidir» explica para qué sirve el Inbox.
- Las tarjetas se leen en orden.
- Las áreas tienen nombre, ícono y color.
- «Sin área» está representada claramente.
- Los botones de fecha usan palabras sencillas.
- El menú permite mantener fuera de la vista las acciones poco frecuentes.
- Para después tiene una entrada propia y un contador.

### 5. Problemas

- **Medio.** Con veinte tareas, la entrada a Para después quedará muy lejos. Jesús tendrá que desplazarse hasta el final para recuperar una idea guardada.
- **Medio.** El ícono de área parece una imagen informativa. No resulta evidente que se puede tocar para cambiarla.
- **Medio.** El botón «Hoy» tiene resultados distintos según el estado del día. Falta mostrar qué pasa si hoy todavía no tiene un plan confirmado.
- **Menor.** Las tres opciones de fecha tienen el mismo peso visual que el título. Al repetirse, la pantalla parece más ocupada de lo necesario.
- **Menor.** Si una tarea tiene un título largo, el menú y el ícono podrían quedar desalineados respecto al comienzo del texto.

### 6. Textos

«Inbox» es una palabra que Jesús ya utiliza. La conservaría.

«4 por decidir» es mejor que «4 pendientes», porque describe exactamente la situación.

Los cuatro títulos se entienden. «Pedir factura del hosting» y «Responder a Víctor» son ejemplos adecuados de capturas rápidas.

«Sin área», «Finanzas», «Personal» y «Trabajo» son consistentes.

«Hoy», «Mañana» y «Otro día» son claros. «Otro día» se diferencia correctamente de «Otra fecha», que aparece dentro del selector.

«Para después · 3 sin fecha» está bien redactado.

El campo inferior y las pestañas coinciden con el resto.

En el menú usaría exactamente «Cambiar texto», «Cambiar área», «Para después» y «Eliminar». Así también se descubre cómo reclasificar una tarea.

### 7. Qué quitar

No quitaría ninguno de los tres botones de fecha.

Sí quitaría parte de la negrita de esos botones. Mantendría el nombre de la tarea como el texto más importante de cada tarjeta.

### 8. Para el dedo y para el ojo

Cada tarjeta mide aproximadamente 112 de alto.

Los botones de fecha miden 44. Hay 6 de separación entre ellos. Se pueden ampliar sus zonas de toque hasta 48 sin aumentar demasiado la tarjeta.

El botón del área mide 40. Los tres puntos, 44.

El contraste es suficiente. Las sombras son suaves. No hay elementos cortados.

Con veinte tareas, las tarjetas ocuparían aproximadamente 2.400 de alto incluyendo las separaciones. Es una prueba importante para esta pantalla.

### 9. Contra los documentos

Cumple la estructura de la spec 03 y las reglas 1, 2, 5 y 7 de Producto.

La spec pide que lo más nuevo aparezca arriba. No se puede verificar con estos datos.

El acceso a Para después al final del Inbox es una decisión de Jesús. Lo mantendría. Si tras probar veinte tareas resulta incómodo, le preguntaría si quiere también un acceso corto junto al contador.

### 10. Estados que faltan

- Inbox vacío.
- Una sola tarea.
- Veinte tareas.
- Tarea de 200 caracteres.
- Menú abierto.
- Selector de área.
- Eliminación y «Deshacer».
- Tarea recién capturada sin conexión.
- Error al mover.
- Inbox vacío con tareas en Para después.

### 11. Cambios exactos

1. Mostrar el menú de tres puntos en una captura.
2. Incluir «Cambiar área» en ese menú, manteniendo el acceso por el ícono.
3. Bajar ligeramente el peso de la letra de los botones de fecha.
4. Garantizar 48 de toque en los botones y el menú.
5. Probar la limpieza de veinte tareas sin exigir que se decidan todas.
6. Definir qué hace «Hoy» cuando todavía no se confirmó el plan.

---

# 4. ¿Cuándo? · Solo el día

**9,5/10 · Lista**

### 1. Para qué sirve

Ponerle una fecha a una tarea sin tener que completar un formulario. Spec 03.

### 2. Qué manda

Los siete días disponibles y el sábado seleccionado.

Es correcto. En menos de un segundo se sabe qué se está decidiendo y qué fecha va a guardarse.

Esta pantalla resuelve especialmente bien uno de los motivos por los que Jesús abandonó Todoist.

### 3. Recorrido

Desde la hoja abierta:

- Elegir sábado → «Sáb 26», «Guardar para el sábado 26». **2 toques.**
- Elegir mañana → «Mañana 24», guardar. **2 toques.**
- Poner hora → «Poner hora». **1 toque adicional** para abrir las opciones.
- Mandarla a Para después → «Para después, sin fecha». **1 toque.**
- Escoger otra fecha → «Otra fecha», seleccionar en el calendario y guardar. Normalmente **3 o 4 toques**, según el calendario del teléfono.

El botón de guardar está justificado. Jesús puede elegir una fecha y después decidir si también quiere poner hora.

### 4. Lo que está bien

- La hoja ocupa aproximadamente media pantalla.
- La tarea que se está modificando aparece arriba.
- Se ven siete días sin tener que abrir un calendario.
- El sábado seleccionado destaca claramente.
- «Poner hora» aparece como una posibilidad secundaria.
- El botón confirma el resultado exacto de la operación.
- Para después tiene una salida directa.

Es una pantalla limpia y fácil de entender.

### 5. Problemas

- **Menor.** El mes no aparece. Si los siete días cruzan de diciembre a enero, la elección podría generar dudas.
- **Menor.** «Otra fecha» tiene una composición diferente a los demás botones. Se entiende, aunque su aspecto es ligeramente menos uniforme.
- **Menor.** Falta conocer el estado inicial antes de que Jesús haya tocado un día.

No encuentro problemas graves en el ejemplo mostrado.

### 6. Textos

«¿Cuándo?» es una pregunta directa.

«Revisar contrato de alquiler» recuerda qué tarea se está moviendo.

«Hoy 23», «Mañana 24», «Vie 25», «Sáb 26», «Dom 27», «Lun 28» y «Mar 29» son correctos para la fecha de ejemplo.

«Otra fecha» coincide con la tabla de Diseño.

«Poner hora · Opcional» es claro y permite ignorarlo.

«Guardar para el sábado 26» es excelente.

«Para después, sin fecha» utiliza la expresión acordada.

Si cambia el mes, escribiría «Guardar para el viernes 1 de enero».

### 7. Qué quitar

Nada.

La línea superior para deslizar la hoja ayuda a reconocer que se puede cerrar. La conservaría.

### 8. Para el dedo y para el ojo

Los días miden 60 de alto y unos 83 de ancho. Son fáciles de pulsar.

La fila para poner hora mide 48.

El botón de guardar mide 56. La salida inferior mide 44.

El contraste de la selección oscura con texto blanco es excelente. Hay suficiente separación entre las fichas.

Aunque los días superan ligeramente el alto habitual de las fichas de Diseño, aquí tiene sentido. Contienen dos líneas.

### 9. Contra los documentos

Cumple muy bien la spec 03 y la regla 11 de Producto.

También cumple la prueba de asignar el sábado en dos toques después de entrar en «Otro día».

La opción Para después coincide con la decisión 11.

No cambiaría su estructura.

### 10. Estados que faltan

- Sin día seleccionado.
- Tarea que ya tiene una fecha.
- Cambio de mes.
- Cambio de año.
- Calendario del sistema abierto.
- Error al guardar.
- Tarea con un título muy largo.
- Cerrar sin guardar.

### 11. Cambios exactos

1. Añadir el mes en el botón de guardar cuando la fecha pertenezca a otro mes.
2. Mostrar cómo abre la hoja antes de elegir un día.
3. Asegurar que cerrar la hoja no cambie la tarea.
4. Mantener el diseño actual.

---

# 5. ¿Cuándo? · Con hora

**8,4/10 · Lista con retoques**

### 1. Para qué sirve

Decidir la hora, la duración y si una tarea debe sonar. Specs 03 y 05.

### 2. Qué manda

La hora de las 3:00 pm y la duración de una hora.

Ambas aparecen con fondo oscuro. El botón de guardar resume la fecha y la hora.

La lectura funciona. La pantalla ya contiene bastantes decisiones, así que conviene evitar cualquier opción adicional.

### 3. Recorrido

Desde esta hoja:

- Elegir las 3:00 pm y guardar → **2 toques.**
- Elegir las 3:00 pm, 30 minutos y guardar → **3 toques.**
- Añadir también una alarma → **4 toques.**
- Elegir una hora diferente → «Otra hora», reloj del sistema, guardar. Aproximadamente **3 a 5 toques**.
- Quitar la hora → «Quitar hora», guardar el día. **2 toques.**
- Cambiar el día → «Cambiar», elegir día y guardar. **3 toques**, siempre que conserve lo demás.

Desde el Inbox, poner fecha, hora y alarma puede llevar seis toques. Es aceptable para una tarea que realmente necesita esos datos.

### 4. Lo que está bien

- La fecha elegida permanece visible.
- El día se puede cambiar.
- La duración tiene una opción predeterminada.
- La alarma está separada de la hora.
- No obliga a elegir una hora de alarma diferente.
- El botón de guardar especifica cuándo quedará la tarea.

### 5. Problemas

- **Medio.** Las horas sugeridas son 9:00 am y 3:00 pm. A las 10:15 am, la siguiente hora en punto sería 11:00 am. La captura necesita aclarar si las 3:00 pm fueron elegidas manualmente.
- **Medio.** «Quitar hora» es un texto pequeño junto al título. En el dibujo no tiene una zona de toque suficientemente alta.
- **Medio.** El interruptor gris tiene poco contraste con el fondo blanco. Se distingue peor que el resto de los controles.
- **Medio.** Al cambiar de día no queda claro si se conservarán la hora, duración y alarma elegidas.
- **Menor.** El texto completo del botón está muy cerca del límite en teléfonos angostos.
- **Menor.** Al activar la alarma, el botón de guardar sigue sin mencionar que sonará.

### 6. Textos

- «¿Cuándo?» y el título de la tarea se entienden.
- «Sábado 26 · Cambiar» es correcto.
- «Hora» y «Quitar hora» son claros. «Quitar hora» no contradice el uso de «Sacar» para el plan.
- «9:00 am», «3:00 pm» y «Otra hora» funcionan.
- «Duración» coincide con Diseño.
- «30 min», «1 hora», «2 horas» y «Otra» son suficientes. «Otra» está dentro del contexto correcto.
- «Sonar una alarma a esa hora» se entiende. Preferiría **«Que suene una alarma»** por naturalidad, aunque la expresión actual coincide con Producto.
- «Guardar para el sábado 26, 3:00 pm» está bien. Si falta espacio, usaría **«Guardar · sáb 26, 3:00 pm»**.

### 7. Qué quitar

No quitaría la duración. Jesús ya decidió que se pregunte.

No añadiría explicaciones sobre cómo funciona una alarma. El interruptor y una señal visual al activarla deberían bastar.

### 8. Para el dedo y para el ojo

Las fichas de hora y duración miden 48. Bien.

El interruptor visible mide 52 × 30. Su fondo gris tiene aproximadamente 1,66 a 1 de contraste sobre blanco. Es el control menos visible de la pantalla.

Haría pulsable toda la fila de alarma.

La distribución vertical es cómoda. Las dos selecciones oscuras se reconocen sin esfuerzo.

### 9. Contra los documentos

La estructura cumple la spec 03 y la spec 05.

La sugerencia horaria necesita comprobarse contra la spec 03, líneas 127–129.

La conservación de hora al cambiar de día aparece en Producto como propuesta 16. El diseño debería mostrar claramente ese comportamiento si se aprueba.

La spec 05 exige un despertador junto a la hora después de activar la alarma. Todavía falta un ejemplo.

### 10. Estados que faltan

- Alarma activada.
- Hora personalizada.
- Duración personalizada.
- Tarea que ya tiene hora.
- Cambiar el día conservando los datos.
- Quitar una hora con alarma activa.
- Elegir hoy una hora que ya pasó.
- Error de permisos de alarma.
- Horario que cruza la medianoche.
- Letra del sistema ampliada.

### 11. Cambios exactos

1. Hacer pulsable toda la fila «Sonar una alarma a esa hora».
2. Oscurecer ligeramente el fondo del interruptor apagado.
3. Darle a «Quitar hora» una zona de toque de 48.
4. Conservar las selecciones al entrar en «Cambiar».
5. Mostrar un ejemplo con la alarma encendida y el despertador correspondiente.
6. Aclarar la regla de las dos horas sugeridas para fechas futuras.

---

# 6. Planificar mañana

**8,7/10 · Lista con retoques**

### 1. Para qué sirve

Dejar decidido mañana en menos de un minuto y cumplir la racha. Spec 03.

### 2. Qué manda

«Tu plan · 2 elegidas» y «Confirmar mañana».

Es correcto.

Veo qué tareas tengo, cuál va primero y qué botón debo pulsar para terminar. No necesito leer instrucciones.

Esta es la segunda pantalla más importante de Isiteki, después de Hoy.

### 3. Recorrido

- Aceptar el plan actual → «Confirmar mañana». **1 toque.**
- Cambiar la primera → «Poner primera», confirmar. **2 toques.**
- Agregar una tercera → «Elegir», confirmar. **2 toques.**
- Reemplazar una tarea → «Sacar», «Elegir», confirmar. **3 toques.**
- Empezar sin tareas elegidas → elegir dos, confirmar. **3 toques.**
- Anotar una tarea nueva → campo, escribir, enviar. **2 toques y texto.**
- Crear una misión → «Misión», escribir el título y guardar. Al menos **2 toques y texto**.

El camino de una sola pulsación es especialmente valioso.

### 4. Lo que está bien

- La fecha completa y «Mañana» aparecen juntas.
- Las dos tareas ya están elegidas.
- La primera se distingue con número y texto.
- «Poner primera» se encuentra donde hace falta.
- «Responder a Víctor» aparece de primera entre las candidatas.
- Se puede confirmar sin revisar las otras cinco.
- Se puede escribir directamente para el jueves.
- El botón de confirmar queda abajo.

### 5. Problemas

- **Medio.** «Poner hora», «9:00 am» y «Poner primera» tienen 36 de alto. Son acciones importantes que Jesús utilizará cuando esté cansado.
- **Medio.** No queda completamente claro qué pasa con una tarea al pulsar «Sacar». En la pantalla de reemplazo sí se explica que seguirá anotada.
- **Medio.** Falta definir visualmente el caso de cuatro o más tareas ya anotadas para mañana. La app elegirá hasta tres. Jesús debe poder reconocer cuáles quedaron fuera.
- **Medio.** «Preparar la demo» pertenece a «Entregar el bot». La relación vuelve a desaparecer.
- **Medio.** «Puedes sumar una más» puede sugerir que conviene llenar los tres lugares, aunque dos ya sean suficientes.
- **Menor.** «Quedó de hoy» tiene sentido por la noche. A las 10:15 am puede dar la impresión de que la tarea ya fue abandonada.

### 6. Textos

| Texto | Recomendación |
|---|---|
| Jueves 24 · Mañana | Mantener. |
| Tu plan · 2 elegidas | Mantener. Comunica que el plan ya es válido. |
| Lo primero | Mantener. |
| Preparar la demo | Mantener y añadir su misión en pequeño. |
| Comprar regalo de Juan | Se entiende. |
| Sacar | Mantener la palabra acordada. |
| Poner hora | Correcto. |
| Poner primera | Claro. |
| Puedes sumar una más | Preferiría «Otras tareas». |
| Responder a Víctor · Inbox | Correcto. |
| Renovar el dominio de Tindivo · Quedó del martes | Útil para entender de dónde viene. |
| Ordenar el escritorio · Quedó de hoy | Usaría «Pendiente de hoy» durante el día. |
| Elegir · Ver 5 más | Correctos. |
| Anotar para el jueves | Muy bueno. |
| Misión | Correcto junto a la estrella. |
| Confirmar mañana | Excelente. |

### 7. Qué quitar

Quitaría la invitación a sumar una más si en las pruebas Jesús siente que debe completar tres.

No quitaría las candidatas. Son necesarias para terminar la planificación sin recorrer todo el Inbox.

Tampoco añadiría instrucciones permanentes.

### 8. Para el dedo y para el ojo

La separación entre el plan, las candidatas y las acciones inferiores es buena.

Los números de orden tienen 28 de diámetro. Funcionan como información y no necesitan crecer si no son botones.

«Elegir» mide 40 de alto. «Sacar» mide 44. Los controles de hora y orden, 36.

Hay bastante espacio libre antes de los controles inferiores. Se podría utilizar para mejorar esos tamaños sin perder contenido en la captura actual.

### 9. Contra los documentos

Cumple especialmente bien las reglas 3, 4, 5 y 6 de Producto.

Hay un detalle que necesita un acuerdo entre la spec 01 y la spec 03.

La primera devuelve candidatas ordenadas por fecha y origen. La tercera pide mostrar primero Trabajo en días laborales. Conviene definir exactamente cómo se combinan esas dos reglas.

La spec 04 vuelve a pedir el nombre de la misión bajo los pasos.

También sigue pendiente la variante de planificación de hoy.

### 10. Estados que faltan

- Cero elegidas.
- Una elegida.
- Tres elegidas.
- Más de tres tareas ya anotadas.
- Ninguna candidata.
- Veinte candidatas.
- Plan previamente confirmado.
- Cambiar el plan después de confirmarlo.
- Sin conexión.
- Confirmación en proceso.
- Confirmación fallida.
- Cambio de fecha a medianoche.
- Planificar hoy.
- Planificar una fecha posterior a mañana.

### 11. Cambios exactos

1. Aumentar las zonas de toque de hora, orden y selección hasta 48.
2. Dibujar el estado con cero, una y tres elegidas.
3. Mostrar dónde queda una tarea después de «Sacar».
4. Sustituir «Puedes sumar una más» por «Otras tareas».
5. Añadir la misión bajo los pasos cuando corresponda.
6. Mostrar «Pendiente de hoy» mientras el día todavía está en curso.
7. Mantener siempre accesible «Confirmar mañana».

---

# 7. Para después

**9,5/10 · Lista**

### 1. Para qué sirve

Guardar cosas sin fecha y recuperarlas cuando llegue el momento. Spec 03.

### 2. Qué manda

Las tres ideas guardadas.

Cada una tiene dos destinos claros. Es fácil entender que esta pantalla contiene cosas que pueden esperar.

Tiene el tono adecuado. No transmite urgencia.

### 3. Recorrido

- Recuperar una idea → «Al Inbox». **1 toque.**
- Ponerle una fecha → «Poner fecha», elegir día, guardar. **3 toques.**
- Asignar también hora → fecha, hora, duración si cambia y guardar. Entre **5 y 6 toques** desde aquí.
- Volver al Inbox → flecha. **1 toque.**

No encuentro pasos innecesarios en los recorridos principales.

### 4. Lo que está bien

- El título explica el propósito.
- El contador aclara cuántas cosas hay.
- Los títulos tienen espacio suficiente.
- Las áreas se reconocen de inmediato.
- Solo aparecen dos acciones por elemento.
- No hay campo de captura adicional.
- El espacio vacío inferior resulta tranquilo.

La pantalla no necesita llenar todo el teléfono para sentirse terminada.

### 5. Problemas

- **Menor.** No se ve cómo corregir una idea mal escrita o eliminar una que dejó de interesar. El recorrido previsto sería devolverla al Inbox y operar allí.
- **Menor.** Las dos acciones tienen el mismo peso. Es razonable mientras no sepamos cuál se utiliza más.
- **Menor.** El contador «3 sin fecha» repite algo implícito en Para después. Aun así, ayuda cuando hay muchas cosas.

No considero ninguno de estos puntos motivo para retrasar la programación.

### 6. Textos

«Para después» y «3 sin fecha» funcionan.

«Idea: cupones para negocios» se entiende como una captura personal. No cambiaría el texto escrito por Jesús.

«Aprender a tocar guitarra» y «Cambiar de banco» son buenos ejemplos de cosas que no requieren una fecha inmediata.

«Tindivo», «Personal» y «Finanzas» coinciden con las áreas.

«Al Inbox» respeta la tabla de Diseño.

«Poner fecha» es más claro que «Programar». Lo conservaría.

### 7. Qué quitar

Nada.

No añadiría una explicación de lo que significa guardar algo para después.

Tampoco añadiría estadísticas, antigüedad de las ideas o avisos de cosas olvidadas.

### 8. Para el dedo y para el ojo

Las tarjetas utilizan la misma composición que Inbox.

Los botones tienen 44 de alto y aproximadamente 166 de ancho. Se distinguen bien.

Los íconos miden 40. Están alineados con el bloque del título y el área.

El contraste es bueno en los tres colores.

La flecha de volver debe conservar una zona de toque de 48 en Android.

### 9. Contra los documentos

Cumple la decisión 11 de Producto y el apartado «Para después» de la spec 03.

La ausencia del campo de captura es correcta.

La arquitectura establece que estas tareas no conservan fecha, hora, duración ni alarma. La pantalla lo representa correctamente.

### 10. Estados que faltan

- «Nada guardado para después».
- Una sola tarea.
- Muchas tareas.
- Tarea sin área.
- Título largo.
- Última tarea enviada al Inbox.
- Error al cambiar de lugar.
- Sin conexión.

### 11. Cambios exactos

1. Mantener las dos acciones actuales.
2. Garantizar 48 de toque en los botones.
3. Mostrar el estado vacío después de retirar la última tarea.
4. Probar si Jesús necesita eliminar directamente desde aquí antes de añadir otro menú.

---

# 8. ¿Qué tarea reemplazas?

**9,0/10 · Lista con retoques**

### 1. Para qué sirve

Resolver un imprevisto cuando Jesús ya tiene tres tareas elegidas. Spec 03.

### 2. Qué manda

La pregunta «¿Qué tarea reemplazas?» y las tres opciones.

La tarea que entra aparece inmediatamente debajo.

Es una buena solución para evitar que un cambio obligue a reorganizar el día completo.

### 3. Recorrido

Desde el Inbox:

- «Hoy» en Responder a Víctor → aparece esta hoja.
- «Sacar» en la tarea que deja el plan.

**2 toques en total.**

Desde la hoja:

- Resolver el reemplazo → **1 toque.**
- Guardar la tarea sin cambiar las elegidas → «Solo anotar para hoy». **1 toque.**
- Cancelar → cerrar la hoja o volver. **1 gesto o toque.**
- Corregir una equivocación → «Deshacer». **1 toque adicional.**

El recorrido cumple lo que Jesús necesita.

### 4. Lo que está bien

- La pregunta es directa.
- Se conserva el orden de las tres elegidas.
- Se ven las horas y las áreas antes de decidir.
- «Sacar» se repite de forma consistente.
- Se explica qué ocurre con la tarea retirada.
- Existe una opción para anotar sin reemplazar.

La explicación inferior está justificada. Evita el miedo a perder una tarea.

### 5. Problemas

- **Medio.** «Solo anotar para hoy» está muy abajo y parece una línea de texto. Es una salida importante para alguien que quiere guardar un imprevisto sin reorganizarse.
- **Medio.** Si se saca la primera tarea, falta aclarar cuál pasa a ser lo primero. ¿La nueva ocupa su lugar o se coloca al final?
- **Menor.** El título de la primera elegida ocupa dos líneas y queda muy cerca de sus límites superior e inferior.
- **Menor.** La tarea entrante aparece entre texto normal y negrita. Las comillas ayudarían a identificarla cuando sea larga.

### 6. Textos

«¿Qué tarea reemplazas?» está bien.

Cambiaría «Entra Responder a Víctor.» por **«Entra “Responder a Víctor”.»**

Los números 1, 2 y 3 se corresponden con el plan.

Los tres títulos, las horas y las áreas coinciden con Hoy.

«Sacar» respeta la palabra acordada.

«La que saques seguirá anotada para hoy» es breve y útil.

«Solo anotar para hoy» describe correctamente la alternativa. Mantendría ese texto.

### 7. Qué quitar

No quitaría la explicación inferior.

Sí quitaría la apariencia de botón blanco independiente de «Sacar» si toda la fila se puede pulsar y una versión más sencilla sigue siendo igual de clara. Es un detalle opcional.

### 8. Para el dedo y para el ojo

Las filas miden como mínimo 64 de alto.

Aunque «Sacar» parece medir solo 36, revisé el dibujo y toda la fila está definida como botón. Eso está bien.

La separación de 8 entre opciones ayuda a evitar errores.

La primera fila necesita algo de espacio vertical adicional para tareas de dos líneas.

La acción inferior mide 44. La llevaría a 48.

### 9. Contra los documentos

Cumple la regla 7 de Producto.

La spec 03 pide que el reemplazo se guarde en una sola operación y que aparezca «Deshacer». La captura no puede comprobarlo.

La spec 01 establece que confirmar un plan exige dos tareas. El reemplazo posterior debe respetar la primera confirmación guardada.

La posición exacta de la tarea entrante merece quedar escrita en la spec.

### 10. Estados que faltan

- Reemplazar la primera.
- Reemplazar la tercera.
- Tarea entrante con título largo.
- Tarea elegida que tiene una alarma activa.
- Tarea que ya se completó desde Claude mientras la hoja estaba abierta.
- Error al guardar.
- «Deshacer».
- Cancelar sin cambiar nada.

### 11. Cambios exactos

1. Dar a «Solo anotar para hoy» una fila completa de 48, con suficiente contraste.
2. Definir que la nueva tarea ocupa la posición de la que sale, si se adopta esa regla.
3. Añadir algo de espacio vertical a las filas con títulos largos.
4. Escribir «Entra “Responder a Víctor”.»
5. Dibujar el mensaje posterior «Responder a Víctor está en tu plan · Deshacer».

---

# 9. Semana

**8,0/10 · Lista con retoques**

### 1. Para qué sirve

Revisar lo que viene, evitar comprometerse de más y ver a qué áreas se dedicó la semana. Spec 04.

### 2. Qué manda

Veo primero «14 tareas hechas» y su barra de colores. Después encuentro el miércoles resaltado.

La barra sigue teniendo bastante protagonismo. Hoy debería ganar la primera mirada, porque revisar la semana también significa entender qué compromisos vienen.

### 3. Recorrido

- Consultar la semana actual → **0 toques.**
- Revisar el jueves → tocar el jueves. **1 toque.**
- Anotar algo para el domingo → domingo, campo, escribir, enviar. **3 toques y texto.**
- Ir a la semana siguiente → flecha derecha. **1 toque.**
- Mover una tarea → abrir día, mantener tarea, «Otro día», elegir fecha y guardar. Aproximadamente **5 acciones**.
- Consultar una misión → estrella o título. Idealmente **1 toque**, aunque la navegación actual necesita aclararse.

### 4. Lo que está bien

- Los siete días se ven en una pantalla.
- Los días pasados están resumidos.
- El miércoles se reconoce por el borde.
- Las tareas futuras se leen en orden.
- «Sin confirmar» informa de lo que falta mañana.
- Las misiones se distinguen por estrellas.
- El domingo libre se identifica inmediatamente.
- La barra responde a R12 sin pedir registrar horas.

### 5. Problemas

- **Grave.** El título «Probar el bot con datos rea...» ya aparece cortado en el teléfono de 390. Es la tarea más importante del día y no cabe completa.
- **Medio.** En la fila de hoy, «Llamar al banco» no incluye «Sin hora». La spec 04 lo muestra expresamente y en Hoy sí aparece.
- **Medio.** No está claro si tocar «Entregar el bot» abre la misión o abre el viernes. Son dos destinos distintos.
- **Medio.** La leyenda de áreas ya necesita dos líneas con cuatro categorías. Con seis y «Sin área» crecerá bastante.
- **Medio.** Los puntos de color permiten identificar áreas si Jesús recuerda sus colores. Cuando cree áreas nuevas o repita colores será más difícil.
- **Menor.** El borde oscuro de hoy queda muy cerca de la hora de las 9:00 am.

### 6. Textos

«Semana» y «21–27 de diciembre» son correctos.

«14 tareas hechas» deja claro qué se mide.

La suma es correcta. Trabajo 7, Tindivo 4, Personal 2 y Finanzas 1 dan 14. Lunes 6, martes 6 y miércoles 2 también dan 14.

«6 hechas», «6 hechas · 1 pendiente» y «2 hechas · 2 más anotadas» se entienden.

«Sin confirmar» coincide con Diseño.

Los nombres de los días y las fechas son correctos.

«Entregar el bot», «Cumpleaños de Juan» y «Libre» funcionan.

Cambiaría el título cortado por su versión completa, aunque necesite dos líneas. Añadiría «Sin hora» al banco si el espacio lo permite.

### 7. Qué quitar

No quitaría la barra semanal. Jesús pidió expresamente poder ver a qué dedica la semana.

Tampoco añadiría porcentajes ni más gráficos.

Si se necesita espacio, reduciría el margen interior del resumen superior antes de reducir la letra de las tareas.

### 8. Para el dedo y para el ojo

Las filas normales tienen un mínimo de 52. Son cómodas para abrir un día.

Las flechas superiores miden 44.

Las horas se leen a 13. Están en el mínimo permitido.

El problema de recorte está confirmado en [gen3.py](diseno/fuente/gen3.py), donde los títulos de las tareas se fuerzan a una sola línea.

El borde de hoy funciona. Evitaría darle más grosor.

### 9. Contra los documentos

Cumple la mayor parte de la spec 04, especialmente el resumen semanal y los siete días.

La prueba de la spec 03 pide que los textos largos no se corten incluso a 360. Aquí ya hay un recorte a 390.

La spec 04 dice que tocar una misión la abre en cualquier lugar. También dice que tocar el día abre ese día. Es necesario definir ambas zonas.

La tabla de colores necesita completar el caso de seis áreas más «Sin área».

### 10. Estados que faltan

- Semana sin tareas hechas.
- Semana futura.
- Semana anterior.
- Cambio de mes o año.
- Seis áreas y tareas sin área.
- Día con diez tareas.
- Día con dos misiones.
- Mañana confirmado.
- Misión cumplida.
- Títulos largos.
- Día actual sin plan.
- Pantalla de 360 de ancho.

### 11. Cambios exactos

1. Permitir dos líneas en los títulos de tareas.
2. Reservar un espacio fijo para las horas.
3. Hacer que tocar una misión abra la misión y tocar el resto de la fila abra el día.
4. Reducir ligeramente el alto del resumen superior si hace falta.
5. Mostrar «Sin hora» de manera consistente en las tareas de hoy.
6. Dibujar una semana con seis áreas, «Sin área» y un día muy cargado.

---

# 10. Racha · Falta Jesús

**8,8/10 · Lista con retoques**

### 1. Para qué sirve

Mostrar el compromiso con Julio y recordar que Jesús todavía debe confirmar mañana. Specs 02 y 03.

### 2. Qué manda

Los seis días juntos.

Después aparecen dos datos muy importantes. Jesús sigue pendiente y Julio ya confirmó.

El botón «Planificar mañana» se encuentra inmediatamente debajo.

La pantalla aprovecha bien la motivación social que Jesús explicó.

### 3. Recorrido

- Consultar cuántos días llevan → **0 toques.**
- Saber quién falta → **0 toques.**
- Confirmar mañana con dos tareas preparadas → «Planificar mañana», «Confirmar mañana». **2 toques.**
- Revisar cuándo se reinició la racha → leer el historial. **0 toques** en este teléfono.
- Volver a Hoy → pestaña Hoy. **1 toque.**

No sobra ninguna acción.

### 4. Lo que está bien

- El número tiene fuerza.
- El amarillo distingue la racha del resto de la app.
- La diferencia entre pendiente y confirmado se reconoce por color, ícono y texto.
- La hora límite aparece una sola vez.
- El historial muestra siete fechas.
- El reinicio explica lo ocurrido sin culpar a Jesús ni a Julio.
- No aparecen tareas privadas.
- No hay campo para capturar.

### 5. Problemas

- **Medio.** El miércoles 23 aparece en el historial con «Tú 9:42 pm», mientras arriba Jesús sigue pendiente. La lógica es correcta, pero puede parecer una contradicción.
- **Medio.** «Sube cuando los dos confirman su mañana» es comprensible, aunque suena algo artificial.
- **Menor.** «J» y «Ju» se parecen mucho. Los nombres ya identifican a cada persona.
- **Menor.** El número actual funciona con una cifra. Hay que comprobar cómo queda con 100 o más días.
- **Menor.** En una pantalla más baja, la última fila podría quedar fuera de la vista. El desplazamiento debe ser evidente.

### 6. Textos

«Racha» y «Tú y Julio» son correctos.

«6 días juntos» es una muy buena expresión.

«Para mañana · jueves 24» explica qué día está en juego.

Cambiaría «Sube cuando los dos confirman su mañana» por **«La racha sube cuando ambos confirman el plan de mañana.»**

«Pendiente · tienes hasta las 11:59 pm» está bien.

«Julio · Confirmó a las 8:55 pm» es claro.

«Planificar mañana» respeta la tabla de Diseño.

Para el historial propondría **«Días planificados»** y, en pequeño, **«Hora de confirmación del día anterior»**.

«Se reinició: faltó un plan» mantiene el tono acordado. Lo conservaría.

### 7. Qué quitar

No quitaría el historial.

Si hiciera falta espacio, reduciría los avatares antes de reducir el tamaño de las horas o del botón principal.

### 8. Para el dedo y para el ojo

El número mide 68 en el dibujo, ligeramente más que los 64 de Diseño. Aquí funciona bien.

El texto marrón sobre amarillo tiene aproximadamente 11,7 a 1 de contraste. Excelente.

El botón principal mide 54.

Las filas del historial miden unos 40. No son botones, así que su tamaño es suficiente.

Los textos secundarios de las dos personas están en 13. Evitaría reducirlos más.

### 9. Contra los documentos

Cumple la regla 8 de Producto y el cálculo de la spec 02.

Los seis días completos, del viernes 18 al miércoles 23, coinciden con el número 6.

La spec 02 explica que cada fila representa el día planificado y que la hora corresponde a la noche anterior. Esa explicación todavía no se transmite del todo en la pantalla.

### 10. Estados que faltan

- Jesús confirmó y Julio sigue pendiente.
- Ninguno confirmó.
- Ambos confirmaron.
- Racha recién iniciada.
- Cero días.
- Racha recién perdida.
- Pareja con menos de siete días.
- Sin conexión.
- Actualización fallida.
- Cien días juntos.

### 11. Cambios exactos

1. Aclarar bajo el historial que las horas corresponden al día anterior.
2. Cambiar la frase de la tarjeta por «La racha sube cuando ambos confirman el plan de mañana».
3. Dibujar el estado en que Jesús ya cumplió y espera a Julio.
4. Probar números de tres cifras.
5. Mantener una sola aparición de las 11:59 pm.

---

# 11. Racha · Mañana listo

**9,6/10 · Lista**

### 1. Para qué sirve

Confirmar que ambos cumplieron y que la racha ya aumentó. Specs 02 y 03.

### 2. Qué manda

«7 días juntos».

Debajo se lee «Mañana listo · jueves 24».

La pantalla transmite que Jesús ya terminó lo que tenía que hacer. Es una recompensa adecuada para el compromiso que mantiene con Julio.

### 3. Recorrido

Después de confirmar mañana:

- Ver que la racha aumentó → **0 toques.**
- Comprobar que Julio cumplió → **0 toques.**
- Revisar las dos horas → **0 toques.**
- Volver a Hoy → **1 toque.**
- Cerrar la app → el gesto habitual del teléfono.

No hace falta aceptar otro mensaje ni cerrar una ventana de celebración.

### 4. Lo que está bien

- El cambio de seis a siete días tiene sentido.
- Los dos checks verdes comunican el resultado.
- El texto ya no insiste en obligaciones.
- La fecha del jueves aparece en la tarjeta.
- El jueves entra en el historial.
- El día del reinicio sale del historial al conservar únicamente siete fechas.
- No hay una acción adicional que Jesús tenga que resolver.

### 5. Problemas

- **Menor.** Persiste la posible confusión entre la fecha del plan y la fecha real de confirmación.
- **Menor.** «Mañana listo» puede ser suficiente para Jesús, aunque otra persona podría entender mejor «Plan de mañana listo». Mantendría la expresión acordada mientras funcione.
- **Menor.** El espacio inferior vacío es amplio. No lo considero un problema que necesite llenarse.

No encuentro ningún defecto que justifique cambiar esta composición.

### 6. Textos

«Racha», «Tú y Julio», «7 días juntos» y «Mañana listo · jueves 24» funcionan juntos.

«Confirmaste a las 9:48 pm» y «Confirmó a las 8:55 pm» distinguen correctamente a ambas personas.

Las siete filas del historial coinciden con la pantalla anterior más la nueva confirmación.

Los nombres abreviados de los días son consistentes.

Las cinco pestañas mantienen sus palabras habituales.

Solo añadiría la aclaración temporal del historial propuesta en la pantalla 10 si las pruebas muestran confusión.

### 7. Qué quitar

Nada.

No añadiría un botón «Entendido», otra tarjeta de éxito, confeti ni una nueva explicación sobre cómo ganar la racha.

### 8. Para el dedo y para el ojo

La tarjeta amarilla es más baja que en el estado pendiente. Ese cambio tiene sentido al desaparecer la explicación.

El número se lee sin esfuerzo.

Los checks verdes tienen buen contraste y están alineados.

El historial deja suficiente espacio entre fechas y horas.

No observo textos cortados ni zonas táctiles problemáticas.

### 9. Contra los documentos

Cumple la spec 02, la spec 03 y el apartado «Recompensas» de Producto.

La racha aumenta en cuanto confirma la segunda persona.

También representa correctamente la privacidad de cada uno.

La animación del número sigue pendiente de comprobar en el teléfono.

### 10. Estados que faltan

- Primer día de racha, con «1 día juntos» corregido a **«1 día juntos» o «1 día en equipo»** según la redacción final elegida.
- Racha de dos o tres cifras.
- Confirmación simultánea.
- Modificar el plan después de confirmar.
- Abrir la pestaña al día siguiente.
- Pérdida de conexión después de recibir la confirmación.

### 11. Cambios exactos

1. Mantener el diseño actual.
2. Preparar la variante de una sola jornada con «1 día juntos».
3. Reutilizar la misma aclaración de fechas que se adopte en la pantalla anterior.
4. Verificar que la celebración aparezca solo después de recibir la respuesta del servicio.

---

# 12. Hábitos

**8,3/10 · Lista con retoques**

### 1. Para qué sirve

Marcar lo que se repite hoy y revisar cómo fue la semana de cada hábito. Spec 06.

### 2. Qué manda

Los cuatro hábitos y sus círculos de la derecha.

Se entiende cuáles están hechos y cuáles faltan. Sin embargo, los 28 indicadores semanales añaden bastante información visual.

La pantalla funciona mejor para revisar hábitos que para marcarlos rápidamente. Esa última acción ya está bien cubierta en Hoy.

### 3. Recorrido

- Marcar un hábito → círculo derecho. **1 toque.**
- Desmarcarlo → mismo círculo. **1 toque.**
- Cambiar un hábito → título, modificar y guardar. Normalmente **3 toques** sin contar el texto.
- Crear uno → «Nuevo», campo, escribir y guardar. **3 toques y texto.**
- Dejar de repetirlo → título, «Dejar de repetir». Al menos **2 toques**.

Son recorridos adecuados.

### 4. Lo que está bien

- «Hoy: 2 de 4» se entiende.
- «Nuevo» está a la vista.
- Los contactos principales están a la derecha.
- La gota, el cohete, la persona caminando y el libro permiten reconocerlos.
- La frecuencia y la hora se leen juntas.
- Los días no cumplidos aparecen en gris.
- El hábito de Tindivo utiliza el mismo cohete que su área.
- La explicación inferior es breve.

### 5. Problemas

- **Medio.** Hay cuatro estados semanales que necesitan interpretación. Círculo lleno, círculo gris, círculo con borde y letra sin círculo. La raya añade un quinto.
- **Medio.** El miércoles aparece con borde cuando está pendiente, pero se confunde con los días anteriores cuando ya está hecho.
- **Medio.** Falta mostrar qué sucede un sábado con un hábito que solo toca de lunes a viernes. No debería ofrecerse como una obligación pendiente.
- **Medio.** Tocar el nombre para editar es poco evidente.
- **Menor.** En «Revisar números de Tindivo» el título está cerca del círculo de marcar.
- **Menor.** El contador de hoy podría generar dudas cuando existan seis hábitos activos y solo cuatro correspondan a ese día.

### 6. Textos

«Hábitos», «Hoy: 2 de 4» y «Nuevo» están bien.

«Tomar agua al despertar», «Revisar números de Tindivo», «Caminar 20 minutos» y «Leer 20 minutos» son concretos.

«Todos los días · 7:00 am», «Lun a vie · sin hora», «Todos los días · 4:00 pm» y «Todos los días · 9:30 pm» se entienden.

Usaría **«Sin hora»** de manera uniforme.

Las abreviaturas «Lu, Ma, Mi, Ju, Vi, Sá, Do» son una buena elección. Evitan confundir martes y miércoles.

«Se repiten solos. No cuentan para tu plan ni tu racha» es útil. Mantendría esa única frase.

### 7. Qué quitar

No quitaría la semana de cada hábito.

No añadiría una leyenda permanente con cinco explicaciones. Preferiría hacer más reconocible el día actual utilizando una marca pequeña común a todas las filas.

### 8. Para el dedo y para el ojo

Los círculos de marcar miden 44. Deben llegar a 48.

Los círculos del historial miden 32. Está bien si son informativos.

El riesgo es que parezcan botones. Los días pasados no deben poder marcarse.

Cada tarjeta tiene unos 110 de alto. Con seis hábitos habrá desplazamiento. Es aceptable.

Los colores mantienen buen contraste y no aparece rojo innecesario.

### 9. Contra los documentos

Cumple la mayor parte de la spec 06 y la regla 12 de Producto.

Queda por mostrar el tratamiento del hábito que hoy no corresponde.

El máximo de seis y la independencia respecto a las demás reglas permanecen como propuestas en la tabla de Producto. El dibujo es coherente con ellas.

### 10. Estados que faltan

- Sin hábitos.
- Un hábito.
- Seis hábitos activos.
- Intentar crear el séptimo.
- Hábito que hoy no toca.
- Ningún hábito previsto para hoy.
- Todos completados.
- Hábito sin área.
- Historial recién iniciado.
- Sin conexión.
- Edición y abandono de un hábito.

### 11. Cambios exactos

1. Identificar el día actual incluso después de completar el hábito.
2. Mostrar «Hoy no toca» cuando corresponda y sustituir su botón de marcar por una indicación neutral.
3. Ampliar a 48 la zona del círculo derecho.
4. Dar acceso a editar tocando todo el encabezado de la tarjeta, salvo el círculo.
5. Mantener el contador referido exclusivamente a los hábitos que tocan hoy.

---

# 13. Nuevo hábito

**7,8/10 · Lista con retoques**

### 1. Para qué sirve

Definir una vez algo que Jesús quiere repetir. Spec 06.

### 2. Qué manda

El campo «Leer 20 minutos» y las opciones de frecuencia.

Después aparecen hora, área e ícono. Visualmente todas esas secciones parecen tener casi la misma importancia.

Para crear un hábito deberían bastar el nombre y la frecuencia predeterminada.

### 3. Recorrido

- Crear un hábito diario sencillo → campo, escribir, guardar. **2 toques y texto** desde esta pantalla.
- Elegir lunes a viernes → **1 toque adicional.**
- Elegir días concretos → «Elegir días» y los días deseados.
- Elegir una hora → **1 toque** si acepta la sugerida.
- Elegir un área → **1 toque.**
- Elegir un ícono → **1 toque.**
- Guardar una configuración completa → normalmente **5 a 8 toques y texto**.

La cantidad es aceptable para algo que se configura una sola vez. El formulario tiene que dejar evidente que todas las decisiones adicionales son opcionales.

### 4. Lo que está bien

- El campo de nombre es grande.
- «Todos los días» aparece seleccionado.
- No se muestran siete días hasta que se pide elegirlos.
- Existe «Sin hora».
- Se puede diferenciar visualmente un hábito de otro.
- El botón de guardar está abajo y es fácil de encontrar.

### 5. Problemas

- **Medio.** «Área» aparece sin «Opcional». Al lado de Hora e Ícono sí aparece esa palabra. Parece que Jesús está obligado a escoger un área.
- **Medio.** No existe una opción visible «Sin área». La spec establece que se debe poder crear un hábito únicamente con texto.
- **Medio.** Elegir un ícono es opcional, pero no está claro cómo volver a utilizar el del área después de elegir uno propio.
- **Medio.** El formulario muestra seis íconos incluso si Jesús no tiene interés en personalizarlo.
- **Medio.** La captura muestra la hora 9:30 pm y el área Personal seleccionadas. Hace falta distinguir entre un ejemplo completado y los valores iniciales reales.
- **Menor.** La primera fila de áreas tiene tres opciones y la segunda solo una.
- **Menor.** Los nombres internos de varios íconos están en inglés en el dibujo. Esto afecta a quien utilice lectura de pantalla.

### 6. Textos

«Nuevo hábito» es correcto.

«Se repite solo los días que toca» resulta comprensible, aunque repite la idea que explica el apartado «Se repite».

«¿Qué quieres repetir?» es una buena pregunta.

«Leer 20 minutos» funciona.

«Todos los días», «Lun a vie» y «Elegir días» son claros.

«Hora · Opcional», «Sin hora», «9:30 pm» y «Otra hora» están bien.

Cambiaría «Área» por **«Área · Opcional»**.

Añadiría **«Sin área»**.

Mantendría «Ícono · Opcional».

«Guardar hábito» describe exactamente qué ocurrirá.

### 7. Qué quitar

Quitaría el subtítulo «Se repite solo los días que toca».

Ocultaría inicialmente las seis opciones de ícono detrás de una fila «Ícono · Usar el del área».

Jesús seguiría teniendo la posibilidad de elegir uno propio.

### 8. Para el dedo y para el ojo

Las fichas de frecuencia, hora y área miden 44 de alto.

Los seis íconos también miden 44. Con la separación actual caben bien a 390.

El botón principal mide 56 y tiene mucho espacio alrededor.

Las opciones seleccionadas tienen un contraste excelente.

La mayor prueba pendiente es el teclado. Al escribir, probablemente desaparezca buena parte del formulario y el botón inferior debe seguir siendo accesible.

### 9. Contra los documentos

La spec 06, líneas 91–96, establece que solo el texto es obligatorio.

La pantalla no transmite completamente esa regla. Es especialmente importante solucionar la ausencia de «Sin área» y la posibilidad de retirar un ícono personalizado.

La sincronización con Hoy y los límites de hábitos no pueden comprobarse mediante esta imagen.

### 10. Estados que faltan

- Formulario recién abierto.
- Nombre vacío.
- «Sin área».
- Sin ícono personalizado.
- Elegir días concretos.
- Ningún día elegido.
- Seis áreas disponibles.
- Edición de un hábito existente.
- «Dejar de repetir».
- Teclado abierto.
- Guardado fallido.

### 11. Cambios exactos

1. Cambiar «Área» por «Área · Opcional».
2. Añadir «Sin área».
3. Abrir con «Todos los días», «Sin hora» y sin personalización obligatoria.
4. Mostrar una fila «Ícono · Usar el del área» que permita desplegar los seis íconos.
5. Permitir retirar el ícono personalizado.
6. Quitar el subtítulo redundante.
7. Dibujar la variante de edición.

---

# 14. Misión

**8,0/10 · Lista con retoques**

### 1. Para qué sirve

Preparar una entrega antes de su fecha y saber cuánto falta. Spec 04.

### 2. Qué manda

«Viernes 25 de diciembre» y «En 2 días».

Es correcto. La fecha y el tiempo restante explican la urgencia.

Después se entiende que se ha completado uno de tres pasos y que todavía hay trabajo pendiente.

### 3. Recorrido

- Consultar el avance → **0 toques.**
- Completar un paso → casilla. **1 toque.**
- Cambiar la fecha de un paso → fecha, nuevo día, guardar. **3 toques.**
- Agregar un paso → campo, escribir, enviar. **2 toques y texto.**
- Cumplir la misión el viernes → botón de cumplimiento. **1 toque** previsto.

La acción de cambiar la fecha existe en la spec, pero cuesta descubrirla mirando la captura.

### 4. Lo que está bien

- El título de la misión es claro.
- La fecha completa evita confusiones.
- La barra de tres partes representa bien los tres pasos.
- El paso terminado se reconoce por la casilla y el texto tachado.
- Los pasos pendientes aparecen por fecha.
- La misión no puede marcarse cumplida dos días antes.
- Agregar un paso requiere muy poco esfuerzo.

### 5. Problemas

- **Medio.** Las fechas «Hoy · 9:00 am» y «Mañana · 9:00 am» parecen texto informativo. No se reconoce fácilmente que permiten cambiar el día.
- **Medio.** Al agregar un paso, Jesús no sabe qué fecha recibirá automáticamente. La spec dice que irá al día anterior a la misión.
- **Medio.** «En 2 días» utiliza amarillo. Diseño reserva ese color para la racha y la planificación de mañana.
- **Medio.** El aviso sobre cuándo se puede marcar la misión está separado por más de media pantalla del contenido al que se refiere.
- **Menor.** Los tres maletines repiten la misma área, que ya aparece escrita en cada paso y en el encabezado.
- **Menor.** Cada paso tiene una tarjeta separada. Es diferente al patrón de las tareas agrupadas en Hoy.

### 6. Textos

«Entregar el bot», «Misión · Trabajo» y «Viernes 25 de diciembre» funcionan.

«En 2 días» aporta información útil.

«1 de 3 pasos hechos» se entiende.

«Pasos» es suficiente como título.

«Definir las respuestas del bot», «Probar el bot con datos reales» y «Preparar la demo» son tareas concretas.

«Lun 21», «Hoy · 9:00 am» y «Mañana · 9:00 am» son correctos.

Cambiaría «Agregar un paso» por **«Agregar un paso para el jueves»** cuando esa sea la fecha asignada.

Cambiaría «El viernes vas a poder marcarla cumplida» por **«Podrás marcarla cumplida el viernes.»**

### 7. Qué quitar

Agruparía los tres pasos en una sola tarjeta.

Si todos pertenecen a Trabajo, quitaría los tres maletines repetidos y conservaría el nombre de área bajo cada tarea.

Así quedaría más espacio para indicar que las fechas son editables.

### 8. Para el dedo y para el ojo

Las filas de pasos tienen 64 de alto. Son legibles.

Las casillas visibles miden 28 dentro de una superficie de 44.

Las fechas necesitan una zona de toque generosa. El texto de 13 por sí solo no basta.

La fecha principal está cerca del límite horizontal junto al aviso de dos días.

El texto tachado del paso completado sigue siendo legible.

### 9. Contra los documentos

Cumple la mayor parte de la spec 04.

La fecha de cada paso debe abrir ¿Cuándo?. En el programa que dibuja esta captura aparece como texto común, así que todavía falta representar esa interacción.

El amarillo del contador contradice la regla de color de Diseño, líneas 50–53. Como la propia guía indica que prevalece la captura, conviene resolver esa diferencia de forma explícita.

También falta representar la misión sin pasos, uno de los casos expresamente mencionados por Jesús.

### 10. Estados que faltan

- Misión sin pasos.
- Misión con diez pasos.
- Todos los pasos completados antes de la fecha.
- Misión que ocurre hoy.
- Misión vencida.
- Misión cumplida.
- Misión sin área.
- Paso añadido cuando la misión es mañana.
- Paso añadido el mismo día de la misión.
- Cambio de fecha.
- Eliminar una misión conservando sus pasos.

### 11. Cambios exactos

1. Hacer que la fecha de cada paso parezca pulsable.
2. Indicar la fecha que recibirá un paso nuevo.
3. Mover «Podrás marcarla cumplida el viernes» debajo de la tarjeta de avance.
4. Cambiar el amarillo de «En 2 días» por el tono suave del área o un fondo neutro.
5. Agrupar los pasos en una tarjeta.
6. Dibujar los estados sin pasos, del día de la misión y vencida.

---

# 15. Perfil

**8,9/10 · Lista con retoques**

### 1. Para qué sirve

Consultar la cuenta y ajustar las pocas preferencias necesarias. Specs 03 y 07.

### 2. Qué manda

El nombre de Jesús y los ajustes disponibles.

La pantalla no necesita una acción dominante. Es un lugar de consulta y configuración.

Las tres agrupaciones se entienden bien.

### 3. Recorrido

- Editar el nombre → «Editar», escribir, guardar. **2 toques y texto** como mínimo.
- Gestionar áreas → «Áreas». **1 toque.**
- Cambiar la alarma → fila de alarma, elegir hora y aceptar. Normalmente **3 toques**.
- Cambiar la vista inicial → «Hoy se abre en», elegir vista. **2 toques** si se guarda al elegir.
- Consultar el compañero de racha → **0 toques.**
- Cerrar sesión → acción y confirmación, si se incluye. **1 o 2 toques.**

### 4. Lo que está bien

- Se ve el nombre y el correo.
- El botón «Editar» está junto a la cuenta.
- El número de áreas es visible.
- Julio aparece como información y carece de flecha.
- Las preferencias muestran su valor actual.
- «Cerrar sesión» está separado y en rojo.
- No hay ajustes que distraigan del propósito de la app.

### 5. Problemas

- **Medio.** «Editar» aparece junto al nombre y al correo. La spec solo permite cambiar el nombre. Podría dar la impresión de que ambos se pueden editar.
- **Medio.** «Vista por horas desde» es largo y queda cerca de «7:00 am». Con letra ampliada puede resultar incómodo.
- **Medio.** No se ve qué sucede al intentar cerrar sesión si existen capturas pendientes de enviar.
- **Menor.** El correo de ejemplo es corto. Una dirección laboral larga podría chocar con «Editar».
- **Menor.** El título «Hoy se abre en» resulta algo extraño sin leer inmediatamente el valor de la derecha.

### 6. Textos

«Perfil», «Jesús» y el correo son correctos.

Cambiaría «Editar» por **«Editar nombre»**, siempre que quepa. Otra solución sencilla es mantener «Editar» y titular la hoja siguiente «Cambiar nombre».

«Áreas · 4» y «Racha con · Julio» se entienden.

«Alarma para planificar · 9:30 pm» es claro.

Cambiaría «Vista por horas desde» por **«Inicio de la agenda»** si Jesús reconoce esa palabra. Para mantener el vocabulario actual, prefiero **«Por horas desde»**.

«Hoy se abre en · Lista» podría quedar como **«Vista inicial de Hoy · Lista»**.

«Cerrar sesión» es correcto.

### 7. Qué quitar

No quitaría ningún ajuste.

Sí evitaría que los títulos de las preferencias ocupen más de dos líneas.

La cantidad actual es suficiente para el perfil básico que pidió Jesús.

### 8. Para el dedo y para el ojo

Las filas tienen un mínimo de 56. Son cómodas.

El avatar mide 56, lo que ayuda a identificar la cuenta.

El botón de editar mide 44.

Los valores secundarios están alineados a la derecha y se leen bien.

El rojo de cerrar sesión tiene aproximadamente 6,6 a 1 de contraste sobre blanco.

### 9. Contra los documentos

Cumple R16, la spec 03 y la spec 07.

También se respeta la regla de no cambiar de compañero desde la app.

Arquitectura establece que las preferencias de alarma y vista se guardan en el teléfono. Si Jesús cambia de dispositivo, necesita saber que esos ajustes pueden volver a los valores iniciales. No añadiría un aviso permanente por ello.

El cierre de sesión con capturas pendientes sí merece una regla escrita.

### 10. Estados que faltan

- Edición del nombre.
- Correo largo.
- Nombre largo.
- Selector de alarma.
- Selector del inicio de agenda.
- Selector de vista inicial.
- Permisos de alarma desactivados.
- Sin conexión.
- Cierre de sesión con capturas pendientes.
- Error de cierre de sesión.

### 11. Cambios exactos

1. Aclarar que se edita el nombre.
2. Cambiar «Vista por horas desde» por «Por horas desde».
3. Cambiar «Hoy se abre en» por «Vista inicial de Hoy».
4. Permitir que un correo largo ocupe dos líneas.
5. Definir cómo se protegen las capturas pendientes al cerrar sesión.

---

# 16. Áreas

**9,6/10 · Lista**

### 1. Para qué sirve

Ver, crear y cambiar las categorías de vida de Jesús. Spec 07.

### 2. Qué manda

Las cuatro áreas disponibles.

Cada una tiene nombre, color e ícono. El lápiz indica que se puede modificar.

La pantalla tiene exactamente la cantidad de información que necesita.

### 3. Recorrido

- Editar Trabajo → tocar su fila o lápiz. **1 toque.**
- Crear un área → «Nueva». **1 toque.**
- Cambiar el color → abrir área, nuevo color, guardar. **3 toques.**
- Volver al perfil → flecha. **1 toque.**

No sobra ningún paso.

### 4. Lo que está bien

- La lista comparte una tarjeta.
- Las cuatro filas tienen la misma estructura.
- Los íconos coinciden con los que aparecen en las tareas.
- No hay estadísticas ni configuraciones avanzadas.
- «Nueva» se encuentra arriba a la derecha.
- No hay avisos de eliminación mientras Jesús solo está consultando.
- El espacio inferior queda libre.

### 5. Problemas

- **Menor.** Con seis áreas falta saber cómo se presenta el límite y qué ocurre con «Nueva».
- **Menor.** Dos áreas podrían acabar usando el mismo color y el mismo ícono. El nombre permitiría distinguirlas aquí, aunque en Semana sería más difícil.
- **Menor.** El lápiz es pequeño si se interpreta como único punto de toque. La fila completa ya está planteada como pulsable, así que conservaría ese comportamiento.

No encuentro problemas graves ni medios en la composición mostrada.

### 6. Textos

«Áreas» describe bien la pantalla.

«Nueva» se entiende por el contexto.

«Trabajo», «Tindivo», «Finanzas» y «Personal» coinciden con las demás pantallas.

No hace falta explicar qué es un área. Los ejemplos ya lo hacen.

Con el máximo alcanzado propondría **«Ya tienes 6 áreas»**.

No mostraría permanentemente el máximo mientras todavía se puedan crear más.

### 7. Qué quitar

Nada.

También evitaría añadir una fila editable llamada «Sin área». Esa expresión representa la ausencia de categoría y no debería confundirse con una categoría creada por Jesús.

### 8. Para el dedo y para el ojo

Las filas tienen un mínimo de 60.

Los cuadros de ícono miden 40. El lápiz mide 20, dentro de una fila completa que se puede tocar.

Los títulos tienen buen tamaño y suficiente separación.

Los colores se distinguen claramente.

La sombra y las líneas interiores son suaves. No hay recortes.

### 9. Contra los documentos

Cumple la regla 13 de Producto y el apartado «Áreas» de la spec 07.

El orden coincide con las cuatro áreas iniciales definidas en la spec 01.

Se respeta la decisión de evitar reordenamiento manual y configuraciones innecesarias.

El máximo de seis sigue siendo una propuesta de Producto.

### 10. Estados que faltan

- Seis áreas.
- Ningún área creada.
- Crear área nueva.
- Nombres largos.
- Dos nombres similares.
- Intentar crear una séptima.
- Error al guardar.
- Sin conexión.
- Regresar después de eliminar un área.

### 11. Cambios exactos

1. Mantener esta pantalla.
2. Garantizar que toda la fila abra la edición.
3. Dibujar el estado con seis áreas.
4. Preparar el mensaje que explica el límite cuando se alcance.

---

# 17. Editar área

**8,8/10 · Lista con retoques**

### 1. Para qué sirve

Cambiar el nombre, el color o el ícono de un área y, si hace falta, eliminarla. Spec 07.

### 2. Qué manda

«Editar Tindivo» y el campo con el nombre.

Después se reconocen las opciones de color e ícono.

La hoja inferior es una buena solución. Permite recordar qué área se está editando sin salir de la lista.

### 3. Recorrido

- Cambiar nombre → campo, escribir, guardar. **2 toques y texto.**
- Cambiar color → color, guardar. **2 toques.**
- Cambiar ícono → ícono, guardar. **2 toques.**
- Cambiar ambos → color, ícono, guardar. **3 toques.**
- Eliminar → «Eliminar área», confirmar. **2 toques.**
- Cancelar → cerrar la hoja. **1 gesto.**

Es un recorrido corto.

### 4. Lo que está bien

- El color actual se identifica por el borde y el check.
- El ícono actual tiene un borde reconocible.
- Las seis opciones caben sin desplazamiento horizontal.
- Guardar es claramente la acción principal.
- Eliminar está separado y utiliza rojo.
- La advertencia de eliminación no ocupa espacio antes de necesitarla.

### 5. Problemas

- **Medio.** El ícono seleccionado se distingue principalmente por el borde y el color suave. El color seleccionado tiene además un check. Son dos maneras distintas de expresar la misma elección.
- **Medio.** Todavía no se muestra cómo se confirma la eliminación ni cuántas cosas resultarán afectadas.
- **Medio.** Los tonos suaves y de texto para rosa y turquesa siguen sin definirse. Un área nueva utilizará esos colores en varias pantallas.
- **Menor.** Con el teclado abierto es probable que algunas opciones queden ocultas.
- **Menor.** «Editar Tindivo» puede quedar desactualizado visualmente mientras se escribe un nombre nuevo.

### 6. Textos

«Editar Tindivo» identifica bien la categoría.

«Tindivo» dentro del campo es correcto.

«Color» e «Ícono» son suficientes.

«Guardar» se entiende porque hay una sola cosa en edición.

«Eliminar área» debe mantenerse completo.

Para la confirmación usaría el texto previsto en la spec, con los datos reales:

> **¿Eliminar Tindivo?**  
> 12 tareas, 1 hábito y 1 misión pasarán a Sin área.  
> No se borrará ninguna de esas cosas.

Botones **«Cancelar»** y **«Eliminar área»**.

### 7. Qué quitar

Nada de la hoja actual.

No añadiría nombres visibles debajo de los seis colores ni de los seis íconos. Sí deben tener nombres en español para la lectura de pantalla.

### 8. Para el dedo y para el ojo

Cada color e ícono mide 44.

Tienen suficiente separación a 390 para ampliar la zona táctil a 48.

Comprobé el contraste del blanco sobre los seis colores fuertes.

| Color | Contraste aproximado |
|---|---:|
| Azul | 6,7 a 1 |
| Naranja | 5,2 a 1 |
| Verde | 5,0 a 1 |
| Morado | 7,1 a 1 |
| Rosa | 6,0 a 1 |
| Turquesa | 5,5 a 1 |

Todos permiten utilizar texto blanco en «Hecha» con el contraste que pide Diseño.

### 9. Contra los documentos

La hoja coincide con la spec 07.

La regla 13 exige confirmar la eliminación con las cantidades reales. Esta captura llega hasta el momento anterior. Falta dibujar el paso siguiente.

Diseño reconoce que todavía faltan los tonos complementarios de rosa y turquesa.

El código que dibuja los íconos utiliza nombres internos como `rocket` y `briefcase`. En la app deben anunciarse como «Cohete» y «Maletín».

### 10. Estados que faltan

- Crear área.
- Nombre vacío.
- Nombre repetido.
- Nombre largo.
- Color nuevo seleccionado.
- Ícono nuevo seleccionado.
- Teclado abierto.
- Eliminar área con contenido.
- Eliminar área vacía.
- Error al guardar o eliminar.

### 11. Cambios exactos

1. Dibujar la confirmación de eliminación con cantidades reales.
2. Definir los tonos de texto y fondo suave de rosa y turquesa.
3. Garantizar que la selección del ícono se reconozca sin depender exclusivamente del color.
4. Dar 48 de zona de toque a cada opción.
5. Traducir los nombres accesibles de los íconos.
6. Mantener la advertencia de eliminación fuera de la hoja inicial.

---

# 18. Alarma para planificar

**9,5/10 · Lista**

### 1. Para qué sirve

Hacer que Jesús vuelva a la app y deje decidido mañana antes de perder la racha. Spec 03.

### 2. Qué manda

Las 9:30 pm y «Hora de planificar mañana».

Después aparece el motivo personal más fuerte de la app. Julio ya confirmó y falta Jesús.

El botón «Planificar ahora» se reconoce inmediatamente.

Es una pantalla que responde directamente a lo que Jesús dijo que sí le funciona.

### 3. Recorrido

- Empezar a planificar → «Planificar ahora». **1 toque.**
- Confirmar si ya tiene dos tareas elegidas → «Confirmar mañana». **1 toque adicional.**
- Posponer → «Recordarme en 30 minutos». **1 toque.**
- Ignorar → según la spec, vuelve a sonar.

El recorrido completo puede resolverse en dos toques. Es excelente.

### 4. Lo que está bien

- La hora es realmente grande.
- El amarillo diferencia la alarma del resto de la app.
- La composición es sencilla.
- El texto sobre Julio utiliza una motivación real.
- Se ve la hora límite.
- La racha aparece sin convertirse en otro botón.
- Las dos acciones de abajo tienen una jerarquía clara.
- No hay tareas ni decisiones antes de entrar a planificar.

### 5. Problemas

- **Medio.** «Faltas tú» funciona mientras el estado de Julio sea reciente y fiable. Si se muestra con información antigua podría ejercer una presión equivocada.
- **Medio.** El estado después de las 11:30 pm es especialmente importante. La captura actual ofrece posponer y todavía falta dibujar la variante sin esa opción.
- **Menor.** «Hora de planificar mañana» ocupa casi todo el ancho disponible. Con letra más grande necesitará dos líneas.
- **Menor.** La hora del dibujo está en 68, mientras Diseño indica 56. El resultado actual es bueno, aunque la guía necesita actualizarse.

### 6. Textos

«9:30 pm» coincide con Perfil.

«Hora de planificar mañana» se entiende al instante.

«Julio ya confirmó su día. Faltas tú.» es directo y responde al compromiso social de Jesús.

«Tienes hasta las 11:59 pm» es correcto.

«Llevan 6 días juntos» coincide con Racha.

«Planificar ahora» es una buena acción.

«Recordarme en 30 minutos» explica la consecuencia exacta.

Cuando no haya información de Julio dejaría simplemente:

> Hora de planificar mañana  
> Tienes hasta las 11:59 pm.

### 7. Qué quitar

Nada de la variante mostrada.

Desde las 11:30 pm quitaría «Recordarme en 30 minutos», como ya establece la spec.

Sin conexión quitaría la afirmación sobre Julio.

### 8. Para el dedo y para el ojo

El contraste del texto sobre amarillo es excelente.

«Planificar ahora» mide 58 de alto.

«Recordarme en 30 minutos» mide 52.

Los dos controles son fáciles de alcanzar.

El espacio libre es adecuado para una alarma que puede aparecer con el teléfono bloqueado y el usuario medio dormido.

La hora grande se justifica en este contexto.

### 9. Contra los documentos

Cumple la regla 9 de Producto y el apartado «Alarma de planificar» de la spec 03.

La arquitectura reconoce que la pantalla completa depende del comportamiento del teléfono y de los permisos.

Doy por aprobado el diseño. La garantía de que la alarma realmente despierte o interrumpa a Jesús requiere una prueba física.

### 10. Estados que faltan

- Julio todavía no confirmó.
- Sin conexión.
- Las 11:30 pm.
- Las 11:59 pm.
- Alarma ignorada durante tres minutos.
- Segundo aviso.
- Cruce de medianoche.
- Permiso denegado.
- Teléfono bloqueado.
- Teléfono desbloqueado.
- Confirmación previa desde Claude.

### 11. Cambios exactos

1. Mantener la composición actual.
2. Dibujar la variante de las 11:30 pm sin posponer.
3. Dibujar la variante sin datos recientes de Julio.
4. Preparar el texto posterior a medianoche, «Hora de organizar hoy».
5. Probar que «Planificar ahora» siempre abra la fecha correcta.

---

# 19. Entrar

**9,7/10 · Lista**

### 1. Para qué sirve

Entrar en Isiteki mediante un código enviado al correo. Spec 03.

### 2. Qué manda

El nombre Isiteki, el campo de correo y «Enviarme un código».

En algunos segundos se entiende qué es la app y qué hay que hacer para entrar.

Es la pantalla más sencilla de las 23.

### 3. Recorrido

- Tocar el correo.
- Escribir la dirección.
- Pulsar «Enviarme un código».

**2 toques y texto.**

Si el teclado permite enviar directamente, se puede terminar desde él.

No hay contraseña nueva, confirmación de contraseña ni formulario de registro adicional.

### 4. Lo que está bien

- La marca es reconocible.
- El check se relaciona con completar tareas.
- El nombre tiene suficiente presencia.
- La frase de presentación conecta con el problema de Jesús.
- El campo tiene una etiqueta visible.
- El botón describe la acción.
- Se explica que no hay contraseña.
- No hay ninguna distracción.

### 5. Problemas

- **Menor.** El texto inferior ocupa dos líneas. La segunda contiene solamente «contraseña». Se podría distribuir mejor.
- **Menor.** El formulario está centrado verticalmente. Con el teclado abierto deberá subir para que el botón siga accesible.
- **Menor.** El botón parece activo con el campo vacío. Falta representar cómo se valida un correo incompleto.

No pediría cambios importantes en el diseño.

### 6. Textos

«Isiteki» tiene una presencia adecuada.

«Empieza por lo primero.» resume muy bien el propósito.

«Tu correo» es breve y familiar.

«nombre@correo.com» es reconocible como ejemplo.

«Enviarme un código» indica exactamente qué va a ocurrir.

«Te llega un código de 6 números. No hay contraseña.» se entiende.

Si se quisiera acortar, podría quedar como **«Recibirás un código de 6 números.»** Sin embargo, la aclaración sobre la contraseña puede evitar dudas en el primer uso.

### 7. Qué quitar

Nada importante.

No añadiría botones sociales, una explicación de todas las funciones de la app ni una presentación de varias pantallas.

### 8. Para el dedo y para el ojo

El formulario tiene márgenes de 24, algo mayores que en las pantallas de trabajo. Funciona bien en una pantalla de entrada.

Campo y botón miden 56.

La pista del correo tiene aproximadamente 6 a 1 de contraste sobre blanco. Es legible.

El texto principal oscuro supera ampliamente el contraste exigido.

La composición respira y no encuentro elementos cortados.

### 9. Contra los documentos

Cumple el primer paso de «Entrar» de la spec 03 y la autenticación descrita en Arquitectura.

No exige información fuera del alcance previsto.

Las cuentas se crean de la forma definida en la spec 01. Esta pantalla necesita resolver qué se comunica cuando el correo no puede utilizarse.

### 10. Estados que faltan

- Correo vacío.
- Formato incorrecto.
- Correo largo.
- Teclado abierto.
- Enviando el código.
- Sin conexión.
- Error del servicio.
- Solicitudes demasiado seguidas.

### 11. Cambios exactos

1. Mantener el diseño actual.
2. Preparar el mensaje «Revisa tu correo. Parece que falta algo.» para un formato incompleto.
3. Cambiar temporalmente el botón a «Enviando…» mientras espera.
4. Asegurar que el teclado no cubra el botón.
5. Mantener el correo escrito si falla el envío.

---

# 20. Entrar con código

**9,0/10 · Lista con retoques**

### 1. Para qué sirve

Completar el acceso introduciendo los seis números enviados al correo. Spec 03.

### 2. Qué manda

Las seis casillas y los tres números introducidos.

«Entrar» aparece claramente desactivado. Es el comportamiento correcto para el estado mostrado.

### 3. Recorrido

- Escribir los seis números → introducirlos de forma continua, pulsar «Entrar».
- Pegar el código completo → pegar, «Entrar». **2 acciones principales.**
- Corregir un número → tocar la posición, escribir y entrar.
- Cambiar el correo → «Usar otro correo». **1 toque.**
- Pedir otro código → esperar el contador y pulsar la acción. **1 toque.**

Jesús no debería tener que tocar cada casilla por separado.

### 4. Lo que está bien

- La dirección de correo se destaca.
- Los números tienen un tamaño excelente.
- La cuarta casilla indica dónde se va a escribir.
- El botón desactivado se reconoce.
- El contador evita repetir solicitudes inmediatamente.
- Existe una salida para corregir el correo.
- No hay información irrelevante.

### 5. Problemas

- **Medio.** La cuarta casilla vacía tiene prácticamente el mismo borde que las tres completadas. Falta un cursor o una señal más clara de escritura.
- **Medio.** La imagen no demuestra que se pueda pegar el código entero. En el programa del dibujo aparecen seis campos independientes de un carácter. Es importante resolverlo correctamente en Android.
- **Menor.** El borde de las casillas pendientes tiene un contraste aproximado de 2,5 a 1 sobre blanco. Podría ser algo más oscuro.
- **Menor.** «¿No llegó? Puedes pedir otro en 0:42» resulta un poco largo para una línea de ayuda.
- **Menor.** Hay dos caminos para volver al correo. La flecha y el enlace inferior. Aquí conservaría ambos.

### 6. Textos

«Revisa tu correo» es claro.

«Te enviamos un código de 6 números a nombre@correo.com» resuelve bien la duda de a qué dirección se envió.

«Entrar» es correcto.

Cambiaría «¿No llegó? Puedes pedir otro en 0:42» por **«Podrás pedir otro código en 0:42»**.

Al terminar la espera mostraría **«Enviar otro código»**.

«Usar otro correo» está bien.

Para un código equivocado, mantendría la frase de la spec:

> Ese código no es. Revísalo o pide otro.

### 7. Qué quitar

Nada importante.

No añadiría una segunda explicación sobre las contraseñas ni el número de paso.

### 8. Para el dedo y para el ojo

Las casillas miden 48 × 60. Son cómodas.

Las seis ocupan 288 de ancho, sin contar separaciones. Caben a 390 y deberían caber a 360 con márgenes ajustados.

El botón mide 56.

El texto desactivado mantiene una buena legibilidad. El gris comunica que todavía no se puede continuar.

La dirección de correo debe admitir varias líneas.

### 9. Contra los documentos

Cumple visualmente la spec 03.

La activación de «Entrar» al completar seis números y la posibilidad de pegar el código tienen que verificarse en la implementación.

El dibujo utiliza una indicación de desactivado, pero sigue teniendo un enlace al siguiente ejemplo. Es una limitación del lienzo, no una garantía del funcionamiento real.

### 10. Estados que faltan

- Ningún número escrito.
- Código completo.
- Código pegado.
- Código incorrecto.
- Código vencido.
- Tiempo de espera terminado.
- Reenvío en curso.
- Error de conexión.
- Correo largo.
- Teclado numérico abierto.

### 11. Cambios exactos

1. Utilizar una sola entrada de código que visualmente se divida en seis casillas.
2. Mostrar el cursor en la posición actual.
3. Permitir pegar los seis números incluso si ya se escribieron algunos.
4. Cambiar el contador por «Podrás pedir otro código en 0:42».
5. Dibujar el estado de código incorrecto.
6. Desactivar de verdad «Entrar» mientras falten números.

---

# 21. Hoy · Listo por hoy

**8,8/10 · Lista con retoques**

### 1. Para qué sirve

Decirle a Jesús que ya cumplió lo que había elegido y que puede descansar. Spec 03.

### 2. Qué manda

«Listo por hoy».

El verde y el check grande comunican que terminó algo importante.

La pantalla tiene valor más allá de marcar tareas. Responde a la culpa que Jesús siente cuando tiene tiempo libre.

### 3. Recorrido

- Comprobar que terminó → **0 toques.**
- Revisar las tareas hechas → «Ver 3 tareas hechas». **1 toque.**
- Deshacer una tarea → abrir las hechas, desmarcar. **2 toques.**
- Marcar un hábito → círculo. **1 toque.**
- Consultar la próxima misión → su fila. **1 toque.**
- Planificar mañana → tarjeta amarilla, confirmar si ya está preparado. **2 toques.**
- Cerrar la app → ningún paso adicional dentro de Isiteki.

### 4. Lo que está bien

- La recompensa tiene suficiente presencia.
- Las tareas terminadas permanecen plegadas.
- Los hábitos pendientes no impiden el cierre del día.
- La próxima misión sigue visible.
- El mensaje sobre Julio aparece en la planificación nocturna.
- La captura sigue disponible por si surge una idea.

### 5. Problemas

- **Medio.** En Hoy había dos tareas adicionales anotadas. Aquí desaparece cualquier acceso visible a ellas. Jesús puede interpretar que se borraron.
- **Medio.** «Hiciste tus 3 tareas» puede resultar incorrecto si durante el día terminó una, agregó otra y llegó a completar cuatro o cinco.
- **Medio.** La pantalla anterior de Semana mostraba dos tareas ya hechas. Si estas tres se suman a aquellas, «Ver 3 tareas hechas» necesita aclarar si muestra solo el plan o todas las completadas.
- **Menor.** La tarjeta amarilla vuelve a introducir una obligación. Está justificada si Julio confirmó, pero conviene mantener la sensación de cierre.
- **Menor.** El énfasis verde debe distinguirse del color natural de una tarea de Finanzas completada.

### 6. Textos

«Hoy», «Mié 23 dic», «Por horas», la racha y el perfil mantienen el contexto.

«Listo por hoy» es excelente.

Cambiaría «Hiciste tus 3 tareas. Lo demás puede esperar» por **«Terminaste lo que elegiste. Lo demás puede esperar.»**

Esta frase funciona con dos, tres o más tareas completadas durante el día.

«Ver 3 tareas hechas» es correcto si realmente hay tres.

«Hábitos · 2 de 4 hoy» mantiene su independencia.

«Entregar el bot · viernes · en 2 días» sigue siendo útil.

«Planificar mañana · Julio ya confirmó. Tienes hasta las 11:59 pm» es adecuado para la noche.

### 7. Qué quitar

Quitaría la cifra del mensaje principal si puede provocar inconsistencias.

Mantendría la cifra en el enlace que permite consultar las tareas hechas.

No añadiría un botón para buscar más trabajo ni una invitación a llenar el tiempo libre.

### 8. Para el dedo y para el ojo

La tarjeta verde ocupa unos 206 de alto. Tiene presencia suficiente.

El texto verde oscuro sobre verde suave tiene aproximadamente 7,8 a 1 de contraste.

El check grande se entiende como resultado, no como un botón que deba pulsarse.

Los hábitos mantienen los mismos requisitos de toque que en Hoy normal.

El espacio libre inferior ayuda al mensaje de descanso.

### 9. Contra los documentos

Cumple la regla 10 de Producto y el requisito R9.

Arquitectura establece que el límite de tres corresponde a elegidas pendientes a la vez. No limita el total de tareas que pueden terminarse durante el día.

Por ello, el contador debe calcularse con datos reales y distinguir qué tareas se están mostrando.

La spec 02 también dice que borrar todas las elegidas después de confirmar no activa «Listo por hoy». Ese caso necesita una comprobación.

### 10. Estados que faltan

- Dos elegidas completadas.
- Más de tres tareas completadas durante el día.
- Tareas adicionales todavía pendientes.
- Hábitos pendientes.
- Sin hábitos.
- Sin próxima misión.
- Mañana ya confirmado.
- Primera tarea deshecha.
- Día en que se retiraron todas las elegidas sin completar ninguna.

### 11. Cambios exactos

1. Cambiar el mensaje por «Terminaste lo que elegiste. Lo demás puede esperar».
2. Calcular «Ver X tareas hechas» con el número real que se mostrará.
3. Conservar un acceso discreto a las anotadas que sigan pendientes, por ejemplo «2 anotadas para hoy».
4. Evitar que esas anotadas parezcan nuevas obligaciones.
5. Mostrar también la variante con mañana ya confirmado.

---

# 22. Hoy sin plan

**7,5/10 · Hay que rehacer algo**

### 1. Para qué sirve

Ayudar a Jesús a organizar el día cuando no lo dejó decidido la noche anterior. Spec 03.

### 2. Qué manda

«Elige por dónde empezar» y «Planificar hoy».

El comienzo es bueno. La pantalla ofrece una salida sin reprocharle que no haya planificado.

El problema aparece al mirar las tareas que están debajo.

### 3. Recorrido

- Planificar hoy → «Planificar hoy».
- Revisar las dos tareas que ya estaban anotadas.
- Pulsar «Confirmar hoy».

Deberían ser **2 toques** si ambas pueden quedar elegidas automáticamente.

También se puede:

- Completar directamente una anotada mediante su casilla. **1 toque.**
- Marcar un hábito. **1 toque.**
- Capturar una tarea. **2 toques y texto.**

Existen dos formas de empezar. Una incluye confirmar un plan. La otra permite comenzar a ejecutar sin hacerlo. La diferencia debería ser evidente.

### 4. Lo que está bien

- El título tiene un tono amable.
- El botón principal es inequívoco.
- Se muestran las dos tareas que ya estaban anotadas.
- El usuario puede aprovechar lo que ya había decidido.
- Los hábitos siguen funcionando.
- La racha perdida se menciona con discreción.
- No hay mensajes de culpa.

### 5. Problemas

- **Grave.** La siguiente pantalla de «Planificar hoy» todavía no está dibujada. En la fuente del lienzo, este botón dirige al mismo ejemplo de «Jueves 24 · Mañana». Es justo el recorrido que debe ayudar a Jesús cuando se saltó la planificación nocturna.
- **Medio.** Las dos tareas tienen casillas de completar. Mientras el título pide elegir por dónde empezar, Jesús podría pensar que las casillas sirven para elegirlas.
- **Medio.** La pantalla dice «Elige 2 o 3 tareas», aunque ya hay dos anotadas. Puede parecer que deberá buscarlas o seleccionarlas de nuevo.
- **Medio.** No existe un acceso visible a Planificar mañana. Si Jesús llega por la noche con hoy sin confirmar, necesita poder preparar el día siguiente.
- **Medio.** Falta contemplar que pueda existir una misión próxima incluso cuando hoy no tenga plan.
- **Menor.** «Esta noche puedes empezar otra racha con Julio» sugiere esperar hasta la noche, aunque puede preparar mañana antes.

### 6. Textos

«Elige por dónde empezar» es una buena expresión. La conservaría.

Cambiaría «Hoy todavía no tiene plan. Elige 2 o 3 tareas» por **«Ya tienes 2 tareas anotadas. Puedes empezar con esas.»** cuando existan dos.

El botón «Planificar hoy» es correcto.

«Anotadas para hoy» diferencia esas tareas de las elegidas.

«Revisar métricas de la semana», «3:00 pm · Trabajo», «Ordenar el escritorio» y «Sin hora · Personal» se entienden.

«Hábitos · 2 de 4 hoy» funciona.

Cambiaría el último mensaje por:

> Al confirmar mañana con Julio pueden empezar otra racha.

Esta frase explica cómo se recupera el hábito sin insinuar que hoy puede recuperar la racha perdida.

### 7. Qué quitar

Quitaría la instrucción genérica «Elige 2 o 3 tareas» cuando ya haya suficientes anotadas.

No quitaría la posibilidad de completar tareas directamente.

Sí revisaría cómo distinguir visualmente completar una tarea de elegir una para el plan.

### 8. Para el dedo y para el ojo

La tarjeta superior es cómoda. El botón mide 54.

Las dos anotadas mantienen las filas de 60 y las casillas de 28.

La disposición visual es buena. El problema principal es el significado de las acciones.

Hay suficiente espacio inferior para incluir la próxima misión y «Planificar mañana» cuando correspondan.

### 9. Contra los documentos

Cumple parcialmente la spec 03.

La regla 4 de Producto permite confirmar tanto hoy como mañana.

La spec 02 establece que confirmar hoy en la mañana organiza el día, aunque no recupera la racha.

Esa diferencia todavía no tiene una representación completa.

La cuarta ronda de [AUDITORIA.md](docs/AUDITORIA.md) ya dejó pendiente dibujar «Planificar hoy». Sigue siendo necesario.

### 10. Estados que faltan

- Hoy sin ninguna tarea anotada.
- Hoy con una sola tarea.
- Hoy con dos tareas.
- Hoy con cinco tareas.
- Primera apertura de la app.
- Racha anterior perdida.
- Mañana ya confirmado.
- Hoy sin plan a las 10 pm.
- Misión que ocurre hoy.
- Pantalla «Confirmar hoy».
- Resultado después de confirmar hoy.

### 11. Cambios exactos

1. Dibujar la pantalla siguiente con «Miércoles 23 · Hoy» y «Confirmar hoy».
2. Mostrar las dos anotadas ya seleccionadas al entrar.
3. Cambiar el texto según la cantidad real de anotadas.
4. Durante la planificación de hoy, aclarar una sola vez que la racha se gana preparando mañana.
5. Conservar la próxima misión cuando exista.
6. Mostrar «Planificar mañana» cuando sea necesario, especialmente de noche.
7. Confirmar hoy y regresar a Hoy con la primera tarea visible. Revisar esta navegación en la spec, que actualmente manda a Racha después de confirmar.

---

# 23. Hoy sin conexión

**7,5/10 · Hay que rehacer algo**

### 1. Para qué sirve

Permitir consultar la última información disponible y seguir capturando ideas sin internet. Spec 03 y Arquitectura.

### 2. Qué manda

El aviso «Sin conexión. Puedes seguir anotando» y la primera tarea.

El aviso es breve y se reconoce bien.

Lo preocupante es que el resto de la pantalla conserva exactamente la apariencia normal, incluso en acciones que, según los documentos, no funcionan sin internet.

### 3. Recorrido

- Consultar lo primero → **0 toques.**
- Anotar una idea → campo, escribir y enviar. **2 toques y texto.**
- Consultar las demás anotadas → desplegar. **1 toque.**
- Intentar marcar «Hecha» → **1 toque**, pero la operación necesita conexión.
- Intentar marcar un hábito → **1 toque**, con la misma limitación.
- Intentar confirmar mañana → entrar, confirmar y recibir el aviso de que necesita conexión.

El último caso tiene consecuencias reales para la racha. Merece una solución completa.

### 4. Lo que está bien

- El mensaje superior es corto.
- No promete que se guardará todo automáticamente.
- Lo primero sigue a la vista.
- La misión está presente.
- El campo de captura continúa disponible.
- La navegación mantiene su posición.
- No hay una pantalla de bloqueo que impida consultar el día.

### 5. Problemas

- **Grave.** El botón «Hecha» se ve completamente activo. Arquitectura establece que completar una tarea necesita conexión. La apariencia promete una acción que en ese momento no se puede realizar.
- **Grave.** Lo mismo ocurre con las casillas de tareas y los círculos de hábitos. Jesús puede marcar algo y creer que quedó registrado.
- **Grave.** A las 11:55 pm, confirmar sin internet puede hacerle perder la racha. El mensaje general no explica ese caso y todavía falta diseñar el momento exacto del error.
- **Medio.** La llama con el 6 procede de la última copia. Puede estar desactualizada.
- **Medio.** Falta una confirmación visible de que una idea nueva se guardó en el teléfono.
- **Menor.** El aviso oscuro compite con el botón azul, aunque es aceptable para una condición excepcional.

### 6. Textos

«Sin conexión. Puedes seguir anotando.» es una mejora clara. Lo mantendría.

El resto de los títulos, tareas, horas, áreas y hábitos son coherentes con Hoy.

Cuando se capture una idea propondría:

> Guardada en este teléfono. Se enviará al volver la conexión.

Al intentar completar:

> Necesitas conexión para marcarla como hecha.

Al intentar marcar un hábito:

> Necesitas conexión para marcar este hábito.

Al intentar confirmar mañana conservaría la advertencia de la spec:

> No se pudo confirmar. Para la racha necesitas conexión antes de las 11:59 pm.

Evitaría decir que el plan quedó guardado en el teléfono. Arquitectura solo garantiza una cola de capturas.

### 7. Qué quitar

No quitaría las tareas ni sus horarios.

Tampoco quitaría el color del área de «Hecha», porque es una decisión de Jesús.

Quitaría la apariencia de disponibilidad total en los controles que necesitan internet.

### 8. Para el dedo y para el ojo

El aviso mide 36 de alto y utiliza letra de 14. Está bien para una fila informativa.

La primera tarjeta mantiene un buen tamaño.

Las acciones bloqueadas deben distinguirse sin reducir el contraste hasta volverlas ilegibles.

Una solución sencilla sería conservar su forma, utilizar un tono más suave del área y mostrar la explicación al tocarlas.

La captura debe seguir teniendo el aspecto habitual. Es la acción que sí puede ejecutarse.

### 9. Contra los documentos

El mensaje cumple la spec 03.

El funcionamiento visual todavía necesita alinearse con [Arquitectura](docs/03-arquitectura.md), apartado «App Android».

Solo se pueden leer datos y capturar. Completar, mover, marcar hábitos y confirmar requieren respuesta del servicio.

La spec 03, líneas 225–228, es especialmente clara sobre la racha.

La captura actual no demuestra que la app vaya a fingir un éxito. El problema es que tampoco permite anticipar qué acciones están disponibles.

### 10. Estados que faltan

- Primera apertura sin una copia anterior.
- Una captura pendiente.
- Varias capturas pendientes.
- Captura guardada en el teléfono.
- Intento de completar.
- Intento de marcar un hábito.
- Intento de mover una tarea.
- Confirmación a las 11:55 pm sin internet.
- Recuperación de la conexión.
- Error al enviar una captura pendiente.
- Cambio de día sin conexión.
- Datos de racha desactualizados.

### 11. Cambios exactos

1. Diferenciar visualmente los controles que necesitan conexión.
2. Mostrar una explicación corta al intentar utilizarlos.
3. Dibujar la confirmación fallida de mañana antes del cierre de la racha.
4. Mostrar «Guardada en este teléfono» después de una captura sin internet.
5. Cuando existan varias, indicar «3 anotaciones pendientes de enviar».
6. Retirar el aviso al recuperar la conexión y actualizar la información.
7. Verificar que nunca aparezca una confirmación exitosa sin respuesta del servicio.

---

# Las 15 correcciones más importantes

Ordenadas por el efecto que tendrán en el uso diario de Jesús.

| Prioridad | Pantalla | Corrección | Motivo |
|---:|---|---|---|
| 1 | Hoy sin plan | Dibujar y resolver «Planificar hoy» y su resultado. | Es la salida cuando falla el hábito nocturno. |
| 2 | Sin conexión | Resolver la confirmación fallida antes de las 11:59 pm. | Puede costarles la racha a los dos. |
| 3 | Hoy por horas | Garantizar una zona de toque útil en tareas de 15 y 30 minutos. | Actualmente hay bloques de apenas 15 o 33 de alto. |
| 4 | Sin conexión | Distinguir las acciones que necesitan internet. | Evita creer que una tarea quedó completada. |
| 5 | Planificar mañana | Mostrar los estados con cero, una, tres y más de tres anotadas. | Es el recorrido central del producto. |
| 6 | Hoy por horas | Limitar la altura inicial de «Sin hora» y permitir desplegarla. | La agenda puede desaparecer cuando crezca la lista. |
| 7 | Semana | Permitir dos líneas en los títulos. | La primera tarea ya se corta a 390. |
| 8 | Hoy y Planificar | Hacer más fácil descubrir cómo mover una tarea. | Los imprevistos fueron un problema real de Jesús. |
| 9 | Hoy por horas | Mantener disponible la planificación nocturna. | Puede ser la vista que Jesús utilice todos los días. |
| 10 | Misión, Hoy y Planificar | Mostrar a qué misión pertenece cada paso y facilitar el cambio de fecha. | Ayuda a preparar entregas con anticipación. |
| 11 | Planificar mañana | Ampliar los botones de hora, orden y selección. | Hay controles importantes de 36 y 40. |
| 12 | Nuevo hábito | Hacer evidente que el área y el ícono son opcionales. | El hábito sencillo debe crearse con un nombre. |
| 13 | Hoy y Hábitos | Comprobar seis hábitos y los días en que no toca alguno. | El ejemplo actual solo demuestra el caso cómodo. |
| 14 | Listo por hoy | Corregir el conteo de tareas y mantener accesibles las anotadas. | Evita confusión y protege el cierre tranquilo del día. |
| 15 | Todas | Probar a 360, con letra ampliada, teclado y textos largos. | El diseño simplificado todavía no ha pasado esta prueba. |

**Las primeras seis son las que resolvería antes de cerrar los recorridos correspondientes.** Las demás pueden corregirse durante el trabajo de cada spec.

---

# Incoherencias entre pantallas

## 1. Palabras

La tabla de «Las mismas palabras para lo mismo» ha funcionado. Hay bastante más coherencia que en la revisión anterior.

Quedan estos detalles.

| Situación | Lo que aparece | Lo que utilizaría |
|---|---|---|
| Hora ausente | «Sin hora» y «sin hora» | Sin hora |
| Tarea pendiente del día actual | Quedó de hoy | Pendiente de hoy |
| Vista inicial | Hoy se abre en | Vista inicial de Hoy |
| Inicio de agenda | Vista por horas desde | Por horas desde |
| Fin del plan | Hiciste tus 3 tareas | Terminaste lo que elegiste |
| Hora en bloques | Hasta las 10:30 am | 9:00–10:30 am |
| Código de acceso | Puedes pedir otro en 0:42 | Podrás pedir otro código en 0:42 |
| Preparar mañana | Suben cuando confirman su mañana | La racha sube cuando ambos confirman el plan de mañana |

Mantendría sin cambios «Sacar», «Planificar mañana», «Confirmar mañana», «Para después», «Al Inbox», «Duración», «Otra fecha», «Sin confirmar» y «Libre».

## 2. Datos de ejemplo

| Comprobación | Resultado |
|---|---|
| Miércoles 23 de diciembre de 2026 | Correcto. |
| Jueves 24 como mañana | Correcto. |
| Viernes 25 como fecha de entrega | Correcto. |
| Entrega en dos días | Correcto. |
| Sábado 26 como cumpleaños de Juan | Correcto. |
| Semana del lunes 21 al domingo 27 | Correcto. |
| 7 + 4 + 2 + 1 tareas por área | 14. Correcto. |
| 6 + 6 + 2 tareas por día | 14. Correcto. |
| Primera tarea de 9:00 a 10:30 am | Coincide entre lista y horario. |
| Línea roja de las 10:15 am | Correcta. |
| Dos hábitos hechos de cuatro | Coincide entre Hoy y Hábitos. |
| Misión con un paso realizado de tres | Correcto. |
| Alarma y Perfil a las 9:30 pm | Correcto. |
| Cuatro tareas en Inbox | Correcto. |
| Tres tareas en Para después | Correcto. |
| Racha de seis días | Correcta. |
| Racha de siete tras la segunda confirmación | Correcta. |

Hay cinco detalles que ajustaría.

**Las candidatas de mañana.** Si Planificar mañana representa exactamente los mismos datos de las 10:15 am, hay cinco pendientes de hoy, una del martes y cuatro en Inbox. Son diez candidatas aparte de las dos ya anotadas para mañana. Tras mostrar tres, quedarían siete. La captura dice «Ver 5 más». Puede corresponder a otro momento del día, pero conviene definirlo.

**Las horas sugeridas.** A las 10:15 am, la siguiente hora en punto es 11:00 am. La hoja de hora muestra 3:00 pm. Puede ser una elección manual. Conviene distinguirla de una sugerencia automática.

**Las tareas realizadas.** Semana muestra dos tareas hechas hoy. Al terminar las tres elegidas podrían existir cinco tareas completadas. Hay que aclarar qué cuenta «Ver 3 tareas hechas».

**Los pasos de misión.** «Probar el bot con datos reales» y «Preparar la demo» pertenecen a la misma misión. Esa relación se pierde fuera de Misión.

**Los momentos del día.** Racha, Alarma y Listo por hoy representan razonablemente estados nocturnos. No considero contradictorio que la vista por horas muestre las 10:15 am. Conviene identificar cada captura con su momento de ejemplo para las próximas revisiones.

## 3. Tamaños

Diseño establece una zona de toque de 48 × 48 para Android.

Estas son las medidas del dibujo que requieren atención.

| Elemento | Tamaño actual | Recomendación |
|---|---:|---|
| Casillas de tareas | 28 dentro de 44 | Mantener el dibujo y ampliar la zona a 48. |
| Hábitos en Hoy | 38 dentro de 44 | Zona de 48. |
| Hábitos en su pestaña | 44 | Zona de 48. |
| Botones de fecha del Inbox | 44 | Zona de 48. |
| Ícono de área en Inbox | 40 | Zona de 48. |
| Flechas de navegación | 44 | Zona de 48. |
| Poner hora y Poner primera | 36 | Llevar a 44–48 visibles. |
| Elegir una candidata | 40 | Llevar a 44–48 visibles. |
| Bloque de media hora | 33 | Resolver una zona útil de 48. |
| Bloque de 15 minutos | 15 | Resolver los intervalos cortos. |
| Fila Sin hora | 52 | Revisar frente al mínimo de 60 de la guía. |
| Hecha en lista | 52 | Aceptable. |
| Hecha por horas | 44 | Zona de 48. |
| Botones principales | 54–58 | Correctos. |
| Casillas del código | 48 × 60 | Correctas. |
| Fila completa de reemplazo | 64 | Correcta. |

Los dibujos pequeños no tienen que convertirse en botones enormes. Se puede ampliar el espacio invisible que acepta el toque.

## 4. Colores

La paleta está bien elegida y tiene un contraste sólido.

Mantendría los seis colores disponibles y el botón «Hecha» del color del área.

Hay tres detalles por cerrar.

- **Amarillo.** Está reservado para racha y planificación. «En 2 días» dentro de Misión utiliza el mismo color. Preferiría el color suave de su área.
- **Verde.** Finanzas y confirmación utilizan el mismo verde fuerte. Es aceptable porque el ícono, la casilla y el texto distinguen su significado. Conviene comprobar una primera tarea de Finanzas.
- **Rosa y turquesa.** Faltan sus tonos de texto y fondo suave. Deben definirse antes de utilizarlos en toda la app.

El interruptor apagado de la alarma necesita algo más de contraste.

## 5. Formas de los botones

La simplificación ha mejorado mucho, aunque todavía hay más de tres apariencias.

Actualmente aparecen:

- Botones oscuros de ancho completo.
- Botones redondos oscuros en los encabezados.
- Botones secundarios grises de esquinas redondeadas.
- Botones secundarios grises completamente redondos.
- Botones blancos con sombra.
- Botones de solo texto.
- Fichas de selección.
- El botón del color del área.

No intentaría convertirlos todos en rectángulos iguales.

Definiría claramente tres grupos de acciones, tal como pide Diseño.

| Tipo | Uso |
|---|---|
| Principal | Confirmar, guardar, entrar y completar la primera tarea. |
| Secundario | Elegir, poner hora, poner primera y mover de fecha. |
| Discreto | Sacar, ver más, para después, cambiar y eliminar. |

Las fichas para elegir valores, los accesos de encabezado y los controles de hábitos pueden conservar sus formas propias.

La mayor diferencia visual que corregiría está entre «Poner hora» de Planificar y «Poner hora» de ¿Cuándo?. Actualmente tienen alturas y esquinas bastante distintas para una misma acción.

## 6. Elementos que parecen iguales y hacen cosas distintas

Este es un problema de facilidad de uso más importante que las pequeñas diferencias de tamaño.

| Elemento | Comportamientos actuales | Qué aclararía |
|---|---|---|
| Casilla de tarea | Completar una elegida o completar una anotada | Que nunca parezca seleccionar una candidata. |
| Fecha o hora escrita | A veces informa y a veces permite editar | Dar una apariencia pulsable cuando modifica datos. |
| Ícono de área | En Inbox cambia el área. En otras pantallas solo informa. | Mantener una forma visible de acceder al cambio desde el menú. |
| Círculos de hábitos | En Hoy marcan. En el historial semanal informan. | Diferenciar mejor el día actual. |
| Misión de Semana | Puede abrir la misión o el día | Definir dos zonas de toque distintas. |
| Confirmar | Puede confirmar hoy o ganar la racha de mañana | Mostrar resultados diferentes según la fecha. |
| Hecha sin conexión | Parece disponible y necesita internet | Representar la limitación antes de que Jesús crea que terminó. |

---

# Qué pantallas aprobaría ya para programar

## Aprobadas tal como están

| # | Pantalla | Motivo |
|---|---|---|
| 4 | ¿Cuándo? · Solo el día | Poner fecha ya se siente fácil. |
| 7 | Para después | Dos acciones claras y ninguna complicación. |
| 11 | Racha · Mañana listo | Comunica el resultado y permite terminar. |
| 16 | Áreas | Cumple su única función con claridad. |
| 18 | Alarma para planificar | Tiene fuerza, contexto personal y una acción evidente. |
| 19 | Entrar | Es sencilla y directa. |

**6 pantallas aprobadas sin necesidad de otra ronda de diseño.**

En el caso de la alarma, esta aprobación corresponde a su aspecto. Su funcionamiento se tiene que probar en el teléfono de Jesús.

## Aprobadas con correcciones concretas

| # | Pantalla | Condición principal |
|---|---|---|
| 1 | Hoy en lista | Resolver las acciones de tarea y el vínculo con la misión. |
| 3 | Inbox | Probar veinte tareas y mostrar el menú. |
| 5 | ¿Cuándo? · Con hora | Mejorar el interruptor y las horas sugeridas. |
| 6 | Planificar mañana | Completar sus estados y ampliar los controles pequeños. |
| 8 | Reemplazar tarea | Definir la posición que ocupa la nueva tarea. |
| 9 | Semana | Corregir el título cortado y la apertura de misiones. |
| 10 | Racha pendiente | Aclarar las fechas del historial. |
| 12 | Hábitos | Resolver los días en que no toca un hábito. |
| 13 | Nuevo hábito | Hacer evidente que el área es opcional. |
| 14 | Misión | Hacer reconocibles las fechas editables. |
| 15 | Perfil | Aclarar la edición del nombre y el cierre de sesión. |
| 17 | Editar área | Dibujar la confirmación de eliminación. |
| 20 | Entrar con código | Resolver la entrada completa y el error. |
| 21 | Listo por hoy | Corregir el conteo y conservar las anotadas. |

**14 pantallas cuya estructura conservaría.** No necesitan un rediseño completo.

## Todavía no aprobaría estas tres

| # | Pantalla | Qué falta para aprobarla |
|---|---|---|
| 2 | Hoy por horas | Resolver los bloques cortos, las coincidencias y el crecimiento de las tareas sin hora. |
| 22 | Hoy sin plan | Completar el recorrido real de «Planificar hoy». |
| 23 | Hoy sin conexión | Representar correctamente qué se puede guardar y qué necesita internet. |

Estas tres necesitan resolver situaciones que Jesús probablemente encontrará durante una semana normal.

---

# Mi recomendación final para Jesús

**El estilo ya está conseguido. No abriría otra ronda de búsqueda de estilos.**

La versión actual es considerablemente más sencilla que la anterior. En especial, poner una fecha, confirmar mañana y reemplazar una tarea han mejorado mucho.

Antes de construir, pediría a Claude que dibuje únicamente los estados que faltan en los recorridos más importantes.

1. Planificar hoy y volver a Hoy.
2. Confirmar mañana con una sola tarea, con tres y con veinte candidatas.
3. Hoy por horas con tareas cortas y simultáneas.
4. Confirmar sin conexión a las 11:55 pm.
5. Racha cuando Jesús ya cumplió y falta Julio.
6. Misión el día de la entrega y después de vencer.
7. Hoy con seis hábitos.

Después mantendría las cinco pruebas reales de uso.

| Situación | Objetivo |
|---|---|
| Se me ocurre algo mientras trabajo. | Anotarlo en menos de 5 segundos. |
| Abro la app por la mañana. | Saber qué hacer en 3 segundos. |
| Son las 11:45 pm y tengo veinte cosas en Inbox. | Confirmar mañana en menos de un minuto. |
| Víctor me pide algo urgente. | Reemplazar una tarea en dos toques desde el Inbox. |
| Terminé lo que elegí. | Poder cerrar la app tranquilo. |

La quinta prueba me parece tan importante como las demás. Jesús también pidió descansar sin culpa.

**Isiteki ya tiene suficientes funciones para demostrar si le sirve.** Dedicaría el esfuerzo restante a que estas cinco situaciones se resuelvan con la menor cantidad posible de decisiones.

No modifiqué ningún archivo.