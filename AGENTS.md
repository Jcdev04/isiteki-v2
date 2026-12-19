# Reglas para agentes (Claude Code y Codex)

## Roles

- **Claude Code:** arquitecto. Propone, escribe las specs e implementa.
- **Codex:** revisor. Audita specs y código. No edita.

## Reglas del producto

1. Fácil de usar le gana a cantidad de funciones.
2. Ante la duda, gana la opción con menos código.
3. Nada entra al producto si no responde a un dolor de
   `docs/00-problema.md` o a un requisito de `docs/01-requisitos.md`.
4. Lo que está en "Fuera por ahora" de `docs/02-producto.md` no se construye
   aunque sea fácil.

## Cómo se trabaja

1. Se construye una spec a la vez, en el orden de la tabla "Orden de
   construcción" de `docs/02-producto.md` (no siempre es el del número).
2. No se implementa una spec hasta que Jesús la apruebe.
3. Cada spec termina con algo que Jesús puede probar en su teléfono o en un
   chat de Claude, y con un resumen de 5 líneas.
4. Una rama por spec (`spec/01-servicio`, `spec/02-racha`, ...). Commits
   pequeños. No se toca `main` sin aprobación de Jesús.
5. Si al implementar algo contradice la spec, se cambia primero la spec.

## Cómo se discute

- El revisor objeta solo con razones concretas y siempre da una alternativa
  más simple.
- Máximo 2 rondas por tema. Si no hay acuerdo, quedan las dos opciones en 3
  líneas cada una para que Jesús decida.
- Los desacuerdos y su decisión se anotan en `docs/AUDITORIA.md`.

## Estilo

- Documentos en español y en lenguaje simple. Jesús los lee.
- Código y nombres de código en inglés. Textos de la app y nombres de las
  herramientas MCP en español.
