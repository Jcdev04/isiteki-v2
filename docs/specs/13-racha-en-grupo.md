# Spec 13 · Racha en grupo

**Desde el 31 de diciembre la regla es la de la [spec 17](17-racha-con-vidas.md), con vidas.** De aquí siguen valiendo cómo se entra y se sale, el máximo de 5 y qué ve cada persona.

**Estado anterior: backlog, sin aprobar.** No se construye nada. Es una propuesta del 30 de diciembre de 2026 para que Jesús la evalúe después. Hoy la racha sigue siendo entre dos personas ([spec 02](02-racha.md)). Pantallas de prototipo: [`diseno/prototipos/racha-en-grupo.html`](../../diseno/prototipos/racha-en-grupo.html).

**En corto:** la pareja puede crecer a un grupo de hasta 5, con un solo número, la misma regla de cada noche y la misma privacidad. Con 3 o más, el grupo aguanta una falta por noche. Los avisos, el hábito compartido y lo "social" son etapas posteriores, cada una con su propio sí.

## 1. Qué dolor resuelve

- Sale de `00-problema.md` ("me cuesta mucho concentrarme si no tengo como un compromiso social") y de R2: me mueve el compromiso con otra persona.
- Con un solo compañero, todo el empuje depende de una persona. Si viaja, se cansa o sale, el empuje se acaba. Y para probar con alguien más hay que salir de la racha y perderla (spec 02: "un compañero a la vez").
- Jesús pidió el 30 de diciembre que más adelante sea entre varias personas, con invitaciones y hábitos compartidos, y que dé ganas de entrar todos los días.
- **Lo que no está probado:** que un grupo empuje más que una pareja. Puede empujar menos: entre cinco es más fácil pensar "otro cumplirá". Por eso la sección 9 pide una señal antes de construir.

## 2. Etapas

| Etapa | Qué entra | Qué se puede probar |
|---|---|---|
| 0 · Hoy | Pareja (spec 02) | Ya funciona |
| **1 · La pareja crece** | Grupo de 2 a 5, un grupo por persona, la invitación con código de hoy, la regla de la sección 4 y la pestaña Racha con una fila por persona | Tres personas confirman una noche y las tres ven el mismo número |
| 2 · Avisos | Notificaciones push, con los límites de la sección 7 | Llega "Los 4 confirmaron" sin abrir la app |
| 3 · Hábito compartido | Un hábito por grupo (sección 5) | Cada uno lo marca y los demás ven solo el check |
| 4 · Más social | Un toque de ánimo a quien confirmó; estar en más de un grupo | Solo si las etapas 1 a 3 se usan |

- **La etapa 1 es la versión más pequeña que vale la pena.** No trae push, hábitos, chat, muro, comentarios, perfiles públicos, buscar personas ni tabla de posiciones.
- Chat y muro no se proponen en ninguna etapa: obligan a moderar y sacan a la app de lo suyo.
- Por qué un grupo y no varias parejas a la vez: varias parejas son varios números, y en Racha manda uno solo (`04-diseno.md`, principio 3).
- Lo que daría ganas de entrar: ver quién ya confirmó esta noche y el momento en que el grupo completa. Sigue valiendo que nada premia solo abrir la app.

## 3. Cómo se entra y se sale

- **Entrar:** con el mismo código de hoy (ocho letras y números, vale 7 días, sirve una vez; el servicio no envía nada). Cualquiera del grupo puede invitar. No hay administrador: nadie "manda" y no hay que decidir qué pasa si se va.
- **La pareja de hoy ya es un grupo de 2.** Invitar a una tercera persona no reinicia la racha.
- **Quien entra cuenta desde el día siguiente,** igual que hoy, y se suma a la racha que ya va. Todos ven quién entró y quién lo invitó.
- **Límite: 5 personas.** Con más, la lista ya no se lee de un vistazo y es más fácil esconderse. A la sexta: "El grupo está completo."
- **Un grupo por persona.** Para entrar a otro, primero se sale.
- **Salir:** cualquiera, cuando quiera, con la misma pregunta de hoy. El grupo y su racha siguen para los demás, que ven "Dana salió del grupo". Quien sale sigue con su racha sola desde el día siguiente. Si queda una sola persona, el grupo termina y ella sigue con su racha sola.
- **No se puede sacar a nadie.** Quien deja de usar la app queda en pausa sola (sección 4) y no arrastra al grupo.

## 4. La regla

Cumplir una noche sigue siendo lo que diga la spec 02 (hoy: confirmar mañana con mínimo 2 tareas, o un descanso, hasta las 11:59 pm). Esta propuesta no lo toca. Lo nuevo es cuándo cuenta la noche para el grupo.

**¿Un solo fallo reinicia a todos?** Hay dos caminos:

