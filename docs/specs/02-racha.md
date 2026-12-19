# Spec 02 · Racha con Julio

**Rama:** `spec/02-racha` · **Día 2** · **Cubre:** R2

## Objetivo

Que planificar el día deje de depender de la fuerza de voluntad. Si Jesús
no planifica, Julio pierde su racha, y al revés.

## Qué pueden hacer al terminar

1. Julio tiene su cuenta y su conector, y puede soltar y planificar igual
   que Jesús.
2. Cualquiera pregunta "¿cómo va la racha?" y Claude responde:
   "5 días. Tú ya cumpliste mañana. Julio todavía no."
3. Cuando el segundo confirma, la racha sube en ese momento.
4. Si uno no confirmó a tiempo, la racha vuelve a 0 para los dos.
5. Ninguno puede ver, cambiar ni borrar tareas del otro.

## La regla, exacta

- Una persona **cumple el día D** si confirma su plan de D **antes de la
  medianoche en que empieza D**, hora de Lima. Es decir, hasta las 11:59 pm
  de la noche anterior. (Decidido por Jesús el 2026-12-19.)
- Planificar D en la mañana de D se puede, para ordenar el día, pero no
  cuenta para la racha.
- Confirmar es `plan_day` con mínimo 2 tareas distintas y pendientes, o
  "descanso" si Jesús aprueba la decisión 3.
- Se guarda **solo la primera confirmación válida** de cada persona para
  cada día. Lo que pase después no la quita.
- Un día queda **resuelto** cuando los dos cumplieron, o cuando llega la
  medianoche. Si los dos cumplieron, cuenta desde ese instante.
- La racha es la cantidad de días resueltos seguidos en que los dos
  cumplieron, contando hacia atrás. Un día todavía sin resolver no la rompe.
- Completar o no las tareas no afecta la racha. La racha premia planificar.
- **Los hábitos y las horas no cuentan.** Un hábito no sirve como una de
  las 2 tareas, y marcarlos o no marcarlos no cambia la racha.
- No hay escudos, ni recuperar días, ni pausas.

### Casos

| Caso | Resultado |
|---|---|
| Los dos confirman mañana a las 9:30 pm | Cuenta en ese instante |
| Uno confirma a las 11:59:59 pm | Cuenta |
| Uno confirma a las 12:00:00 am | No cuenta |
| A las 10 pm todavía falta Julio | Se muestra la racha anterior hasta la medianoche |
| Confirma a las 9 pm y cambia el plan a las 11 am del día siguiente | Conserva su confirmación |
| Confirma dos veces la misma tarea | Se rechaza |
| Incluye tareas ya hechas | Se rechaza |
| Borra todas sus tareas después de confirmar | Conserva la racha; no aparece "Listo por hoy" |
| La pareja se crea hoy | Los días anteriores no cuentan |
| Confirma pasada la medianoche o en la mañana | El día se organiza igual, pero ya no cuenta |

Se acepta que alguien repita las mismas dos tareas varios días: la racha
mide planificar, no ejecutar. Vigilar la ejecución complicaría todo.

## Alcance

- Tabla `duos`: une a dos personas y guarda desde qué día. Una sola pareja.
- Función `streak()`: días de racha, si cada uno cumplió hoy y mañana con
  su hora de confirmación, y las últimas siete fechas con la hora de cada
  uno o "reiniciada". Nunca devuelve tareas ni dice quién falló.
- **Qué fecha es cada fila:** el día que se planificó, no la noche en que
  se confirmó. "Mié 23 · Tú 9:42 pm" quiere decir que el plan del miércoles
  23 se confirmó el martes a las 9:42 pm.
- La racha se **calcula** leyendo `day_plans`. No hay contador guardado ni
  proceso nocturno.
- Herramienta `ver_racha`. La vista `resumen` también la incluye.
- Si `plan_day` completa la pareja, la respuesta lo dice, para que Claude
  lo celebre.
- Cuenta, clave y áreas de Julio, cargadas a mano.

## Fuera de esta spec

Ver la racha en la app (spec 03), aviso push cuando el otro cumple,
historial de más de siete días, mejor racha, más de una pareja, cambiar de
compañero desde la app. Julio cambia sus áreas en la app (spec 07).

## Cómo se prueba

- Pruebas SQL con fechas fijas: cada fila de la tabla de casos, y el cambio
  de día a medianoche de Lima.
- Privacidad: con la clave de Julio, ninguna herramienta lee, cambia ni
  borra una tarea de Jesús, y al revés.
- Prueba final: Jesús y Julio confirman una noche y los dos ven "1 día".

## Preguntas abiertas

1. Decisión 3 de `02-producto.md`: días de descanso.
2. ¿Qué áreas quiere Julio? Si no dice, empieza con las mismas cuatro.
3. ¿Julio acepta probar la regla siete días?
