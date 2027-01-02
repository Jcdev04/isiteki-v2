# Spec 02 · Racha con un compañero

**Desde el 31 de diciembre de 2026 una falta ya no reinicia: usa una de 5 vidas al mes. Manda la
[spec 17](17-racha-con-vidas.md).** Lo demás de aquí sigue igual.

**Rama:** `spec/02-racha` · **Día 2** · **Cubre:** R2 y parte de R9

Cambió el 19 de diciembre de 2026. Antes la racha era fija entre Jesús y
Julio. Jesús pidió: "no quiero que sea inherente a Julio nada más. Puede
ser cualquier otro usuario". Julio sigue siendo el primero, pero entra
por invitación, como cualquiera.

## Objetivo

Que planificar el día deje de depender de la fuerza de voluntad. Si Jesús
no planifica, su compañero pierde la racha, y al revés.

Primero se valida que funcione en la base de datos y desde Claude. La
app llega después. Jesús: "hay que manejarlo internamente en la db para
poder trabajarlo. Primero tenemos que validar que funcione".

## Qué se puede hacer al terminar

1. Jesús le dice a Claude "invita a un compañero" y recibe un código
   corto. Se lo pasa a Julio por donde quiera.
2. Julio, con su cuenta y su conector, dice "acepta la invitación
   K7QM-2RXD". Desde ese día son compañeros.
3. Cualquiera de los dos pregunta "¿cómo va la racha?" y Claude responde:
   "5 días. Tú ya cumpliste mañana. Julio todavía no."
4. Cuando el segundo confirma, la racha sube en ese momento.
5. Si uno no confirmó a tiempo, la racha vuelve a 0 para los dos.
6. Ninguno puede ver, cambiar ni borrar tareas del otro.
7. Cualquiera puede salir de la racha. Después puede invitar a otra
   persona.

## El compañero

- **Cualquier persona con cuenta puede ser compañero.** No hay nombres
  fijos en el código ni en la base.
- **Un compañero a la vez.** Una persona está en una sola racha. Para
  cambiar de compañero, primero sale.
- **Compañero de racha, no de tareas.** Del otro solo se ve su nombre, si
  ya confirmó y a qué hora. Nunca sus tareas. (Jesús eligió esto cuando
  la PC le preguntó entre las dos cosas.)

### La invitación

- Quien invita recibe un **código** de ocho letras y números, fácil de
  dictar ("K7QM-2RXD"). Vale 7 días y sirve una sola vez.
- **El servicio no manda correos.** El código lo comparte la persona, por
  donde quiera. Decidió Claude: así no hay que configurar un servicio de
  correo, y se puede lanzar ya.
- Quien lo recibe lo acepta con su propia cuenta. En ese momento se crea
  la pareja. **El primer día que cuenta es mañana.** Hoy y los días
  anteriores no cuentan.
- Una persona tiene una sola invitación pendiente. Pedir otra anula la
  anterior.
- Casos que se rechazan, con su mensaje:

  | Caso | Mensaje |
  |---|---|
  | El código no existe, ya se usó o venció | "Ese código no sirve. Pide otro." |
  | Quien invita ya tiene compañero | "Ya tienes compañero. Sal de esa racha primero." |
  | Quien acepta ya tiene compañero | "Ya tienes compañero. Sal de esa racha primero." |
  | Acepta su propio código | "Ese código es tuyo. Pásaselo a otra persona." |
  | Cinco códigos equivocados en una hora | "Demasiados intentos. Prueba en una hora." |

- El mensaje de un código que no sirve es siempre el mismo. No dice si
  existió, de quién era ni por qué falló. Vale también si quien invitó
  consiguió compañero antes de que aceptaran su código.
- **Reintentos.** `invitar` y `aceptar` no guardan su respuesta para
  reintentos, para que el código no quede escrito en `requests`. Por eso:
  repetir `invitar` da un código nuevo y anula el anterior; repetir
  `aceptar` con un código que esa misma persona ya aceptó responde que ya
  son compañeros, no que el código no sirve. `salir` **exige** `request_id`
  (el conector no inventa uno): si no, repetir una salida vieja podría
  terminar una pareja nueva.
