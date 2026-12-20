# Registro de pruebas

Qué se probó, cómo y qué salió. Se actualiza cada vez que se corre algo.
Todo se prueba **en local** (Supabase en Docker y el emulador de Android),
con personas ficticias. Nada de esto toca datos reales.

Rama: `spec/03-app` · Última pasada: 2026-12-19, 11:50 pm.

## Resumen

| Qué | Cómo | Resultado |
|---|---|---|
| Reglas del servicio | `supabase test db` (7 archivos) | 171 de 171 pasan |
| Actualizar una base que ya existe, sin reiniciarla | base en la spec 02 + `supabase migration up` + las 171 | pasan |
| Dos escrituras a la vez | `supabase/tests/concurrency/two_writers.psql` | 3 de 3 |
| El reloj de pruebas no se puede usar desde fuera | `concurrency/fake_now_locked.psql` | 2 de 2 |
| Dos personas aceptan el mismo código | `concurrency/two_accepts.psql` | 4 de 4 |
| Dos "Crear mi clave" a la vez | `concurrency/two_keys.psql` | 4 de 4, queda una sola clave |
| Conector (MCP) de punta a punta | `supabase/functions/mcp/smoke.mjs` | todo ok |
| Conector con el cliente oficial de MCP | `tools/mcp-client-check.mjs` | todo ok |
| Una clave en la dirección web se rechaza | `tools/key-in-url-check.mjs` | 2 de 2, clave anulada después |
| **La app y el conector ven lo mismo** | `tools/app-mcp-check.mjs` | 10 de 10 |
| Cuándo suena la alarma | `./gradlew :app:testDebugUnitTest` (10 pruebas) | 10 de 10 |
| App en el emulador, a mano | ver abajo | 31 probadas, 6 sin probar |
| App en una tablet real (Samsung SM-T733), por cable | ver abajo | abre, entra y carga; se ve centrada |

Las pruebas del conector se repitieron **después** del último cambio del
servicio.

## La app y el conector (MCP)

`tools/app-mcp-check.mjs` hace lo que hace la app y luego lo que haría
Claude, con la misma cuenta ficticia:

1. La app entra. **ok**
2. La app crea una clave ("Crear mi clave"). **ok**
3. Claude agrega una tarea con esa clave. **ok**
4. La app la ve en el Inbox. **ok**
5. La app la anota para mañana. **ok**
6. Claude la ve en ese día. **ok**
7. La app la marca hecha. **ok**
8. Claude la ve hecha. **ok**
9. Los dos lados dan la misma racha. **ok**
10. Crear otra clave anula la anterior (401). **ok**

**Lo que esto no prueba:** Claude de verdad (la app de Claude en el
teléfono o en la PC) conectado al conector. Eso necesita una dirección
pública, y por ahora todo es local.

## La app en el emulador, a mano

Teléfono emulado de 1080 × 2400, contra el servicio en Docker. Después de
cada paso se leyó la pantalla y, donde aplica, se miró la base.

### Probado

| # | Qué | Resultado |
|---|---|---|
| 1 | Entrar con la cuenta de prueba | ok |
| 2 | Capturar varias tareas seguidas desde el campo de abajo | ok, quedan en el Inbox |
| 3 | Inbox: "Mañana" | ok, queda anotada para mañana |
| 4 | Inbox: "Otro día" abre ¿Cuándo?; elegir un día y guardar | ok |
| 5 | Tocar una tarea abre sus acciones | ok |
| 6 | Cambiar área (se ven las cuatro con su color e ícono) | ok |
| 7 | Planificar mañana: vienen elegidas las anotadas; elegir una del Inbox; confirmar | ok, quedan en orden y lleva a Racha |
| 8 | Racha: el número sube a 1 y dice la hora en que confirmé | ok |
| 9 | Planificar hoy y confirmar | ok |
| 10 | "Hecha" en lo primero | ok, sale "Listo por hoy" |
| 11 | "Deshacer" después de "Hecha" | ok, vuelve a estar pendiente |
| 12 | Inbox "Hoy" con el plan lleno: sale "¿Qué tarea reemplazas?"; "Sacar" | ok, entra en el lugar 1 y la que sale queda anotada para hoy |
| 13 | Eliminar y "Deshacer" | ok, en la base se ven las dos operaciones |
| 14 | "Para después, sin fecha" y, desde esa lista, "Al Inbox" | ok |
| 15 | Poner hora a una tarea (9:00 am, 1 hora) | ok |
| 16 | Poner la misma hora a otra tarea | ok: el servicio la rechaza y no se guarda |
| 17 | Quitar hora | ok |
| 18 | Cambiar el nombre | ok |
| 19 | Perfil: "Invitar" muestra un código | ok |
| 20 | Con la otra cuenta: "Tengo un código" y aceptar | ok, queda "Racha con" la otra persona |
| 21 | "Salir de la racha" (pregunta antes) | ok, vuelve a "Sin compañero" |
| 22 | "Mañana descanso" (pregunta antes) | ok, Racha dice "Mañana descanso" y cuenta |
| 23 | Perfil: "Crear mi clave" | ok, se ve una vez |
| 24 | Capturar en modo avión, **cerrar la app a la fuerza**, volver a tener red y abrir | ok: 0 guardadas sin red, 1 al volver, sin repetir |
| 25 | Confirmar mañana en modo avión | ok: "Sin conexión. Tu plan todavía no se confirmó." y botón "Esperando conexión"; en la base, sin confirmar |
| 26 | Volver a tener red y "Reintentar" | ok: confirma, lleva a Racha, y en la base hay un solo pedido |

