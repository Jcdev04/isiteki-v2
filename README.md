# Isiteki v2

Tareas para una persona que tiene muchas cosas en la cabeza y no sabe por
cuál empezar. Se hace de cero: la versión anterior
(`~/Developer/isiteki-android`) creció demasiado y no se usaba.

**Regla por encima de todo: fácil de usar le gana a cantidad de funciones.**

## Qué leer y en qué orden

| # | Archivo | Qué responde |
|---|---|---|
| 0 | [docs/00-problema.md](docs/00-problema.md) | Qué le duele a Jesús, en sus palabras |
| 1 | [docs/01-requisitos.md](docs/01-requisitos.md) | Qué necesita, sin soluciones |
| 2 | [docs/02-producto.md](docs/02-producto.md) | Qué es el producto y qué queda fuera |
| 3 | [docs/03-arquitectura.md](docs/03-arquitectura.md) | Piezas técnicas y datos |
| 4 | [docs/04-diseno.md](docs/04-diseno.md) | Cómo se ve: el estilo "Tarjetas suaves", colores, letra, íconos y piezas |
| 5 | [docs/specs/](docs/specs/) | Siete specs, una por etapa. El orden de construcción está en `02-producto.md` |
| 6 | [docs/AUDITORIA.md](docs/AUDITORIA.md) | Revisiones de Codex y de Claude, y qué se cambió |
| 7 | [diseno/](diseno/README.md) | Las pantallas dibujadas, sus capturas y las auditorías de diseño |
| 8 | [docs/REGLAS.md](docs/REGLAS.md) | Las siete reglas de trabajo: ramas, `main`, PR, qué nunca se sube |

## Estado

Solo hay documentos. No hay código de la app todavía: se empieza cuando
Jesús apruebe las specs.

El diseño está en [`diseno/`](diseno/README.md): 32 pantallas en el estilo
que eligió Jesús, "Tarjetas suaves", dibujadas en un lienzo de Claude
Design. Eligió el estilo y aprobó las pantallas (2026-12-19).

En [`prototipo/`](prototipo/README.md) queda el primer prototipo en HTML,
en blanco y negro. **Jesús lo descartó;** se conserva solo como historial.
