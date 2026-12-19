# Prototipo de diseño · Isiteki v2

> **Descartado (2026-12-19).** Jesús vio este prototipo y no le gustó. El
> diseño vigente está en [`../diseno/`](../diseno/README.md) y la guía en
> [`../docs/04-diseno.md`](../docs/04-diseno.md). Esto queda como historial.

Sirve para una sola cosa: que Jesús apruebe **cómo se ve** la app antes de
programarla en Android. Es HTML, CSS y JavaScript con datos de ejemplo. No
hay servidor ni cuenta: nada sale de tu navegador. Es desechable, no es el
inicio de la app.

Sigue `docs/04-diseno.md`. Donde la guía no alcanzó, está anotado abajo en
"Dudas de diseño".

## Cómo abrirlo

**En la computadora:** doble clic en `index.html`. Se ve dentro de un marco
de teléfono.

**En el teléfono (lo más fácil):** mándate el archivo
`isiteki-telefono.html` (WhatsApp, Drive o correo) y ábrelo con Chrome. Es
el mismo prototipo en un solo archivo, con la letra incluida.

**En el teléfono, por wifi:** con la Mac y el teléfono en la misma red,
dentro de esta carpeta:

```bash
python3 -m http.server 8000
```

```bash
ipconfig getifaddr en0
```

El segundo comando te da un número como `192.168.1.20`. En el teléfono
abre `http://192.168.1.20:8000`. Para apagarlo: Ctrl + C.

Si cambias `app.js` o `styles.css`, rehaz el archivo único con
`node prototipo/empaquetar.js`.

## Cómo está armado el ejemplo

- **Hoy siempre es miércoles 23 de diciembre de 2026**, igual que los
  dibujos de la guía. La racha va en 6 días y Julio ya confirmó su mañana.
- Lo que hagas se guarda en el navegador. Para empezar de nuevo:
  **Estados → Volver a los datos de ejemplo**.
- La barra gris de arriba ("Prototipo") no es parte de la app. Tiene el
  interruptor **Claro / Oscuro** y el botón **Estados**.

## Qué probar

1. **Qué hago primero.** Abre y mira Hoy tres segundos.
2. **Capturar.** Escribe abajo y toca Guardar. Cae al Inbox.
3. **Completar y deshacer.** Toca "Hecha" o el círculo de una tarea. Abajo
   sale "Deshacer" unos segundos.
4. **Mandar a otro día.** En Inbox toca "Otro día". En Hoy, mantén
   presionada una tarea (en la computadora: clic derecho).
5. **Imprevisto con el plan lleno.** En Inbox toca "Hoy" y elige cuál sale.
6. **Confirmar mañana.** Hoy → "Mañana sin planificar" → "Confirmar mi
   día". Te lleva a Racha y el número sube de 6 a 7.

**Estados** deja armado cada caso para revisarlo: Julio confirmó o
pendiente, racha reiniciada, Inbox vacío o con veinte, día lleno, listo por
hoy, hoy sin planificar, título muy largo, misión vencida o de hoy, sin
conexión, y las pantallas de alarma, entrar y ajustes.

## Dudas de diseño

Cosas que la guía no decía o que al verlas en pantalla conviene decidir.
Cada una dice qué hice y qué propongo.

1. **Cómo se completa "Lo primero".** La guía dibuja la tarjeta sin
   círculo. Puse un botón "Hecha" con su ícono, que además es el único
   botón principal de Hoy. *Propongo* dejarlo así y escribirlo en la guía.
   La otra opción es un círculo como en las demás filas.
2. **Racha cuando falta Jesús.** La guía solo dibuja el caso ya confirmado.
   Agregué el botón "Planificar mañana". *Propongo* aceptarlo.
3. **Columna de fecha en "Últimos días".** A 64 dp, "Dom 20" en seminegrita
   choca con las horas. La hice de 72 dp solo en Racha. *Propongo* anotar
   72 en la guía.
4. **Cambiar el área en el Inbox.** La spec dice "tocar el punto de color",
   pero la guía cambió el punto por una barra de 4 dp, que no parece
   botón. Hice la barra tocable y puse una pista al final del Inbox.
   *Propongo* un chip con ícono y nombre del área en cada tarea, o al menos
   en las que están "Sin área".
5. **Mantener presionada una tarea.** Funciona, pero nadie lo descubre
   solo. *Propongo* que tocar el texto de la tarea abra la misma hoja
   ("Al Inbox", "Otro día").
6. **Sacar una elegida sin moverla de día.** La spec no dice cómo. Puse
   "Quitar" al lado de cada elegida. *Propongo* sumarlo a la spec 03.
7. **Botones Hoy · Mañana · Otro día.** Con contorno, veinte tareas se
   veían como una rejilla. Los dejé con relleno de superficie y sin
   contorno. En oscuro el relleno se nota poco, pero el ícono y la palabra
   se leen. *Propongo* aprobarlo viéndolo con "Veinte pendientes".
8. **Íconos que la guía no lista.** Usé amanecer para "Mañana", engranaje
   para Ajustes y wifi tachado para "sin conexión", todos de Tabler.
   *Propongo* agregarlos a la tabla de íconos.
9. **Dónde se entra a Ajustes.** La guía no lo dice. Puse un engranaje
   arriba a la derecha en Hoy, sin palabra porque no es una acción
   importante. *Propongo* confirmarlo.
10. **Días pasados en Semana.** Tres tareas tachadas por día pesan y
    empujan "hoy" hacia abajo. Lo dejé como dice la guía y al abrir Semana
    hago que hoy quede a la vista. *Propongo* que un día pasado sea una
    sola línea ("6 hechas" con sus colores).
11. **Hoy resaltado en Semana, en oscuro.** La superficie `#171717` sobre
    `#0A0A0A` se nota menos que en claro. Lo dejé como dice la guía.
    *Propongo* mirarlo en el teléfono; si no alcanza, sumar un contorno.
12. **Al confirmar mañana te lleva a Racha.** La guía dice que el número
    rueda, pero no dónde. *Propongo* mantenerlo: es la recompensa.
13. **Pantalla de la alarma.** La guía no la dibuja. Puse la hora a 64 sp,
    como el número de la racha. *Propongo* confirmarlo.
14. **Imprevisto en cuatro toques.** Capturar, ir a Inbox, "Hoy", elegir
    cuál sale. *Propongo* que el aviso "Guardada en el Inbox" traiga un
    botón "Hoy". Es de producto, no solo de diseño.
15. **Título muy largo.** La guía no lo define. En la tarjeta corto a 4
    líneas, en las filas a 2 y en Semana a 1.

## Qué no hace

Alarmas de verdad, sonido, el teclado nativo, deslizar con la suavidad de
Android y la conexión real. Eso se valida después, en la app.

## Archivos

| Archivo | Qué es |
|---|---|
| `index.html` | La página |
| `styles.css` | Colores, letra y piezas de la guía |
| `app.js` | Datos de ejemplo, pantallas y reglas |
| `fonts/` | Geist (licencia libre, incluida) |
| `empaquetar.js` | Arma `isiteki-telefono.html` |
| `isiteki-telefono.html` | Todo en un archivo, para el teléfono |

Los íconos son trazos de Tabler (licencia MIT) copiados dentro de `app.js`.
