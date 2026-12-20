## 1. Veredicto

**Todavía no usaría tareas reales. Queda un fallo importante.**  
Al volver a la app al día siguiente, Jesús todavía puede guardar una tarea en la fecha equivocada.  
Los demás riesgos son menores o requieren situaciones cada vez más raras.

## 2. Estado

1. **Copia de otro día — A medias.** Bien al abrir desde cero. Falla si la app quedó en memoria.
2. **Confirmación correcta — Casi bien.** Las lecturas viejas se descartan. Racha aún puede mostrar datos contradictorios.
3. **Selección pendiente — Bien para el caso pedido.** Al girar el teléfono usa los identificadores enviados, en su orden.

## 3. Hay que arreglar antes de que Jesús la use

### La fecha de ayer sigue siendo válida al volver a la app

`Store.kt:213-218, 236-240, 265-269` · `MainActivity.kt:86-90` · `Screens.kt:246`

Un caso normal:

1. El miércoles Jesús usa la app con conexión.
2. La deja en segundo plano.
3. El jueves vuelve. Internet está lento.
4. En Inbox toca «Mañana».
5. La tarea puede quedar para el jueves en vez del viernes.

El problema es que `oldCopyDay` solo compara fechas cuando `offline` o `fromCopy` están activos. En este caso ambos siguen apagados.

Las pruebas 52 a 55 cubren el arranque desde una copia guardada. No cubren esta vuelta a la app.

**Arreglo simple.** Comparar siempre la fecha de los datos con la fecha actual en la zona del servicio. Basta quitar la condición `offline || fromCopy`. Mantener el bloqueo que ya hicieron.

También ocultar «Mañana listo» cuando los datos son de otro día.

## 4. Antes de que otra persona use otra cuenta en el mismo teléfono

| Cambio | Estado |
|---|---|
| Una sola entrada | Parcial. `loading` también lo cambian otras operaciones. |
| Dueño de la copia | Mejoró. Se conserva el dueño inicial, pero se comprueba después de mostrar los datos. |
| Borrado al caducar | Bien cuando caduca dentro de `Store`. Falta el camino de la alarma. |
| `data_extraction_rules.xml` | Bien para los datos que guarda esta app. |

`Store.kt:107-126, 132-157, 186-206` · `Alarm.kt:217-238`

Si la sesión caduca durante la consulta de la alarma, `Api` borra las credenciales y la alarma se cancela. Ese camino no borra la copia privada.

También sigue pendiente el posible aviso con el nombre del compañero anterior al cerrar sesión.

**Arreglo simple.** Usar un bloqueo exclusivo para entrar. Comprobar dueño y sesión antes de mostrar o guardar. Compartir el borrado de la copia entre ambos caminos de cierre.

El XML excluye las preferencias de la nube y de la transferencia entre teléfonos. Android admite omitir `path` para abarcar el directorio completo, según el [código de Android](https://github.com/aosp-mirror/platform_frameworks_base/blob/master/core/java/android/app/backup/FullBackup.java#L852-L871).

Estos casos no frenan a Jesús con una sola cuenta.

## 5. Pronto, no bloquea

- **Racha tras confirmar sin poder recargar.** `Store.kt:495-504` · `Screens.kt:440-456, 473-481`. Se actualiza la confirmación, pero quedan la hora, el contador y el historial anteriores. Puede decir «Mañana listo» arriba y «Pendiente» abajo, incluso sin compañero. Mostrar «Plan confirmado. Falta actualizar la racha» hasta recargar.
- **Nueva pérdida de la copia local.** `Store.kt:292-299`. Si falla la recarga después de escribir, se borra toda la copia. Si Jesús vuelve a abrir sin internet, puede quedarse sin tareas visibles. Las tareas del servicio y las capturas pendientes siguen guardadas. Conservar la copia marcada como desactualizada.
- **Repetición de la alarma.** Sigue pendiente conservar la fecha objetivo y usar la zona del servicio.

El orden de creación de `loadTurn` quedó corregido. También quedó bien conservar el texto corregido cuando falla el guardado.

## 6. Qué no pude comprobar

- No hay Java operativo ni SDK de Android disponible. No ejecuté las pruebas.
- No reproduje la vuelta al día siguiente, la rotación, los cruces de sesión ni la transferencia entre teléfonos.
- No encontré secretos nuevos en `CAMBIOS.diff`.

Revisé solo los cambios y el contexto necesario. No edité nada.

**Mi recomendación es corregir el punto 3 y empezar a usarla con una sola cuenta.** No abriría otra ronda por los casos raros.