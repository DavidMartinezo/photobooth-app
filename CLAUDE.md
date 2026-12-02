# PhotoBooth App — Contexto del proyecto

App Android nativa para una cabina de fotos (photo booth) que se usará en fiestas
(quinces, bodas, cumpleaños) en El Salvador y posiblemente en EE. UU.
Objetivos: aprender, operar el negocio propio y, más adelante, **vender cabinas armadas**
(tablet + impresora + app), así que cada cabina lleva la marca de su dueño.
Siempre hay un operador presente. La app debe ser simple, a prueba de errores y funcionar SIN internet.

**Vocabulario:** usa los términos de [GLOSSARY.md](GLOSSARY.md) (Evento, Sesión, Hoja, Marco,
Plantilla, Operador, Invitado…) en la UI y la conversación; en el código usa su nombre en inglés de la tabla
"Nombres en código" del glosario. Si un término nuevo se asienta, agrégalo ahí.

**Idioma del código:** todo el código va en inglés: nombres, comentarios, nombres de tests, claves de
`strings.xml` y logs. Solo los textos que ve la gente (valores de `strings.xml`) van en español.
Los documentos (`docs/`, ADRs, GLOSSARY.md, CLAUDE.md) siguen en español.

## Hardware objetivo
- Tablet: Samsung Galaxy Tab A11+ (11", Android 15/16). Orientación vertical (portrait).
- Cámara: frontal de la tablet (los invitados se ven en la pantalla mientras posan).
  La calidad depende de la luz: la cabina incluye aro de luz; la app no la controla.
- Impresora: Canon SELPHY CP1500 por Wi-Fi (puede crear su propia red, sin router).
  Papel 4x6" (100x148 mm) sin bordes. ~40 s por hoja.
- En el futuro puede cambiarse a otra impresora (Epson EcoTank L8050, DNP), así que la
  impresión va detrás de la interfaz `PhotoPrinter`.

## Stack
- Kotlin, Jetpack Compose (Material 3), minSdk 29, targetSdk más reciente.
- CameraX (`camera-core`, `camera-camera2`, `camera-lifecycle`, `camera-view`):
  Preview + ImageCapture a máxima resolución.
- Persistencia: DataStore Preferences para ajustes; eventos y marcos guardados localmente.
- Fotos guardadas con MediaStore (ver "Almacenamiento de fotos").
- Todos los textos en `strings.xml` (español completo; inglés se agrega después).
- Sin dependencias de red. Sin analytics. Sin cuentas.

## Impresión
- v1 imprime **directo, sin diálogo**: `IppPrinter` (IPP Everywhere) implementa `PhotoPrinter`.
- Respaldo: `SystemPrintPrinter` (`androidx.print.PrintHelper`, muestra el diálogo del sistema).
- La impresión IPP sin bordes en la CP1500 **aún no está verificada**: el primer paso cuando
  haya una SELPHY de desarrollo es un prototipo desechable que mande una hoja 4x6 por IPP.
  Mientras tanto, probar el flujo con el diálogo del sistema y "Guardar como PDF".
- Copias por sesión (1 o 2) las fija el operador por evento; impresiones ilimitadas.
- Si la impresión falla: la hoja ya está guardada, el invitado ve "Estamos preparando tu foto,
  el operador te la entrega", la cabina vuelve a Inicio y la hoja queda como
  **impresión pendiente** en el admin con botón "Reimprimir".

## Flujo del invitado (máquina de estados en `BoothViewModel`)
1. **Inicio**: marca del negocio, botón grande "¡Tómate la foto!", vista previa de cámara
   de fondo (espejada).
2. **Elegir marco**: el invitado elige uno de los marcos del evento (1–4).
   Si el evento tiene un solo marco, se salta este paso.
3. **Cuenta regresiva**: 3-2-1 grande sobre la vista previa; flash blanco al disparar.
4. **Captura**: 1 foto o 3 seguidas (con cuenta regresiva entre cada una), según el marco.
5. **Vista previa**: muestra la hoja compuesta. Se **imprime sola a los 15 s**.
   Botón "Repetir" disponible una sola vez por sesión.
6. **Imprimiendo**: "Recoge tu foto 😊" y regresa a Inicio.
7. **Tiempo terminado**: "¡Gracias por celebrar con nosotros!". El operador mete el PIN y
   extiende (+15 / +30 / +60 min) o cierra el evento.

## Eventos y tiempo
- Lista de eventos en el admin, cada uno preparado / en curso / terminado; solo uno en curso.
- El operador toca "Iniciar evento" y arranca el reloj de la duración contratada.
- El reloj **solo corre mientras se ve la cabina** (pasos 1–6). Se pausa en el admin, en los
  ajustes de Android y con la app cerrada; se reanuda al volver.
- Si el tiempo se acaba en medio de una sesión, esa sesión termina normal (con impresión).
- Un evento en curso sobrevive reinicios: al reabrir, la app vuelve a Inicio del evento
  (no al admin) con su tiempo restante y sus impresiones pendientes.
- El admin muestra el contador de hojas impresas del evento.

## Admin
Oculto: mantener presionada la esquina superior izquierda 5 s + PIN de 4 dígitos.
- PIN inicial 1234; obligatorio cambiarlo la primera vez.
- PIN olvidado: un **código maestro** (el mismo para todas las cabinas por ahora) desbloquea el admin.
  Es un secreto: se inyecta en el build desde `local.properties` (fuera de git) y nunca se
  escribe en el código ni en la documentación.
- Crear / editar / iniciar / borrar eventos; elegir sus marcos (máx. 4), copias por sesión,
  duración contratada y segundos de cuenta regresiva.
- Marca del negocio: logo, nombre y colores (nunca escritos en el código).
- Activar/desactivar modo kiosco (screen pinning / Lock Task).
- Impresiones pendientes y "Reimprimir".

## Marcos y plantillas (módulo `composer`)
- 8 plantillas incluidas en la app: quince, boda, cumpleaños y genérica, cada una en variante
  foto única y tira. Campos editables: título, fecha, frase, color principal y secundario.
  El logo de la marca se agrega automáticamente.
- "Marco personalizado (PNG)": importar un PNG desde la galería.
- Lienzo final: 1200x1800 px (4x6" vertical a 300 dpi).
- Foto única: foto recortada (center-crop) al hueco del marco + marco encima.
- Tira: DOS tiras idénticas de 2x6" (600x1800 px) lado a lado en la misma hoja, para cortarlas
  con guillotina. Cada tira: 3 fotos apiladas + franja inferior con el pie del marco.
- La hoja final NO va espejada (aunque la vista previa sí).

## Almacenamiento de fotos
```
Pictures/PhotoBooth/<aaaa-mm-dd> <nombre del evento>/
  hojas/        lo que se imprimió
  originales/   fotos de cámara sin marco
```
- Se guarda la hoja **antes** de imprimir.
- Entrega al cliente en v1: conectar la tablet por USB y copiar la carpeta.
- Las fotos se borran solo a mano: "Borrar evento y sus N fotos" con confirmación.
  Eventos terminados hace más de 30 días se marcan "pendiente de borrar" (solo recordatorio).

## Estructura de paquetes
```
app/src/main/java/.../photobooth/
  ui/            pantallas Compose + tema
  booth/         BoothViewModel, BoothState (sealed class)
  events/        eventos, reloj de duración contratada
  camera/        CameraController (CameraX)
  composer/      PhotoComposer (Bitmap + Canvas), plantillas, layouts
  printing/      PhotoPrinter (interfaz), IppPrinter, SystemPrintPrinter
  storage/       PhotoRepository (MediaStore)
  settings/      SettingsRepository (DataStore), marca, PIN
  kiosk/         helpers de Lock Task / screen pinning
```

## Reglas
- Interfaz en español, textos grandes, pensados para usarse con el dedo a 1 metro de distancia.
- Pantalla siempre encendida mientras la app está abierta (`FLAG_KEEP_SCREEN_ON`).
- Nunca crashear frente a invitados: capturar errores de cámara/impresión y mostrar un
  mensaje amable con botón "Volver a intentar".
- Código simple y legible; preferir pocas dependencias.
- Cada paso debe poder probarse en un dispositivo físico con `./gradlew installDebug`.
- Distribución v1: instalar el APK a mano (USB o archivo compartido).

## Presupuesto por ticket: 150k tokens
Cada ticket de GitHub debe caber en una sola sesión de ~150k tokens de contexto.
- Al acercarte a ~120k tokens en un ticket (o si el contexto ya se resumió una vez), detente
  en un punto estable (compila, tests en verde) y **avisa al usuario** que se está llegando al límite.
- Antes de cerrar la sesión, deja un comentario en el issue con: qué quedó hecho, qué falta,
  y cualquier decisión tomada, para que otra sesión lo retome.
- Si al planear un ticket ves que no cabrá, propón dividirlo antes de empezar.

## Roadmap
- v1 (meta personal: 20 de diciembre): todo lo de arriba.
- v2: compartir por QR en red local, GIF/boomerang, código maestro por cabina,
  sitio de descarga de la app, plantillas importables.

## Agent skills

### Issue tracker

Issues y specs viven en GitHub Issues de DavidMartinezo/photobooth-app (CLI `gh`). See `docs/agents/issue-tracker.md`.

### Triage labels

Etiquetas por defecto: needs-triage, needs-info, ready-for-agent, ready-for-human, wontfix. See `docs/agents/triage-labels.md`.

### Domain docs

Single-context: `GLOSSARY.md` en la raíz y ADRs en `docs/adr/`. See `docs/agents/domain.md`.