- La frase sobre la racha que acompaña a una confirmación ("falta que
  confirme Julio") no se guarda para reintentos: al repetir, se lee el
  estado de ese momento.

### Salir

- Cualquiera de los dos puede salir. Claude pregunta antes: "Vas a salir
  de la racha con Julio. Se pierde la racha de 5 días. ¿Sigo?"
- Al salir, la racha termina para los dos. El otro lo ve la próxima vez
  que mira: "Julio salió de la racha." El aviso se queda mientras esa
  persona no tenga un compañero nuevo.
- Después cada uno sigue con su racha sola, que cuenta **desde el día
  siguiente a salir**, igual que al aceptar. Si ya había confirmado
  mañana, esa misma noche ve 1.
- Lo que pasó queda guardado. No se muestra en la primera versión.

### Sin compañero

- La persona ve **su racha sola:** los días seguidos en que ella cumplió.
  Decidió Claude: la cuenta es la misma con una persona que con dos, y
  así cualquiera puede probar la racha desde el primer día.
- Al aceptar una invitación empieza una racha nueva, en 0.
- Claude lo dice claro: "Vas 3 días planificando. Todavía no tienes
  compañero."

## La regla, exacta

- Una persona **cumple el día D** si confirma su plan de D **antes de la
  medianoche en que empieza D**, hora de Lima. Es decir, hasta las 11:59 pm
  de la noche anterior, inclusive: vale a las 11:59:59 pm y ya no a las
  12:00:00 am. (Decidido por Jesús el 2026-12-19.)
- Planificar D en la mañana de D se puede, para ordenar el día, pero no
  cuenta para la racha. Ahí basta una tarea.
- Para la racha, confirmar es `plan_day` con mínimo 2 tareas distintas y
  pendientes, **o un descanso**.
- **Descanso.** Se declara a propósito: "Mañana descanso", desde la app o
  desde Claude, hasta las 11:59 pm. Cuenta igual que un plan. No mueve ni
  borra tareas: lo anotado para ese día se queda. Un día vacío **nunca**
  se toma como descanso. No hay cuotas, ni máximo de días, ni permisos.
  Es la única excepción al mínimo de dos.
- Se guarda **solo la primera confirmación válida** de cada persona para
  cada día. Lo que pase después no la quita.
- Un día queda **resuelto** cuando los dos cumplieron, o cuando llega la
  medianoche. Si los dos cumplieron, cuenta desde ese instante.
- La racha es la cantidad de días resueltos seguidos en que los dos
  cumplieron, contando hacia atrás, **desde el día siguiente al que se
  hicieron compañeros**. Un día todavía sin resolver no la rompe.
- **Cada persona usa su propia zona horaria** para su medianoche. Hoy los
  dos están en Lima. Decidió Claude: es lo que ya guarda `profiles`.
  Pendiente, lo señaló Codex: el cierre del día se calcula según quien
  mira, así que dos compañeros en zonas distintas podrían ver resultados
  distintos. No se arregla mientras todos estén en Lima.
- Completar o no las tareas no afecta la racha. La racha premia planificar.
- **Los hábitos y las horas no cuentan.** Un hábito no sirve como una de
  las 2 tareas, y marcarlos o no marcarlos no cambia la racha.
- No hay escudos, ni recuperar días, ni pausas. El descanso no es ninguna
  de esas cosas: hay que declararlo antes del límite, igual que un plan.

### Casos

| Caso | Resultado |
|---|---|
| Los dos confirman mañana a las 9:30 pm | Cuenta en ese instante |
| Uno confirma a las 11:59:59 pm | Cuenta |
| Uno confirma a las 12:00:00 am | No cuenta |
| Uno declara "Mañana descanso" a las 10 pm | Cuenta, igual que un plan |
| Uno no hace nada y su día de mañana está vacío | No cuenta. No es descanso |
| Declara descanso y después igual elige tareas | Conserva su confirmación |
| Intenta declarar descanso para hoy | Se rechaza. El descanso es solo para mañana |
| A las 10 pm todavía falta el compañero | Se muestra la racha anterior hasta la medianoche |
| Confirma a las 9 pm y cambia el plan a las 11 am del día siguiente | Conserva su confirmación |
| Confirma dos veces la misma tarea | Se rechaza |
| Incluye tareas ya hechas | Se rechaza |
| Borra todas sus tareas después de confirmar | Conserva la racha. En Hoy ve "Hoy no tiene plan", no "Listo por hoy" |
| Cambia sus elegidas cinco veces después de confirmar | Conserva su primera confirmación y su hora. No se confirma otra vez |
| Confirma, pierde la conexión antes de ver la respuesta y vuelve a las 12:02 am | Cuenta: se guardó a tiempo. La app lo comprueba al volver (spec 03) |
| La pareja se crea hoy | Hoy y los días anteriores no cuentan. El primero que cuenta es mañana |
| Se aceptó la invitación hoy a las 10 pm y los dos ya habían confirmado mañana | Mañana cuenta: los dos cumplieron antes de la medianoche |
| Uno sale de la racha | Termina para los dos. Cada uno sigue con su racha sola, que cuenta desde el día siguiente |
| Un día se reinició | En esa fecha no se muestra la hora de ninguno, para no decir quién faltó |
| Los mismos dos vuelven a ser compañeros | Racha nueva, desde ese día |
| Confirma pasada la medianoche o en la mañana | El día se organiza igual, pero ya no cuenta |

Se acepta que alguien repita las mismas dos tareas varios días: la racha
mide planificar, no ejecutar. Vigilar la ejecución complicaría todo.

## Alcance

- Tabla `duos`: une a dos personas, y guarda desde qué día
  (`starts_on`) y hasta cuándo (`ended_on`, vacío si sigue). Una persona
  tiene como máximo una pareja sin terminar; lo impide la base.
- Tabla `duo_invites`: quién invitó, la huella del código (el código no
  se guarda), cuándo vence, quién lo aceptó y cuándo, y si se anuló.
- Funciones nuevas:

  | Función | Qué hace |
  |---|---|
  | `invite_partner()` | Crea la invitación y devuelve el código, una sola vez. Anula la anterior |
  | `accept_invite(code)` | Crea la pareja con fecha de hoy. Aplica los rechazos de arriba |
  | `leave_duo()` | Termina la pareja de quien llama |
  | `streak()` | La racha (de la pareja, o sola), si cada uno cumplió hoy y mañana con su hora de confirmación, el nombre del compañero, y las últimas siete fechas con la hora de cada uno o "reiniciada". Nunca devuelve tareas ni dice quién falló |

- **El descanso es privado.** A uno mismo le dice "Mañana descanso". Del
  otro solo se ve que confirmó y a qué hora, igual que con un plan.
- **Qué fecha es cada fila:** el día que se planificó, no la noche en que
  se confirmó. "Mié 23 · Tú 9:42 pm" quiere decir que el plan del miércoles
  23 se confirmó el martes a las 9:42 pm.
- La racha se **calcula** leyendo `day_plans`. No hay contador guardado ni
  proceso nocturno.
- Si `plan_day` completa la pareja, la respuesta lo dice, para que Claude
  lo celebre.

### Conector

| Herramienta | Qué hace |
|---|---|
| `ver_racha` | Lee la racha. La vista `resumen` también la incluye |
| `companero_racha` | Tres acciones: `invitar` (devuelve el código), `aceptar` (con el código) y `salir` |

Con estas dos el conector llega a siete herramientas en esta spec y a
doce en total.

Instrucciones para Claude:

- Al invitar, mostrar el código y decir: "Pásaselo a tu compañero. Vale 7
  días." No ofrecer mandarlo: el servicio no envía nada.
- Antes de `salir`, decir con quién y cuántos días se pierden, y esperar
  el sí.
- Nunca decir quién falló. "Se reinició: faltó un plan."
- Si no hay compañero, decirlo y ofrecer invitar a uno.

### Cuentas

- **Cualquiera puede tener cuenta.** Se entra con Google (spec 03). Una
  cuenta nueva nace con las áreas Trabajo y Personal.
- **La clave del conector** de cada persona se genera en la app, en
  Perfil (spec 03). Mientras la app no exista, las cuentas y las claves
  se crean a mano, con el mismo correo de Google de la persona, para que
  después entre a esa misma cuenta.

## Fuera de esta spec

Ver la racha y manejar al compañero en la app (spec 03), aviso push
cuando el otro cumple, historial de más de siete días, mejor racha, más
de un compañero a la vez, grupos de tres o más, que el servicio mande la
invitación por correo, ver las rachas pasadas.

## Cómo se prueba

- Pruebas SQL con fechas fijas: cada fila de la tabla de casos, y el cambio
  de día a medianoche de Lima.
- Pruebas SQL de la invitación: cada fila de la tabla de rechazos; un
  código sirve una sola vez; uno vencido no sirve; pedir otra invitación
  anula la anterior; dos personas que aceptan el mismo código a la vez
  dejan una sola pareja; nadie queda en dos parejas sin terminar; el
  código no se puede leer de la base; el mensaje de un código que no
  sirve es siempre igual.
- Pruebas SQL de salir y de la racha sola: salir termina la racha de los
  dos; sin compañero la racha cuenta solo a la persona; una pareja nueva
  empieza en 0.
- Privacidad, con tres cuentas ficticias (dos compañeros y un extraño):
  ninguna herramienta lee, cambia ni borra una tarea de otra persona. Lo
  mismo con áreas, perfil, contexto y confirmaciones, y con un
  identificador ajeno metido entre varios propios en una sola llamada. El
  extraño no ve nada de la pareja. El compañero ve solo nombre, si
  confirmó y a qué hora.
- Prueba final: Jesús invita, Julio acepta, los dos confirman una noche y
  los dos ven "1 día".

## Preguntas abiertas

1. ¿Julio acepta probar la regla siete días?
2. ¿La racha sola (sin compañero) se queda, o confunde? Se mira en la
   primera semana.
