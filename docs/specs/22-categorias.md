# Spec 22 · Más categorías, con íconos propios

**Estado:** construida el 2 de enero de 2027, app 0.11.0. Pedida por Jesús el 1 de enero.

## Qué pidió

- **Quitar el límite de 6.** La app recomienda entre 6 y 10 activas, pero no obliga.
- **Íconos bonitos, minimalistas y modernos**, acordes a la letra y a Teki.
- Diez categorías:

| Categoría | Qué incluye |
|---|---|
| Trabajo | Empleo y responsabilidades laborales |
| Tindivo | Operaciones, desarrollo y estrategia |
| Carrera profesional | Ingeniería de software, inglés y postulaciones |
| Universidad | Cursos, trabajos y evaluaciones |
| Finanzas | Presupuestos, pagos, compras y ahorro |
| Hogar | Reparaciones, limpieza e independencia |
| Salud | Ejercicio, descanso y cuidado personal |
| Aprendizaje | Lectura, negocios y desarrollo intelectual |
| Creación | Música, escritura y contenido |
| Relaciones | Familia, pareja, amistades y experiencias |

## Cómo quedó

- **Sin límite que se note.** El servicio solo para en 30, por si un error se repite. La app dice "Entre 6 y 10 es lo más
  cómodo" y no obliga.
- **Cuatro colores más** (celeste, oliva, café, fucsia): las diez categorías tienen cada una el suyo.
- **Doce íconos más**, 18 en total: una línea redondeada como la letra, sobre su propia forma en un tono suave. Uno es un
  robot, por Teki. Se dibujan con código: no pesan ni cargan.
- **Ideas para agregar**, en Perfil → Áreas: las categorías que la persona aún no tiene, con su color y su ícono puestos.
  Con diez áreas ya no se ofrecen más. Tindivo no está entre las ideas: es de Jesús.
- **Al anotar:** cada área sale con su ícono; si son más de 6, en dos filas que se deslizan juntas.
- **Las áreas que Jesús tenía:** Bienestar pasa a Salud y Crecimiento a Aprendizaje, con sus tareas. "Vida personal" se
  queda como está: lo suyo puede ser de Hogar o de Relaciones, y eso lo decide él.

## Cambio del 2 de enero: de 11 a 6

Jesús pidió una opinión y aceptó bajar. De sus 12 tareas, 9 no tenían área y las otras 3 eran de Trabajo: varias áreas se
parecían tanto que elegir costaba más que anotar. Esto manda sobre lo de arriba.

- **Las suyas:** Trabajo, Tindivo, Finanzas, Estudios (universidad, carrera y aprendizaje), Hogar y Personal (salud,
  relaciones y creación). Las que se fueron no tenían tareas.
- **La app recomienda entre 5 y 7.** Sigue sin límite, y los colores e íconos nuevos se quedan.
- **Ideas para agregar:** Trabajo, Estudios, Finanzas, Hogar, Salud y Personal. Con siete áreas ya no ofrece más.
- **Para sumar otra:** cuando haya unas 5 tareas que no caben en ninguna.

## Lo que se tocó

- **Base:** la función que guarda áreas rechazaba la séptima, y la tabla solo aceptaba 6 colores y 6 íconos. Migración
  `20270101000200_more_areas.sql`, con copia de los datos antes.
- **App:** el límite en `Areas.kt`, más colores y más íconos.
- **Conector:** los mismos colores e íconos.
- Una app anterior muestra una etiqueta gris donde no conoce el ícono o el color.
