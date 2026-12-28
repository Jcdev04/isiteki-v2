# Spec 10 · Isiteki en la Mac (PWA)

**Estado:** propuesta del 28 de diciembre. No se construye hasta el sí de Jesús.

## ¿Hace falta un servicio REST aparte?

**No.** Ya existe y es el que usan el teléfono y Claude: una sola dirección
HTTP (`POST /rest/v1/rpc/isiteki`, con `op` y `args`) y las reglas una sola
vez, en la base. La PWA llama a lo mismo, con la misma cuenta.

Un servidor en medio sería otra pieza que pagar, cuidar y mantener igual a las
reglas. Tendría sentido si hiciera falta algo que la base no puede hacer
(por ejemplo, hablar con otros servicios); para eso ya están las Edge
Functions, donde vive el conector.

```
Teléfono ─┐
Mac (PWA) ─┼─► Supabase: una función, unas reglas ─► base
Claude ───┘
```

## Qué falta para la Mac

| Pieza | Qué es |
|---|---|
| La página | Hoy, Inbox, Semana y Enfoque. Se instala desde el navegador y abre con el campo activo |
| Entrar | La misma cuenta de Google; hay que autorizar la dirección web |
| Escribir igual | `QuickParse` en TypeScript, con los mismos casos de prueba que en Kotlin |
| En vivo | Hoy cada aparato se entera al abrirse. Supabase Realtime avisa a la Mac; al teléfono cerrado le hace falta un aviso push (Firebase) |

## Orden

1. Lista y captura, con recarga al volver a la ventana. Ya se puede usar.
2. En vivo entre Mac y teléfono, enfoque incluido.
3. Atajo de teclado y uso sin conexión.

## Límites de una PWA en la Mac

Puede avisar, pero no dejar un temporizador fijo en la barra de menú ni tener
un atajo de teclado que funcione desde cualquier programa. Si eso se vuelve
importante, se envuelve la misma página en una app pequeña; no se rehace.