| 27 | Alarma a su hora con mañana **ya confirmado** | ok: no suena y queda puesta para el día siguiente |
| 28 | Alarma a su hora con mañana **sin confirmar** | ok: suena con "Hora de planificar mañana" |
| 29 | Tocar el aviso abre la pantalla amarilla con la hora | ok |
| 30 | A las 11:47 pm no ofrece "Recordarme en 30 minutos" | ok |
| 31 | "Planificar ahora" abre el día que tocaba y calla la alarma | ok |

### En la tablet real

Samsung SM-T733 conectada por cable (`adb reverse`), con la cuenta
ficticia. Abre, entra y carga Hoy. En pantalla ancha la app queda como
una columna de 600 al centro. No se repitió ahí el recorrido completo.

### Sin probar todavía

| # | Qué | Por qué |
|---|---|---|
| 4 | La alarma con el teléfono bloqueado (pantalla completa) | En el emulador se probó desbloqueado: sale como aviso arriba |
| 5 | La alarma después de reiniciar el teléfono | Falta reiniciar un dispositivo con la sesión abierta |
| 6 | La alarma sin conexión, y que vuelva a sonar a los 30 minutos | El código está; falta provocarlo |
| 1 | "No pudimos comprobar la confirmación." (el pedido salió y se perdió la respuesta) | Hay que cortar la red justo a mitad del pedido. El código está; falta provocarlo |
| 2 | Volver la conexión pasada la medianoche | Hay que cambiar la hora del teléfono |
| 3 | Teléfono angosto (360 de ancho) y títulos largos | Falta un emulador de ese tamaño |

### No se puede probar en local

- Entrar con Google: necesita un proyecto de Google y el servicio en la nube.
- Claude de verdad conectado al conector: necesita una dirección pública.

## Fallos encontrados al probar, ya corregidos

| Fallo | Arreglo |
|---|---|
| Al cerrar sesión y entrar con otra cuenta, se seguía viendo el código y la clave de la persona anterior | Al salir, la app olvida todo lo de esa persona y corta los pedidos en curso. La clave se olvida al salir de Perfil |
| Al terminar todo lo elegido decía "Hoy sin plan" en vez de "Listo por hoy" | La app usa el estado que da el servicio |
| A una persona nueva la racha le mostraba siete días como "Se reinició" | El servicio ya no devuelve días anteriores a la cuenta |
| El campo de "Tengo un código" no recibía el texto | El campo toma el foco al abrirse |
| Una prueba de la racha contaba parejas de toda la base | Cuenta solo las de sus personas ficticias |
| El aviso "Sin conexión" se apagaba solo aunque nada hubiera llegado | Solo se apaga cuando un pedido llega de verdad |
| La entrada por correo estaba apagada en el servicio local | Prendida solo en local, para las cuentas ficticias |

## Arreglos de la revisión 8 de Codex

| # | Qué pedía | Estado |
|---|---|---|
| 1 | Pedidos en curso al cerrar sesión | Hecho: se cancelan, y una respuesta de una sesión anterior se descarta |
| 2 | Dos "Crear mi clave" a la vez | Hecho y probado con dos conexiones |
| 3 | La captura se guarda primero y se envía después | Hecho y probado cerrando la app a la fuerza |
| 4 | Un solo envío a la vez; quitar solo la que se envió; si se rechaza, avisar con el texto | Hecho. El rechazo no se provocó en pantalla |
| 5 | Cola por cuenta; no cerrar sesión por un fallo pasajero | Hecho. No probado en pantalla |
| 6 | Cuentas de prueba solo en la versión de pruebas; lo local no va a la nube | Hecho: el código vive en `src/debug`; avisos en `supabase/README.md` |
| 7 | Confirmar con mala conexión | Hecho; probado el caso "sin conexión", falta el de "respuesta perdida" |
| 8 | No editar migraciones ya aplicadas | Hecho: los cambios pasaron a la migración nueva; probada la actualización sin reiniciar |

## Incidentes de la sesión de pruebas

- **Comandos en un dispositivo equivocado.** El emulador se cerró y una
  tablet real quedó conectada; una tanda de comandos de prueba cayó en
  ella (modo avión prendido y apagado, un toque, dos textos, Inicio).
  Desde entonces los comandos van fijados al emulador (`-s emulator-5554`).
- **Una clave de prueba salió en el registro de la sesión.** Era de la
  cuenta ficticia local. Se anuló en el momento. Las herramientas de
  prueba ya no imprimen claves.

## Cómo repetir todo

Desde la raíz del repositorio, con Docker abierto:

```
supabase start
supabase db reset --local        # borra la base LOCAL y la arma de nuevo
supabase test db
supabase functions serve mcp     # en otra ventana
node tools/app-mcp-check.mjs http://127.0.0.1:55321 <clave anon local>
```

Las pruebas del conector con claves desechables y las de conexiones
reales están explicadas en `supabase/README.md`.
