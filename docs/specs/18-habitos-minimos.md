# Spec 18 · Hábitos, la versión pequeña

**Estado:** en pausa. Es una propuesta del 31 de diciembre de 2026; ese día Jesús dijo que los hábitos se definen después,
cuando traiga su plan.

Jesús pidió hábitos ese día para cumplir sus metas del año. La [spec 06](06-habitos.md) es de antes, pide mucho más y ya no
coincide con la app. Esta la reemplaza. Se escribió con las recomendaciones de Fable.

## 1. Qué puede hacer

1. Decirle a Claude "quiero leer 20 minutos de lunes a viernes", o crearlo en Perfil → Hábitos.
2. Ver en Hoy una fila con un círculo por hábito que toca ese día, y marcarlo con un toque.
3. Ver "5 de 7 esta semana" en cada uno.
4. Preguntar a Claude "Revisemos cómo voy" y que cuente también los hábitos.

## 2. Reglas

- Un hábito es un texto y sus días: todos, lunes a viernes, o elegidos. Hora y área son opcionales.
- **Máximo 5 activos.** Pocos, para cumplirlos.
- **No cuentan para la meta de 3 ni para la racha con Julio.** Si contaran, la racha se ganaría sola.
- Solo se marca hoy. Lo de ayer no se acumula, no sale en rojo ni dice "fallaste".
- "Hoy no" lo salta sin contarlo como perdido.
- **Sonar es opcional** y viene apagado. Con hora y sonido usa la misma alarma que una tarea.
- Dejar de repetir uno conserva lo ya marcado.

## 3. Metas del año

No hay pantalla de metas. Viven en el contexto que Claude ya lee (`guardar_perfil`). Cada hábito lleva su área, y en la
revisión Claude compara metas, tareas y hábitos.

## 4. Qué cambia

- **Base:** `habits` y `habit_checks`; guardar un hábito y marcar su día; los de hoy viajan en `home`.
- **Conector:** `guardar_habito` y `marcar_habito`, y los hábitos en las vistas `resumen` y `revision`.
- **App:** la fila en Hoy y la lista en Perfil. Sin pestaña nueva.

## 5. Fuera

Pestaña propia, íconos por hábito, mover la hora de un solo día, cruces con tareas, cantidades ("8 vasos"), racha por
hábito, marcar días pasados y ver los hábitos de otra persona.

## 6. Después: la versión web (PWA)

Va después de los hábitos. Trae entrar, anotar, Hoy, planificar mañana y Racha. Una web **no puede** poner una alarma a
pantalla completa ni sonar como la app, que es justo lo que a Jesús le funciona: sirve para la computadora y para quien
no tiene Android, no para reemplazar la app. La [spec 10](10-web-mac.md) se ajusta cuando toque. Antes hace falta entrar
con Google.
