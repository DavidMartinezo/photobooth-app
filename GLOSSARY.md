# PhotoBooth

Cabina de fotos que se alquila para fiestas (quinces, bodas, cumpleaños): los invitados posan frente a una tablet y se llevan una foto impresa al momento.

## Personas

**Operador**:
La persona del negocio que instala la cabina, prepara el evento y atiende a los invitados durante la fiesta. Siempre hay uno presente.
_Avoid_: Admin, usuario, dueño

**Invitado**:
Cualquier persona en la fiesta que usa la cabina para tomarse fotos.
_Avoid_: Usuario, cliente

**Cliente**:
Quien contrata la cabina para su fiesta (por ejemplo, la familia de la quinceañera).
_Avoid_: Invitado

## Negocio

**Cabina**:
El kit completo que se opera o se vende: tablet con la app, impresora, luz y soporte.
_Avoid_: Booth, boothcam, equipo

**Código maestro**:
Un código que solo conoce el creador de la app y que desbloquea el admin de cualquier cabina cuando su dueño olvidó el PIN.
_Avoid_: Contraseña maestra, PUK

**Marca**:
El logo, nombre y colores del negocio dueño de la cabina; cada cabina vendida lleva la marca de su dueño.
_Avoid_: Branding, logo

## Fiesta

**Evento**:
Una fiesta concreta para la que se contrató la cabina, con su nombre, sus marcos y su duración contratada. Está preparado, en curso o terminado; solo uno puede estar en curso a la vez.
_Avoid_: Fiesta, trabajo

**Duración contratada**:
El tiempo que el cliente pagó. Corre solo mientras la cabina está funcionando: empieza cuando el operador inicia el evento y se pausa si la app se cierra.
_Avoid_: Paquete, horario

**Extensión**:
Tiempo extra que el operador agrega a un evento cuando su duración contratada se acaba.
_Avoid_: Prórroga, horas extra

## Fotos

**Sesión**:
El turno de un grupo de invitados: empieza al tocar la pantalla de inicio y termina cuando su hoja se imprime o se cancela. Produce exactamente una hoja.
_Avoid_: Toma, turno, foto

**Repetir**:
Descartar la foto de la vista previa y volver a la cuenta regresiva. Se permite una sola vez por sesión; si no, la hoja se imprime sola a los 15 s.
_Avoid_: Reintentar, otra vez

**Foto original**:
Cada imagen tal como salió de la cámara, sin marco; una sesión tiene 1 o 3.
_Avoid_: Captura, toma, raw

**Hoja**:
La imagen final de 4x6 que se imprime: una foto con su marco, o dos tiras idénticas lado a lado.
_Avoid_: Foto final, impresión, print

**Tira**:
Franja de 2x6 con 3 fotos apiladas y el pie del marco; se imprimen dos por hoja y se cortan por la mitad.
_Avoid_: Strip, collage

**Copia**:
Cada vez que una misma hoja sale de la impresora.
_Avoid_: Impresión

**Impresión pendiente**:
Una hoja ya guardada cuya impresión falló y espera que el operador la reimprima.
_Avoid_: Cola, error de impresión

## Diseño

**Plantilla**:
Un diseño reutilizable que viene incluido en la app, con textos y colores que se pueden personalizar. Cada plantilla es para foto única o para tira.
_Avoid_: Template, tema, diseño

**Marco**:
Una plantilla ya personalizada para un evento (con su nombre, fecha, frase y colores). El invitado elige uno al empezar su sesión.
_Avoid_: Frame, overlay, borde

## Nombres en código

El código va en inglés. Cada término se escribe así en nombres de clases, funciones y variables.
Las palabras de _Avoid_ aplican a la UI y la conversación en español, no a estos nombres.

| Término | En código |
| --- | --- |
| Cabina | `Booth` (la app completa: `PhotoBoothApp`) |
| Operador | `Operator` |
| Invitado | `Guest` |
| Cliente | `Client` |
| Código maestro | `MasterCode` |
| Marca | `Brand` |
| Evento | `Event` |
| Duración contratada | `ContractedDuration` |
| Extensión | `Extension` |
| Sesión | `Session` |
| Foto original | `OriginalPhoto` |
| Hoja | `Sheet` |
| Tira | `Strip` |
| Copia | `Copy` |
| Repetir | `retake` |
| Impresión pendiente | `PendingPrint` |
| Plantilla | `Template` |
| Marco | `Frame` |
| Pantalla de Inicio | `BoothState.Home` |
| Vista previa (de la hoja) | `BoothState.Preview` |
