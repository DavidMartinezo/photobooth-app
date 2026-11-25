# targetSdk 36 para fijar la orientación vertical en tablets

La cabina va montada en vertical sobre la Galaxy Tab A11+ (11", Android 16). Desde Android 16, en
pantallas grandes (≥ 600 dp) el sistema **ignora** `screenOrientation="portrait"` para apps con
targetSdk 36 o mayor. Con targetSdk 36 todavía existe una excepción
(`android.window.PROPERTY_COMPAT_ALLOW_RESTRICTED_RESIZABILITY`), pero con targetSdk 37 ya no.

Decidimos compilar con el SDK más reciente (37.1) pero fijar **targetSdk 36** y declarar esa
propiedad en el manifiesto, para que la cabina se quede siempre en vertical aunque alguien
gire la tablet.

## Consecuencias

- Google Play exigirá subir el targetSdk en algún momento. No importa en v1 porque el APK se
  instala a mano.
- Antes de subir a targetSdk 37, la app debe verse bien en horizontal o depender del modo
  kiosco / bloqueo de rotación del sistema. Revisarlo cuando se haga el ticket de modo kiosco.
