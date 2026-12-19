# Spec 07 · Hoy por horas y áreas

**Rama:** `spec/07-horas-areas` · **Día 7** · **Cubre:** R15 y parte de R16

## Objetivo

Que Jesús pueda ver cómo le queda el día en bloques de tiempo, sin que eso
se vuelva una agenda que hay que mantener. Y que pueda cambiar sus áreas.

Poner hora a una tarea ya existe desde las specs 01 y 03 (la hoja
¿Cuándo?). Esta spec agrega **la vista**.

## Qué puede hacer Jesús al terminar

1. En Hoy toca "Por horas" y ve su día de 7 am a 11 pm, con cada tarea con
   hora como un bloque del color de su área.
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

        ✓ Pagar el internet
  9 am  ┌──────────────────────────────┐
        │ Probar el bot con datos      │
 10 am ●│ 9:00 – 10:30 am              │     ← línea roja: ahora
        └──────────────────────────────┘
 11 am  ┌ Avanzar login de Tindivo ────┐
```

- **Lo primero queda fijo arriba,** con su botón "Hecha". La vista por
  horas nunca esconde qué va primero, aunque otra tarea tenga una hora más
  temprana.
- **Sin hora:** las tareas de hoy que no tienen hora, juntas en una sola
  tarjeta, primero las elegidas. Cada una dice si es "Elegida" o "Anotada"
  y tiene un botón redondo con un reloj, que abre la hoja ¿Cuándo? directo
  en la hora. El título "Sin hora · 2" pliega la lista para ver más
  agenda. Se muestran dos como máximo; con más, "Ver 3 más". Plegada dice
  solo "Sin hora · 3" con una flecha.
- **La agenda** va desde la hora de inicio (7 am, se cambia en Perfil)
  hasta las 11 pm y se desplaza. Al abrir, queda a la vista la hora actual.
- Cada tarea con hora es un bloque con el color suave de su área. Su alto
  es su duración. Si cabe, debajo del título dice de cuándo a cuándo:
  "9:00 – 10:30 am".
- **Bloques cortos:** ningún bloque se dibuja con menos de 30 de alto, que
  es una línea de texto. Una tarea de 15 minutos se ve igual que una de 25.
  La zona que acepta el toque mide 48 de alto aunque el dibujo sea menor.
- **Cuando dos bloques chocan** (misma hora, o tan seguidas que no caben
  una debajo de otra) se dibujan lado a lado, a media columna. En media
  columna, un título alto usa dos líneas y no muestra la hora; uno corto se
  corta con puntos.
- **Con tres o más que chocan** se dibujan las dos primeras y un botón
  "+1" a la derecha. Tocarlo abre una hoja con la hora ("1:00 pm · 3 tareas
  a esta hora") y la lista: cada tarea con su casilla, de cuándo a cuándo y
  su área. Desde ahí se marca hecha o se abre.
- Tocar un bloque abre la tarea: marcarla hecha, cambiar la hora, moverla.
- Las hechas quedan tachadas y delgadas.
- Los hábitos con hora salen como una línea delgada con su check.
- Una línea roja con un punto marca la hora actual. Pasa por detrás del
  texto de los bloques, nunca lo tapa.
- De noche, la tarjeta amarilla "Planificar mañana" aparece también en
  esta vista, sobre el campo de anotar.
- **No se arrastra nada.** No se crean tareas tocando un hueco. Para eso
  está el campo de abajo.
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
- **Crear o cambiar** se hace en una hoja que sube desde abajo: nombre,
  uno de seis colores y uno de seis íconos, "Guardar" y, en rojo,
  "Eliminar área".
  Los colores están pensados para que el texto se lea encima; por eso no
  hay color libre.
- **Máximo 6 áreas.** Es lo que cabe en la barra de Semana sin dejar de
  leerse.
- **Eliminar:** recién al tocarlo, la app dice "Tindivo tiene 12 tareas, 1
  hábito y 1 misión. Pasan a Sin área." y pide confirmar. No borra tareas.
  El aviso no está siempre a la vista.
- El orden de las áreas es el orden en que se crearon. No se reordenan.

Julio hace lo mismo en su cuenta, con sus propias áreas.

## Servicio y conector

- Función `save_area` y columnas `icon` y `position` en `areas`, como en
  `03-arquitectura.md`.
- La vista `dia` de `listar_tareas` ya devuelve hora y duración desde la
  spec 01. No hay herramientas nuevas: las áreas se cambian en la app.

## Fuera de esta spec

Arrastrar o estirar bloques, vista por horas en otros días o en Semana,
crear una tarea tocando una hora, avisar de cruces, colores libres, más de
seis áreas, reordenar áreas, áreas dentro de áreas.

## Cómo se prueba

- Prueba automática: dónde cae cada bloque según hora y duración, el alto
  mínimo, y dos tareas a la misma hora.
- Pruebas SQL: la séptima área se rechaza; eliminar un área deja tareas,
  hábitos y misiones sin área y no borra ninguna.
- Prueba en el teléfono: los cinco puntos de arriba. Y la que más importa:
  con la vista por horas abierta, ¿sigue claro en tres segundos qué hacer
  primero?

## Preguntas abiertas

1. Si después de una semana Jesús casi no abre "Por horas", ¿se deja como
   está o se quita? No se le agrega nada hasta saberlo.
