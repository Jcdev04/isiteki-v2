# Spec 12 · Avisos de la racha, mínimo de 3 y tiempo por tarea

**Estado:** hecha en la rama `fix/revision-18` y probada en local. Falta subirla a la nube y al teléfono.

Lo pidió Jesús el 30 de diciembre de 2026. Donde esto y una spec anterior no coincidan, manda esto.

## 1. Mañana necesita 3 tareas

- Antes eran 2. "Mañana descanso" sigue valiendo.
- El número vive en un solo lugar, `app.plan_min()`, y viaja a la app como `plan_min`. Con un servicio anterior, que no lo manda, la app sigue pidiendo 2.
- Lo que ya se confirmó con 2 sigue confirmado. Ninguna racha se pierde por el cambio.
- El plan también lleva como máximo 3 elegidas, así que ahora son 3 exactas. Lo demás anotado para ese día no tiene límite.
- El botón dice lo que falta: "Faltan 2 tareas", "Falta 1 tarea", "Mañana listo".
- **Compañero con la app anterior:** su botón se prende con 2 y el servicio le responde "Para mañana hacen falta 3 tareas". No pierde nada, pero conviene que los dos actualicen el mismo día.

## 2. Tres avisos suaves

| Hora de fábrica | Cuándo llega | Qué dice |
|---|---|---|
| 6:00 pm | Falta tu plan de mañana | "Te falta 1 tarea para mañana" |
| 8:00 pm | Sigue faltando | Lo mismo, con la cuenta de ese momento |
| 9:00 pm | Tú cumpliste y tu compañero no | "Ya cumpliste. Falta tu compañero." con el botón "Avisarle" |

- La alarma de las 9:30 pm no cambia. Un aviso puesto a esa hora o después no sale: ya avisa la alarma.
- Antes de avisar, la app pregunta al servicio. Sin respuesta no dice nada: un aviso equivocado es peor que ninguno.
- Si llega más de 90 minutos tarde, o ya es otro día, calla. A medianoche el que quede se va solo.
- Al confirmar mañana, el aviso desaparece.
- Ningún aviso nombra al compañero ni una tarea: casi todos los teléfonos los muestran completos en el bloqueo. El nombre se ve dentro de la app.
- "Avisarle" abre lo que la persona use para escribir, con un texto ya puesto. Isiteki no manda nada a nadie.
- En Perfil → Avisos de la racha se cambian las tres horas o se apagan todos.

## 3. La llama de Hoy

Apagada si falta tu plan, amarilla si solo falta tu compañero, encendida si está todo. El lector de pantalla lo dice con palabras.

## 4. Cuánto llevas en cada tarea

- La lista dice "llevas 45 min", sumando todos los enfoques de esa tarea. La pantalla de enfoque dice "Llevas 1 h 10 en total".
- Lo cuenta el servicio con los enfoques terminados. El que está corriendo lo suma el teléfono.
- Solo viaja el tiempo de las tareas pendientes. El compañero no lo ve.

## Fuera

Avisos enviados desde el servidor (push), hábitos, y la racha en grupo ([spec 13](13-racha-en-grupo.md)).
