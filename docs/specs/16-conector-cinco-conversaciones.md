# Spec 16 · El conector resuelve las cinco conversaciones

**Rama:** `spec/16-conector` · **Estado:** pedida por Jesús el 31 de diciembre de 2026, como lo primero. En la nube el mismo día. Falta usarla en chats reales.

Lo pidió así: que se priorice el conector, porque Claude "tiene que responder a las preguntas o hacer".
Las preguntas son las cinco de su nota de Obsidian "Cómo trabajar con la IA". Donde esto y una spec
anterior no coincidan, manda esto.

## 1. Qué faltaba

| Conversación | Qué no podía hacer Claude | Qué se agrega |
|---|---|---|
| 1. Organiza mi Inbox | Casi todo se podía. Faltaba decirle cómo | Instrucción: tareas, ideas y reflexiones; duplicados; una acción concreta |
| 2. Planifiquemos mi semana | No distinguía trabajar de entregar | Una entrega es una tarea en su día límite, "Entregar: …"; sus pasos van antes |
| 3. ¿Qué hago ahora? | No sabía cuánto rato libre hay ni si hay un enfoque abierto | Vista `ahora`. Herramienta `enfoque` |
| 4. Preparemos mañana | Se podía | Instrucción: preguntar qué sigue vigente antes de pasarlo |
| 5. Revisemos cómo voy | No sabía qué se eligió cada día, solo cuántas se hicieron | Vista `revision` |
| Todas | No conocía las prioridades de Jesús: están en Obsidian, que un chat del teléfono puede no abrir | El **contexto** (spec 05), con `guardar_perfil`, dentro de `resumen`, `ahora` y `revision` |

Con esto vuelve la regla de paridad: `guardar_perfil`, `guardar_area` y `enfoque` hacen desde Claude lo que
la app ya hacía.

## 2. Herramientas y vistas nuevas

- **`guardar_perfil`**: nombre, contexto (hasta 4 000 letras) y antivisión. Lo que no viene se conserva.
- **`guardar_area`**: crear, cambiar o eliminar. Al eliminar, sus tareas siguen, sin área.
- **`enfoque`**: `empezar` (con una tarea o sin ella, de 5 a 180 minutos, 25 si no se dice) y `terminar`.
  Uno a la vez: empezar otro cierra el anterior y guarda su tiempo. El teléfono lo muestra al abrir la app,
  o solo, en unos 15 minutos. Pausar se queda en el teléfono.
- **Vista `ahora`**: la hora, lo pendiente de hoy en orden, lo que toca en este momento, cuántos minutos hay
  hasta la próxima tarea con hora, lo atrasado, el enfoque abierto y el contexto.
- **Vista `revision`**: por día, qué se eligió y si se hizo; qué se terminó, qué quedó atascado y el tiempo de
  enfoque. Sin `day`, esta semana; con `day`, la de ese día.
- **Vista `dia` con `finished: true`**: lo que se terminó ese día. Es el Historial de la app; desde la
  [spec 19](19-historial.md) dice también la hora.
- **Cinco pedidos listos** en el menú del conector, uno por conversación, donde el programa los muestre.

## 3. Qué se guarda de nuevo

Solo una cosa: **qué tareas se eligieron para cada día** (`day_picks`). Antes, si una elegida se pasaba a otro
día, no quedaba rastro y no se podía comparar.

- Entra al elegirla. Sale si se saca o se reemplaza antes de que el día termine: eso es cambiar el plan.
- Se queda si se pasa a otro día sin hacerla, desde el mismo día o después: se eligió y no se hizo.
- De antes de esta spec se recupera lo que todavía se sabe. Lo que se movió de día no vuelve.

## 4. Lo que no se hace, y por qué

- **Un campo "fecha de entrega".** Una tarea en el día límite dice lo mismo sin otra casilla. Si falla en el
  uso real, se agrega.
- **Leer Obsidian desde Isiteki.** Claude lo lee si ese chat tiene acceso. Si no, usa el contexto.
- **Guardar reflexiones en Isiteki.** Claude da el texto listo para pegar en Obsidian.

## 5. Cómo se prueba

- SQL: `21_connector.sql`.
- Con el cliente oficial de MCP y una clave desechable: cada herramienta y cada vista.
- Con Jesús: las cinco frases, en un chat nuevo de su teléfono.

## 6. Tiempos de carga

La misma subida a la nube lleva los tres arreglos de base de la spec 11 (sección 3), en su propia migración.
Las respuestas son idénticas.
