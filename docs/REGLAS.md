# Reglas de trabajo

Aprobadas por Jesús el 20 de diciembre de 2026. Valen para él y para
todas las sesiones de Claude que trabajen en este repositorio.

Hoy trabajan tres:

- **La sesión de la PC** de Jesús: escribe el código.
- **La sesión de diseño**, en su Mac: escribe los documentos y el diseño,
  y revisa el código con Codex cada hora.
- **Codex**: solo lee y revisa. Nunca escribe.

## Las siete reglas

1. **`main` es lo que funciona.** Solo entra lo que pasó las pruebas y la
   revisión de Codex sin nada pendiente de "arreglar antes de usar".
   *Por qué:* si algo se rompe, siempre hay un lugar sano para volver.

2. **Se une a `main` por PR, y Jesús da el sí.** Las sesiones revisan;
   el botón de unir lo aprueba Jesús. El PR dice qué pruebas pasaron y qué
   informe de Codex lo revisó. Ninguna sesión une a `main` por su cuenta.
   *Por qué:* queda registro de qué se revisó, y nada entra sin que Jesús
   lo sepa.

3. **Una rama por spec, y cada una sale de `main`.** Nombre:
   `spec/NN-nombre`. Cuando una spec entra a `main`, la siguiente empieza
   desde ahí. Los documentos van en `diseno/prototipo`.
   *Por qué:* las ramas encadenadas hacen difícil saber qué está revisado.

4. **Cada sesión escribe en su parte.** La PC: `supabase/`, `android/`,
   `tools/`, `pruebas/`. La sesión de diseño: `docs/` y `diseno/`. Si una
   necesita cambiar lo de la otra, se lo pide con un mensaje. Si el código
   necesita apartarse de una spec, la PC lo avisa y la spec se corrige.
   *Por qué:* dos sesiones tocando el mismo archivo se pisan.

5. **Nunca se sube:** claves, contraseñas reales, archivos `.env`,
   `local.properties`, llaves de firma de la app, el correo real de Jesús
   ni sus tareas reales. Las cuentas de prueba son ficticias y solo
   existen en local.
   *Por qué:* aunque el repositorio sea privado, lo subido queda para
   siempre en el historial.

6. **Con datos reales, la base no se reinicia.** Desde que Jesús use
   Isiteki con sus tareas: las pruebas corren en otra base; antes de cada
   cambio a la base se hace una copia; y los cambios van siempre en
   archivos de migración nuevos, nunca editando los ya aplicados.
   *Por qué:* hoy la base de Docker se reinicia en cada cambio, y eso
   borraría las tareas de Jesús.

7. **`main` protegida en GitHub:** no se puede borrar, reescribir ni subir
   directo; solo entra por PR. Si el plan de GitHub no lo permite en un
   repositorio privado, queda como acuerdo.
   *Por qué:* las reglas de palabra se olvidan; la protección no.

## Revisión automática

La sesión de diseño mira cada hora si hay código nuevo en `spec/*`. Si
hay, Codex lo revisa, el informe queda en `diseno/auditorias/` y los
arreglos van a la PC. Avisa a Jesús solo si algo es grave. Funciona
mientras esa sesión esté abierta.
