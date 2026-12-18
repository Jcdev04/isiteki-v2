# Spec 02 · Racha con Julio

**Rama:** `spec/02-racha` · **Duración:** 1 día · **Cubre:** R2

## Objetivo

Que planificar el día deje de depender de la fuerza de voluntad. Si Jesús
no planifica, Julio pierde su racha, y al revés.

## Qué pueden hacer al terminar

1. Julio tiene su cuenta y su conector, y puede soltar y planificar igual
   que Jesús.
2. Cualquiera pregunta "¿cómo va la racha?" y Claude responde:
   "5 días. Tú ya cumpliste mañana. Julio todavía no."
3. Si los dos confirmaron su día a tiempo, la racha sube a 6.
4. Si uno no confirmó a tiempo, la racha vuelve a 0 para los dos.
5. Julio no puede ver ninguna tarea de Jesús, ni Jesús las de Julio.

## La regla, exacta

- Un día **D** está cumplido por una persona si confirmó su plan de D
  (`plan_day`, mínimo 2 tareas) **antes de las 10:00 am de D**, hora de
  Lima. Vale confirmarlo la noche anterior o esa mañana.
- La racha es la cantidad de días seguidos, hacia atrás desde el último día
  ya cerrado, en que **los dos** cumplieron.
- Cambiar el plan después de confirmarlo no quita el cumplimiento.
- Completar o no las tareas no afecta la racha. La racha premia planificar.
- No hay escudos, ni recuperar días, ni pausas.

"Mañana descanso" (decisión 3 de `02-producto.md`): si Jesús la aprueba, es
una confirmación sin tareas que cuenta igual. Si no, no existe.

## Alcance

- Tabla `duos`: une a dos personas. Solo existe una pareja.
- Función `streak()`: devuelve días de racha, si cada uno ya cumplió hoy y
  si cada uno ya cumplió mañana. No devuelve tareas.
- La racha se **calcula** leyendo `day_plans`. No hay un contador guardado
  ni un proceso nocturno que lo actualice: menos código y nada que se
  desincronice.
- Herramienta `ver_racha`. `listar_tareas` con vista `resumen` también la
  incluye.
- Si `plan_day` completa la pareja, la respuesta lo dice ("con esto los dos
  cumplieron: 6 días juntos") para que Claude lo celebre.
- Cuenta, áreas y clave de Julio.

## Mientras no hay app

La alarma de planificar llega en la spec 03. Hasta entonces Jesús y Julio
ponen una alarma normal en el reloj del teléfono, 9:30 pm, con el nombre
"Planifica mañana". Es temporal y se dice aquí para no fingir que la racha
sola alcanza.

## Fuera de esta spec

Ver la racha en la app (spec 03), avisar al otro cuando uno cumple,
historial, más de una pareja.

## Cómo se prueba

- Pruebas SQL con fechas fijas: los dos cumplen, uno falla, uno confirma a
  las 10:01, cambio de día a medianoche de Lima, pareja recién creada.
- Prueba de privacidad: con la clave de Julio, ninguna herramienta devuelve
  una tarea de Jesús.
- Prueba final: Jesús y Julio planifican una noche y ven "1 día".

## Preguntas abiertas

1. Hora límite: ¿10:00 am está bien? (decisión 2 de `02-producto.md`)
2. ¿Días de descanso? (decisión 3)
3. ¿Qué áreas quiere Julio? Si no dice, empieza con las mismas cuatro y las
   cambia después desde Claude.
