# RehabFlow para Android

Aplicación nativa en Kotlin y Jetpack Compose del mismo proyecto de rehabilitación de Guaranda. Conserva las ocho funciones de la web y adapta el recorrido a una pantalla táctil. Es un prototipo académico; no reserva citas reales ni se conecta al IESS.

## Abrir en Android Studio

1. Selecciona **Open** y abre esta carpeta `android`, que contiene `settings.gradle.kts`.
2. Espera la sincronización. Usa el JDK incluido con Android Studio y el SDK de Android API 37.
3. Selecciona el teléfono virtual o conecta un teléfono Android 8.0 o posterior y pulsa **Run**.

Las versiones se fijaron a las herramientas de Android Studio instaladas en esta máquina: Gradle 9.6.0, Android Gradle Plugin 9.4.1 y Kotlin integrado 2.2.10. La primera sincronización puede descargar bibliotecas.

El APK de prueba se genera en `app/build/outputs/apk/debug/app-debug.apk`. Los videos vienen incluidos; la voz requiere un motor español disponible en el dispositivo. Los enlaces a mapas y al directorio se abren en otras aplicaciones.

## Recorrido para la exposición

1. En Inicio pulsa **Solicitar una cita**. Usa un nombre ficticio y `1234567890` como ejemplo de formato, sin datos personales reales.
2. Elige profesional, fecha y hora. Revisa el resumen antes de confirmar. Son tres pasos de captura y una revisión final, identificados como cuatro etapas.
3. Abre **Mis citas**. Prueba reprogramar, conservar una cita al cerrar el diálogo de cancelación y finalmente cancelarla.
4. En **Más** están profesionales, disponibilidad, recordatorios, centro, registro y datos locales. Puedes cargar una cita ficticia para la demostración.
5. Abre **Accesibilidad** desde la cabecera para activar texto grande, contraste y controles grandes durante la solicitud.
6. En **Ejercicios** reproduce el video, comprueba los subtítulos y abre la transcripción. La reproducción no comienza automáticamente.

## Mismo proyecto y criterios de IHM

Se conservan registro local, solicitud, profesionales, disponibilidad, historial, ejercicios, recordatorios e información del centro. El usuario sigue siendo el paciente; edad y necesidades de acceso orientan la evaluación y no crean tres formularios diferentes.

La documentación base es `../frontend/docs/`, junto con las tareas académicas de `../frontend/entregas-docente/`. Las decisiones actuales prevalecen sobre ejemplos históricos: cédula de diez dígitos y un único recorrido accesible.

La [adaptación a móvil](docs/criterios-moviles.md) explica los criterios. El [protocolo de prueba](docs/evaluacion.md) distingue verificaciones técnicas y evaluación con personas.

## Datos y límites

Perfil, citas y preferencias se conservan en el espacio privado de esta instalación hasta borrarlos. Esto cambia la duración respecto a la sesión del navegador y permite cerrar la app y consultar después las citas de demostración. La cédula solo vive en memoria durante el borrador y se descarta al confirmar; nunca se serializa con las citas. El borrador sobrevive a la recreación de la pantalla mientras siga vivo el proceso, pero no a su terminación.

Los recordatorios aparecen dentro de la app. No hay notificaciones en segundo plano, correo, SMS, autenticación ni sincronización. Una cita anterior se llama **Pasada**: no se afirma que el paciente asistió. No hay permisos de red ni acceso a contactos, ubicación o archivos personales. La aplicación solicita a otras apps abrir enlaces mediante acciones de Android.

Los nombres profesionales, sus horarios y los cupos son ficticios. Los medios, transcripciones, información del centro y referencias institucionales proceden del contenido ya incluido en la web. No se ha realizado una validación clínica nueva del material.

## Comprobaciones

Con `JAVA_HOME` apuntando al JDK de Android Studio y `ANDROID_HOME` al SDK:

```bash
./gradlew testDebugUnitTest assembleDebug lintDebug
./gradlew connectedDebugAndroidTest
```

El segundo comando necesita un emulador o dispositivo conectado. Los reportes quedan en `app/build/reports/`. Las pruebas con participantes y TalkBack se deben registrar aparte; compilar correctamente no equivale a certificar accesibilidad.