- **A · Estricta, la de hoy.** Cumplen todos o la racha vuelve a 0. Es la más simple. Con 2 personas funciona. Con 5 hay cinco formas de perderla cada noche, y se nota mucho quién fue.
- **B · Puede faltar uno (recomendada).**
  1. Con 2 personas activas, cumplen las dos. Para una pareja no cambia nada.
  2. Con 3 o más activas, la noche cuenta si falta **como máximo una**. Si faltan dos o más, la racha vuelve a 0 para todos.
  3. El grupo no cubre a la misma persona dos noches seguidas: a la segunda queda **en pausa**. En pausa no cuenta, ni a favor ni en contra, y vuelve sola cuando confirma su siguiente plan.

| Caso (grupo de 4, salvo que diga otra cosa) | Resultado con B |
|---|---|
| Confirman los 4 | Sube |
| Confirman 3 | Sube. "Faltó un plan. El grupo aguantó." |
| Confirman 2 | Vuelve a 0 para todos. "Se reinició: faltaron dos planes." |
| Elsa falta el lunes y el martes | El lunes el grupo la cubre. El martes pasa a pausa: quedan 3 activos, que esa noche pueden aguantar una falta |
| Elsa, en pausa, confirma el jueves | Vuelve a contar desde ese día. No hay que invitarla otra vez |
| Grupo de 3 con una persona en pausa | Quedan 2 activos: tienen que cumplir los dos |
| Alguien declara "Mañana descanso" | Cumplió, como hoy. Los demás ven solo que confirmó |
| Entra Iván el miércoles | Su primera noche que cuenta es la siguiente. La racha sigue |
| Sale Marco | La racha sigue para los demás. Marco pasa a su racha sola |

- Aguantar una falta es una regla del grupo. No es un escudo: no se gana, no se gasta, no se compra. Tampoco se recuperan días.
- **Lo débil de B:** tres personas pueden turnarse para faltar y la racha no se entera. Se acepta al empezar; si pasa, se vuelve a la A.

## 5. Cómo entran los hábitos

- Hoy no hay hábitos en la app: la spec 06 está congelada desde el 27 de diciembre. Un hábito compartido obliga a descongelar parte de esa decisión, y eso lo decide Jesús.
- Propuesta para la etapa 3: **un solo hábito por grupo** ("Leer 20 minutos"). Cada día, cada persona lo marca con un toque. Los demás ven solo el check.
- **No cuenta para la racha.** La racha ya tiene una regla, que es planificar. Dos condiciones por noche son el doble de formas de perderla. El hábito se ve como una segunda marca junto a cada nombre y una línea: "Hoy lo hicieron 3 de 4".
- Sin racha propia del hábito, sin rojo y sin la palabra "falló", como ya dice la spec 06. No hace falta el resto de esa spec (horas, choques, seis hábitos).
- Quién elige el hábito y cómo se cambia se escribe cuando toque. Los hábitos personales, si vuelven, siguen siendo privados.

## 6. Qué ve cada persona

| De los demás del grupo se ve | Nunca se ve |
|---|---|
| Su nombre | Sus tareas, cuántas son, sus áreas |
| Si ya confirmó mañana y a qué hora | Si fue un plan o un descanso |
| Si está en pausa | Tareas hechas, meta de 3, tiempo de enfoque |
| Quién entró, quién lo invitó y quién salió | Su correo y lo demás de su perfil |
| En la etapa 3: si marcó el hábito del grupo | Sus hábitos personales |

- Es lo que Jesús ya aceptó: los demás ven solo si cumpliste, nunca tus tareas.
- En un día perdido o cubierto no queda escrito quién faltó: "Faltó un plan." Pero la app no esconde lo evidente: esa noche todos ven quién sigue pendiente, y la pausa lleva nombre. Lo que no hace es guardarlo ni recordárselo a nadie.
- Quien no está en el grupo no ve nada. Quien sale deja de ver al grupo en ese momento.

## 7. Avisos, sin spam ni culpa

Hoy no hay push: necesita Firebase (`04-diseno.md`). **En la etapa 1** solo cambia una línea del aviso de la noche, que ya existe: de "Julio ya confirmó su día. Faltas tú." a "3 de 4 ya confirmaron. Faltas tú." Lo demás se ve al abrir Racha.

**En la etapa 2, con push:**

- **Máximo 2 por noche por persona,** y solo de noche. Ninguno de día. Ninguno por no abrir la app.
- A quien falta, uno a una hora fija y solo si todavía no confirmó: "Faltas tú y una persona más. Tienes hasta las 11:59 pm."
- A todos, cuando el grupo cumple: "Los 4 confirmaron. 13 días juntos."
- **"Recordarle":** un botón junto a quien sigue pendiente. Manda un texto fijo ("Dana te espera para la racha"), sin texto libre. Cada persona recibe uno por noche como máximo, venga de quien venga.
- La mañana después de perderla, nada con nombre: "Se reinició: faltaron dos planes. Hoy empieza de nuevo."
- A quien pasa a pausa, un solo aviso ("Estás en pausa. Vuelves cuando confirmes un plan.") y después silencio.
- Cada persona puede apagar los avisos del grupo sin salir del grupo.
- Nunca: "por tu culpa", la cuenta de cuántas veces faltó alguien, ni comparar a una persona con otra.

