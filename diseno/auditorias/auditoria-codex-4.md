# Auditoría completa de Isiteki v2

## 1. Veredicto

**Todavía no aprobaría las siete specs para construirlas tal como están.**  
El diseño visual está conseguido. No buscaría otro estilo.  
El camino principal es bueno, pero los imprevistos todavía pueden obligarte a reorganizar demasiado.  
Las horas y los hábitos han introducido problemas que las pantallas bonitas todavía no resuelven.  
**Corregiría las reglas del servicio, empezaría por la spec 01 y frenaría cualquier función nueva.**

Revisé los 20 documentos del repositorio, incluidas las auditorías anteriores, las siete specs, las 29 capturas y el programa que las dibuja. Comprobé que las 29 imágenes recibidas coinciden exactamente con las guardadas en el proyecto.

Hay una limitación importante. Todavía no existe la aplicación. Puedo comprobar medidas, textos, reglas y recorridos previstos. No puedo asegurar que una alarma suene, que un botón responda bien o que planificar tarde menos de un minuto.

**Mi mayor preocupación es que Isiteki vuelva a convertirse en algo que tienes que administrar.** Precisamente lo que querías evitar.

---

## 2. Las 29 pantallas

Las notas consideran facilidad de uso, simplicidad y funcionamiento previsto. He dado más peso a los problemas que pueden aparecer en un día real.

La última columna compara con la auditoría anterior.

| # | Pantalla | Nota | Estado | Evolución |
|---|---|---:|---|---|
| 1 | Hoy en lista | 9,3 | Lista con retoques | Mejoró |
| 2 | Hoy por horas | 7,8 | Hay que rehacer algo | Mejoró |
| 3 | Hoy por horas, día cargado | 7,2 | Hay que rehacer algo | Nueva |
| 4 | Hábito de hoy | 8,4 | Lista con retoques | Nueva |
| 5 | Inbox | 9,0 | Lista con retoques | Mejoró |
| 6 | Inbox, menú | 9,5 | Lista | Nueva |
| 7 | ¿Cuándo? Solo el día | 9,5 | Lista | Sigue igual |
| 8 | ¿Cuándo? Con hora | 8,7 | Lista con retoques | Mejoró |
| 9 | ¿Cuándo? Hora ocupada | 8,1 | Lista con retoques | Nueva |
| 10 | Planificar mañana | 8,8 | Lista con retoques | Mejoró |
| 11 | Planificar hoy | 8,6 | Lista con retoques | Nueva |
| 12 | Confirmar sin conexión | 7,4 | Hay que rehacer algo | Nueva |
| 13 | Para después | 9,5 | Lista | Sigue igual |
| 14 | ¿Qué tarea reemplazas? | 8,6 | Lista con retoques | Empeoró por las reglas nuevas |
| 15 | Semana | 8,2 | Lista con retoques | Mejoró |
| 16 | Racha, faltas tú | 9,3 | Lista con retoques | Mejoró |
| 17 | Racha, mañana listo | 9,7 | Lista | Mejoró |
| 18 | Hábitos | 7,8 | Lista con retoques | Empeoró por las reglas nuevas |
| 19 | Nuevo hábito | 7,3 | Hay que rehacer algo | Empeoró |
| 20 | Misión | 8,7 | Lista con retoques | Mejoró |
| 21 | Perfil | 9,2 | Lista con retoques | Mejoró |
| 22 | Áreas | 9,6 | Lista | Sigue igual |
| 23 | Editar área | 8,8 | Lista con retoques | Sigue igual |
| 24 | Alarma para planificar | 9,5 | Lista | Sigue igual |
| 25 | Entrar | 9,7 | Lista | Sigue igual |
| 26 | Entrar con código | 9,2 | Lista con retoques | Mejoró |
| 27 | Listo por hoy | 9,3 | Lista con retoques | Mejoró |
| 28 | Hoy sin plan | 9,0 | Lista con retoques | Mejoró |
| 29 | Hoy sin conexión | 8,8 | Lista con retoques | Mejoró |

**Resultado**

- **7** listas.
- **18** listas con retoques.
- **4** necesitan rehacer una parte importante.

Cuando digo que una pantalla empeoró, en algunos casos la imagen mejoró. Lo que empeoró es la facilidad de usarla con las reglas nuevas.

---

# 3. Auditoría de las diez pantallas nuevas o muy cambiadas

Las medidas corresponden al diseño de 390 × 844. La guía exige un espacio de al menos 48 × 48 para cada acción que se toca.

## 2. Hoy por horas

**7,8/10 · Hay que rehacer algo**

### Qué manda

Primero veo «Probar el bot con datos reales». Después, las tareas sin hora. Finalmente, el horario.

La prioridad está bien resuelta. El horario sigue teniendo poco espacio.

### Recorrido

| Quiero hacer | Recorrido | Toques |
|---|---|---:|
| Terminar lo primero | Hecha | 1 |
| Plegar las tareas sin hora | Sin hora · 2 | 1 |
| Poner hora al banco | Reloj → hora → Guardar | 3 |
| Completar un bloque | Bloque → Hecha | 2 |
| Cambiar una hora | Bloque → Cambiar hora → hora → Guardar | 4 |
| Volver a la lista | Lista | 1 |

Son recorridos razonables.

### Problemas

**Grave. Las tareas hechas pueden volver a provocar cruces.**

Terminas «Probar el bot» a las 9:30, aunque estaba reservado hasta las 10:30.

La regla nueva permite ocupar ese rato con otra tarea. Pero el bloque terminado sigue dibujado.

Ahora tienes dos bloques en la misma columna.

Esto contradice la promesa de que nunca habrá dos cosas al mismo tiempo en pantalla.

**Cambio:** cuando una tarea terminada coincida con una pendiente, retirar la terminada del horario y conservarla en «Hechas».

**Grave. La hora de inicio puede esconder compromisos.**

En Perfil puedes elegir que la agenda empiece a las 9 am. Pero tienes un hábito a las 7 am.

También puedes recibir una tarea para las 11:30 pm. La agenda termina a las 11 pm.

¿Dónde quedan esas cosas?

**Cambio:** la hora del perfil indica dónde empieza normalmente la vista. Si existe algo antes o después, la agenda se amplía hasta incluirlo.

**Medio. Los hábitos sin hora desaparecen.**

«Revisar números de Tindivo» existe en Hábitos, pero no aparece aquí.

Es especialmente problemático si eliges Por horas como vista inicial.

**Cambio:** incluir los hábitos pendientes sin hora dentro de la misma sección «Sin hora», identificados con el ícono de repetición.

**Medio. Falta distinguir las elegidas dentro del horario.**

En la lista superior se diferencia «Elegida» de «Anotada». En los bloques, esa diferencia desaparece.

**Cambio:** un pequeño número 1, 2 o 3 en los bloques elegidos. Las demás tareas quedan como están.

### Textos y tamaños

- «Lo primero» y «Hecha» funcionan.
- Los horarios completos mejoraron la lectura.
- La agenda ocupa unos 396 de alto. Menos de la mitad del teléfono.
- El reloj mide 44.
- «Sin hora» mide 40.
- Los bloques cortos miden 33.

Eliminaría la línea roja atravesando el texto. Dejaría el punto rojo y una línea corta junto a la escala horaria.

### Estados que faltan

- Lo primero sin hora.
- Diez tareas sin hora.
- Ninguna tarea con hora.
- Día sin plan.
- Todo lo elegido terminado.
- Alarma de planificación por la noche.
- Tarea terminada cuyo horario se reutilizó.

**Mantendría la tarjeta fija. Es la razón por la que esta pantalla sigue siendo Isiteki.**

---

## 3. Hoy por horas, día cargado

**7,2/10 · Hay que rehacer algo**

### Qué manda

Veo la tarjeta de lo primero y después una sucesión de bloques de colores.

La columna única es mucho más fácil de leer. La decisión de Jesús sobre hacer una cosa a la vez está bien aplicada visualmente en este ejemplo.

### Recorrido

- Consultar el siguiente compromiso → mirar el horario.
- Abrir «Llamar a Víctor» → tocar el bloque.
- Terminarlo → bloque, Hecha.
- Moverlo → bloque, Cambiar hora, elegir y guardar.
- Consultar las tareas sin hora → «Sin hora · 2».
- Acomodar una caminata → bloque, Cambiar la hora, elegir y guardar.

### Problemas

**Grave. Los bloques de media hora siguen siendo demasiado pequeños.**

