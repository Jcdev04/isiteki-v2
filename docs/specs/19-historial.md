# Spec 19 · Historial de 7 días

**Estado:** pedida por Jesús el 31 de diciembre de 2026: ver lo hecho por fecha, revisarlo y corregirlo si se equivocó.
Hecha el mismo día (migración `20261231000600_done_history.sql`, app 0.8.0) y en la nube con su sí.

## Qué se ve

- **Los últimos 7 días, hoy incluido**, todos a la vista, con lo más reciente primero. Un día sin tareas hechas no sale.
- Cada tarea dice **a qué hora se marcó** y su área. Cuenta el día en que se hizo, aunque fuera de otro.
- Se entra desde **Hoy** ("Ver lo que hice en 7 días" o la tarjeta de la meta) y desde **Perfil → Historial**.

## Corregir

Tocar una tarea abre dos opciones:

| Opción | Qué pasa |
|---|---|
| No la hice: volver a pendientes | Vuelve a su día o al Inbox, y el aviso dice dónde quedó |
| Eliminar | Sale con "Deshacer". También se recupera en Perfil → Eliminadas, con su fecha y su hora |

- Volver a pendientes no tiene "Deshacer": marcarla otra vez la pondría como hecha hoy. Por eso se elige en la hoja y
  no con un toque en el círculo.
- **La racha no cambia:** premia planificar, no completar.
- Sin conexión se ve lo ya cargado. Volver a pendientes se guarda en el teléfono y se envía después; eliminar necesita
  conexión.

- Lo completado **sin conexión** toma la fecha y la hora en que se envía, no en la que se marcó. Solo se nota si el
  teléfono pasa la noche sin conexión. La regla es de antes; queda anotada.

## En la base

`day` con `finished: true` acepta `days` (1 a 31) y cada tarea trae `done_on` y `done_at`, con el reloj de la persona. Sin
`days` responde solo ese día, como antes: las apps 0.7 siguen igual. No hay tabla nueva.

## Fuera por ahora

Más de 7 días, buscar en lo hecho, y quién la marcó (la app o Claude).
