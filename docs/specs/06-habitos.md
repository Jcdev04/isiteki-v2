# Spec 06 · Hábitos

**Rama:** `spec/06-habitos` · **Día 6** · **Cubre:** R14

## Objetivo

Que lo que Jesús quiere repetir aparezca solo en su día, sin volver a
anotarlo, y que marcarlo sea un toque. Sin convertirlo en otra lista que
administrar.

**Un hábito es una tarea programada que se repite** (así lo definió
Jesús). Cada día que toca se comporta como una tarea de ese día: tiene su
hora, ocupa su rato y se puede acomodar. Lo único que no hace es entrar en
el plan de 3.

## Qué puede hacer Jesús al terminar

1. En la pestaña Hábitos toca "Nuevo", escribe "Leer 20 minutos", deja
   "Todos los días" y guarda. Son tres toques y un texto.
2. Al día siguiente abre Hoy y ve una fila "Hábitos · 0 de 4 hoy" con un
   círculo por hábito. Toca uno y queda marcado.
3. En Hábitos ve la semana de cada uno: qué días lo hizo y cuáles no.
4. Toca un hábito, cambia "Todos los días" por "Lun a vie" y guarda.
5. Deja de repetir uno. Desaparece de Hoy, pero lo que ya marcó queda.
6. Le pregunta a Claude "¿qué me falta hoy?" y Claude menciona también los
   hábitos que no marcó.
7. Hoy tiene una reunión a las 4:00 pm. En Hoy por horas toca "Caminar 20
   minutos", elige "Cambiar la hora, solo hoy" y lo pasa a las 6:00 pm.
   Mañana vuelve a aparecer a las 4:00.
8. Otro día está enfermo: toca el hábito y elige "Hoy no". Desaparece de
   hoy sin quedar como pendiente.

## Qué es un hábito

Tiene un título, los días en que se repite y, opcionales, una hora con su
duración, un área y un ícono.

- **Se repite:** "Todos los días", "Lun a vie" o "Elegir días". Los siete
  círculos de los días solo aparecen con "Elegir días".
- **Hora:** opcional. Sirve para ordenar la fila de Hoy y para dibujarlo en
  la vista por horas. No suena.
- **Duración:** aparece al poner hora, igual que en una tarea: 30 min
  (viene marcada), 1 hora u otra, de media hora en media hora.
- **Con hora, ocupa su rato.** Una cosa a la vez: los días que toca, ahí
  no entra una tarea ni otro hábito. Un hábito sin hora no ocupa nada. Uno
  ya marcado o saltado hoy deja libre su rato de hoy.
- **Ícono:** opcional, entre seis. Si no se elige, usa el de su área.
  Hace falta porque tres hábitos de Personal con el mismo corazón no se
  distinguirían en la fila de Hoy.
- **Máximo 6 activos.** Con seis, "Nuevo" dice "Ya tienes 6. Deja de
  repetir uno para agregar otro."

## Las reglas

- **No entra en el plan de 3.** No ocupa lugar en el plan, no sirve para
  confirmar el día, no cuenta para la racha con Julio, no cambia "Listo
  por hoy" y no entra en las tareas hechas de Semana. El plan es lo que
  Jesús elige cada noche; un hábito no se elige, viene solo.
- **El de hoy se acomoda.** Tocar un hábito en Hoy por horas abre una hoja
  con su nombre, "Hábito · hoy de 4:00 a 4:30 pm" y cuatro filas:
  - **Hecho.**
  - **Cambiar la hora, solo hoy.** Abre la parte de la hora de ¿Cuándo?.
    Vale la misma regla: si la hora está ocupada, avisa y pide otra.
  - **Hoy no.** Lo quita de hoy. En su semana ese día queda como "no
    tocaba", con una raya: saltarlo a propósito no es fallar.
  - **Cambiar el hábito.** Abre el formulario; eso sí vale para siempre.
- Lo que se acomoda hoy no toca mañana. No se puede pasar a otro día:
  mañana tiene el suyo.
- **Solo se marca el día de hoy.** No se marca ayer ni mañana.
- **No se acumula.** Si ayer no lo hice, hoy aparece una vez, igual que
  siempre. El día no hecho queda en gris en su semana. Sin rojo, sin la
  palabra "falló" y sin racha propia.
- Se puede desmarcar tocando otra vez.
- Cambiar un hábito vale desde hoy. Los días anteriores no se tocan.
- **Al guardar un hábito con hora,** si ese rato ya lo ocupa otro hábito
  (en algún día que compartan) o una tarea pendiente de hoy en adelante,
  la app lo dice igual que con las tareas —'A las 9:00 am ya tienes
  "Preparar la demo" el jueves 24, hasta las 10:00 am.'— y pide otra hora.
  No mueve nada sola.