Lo comprobé en [gen3.py, líneas 162–179](diseno/fuente/gen3.py#L162).

El programa utiliza 72 de alto por cada hora.

| Duración | Alto disponible | Alto del bloque |
|---|---:|---:|
| 30 minutos | 36 | 33 |
| 1 hora | 72 | 69 |
| 1 hora y media | 108 | 105 |
| 2 horas | 144 | 141 |

En el ejemplo aparecen seguidas «Enviar cotización» y «Pagar la luz».

Si amplías ambas zonas de toque hasta 48 sin cambiar la escala, se pisan. El teléfono tendrá que decidir cuál querías tocar.

**Cambio exacto:** usar 102 de alto por hora. Cada media hora dispondrá de 51 y quedarán 48 para el bloque.

Sí, verás menos horas simultáneamente. Prefiero desplazar un poco más y acertar al tocar.

**Grave. Se pierde el significado del plan de tres.**

Veo siete tareas pendientes con hora, una caminata y dos cosas sin hora. Todas parecen igual de importantes.

Esto puede devolver a Jesús al problema de querer hacerlo todo.

**Cambio:** identificar únicamente las tres elegidas. Mantener las demás con menos peso en la letra.

**Medio. La tarea que se está haciendo aparece cortada arriba.**

Son las 10:15 am. La parte visible del bloque azul no muestra su nombre.

La tarjeta superior ayuda porque coincide con lo primero. Si estuvieras haciendo otra tarea, podrías ver un bloque azul sin saber cuál es.

**Cambio:** al abrir, mostrar completa la tarea que está ocurriendo, siempre que quepa.

**Medio. Los bloques cortos no dicen su hora.**

«Llamar a Víctor» empieza a las 10:30. Hay que deducirlo.

En un bloque corto usaría:

> **10:30 · Llamar a Víctor**

### Qué quitaría

- Casillas adicionales dentro de los bloques. No hacen falta.
- Una explicación permanente de los colores.
- La línea roja larga.
- Cualquier intento de permitir arrastrar o estirar bloques.

### Estados que faltan

- Ocho medias horas consecutivas.
- Una reunión que se alarga.
- Títulos de 100 y 200 caracteres.
- Una tarea de las 10:15 a las 10:45.
- Una tarea de varias horas.
- Un bloque activo que no sea lo primero.
- Letra del teléfono ampliada.

**Una columna es una buena decisión. La escala actual todavía no sirve para un día realmente cargado.**

---

## 4. Hábito de hoy

**8,4/10 · Lista con retoques**

### Qué manda

«Caminar 20 minutos» y las cuatro acciones posibles.

La hoja se entiende bien. La expresión «solo hoy» es especialmente buena.

### Recorrido

Desde la hoja abierta:

| Acción | Toques |
|---|---:|
| Marcar hecho | 1 |
| Saltarlo | 1 |
| Cambiar la hora de hoy | 3 como mínimo |
| Cambiar el hábito completo | 2 más los cambios |
| Cancelar | 1 gesto |

### Problemas

**Grave. No todos los hábitos tienen acceso a esta hoja.**

Según la spec 06, se abre tocando un bloque en Por horas.

Pero un hábito sin hora no tiene bloque.

¿Cómo dices «Hoy no» cuando estás enfermo y ese hábito nunca tuvo hora?

También falta ese recorrido desde Hoy en lista y desde la pestaña Hábitos.

**Cambio:** tocar el nombre del hábito en Hábitos abre esta hoja cuando corresponde a hoy. El círculo sigue marcando en un toque.

**Grave. Saltarlo lo hace desaparecer sin una salida clara.**

Si tocas «Hoy no» por error, el hábito desaparece. La spec no explica cómo recuperarlo durante ese mismo día.

**Cambio:** mostrar «Caminar se omitió hoy · Deshacer».

En la pestaña Hábitos debería seguir visible como «Hoy no», con una opción para recuperarlo.

**Medio. Reutilizar ¿Cuándo? puede mostrar acciones incorrectas.**

Para un hábito de hoy no hacen falta:

- Cambiar de día.
- Mandar a Para después.
- Activar una alarma.
- Cambiar la frecuencia.

**Cambio:** abrir únicamente la parte de la hora. Conservar su duración habitual.

### Textos

| Actual | Mi propuesta |
|---|---|
| Hecho | Hecho |
| Cambiar la hora, solo hoy | Cambiar hora solo hoy |
| Hoy no | Hoy no |
| Cambiar el hábito | Editar el hábito |

Al editar, pondría arriba «Desde hoy en adelante». Así se entiende que afectará a los días siguientes.

### Tamaños y estados

Las filas miden 56. Correcto.

Faltan el hábito sin hora, el ya hecho, el omitido, el cambio rechazado por un cruce y la recuperación después de saltarlo.

También corregiría el lienzo. Ahora «Cambiar la hora, solo hoy» abre el ejemplo de «Llamar al banco» y «Cambiar el hábito» abre «Nuevo hábito» con el ejemplo de lectura. Está en [gen3.py, líneas 268–285](diseno/fuente/gen3.py#L268).

---

## 6. Inbox, menú de una tarea

**9,5/10 · Lista**

### Qué manda

«Responder a Víctor» y las cuatro acciones.

Esta pantalla resuelve bien la revisión anterior.

### Recorrido

- Cambiar texto → acción, escribir y guardar.
- Cambiar área → acción, elegir área.
- Para después → un toque.
- Eliminar → un toque.
- Deshacer una eliminación → un toque adicional.

### Problemas

**Medio. Eliminar tiene dos mecanismos y ninguno tiene resuelto el Deshacer en el servicio.**

La spec promete eliminar desde aquí o deslizando la tarjeta.

La arquitectura permite eliminar, pero no define cómo recuperar una tarea eliminada.

**Cambio:** quitaría el gesto de deslizar durante la primera versión. Mantendría el menú. Al eliminar, esperaría unos segundos antes de hacer definitiva la operación, con Deshacer disponible.

**Menor. El menú del dibujo siempre corresponde a Víctor.**

Aunque abras otra tarjeta, todos los enlaces apuntan al mismo ejemplo.

Es una limitación del lienzo. En la aplicación debe aparecer siempre el título y el área de la tarea tocada.

### Textos y tamaños

Las cuatro acciones tienen nombres claros. Las filas miden 56. El rojo queda reservado para eliminar.

No quitaría ninguna fila.

### Estados que faltan

- Cambiar texto.
- Elegir área.
- Eliminar y deshacer.
- Título de varias líneas.
- Error al guardar.

**Aprobaría este diseño sin otra ronda visual.**

---

## 9. ¿Cuándo? Hora ocupada

**8,1/10 · Lista con retoques**

### Qué manda

Veo las 11:00 am seleccionadas, el aviso rojo y la alternativa de las 12:00 pm.

Se entiende por qué no puedo guardar. Eso está bien resuelto.

### Recorrido

- Corregir el cruce → 12:00 pm, Guardar. **2 toques.**
- Elegir otra hora → Otra hora, reloj, Guardar.
- Dejar la tarea sin hora → Quitar hora, Guardar.
- Cambiar de día → Cambiar, elegir día, Guardar.

### Problemas

**Grave. La siguiente hora libre tiene que estar libre durante toda la duración.**

Ejemplo:

- Quiero hacer una tarea de una hora.
- Tengo una reunión hasta las 12.
- Tengo otra a las 12:30.

Las 12 están libres, pero solo durante media hora.

Sugerir las 12 sería otro error.

**Cambio:** buscar el primer espacio donde quepa la tarea completa. Volver a comprobarlo al cambiar la duración.

**Grave. La pantalla no resuelve cuando no hay ningún espacio.**

Son las 10:30 pm. Quieres meter una tarea de dos horas.

No ofrecería una hora imposible.

Mostraría:

> Hoy ya no quedan 2 horas seguidas.  
> **Guardar sin hora**  
> **Cambiar de día**

**Medio. El aviso supone que el cruce empieza a la misma hora.**

Si elijo las 10:30 y la otra tarea comienza a las 11, el texto actual puede resultar confuso.

Usaría:

> «Avanzar login de Tindivo» ocupa de 11:00 am a 12:00 pm.

Funciona tanto si el cruce empieza antes como después.

**Medio. Una reunión y un hábito necesitan respuestas distintas.**

Si el conflicto es con «Caminar», tiene sentido poder acomodar el hábito de hoy.

Añadiría un enlace discreto «Ver hábito» dentro del aviso, solo cuando el conflicto sea de hoy.

Así evitas cerrar todo, buscar el hábito, moverlo y volver a empezar.

### Textos y tamaños

- Las opciones de hora y duración miden 48. Correcto.
- El botón inferior mide 56.
- El contraste del aviso rojo es excelente, aproximadamente 8,7 a 1.
- «Quitar hora» sigue siendo una zona pequeña.
- Toda la fila de alarma debería poder tocarse.

Mantendría apagado el botón de guardar mientras exista el cruce.

### Estados que faltan

- Cruce parcial.
- Dos cruces provocados por una tarea larga.
- La siguiente hora también ocupada.
- Ningún espacio disponible.
- Cruce con un hábito.
- Cruce detectado al guardar porque Claude acaba de ocupar la hora.
- Cambio de fecha de una tarea que ya tiene alarma.

---

## 11. Planificar hoy

**8,6/10 · Lista con retoques**

### Qué manda

«Tu plan · 2 elegidas» y «Confirmar hoy».

Se entiende rápidamente. La diferencia con mañana está bien planteada.

### Recorrido

Desde Hoy sin plan:

1. Planificar hoy.
2. Confirmar hoy.

Dos toques si ya hay dos tareas adecuadas.

Si quieres cambiar cuál va primero, añades un toque.

Si tienes veinte cosas en el Inbox y ninguna elegida, necesitas abrir, elegir dos y confirmar. Cuatro toques si ambas están visibles.

### Problemas

**Grave. El ejemplo confirmado no conserva lo que elegiste.**

En la pantalla 11 eliges:

1. Revisar métricas de la semana.
2. Ordenar el escritorio.

Al pulsar «Confirmar hoy», el lienzo conduce a Hoy en lista, donde aparece:

1. Probar el bot con datos reales.
2. Avanzar login de Tindivo.
3. Llamar al banco.

Además, pasas de una racha de cero a seis.

Lo comprobé en [gen3.py, líneas 545–550](diseno/fuente/gen3.py#L545).

El destino es correcto. El resultado del ejemplo es incorrecto.

**Cambio:** dibujar el resultado con esas mismas dos tareas y la misma racha de cero.

**Medio. La primera tarea del ejemplo es a las 3 pm y son las 10:15 am.**

Jesús quería empezar inmediatamente. La aplicación le propone primero algo que quizá tenga que esperar casi cinco horas.

Mantendría la libertad de elegirla. Evitaría que el sistema la ponga primera automáticamente solo por tener hora.

**Medio. Una sola tarea puede dejarte bloqueado.**

Tienes una tarea importante y quieres empezar. La aplicación exige dos para confirmar hoy, aunque hoy ya no suma a la racha.

**Mi recomendación:** permitir organizar hoy con una sola tarea. El mínimo de dos se conserva para cumplir la racha de mañana.

### Textos y tamaños

Cambiaría:

> La racha se gana planificando mañana.

Por:

> Confirmar hoy no cambia la racha.

Es más preciso. La primera frase parece una instrucción adicional.

El botón de confirmar mide 56. «Poner hora», «Poner primera» y «Elegir» miden 44. Deben aceptar el toque en 48.

### Estados que faltan

- Cero tareas.
- Una tarea.
- Tres elegidas.
- Más de tres anotadas.
- Una primera tarea cuya hora ya pasó.
- Confirmación durante un cambio de fecha.
- Resultado correcto después de confirmar.

---

## 12. Confirmar sin conexión

**7,4/10 · Hay que rehacer algo**

Esta es la pantalla nueva que más me preocupa después del horario.

### Qué manda

El aviso rojo y «Reintentar».

La consecuencia se entiende mejor que antes.

### Recorrido

1. Intentas confirmar.
2. Se informa del problema.
3. Recuperas internet.
4. Pulsas Reintentar.
5. El servicio confirma.
6. Llegas a Racha.

Ese es el recorrido ideal. Hay otros que todavía no están resueltos.

### Problemas

**Grave. Perder la respuesta no significa que haya fallado la confirmación.**

Imagínate esto:

- 11:59:50 pm. Pulsas Confirmar.
- 11:59:52 pm. El servicio guarda tu plan.
- 11:59:53 pm. Pierdes internet antes de recibir la respuesta.

La app podría decir «No se confirmó», aunque sí se confirmó.

Si vuelves a entrar pasada la medianoche, podrías creer que perdiste una racha que en realidad ganaste.

**Cambio:** distinguir dos situaciones.

| Situación | Mensaje |
|---|---|
| No había conexión antes de enviar | «Sin conexión. Tu plan todavía no se confirmó.» |
| Se envió y se perdió la respuesta | «No pudimos comprobar la confirmación.» |

En el segundo caso, el botón debería decir **«Comprobar»**.

**Grave. «Reintentar» sigue activo sin conexión.**

La captura muestra un botón oscuro completamente disponible. Pulsarlo repetidamente sin internet no resuelve nada.

**Cambio:** mientras siga sin conexión, mostrar «Esperando conexión». Al recuperarla, consultar el estado y ofrecer Reintentar si todavía hace falta.

**Grave. Hay que conservar la fecha original.**

Si estabas preparando el jueves y recuperas internet a las 12:02 am, no debes confirmar accidentalmente el viernes.

El jueves ahora es hoy.

Mostraría:

> Ya pasó el plazo de la racha. Puedes organizar hoy.

**Medio. Las demás acciones parecen disponibles.**

«Poner hora», «Sacar», «Elegir» y «Misión» siguen viéndose normales.

Las specs dicen que sin conexión solo se puede leer y capturar.

Hay que apagar las acciones que intentan guardar cambios. Se puede conservar la selección temporal mientras la pantalla siga abierta.

**Menor. Hay dos avisos de conexión.**

Uno arriba y otro abajo.

Quitaría el superior en esta situación concreta. El inferior ya deja claro qué ocurre y está junto a la acción afectada.

### Tamaños y estados

Las dimensiones son adecuadas. El aviso inferior ocupa unos 60 de alto y el botón 56.

Faltan las variantes de respuesta perdida, reconexión, confirmación en curso, plazo vencido y confirmación ya realizada desde Claude.

**Esta pantalla necesita una corrección de funcionamiento antes de programarse.**

---

## 19. Nuevo hábito

**7,3/10 · Hay que rehacer algo**

### Qué manda

Empieza mandando «Leer 20 minutos». Después todas las opciones compiten entre sí.

Conté las decisiones visibles en el ejemplo.

- Tres opciones de frecuencia.
- Tres de hora.
- Tres de duración.
- Cinco de área.
- Seis de ícono.

**Veinte opciones visibles para crear el hábito de leer.**

Aunque sean opcionales, hay que mirarlas para descubrir que puedes ignorarlas.

Aquí Isiteki empieza a parecerse demasiado a una aplicación de configuración.

### Recorrido

Crear un hábito sencillo desde Hábitos:

1. Nuevo.
2. Tocar el campo.
3. Escribir.
4. Guardar.

Tres toques y texto. Bien.

Crear el del ejemplo requiere además elegir hora, área e ícono. Si quieres seleccionar días concretos y una duración distinta, el recorrido crece bastante.

### Problemas

**Grave. La duración de los hábitos pequeños produce reservas poco realistas.**

- Tomar agua puede durar un minuto.
- Leer 20 minutos ocupa 30.
- Caminar 20 minutos ocupa 30.
- Una revisión de cinco minutos ocupa 30.

Si programas los cuatro, puedes bloquear dos horas con actividades que requieren bastante menos.

**Cambio:** conservar los 30 minutos como reserva mínima por ahora, pero llamar al campo **«Tiempo reservado»**. Abrir siempre sin hora. No intentar deducir una duración del texto.

**Grave. Un solo conflicto futuro puede impedir guardar un hábito entero.**

Quieres caminar todos los días a las 4 pm.

Dentro de dos meses ya tienes una cita a las 4 pm.

Según la regla actual, el servicio rechaza el hábito completo.

Eso convierte una cita excepcional en un problema de todos los días.

**Cambio:** permitir guardar el hábito sin hora cuando exista un conflicto futuro. Mostrar la primera fecha conflictiva y ofrecer «Elegir otra hora» o «Guardar sin hora».

No construiría todavía un sistema de excepciones futuras.

**Medio. El formulario muestra demasiadas decisiones desde el principio.**

Mi propuesta visual sería esta:

```text
Nuevo hábito

¿Qué quieres repetir?
[ Leer 20 minutos                       ]

Se repite
[ Todos los días ] [ Lun a vie ] [ Elegir días ]

Hora                         Sin hora  ›

Área                         Sin área  ›

Ícono                    Usar el del área  ›


[          Guardar hábito              ]
```

Al tocar Hora aparecen las opciones y la duración. Al tocar Área se muestran las áreas. Al tocar Ícono aparecen sus opciones.

**Medio. No existe una forma clara de volver al ícono automático.**

Añadiría «Usar el del área» dentro del selector.

Si no tiene área ni ícono, usaría el símbolo de repetición.

**Medio. La captura no coincide con el estado inicial prometido.**

La spec dice que un hábito nuevo abre sin hora. La imagen muestra 9:30 pm, Personal, libro y 30 minutos.

Acepto que sea un ejemplo rellenado. Falta dibujar cómo se ve recién abierto.

### Tamaños y estados

Las fichas miden 44. El botón principal mide 56. Los íconos miden 44.

Con el teclado abierto se necesita desplazamiento. También al seleccionar días individuales.

Faltan:

- Formulario inicial.
- Ningún día elegido.
- Editar un hábito.
- Dejar de repetir.
- Hábito sin área ni ícono.
- Conflicto en una fecha futura.
- Seis hábitos activos.

**Es la pantalla que más simplificaría de las 29.**

---

## 28. Hoy sin plan

**9,0/10 · Lista con retoques**

### Qué manda

«Elige por dónde empezar» y «Planificar hoy».

Es una buena recuperación cuando no organizaste la noche anterior. No transmite reproche.

### Recorrido

1. Planificar hoy.
2. Confirmar hoy.
3. Aparece tu primera tarea.

En el ejemplo son dos toques. Es el resultado que pedía la revisión anterior.

### Problemas

**Medio. Hay una pequeña repetición.**

El título ya pide elegir por dónde empezar. El párrafo vuelve a pedir que confirmes con cuál empiezas.

Lo dejaría así:

> **Elige por dónde empezar**  
> Ya tienes 2 tareas anotadas para hoy.

**Medio. El estado depende demasiado de que existan exactamente dos tareas.**

| Situación | Texto propuesto |
|---|---|
| Ninguna anotada | «Puedes elegir algo del Inbox o anotar una tarea.» |
| Una anotada | «Tienes una tarea para hoy.» |
| Dos o tres | «Ya tienes 2 tareas anotadas para hoy.» |
| Más de tres | «Tienes 6 anotadas. Elige por dónde empezar.» |

**Medio. A las 11:40 pm puede mandar la acción equivocada.**

Si llegas por la noche sin haber confirmado hoy, probablemente te interesa preparar mañana.

No obligaría a organizar hoy antes de hacerlo.

**Cambio:** desde la hora de planificación, dar más presencia a «Planificar mañana» cuando hoy siga vacío. Mantener disponible «Planificar hoy».

### Tamaños y estados

El título mide 25. El botón 54. Las filas de tareas tienen 60 de alto. Todo funciona bien en la captura.

Faltan una cuenta recién creada, ninguna tarea, una sola tarea, muchas anotadas y la variante nocturna.

También falta el caso de haber confirmado hoy y luego haber sacado todas las elegidas. Ese caso no es «Listo por hoy».

---

## 29. Hoy sin conexión

**8,8/10 · Lista con retoques**

### Qué manda

«Sin conexión. Puedes seguir anotando» y la primera tarea.

Ahora se entiende que algunas acciones no están disponibles.

### Recorrido

- Consultar el día → abrir.
- Anotar → campo, escribir, enviar.
- Ver las anotadas → desplegar.
- Intentar completar → aviso de conexión.
- Recuperar internet → actualizar la información y enviar las capturas.

### Problemas

**Grave. La copia guardada puede corresponder a ayer.**

Abres Isiteki sin internet el jueves a las 8 am. La última copia es del miércoles.

Si la app simplemente cambia el encabezado a jueves y conserva las tareas anteriores, puede mostrar un día falso.

**Cambio:** conservar la fecha de los datos guardados. Mostrar «Última copia del miércoles 23» cuando no exista información del día actual.

**Medio. La racha sigue pareciendo completamente actualizada.**

El seis puede ser correcto o puede estar desactualizado.

Al abrir Racha sin internet mostraría «Última actualización, 9:42 pm».

**Medio. Falta representar lo que acaba de guardarse.**

Después de anotar:

> Guardada en este teléfono. Se enviará al volver la conexión.

Cuando haya varias:

> 3 anotaciones pendientes de enviar.

Estas frases ya están en la spec. Falta comprobar cómo conviven con la pantalla.

**Medio. Atenuar los hábitos dificulta saber cuáles ya estaban hechos.**

El dibujo aplica una transparencia del 40 % a todos los círculos.

Mantendría más visibles las marcas de lo que ya se hizo. Apagaría principalmente el aspecto de botón disponible.

### Tamaños y estados

El aviso tiene 36 de alto y texto de 14. Es suficiente.

La captura conserva 52 de alto. Bien.

Faltan el primer inicio sin datos, una captura pendiente, un envío rechazado, cambio de día y cierre de sesión con anotaciones pendientes.

---

# 4. Las demás pantallas

Solo incluyo cuestiones que siguen pendientes o que aparecen con las reglas nuevas.

| # | Pantalla | Qué corregiría |
|---|---|---|
| 1 | Hoy en lista | Tocar el título abre las acciones de la tarea. Mantener presionado puede quedar como atajo. Con seis hábitos, poner el título y el contador encima de los círculos. |
| 5 | Inbox | Definir qué hace «Hoy» cuando el plan todavía no está confirmado. Con veinte tarjetas habrá 60 botones de fecha y unos 2.472 de contenido vertical. Probarlo de verdad. |
| 7 | ¿Cuándo? Día | Al cruzar de mes, escribir «Guardar para el viernes 1 de enero». Abrir sin una fecha inventada cuando la tarea venga del Inbox. |
| 8 | ¿Cuándo? Hora | Mostrar la hora de fin al cambiar duración. Por ejemplo, «3:00–4:30 pm». Si se quita la hora, apagar también la alarma. |
| 10 | Planificar mañana | Con tres elegidas se esconden todas las alternativas. Si quieres cambiar una, primero necesitas sacarla sin saber qué hay disponible. Mantener «Ver otras tareas» plegado. |
| 13 | Para después | La estructura funciona. Recuperar y eliminar una idea obliga a devolverla al Inbox. No añadiría un menú hasta comprobar si realmente molesta. |
| 14 | Reemplazar | Sacar una elegida conserva su hora y posiblemente su alarma. Añadir «Conserva su hora» cuando corresponda. Resolver también el Deshacer del intercambio. |
| 15 | Semana | «Libre» puede ser falso si existen hábitos con hora. La estrella y el título de misión deben abrir la misión. El resto abre el día. |
| 16 | Racha pendiente | Falta el estado inverso, cuando tú ya confirmaste y falta Julio. Es uno de los estados que más vas a visitar. |
| 17 | Racha lista | Mantenerla. Comprobar una racha de una jornada, tres cifras y una pareja recién creada. |
| 18 | Hábitos | La pantalla enseña hasta 42 marcas semanales con seis hábitos. Quitaría el historial durante la primera prueba. Falta mostrar un hábito que hoy no toca o que se saltó. |
| 20 | Misión | «Agregar un paso» debe decir para qué fecha se anota. Si la misión es hoy, el paso nuevo no puede terminar automáticamente en ayer. |
| 21 | Perfil | Falta indicar si la alarma realmente está disponible. También proteger las anotaciones pendientes al cerrar sesión. |
| 22 | Áreas | Al llegar a seis, sustituir «Nueva» por «Ya tienes 6 áreas». Evitar nombres repetidos. |
| 23 | Editar área | Falta dibujar la confirmación para eliminar y las cantidades afectadas. Traducir los nombres de los íconos para el lector de pantalla. |
| 24 | Alarma | A partir de las 11:30 pm quitar posponer. Al cruzar medianoche debe cambiar el mensaje a «Hora de organizar hoy». No repetir indefinidamente durante la madrugada. |
| 25 | Entrar | Definir el teclado abierto, correo incorrecto y envío fallido. Mantener el correo si falla. |
| 26 | Código | Una sola entrada de seis números, aunque se dibujen seis casillas. Permitir pegar el código completo. Mostrar el cursor y el estado de código vencido. |
| 27 | Listo por hoy | Una tarea adicional con alarma próxima puede seguir pendiente. «Lo demás puede esperar» sería engañoso en ese caso. Mantener visible el próximo compromiso con hora. |

### Dos comprobaciones importantes

**Seis hábitos no caben como afirma Producto.**

En [gen3.py, líneas 68–89](diseno/fuente/gen3.py#L68), cada hábito tiene una zona de 48.

| Ancho del teléfono | Espacio interior de la tarjeta | Seis hábitos | Espacio para título y contador |
|---|---:|---:|---:|
| 390 | 336 | 288 | 48 |
| 360 | 306 | 288 | 18 |

No cabe «Hábitos · 2 de 6 hoy».

La solución es sencilla. Con cinco o seis, título arriba y círculos debajo.

**La prueba a 360 no demuestra que todo vaya a funcionar.**

La guía afirma que se probaron las 29 pantallas. El registro anterior habla de 26. El programa guardado utiliza un marco fijo de 390 × 844 y oculta lo que se sale.

No descarto que Claude hiciera pruebas adicionales. La versión guardada no permite reproducirlas directamente.

Falta probar 360 con letra grande, teclado, títulos largos y datos abundantes.

---

# 5. Las seis reglas nuevas

## 5.1. Correcciones de la auditoría anterior

**De acuerdo. La mayoría se aplicaron bien.**

Las mejoras más valiosas son:

- Planificar hoy ya tiene pantalla propia.
- El menú del Inbox descubre acciones importantes.
- La pantalla sin conexión distingue lo que está disponible.
- Semana permite títulos más largos.
- Listo por hoy conserva las anotadas.
- Misión tiene menos elementos innecesarios.

Quedan tres asuntos importantes de la revisión anterior:

1. Las acciones de las tareas siguen escondidas detrás de mantener presionado.
2. Falta representar el plan con cero, una y tres elegidas.
3. Todavía no existe una prueba real de uso con veinte tareas.

No daría estas tres cuestiones por cerradas.

---

## 5.2. Una cosa a la vez

**De acuerdo con Jesús. Es una de las mejores reglas del producto.**

Pero hay que completar su aplicación.

### Caso A. Dos tareas pegadas

| Tarea | Hora |
|---|---|
| Probar el bot | 9:00–11:00 |
| Reunión con Víctor | 11:00–12:00 |

Se aceptan.

Esto ya está correctamente contemplado en la spec 01.

### Caso B. Un cruce de un minuto

| Tarea | Hora |
|---|---|
| Probar el bot | 9:00–11:00 |
| Reunión con Víctor | 10:59–11:59 |

Se rechaza.

La regla debe comprobar el rato completo, aunque los inicios sean distintos.

### Caso C. Una reunión se alarga

Tienes:

- Reunión de 10 a 11.
- Programar de 11 a 12.
- Banco de 12 a 12:30.

La reunión se alarga hasta las 11:30.

Intentas ampliar la reunión. El servicio rechaza el cambio porque coincide con Programar.

Intentas mover Programar a las 11:30. El servicio rechaza el cambio porque coincide con el banco.

**Aquí reaparece exactamente la pereza de reordenar que Jesús describió en `00-problema.md`.**

Mi solución:

Al detectar el conflicto, permitir abrir la tarea que estorba y elegir **«Quitar hora»**.

Programar sigue en tu plan. Solo pierde su reserva. Después puedes ampliar la reunión.

No se mueve el resto del día.

### Caso D. Una tarea de cinco minutos

«Mandar un mensaje a Víctor».

Si no necesita hora, se queda sin hora.

Si necesitas una alarma a las 3 pm, la regla actual obliga a reservar hasta las 3:30.

Es una limitación real.

Mantendría las medias horas durante la primera versión para proteger la simplicidad del horario. Mediría cuántas veces estorba. No convertiría inicialmente la duración en otra decisión de precisión.

### Caso E. Dos cambios al mismo tiempo

A las 10:15:

- Jesús pone una tarea a las 3 desde la app.
- Claude pone otra a las 3 desde el chat.

Ambos pueden comprobar que el horario está libre antes de que el otro termine de guardar.

**La comprobación y el guardado tienen que ser una sola operación protegida en el servicio.** Solo una debe ganar. La otra recibe el aviso.

La arquitectura todavía no explica cómo garantiza esto.

### Caso F. Una tarea que cruza medianoche

Empieza a las 11:30 pm y dura una hora.

La regla actual habla de tareas del mismo día. Puede dejar sin detectar un cruce con otra a las 12:00 am del día siguiente.

**Mi recomendación para la primera versión:** impedir que una reserva termine después de medianoche. Mostrar «Elige una duración que termine hoy».

Es la solución más pequeña.

---

## 5.3. Un hábito con hora bloquea su rato

**De acuerdo. Hay que tratarlo como una reserva real en todos los lugares donde se decide una hora.**

El problema aparece cuando lo ocultas.

Ejemplo:

- Caminar todos los días a las 4 pm.
- El domingo solo tienes ese hábito y otros dos.
- Semana dice «Libre».
- Aceptas una reunión el domingo a las 4.
- Al intentar anotarla, la aplicación la rechaza.

El error llegó demasiado tarde.

**Cambio:** Semana puede seguir sin listar los hábitos. Cuando un día solo tenga hábitos con hora, debe decir «3 hábitos con hora» en lugar de «Libre».

Los hábitos seguirán fuera de las estadísticas semanales.

También deben considerarse al proponer horas desde Claude y al consultar disponibilidad futura.

---

## 5.4. El hábito es una tarea que se repite

**De acuerdo con la idea. La forma de guardarlo todavía está incompleta.**

### Caso A. Te saltas el hábito de las 7 am

Tocas «Hoy no».

El resultado correcto es:

- Desaparece de Hoy.
- Su rato queda libre.
- El contador de hoy se ajusta.
- No aparece como incumplido.
- Mañana vuelve normalmente.
- Puedes deshacer durante unos segundos.

De cuatro hábitos previstos, si saltas uno, el contador debería quedar en tres.

### Caso B. Mueves la caminata y después desmarcas

1. Caminas normalmente a las 4 pm.
2. Hoy lo mueves a las 6 pm.
3. Marcas Hecho por error.
4. Desmarcas.

Según Arquitectura, desmarcar borra el registro completo del día.

Eso hace que la caminata vuelva a las 4 pm. Peor aún, quizá ya has puesto una reunión a esa hora.

**Cambio:** desmarcar únicamente cambia el estado de hecho. Conserva la hora especial de hoy.

Si esa hora ya está ocupada, se informa del conflicto antes de devolver el hábito al horario.

### Caso C. Cambias el hábito para siempre

El miércoles cambias «Leer todos los días» por «Leer de lunes a viernes».

¿Qué ocurre con los sábados anteriores?

La arquitectura calcula los días usando la frecuencia actual. Sin guardar desde cuándo se aplica cada cambio, podría modificar lo que aparece en el pasado.

También un hábito creado el miércoles puede parecer incumplido el lunes y martes.

**Cambio:** guardar la fecha de inicio y conservar la frecuencia anterior cuando sea necesario para mostrar el historial.

Mi alternativa más simple sigue siendo retirar temporalmente el historial semanal de hábitos. Así desaparece buena parte de este problema.

### Caso D. Una reunión futura coincide con un hábito

El próximo jueves tienes que hablar con Víctor a las 4 pm. Caminas diariamente a las 4 pm.

El sistema impide guardar la reunión.

Pero «Cambiar la hora, solo hoy» únicamente funciona cuando llegue el jueves.

**Este es el agujero más serio de las reglas nuevas de hábitos.**

Si ya conoces el imprevisto, deberías poder resolverlo cuando lo anotas.

Mi recomendación es permitir **«Cambiar hora solo ese día»** y **«Omitir ese día»** desde el aviso de conflicto, incluso para una fecha futura. Se reutiliza la misma excepción diaria. No hace falta construir una agenda nueva para el hábito.

Si se quiere evitar ese trabajo en la primera entrega de Hábitos, mantendría los hábitos sin hora hasta que la excepción esté resuelta.

---

## 5.5. Claude cerró las decisiones abiertas

**Me parece bien que Claude recomiende y decida cuestiones de funcionamiento.**

Jesús no debería tener que decidir cuánto mide un botón, qué ocurre cuando un envío falla o cómo se ordenan veinte candidatas.

Pero una decisión escrita en una tabla necesita estar aplicada también en las specs, los datos y las pruebas.

Ahora ocurre lo contrario en varios puntos. La tabla dice «decidido» y las specs siguen preguntándolo o carecen del mecanismo necesario.

El caso más evidente es el descanso.

---

## 5.6. Confirmar hoy vuelve a Hoy. Confirmar mañana lleva a Racha

**De acuerdo. Mantendría esta decisión.**

Son dos momentos diferentes.

| Acción | Resultado |
|---|---|
| Confirmar hoy | Ver qué hacer primero |
| Confirmar mañana, Julio ya confirmó | Ver que la racha aumentó |
| Confirmar mañana, Julio todavía no confirmó | Ver «Tu plan está listo. Falta Julio» |
| Ajustar un plan ya confirmado | Volver al lugar desde donde se hizo el ajuste |
| Confirmar después de medianoche | Organizar la fecha original sin recuperar la racha |

Solo llevaría a Racha después de la primera confirmación válida de mañana.

Si cambias una tarea cinco veces, no deberías acabar cinco veces en Racha.

---

# 6. Las decisiones de Claude, una por una

He revisado las 13 filas de [Decisiones de Producto](docs/02-producto.md#L371) que contienen «Decidió Claude».

| Decisión | Veredicto | Mi recomendación |
|---|---|---|
| **1. Tres elegidas pendientes** | De acuerdo | Tres es un buen límite. Terminar una libera un lugar. Ninguna anotada entra automáticamente. |
| **3. Mañana descanso** | De acuerdo con condiciones | Descansar puede contar si se declara expresamente antes del límite. Debe ser una excepción clara al mínimo de dos. Nunca interpretar automáticamente un día vacío como descanso. |
| **4. Cuenta propia de Claude para Julio** | De acuerdo | Cuenta y clave separadas. El plan gratuito actualmente admite un conector personalizado. [Confirmado por Anthropic](https://support.claude.com/en/articles/11175166-get-started-with-custom-connectors-using-remote-mcp). |
| **6. Recompensa mínima** | De acuerdo | Marca, vibración y Listo por hoy. Quitaría la animación del número de la racha si retrasa algo importante. |
| **13. Nueve días y uso desde el cuarto** | En desacuerdo con el plazo cerrado | Mantendría el objetivo de usarla pronto. No prometería nueve días con todas estas reglas. La alarma, los hábitos y las horas tienen bastante más trabajo del que refleja la tabla. |
| **14. La hora no activa alarma** | De acuerdo | Solo debe sonar cuando lo pides. |
| **15. Lo primero lo decide Jesús** | De acuerdo | Una reunión temprana no debería desplazar automáticamente tu prioridad. Mostrar el siguiente compromiso cuando esté cerca. |
| **16. Al mover de día llega sin hora si hay conflicto** | En desacuerdo | Nunca quitaría una hora y una alarma sin permitir elegir antes. Mostrar «Cambiar hora» o «Mover sin hora». |
| **17. Hábitos de 30 minutos por defecto** | De acuerdo para probar | Es una reserva razonable como punto de partida. Los hábitos pequeños deberían empezar sin hora. |
| **18. Hábitos fuera del plan, racha y Semana** | De acuerdo en parte | Fuera del plan, la racha, Listo por hoy y el conteo semanal. Su tiempo reservado debe seguir siendo visible al revisar disponibilidad. |
| **19. Seis hábitos y seis áreas** | De acuerdo con el límite | Seis áreas tiene sentido. Seis hábitos también como límite inicial. La justificación de que caben en una fila es incorrecta. |
| **20. Claude pone horas explícitas y lee hábitos** | De acuerdo | No debe inventar compromisos. Si una hora está ocupada, debe ofrecer alternativas reales. Necesita poder consultar la disponibilidad del día solicitado. |
| **22. Ícono propio opcional** | De acuerdo | Mantenerlo detrás de una opción secundaria. Usar el del área por defecto y permitir recuperarlo. |

### Dos decisiones merecen más explicación

#### El descanso

Incluiría una acción discreta «Mañana descanso» en Planificar mañana.

Al tocarla:

> **¿Mañana descansas?**  
> Cuenta para la racha. Tus tareas anotadas se quedan donde están.

Botones «Volver» y «Confirmar descanso».

Sin puntos, cuotas, días máximos ni permisos especiales.

Esto protege el descanso sin obligarte a inventar tareas para mantener el compromiso con Julio. Es una excepción que debe quedar expresamente incorporada a la regla de la racha.

#### Mover una tarea con hora

La decisión actual de Claude puede provocar que pierdas un compromiso real.

Imagínate que tienes una llamada con alarma a las 3 y la mueves al jueves. El jueves tienes algo a esa hora.

La aplicación mueve la llamada, le quita su hora y desactiva la alarma. Te informa brevemente.

Si no lees el aviso, puedes perder la llamada.

Lo cambiaría por:

> **El jueves a las 3 ya tienes una reunión.**  
> Cambiar hora  
> Mover sin hora  
> Cancelar

La última decisión debe tomarla la persona que conoce el compromiso.

---

# 7. Contradicciones entre documentos y pantallas

Hay diferencias de redacción pequeñas. También hay diferencias que producirían comportamientos incompatibles al programar.

Las siguientes son las importantes.

## 7.1. Producto y specs

| Gravedad | Archivo y frase | Problema y corrección |
|---|---|---|
| **Alta** | [Producto, decisión 3](docs/02-producto.md#L381) «mañana descanso cuenta como cumplido». [Spec 02](docs/specs/02-racha.md#L27) «si Jesús aprueba la decisión 3» | Una decisión aparece cerrada y abierta al mismo tiempo. Definir descanso en las specs 01, 02 y 03. |
| **Alta** | [Requisitos](docs/01-requisitos.md#L46) «dos tareas (o una cantidad de horas cubiertas)». [Spec 02](docs/specs/02-racha.md#L36) «las horas no cuentan» | Dejar explícito que se eligió el criterio de dos tareas, con descanso declarado como excepción propuesta. |
| **Alta** | [Producto, regla 8](docs/02-producto.md#L125) «antes de las 11:59 pm». [Spec 02](docs/specs/02-racha.md#L45) acepta 11:59:59 pm | Unificar como «hasta las 11:59 pm, inclusive». El límite real es antes de las 12:00 am de Lima. |
| **Alta** | [Producto, regla 7](docs/02-producto.md#L121) «Reacomodar es uno o dos toques». [Spec 03](docs/specs/03-app-android.md#L64) «Mantener presionada una tarea» | Mover a otra fecha requiere mantener pulsado, elegir Otro día, elegir fecha y guardar. Corregir la promesa y dar acceso tocando el título. |
| **Alta** | [Spec 03](docs/specs/03-app-android.md#L135) «Las dos horas sugeridas siempre están libres». [Misma spec](docs/specs/03-app-android.md#L144) «las 9:00 am y la siguiente hora en punto» | Las 9 pueden haber pasado o estar ocupadas. Sugerir únicamente espacios reales. |
| **Alta** | [Spec 04](docs/specs/04-misiones-semana.md#L139) «Un día vacío dice Libre». [Spec 06](docs/specs/06-habitos.md#L44) «Con hora, ocupa su rato» | Un día sin tareas puede tener varias reservas. Cambiar «Libre» cuando existan hábitos con hora. |
| **Alta** | [Requisitos R7](docs/01-requisitos.md#L64) «que quede anotado y me avise». [Spec 04](docs/specs/04-misiones-semana.md#L178) excluye alarma propia | Una misión sin pasos no tiene cómo avisar activamente. Si se mantiene así, reconocer que R7 queda cubierto solo en parte. |
| **Media** | [Spec 01](docs/specs/01-servicio-mcp.md#L62) «No inventar fechas». [Spec 04](docs/specs/04-misiones-semana.md#L94) Claude reparte los pasos | Claude puede proponer fechas. Debe mostrar el reparto y recibir conformidad antes de guardarlo. |
| **Media** | [Producto](docs/02-producto.md#L159) «los hábitos… no cuentan en ninguna otra regla» | Sí cuentan para comprobar las horas ocupadas. Enumerar las exclusiones concretas. |
| **Media** | [Spec 03](docs/specs/03-app-android.md#L24) «siempre visible, el campo». [Misma spec](docs/specs/03-app-android.md#L229) «No tiene campo de captura» | Aclarar desde el principio la excepción de Racha. |
| **Media** | [Producto](docs/02-producto.md#L360) «las specs 01 a 04 no se recortan». [Spec 04](docs/specs/04-misiones-semana.md#L193) «Crear misiones desde la app puede esperar» | Elegir una sola regla de alcance. Mantendría crear una misión sencilla desde la app. |
| **Media** | [Spec 06](docs/specs/06-habitos.md#L27) la prueba exige tocar un hábito en Por horas | La vista por horas llega en la spec 07, un día después. Probar la hoja desde Hábitos y dejar la prueba de bloques para la 07. |
| **Media** | [Spec 01](docs/specs/01-servicio-mcp.md#L112) exige probar conflictos con hábitos | Las tablas de hábitos todavía no existen en la spec 01. Trasladar esa prueba a la 06. |

No contaría como contradicciones actuales las antiguas recomendaciones que quedaron en `AUDITORIA.md`. Son un registro histórico. Sí corregiría los apartados que todavía presentan decisiones antiguas como pendientes.

## 7.2. Arquitectura y datos

Esta es la parte que corregiría antes de invertir tiempo en Android.

### 1. El servicio todavía no sabe introducir una nueva elegida sin confirmar otra vez

**Gravedad alta.**

[Arquitectura, funciones](docs/03-arquitectura.md#L119):

> `organize(changes[])` … saca del plan …

[Spec 03, plan lleno](docs/specs/03-app-android.md#L102):

> La que entra ocupa el lugar de la que sale.

Sacar una tarea está definido. Meter una nueva en una posición concreta no aparece definido en `organize`.

`plan_day` tampoco sirve para todos los reajustes porque exige al menos dos tareas.

**Corrección:** permitir en `organize` incorporar, retirar y reemplazar elegidas. Enviar el cambio completo en una sola operación, sin volver a confirmar la racha.

### 2. Deshacer puede romper el límite de tres

**Gravedad alta.**

[Arquitectura](docs/03-arquitectura.md#L121) solo dice que `complete(id, done)` marca o deshace.

Caso:

1. Tienes tres elegidas.
2. Terminas una.
3. Metes otra.
4. Deshaces la primera.

Ahora tienes cuatro pendientes elegidas.

Además, dos pueden ocupar el mismo número del plan.

**Corrección:** si al deshacer el plan está lleno, la tarea vuelve como anotada. Mostrar «Tarea recuperada. Tu plan sigue completo».

La misma comprobación debe proteger un horario que ya fue ocupado por otra tarea.

### 3. Falta distinguir terminar el plan de vaciarlo

**Gravedad alta.**

[Spec 02](docs/specs/02-racha.md#L51):

> Borra todas sus tareas después de confirmar. Conserva la racha; no aparece «Listo por hoy».

[Arquitectura](docs/03-arquitectura.md#L38) guarda la primera confirmación y las posiciones actuales. No explica cómo distingue todas las causas por las que el plan se quedó vacío.

**Corrección:** Listo por hoy requiere que se haya completado al menos una elegida y que no quede ninguna elegida pendiente. Si la última salió por eliminación o traslado, mostrar un estado neutral de plan vacío.

### 4. Desmarcar un hábito borra su cambio de hora

**Gravedad alta.**

[Arquitectura, líneas 97–104](docs/03-arquitectura.md#L97):

> Desmarcar borra la fila.

La misma fila guarda la hora especial y si lo saltaste.

**Corrección:** conservar el registro mientras tenga una modificación de hora o una excepción. Hecho y omitido nunca pueden estar activos simultáneamente.

### 5. La definición de hábitos está incompleta

**Gravedad alta.**

[Arquitectura, tabla de hábitos](docs/03-arquitectura.md#L36) menciona hora, días y finalización. Más abajo aparece `duration_min`.

Faltan la fecha de inicio y la forma de conservar cambios de frecuencia anteriores.

**Corrección mínima:**

- Fecha de inicio.
- Duración cuando haya hora.
- Fecha en que deja de repetirse.
- Una excepción por hábito y fecha.
- Estado hecho u omitido.
- Hora modificada para ese día.

Si se conserva el historial semanal, guardar también los cambios que afecten al pasado.

### 6. Los conflictos de horario necesitan una sola regla completa

**Gravedad alta.**

[Arquitectura, líneas 75–88](docs/03-arquitectura.md#L75) describe la comprobación al guardar.

Falta indicar que también se aplica al:

- Deshacer una tarea.
- Desmarcar un hábito.
- Recuperar un hábito omitido.
- Cambiar la duración.
- Mover una tarea de día.
- Confirmar un plan que mueve tareas.
- Crear o cambiar pasos de misión.
- Guardar varias tareas a la vez.
- Recibir cambios simultáneos de la app y Claude.

**Corrección:** una sola comprobación en el servicio. Debe revisar el resultado final de todos los cambios juntos.

Si intercambias dos horarios válidos en una misma operación, no debería rechazar el primer cambio por un cruce que desaparece al completar el segundo.

### 7. Claude no puede consultar bien la disponibilidad futura

**Gravedad alta.**

[Arquitectura](docs/03-arquitectura.md#L125) devuelve tareas y misiones en `week`. `summary` incluye hábitos de hoy.

[Spec 04](docs/specs/04-misiones-semana.md#L170) afirma que otro asistente podrá consultar esa semana para trasladarla al calendario.

Los hábitos con hora del jueves o viernes no aparecen en ese resultado.

**Corrección:** las consultas de un día y una semana deben devolver también las reservas de hábitos. La pantalla Semana puede decidir resumirlas.

No hace falta una herramienta nueva para Claude.

### 8. Las lecturas y algunas escrituras no tienen función definida

**Gravedad media.**

La tabla de funciones en [Arquitectura](docs/03-arquitectura.md#L115) todavía no cubre todo lo que prometen las specs.

| Función o dato | Qué falta |
|---|---|
| `streak()` | Las últimas siete fechas y las horas de confirmación que exige la spec 02. |
| `listar_tareas` | Cómo obtiene Inbox, Para después, un día concreto y las misiones pendientes. |
| `guardar_contexto` | La función del servicio que guarda el texto de hasta 4.000 caracteres de la spec 05. |
| Perfil | Cómo leer los datos y cambiar el nombre. |
| Áreas | Cómo obtener las existentes y saber cuántas tareas, hábitos y misiones se verían afectados al eliminar. |
| `save_mission` | Cómo consultar una misión con todos sus pasos, incluidos los hechos. |
| `organize` | Cómo recuperar una eliminación y deshacer un reemplazo. |
| `day_plans` | Cómo identificar un descanso y la hora exacta de la primera confirmación. |
| `tasks` | Fecha de creación para ordenar el Inbox con lo más nuevo arriba. |

No hace falta crear una función por cada fila. Hace falta explicar qué función existente cubre cada una.

### 9. La prioridad de Trabajo puede desaparecer al editar áreas

**Gravedad media.**

La [spec 01](docs/specs/01-servicio-mcp.md#L69) pide preguntar primero por Trabajo.

La spec 07 permite cambiar su nombre, color e ícono, o eliminarla.

Si Jesús cambia «Trabajo» por «Empresa», ¿Claude seguirá reconociéndola?

**Corrección:** reconocer el área laboral por su identificador interno. Si se elimina, dejar de aplicar esa preferencia hasta que se defina otra. No basar la regla en el texto «Trabajo».

### 10. El orden de las candidatas se contradice

[Spec 01, línea 47](docs/specs/01-servicio-mcp.md#L47) ordena por fecha y origen.

[Spec 03, líneas 197–202](docs/specs/03-app-android.md#L197) pide que aparezca Trabajo primero.

Mi orden sería:

1. Anotadas para el día que estoy preparando.
2. Pendientes de Trabajo en un día laboral.
3. Otras pendientes de días anteriores.
4. Resto del Inbox.

Dentro de cada grupo, un orden estable.

La app y Claude deben recibir el mismo resultado.

### 11. Confirmar desde Claude puede dejar alarmas equivocadas en el teléfono

**Gravedad alta.**

[Arquitectura, líneas 178–181](docs/03-arquitectura.md#L178):

> Si Claude cambia la hora de una tarea, el teléfono se entera recién al abrir la app.

La [spec 05](docs/specs/05-contexto-alarmas.md#L52) promete que la alarma se mueve junto con la tarea.

Imagina que una llamada tiene alarma a las 3. Desde Claude la pasas a las 2 y no vuelves a abrir Isiteki.

La alarma de las 2 puede no sonar. La antigua de las 3 todavía podría hacerlo.

**Corrección:** cuando Claude cambie una tarea con alarma, debe avisar «Abre Isiteki para actualizar la alarma del teléfono».

Antes de sonar, comprobar que la tarea siga pendiente y conserve esa hora cuando haya conexión. Eso reduce avisos antiguos, aunque no resuelve por sí solo las alarmas trasladadas a una hora anterior.

Aceptaría esa limitación durante la primera versión. No agregaría notificaciones externas para resolverla todavía.

### 12. La privacidad necesita cubrir algo más que las tareas

**Gravedad alta.**

[Arquitectura](docs/03-arquitectura.md#L141) obliga a comprobar la propiedad de tareas y misiones. El conector utiliza un acceso con permisos amplios.

Deben comprobarse también:

- Las áreas.
- Los hábitos.
- Las excepciones de hábitos.
- El perfil y el contexto.
- Las confirmaciones.
- Los identificadores que llegan dentro de una operación con varias tareas.

La app debería obtener la identidad de su sesión. El conector, de la clave verificada. Ninguno debe poder pedir actuar como otra persona.

[Supabase explica la importancia de restringir los permisos de las funciones](https://supabase.com/docs/guides/database/functions).

Hay otra distinción. Si Julio conserva la propiedad administrativa del proyecto de Supabase, puede tener acceso a los datos desde su panel de administración. La privacidad entre cuentas de Isiteki no elimina ese acceso administrativo. [Permisos oficiales de Supabase](https://supabase.com/docs/guides/platform/access-control).

Mantendría la decisión de alojamiento de Jesús y dejaría claro quién administra el proyecto.

---

## 7.3. Documentos frente a pantallas y programa de dibujo

| Archivo | Lo que encontré | Cambio |
|---|---|---|
| [Diseño, líneas 175–177](docs/04-diseno.md#L175) | Exige 48 de zona de toque. Los bloques cortos tienen 33. | Cambiar la escala horaria. |
| [Spec 07, líneas 74–75](docs/specs/07-horas-areas.md#L74) | La línea roja debe pasar detrás del texto. En [gen3.py](diseno/fuente/gen3.py#L260) se dibuja después de los bloques. | Dejar la marca de hora en el margen. |
| [Spec 07](docs/specs/07-horas-areas.md#L57) | Pide agenda desplazable. El dibujo usa una posición fija y oculta el sobrante. | Preparar una prueba real de desplazamiento. |
| [Spec 04](docs/specs/04-misiones-semana.md#L51) | Pide que cada paso muestre su misión. Hoy y Planificar omiten esa relación. | Mostrarla al abrir la tarea y en la tarjeta de lo primero cuando corresponda. Actualizar la spec. |
| [Spec 04](docs/specs/04-misiones-semana.md#L149) | Tocar una misión debe abrirla. En [gen3.py](diseno/fuente/gen3.py#L643) todos los días enlazan al mismo jueves. | Distinguir las zonas de misión y día. |
| [Spec 03](docs/specs/03-app-android.md#L205) | Confirmar mañana lleva a Racha. El dibujo siempre conduce a siete días. | Añadir el resultado cuando Julio siga pendiente. |
| [Spec 03](docs/specs/03-app-android.md#L253) | Prohíbe mostrar éxito sin respuesta. En [gen3.py](diseno/fuente/gen3.py#L569), Reintentar conduce directamente a Racha lista. | Representar también el segundo intento fallido. |
| [Spec 06](docs/specs/06-habitos.md#L74) | Editar vale desde hoy. El dibujo lleva a «Nuevo hábito» con otros datos. | Dibujar una edición real. |
| [Diseño](docs/04-diseno.md#L50) | Dice que el amarillo en Hoy aparece solo de noche. La llama es amarilla de día. | Reconocer la excepción del indicador de racha. |
| [Diseño](docs/04-diseno.md#L91) | Racha a 64 y alarma a 56. Los dibujos utilizan 68 en ambas. | Actualizar la guía para reflejar los tamaños aprobados. |
| [Diseño](docs/04-diseno.md#L73) | Faltan dos tonos suaves y dos tonos de texto. | Completar la paleta antes de construir Áreas. |
| [Producto, línea 404](docs/02-producto.md#L404) | «Todas están dibujadas así en el lienzo». No existe descanso ni varios resultados importantes. | Cambiar esa afirmación y enumerar los estados pendientes. |

Estos problemas del generador son limitaciones del ejemplo visual. No afirmo que ya existan como errores en una aplicación Android que todavía no está construida.

### Colores que dejaría cerrados

Para terminar los dos conjuntos pendientes, propongo:

| Color | Fuerte | Texto | Fondo suave |
|---|---|---|---|
| Rosa | `#BE185D` | `#9D174D` | `#FCE7F3` |
| Turquesa | `#0F766E` | `#115E59` | `#CCFBF1` |

Calculé el contraste de texto sobre fondo suave. Ambos quedan por encima de 6,7 a 1.

El interruptor de alarma apagado también mejoró. Ahora su contraste sobre blanco es de aproximadamente 3,06 a 1. Lo mantendría.

---

## 7.4. Tres comprobaciones externas que pueden afectar al calendario

Verifiqué la documentación oficial porque estas condiciones pueden cambiar.

### El conector de Claude es viable

Anthropic admite actualmente un conector personalizado en la cuenta gratuita y autenticación mediante una clave enviada como `Authorization: Bearer`.

La decisión de que Julio tenga su propia cuenta es viable. [Documentación oficial de Claude](https://support.claude.com/en/articles/11175166-get-started-with-custom-connectors-using-remote-mcp).

La primera prueba debe comprobar también que Supabase admite la clave propia de Isiteki y que se valida correctamente antes de acceder a cualquier dato. La configuración habitual de sus funciones comprueba otro tipo de credencial. [Autenticación de funciones de Supabase](https://supabase.com/docs/guides/functions/auth).

### El código de acceso por correo necesita preparación

Esto falta en el calendario de construcción.

El servicio de correo predeterminado de Supabase restringe los destinatarios a miembros autorizados del proyecto y actualmente limita el envío a dos mensajes por hora.

Además, la configuración habitual envía un enlace. Para ofrecer el código de seis números hay que configurar el correo adecuadamente.

**Antes del día 3 probaría la entrada y el reenvío con los dos correos reales.** Prepararía un servicio de correo propio para el proyecto y limitaría el registro a las cuentas previstas.

Fuentes oficiales de [envío de correos](https://supabase.com/docs/guides/auth/auth-smtp) e [inicio de sesión con código](https://supabase.com/docs/guides/auth/auth-email-passwordless).

### Las alarmas necesitan una prueba física temprana

Android puede retirar permisos y cancelar las alarmas exactas programadas. Con el teléfono desbloqueado puede presentar un aviso destacado en lugar de la pantalla completa.

Hay que probar:

- Teléfono bloqueado.
- Teléfono desbloqueado.
- Permiso rechazado.
- Reinicio.
- Confirmación previa desde Claude.
- Falta de internet.
- Repetición cerca de medianoche.

Fuentes oficiales de Android sobre [alarmas](https://developer.android.com/develop/background-work/services/alarms) y [avisos de pantalla completa](https://developer.android.com/develop/ui/compose/notifications/create-notification).

También comprobé esta Mac. El sistema no encuentra una instalación de Java utilizable y no encontré el entorno de Android en sus ubicaciones habituales. Este riesgo de Arquitectura sigue vigente.

---

## 7.5. Datos de ejemplo

Comprobé las cifras del miércoles 23 de diciembre.

| Comprobación | Resultado |
|---|---|
| Miércoles 23, jueves 24, viernes 25 y sábado 26 | Correcto |
| Semana del 21 al 27 | Correcto |
| Entregar el bot en dos días | Correcto |
| 7 + 4 + 2 + 1 tareas por área | 14. Correcto |
| 6 + 6 + 2 tareas por día | 14. Correcto |
| Cuatro hábitos y dos hechos | Correcto |
| Dos tareas hechas y tres elegidas completadas | 5 hechas. Correcto |
| Diez candidatas adicionales para mañana | 3 visibles y 7 más. Correcto |
| Confirmación sin conexión | 2 visibles y 8 más. Correcto |
| Racha del viernes 18 al miércoles 23 | 6 días. Correcto |
| Ambos confirman el jueves 24 | 7 días. Correcto |
| Línea roja a las 10:15 am | Correcto |

Hay tres diferencias que sí corregiría:

- **Día cargado.** Llamar al banco ya tiene hora. El programa conserva «Sin hora · 2» sin explicar cuál es la segunda tarea sin hora.
- **Planificar hoy.** El destino cambia las tareas y la racha del ejemplo.
- **Hábitos y alarma.** Leer empieza a las 9:30 pm, exactamente cuando suena la alarma de planificación. El propio ejemplo demuestra que dos cosas pueden competir por tu atención aunque no se permitan dos tareas simultáneas.

Para las próximas pruebas separaría los datos de mañana, noche, día cargado y día sin plan. No trataría las 29 imágenes como un único momento.

---

# 8. ¿Creció de más?

**Sí. Sobre todo en hábitos y en la cantidad de situaciones que hay que resolver al cambiar una hora.**

Hace poco Isiteki tenía que conseguir cinco cosas:

1. Que puedas soltar algo inmediatamente.
2. Que sepas por dónde empezar.
3. Que planifiques mañana.
4. Que Julio y tú mantengan el compromiso.
5. Que un imprevisto no te obligue a rehacer todo.

Ahora también necesita mantener horarios, excepciones diarias, frecuencias, historial de hábitos, conflictos futuros, duración, permisos, alarmas, categorías y varios comportamientos sin conexión.

Cada cosa tiene una razón. El conjunto ya es considerable.

## Lo que quitaría hoy

Estas son mis recomendaciones de recorte. Conservo las decisiones expresas de Jesús.

| Quitar o aplazar | Qué conservar |
|---|---|
| **Historial semanal de cada hábito** | Nombre, frecuencia, hora y marcar hoy. |
| **Selector de íconos siempre visible** | Ícono automático y personalización opcional al solicitarla. |
| **Selector completo de áreas siempre visible al crear hábitos** | Una fila «Área · Sin área». |
| **Eliminar deslizando** | Menú de tres puntos y Deshacer. |
| **Animación del número de la racha** | Número actualizado y estado de ambos. |
| **Dos horas sugeridas obligatorias** | Hasta dos horas que realmente estén disponibles. Si no hay, ninguna. |
| **La obligación de mostrar cada tarea hecha en la agenda** | Las que no interfieren y un acceso a Hechas. |
| **Configuración manual de la hora de inicio de la agenda, si retrasa la entrega** | Abrir cerca de la hora actual y permitir consultar todo el día. |

El primer recorte es especialmente importante.

### Qué haría con Hábitos

Mantendría las cinco pestañas porque Jesús lo decidió.

La pestaña Hábitos tendría inicialmente este contenido:

```text
Hábitos                         + Nuevo
Hoy · 2 de 4

Tomar agua al despertar             ✓
Todos los días · 7:00 am

Revisar números de Tindivo          ✓
Lun a vie · Sin hora

Caminar 20 minutos                  ○
Todos los días · 4:00 pm

Leer 20 minutos                     ○
Todos los días · 9:30 pm
```

Tocar el círculo marca. Tocar el nombre permite acomodar hoy o cambiar la repetición.

Eso cubre R14.

El historial semanal añade hasta 42 indicadores, varios significados de color y el problema de reconstruir el pasado después de editar la frecuencia.

Esperaría a saber si Jesús realmente consulta ese historial.

### Qué haría con Horas

Conservaría:

- Una columna.
- Hora opcional.
- Duración.
- Una cosa a la vez.
- Hábitos que reservan tiempo.
- Las tareas sin hora.
- Lo primero fijo.
- La alarma opcional en tareas.

Quitaría cualquier otra ambición de convertirse en un calendario completo.

### Qué no tocaría

- El estilo Tarjetas suaves.
- El botón Hecha del color del área.
- Las cinco pestañas acordadas.
- El límite inicial de tres pendientes elegidas.
- La captura rápida.
- Las fechas opcionales.
- Las misiones.
- La racha privada.
- El plazo de medianoche.
- La posibilidad de reorganizar hoy.
- Listo por hoy.
- La separación entre la app rápida y Claude para pensar.

## Sobre los nueve días

No los considero una estimación suficientemente respaldada.

En particular, la spec 03 reúne entrada con correo, funcionamiento sin conexión, captura, tareas, planificación, fecha y hora, reemplazos, racha, perfil y una alarma real en dos días.

Y la spec 06 pretende resolver en uno solo las repeticiones, las marcas, las excepciones, los cruces futuros y su presentación.

Mi estimación orientativa, antes de ver código funcionando, sería de **12 a 17 jornadas de construcción y pruebas** con el alcance completo actual.

No usaría esa cifra como compromiso nuevo. Mantendría los nueve días como objetivo de trabajo y aplazaría lo que no esté listo.

**El día en que Jesús empieza a utilizarla es más importante que el día en que terminan las siete specs.**

---

# 9. Las 12 correcciones más importantes

Ordenadas por el daño que evitarían en el uso real.

| Prioridad | Corrección exacta | Antes de |
|---:|---|---|
| **1** | Definir cómo incorporar, sacar, reemplazar y deshacer elegidas sin perder la primera confirmación ni superar las tres pendientes. | Spec 01 |
| **2** | Hacer que la comprobación de horarios y el guardado sean inseparables. Cubrir cambios simultáneos, deshacer, duración, cambios de día y medianoche. | Spec 01 |
| **3** | Si una tarea cambia de día y su hora está ocupada, ofrecer «Cambiar hora», «Mover sin hora» y «Cancelar». Nunca apagar una alarma sin elección previa. | Spec 01 |
| **4** | Cerrar la regla de descanso y la diferencia entre confirmar mañana, organizar hoy y reajustar un día ya confirmado. | Specs 01 y 02 |
| **5** | Proteger todas las consultas y cambios entre las dos cuentas. Probar el conector real, los correos y la separación de datos. | Specs 01 a 03 |
| **6** | Distinguir confirmación fallida de respuesta perdida. Consultar el estado antes de repetir y conservar la fecha original al pasar medianoche. | Spec 03 |
| **7** | Permitir tocar el nombre de cualquier tarea para abrir sus acciones. Incluir cambiar hora, quitar hora, otro día y devolver al Inbox. | Spec 03 |
| **8** | Resolver Planificar con cero, una, tres y más de tres anotadas. Mantener acceso a otras candidatas con el plan lleno. Dibujar también el resultado cuando falta Julio. | Spec 03 |
| **9** | Probar la alarma de planificación en el teléfono real. Resolver permisos, reinicio, conexión, confirmación desde Claude y cuándo deja de repetirse. | Spec 03 |
| **10** | Simplificar Nuevo hábito. Permitir mover u omitir una repetición concreta, conservar su excepción al desmarcar y resolver los conflictos futuros. | Spec 06 |
| **11** | Cambiar la escala horaria a 102 por hora. Mantener una columna, retirar bloques hechos que estorben y mostrar reservas fuera del horario habitual. | Spec 07 |
| **12** | Probar con veinte tareas, seis hábitos, seis áreas, letra ampliada, teclado y títulos de 200 caracteres. Validar los recorridos con datos coherentes. | Antes de considerar terminada cada pantalla |

## Las cinco pruebas que realmente decidirán si funciona

| Situación | Objetivo |
|---|---|
| Se te ocurre una idea mientras trabajas | Anotarla en menos de 5 segundos. |
| Abres el teléfono por la mañana | Saber qué hacer primero en 3 segundos. |
| Son las 11:40 pm y tienes 20 cosas en Inbox | Confirmar mañana en menos de un minuto. |
| Víctor te pide algo urgente y el plan está lleno | Reemplazar una elegida en dos toques desde Inbox. Poder resolver también su horario. |
| Terminas lo que elegiste | Cerrar la app tranquilo, sabiendo que no olvidaste un compromiso con hora. |

Añadiría una prueba de una semana completa. Mediría cuántas veces Jesús necesita reorganizar el horario y cuánto tarda.

Si mantener las horas consume demasiado tiempo, simplificaría esa parte antes de añadir cualquier función.

---

# 10. Qué queda de verdad para Jesús

Solo te haría estas tres preguntas.

1. **En tu último día real de trabajo, ¿cuáles fueron las tres cosas más importantes que hiciste?**
2. **¿Qué hábitos tuyos necesitan una hora fija de verdad?**
3. **¿Julio está dispuesto a probar la racha contigo durante siete días?**

El resto lo pueden resolver Claude y el revisor con las reglas, los ejemplos y las pruebas.

---

**Mi recomendación final, Jesús:** ya tienes suficientes pantallas. No encargaría otras veinte variantes ni buscaría un diseño distinto.

Corregiría primero las reglas que pueden hacerte perder una tarea, una alarma o una confirmación. Después aprobaría la spec 01 cuando esté corregida y se disponga de la cuenta de Supabase.

La primera victoria de Isiteki será que una noche estés cansado, tengas veinte cosas pendientes y aun así puedas dejar decidido mañana sin sentir que acabas de hacer otra tarea más.

**No modifiqué ningún archivo.**