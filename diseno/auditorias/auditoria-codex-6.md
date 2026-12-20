## 1. Veredicto

**Sí, con estos arreglos.**
La base está bien protegida. El problema más serio está en el contrato del conector.
Corregiría los cuatro puntos siguientes y probaría desde Claude en el teléfono antes de cargar tareas reales.

## 2. Hay que arreglar antes de usarlo

### 1. El cliente oficial de MCP rechaza las respuestas de las cinco herramientas

**Archivo:** `supabase/functions/mcp/index.ts`, líneas 47–54, 94, 115, 156, 170 y 187.

Este es el fallo más importante. Lo reproduje.

Se declara `answer` como `z.looseObject`, pero se entrega `answer.shape` al SDK. Así se pierde el permiso para devolver campos adicionales.

El esquema publicado prohíbe campos que el servicio siempre devuelve, como `server_time`, `changed`, `warnings` y `focus`.

Una escritura puede guardarse correctamente y el cliente informar que falló.

**Arreglo mínimo:** cambiar las cinco apariciones de:

```ts
outputSchema: answer.shape,
```

por:

```ts
outputSchema: answer,
```

Probé ambas versiones en memoria, sin editar archivos.

| Prueba con el cliente oficial | Actual | Con el cambio |
|---|---|---|
| Descubrir herramientas | 5/5 | 5/5 |
| Aceptar respuestas | 0/5 | 5/5 |

Usé el SDK 1.32.2 del proyecto, Zod 4.6.7 en lugar de 4.3.6 y respuestas simuladas de la base. Falta repetirlo con las dependencias exactas y Supabase.

Las 19 pruebas actuales usan `fetch` directamente. Por eso pueden pasar sin detectar este fallo.

