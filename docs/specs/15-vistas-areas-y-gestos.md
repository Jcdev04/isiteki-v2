# Spec 15 · Vistas de Hoy, áreas y gestos

**Estado:** en la app 0.6.0 (31 de diciembre de 2026). Falta la base de la nube: ver "Qué falta".

Lo pidió Jesús el 30 y 31 de diciembre de 2026. Donde esto y una spec anterior no coincidan, manda esto.

## 1. Tres formas de ver Hoy

- Un solo ícono arriba, junto a la llama. Muestra la vista elegida; al tocarlo sale un menú con **Prioridad**, **Hora** y **Calendario**. Jesús descartó los tres botones: abrumaban.
- Se recuerda en cada aparato. Sin nada pendiente hoy, el ícono no sale.
- **Prioridad** es la de siempre. **Hora** pone primero lo que tiene hora, y después lo demás por prioridad.
- El orden es solo para mirar: el plan de mañana y Claude siguen por prioridad.

## 2. El calendario

- Lo que no tiene hora va arriba, en "Sin hora", con todo lo que hace una fila de la lista. Con más de 3 empieza plegado.
- Lo de días anteriores va aparte y plegado.
- Se dibuja desde lo primero que falta, o desde ahora, hasta las 11 pm (o las 12 am).
- Las horas vacías son bajitas, para ver casi todo el día de una vez.
- Las que se cruzan van lado a lado. Si solo se tocan, cada una usa todo el ancho.
- Tocar edita, el círculo completa y mantener presionado abre las acciones. No se arrastra.
- Las hechas no se dibujan. Una copia de otro día no muestra "ahora".

## 3. Gestos

| Gesto | Qué hace |
|---|---|
| Tocar la tarea | Editarla |
| Tres puntos, o mantener presionado | Las acciones |
| Deslizar a la izquierda | Eliminar, con "Deshacer" |
| Deslizar a la derecha | Enfocarme: pregunta cuánto tiempo |

Hay que llegar al 40 % del ancho. Un roce al bajar la lista no hace nada.

## 4. Áreas

- **Perfil → Áreas**, un solo lugar. Nombre, color e ícono; 6 como máximo.
- Eliminar un área no borra ninguna tarea: quedan sin área, y antes se dice cuántas son.
- Una tarea anotada sin conexión con un área que ya no existe se guarda sin ella.
- La regla está en el servicio, `save_area`. Claude todavía no puede cambiar áreas.

## 5. Rojo

Una sola cosa en rojo por tarea: la **hora**, cuando su rato de hoy ya terminó; o la **fecha**, si es de un día anterior.

## 6. Horas sugeridas

"Ahora", las próximas libres y una más tarde. Nunca una hora que ya pasó.

## 7. La alarma de planificar suena una sola vez

Volvía sola cada 30 minutos hasta las 11:30 pm, y a Jesús le llegó "de la nada". Ahora suena una vez, a su hora, y solo si mañana no está confirmado. Vuelve a los 30 minutos únicamente si se toca "Recordarme en 30 minutos".

## Qué falta

- Pasar a la nube `20261230000300_every_crossing` y `20261231000100_save_area`, con copia antes y el sí de Jesús. Sin eso, la app funciona, pero guardar un área dice "Todavía no se puede: falta actualizar el servicio".
- Que Claude pueda cambiar áreas desde el conector.
