# Arranque: crear el repositorio y el proyecto

Mensaje para la sesión que empieza a programar Isiteki v2. Lo escribió la
sesión de diseño el 19 de diciembre de 2026, por encargo de Jesús.

**Modelo:** Jesús pidió Opus con esfuerzo alto. Se elige en la sesión.

## Lo que pidió Jesús

Sus palabras: "a la sesión remota di que vaya creando el proyecto y el
repo. que lo haga con opus high".

## Dónde está todo

- Carpeta: `/Users/jesuscastillo/Developer/isiteki-v2`, en la Mac de Jesús.
- Rama con todo el trabajo: `diseno/prototipo`. **`main` no tiene las
  specs.** No hay remoto: nada está en GitHub todavía.
- Si no corres en esa Mac, no tienes los archivos. Dilo a Jesús antes de
  seguir: alguien tiene que subirlos desde ahí.

## Lee primero

`README.md`, `AGENTS.md`, `docs/00-problema.md` a `docs/04-diseno.md`,
`docs/specs/01-servicio-mcp.md` y, en `docs/AUDITORIA.md`, la "Sexta
ronda". El diseño está en `diseno/` (32 capturas).

## Qué hacer, en orden

1. **Repositorio.** Crea un repositorio **privado** en GitHub, `isiteki-v2`,
   en la cuenta de Jesús, y sube las ramas. Pregúntale a Jesús si `main`
   pasa a ser igual a `diseno/prototipo`; hoy `main` está atrás.
2. **Proyecto de Supabase.** Entendimos que "el proyecto" es este, y que
   va en la cuenta de Jesús en vez de esperar la de Julio (la decisión 5
   de `docs/02-producto.md` decía Julio; si Jesús lo confirma, actualiza
   esa fila). **Antes de crearlo confirma con Jesús el nombre, la región y
   el costo.** No lo crees sin su sí.
3. **Estructura para la spec 01.** Carpetas para las migraciones SQL, las
   pruebas SQL y la función del conector. Nada de claves en el
   repositorio.
4. **Antes de escribir código de la spec 01,** que Codex revise solo esa
   spec (`gpt-6.3-astra`, esfuerzo alto, solo lectura). Las correcciones de
   la última auditoría no las revisó nadie.

## Límites

- **Todavía no la app Android.** La Mac no tiene Java ni el SDK de Android.
  La app empieza con la spec 03.
- No programes más allá de la spec 01 en este arranque.
- Tres pruebas pendientes antes de la spec 03: el correo con código, la
  clave del conector y la alarma en el teléfono real
  (`docs/02-producto.md`, "Tres pruebas antes del día 3").

## Cómo trabajar con Jesús

- En español, con frases cortas y palabras simples.
- Fácil de usar vale más que cantidad de funciones.
- Pidió: "ayúdame a pensar, no me dejes todo a mí". Decide con un motivo y
  cuéntaselo. Pregunta solo lo que nadie más puede saber, de a una.
- Su correo es privado: no lo pongas en archivos ni en servicios.