[Contrato oficial de MCP](https://modelcontextprotocol.io/specification/2025-06-18/server/tools) · [Documentación de Zod](https://zod.dev/json-schema)

### 2. Una prueba manda una clave válida por la URL

**Archivo:** `supabase/functions/mcp/smoke.mjs`, líneas 28–29.

La prueba intenta demostrar que el conector rechaza claves por URL. Para hacerlo, pone la clave válida de la primera cuenta en la dirección.

Aunque reciba 401, la URL puede quedar en registros de infraestructura. [Supabase registra datos de las peticiones HTTP](https://supabase.com/docs/guides/observability/log-field-reference).

**Arreglo mínimo:** usar una clave exclusiva de prueba y revocarla al terminar. Nunca ejecutar esa prueba con la clave de Jesús.

El conector de producción sí exige correctamente la cabecera `Authorization`.

### 3. Una propuesta de mañana puede confirmarse después de medianoche

**Archivo:** `supabase/migrations/20261220000200_spec01_rules.sql`, líneas 605–630, 641 y 701.

Ejemplo real:

- Lunes, 11:59 pm. Claude propone el martes.
- Martes, 12:01 am. Jesús dice que sí.
- El servicio acepta el martes como plan de hoy.

La condición solo rechaza fechas anteriores a hoy. No puede distinguir entre el martes que ayer era mañana y el martes que ahora es hoy.

Además, valida con una hora y guarda `confirmed_at` leyendo otra vez el reloj.

**Arreglo mínimo:** enviar también `expected_today`, con la fecha que tenía el resumen al presentar la propuesta. Compararla después del bloqueo. Si cambió, devolver `DATE_CHANGED`. Guardar la confirmación con el mismo instante usado para validar.

**Prueba que falta:** `supabase/tests/04_dates_reads.sql`, líneas 17–27. La prueba actual manda ayer. Nunca prueba realmente el caso de mañana que se convirtió en hoy.

### 4. Una captura puede perder tareas sin avisar

**Archivo:** `supabase/migrations/20261220000200_spec01_rules.sql`, líneas 300–307.

Si Claude manda dos tareas distintas con el mismo `client_id`, se guarda la primera y se ignora la segunda. La respuesta indica éxito.

También puede pasar entre dos llamadas distintas. Incluso una tarea eliminada conserva su `client_id`.

**Arreglo mínimo:** quitar `client_id` de la herramienta MCP. La base ya genera uno con `request_id` y la posición dentro del lote. Mantenerlo para la futura app.

Si se conserva el campo, rechazar el lote cuando el mismo identificador represente tareas distintas.

## 3. Arreglar pronto, no bloquea

### Datos y recuperación

| Archivo y líneas | Problema | Arreglo simple |
|---|---|---|
| `*_rules.sql:500,529` | Completar una elegida, eliminarla y recuperarla borra su posición anterior. Al deshacer ya no vuelve al plan. También puede cambiar el estado «Listo por hoy». | Conservar `last_position` mientras siga hecha. |
| `*_rules.sql:508–538` | Recuperar una tarea y liberar su hora después, dentro del mismo lote, puede dejarla sin hora aunque al final estaba libre. | Comprobar las recuperaciones al terminar el lote. |
| `*_rules.sql:485–497` | Reemplazar una elegida por otra que ya está elegida en el mismo día puede reducir el plan sin avisar. | Rechazar ese caso y explicar cómo reordenar. |
| `*_rules.sql:882–890` | Las eliminadas desaparecen también de la búsqueda. Desde otro chat, Claude puede quedarse sin el identificador necesario para recuperarlas. | Permitir buscar eliminadas expresamente para recuperar. |

### Uso desde Claude

- **Campos ignorados.** `index.ts:85–92,142–154` y `*_rules.sql:386–454`. Comprobé que enviar `fecha` y `hora` por equivocación puede producir una captura en Inbox sin fecha ni hora. También se puede mandar `start_time` con `editar` y recibir éxito sin cambiarla. Rechazar campos desconocidos o incompatibles.
- **Alarma.** `index.ts:135,151` y `*_rules.sql:407–409`. Claude puede activar `rings` aunque sus instrucciones lo prohíben. Quitar ese campo del esquema MCP.
- **Respuesta grande.** `index.ts:123` y `*_rules.sql:717–725,808`. La vista `dia` ignora `limit` y `cursor`. Devuelve todas las tareas. No preocupa para el primer fin de semana.
- **Búsqueda.** `*_rules.sql:149`. El rechazo recomienda `texto`. El campo real es `text`.
- **Trabajo primero.** `index.ts:35` y `*_rules.sql:875–879`. Una tarea de Trabajo ya anotada para mañana pertenece al grupo 1. Claude solo recibe instrucciones de mirar el grupo 2. Debe mirar ambos.

### Despliegue en Supabase

| Punto | Resultado |
|---|---|
| `verify_jwt` | Correcto en `config.toml:373–375`. Comprobar que quedó aplicado en la función publicada. |
| Secretos | `index.ts:14–18` usa dos variables oficiales. `SUPABASE_SERVICE_ROLE_KEY` es una clave antigua todavía documentada. Verificar que esté disponible y activa. [Supabase](https://supabase.com/docs/guides/functions/secrets). |
| Registro | `config.toml:175,220,258` lo cierra localmente. Confirmar que **Allow new users to sign up** esté desactivado en el proyecto remoto. [Configuración de Auth](https://supabase.com/docs/guides/auth/general-configuration). |
| CORS | No lo añadiría ahora. Claude conecta desde los servidores de Anthropic, incluso desde el teléfono. [Documentación de Claude](https://support.claude.com/en/articles/11175166-get-started-with-custom-connectors-using-remote-mcp). |
| SDK y transporte | Streamable HTTP sin estado está bien elegido. El SDK 1.32.2 acepta hasta el protocolo `2025-11-25`. Comprobé que devuelve 400 con la cabecera de versión `2026-07-28`. Falta comprobar qué negocia Claude realmente. |

**No actualizaría el SDK a ciegas.** Primero probaría el conector publicado con Claude.

Si Jesús y Julio usan Claude Team o Enterprise, cuidado con compartir un conector configurado con una sola clave. Anthropic advierte que los miembros pueden compartir esa credencial. Cada persona necesita su propia identidad.

### Pruebas que sí añadiría

Solo las de riesgo alto:

1. Cliente oficial MCP que descubre y ejecuta las cinco herramientas.
2. Propuesta antes de medianoche y confirmación después, incluida la espera de un bloqueo.
3. Dos tareas distintas con el mismo `client_id`.
4. Clave revocada contra la función HTTP publicada y dos cuentas alternadas.
5. Completar, eliminar, recuperar y deshacer una elegida.

Los archivos `tests/concurrency/two_writers.psql:29–39` y `fake_now_locked.psql:22–31` imprimen `FAIL`, pero no necesariamente hacen fallar el proceso. Conviene lanzar una excepción cuando fallen.

## 4. Diferencias con los documentos

| Documento | Diferencia encontrada |
|---|---|
| Arquitectura, 336–341 | La confirmación no detecta todos los cruces de medianoche. Tampoco usa un único instante. |
| Arquitectura, 457–459 | La vista `dia` no tiene paginación. |
| Arquitectura, 470–478 | Las lecturas no traen `code` ni `message`. El esquema de salida tampoco describe los resultados completos. |
| Arquitectura, 513–517 | MCP permite activar una alarma. |
| Spec 01, 113–124 | Se mezcla `texto` con `text`. Algunos campos inválidos se ignoran. |
| Spec 01, 246–258 | Se construyeron las cinco herramientas antes de comprobar la conexión real desde Claude. Esa prueba sigue pendiente. |

La restricción de exclusión para las posiciones, en lugar del índice único descrito, me parece correcta. Permite reordenar dentro de una operación.

**Alcance de esta revisión.** Conté 99 comprobaciones pgTAP y 19 del conector. No pude ejecutar esas suites. Esta copia no tiene Docker disponible, PostgreSQL, `pg_prove` ni Deno. Sí ejecuté las pruebas aisladas del SDK descritas arriba. No comprobé la nube ni el teléfono. No edité nada.

## 5. Lo que está bien

1. No encontré una vía para leer o modificar datos ajenos desde la app o el conector.
2. Las funciones privadas, los permisos, RLS y la comprobación del dueño están bien planteados.
3. La clave tiene buena generación, huella SHA-256 y revocación. Los registros explícitos del conector no muestran datos privados.
4. El bloqueo por persona, las restricciones de horas y posiciones y el retroceso de lotes protegen bien los datos.
5. Los reintentos, la primera confirmación y la protección de `fake_now` resuelven bien los riesgos principales de la quinta auditoría.

**Mi recomendación para Jesús:** corregir los cuatro puntos, desplegar y probar la frase «ya terminé lo del banco, mueve lo de Víctor para mañana y dime qué hago ahora». Si funciona desde dos chats y pasa la prueba de privacidad, empezaría a usarlo este fin de semana.