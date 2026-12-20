# Arranque: dónde está todo y qué sigue

Estado al 19 de diciembre de 2026, en la noche. Lo mantiene la sesión de
diseño. Si algo aquí no coincide con una spec, vale la spec.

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
- `spec/03-app`: sale de `spec/02-racha`. La app Android, empezada el 19 de
  diciembre en la noche porque Jesús pidió seguir programando todo en
  local. Es la rama al día. Codex la revisó cinco veces (informes 8 a
  12); la última recomendó empezar a usarla con una sola cuenta. Según la
  PC: Hoy, Inbox, Para después, Un día, Racha, Perfil, cola sin
  conexión, abrir sin internet, confirmar con mala conexión y alarma de
  planificar, probadas en emulador y tablet contra Docker. Falta: horas
  sugeridas y aviso de hora ocupada en ¿Cuándo?, "Deshacer" del reemplazo,
  y probar en el teléfono de Jesús la alarma y entrar con Google.
- PR #1 (`spec/02-racha` → `main`): abierto, esperando que Jesús lo una.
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

## Sigue, en este orden

1. **Jesús une el PR #1** (conector y racha) a `main`. Después la PC abre
   el de `spec/03-app`.
2. **El proyecto de Supabase en la nube lo crea Jesús.** Dijo: "solo
   seguir con docker por ahora. luego crearé otro proyecto de supabase".
   Hasta entonces no hay prueba desde el teléfono ni desde Claude. No se
   crea nada sin él. Al crearlo: los cuatro pasos de `supabase/README.md`
   (solo Google, sin cuentas ficticias) y la regla 6 de `REGLAS.md`.
3. **La prueba real:** Jesús, desde Claude en su teléfono, dice "ya
   terminé lo del banco, mueve lo de Víctor para mañana y dime qué hago
   ahora". Y en su teléfono: la alarma y entrar con Google.
4. Lo que quedó de la app: horas sugeridas y hora ocupada en ¿Cuándo?,
   "Deshacer" del reemplazo, y lo de "otra cuenta en el mismo teléfono"
   antes de que alguien más la use (informe 12).
5. Después, la spec 04 (semana y misiones).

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
