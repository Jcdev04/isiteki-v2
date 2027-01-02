# Spec 23 · Hábitos

**Estado:** en construcción, 2 de enero de 2027. Pedida por Jesús ese día, con sus pantallas y su documento. Reemplaza a las
specs 06 y 18. No mueve nada de lo que ya existe: ni la meta de 3, ni la racha, ni Semana, ni las alarmas de tareas.

## Qué puede hacer

1. Ver sus hábitos de hoy al final de Hoy, y marcarlos en dos toques: **completo** o **una parte**. También sin conexión.
2. Ver en la pestaña **Hábitos** cómo va hoy, su constancia de 7 o 30 días, y cualquier fecha anterior.
3. Crear, cambiar, archivar y recuperar hábitos en **Mis hábitos**.
4. Poner a cada uno un aviso suave o una alarma. Viene sin aviso.
5. Pedirle a Claude que los cree, los marque o le diga cómo va.

## Lo que se decidió (con Codex y Fable)

| Tema | Decisión | Por qué |
|---|---|---|
| **Puntos** | No van | "45 pts" decía lo mismo que el 64 %. Un total premiaría tener más hábitos, no cumplirlos, y competiría con la meta y la racha. Los dos coincidieron. Se guarda completo o una parte: si un día hay premios, los puntos salen de ahí sin perder nada |
| **Una parte** | Vale la mitad en el porcentaje | Reconoce el esfuerzo sin igualarlo a completo |
| **Marcar** | Tocar abre una hoja con la meta y las opciones | Lo pidió Jesús y Codex coincide: recuerda la meta y corrige. Fable prefería un toque |
| **Plan** | Se marca solo cuando mañana queda listo. Tocarlo lleva a planear | Así nunca contradice a la racha. Los dos lo quitarían; queda porque Jesús lo pidió, y es opcional como los demás |
| **Ayer** | Se puede marcar hasta el mediodía | Quien lee a las 12:20 am no pierde su día |
| **Campana** | No va | Lo pidió Jesús |

## Reglas

- **Progreso del día** = (completos + la mitad de las partes) / los que tocaban. Sin hábitos ese día: "Día de descanso".
- **Constancia:** el promedio de los días ya cerrados. Un día en que tocaban y no se marcó nada cuenta 0. Los descansos y lo
  anterior al primer hábito no cuentan. Hoy se dibuja solo si hay avance.
- **Cada cambio vale desde un día.** Objetivo, versión mínima y días valen desde hoy, o desde mañana si hoy ya está marcado.
  La app lo dice antes de guardar. Nombre, ícono y color cambian en todas partes. El pasado no cambia nunca.
- Archivar no borra nada. Recuperar empieza desde hoy, y los días archivados no cuentan.
- Crear y cambiar necesita conexión, como las áreas. Marcar no: se guarda en el teléfono y se envía después.
- Nada se crea solo. Al empezar se ofrecen Sueño, Foco, Leer, Moverme, Dinero y Plan.
- El aviso no suena si ya está completo. Con el teléfono bloqueado no dice cuál es.

## Qué cambia

- **Base:** `habits` (quién es), `habit_versions` (desde qué día vale qué) y `habit_marks` (una por hábito y día).
  Operaciones `habits`, `save_habit` y `mark_habit`; `home` trae los hábitos.
- **Conector:** la vista `habitos`, `guardar_habito` y `marcar_habito`.
- **App:** la pestaña Hábitos y la tarjeta al final de Hoy.

## Fuera

Puntos, niveles, premios, campana, momento del día, metas con cantidades ("8 vasos") y el registro de dinero.