## 8. Qué cambia, a grandes rasgos

**En la base**

- `duos` (dos columnas fijas y una pareja abierta por persona) pasa a ser un grupo con sus miembros: quién, desde qué día cuenta y cuándo salió. Las parejas que existan se convierten en grupos de 2.
- La invitación queda atada al grupo. Hoy `invite_partner` rechaza a quien ya tiene compañero, que es justo quien invitaría.
- El límite de 5 lo impone la base, también si dos personas aceptan a la vez.
- El cálculo ya recibe una lista de personas (`streak_scope`, `all_fulfilled`), pero supone que son las mismas todos los días y que cumplen todas. Hay que rehacerlo: quién contaba cada día, la falta permitida y la pausa. Sigue sin contador guardado.
- `streak()` devuelve hoy un solo `partner`; pasaría a una lista. El conector de Claude cambia sus textos ("los dos" por "el grupo").

**En la app:** Racha con una fila por persona (hasta 5) e historial resumido ("Confirmaron los 4"), invitar teniendo ya grupo, "Racha con" en Perfil, la línea del aviso de la noche y la pregunta al salir.

**Riesgos**

1. **Se diluye el compromiso.** Es el riesgo de producto: la racha que hoy empuja es de uno a uno.
2. **Versiones viejas de la app.** Leen `has_partner` y `partner_name`; con un grupo de 3 mostrarían mal la racha. Hay que mantener esos campos o pedir actualizar.
3. **Zonas horarias.** La spec 02 dejó pendiente que el cierre del día depende de quién mira. Con dos personas en Lima no importa; un grupo necesita una sola hora de cierre.
4. **La regla es el corazón del producto** y se cambia una función ya probada. Copia de la base antes, y los casos de la sección 4 como pruebas, además de los de la spec 02.
5. **Push es una pieza nueva:** Firebase y algo que envíe a una hora. Hoy no hay ningún proceso nocturno.
6. **Costo del cálculo.** La spec 11 midió que, con un año de uso, la racha es lo que más cuesta al abrir. Con 5 personas conviene hacer antes el arreglo que esa spec propone.
7. **Choca con "Fuera por ahora"** de `02-producto.md` (grupos de tres o más, push, más gamificación). No se toca sin que Jesús lo saque de esa lista.

## 9. La señal para construirlo

La etapa 1 se construye cuando se cumplan **las dos**:

1. **La pareja ya funciona de verdad:** una racha de pareja llegó a 14 días seguidos al menos una vez. Se lee en la base; no hay que estimarlo. (El número 14 es una propuesta.)
2. **Hay una tercera persona con nombre:** alguien con cuenta pide entrar y Jesús tendría que decirle "ya tengo compañero", o Jesús quiso sumar a alguien y no pudo sin salir de su racha.

Si la racha de pareja se reinicia cada pocos días, un grupo no lo arregla: primero se arregla la pareja. La etapa 2 espera además a que exista push, y la 3 a que Jesús descongele los hábitos.

## 10. Decisiones de Jesús

| # | Decisión | Recomendación |
|---|---|---|
| 1 | ¿Un solo fallo reinicia a todos? | No. Con 3 o más, el grupo aguanta una falta por noche (opción B). La pareja sigue estricta |
| 2 | ¿Qué pasa con quien deja de cumplir? | Pausa sola a la segunda falta seguida. No se expulsa a nadie |
| 3 | ¿Cuántas personas como máximo? | 5 |
| 4 | ¿Quién puede invitar? | Cualquiera del grupo, sin administrador. Todos ven quién entró |
| 5 | ¿Al entrar alguien se reinicia la racha? | No. Cuenta desde el día siguiente y la racha sigue |
| 6 | ¿Un grupo o varios a la vez? | Uno. Varios, recién en la etapa 4 |
| 7 | ¿Se sigue viendo a qué hora confirmó cada uno? | Sí, como hoy |
| 8 | ¿El hábito compartido cuenta para la racha? | No. Uno por grupo, como marca aparte, y solo si Jesús descongela los hábitos |
| 9 | ¿Avisos push y "Recordarle"? | Sí, en la etapa 2 y con los límites de la sección 7 |
| 10 | ¿Chat, muro o reacciones? | Chat y muro, no. Un toque de ánimo, quizá en la etapa 4 |
| 11 | ¿Cuándo se construye? | Cuando se cumpla la señal de la sección 9. Antes, no |
