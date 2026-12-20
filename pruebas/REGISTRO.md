# Registro de pruebas

Qué se probó, cómo y qué salió. Se actualiza cada vez que se corre algo.
Todo se prueba **en local** (Supabase en Docker y el emulador de Android),
con personas ficticias. Nada de esto toca datos reales.

Rama: `spec/03-app` · Última pasada: 2026-12-19, noche.

## Resumen

| Qué | Cómo | Resultado |
|---|---|---|
| Reglas del servicio | `supabase test db` (7 archivos) | 171 de 171 pasan |
| Dos escrituras a la vez | `supabase/tests/concurrency/two_writers.psql` | 3 de 3 |
| El reloj de pruebas no se puede usar desde fuera | `concurrency/fake_now_locked.psql` | 2 de 2 |
| Dos personas aceptan el mismo código | `concurrency/two_accepts.psql` | 4 de 4 |
| Conector (MCP) de punta a punta | `supabase/functions/mcp/smoke.mjs` | todo ok |
| Conector con el cliente oficial de MCP | `tools/mcp-client-check.mjs` | todo ok |
| Una clave en la dirección web se rechaza | `tools/key-in-url-check.mjs` | 2 de 2, clave anulada después |
| **La app y el conector ven lo mismo** | `tools/app-mcp-check.mjs` | 10 de 10 |
| App en el emulador, a mano | ver abajo | 14 probadas, 9 sin probar |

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
cada paso se miró la pantalla y, donde aplica, la base.

### Probado

| # | Qué | Resultado |
|---|---|---|
| 1 | Entrar con la cuenta de prueba | ok |
| 2 | Capturar tres tareas seguidas desde el campo de abajo | ok, quedan en el Inbox |
| 3 | Inbox: "Mañana" en dos tareas | ok, quedan anotadas para mañana |
| 4 | Inbox: "Otro día" abre ¿Cuándo?; elegir un día y guardar | ok |
| 5 | Tocar una tarea abre sus acciones | ok |
| 6 | Cambiar área (se ven las cuatro con su color e ícono) | ok |
| 7 | Planificar mañana: vienen elegidas las anotadas; elegir una del Inbox; confirmar | ok, 3 elegidas en orden y lleva a Racha |
| 8 | Racha: el número sube a 1 y dice la hora en que confirmé | ok |
| 9 | Planificar hoy y confirmar con una tarea | ok |
| 10 | "Hecha" en lo primero | ok, sale "Listo por hoy" |
| 11 | Perfil: "Invitar" muestra un código | ok |
| 12 | Con la otra cuenta: "Tengo un código" y aceptar | ok, queda "Racha con Jesús" y ve que Jesús ya confirmó |
| 13 | Perfil: "Crear mi clave" | ok, se ve una vez |
| 14 | Capturar dos tareas en modo avión y volver a tener red | ok, 0 guardadas sin red y 2 al volver, sin repetir |

### Sin probar todavía

| # | Qué |
|---|---|
| 1 | Poner, cambiar y quitar la hora de una tarea |
| 2 | Reemplazar una tarea con el plan lleno desde el Inbox |
| 3 | "Mañana descanso" |
| 4 | Eliminar y "Deshacer" |
| 5 | "Deshacer" después de marcar hecha |
| 6 | Salir de la racha |
| 7 | Cambiar el nombre |
| 8 | Para después: "Al Inbox" y "Poner fecha" |
| 9 | Teléfono angosto (360 de ancho) y títulos largos |

### No se puede probar en local

- Entrar con Google: necesita un proyecto de Google y el servicio en la nube.
- Claude de verdad conectado al conector: necesita una dirección pública.

## Fallos encontrados al probar, ya corregidos

| Fallo | Arreglo |
|---|---|
| Al cerrar sesión y entrar con otra cuenta, se seguía viendo el código y la clave de la persona anterior | Al salir, la app olvida todo lo de esa persona. La clave se olvida al salir de Perfil |
| Al terminar todo lo elegido decía "Hoy sin plan" en vez de "Listo por hoy" | La app usa el estado que da el servicio |
| A una persona nueva la racha le mostraba siete días como "Se reinició" | El servicio ya no devuelve días anteriores a la cuenta |
| El campo de "Tengo un código" no recibía el texto | El campo toma el foco al abrirse |
| Una prueba de la racha contaba parejas de toda la base | Cuenta solo las de sus personas ficticias |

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
