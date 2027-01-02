# Spec 07 · Hoy por horas y áreas

**Rama:** `spec/07-horas-areas` · **Día 7** · **Cubre:** R15 y parte de R16

## Objetivo

Que Jesús pueda ver cómo le queda el día en bloques de tiempo, sin que eso
se vuelva una agenda que hay que mantener. Y que pueda cambiar sus áreas.

Poner hora a una tarea ya existe desde las specs 01 y 03 (la hoja
¿Cuándo?). Esta spec agrega **la vista**.

## Qué puede hacer Jesús al terminar

1. En Hoy toca "Por horas" y ve su día de 7 am a 11 pm, con cada tarea con
   hora como un bloque del color de su área, y sus hábitos con hora como
   un bloque más.
2. Arriba ve lo que no tiene hora. Toca "Poner hora" en una y aparece en
   su bloque.
3. Marca lo primero como hecha sin salir de esa vista.
4. Toca "Lista" y vuelve a la vista de siempre.
5. En Perfil entra a Áreas, crea "Estudio" con color e ícono, le cambia el
   nombre a otra y elimina una que no usa.

## Hoy por horas

```
 Hoy                 [ Lista ]  (6)  (J)

 ┌──────────────────────────────────────┐
 │ Lo primero · 9:00 am       [ Hecha ] │   ← fijo, no se desplaza
 │ Probar el bot con datos reales       │
 └──────────────────────────────────────┘

 Sin hora · 2 ⌄
 ┌──────────────────────────────────────┐
 │ □ Llamar al banco · Elegida     (⏱+) │
 │ □ Ordenar el escritorio · Anotada(⏱+)│
 └──────────────────────────────────────┘

  9 am  ┌──────────────────────────────┐
        │ (1) Probar el bot con datos  │
 10 am  │     9:00 – 10:30 am          │
     ●─ └──────────────────────────────┘     ← punto rojo: ahora
        [ 10:30 · Llamar a Víctor      ]
 11 am  ┌ (2) Avanzar login de Tindivo ┐
```

- **Lo primero queda fijo arriba,** con su botón "Hecha". La vista por
  horas nunca esconde qué va primero, aunque otra tarea tenga una hora más
  temprana.
- **Sin hora:** las tareas de hoy que no tienen hora, juntas en una sola
  tarjeta, primero las elegidas. Cada una dice si es "Elegida" o "Anotada"
  y tiene un botón redondo con un reloj, que abre la hoja ¿Cuándo? directo
  en la hora. **Los hábitos pendientes sin hora van también aquí,** al
  final, con el ícono de repetir y su círculo para marcarlos. El título
  "Sin hora · 2" pliega la lista para ver más agenda. Se muestran dos como
  máximo; con más, "Ver 3 más". Plegada dice solo "Sin hora · 3" con una
  flecha.
- **La agenda** va desde la hora de inicio (7 am, se cambia en Perfil)
  hasta las 11 pm y se desplaza. **Si hay algo antes o después** (un
  hábito a las 6 am, una tarea a las 11:30 pm), la agenda se alarga hasta
  incluirlo: la hora de Perfil dice dónde empieza normalmente, no qué se
  esconde.
- **Al abrir, se ve completa la tarea en curso,** con su nombre. Si no hay
  ninguna en curso, queda a la vista la hora actual.
- **Cada hora mide 102 de alto.** Media hora son 51, y el bloque más corto
  queda de 48: lo que pide el dedo. Antes medía 72 por hora y el bloque
  corto quedaba de 33; dos seguidos no se podían tocar sin fallar. Se ven
  menos horas a la vez y hay que desplazar más. Vale la pena.
- Cada tarea con hora es un bloque con el color suave de su área. Su alto
  es su duración. Si cabe, debajo del título dice de cuándo a cuándo:
  "9:00 – 10:30 am".
- **Un bloque corto (30 minutos) dice su hora en la misma línea:** "10:30
  · Llamar a Víctor".
- **Las elegidas llevan su número** (1, 2 o 3) delante del nombre. Las
  demás no llevan nada. Así, en un día cargado, se sigue viendo cuáles
  son las tres del plan.
- **Una cosa a la vez.** Dos tareas nunca ocupan el mismo rato (regla 11
  de `02-producto.md`), así que en la agenda siempre hay una sola columna:
  nada va lado a lado y no hay "+1". Si se elige una hora ocupada, la hoja
  ¿Cuándo? avisa y pide otra (spec 03).
- **Bloques cortos:** la tarea más corta dura 30 minutos, y eso alcanza
  para una línea de texto (48 de alto). No hay bloques más chicos.
- Tocar un bloque abre las acciones de la tarea (spec 03): hecha, cambiar
  hora, quitar hora, otro día.
- Las hechas quedan tachadas y delgadas. **Una hecha cuyo rato ya lo usa
  otra pendiente no se dibuja en la agenda:** terminé a las 9:30 algo
  que iba hasta las 10:30 y puse otra cosa a las 10:00. La hecha sigue en
  la lista de Hoy. En la agenda nunca hay dos bloques en el mismo rato.
- Los hábitos con hora salen como un bloque igual al de una tarea, con el
  ícono de repetir delante del nombre y el alto de su duración. Tocarlo
  abre la hoja del hábito de hoy (spec 06): hecho, cambiar hora solo hoy,
  hoy no, editar el hábito.
- **El bloque de un hábito va en su hora efectiva** (spec 06). Si una
  tarea pendiente tapa su rato, el hábito no se dibuja como bloque: sale
  en "Sin hora". Cuando la tarea se va, vuelve a su bloque. Por eso
  tampoco aquí hay dos cosas en el mismo rato.
