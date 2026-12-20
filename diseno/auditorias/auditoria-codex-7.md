## 1. Veredicto

**Aprobaría la rama con dos arreglos antes de invitar a Julio.**  
No encontré una vía para leer tareas ajenas ni el descanso del compañero.  
La cuenta de la racha está bien para Lima. Falta comprobar la concurrencia de las invitaciones.

## 2. Hay que arreglar antes de que entre una segunda persona

### 1. La prueba sigue enviando una clave válida por la URL

`supabase/functions/mcp/smoke.mjs:4–6,30–31`

Se añadió una advertencia. El código sigue enviando `key1` por la URL. Tampoco la revoca al terminar.

Lo comprobé ejecutando esa parte con una conexión simulada.

Si alguien usa su clave real para probar, puede quedar en registros de infraestructura.

**Arreglo mínimo.** Quitar esa prueba del script general. Hacerla aparte con una clave desechable y revocarla al terminar.

El conector de producción sí exige correctamente la cabecera `Authorization`.

### 2. Repetir una salida puede terminar una pareja nueva

`supabase/functions/mcp/index.ts:209–219`

`request_id` es opcional. Si falta, el conector genera uno nuevo en cada llamada.

Ejemplo:

1. Jesús sale de la racha con Julio. Se pierde la respuesta.
2. Jesús vuelve a formar pareja.
3. Se repite la primera llamada. La base la considera nueva y termina la pareja actual.

Comprobé con el cliente oficial que dos llamadas iguales sin identificador generan identificadores distintos.

**Arreglo mínimo.** Exigir `request_id` para `salir`. Quitar el `crypto.randomUUID()` automático. La base ya sabe manejar los reintentos.

## 3. Arreglar pronto, no bloquea

### Privacidad

**Las lecturas están bien protegidas.**

Revisé `20261220000300_spec02_streak.sql:64–234` y `20261220000200_spec01_rules.sql:828–854,968–990`.

| Comprobación | Resultado |
|---|---|
| Tareas, áreas y contexto ajenos | No encontré acceso |
| Descanso del compañero | Privado |
| Nombre y hora de confirmación | Solo del compañero correspondiente |
| Extraño consultando la racha | Recibe la suya |
| Día reiniciado | Ambas horas quedan en `null` |
| Resumen y `ver_racha` | Usan la misma función |

**¿Se puede saber quién falló?** Sí, por deducción. Si yo cumplí y la racha se reinició, sé que faltó mi compañero. Es inevitable mientras conozca mi propia confirmación.

Hay además un detalle corregible. `*_streak.sql:145–159` y `*_rules.sql:1008–1011,1058–1061` guardan respuestas como «falta que confirme Beto». Un reintento después de medianoche puede devolver ese mensaje antiguo.

**Arreglo mínimo.** No guardar la frase de la racha dentro de la respuesta reutilizable de `plan_day`. Consultar el estado actual al repetirla.

### Invitaciones

| Comprobación | Resultado |
|---|---|
| Código aleatorio | Bien. Unas 853 mil millones de combinaciones |
| Almacenamiento | Solo la huella SHA-256 |
| Código en `requests` | No se guarda |
| Registros explícitos del conector | No imprimen el código |
| Código vencido, usado, anulado o inexistente | Mismo rechazo |
| Cinco errores en una hora | Bien por cuenta. El sexto intento se bloquea |
| Dos personas aceptando el mismo código | El bloqueo de la invitación protege ese caso, según el SQL |
| Una persona en dos parejas | Las operaciones normales bloquean ambos perfiles |

El límite funciona por cuenta. No es un límite general entre muchas cuentas. Para el lanzamiento actual me parece suficiente.

No pude comprobar los registros reales de Supabase.

**Dos peticiones pueden bloquearse entre sí.** `*_rules.sql:1002` y `*_streak.sql:261–264,297–323`.

Si Ana renueva su invitación mientras Beto acepta la anterior, una operación puede esperar a la otra en ambos sentidos. PostgreSQL cancelaría una de ellas. También puede pasar con invitaciones cruzadas.

No encontré que eso permita guardar dos parejas desde las entradas normales.

**Arreglo mínimo.** Bloquear los perfiles siempre en el mismo orden y después volver a comprobar la invitación, su vencimiento y la fecha.

### Cuenta de la racha

`*_streak.sql:81–132,185–209,274–276,331–348`

La lógica coincide con lo pedido en estos casos:

- Las 11:59:59 pm de Lima cuentan. Las 12:00:00 am quedan fuera.
- El primer día es el siguiente a aceptar.
- Si ambos ya habían confirmado mañana, empieza en uno.
- Mientras mañana sigue pendiente, conserva la racha anterior.
- El descanso cuenta igual que un plan.
- Salir reinicia la cuenta individual desde mañana.
- Volver a ser compañeros inicia una racha nueva.

Encontré dos casos menores.

