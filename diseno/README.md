# Diseño de Isiteki v2 (Claude Design)

El diseño vive en un lienzo de Claude Design, privado de Jesús:
https://claude.ai/artifact/JkugCCsFjWuDvyPNtwy9u8

Esta carpeta guarda una copia de cómo quedó el 19 de diciembre de 2026.
La guía escrita está en [`../docs/04-diseno.md`](../docs/04-diseno.md).

- `capturas/`: una imagen por pantalla (36) y seis hojas `fila1` a
  `fila6` con varias juntas. `fila6` tiene las del 19 de diciembre en la
  noche: entrar con Google, el compañero de racha por invitación y
  conectar con Claude. Ya no existe la de entrar con correo y código.
- `auditorias/`: diecinueve informes, en orden.
  - `auditoria-codex.md` y `auditoria-claude.md`: revisaron la primera
    versión, de 14 pantallas. Casi todo lo que señalan ya está corregido.
  - `auditoria-codex-2.md`: Codex miró las 21 pantallas corregidas para
    simplificarlas.
  - `auditoria-codex-3.md`: auditoría completa, pantalla por pantalla, de
    las 23 simplificadas. Trae una nota del 1 al 10 para cada una. De ahí
    salió la versión de 29.
  - `auditoria-codex-4.md`: auditoría de todo (29 pantallas y todos los
    documentos) tras las reglas nuevas: una cosa a la vez y el hábito como
    tarea que se repite. No aprobó construir todavía. De sus correcciones
    salió la versión de 31. Después Jesús aclaró que la hora de un
    hábito es sugerida y se añadió una pantalla: son 32.
  - `auditoria-codex-5.md`: no mira pantallas. Revisa lo que nadie había
    revisado antes de programar: la spec 01, "la IA primero", la hora
    sugerida de los hábitos y las correcciones de la cuarta. Dijo que sí
    se puede empezar, con correcciones que ya están en los documentos.
  - `auditoria-codex-6.md`: revisión del **código** de la spec 01 (rama
    `spec/01-servicio`). Dijo que sí se puede usar el fin de semana, con
    cuatro arreglos.
  - `auditoria-codex-7.md`: revisión del código de la racha por
    invitación (rama `spec/02-racha`). No encontró cómo ver datos de otra
    persona. Pidió dos arreglos antes de invitar a alguien.
  - `auditoria-codex-8.md`: revisión de la **app Android** (rama
    `spec/03-app`, hasta `dc1e180`). Se puede seguir probando en local;
    pidió ocho arreglos antes de usarla con datos reales.
  - `auditoria-codex-9.md`: revisión de esos arreglos y de la alarma
    (hasta `baefac8`). Dos bien, seis a medias; todavía no con datos
    reales.
  - `auditoria-codex-10.md`: tercera revisión de la app (hasta
    `4999ed9`). Quedan sobre todo casos raros; la sesión de diseño
    separó lo que importa para el uso real de Jesús.
  - `auditoria-codex-11.md`: cuarta revisión (hasta `dc86c73`). La copia
    para abrir sin internet puede hacer que una tarea vaya al día
    equivocado.
  - `auditoria-codex-12.md`: quinta revisión (hasta `c69ba30`). Queda un
    arreglo de una línea; después, recomienda empezar a usarla con una
    sola cuenta.
  - `auditoria-codex-13.md`: revisión con la nube ya creada y la alarma de
    tareas (rama `spec/05-alarma-tarea`, hasta `92c8910`). Nada nuevo que
    abra datos de otra cuenta; un problema grave en la alarma con el
    teléfono bloqueado.
  - `auditoria-codex-14.md`: la alarma también para lo que anota Claude
    (hasta `2a1dae2`). Los dos problemas del teléfono siguen sin
    arreglar.
  - `auditoria-codex-15.md`: búsqueda exacta cada 15 minutos (hasta
    `86b9375`). Sin fugas nuevas; preocupa la batería; los dos problemas
    del teléfono siguen.
  - `auditoria-codex-16.md`: los arreglos del 23 de diciembre y el PR
    `develop` → `main` (hasta `3a2f437`). Los dos problemas del teléfono
    quedaron resueltos; queda un cruce de cuentas con dos pantallas
    abiertas.
  - `auditoria-codex-17.md`: la spec 08, entrega A: escribir una tarea en
    una línea (hasta `2bd46c0`). Un aviso de cruce puede verlo la
    siguiente cuenta del mismo teléfono.
  - `auditoria-codex-18.md`: spec 08 partes B y D y spec 09, modo enfoque
    y captura desde cualquier app (hasta `21c81fd`, igual a `develop`).
    Resuelto lo de dos pantallas; quedan fugas en el mismo teléfono y
    sobre la pantalla de bloqueo.
  - El resumen de todas y qué se hizo con cada cosa está en
    [`../docs/AUDITORIA.md`](../docs/AUDITORIA.md).
- `fuente/`: el programa que dibuja las pantallas. Son cuatro capas:
  `gen.py` (la base), `gen2.py` (correcciones de las primeras auditorías),
  `gen3.py` (la simplificación y las correcciones de la última auditoría)
  y `gen4.py` (Google, compañero de racha y conectar con Claude). Para
  generarlas todas: `python3 gen4.py`.
  Escribe en una carpeta `canvas/` al lado de `fuente/`. `shots3.sh` saca
  las capturas con Chrome.

Estilo elegido por Jesús: "Tarjetas suaves" (fondo gris claro, tarjetas
blancas redondeadas, color e ícono por área, letra Plus Jakarta Sans) con
barra de abajo plana. Solo modo claro por ahora.

El prototipo anterior (`prototipo/`) quedó descartado.
