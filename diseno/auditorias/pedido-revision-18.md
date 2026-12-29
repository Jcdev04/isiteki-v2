# Pedido a la sesión de la PC · revisión 18 (29 dic)

No pude mandarlo por mensaje: la sesión de la PC ya no existe. Léelo de aquí.
Informe completo: `auditoria-codex-18.md`. Revisado: `2bd46c0..21c81fd`
(spec 08 B y D, spec 09; lo que lleva el PR #3).

**Que no se una el PR #3 a `main` hasta arreglar lo grave.** Y une
`diseno/prototipo` a `develop`: tiene las revisiones 16, 17 y 18.

## Grave, arreglar ya

1. `captureSaid` sigue vivo tras cerrar sesión (`Store.kt` 281–286, 528,
   548–549, 608). Bórralo en `forget()` y guárdalo con su dueño.
2. El borrador de la captura rápida no tiene dueño (`Capture.kt` 39–55,
   61–72): la siguiente cuenta ve el texto y puede guardarlo. Guárdalo por
   persona y cierra el campo si cambia la sesión.
3. El aviso "¿Empiezas ahora?" (`OFFER`) queda tras salir, con el título,
   hasta 20 minutos (`TaskAlarm.kt` 282–295, 316–319, 339, 353;
   `Focusing.kt` 223–231). Cancélalo al quitar cada alarma y al salir, y
   comprueba el dueño antes de empezar el enfoque.
4. Captura sobre el bloqueo (`AndroidManifest.xml` 34–51, `Capture.kt`
   46–53, 67–86, `QuickAdd.kt` 134–148, 179, 239): el botón Área muestra
   los nombres de las áreas y deja guardar con fecha, hora y alarma.
   **Decidido por Claude:** sobre el bloqueo se puede anotar, como pide la
   spec 09, pero solo un campo vacío y Guardar (va al Inbox). Área, fecha,
   hora y alarma piden desbloquear. Lo mismo desde el mosaico.
5. El aviso fijo del enfoque puede mostrar el título sobre el bloqueo con
   "Mostrar todo" (`Focusing.kt` 163–169, 183–191, 206–209, 223–239). Usa
   un título genérico. "Hecha" depende de una protección de Android 12 y la
   app admite 8: comprueba el bloqueo también en el receptor.
6. Otra app puede terminar un enfoque (`AndroidManifest.xml` 22–31,
   `MainActivity.kt` 65, 78–87, `FocusScreen.kt` 68, 122–132). Desde
   fuera, que solo abra la pantalla; terminar pide un toque dentro.

## Pronto

- Alarmas: suena dos veces si se pierde la respuesta de una captura
  (reconoce por id de envío, `TaskAlarm.kt` 57–61, 203–224, 410–419);
  `changed()` puede volver a programar una hecha sin conexión
  (`TaskAlarm.kt` 231–237, `Store.kt` 569–582); `workingOn()` cuenta el
  descanso como trabajo y la alarma queda contestada (`FocusRules.kt` 35,
  `TaskAlarm.kt` 405: exige `Phase.Work`); una de las 11:20 pm se pierde a
  medianoche (consulta una vez antes de medianoche).
- La renovación que falla pasados 6 s cierra sesión sin limpiar (`Api.kt`
  108–116, 138–149, `Alarm.kt` 175–181, 265–266, `Focusing.kt` 134–143):
  una sola limpieza al invalidar la sesión.
- Batería: cada consulta baja todo `home`. Bájalo solo al cambiar el día;
  el resto, solo alarmas. Mídelo en el Honor.
- Dos aparatos con el mismo número de revisión pierden una pausa
  (`20261228000200_focus.sql` 91–97): adopta el estado que devuelve el
  servicio al rechazar.
- Inbox: Android ordena por prioridad, el conector por más recientes
  (`Lists.kt` 9–17, `20261228000100_week_home.sql` 154–159). Que sea igual.
- Siguen de antes: `3/8` como fecha, la ×, el corte a 6.500 sin aviso, la
  duración que se acorta, un solo cruce en SQL, `tools/new-key.mjs`,
  `tools/demo-data.mjs`, y `supabase/README.md` 82–83 (probar en otra
  base, regla 6).

Cuando lo leas, déjalo dicho en `pruebas/REGISTRO.md`.