- **Un hábito hecho se trata como una tarea hecha:** queda tachado y
  delgado en su rato. Si otra pendiente usa ese rato, su bloque hecho no
  se dibuja. Sigue marcado en la fila de hábitos y en la pestaña Hábitos.
- **La hora actual es un punto rojo con una raya corta,** junto a la
  escala de horas. No cruza los bloques ni su texto.
- De noche, la tarjeta amarilla "Planificar mañana" aparece también en
  esta vista, sobre el campo de anotar.
- **No se arrastra nada.** No se crean tareas tocando un hueco. Para eso
  está el campo de abajo. No es un calendario completo y no va a serlo.
- Si una tarea ya pasó de hora y no está hecha, se queda en su sitio, sin
  rojo.
- "Vista inicial de Hoy" (Lista o Por horas) se elige en Perfil. Por defecto,
  Lista.

Solo Hoy tiene vista por horas. Los demás días muestran la hora al lado de
cada tarea.

## Áreas

Se llega desde Perfil.

- La lista de áreas con su color y su ícono. Cada una con un lápiz.
  Arriba, "Nueva".
- **El área de trabajo** es la que Claude y la app ponen primero en día
  laboral. Se reconoce por una marca interna (`is_work`), no por su
  nombre: si Jesús cambia "Trabajo" por "Empresa", sigue siendo la misma.
  Si la elimina, esa preferencia deja de aplicarse. No hay un botón para
  marcar otra por ahora.
- **Crear o cambiar** se hace en una hoja que sube desde abajo: nombre,
  uno de seis colores y uno de seis íconos, "Guardar" y, en rojo,
  "Eliminar área".
  Los colores están pensados para que el texto se lea encima; por eso no
  hay color libre.
- **Máximo 6 áreas** (hasta la spec 22, que quitó el límite). Es lo que cabe en la barra de Semana sin dejar de
  leerse.
- **Eliminar:** recién al tocarlo, la app dice "Tindivo tiene 12 tareas, 1
  hábito y 1 misión. Pasan a Sin área." y pide confirmar. No borra tareas.
  El aviso no está siempre a la vista.
- El orden de las áreas es el orden en que se crearon. No se reordenan.

Julio hace lo mismo en su cuenta, con sus propias áreas.

## Servicio y conector

- Función `save_area`, como en `03-arquitectura.md`. **Las columnas
  `icon` y `position` de `areas` nacen en la spec 01,** porque las áreas
  ya se ven con su ícono desde la spec 03. Aquí solo se usan para crear y
  cambiar.
- La vista `dia` de `listar_tareas` ya devuelve hora y duración desde la
  spec 01. Devuelve también **todos los hábitos de ese día con su hora
  efectiva,** incluidos los que quedaron sin hora (spec 06). Es lo mismo
  que dibuja esta pantalla.
- **La vista `areas` de `listar_tareas`** existe desde la spec 01: nombre,
  color, ícono y cuál es la de trabajo. Claude la necesita desde el primer
  día para saber qué áreas hay. Aquí gana dos cosas:
  - cuántas tareas, hábitos y misiones tiene cada área;
  - el catálogo de colores e íconos válidos (seis y seis).
- **Una herramienta nueva, `guardar_area`** (llama a `save_area`): crea un
  área, le cambia nombre, color o ícono, o la elimina. Es por la decisión
  32, "la IA primero"; antes las áreas solo se cambiaban en la app.
  Mismas reglas que la app: la séptima se rechaza, un nombre repetido
  también. Un campo que no viene se conserva. **Crear lleva `client_id`:**
  repetir la llamada no crea otra.
- Instrucción para Claude: antes de eliminar un área, leer sus cantidades
  en la vista `areas`, decir cuántas tareas, hábitos y misiones quedan sin
  área y esperar el sí. Usar solo colores e íconos del catálogo.

## Fuera de esta spec

Arrastrar o estirar bloques, vista por horas en otros días o en Semana,
crear una tarea tocando una hora, mover sola una tarea para hacerle sitio
a otra, colores libres, más de
seis áreas, reordenar áreas, áreas dentro de áreas.

## Cómo se prueba

- Prueba automática: dónde cae cada bloque según hora y duración, que
  dos tareas seguidas (una termina a las 11:00, la otra empieza a las
  11:00) no se montan, que una hecha con el rato reutilizado no se
  dibuja, y que la agenda se alarga si hay algo fuera de su horario.
- **Bloques de hábitos** (vienen de la spec 06): un hábito con hora sale
  como bloque, uno sin hora sale en "Sin hora", uno saltado no sale, y
  tocar su bloque abre la hoja del hábito de hoy. Uno tapado por una
  tarea pendiente sale en "Sin hora" y vuelve a su bloque al liberarse.
  Uno hecho cuyo rato usa otra pendiente no se dibuja.
- En el teléfono: dos bloques de media hora seguidos se tocan sin
  fallar.
- Pruebas SQL: la séptima área se rechaza; eliminar un área deja tareas,
  hábitos y misiones sin área y no borra ninguna; cambiarle el nombre al
  área de trabajo no le quita la marca; eliminarla apaga la preferencia;
  Julio no ve ni cambia las áreas de Jesús.
- Desde Claude: una prueba de punta a punta de `guardar_area` (crear,
  cambiar y eliminar) y de la vista `areas` con sus cantidades. Crear dos
  veces con el mismo `client_id` deja una sola área. La vista `dia`
  devuelve los hábitos con su hora efectiva.
- Prueba en el teléfono: los cinco puntos de arriba. Y la que más importa:
  con la vista por horas abierta, ¿sigue claro en tres segundos qué hacer
  primero?

## Preguntas abiertas

1. Si después de una semana Jesús casi no abre "Por horas", ¿se deja como
   está o se quita? No se le agrega nada hasta saberlo.
