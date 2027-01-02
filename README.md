# Isiteki v2

Tareas para una persona que tiene muchas cosas en la cabeza y no sabe por
cuál empezar. Se hace de cero: la versión anterior
(`~/Developer/isiteki-android`) creció demasiado y no se usaba.

**Regla por encima de todo: fácil de usar le gana a cantidad de funciones.**

## Qué leer y en qué orden

| # | Archivo | Qué responde |
|---|---|---|
| – | [docs/PROPOSITO.md](docs/PROPOSITO.md) | Para qué existe, para quién y con qué filosofía. Borrador, con las respuestas de Jesús |
| 0 | [docs/00-problema.md](docs/00-problema.md) | Qué le duele a Jesús, en sus palabras |
| 1 | [docs/01-requisitos.md](docs/01-requisitos.md) | Qué necesita, sin soluciones |
| 2 | [docs/02-producto.md](docs/02-producto.md) | Qué es el producto y qué queda fuera |
| 3 | [docs/03-arquitectura.md](docs/03-arquitectura.md) | Piezas técnicas y datos |
| 4 | [docs/04-diseno.md](docs/04-diseno.md) | Cómo se ve: el estilo "Tarjetas suaves", colores, letra, íconos y piezas |
| 5 | [docs/specs/](docs/specs/) | Veinte specs (de la 01 a la 20), una por etapa o cambio. El orden de construcción y el estado de cada una están en `02-producto.md` |
| 6 | [docs/AUDITORIA.md](docs/AUDITORIA.md) | Revisiones de Codex y de Claude, y qué se cambió |
| 7 | [diseno/](diseno/README.md) | Las pantallas dibujadas, sus capturas y las auditorías de diseño |
| 8 | [docs/REGLAS.md](docs/REGLAS.md) | Las siete reglas de trabajo: ramas, `main`, PR, qué nunca se sube |

## Estado

**1 de enero de 2027: la app va en la 0.10.0** (Android, en `android/`) y el
servicio está en `supabase/`. `develop` y `main` llevan lo mismo desde ese día (PR #3, con el sí de Jesús).

- Para entender el producto rápido: [docs/QUE-ES-ISITEKI.md](docs/QUE-ES-ISITEKI.md).
- Lo último que se hizo: [spec 21](docs/specs/21-pantallas-con-caracter.md): cada pantalla con su color y su dibujo, Hoy más liviano y anotar viendo lo escrito.
- Qué se probó y qué no: [pruebas/REGISTRO.md](pruebas/REGISTRO.md).

**Lo que sigue, en orden:**

1. Conector: las cinco conversaciones ([spec 16](docs/specs/16-conector-cinco-conversaciones.md)). En la
   nube desde el 31 de diciembre; falta usarlas en chats reales.
2. Usar la 0.10.0 unos días y anotar lo que moleste. Después, las categorías ([spec 22](docs/specs/22-categorias.md)).
3. Trabajar el plan que Jesús está armando. De ahí salen los hábitos ([spec 18](docs/specs/18-habitos-minimos.md), en pausa). La versión web, después.
4. Red social: idea de Jesús para después, anotada en la [spec 17](docs/specs/17-racha-con-vidas.md). Sin construir.
5. Música, al final.

El diseño está en [`diseno/`](diseno/README.md): 32 pantallas en el estilo
que eligió Jesús, "Tarjetas suaves", dibujadas en un lienzo de Claude
Design. Eligió el estilo y aprobó las pantallas (2026-12-19).

En [`prototipo/`](prototipo/README.md) queda el primer prototipo en HTML,
en blanco y negro. **Jesús lo descartó;** se conserva solo como historial.
