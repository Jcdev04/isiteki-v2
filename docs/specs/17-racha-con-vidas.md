# Spec 17 · Racha en grupo con vidas

**Estado:** la regla la decidió Jesús el 31 de diciembre de 2026: "que sea como TikTok, 5 vidas por mes
aproximadamente, restaurar tu racha; si no, se resetea". Faltan sus dos respuestas de la sección 5 para construirla.

Reemplaza la regla de la [spec 13](13-racha-en-grupo.md) (sección 4: falta permitida y pausa). De la 13 siguen
valiendo cómo se entra y se sale, el máximo de 5 personas, un grupo por persona y qué ve cada uno.

## 1. La regla

1. **La noche cuenta si confirman todos** antes de las 11:59 pm, como hoy. La racha sube 1.
2. **Si falta alguien, la racha se apaga.** No se pierde todavía: conserva su número, en gris.
3. **Hay 48 horas para recuperarla.** Cualquiera del grupo toca "Recuperar la racha" y se usa **una vida**.
   Vuelve con el mismo número: la noche que faltó no suma ni resta.
4. **Son 5 vidas por mes.** El día 1 vuelven a ser 5. Las que sobran no se guardan. No se compran ni se ganan.
5. **Si pasan las 48 horas o no quedan vidas, vuelve a 0.**

TikTok da las mismas 48 horas, y un número limitado de recuperaciones al mes que no publica. El 5 es de Jesús.

| Caso | Resultado |
|---|---|
| Racha de 12, falta uno el lunes, alguien la recupera el martes | Sigue en 12. Quedan 4 vidas |
| Faltan dos personas la misma noche | Es una sola noche: una vida |
| Se falla lunes y martes, y se recupera el miércoles temprano | Son dos noches: dos vidas |
| Nadie la recupera en 48 horas | 0. Las vidas no se gastan |
| Se apaga y ya no quedan vidas | 0 |
| Falla el 31 y se recupera el 1 | Usa una vida del mes nuevo |
| La racha es 0 o 1 | No se ofrece recuperar: no vale una vida |

## 2. Qué se ve

- **Racha:** el número, una fila por persona con si ya confirmó, y las vidas: "4 de 5 este mes".
- **Apagada:** el número en gris, "Se apagó. Tienes hasta el miércoles 11:59 pm" y el botón "Recuperar la racha".
  Antes de usarla pregunta: "¿Usar 1 vida? Quedan 4".
- **Nunca se dice quién falló.** "Faltó un plan", como hoy. Sí se ve quién la recuperó.
- **Desde Claude:** `ver_racha` dice si está apagada, hasta cuándo y cuántas vidas quedan. Se recupera con
  `companero_racha`, acción `recuperar`, después del sí.

## 3. Qué cambia en la base

- `duos` pasa a ser un grupo con miembros. La pareja de hoy se vuelve un grupo de 2 y **no pierde su racha**.
- Una tabla guarda cada recuperación: grupo, noche cubierta, quién y cuándo. Las vidas se cuentan de ahí: no hay
  contador ni proceso nocturno.
- La hora de cierre es la de quien creó el grupo, para que sea una sola.
- Los campos que lee la app de hoy se mantienen, para que la 0.6.0 siga funcionando.

## 4. Orden

1. Base y conector, con los casos de arriba como pruebas. 2. App: pantalla Racha y aviso de la noche.
3. Notificaciones de otra persona ("Dana ya confirmó"): después, porque piden Firebase.

## 5. Lo que decide Jesús

| # | Pregunta | Recomendación |
|---|---|---|
| 1 | ¿Las 5 vidas son del grupo o de cada persona? | Del grupo. Con 5 por persona, un grupo de 5 tendría 25 y la racha casi nunca se perdería |
| 2 | ¿Vale también para quien va solo? | Sí, la misma regla: sus propias 5 vidas |
