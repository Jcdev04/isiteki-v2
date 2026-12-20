# Arranque: crear el repositorio y el proyecto

Mensaje para la sesión que empieza a programar Isiteki v2. Lo escribió la
sesión de diseño el 19 de diciembre de 2026, por encargo de Jesús.

**Modelo:** Jesús pidió Opus con esfuerzo alto. Se elige en la sesión.

## Lo que pidió Jesús

Sus palabras: "a la sesión remota di que vaya creando el proyecto y el
repo. que lo haga con opus high".

## Lo más importante: la IA primero

Después Jesús agregó: "la AI va más que nada a controlar todo. El MCP
tiene que ser bien hecho". Y: "lo que más me interesa es el MCP".

- El conector es la pieza principal. Va primero y con más cuidado que la
  app.
- Regla nueva (decisión 32 de `docs/02-producto.md`): todo lo que hace la
  app también se puede hacer desde Claude. Por eso los hábitos y las áreas
  ganaron herramientas (specs 06 y 07).
- Qué quiere decir "bien hecho": siete reglas en `docs/03-arquitectura.md`,
  sección "La IA primero". Léelas antes de escribir la spec 01.
- Codex ya lo revisó (quinta auditoría, 19 de diciembre): **sí se puede
  empezar, con correcciones que ya están aplicadas** en la arquitectura y
  en las specs. El resumen está en `docs/AUDITORIA.md`, "Séptima ronda".
  El informe completo, en `diseno/auditorias/auditoria-codex-5.md`.
- Antes de escribir las funciones SQL lee, en `docs/03-arquitectura.md`:
  "Una cosa a la vez", "Reglas del plan" (posiciones), "Fechas", "Repetir
  no duplica ni deshace" y "Cómo se protege la identidad". Y en la spec
  01, "El contrato".

## Estado (19 de diciembre de 2026, noche)

**Hecho:**

- Repositorio **privado** en GitHub: `Jcdev04/isiteki-v2`. Antes de subir
  se revisó que no hubiera claves ni datos personales.
- Ramas arriba:
  - `diseno/prototipo`: todo el trabajo (docs, specs, diseño). Es la que
    hay que usar.
  - `docs/specs` y `main`: están atrás. **`main` no tiene las specs** y no
    se tocó.
  - `spec/01-servicio`: sale de `diseno/prototipo` y tiene un solo commit
    con la estructura de la spec 01. Son solo carpetas, sin código:
    `supabase/config.toml`, `supabase/migrations/`, `supabase/tests/`,
    `supabase/functions/mcp/`, un `supabase/README.md` y un `.gitignore`
    que bloquea los archivos `.env`.

**Sigue, en este orden:**

1. **Preguntarle a Jesús si `main` pasa a ser igual a `diseno/prototipo`.**
   No se le preguntó todavía.
2. **Proyecto de Supabase, solo con el sí de Jesús.** Falta confirmar con
   él el nombre (se propone `isiteki-v2`), la región y el costo, y que va
   en su cuenta y no en la de Julio. Dato encontrado: su cuenta de
   Supabase ya tiene **los dos proyectos gratis ocupados** (`tindivo-dev`
   y `tindivo-prod`, ambos activos). Supabase da dos proyectos gratis
   activos por persona, contando todas sus organizaciones (lo dice la
   documentación de Supabase). Entonces Isiteki es gratis solo si pausa
   uno de esos dos. Si no, va en una organización de pago, unos 25 dólares
   al mes. La arquitectura dice que no va en la organización de Tindivo.
   Con su sí, se actualiza la decisión 5 de `docs/02-producto.md`.
3. **Revisión de Codex de la spec 01: hecha** el 19 de diciembre, desde la
   Mac (ver "Lo más importante"). Lo que sigue en este punto quedó como
   lista de lo que se le pidió mirar.
   Puntos que valen la pena pedirle que mire: el límite de 3 y las
   posiciones en `plan_day`, `organize` y `complete`; cómo garantizar en
   Postgres que dos pedidos a la vez por la misma hora dejen uno solo;
   "hoy" y "mañana" con la zona horaria; qué forma tiene un rechazo; cómo
   recibe cada función la identidad de quien llama; y cómo correr las
   pruebas SQL sin Docker.

**Para clonarlo en otra computadora** (con `gh` y la sesión de la cuenta
Jcdev04):

```bash
gh repo clone Jcdev04/isiteki-v2
cd isiteki-v2
git switch diseno/prototipo
```

## Dónde está todo

- GitHub: `Jcdev04/isiteki-v2` (privado). También hay una copia en la Mac
  de Jesús: `/Users/jesuscastillo/Developer/isiteki-v2`.
- Rama con todo el trabajo: `diseno/prototipo`. **`main` no tiene las
  specs.**

## Lee primero

`README.md`, `AGENTS.md`, `docs/00-problema.md` a `docs/04-diseno.md`,
`docs/specs/01-servicio-mcp.md` y, en `docs/AUDITORIA.md`, la "Sexta
ronda". El diseño está en `diseno/` (32 capturas).

## Qué hacer, en orden

1. **Repositorio (hecho, ver "Estado").** Crea un repositorio **privado** en GitHub, `isiteki-v2`,
   en la cuenta de Jesús, y sube las ramas. Pregúntale a Jesús si `main`
   pasa a ser igual a `diseno/prototipo`; hoy `main` está atrás.
2. **Proyecto de Supabase.** Entendimos que "el proyecto" es este, y que
   va en la cuenta de Jesús en vez de esperar la de Julio (la decisión 5
   de `docs/02-producto.md` decía Julio; si Jesús lo confirma, actualiza
   esa fila). **Antes de crearlo confirma con Jesús el nombre, la región y
   el costo.** No lo crees sin su sí.
3. **Estructura para la spec 01 (hecha en `spec/01-servicio`).** Carpetas para las migraciones SQL, las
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
