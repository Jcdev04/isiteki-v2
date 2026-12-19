# 4. Diseño

Cómo se ve Isiteki v2. Borrador para discutir con Codex. Jesús pidió
(2026-12-19): blanco y negro, modo claro y modo oscuro, íconos con
importancia, todo fácil de leer, y que la racha tenga su propio apartado.

## Principios

1. **Se lee de un vistazo.** Si hay que acercar el teléfono, está mal.
2. **Blanco y negro.** La interfaz no tiene color. El único color es el de
   las áreas.
3. **Una cosa grande por pantalla.** En Hoy, lo primero. En Racha, el
   número. En Semana, el día de hoy.
4. **Ícono y palabra juntos.** Ningún botón importante es solo un ícono.
5. **Una mano.** Lo que se toca está abajo y mide por lo menos 48 dp.
6. **Claro y oscuro valen lo mismo.** Se diseña cada pantalla en los dos.

## De dónde sale

Jesús dio tres caminos posibles. Se toma un poco de dos:

| Referencia | Qué se toma | Qué no |
|---|---|---|
| **shadcn/ui** (tema neutral) | La paleta de grises, la sobriedad, bordes finos en vez de sombras | Es para web: no se usa su código |
| **Tindivo Android** (`core/designsystem`) | La tipografía Geist, los íconos Tabler y la forma de organizar el diseño en pocos archivos | El naranja de marca y que solo tiene modo claro |
| **Isiteki anterior** | La idea de blanco y negro | El aire de ciencia ficción, los brillos y que solo era oscuro |

## Colores

### Interfaz

| Uso | Claro | Oscuro |
|---|---|---|
| Fondo | `#FFFFFF` | `#0A0A0A` |
| Superficie (tarjetas, campo de captura) | `#F5F5F5` | `#171717` |
| Borde | `#E5E5E5` | `#262626` |
| Texto | `#0A0A0A` | `#FAFAFA` |
| Texto secundario | `#525252` | `#A3A3A3` |
| Texto tenue (pistas) | `#737373` | `#8C8C8C` |
| Botón principal | fondo `#0A0A0A`, texto `#FFFFFF` | fondo `#FAFAFA`, texto `#0A0A0A` |

No hay verde de éxito ni rojo de error. Un check y una palabra bastan.

### Áreas

El único color del producto. Cada área tiene **color e ícono**, para que
no dependa solo del color.

| Área | Ícono | Claro | Oscuro |
|---|---|---|---|
| Trabajo | maletín | `#2563EB` | `#60A5FA` |
| Tindivo | cohete | `#EA580C` | `#FB923C` |
| Finanzas | moneda | `#16A34A` | `#4ADE80` |
| Personal | persona | `#7C3AED` | `#A78BFA` |
| Sin área | — | `#737373` | `#8C8C8C` |

El color aparece en tres sitios y en ninguno más: la barra a la izquierda
de cada tarea, la estrella de una misión y la barra de avance de Semana.

## Tipografía

Una sola familia: **Geist** (la misma de Tindivo).

| Uso | Tamaño | Peso |
|---|---|---|
| Número de la racha | 64 sp | 600 |
| Lo primero | 24 sp | 600 |
| Título de pantalla | 20 sp | 600 |
| Tarea | 16 sp | 400 |
| Secundario (fechas, contadores) | 14 sp | 400 |
| Etiqueta de pestaña | 13 sp | 500 |

Nada por debajo de 13 sp. Respeta el tamaño de letra del sistema.

## Íconos

Familia **Tabler**, de línea, 24 dp, mismo grosor en todos.

| Qué | Ícono |
|---|---|
| Hoy | sol |
| Inbox | bandeja |
| Semana | calendario |
| Racha | llama |
| Misión | bandera |
| Capturar | más |
| Hecha | check en círculo |
| Otro día | calendario con más |
| Hoy no | flecha de regreso |
| Eliminar | papelera |
| Alarma | despertador |

Las cuatro pestañas llevan ícono y palabra. La pestaña activa se marca con
el ícono relleno y el texto en negro; las demás en texto secundario.

## Piezas

Pocas, y siempre las mismas:

- **Fila de tarea:** círculo para completar, barra de color del área, texto.
  Alto mínimo 56 dp.
- **Botón principal:** uno por pantalla como máximo. Alto 52 dp, ancho
  completo.
- **Botón secundario:** borde fino, sin relleno.
- **Chip:** ícono y texto, para áreas y días.
- **Hoja inferior:** para "Otro día" y elegir área.
- **Barra de pestañas:** cuatro, con ícono y palabra.
- **Campo de captura:** siempre abajo, sobre la barra de pestañas.

Esquinas de 12 dp en piezas y 16 dp en tarjetas. Bordes de 1 dp, sin
sombras. Espacios de 16 y 24 dp.

## Movimiento

- Completar una tarea: el círculo se llena y aparece el check, 200 ms, con
  vibración corta.
- La racha sube: el número cambia rodando hacia arriba.
- Nada más se mueve.

## El apartado Racha

Cuarta pestaña. Es donde la racha tiene importancia y donde queda
registrado quién cumplió.

```
 Racha

            (llama)
              6
         días juntos
       Mejor racha: 14

 Mañana · jueves 24
 ✓  Jesús    confirmó 9:42 pm
 …  Julio    pendiente · vence 11:59 pm

 Últimos 14 días
 ● ● ● ● ● ● ○ ● ● ● ● ● ● ◐

 Registro
 Mié 23   Jesús 9:42 pm · Julio 10:15 pm      ✓
 Mar 22   Jesús 8:10 pm · Julio 11:50 pm      ✓
 Lun 21   Julio no confirmó              se reinició
```

- **El número grande** es la racha. Debajo, la mejor que han tenido.
- **El bloque de mañana** dice quién ya confirmó y a qué hora, y quién
  falta. Es lo que Jesús pidió: que quede marcado "Jesús ha completado".
- **Últimos 14 días:** un punto por día. Lleno si cumplieron los dos, vacío
  si se perdió, medio si es el día en curso.
- **Registro:** por día, la hora en que confirmó cada uno, o quién falló.
- Nunca muestra tareas. Solo si confirmó y cuándo.

En Hoy queda un resumen de una línea (llama, número y el estado de los
dos) que al tocarlo abre Racha.

### Avisar al otro

Jesús quiere que llegue un aviso cuando el otro cumple. Eso necesita
notificaciones push, que en Android pasan por Firebase: es un trámite
aparte. **Por ahora no se construye.** En su lugar:

- Queda registrado en Racha, que se actualiza al abrir la app.
- La pantalla de la alarma de planificar dice "Julio ya confirmó" cuando es
  así. Cuesta casi nada, porque la alarma ya consulta al servicio antes de
  sonar, y es justo el momento en que ese dato empuja.

El aviso push es lo primero a agregar después de la semana de uso.

## Lo que no se hace

Degradados, sombras, brillos, ilustraciones, más de un color de acento,
texto por debajo de 13 sp, íconos sin palabra en acciones importantes,
animaciones decorativas.

## Entregable de diseño antes de programar Android

Un prototipo navegable de todas las pantallas, en tamaño de teléfono, con
datos de ejemplo y un interruptor de claro y oscuro. Jesús lo aprueba ahí y
ese prototipo es la referencia para construir la app.