| Archivo y líneas | Problema | Arreglo simple |
|---|---|---|
| `*_streak.sql:274–276,315–321` | Se calcula el primer día antes de terminar de esperar los bloqueos. Si cruza medianoche, puede quedar mal. | Tomar la hora después de bloquear ambos perfiles. |
| `*_streak.sql:204–210` | Si se terminan dos parejas el mismo día, puede aparecer el aviso de una pareja anterior. | Elegir la última pareja creada entre las que terminaron ese día. |

### Permisos

**Bien planteados.** No encontré un permiso nuevo que permita leer datos ajenos desde una cuenta normal.

- `*_streak.sql:56–59` activa RLS y quita permisos a `anon` y `authenticated` en las tres tablas nuevas.
- `*_streak.sql:350` retira la ejecución de las funciones internas.
- `*_rules.sql:1115–1152` mantiene las dos entradas con `SECURITY DEFINER`, identidad verificada y `search_path` fijo.
- Las funciones nuevas son privadas. No necesitan otro `SECURITY DEFINER`.

Añadiría una prueba directa de permisos sobre las tres tablas nuevas con el rol `authenticated`. Las pruebas actuales comprueban principalmente las tablas anteriores.

### Los cuatro arreglos de recuperación

| Arreglo | Estado |
|---|---|
| Conservar `last_position` | **Bien.** `*_rules.sql:504–529,595–602` |
| Recuperar y liberar la hora dentro del mismo lote | **Bien.** `*_rules.sql:538–550` |
| Reemplazar por una tarea ya elegida | **Bien.** `*_rules.sql:486–498` |
| Vista `eliminadas` | **A medias.** Permite listar, pero no buscar por título o identificador |

En `index.ts:117–123`, enviar `view: "eliminadas"` junto con `text` o `id` termina en la búsqueda normal, que excluye las eliminadas. Lo reproduje con el cliente oficial.

**Arreglo mínimo.** Dar prioridad a `eliminadas` y aplicar allí los filtros.

## 4. Estado de los cuatro arreglos anteriores

- **`outputSchema` — Hecho bien.** Las siete herramientas usan `answer`. El cliente oficial aceptó las siete respuestas simuladas.
- **Clave en la URL — A medias.** Añadieron la advertencia. La clave válida sigue viajando por la URL.
- **`expected_today` e instante único — A medias.** MCP exige la fecha y SQL guarda el mismo instante que valida. Pero `*_rules.sql:637` permite omitir la fecha o enviar `null`. Cambiar `<>` por `IS DISTINCT FROM`.
- **`client_id` fuera del conector — Hecho bien.** Comprobé que MCP rechaza el campo antes de llamar a la base.

## 5. Diferencias con `docs/specs/02-racha.md`

| Spec | Diferencia |
|---|---|
| Líneas 68–72 | `salir` admite llamadas sin un `request_id` estable. |
| Líneas 78–80 | El aviso de salida puede corresponder a una pareja anterior del mismo día. |
| Líneas 117–118 | Se comprueba la medianoche de cada persona, pero el cierre del día se calcula según quien consulta. Con zonas horarias distintas podrían ver resultados distintos. Hoy ambos están en Lima. |
| Líneas 154–157 | La protección contra dos parejas depende también de los bloqueos de las funciones. Los dos índices y el disparador por sí solos no garantizan todos los cruces simultáneos. |
| Líneas 218–223 | Falta la prueba con dos conexiones aceptando simultáneamente el mismo código. |
| Líneas 227–232 | Las pruebas de privacidad con tres cuentas cubren parte de lo pedido. Faltan comprobaciones directas de las tablas nuevas, perfiles y confirmaciones. |

**Los documentos parecen parcialmente desactualizados.** `docs/ARRANQUE.md` todavía presenta la spec 02 como pendiente y menciona las 99 pruebas anteriores. La spec 02 sí contiene el cambio a compañeros por invitación. Esta copia no tiene `.git`, así que no pude compararla con la rama de documentos.

### Qué pude comprobar

Conté **155 comprobaciones pgTAP**. No pude ejecutarlas. Tampoco pude ejecutar los dos scripts de conexiones reales ni las pruebas completas contra Supabase. Aquí faltan Docker, PostgreSQL y Deno.

Sí ejecuté pruebas en memoria con el cliente oficial MCP 1.32.2, Zod 4.6.7 y respuestas simuladas. El conector declara Zod 4.3.6. También comprobé la sintaxis de ambos scripts de Node.

Los dos scripts de conexiones reales incluidos prueban las horas ocupadas y la protección del reloj. Ninguno prueba invitaciones simultáneas.

**Mi recomendación para Jesús:** corregir los dos puntos urgentes, comprobar en Docker que dos personas no pueden usar el mismo código a la vez y empezar a usarlo con Julio. No esperaría al resto.

No edité ningún archivo.