# Spec 21 · Cada pantalla con su carácter

**Estado:** pedida por Jesús el 1 de enero de 2027. Hecha en la app 0.10.0. Sin cambios en la base ni en el conector.
Propuesta y correcciones de Fable; dibujos de Codex.

**Por qué:** al anotar, la caja y el teclado tapaban más de la mitad y no se veía lo escrito. Hoy abrumaba. Las cuatro
pantallas parecían la misma.

## 1. Anotar viendo lo que se anota

- La lista baja sola a la nota recién escrita y la ilumina 2,5 segundos. También sin internet.
- Mientras se escribe se esconden la meta, los dibujos y las vistas. Los botones van en una sola fila que se desliza.
- Un Enter doble guarda una sola vez.

## 2. Hoy, más liviano

- La meta ocupa una línea: círculos, frase corta y "Enfocar". La frase de la tarde sale solo cuando toca.
- **Se ven todas las tareas.** Primero las elegidas; después, bajo "Lo demás · 6", el resto. Reemplaza el grupo
  cerrado de la spec 20.
- Prioridad, Hora y Calendario pasan de un ícono arriba a una fila sobre las tareas.
- "Ver lo que hice en 7 días" salió de Hoy. Está en Perfil → Historial.

## 3. La prioridad es un color

El círculo se llena de rojo (urgente), naranja (alta) o amarillo (media). Normal queda vacío. Ya no dice "P1". El lector
de pantalla sí la dice.

## 4. Teki y los colores

Teki es un robot de bolsillo que carga el anillo de las tareas.

- Hoy es azul, Inbox morado, Semana turquesa y Racha dorada: el fondo y la pestaña.
- Un solo Teki por pantalla, quieto, y nunca dentro de una fila. Al cumplir la meta, el de Hoy celebra.
- Los dibujos van dentro de la app (17 a 35 KB cada uno) y se preparan al abrirla. No se bajan de internet.
- Con letra grande no salen en el encabezado: el sitio es para las palabras.

## 5. Semana y calendario

- Semana dice cuál es: "Esta semana", "La pasada", "En 2 semanas". Se cambia con las flechas o deslizando.
- El calendario baja solo a la hora actual. Tres horas vacías o más son una línea: "Libre hasta las 5 pm".
- Con tres tareas a la misma hora, cada bloque muestra un punto de su prioridad y el título.