- "Dejar de repetir" lo saca de Hoy y de la lista, y conserva sus marcas.
  No hay papelera ni lista de archivados por ahora.

## Dónde se ve

| Lugar | Cómo |
|---|---|
| Hoy, en lista | Una sola fila: "Hábitos · 2 de 4 hoy" y un círculo por hábito con su ícono. Hecho: **el ícono se queda** y aparece un check pequeño en la esquina, para saber cuál se marcó. Cada círculo es un botón |
| Hoy, por horas | Los que tienen hora, como un bloque igual al de una tarea, con el ícono de repetir delante del nombre. Hecho: tachado y gris, como una tarea hecha. Los que no tienen hora no aparecen ahí |
| Pestaña Hábitos | La lista completa |

En la pantalla de planificar un día no aparecen.

Si hoy no toca ningún hábito, la fila de Hoy no aparece.

## Pestaña Hábitos

```
 Hábitos                       [ + Nuevo ]
 Hoy: 2 de 4

 ┌──────────────────────────────────────┐
 │ (gota) Tomar agua al despertar   (✓) │
 │        Todos los días · 7:00 am      │
 │        Lu  Ma  Mi  Ju  Vi  Sá  Do    │
 └──────────────────────────────────────┘
 ┌──────────────────────────────────────┐
 │ (pasos) Caminar 20 minutos       ( ) │
 │        Todos los días · 4:00 pm      │
 │        Lu  Ma  Mi  Ju  Vi  Sá  Do    │
 └──────────────────────────────────────┘
```

- El círculo de la derecha marca el hábito hoy.
- Los siete días de la semana: lleno si se hizo, gris si tocaba y no se
  hizo, con borde si es hoy, solo la letra si todavía no llega, y una raya
  si ese día no toca.
- Tocar el nombre abre el formulario con sus datos.
- Abajo, una sola frase: "Se repiten solos. No cuentan para tu plan ni tu
  racha."
- Sin hábitos: "Todavía no tienes hábitos" y el botón "Nuevo".

## Formulario (nuevo y cambiar)

Un solo formulario para las dos cosas: **¿Qué quieres repetir?** (texto),
**Se repite**, **Hora** ("Sin hora", una sugerida u "Otra hora"),
**Duración** (solo si hay hora), **Área** e **Ícono**. Solo el texto es obligatorio: Hora, Área e Ícono
dicen "Opcional" al lado, y entre las áreas está "Sin área". Al abrir
viene con "Todos los días" y "Sin hora". Botón "Guardar
hábito". Al cambiar uno existente aparece abajo
"Dejar de repetir".

## Servicio y conector

- Tablas `habits` y `habit_checks` y funciones `save_habit`, `check_habit`,
  `adjust_habit_today` y `habits`, como en `03-arquitectura.md`.
- `summary()` y la vista `resumen` de `listar_tareas` incluyen los hábitos
  de hoy y si están marcados. **No hay herramientas nuevas en el
  conector:** Claude los lee; se crean y se marcan en la app.
- Instrucción para Claude: no proponer hábitos como tareas del plan ni
  contarlos como tareas hechas.

## Fuera de esta spec

Crear o marcar hábitos desde Claude, alarma de un hábito, racha de cada
hábito, estadísticas, marcar días pasados, metas ("3 veces por semana"),
cantidades ("8 vasos"), pausar por vacaciones, lista de hábitos dejados.

## Cómo se prueba

- Pruebas SQL: un hábito solo aparece los días que toca; el séptimo activo
  se rechaza; marcar dos veces no duplica; no se marca otro día que hoy;
  dejar de repetir conserva las marcas; mover la hora hoy no cambia la de
  mañana; saltarlo hoy libera su rato y no lo deja como no hecho; `plan_day`, `streak` y el conteo de
  `week` no cambian con hábitos; Julio no ve los hábitos de Jesús.
- Prueba en el teléfono: los ocho puntos de arriba, y comprobar que la
  racha y "Listo por hoy" no cambian al marcar hábitos.

## Preguntas abiertas

1. Tras la primera semana: ¿Hábitos sigue como pestaña o se entra desde
   Hoy? (Codex y Claude no coincidieron; Jesús la dejó "por ahora".)
2. ¿Hace falta que un hábito con hora suene? Se decide después de usarlos.
