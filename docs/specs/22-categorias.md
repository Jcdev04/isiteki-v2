# Spec 22 · Más categorías, con íconos propios

**Estado:** en el backlog. Pedida por Jesús el 1 de enero de 2027. Sin construir. Va después de la spec 21.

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

## Lo que hay que tocar

- **Base:** la función que guarda áreas rechaza la séptima, y la tabla solo acepta 6 colores y 6 íconos. Pide una
  migración nueva, con copia de los datos antes.
- **App:** el límite en `Areas.kt`, más colores y más íconos.
- **Conector:** los mismos colores e íconos.
- Una app anterior debe poder mostrar un ícono que no conoce.

## Por decidir

Si las categorías de hoy se renombran o se crean las diez desde cero.
