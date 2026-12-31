# Arranque: dónde está todo y qué sigue

Estado al 31 de diciembre de 2026. Las secciones "Lo que pidió Jesús" y
"Quién hace qué" son del 19 y 20 de diciembre. Si algo aquí no coincide con
una spec o con el código, vale la spec o el código.

## Lo que pidió Jesús, en orden

1. "a la sesión remota di que vaya creando el proyecto y el repo. que lo
   haga con opus high".
2. "esto va a ser AI first. La AI va más que nada a controlar todo. El MCP
   tiene que ser bien hecho". "Lo que más me interesa es el MCP".
3. Sobre cuánto decide Claude solo: "Que me muestre primero".
4. "voy a necesitar que podamos lanzarlo cuanto antes sin perfeccionarlo.
   La idea es que podamos tener listo el proyecto este finde para
   organizarme".
5. "sea login con google", y la racha con cualquier usuario, por
   invitación: "no quiero que sea inherente a julio nada más".

## Dónde está todo

- GitHub: `Jcdev04/isiteki-v2`, privado.
- `main` y `diseno/prototipo`: los documentos y el diseño. Jesús aprobó
  que `main` sea igual a `diseno/prototipo`. Los documentos se siguen
  cambiando en `diseno/prototipo`; `main` se pone al día cuando él lo
  pida.
- `spec/01-servicio`: el código de la spec 01 (`supabase/`), sin los
  arreglos de la revisión de Codex.
- `spec/02-racha`: sale de la anterior. Tiene la spec 02 **y** los cuatro
  arreglos de la spec 01.
- `spec/03-app`: sale de `spec/02-racha`. La app Android. Codex la revisó
  cinco veces (informes 8 a 12). Hoy la app va en la 0.7.2 (`versionCode`
  10). El estado de cada spec está en `02-producto.md`, "Orden de
  construcción".
- `develop`: lo hecho hasta la app 0.6.0. La spec 16 y la 17 están en
  `spec/16-conector`. `main` no se
  ha unido: lo decide Jesús.
- Rama de esta revisión de documentos: `spec/16-conector`.
- PR #1 y #2: cerrados, los reemplaza el PR #3 (`develop` → `main`),
  abierto y esperando el sí de Jesús.
- Copias: en la Mac de Jesús (documentos) y en su PC (código).

Para clonarlo:

```bash
gh repo clone Jcdev04/isiteki-v2
```

## Quién hace qué

Las reglas completas están en [`REGLAS.md`](REGLAS.md), aprobadas por
Jesús el 20 de diciembre. Lo más importante: a `main` solo se entra por
PR y con el sí de Jesús.

- **Sesión de la PC:** escribe el código. No cambia `docs/`; si ve un
  error en una spec, lo avisa.
- **Sesión de diseño (Mac):** escribe los documentos, corre a Codex y
  avisa a la PC cuando una spec cambia.

## Hecho

- Repositorio privado con todas las ramas.
- **Spec 01 programada** en `spec/01-servicio`: tablas, reglas y las cinco
  herramientas del conector. Según la sesión de la PC, pasan 99 pruebas
  de la base y 19 de 19 del conector, en Docker local. La sesión de
  diseño no las corrió.
- Quinta auditoría de Codex, aplicada a los documentos
  (`docs/AUDITORIA.md`, "Séptima ronda").
- Spec 02 reescrita y **programada** en `spec/02-racha`: compañero de
  racha por invitación. Según la sesión de la PC pasan 145 pruebas de la
  base, la del conector y una con el cliente oficial de MCP, en Docker.
- Revisión de Codex del código de la spec 01
  (`diseno/auditorias/auditoria-codex-6.md`): los cuatro arreglos
  urgentes están hechos, según la PC. Nadie revisó el código de la spec
  02.

## Sigue, en este orden (al 31 de diciembre)

1. **El proyecto de Supabase en la nube existe desde el 21 de diciembre**
   (us-east-1, cuenta aparte de Tindivo). Están subidas 20 de las 21 migraciones
   (falta `20261231000500_audit_fixes.sql`, que espera el sí de Jesús)
   y el conector `mcp` está desplegado. Detalle en `supabase/README.md` y
   `pruebas/REGISTRO.md`, "En la nube".
2. **Usar la 0.7.2 unos días** y anotar lo que moleste.
3. **Unir `develop` a `main`** con un PR, con el sí de Jesús.
4. **Probar en un teléfono real.** `pruebas/REGISTRO.md` dice que la app
   se probó en emulador y tablet, y que falta el teléfono: las alarmas de
   planificar y de cada tarea. Entrar con Google espera el proyecto de
   Google (ver `android/README.md`).
5. **Racha de dos con vidas y logros** (spec 17): en la nube y en la
   app desde la 0.7.0. Hábitos (spec 18) está en pausa hasta que
   Jesús traiga su plan. El conector de la spec 16 ya está en la nube. Hábitos y misiones (specs 06 y 04) siguen congelados.

## Lee antes de programar

- `docs/03-arquitectura.md`: "Una cosa a la vez", "Reglas del plan",
  "Fechas", "Repetir no duplica ni deshace", "Cómo se protege la
  identidad" y "La IA primero" (doce reglas).
- La spec que toca, entera.

## Límites

- **Sin perfeccionar, pero sin atajos en la privacidad:** cualquiera va a
  poder tener cuenta.
- Ninguna clave en el repositorio.
- Las pruebas corren en Docker local, con personas ficticias. Nunca se
  borra una base con datos de uso diario.
- El correo de Jesús es privado: no va en archivos ni en servicios.

## Cómo trabajar con Jesús

- En español, con frases cortas y palabras simples.
- Fácil de usar vale más que cantidad de funciones.
- Pidió: "ayúdame a pensar, no me dejes todo a mí". Decide con un motivo y
  cuéntaselo. Pregunta solo lo que nadie más puede saber, de a una.
