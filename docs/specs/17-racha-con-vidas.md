# Spec 17 · Racha de dos, con vidas y logros

**Estado:** decidida por Jesús el 31 de diciembre de 2026. Hecha y probada en local el mismo día (migración
`20261231000400_streak_lives.sql`, app 0.7.0). Falta subirla a la nube con su sí.

Cambia la regla de la [spec 02](02-racha.md): una falta ya no reinicia. Lo demás de la 02 sigue igual. La racha en
grupo de la [spec 13](13-racha-en-grupo.md) queda para después: por ahora es **solo entre dos**.

## 1. La regla

1. **La racha es entre dos personas.** La de Jesús y Julio sigue y no pierde su número.
2. **La noche cuenta si confirman los dos** antes de las 11:59 pm. La racha sube 1.
3. **La pareja tiene 5 vidas por mes.** Son de los dos, no de cada uno.
4. **Si falta un plan se usa una vida, sola.** Nadie toca nada y el número se queda igual. Si faltan los dos la misma
   noche, también es una.
5. **A la quinta falta la racha vuelve a 0.** La siguiente empieza con 5 vidas.
6. **El día 1 vuelven a ser 5.** Las que sobran no se guardan. La vida es del mes de la noche: la del 31 es de ese mes.
7. **Con la racha en 0 no se gastan vidas:** no hay nada que salvar.
8. **Las noches de antes de la regla** no quitan vidas ni cambian el número (`duos.lives_from`).

Se diferencia de TikTok en que no hay botón de recuperar ni 48 horas: la vida se usa sola.

**Quien no tiene compañero** ve sus días seguidos, sin vidas, y el botón de invitar.

## 2. Logros

Pequeños: **3, 7, 14, 30, 60, 100, 200 y 365 días**. Se ganan con la mejor racha de la pareja y **no se pierden** si la
racha vuelve a 0. Con otra persona se empieza de nuevo.

## 3. Qué se ve

- **Racha:** el número, cinco corazones con "4 de 5 vidas este mes" y, a la mañana siguiente, "Anoche faltó un plan y se
  usó una vida. La racha sigue." Debajo, el próximo logro, los ya ganados y la mejor racha.
- **Aviso de la noche:** con la última vida, agrega "Es la última vida."
- **Al confirmar el segundo:** "¡Los dos cumplieron! Racha: 7 días. ¡Logro nuevo: 7 días juntos!"
- **Desde Claude:** `ver_racha` trae vidas, logros y cuánto falta para el próximo.
- **Nunca se dice quién falló.**

## 4. En la base

Todo se calcula de las noches ya guardadas (`app.streak_run`). No hay contador ni proceso nocturno. Los campos que lee
la app 0.6.0 siguen iguales: Julio puede actualizar después.

## 5. Después: la red social (idea de Jesús, sin construir)

Jesús quiere que más adelante sea una red social donde la gente vea logros y si está mejorando, porque la validación
social ayuda. Antes de diseñarla hay que decidir:

- **Qué se muestra.** Hoy nadie ve las tareas de otro. Propuesta: solo rachas y logros, y solo si la persona lo elige.
- **La entrada con Google.** Hoy cada cuenta se crea a mano.
- **La señal para empezar.** Propuesta: que Jesús y Julio usen la racha 30 días.
