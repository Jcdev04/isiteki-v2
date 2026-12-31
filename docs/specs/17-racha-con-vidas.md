# Spec 17 · Racha en grupo con vidas

**Estado:** la regla la decidió Jesús el 31 de diciembre de 2026, en dos mensajes. Faltan las respuestas de la
sección 4 para construirla.

Reemplaza la regla de la [spec 13](13-racha-en-grupo.md) (sección 4: falta permitida y pausa). De la 13 siguen
valiendo cómo se entra y se sale, un grupo por persona y qué ve cada uno.

## 1. La regla, decidida por Jesús

1. **La racha es entre 2 personas como mínimo.**
2. **La noche cuenta si confirman todos** antes de las 11:59 pm, como hoy. La racha sube 1.
3. **El grupo tiene 5 vidas por mes.** Son del grupo, no de cada persona.
4. **Si alguien no cumple, se quita una vida sola.** Nadie toca nada: de 5 quedan 4, después 3, después 2...
5. **Cuando se acaban las vidas, la racha se pierde** y vuelve a 0.

Se parece a TikTok en que fallar un día no la mata y en que hay un límite por mes. Se diferencia en que no hay
botón de recuperar ni plazo de 48 horas: la vida se usa sola. Es más simple y nadie la pierde por olvidar un botón.

## 2. Qué se ve

- **Racha:** el número, una fila por persona con si ya confirmó, y las vidas: "4 de 5 este mes".
- **La mañana después de una falta:** "Faltó un plan. Quedan 3 vidas."
- **Con la última vida:** se avisa antes de la noche: "Es la última vida. Confirmen hoy."
- **Nunca se dice quién falló,** como hoy.
- **Desde Claude:** `ver_racha` dice cuántas vidas quedan.

## 3. Qué cambia en la base

- `duos` pasa a ser un grupo con miembros. La pareja de hoy se vuelve un grupo de 2 y **no pierde su racha**.
- Las vidas se calculan de las noches ya guardadas. No hay contador ni proceso nocturno que pueda fallar.
- La hora de cierre es la de quien creó el grupo, para que sea una sola.
- Los campos que lee la app 0.6.0 se mantienen, para que siga funcionando.

## 4. Lo que falta definir

| # | Pregunta | Propuesta |
|---|---|---|
| 1 | ¿Qué falta la mata, la quinta o la sexta? | La quinta: al quedar en 0 vidas, se pierde |
| 2 | Si dos personas fallan la misma noche, ¿una vida o dos? | Una: se cuenta la noche, no la persona |
| 3 | La noche que se salvó con una vida, ¿suma? | No suma ni resta: el número se queda igual |
| 4 | ¿Cuántas personas como máximo? | 5 |
| 5 | Quien no tiene grupo, ¿qué ve? | Sus días seguidos, sin vidas, y la invitación a sumar a alguien |

Las vidas vuelven a 5 el día 1 y las que sobran no se guardan. Si la racha se pierde a mitad de mes, la nueva
empieza con 5.

## 5. Orden

1. Base y conector, con cada caso como prueba. 2. App: pantalla Racha y aviso de la noche.
3. Notificaciones de otra persona ("Dana ya confirmó"): después, porque piden Firebase.
