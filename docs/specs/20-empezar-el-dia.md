# Spec 20 · Que lo decidido anoche se haga hoy

**Estado:** aprobada por Jesús el 1 de enero de 2027 y hecha el mismo día (migración `20270101000100_chosen.sql`, app
0.9.0). Sale de un análisis de Codex y de Fable, por separado, que después firmaron una sola conclusión.

**Por qué:** la app empujaba mucho en la noche para planificar. En el día nada llamaba a hacerlo ni felicitaba por
terminar. Se podía llegar a 17 días de racha sin terminar una tarea.

## 1. Una alarma para empezar

- La app pregunta **una sola vez**: "¿A qué hora quieres empezar tu día?". Se puede decir "Sin alarma". Cerrar la
  pregunta es decir que no. Después se cambia en Perfil → Alarma para empezar.
- Suena una vez, 45 segundos, a pantalla completa:
  > Anoche los dos cumplieron. ¡18 días juntos!
  > Tu plan de hoy está listo. ¿Empezamos?
  > **Empezar · Ahora no**
- **El premio de la noche sale solo si el servicio lo dijo.** Si anoche faltó un plan, no se menciona.
- Nunca dice una tarea ni un nombre: se lee con el teléfono bloqueado.
- **Suena aunque el teléfono esté en silencio**, con el volumen del despertador: de noche casi todos lo silencian.
- **Calla** si hoy es descanso confirmado, si el día ya empezó (una tarea hecha o Enfoque desde las 4:00 am), o si todas
  las elegidas pendientes ya tienen su propia alarma. Lo hecho a las 12:10 am es todavía de anoche, y un enfoque que
  quedó en pausa no cuenta.
- Preguntarle al servicio no la atrasa: espera 3 segundos como mucho. Sin respuesta usa la copia de hoy del teléfono, y
  si no hay, suena igual con "Es hora de empezar".
- Si el teléfono estaba apagado a esa hora, suena al prenderlo, hasta 90 minutos después.
- "Empezar" abre Hoy y señala la primera elegida pendiente, con su botón para trabajar en ella.

## 2. Hoy muestra primero lo elegido

**Cambió en la [spec 21](21-pantallas-con-caracter.md):** lo demás ya no se cierra; se ve entero debajo.

Arriba, las elegidas en el orden en que se eligieron. Lo demás queda en una línea: "Lo demás de hoy (6) · próxima
3:00 pm". Se abre con un toque, y sola si se acaba de anotar algo. Lo de días anteriores sigue abajo. Un día sin plan se
ve como antes, y el calendario no cambia.

## 3. El premio

- **Con plan, la meta es lo que elegiste.** Un círculo por cada elegida. Lo que se hace fuera del plan se cuenta aparte:
  "Elegiste 2 para hoy · 1 hecha aparte".
- **Al terminar la última:** la tarjeta se pone verde, cae papel picado y dice "2 de 2. Cumpliste lo que te propusiste.
  Por hoy, listo". El papel cae una vez al día, también si la última se marcó desde un aviso. Ya no pide seguir: queda
  "Preparar mañana".
- **Pasar una elegida a otro día no achica la meta.** Se dice como fue, sin fiesta y sin reproche: "Hiciste 1 de 2. Lo
  demás pasó a otro momento". "Deshacer" la devuelve a las elegidas.
- **Sin plan** sigue la meta de 3.

Se quitaron los círculos vacíos cuando ya no queda nada y los minutos de enfoque de la tarjeta. Los minutos siguen en
Semana.

## 4. Permisos más claros

Jesús necesitó un tutorial para los dos últimos, y a su compañero le salieron solo dos.

- La hoja muestra **los pasos del que sigue**, y el teléfono los repite encima de sus ajustes.
- En Xiaomi, Redmi y POCO dice cuál de los dos interruptores falta.
- Nuevo para todas las marcas: **Sin ahorro de batería**. El teléfono pregunta y basta un toque.
- **Si el teléfono deja sonar la alarma pero no la deja abrirse** (le pasó a Jesús en su Redmi), la app prende la pantalla
  por su cuenta: se ve el aviso con sus botones. Además lo recuerda, y al abrirla dice qué falta.
- **Probar la alarma**, en esa misma hoja: suena en 10 segundos, para verla con el teléfono bloqueado.
- El inicio automático de Xiaomi se abre en su lista, donde solo hay que buscar Isiteki. Ninguna app puede darse ese
  permiso sola: las que ya lo traen, como Facebook, las eligió Xiaomi.
- Abajo dice la marca y cuántos pide. Que dos teléfonos muestren distinta cantidad es normal: cada marca pide lo suyo.

## 5. Copia automática

`tools/copia.py`, en la PC de Jesús. Windows la llama cada día y guarda una copia cada 7 días, en
`%USERPROFILE%\.isiteki\copias\auto`. Deja las 8 más nuevas. Solo lee la nube. Si pasan más de dos semanas sin una copia
buena, sale un mensaje en la pantalla.

## En la base

Cada tarea dice `chosen`: si fue elegida para su día, también cuando ya está hecha. El resumen de hoy dice
cuántas se eligieron (`picked`) y si el día ya empezó (`began`). No hay tabla nueva. Las apps
anteriores no lo miran. Con un servicio sin ese dato, la app 0.9.0 se ve como la 0.8.0.

## Espera al 14 de enero

El número de la semana ("Terminaste 14 de 21 elegidas"), "Aviso" en vez de alarma, y quitar vistas o detalles. **Si para
esa fecha hay menos de 10 noches planificadas, no se agrega nada** y se arregla lo principal.

## No se hace

Puntos, medallas, otra racha ni más avisos en la noche.
